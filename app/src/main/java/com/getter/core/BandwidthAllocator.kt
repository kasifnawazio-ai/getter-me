package com.getter.core

import kotlin.math.max
import kotlin.math.min

enum class TransferPriority(val code: Int, private val labelSource: String, val weight: Int) {
    LOW(0, "Low", 1),
    NORMAL(1, "Normal", 2),
    HIGH(2, "High", 4);

    val label: String get() = tr(labelSource)

    companion object {
        fun fromCode(code: Int?): TransferPriority = when (code) {
            2 -> HIGH
            0 -> LOW
            else -> NORMAL
        }
    }
}

class FairShareAllocator(private val tuning: Tuning = Tuning.DIRECT) {

    data class Tuning(
        val underuseRatio: Double,
        val underuseExitRatio: Double,
        val underuseGrowth: Double,
        val underuseShrink: Double,
        val graceTicks: Int,
        val distributeLeftover: Boolean
    ) {
        companion object {
            val DIRECT = Tuning(
                underuseRatio = 0.75,
                underuseExitRatio = 0.75,
                underuseGrowth = 1.5,
                underuseShrink = 0.85,
                graceTicks = 4,
                distributeLeftover = false
            )

            val GROUPS = Tuning(
                underuseRatio = 0.6,
                underuseExitRatio = 0.9,
                underuseGrowth = 1.3,
                underuseShrink = 0.85,
                graceTicks = 6,
                distributeLeftover = true
            )
        }
    }

    data class Input(
        val id: String,
        val weight: Int,
        val measuredBps: Long,
        val ownCapBps: Long
    )

    private var capacityEstimateBps = 0.0
    private var lastAggregateBps = 0.0
    private var ticksSinceProbe = 0
    private val lastShareById = HashMap<String, Long>()
    private val ageTicksById = HashMap<String, Int>()
    private val underusingIds = HashSet<String>()
    private val idleTicksById = HashMap<String, Int>()

    @Synchronized
    fun reset() {
        idleTicksById.clear()
        forgetShares()
    }

    private fun forgetShares() {
        capacityEstimateBps = 0.0
        lastAggregateBps = 0.0
        ticksSinceProbe = 0
        lastShareById.clear()
        ageTicksById.clear()
        underusingIds.clear()
    }

