package com.getter.core

/**
 * English-only text formatting.
 *
 * UI source strings are the shipped English (India) copy. Keeping this small formatter preserves
 * existing tr()/trDynamic() call sites without carrying translation tables or language settings.
 */
object I18n {
    private val placeholder = Regex("\\{(\\d+)\\}")

    fun t(text: String, args: Array<out Any?>): String {
        if (args.isEmpty()) return text
        return placeholder.replace(text) { match ->
            val index = match.groupValues[1].toIntOrNull()
            if (index != null && index in args.indices) args[index]?.toString().orEmpty()
            else match.value
        }
    }

    fun dynamic(text: String?): String = text.orEmpty()
}

/** Return the English UI string, filling {0}, {1}, … placeholders where present. */
fun tr(text: String, vararg args: Any?): String = I18n.t(text, args)

/** Messages composed outside a composable are already English and pass through unchanged. */
fun trDynamic(text: String?): String = I18n.dynamic(text)
