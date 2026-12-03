package app.satchel.buildlogic.tokens

import groovy.json.JsonSlurper
import java.io.File

/**
 * Turns the DTCG design tokens in `design/tokens/` (ADR 0008) into Kotlin:
 * the art palette, one `SatchelColors` per frame style, spacing, type sizes, motion and
 * art sizes. Pure function of the JSON so it can be unit tested without Gradle.
 */
@Suppress("TooManyFunctions") // One small function per output section keeps the generator readable.
object TokenGenerator {
    private const val PACKAGE = "app.satchel.core.designsystem"
    private const val MAX_ALIAS_HOPS = 8
    private const val RGB = 6
    private const val RGBA = 8

    fun generate(base: File, themes: List<File>): String =
        generate(parse(base), themes.sortedBy { it.name }.map { parse(it) })

    @Suppress("UNCHECKED_CAST")
    private fun parse(file: File): Map<String, Any?> = JsonSlurper().parse(file) as Map<String, Any?>

    fun generate(base: Map<String, Any?>, themes: List<Map<String, Any?>>): String {
        require(themes.isNotEmpty()) { "No theme.*.json files found" }
        val themeColors = themes.map { theme -> themeId(theme) to leaves(child(theme, "color")) }
        val fields = themeColors.first().second.keys.toList()
        themeColors.forEach { (id, colors) ->
            require(colors.keys.toList() == fields) {
                "Theme '$id' must define the same colour tokens as '${themeColors.first().first}'"
            }
        }
        return buildString {
            appendLine("// Generated from design/tokens by generateDesignTokens. Do not edit.")
            appendLine("package $PACKAGE")
            appendLine()
            appendLine("import androidx.compose.runtime.Immutable")
            appendLine("import androidx.compose.ui.graphics.Color")
            appendLine("import androidx.compose.ui.unit.dp")
            appendLine("import androidx.compose.ui.unit.sp")
            appendLine()
            appendColorsClass(fields)
            appendPalette(base)
            appendThemes(base, themeColors)
            appendDimensions(base)
        }
    }

    private fun StringBuilder.appendColorsClass(fields: List<List<String>>) {
        appendLine("/** Semantic colours for one frame style (design/tokens/theme.*.json). */")
        appendLine("@Immutable")
        appendLine("data class SatchelColors(")
        fields.forEachIndexed { i, path ->
            appendLine("    val ${camel(path)}: Color${if (i < fields.lastIndex) "," else ""}")
        }
        appendLine(")")
        appendLine()
    }

    private fun StringBuilder.appendPalette(base: Map<String, Any?>) {
        appendLine("/** The art palette (`ramp.*`) and UI-only colours (`ui.*`). */")
        appendLine("object SatchelPalette {")
        for (group in listOf("ramp", "ui")) {
            leaves(child(base, group)).forEach { (path, token) ->
                appendLine("    val ${pascal(listOf(group) + path)} = ${color(resolve(base, token))}")
            }
        }
        appendLine("}")
        appendLine()
    }

    private fun StringBuilder.appendThemes(
        base: Map<String, Any?>,
        themes: List<Pair<String, Map<List<String>, Map<String, Any?>>>>
    ) {
        appendLine("/** Frame styles: Granite (default), Sandstone, Dark slate. */")
        appendLine("object SatchelThemes {")
        themes.forEach { (id, colors) ->
            appendLine("    val ${pascal(listOf(id))} = SatchelColors(")
            val entries = colors.entries.toList()
            entries.forEachIndexed { i, (path, token) ->
                val sep = if (i < entries.lastIndex) "," else ""
                appendLine("        ${camel(path)} = ${color(resolve(base, token))}$sep")
            }
            appendLine("    )")
            appendLine()
        }
        appendLine("    val all: Map<String, SatchelColors> = mapOf(")
        themes.forEachIndexed { i, (id, _) ->
            appendLine("        \"$id\" to ${pascal(listOf(id))}${if (i < themes.lastIndex) "," else ""}")
        }
        appendLine("    )")
        appendLine("}")
        appendLine()
    }

