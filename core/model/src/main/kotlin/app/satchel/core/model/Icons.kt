package app.satchel.core.model

/**
 * Stable id of an item icon, tied to its file name in `assets/icons` (e.g. "sealed_letter").
 * Never an `R.drawable` int, so art can be redrawn without breaking saved layouts (ADR 0005).
 */
@JvmInline
value class IconId(val value: String) {
    init {
        require(value.matches(PATTERN)) { "IconId must be lower_snake_case, was '$value'" }
    }

    private companion object {
        val PATTERN = Regex("[a-z][a-z0-9_]*")
    }
}

data class IconOverride(val component: ComponentKey, val icon: IconId)