    /**
     * Splits the link between the downloads. One that has stopped moving is left out until it moves again:
     * it can't use a share, and reserving one for it held the others at the minimum speed.
     */
    @Synchronized
    fun allocate(all: List<Input>, hardCapacityBps: Long): Map<String, Long> {
        idleTicksById.keys.retainAll(all.mapTo(HashSet()) { it.id })
        val inputs = all.filter { input ->
            val idle = if (input.measuredBps < IDLE_BPS) (idleTicksById[input.id] ?: 0) + 1 else 0
            idleTicksById[input.id] = idle
            idle < IDLE_TICKS
        }
        if (inputs.size < 2) {
            forgetShares()
            return emptyMap()
        }
        val activeIds = inputs.mapTo(HashSet()) { it.id }
        lastShareById.keys.retainAll(activeIds)
        ageTicksById.keys.retainAll(activeIds)
        underusingIds.retainAll(activeIds)
        for (id in activeIds) ageTicksById[id] = (ageTicksById[id] ?: 0) + 1

        val aggregate = inputs.sumOf { it.measuredBps.coerceAtLeast(0L) }.toDouble()
        if (hardCapacityBps <= 0L && capacityEstimateBps <= 0.0 && aggregate <= 0.0) {
            lastShareById.clear()
            return emptyMap()
        }
        val floorCapacity = MIN_SHARE_BPS.toDouble() * inputs.size

        val shareIsBinding = inputs.any { input ->
            val previous = lastShareById[input.id] ?: return@any false
            val ownCapHigher = input.ownCapBps <= 0L || input.ownCapBps > previous
            ownCapHigher && input.measuredBps >= previous * BINDING_RATIO
        }

        val capacity: Double = if (hardCapacityBps > 0L) {
            capacityEstimateBps = 0.0
            hardCapacityBps.toDouble()
        } else {
            capacityEstimateBps = when {
                capacityEstimateBps <= 0.0 -> aggregate * GROWTH_STEP
                !shareIsBinding -> max(aggregate * GROWTH_STEP, capacityEstimateBps * CAPACITY_DECAY_PER_TICK)
                aggregate > lastAggregateBps * STILL_GROWING_RATIO -> {
                    ticksSinceProbe = 0
                    max(capacityEstimateBps, aggregate) * GROWTH_STEP
                }
                else -> {
                    ticksSinceProbe++
                    if (ticksSinceProbe >= PROBE_EVERY_TICKS) {
                        ticksSinceProbe = 0
                        max(capacityEstimateBps, aggregate) * PROBE_STEP
                    } else {
                        aggregate * SETTLE_HEADROOM
                    }
                }
            }
            // Room for those who fill their share to grow past it, on top of what the others keep. Without it
            // a link that dipped to the minimum could stay there.
            val growing = inputs.filter { it.measuredBps >= (lastShareById[it.id] ?: Long.MAX_VALUE) * BINDING_RATIO }
            val kept = inputs.filter { it !in growing }.sumOf { min(lastShareById[it.id] ?: 0L, MIN_SHARE_BPS) }
            val roomToGrow = if (growing.isEmpty()) 0.0 else kept + growing.sumOf { it.measuredBps } * PROBE_STEP
            maxOf(capacityEstimateBps, floorCapacity, min(roomToGrow, floorCapacity * 2.0))
        }
        lastAggregateBps = aggregate
        // On a very slow link an underusing download may not claim the usual 64 KB/s for itself.
        val minDemand = min(MIN_DEMAND_BPS.toDouble(), max(MIN_SHARE_BPS.toDouble(), capacity / (inputs.size * 4.0)))

        val demand = HashMap<String, Double>(inputs.size)
        for (input in inputs) {
            val ownCap = if (input.ownCapBps > 0L) input.ownCapBps.toDouble() else Double.POSITIVE_INFINITY
            val previousShare = lastShareById[input.id]
            val measured = input.measuredBps.coerceAtLeast(0L).toDouble()
            val pastGrace = (ageTicksById[input.id] ?: 0) > tuning.graceTicks
            val threshold = if (input.id in underusingIds) tuning.underuseExitRatio else tuning.underuseRatio
            val underUsing = pastGrace && previousShare != null && measured < previousShare * threshold
            if (underUsing) underusingIds.add(input.id) else underusingIds.remove(input.id)
            val need = if (underUsing) {
                maxOf(measured * tuning.underuseGrowth, previousShare!! * tuning.underuseShrink, minDemand)
            } else {
                Double.POSITIVE_INFINITY
            }
            demand[input.id] = min(ownCap, need)
        }

        val shares = HashMap<String, Long>(inputs.size)
        var remaining = capacity
        val open = inputs.toMutableList()
        while (open.isNotEmpty()) {
            val totalWeight = open.sumOf { it.weight.coerceAtLeast(1) }.toDouble()
            val satisfied = open.filter { input ->
                val fairShare = remaining * input.weight.coerceAtLeast(1) / totalWeight
                (demand[input.id] ?: Double.POSITIVE_INFINITY) <= fairShare
            }
            if (satisfied.isEmpty()) {
                for (input in open) {
                    shares[input.id] = (remaining * input.weight.coerceAtLeast(1) / totalWeight).toLong()
                }
                break
            }
            for (input in satisfied) {
                val d = demand[input.id] ?: 0.0
                shares[input.id] = d.toLong()
                remaining = (remaining - d).coerceAtLeast(0.0)
            }
            open.removeAll(satisfied.toSet())
        }
        if (tuning.distributeLeftover && open.isEmpty() && remaining > 1.0) {
            val totalWeight = inputs.sumOf { it.weight.coerceAtLeast(1) }.toDouble()
            for (input in inputs) {
                val ownCap = if (input.ownCapBps > 0L) input.ownCapBps.toDouble() else Double.POSITIVE_INFINITY
                val current = (shares[input.id] ?: 0L).toDouble()
                val extra = remaining * input.weight.coerceAtLeast(1) / totalWeight
                shares[input.id] = min(ownCap, current + extra).toLong().coerceAtLeast(current.toLong())
            }
        }

        val result = HashMap<String, Long>(shares.size)
        for ((id, share) in shares) {
            val floored = share.coerceAtLeast(MIN_SHARE_BPS)
            result[id] = floored
            lastShareById[id] = floored
        }
        return result
    }

    companion object {
        const val MIN_SHARE_BPS = 16L * 1024L
        private const val MIN_DEMAND_BPS = 64L * 1024L
        private const val IDLE_BPS = 2L * 1024L
        private const val IDLE_TICKS = 6
        private const val BINDING_RATIO = 0.85
        private const val GROWTH_STEP = 1.25
        private const val PROBE_STEP = 1.2
        private const val SETTLE_HEADROOM = 1.05
        private const val STILL_GROWING_RATIO = 1.03
        private const val PROBE_EVERY_TICKS = 6
        private const val CAPACITY_DECAY_PER_TICK = 0.8

        fun toKbps(bps: Long): Int = ((bps + 1023L) / 1024L).toInt().coerceAtLeast(1)

        fun isMeaningfulChange(oldKbps: Int, newKbps: Int): Boolean {
            if (oldKbps <= 0 || newKbps <= 0) return oldKbps != newKbps
            return kotlin.math.abs(newKbps - oldKbps) * 100 >= oldKbps * 4
        }
    }
}