    private fun StringBuilder.appendDimensions(base: Map<String, Any?>) {
        appendLine("/** Spacing, touch target and type sizes. */")
        appendLine("object SatchelDimens {")
        leaves(child(base, "space")).forEach { (path, token) ->
            appendLine("    val ${pascal(listOf("space") + path)} = ${unit(token, "dp")}")
        }
        leaves(child(base, "touch")).forEach { (path, token) ->
            appendLine("    val ${pascal(listOf("touch") + path)} = ${unit(token, "dp")}")
        }
        leaves(child(child(base, "font"), "size")).forEach { (path, token) ->
            appendLine("    val ${pascal(listOf("font") + path)} = ${unit(token, "sp")}")
        }
        appendLine("}")
        appendLine()
        appendLine("/** Durations in milliseconds and art sizes in art pixels. */")
        appendLine("object SatchelMotion {")
        leaves(child(base, "motion")).forEach { (path, token) ->
            val value = token["\$value"]
            if (value is String && value.endsWith("ms")) {
                appendLine("    const val ${constant(path)}_MS = ${value.removeSuffix("ms").trim()}")
            } else if (value is Number) {
                // e.g. motion.flames.fps-normal -> FLAMES_FPS_NORMAL
                appendLine("    const val ${constant(path)} = ${value.toInt()}")
            }
        }
        appendLine("}")
        appendLine()
        appendLine("object SatchelArt {")
        leaves(child(base, "art")).forEach { (path, token) ->
            appendLine("    const val ${constant(path)} = ${token["\$value"].toString().trim()}")
        }
        appendLine("}")
    }

    /** Every token (a map with `$value`) under [node], keyed by its path. */
    @Suppress("UNCHECKED_CAST")
    private fun leaves(
        node: Map<String, Any?>,
        prefix: List<String> = emptyList()
    ): Map<List<String>, Map<String, Any?>> {
        val out = LinkedHashMap<List<String>, Map<String, Any?>>()
        for ((key, value) in node) {
            if (key.startsWith("$") || value !is Map<*, *>) continue
            val map = value as Map<String, Any?>
            if (map.containsKey("\$value")) out[prefix + key] = map else out.putAll(leaves(map, prefix + key))
        }
        return out
    }

    @Suppress("UNCHECKED_CAST")
    private fun child(node: Map<String, Any?>, key: String): Map<String, Any?> =
        requireNotNull(node[key] as? Map<String, Any?>) { "Missing token group '$key'" }

    /** Follows `{group.path}` aliases into the base file. */
    private fun resolve(base: Map<String, Any?>, token: Map<String, Any?>): String {
        var value = token["\$value"].toString()
        var hops = 0
        while (value.startsWith("{") && value.endsWith("}")) {
            require(hops++ < MAX_ALIAS_HOPS) { "Alias loop at $value" }
            val path = value.removeSurrounding("{", "}").split('.')
            var node: Map<String, Any?> = base
            path.forEach { node = child(node, it) }
            value = node["\$value"].toString()
        }
        return value
    }

    @Suppress("UNCHECKED_CAST")
    private fun themeId(theme: Map<String, Any?>): String {
        val ext = theme["\$extensions"] as? Map<String, Any?>
        val satchel = ext?.get("satchel.theme") as? Map<String, Any?>
        return requireNotNull(satchel?.get("id") as? String) { "Theme is missing \$extensions.satchel.theme.id" }
    }

    /** `#RRGGBB` or `#RRGGBBAA` to a Compose `Color(0xAARRGGBB)` literal. */
    fun color(hex: String): String {
        val digits = hex.removePrefix("#").uppercase()
        require((digits.length == RGB || digits.length == RGBA) && digits.all { it.isDigit() || it in 'A'..'F' }) {
            "Not a colour: $hex"
        }
        val argb = if (digits.length == RGB) "FF$digits" else digits.substring(RGB) + digits.substring(0, RGB)
        return "Color(0x$argb)"
    }

    private fun unit(token: Map<String, Any?>, suffix: String): String {
        val raw = token["\$value"].toString().trim()
        require(raw.endsWith(suffix)) { "Expected a $suffix value, was '$raw'" }
        return "${raw.removeSuffix(suffix)}.$suffix"
    }

    private fun words(path: List<String>) = path.flatMap { it.split('-', '_', ' ') }.filter { it.isNotEmpty() }

    private fun pascal(path: List<String>) = words(path).joinToString("") { it.replaceFirstChar(Char::uppercaseChar) }

    private fun camel(path: List<String>) = pascal(path).replaceFirstChar(Char::lowercaseChar)

    private fun constant(path: List<String>) = words(path).joinToString("_") { it.uppercase() }
}
