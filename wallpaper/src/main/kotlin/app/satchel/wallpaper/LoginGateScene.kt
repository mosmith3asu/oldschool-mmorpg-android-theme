package app.satchel.wallpaper

/**
 * Draws the login-gate scene into a small ARGB pixel buffer that the wallpaper engine
 * upscales with nearest-neighbour filtering. Placeholder shapes for the Phase 0 spike;
 * Phase 4 replaces them with original sprite layers from `art/`.
 */
class LoginGateScene(val width: Int, val height: Int) {
    val pixels = IntArray(width * height)
    private val leftFlame = FlameField(FLAME_W, FLAME_H)
    private val rightFlame = FlameField(FLAME_W, FLAME_H)

    /** Vertical centre of the "Play Now" plaque, as a fraction of height. Calibrated in Phase 4. */
    var plaqueCenter: Float = DEFAULT_PLAQUE_CENTER

    val plaqueTop: Int get() = (height * plaqueCenter).toInt() - PLAQUE_H / 2
    val plaqueLeft: Int get() = width / 4
    val plaqueRight: Int get() = width - width / 4

    fun step() {
        leftFlame.step()
        rightFlame.step()
    }

    fun render() {
        drawSky()
        val floorTop = height - height / FLOOR_DIVISOR
        fill(0, floorTop, width, height, STONE_DARK)
        val archTop = height * 3 / 10
        val pillarW = width / 7
        val leftX = width / 7
        val rightX = width - width / 7 - pillarW
        drawStone(leftX, archTop, leftX + pillarW, floorTop)
        drawStone(rightX, archTop, rightX + pillarW, floorTop)
        drawStone(leftX, archTop - pillarW / 2, rightX + pillarW, archTop)
        val torchY = height * 9 / 20
        drawTorch(leftFlame, leftX + pillarW / 2, torchY)
        drawTorch(rightFlame, rightX + pillarW / 2, torchY)
        fill(plaqueLeft, plaqueTop, plaqueRight, plaqueTop + PLAQUE_H, STONE_DARK)
        fill(plaqueLeft + 1, plaqueTop + 1, plaqueRight - 1, plaqueTop + PLAQUE_H - 1, PLAQUE)
    }

    private fun drawSky() {
        for (y in 0 until height) {
            val color = when {
                y < height / 3 -> SKY_TOP
                y < height * 2 / 3 -> SKY_MID
                else -> SKY_LOW
            }
            fill(0, y, width, y + 1, color)
        }
    }

    private fun drawStone(left: Int, top: Int, right: Int, bottom: Int) {
        fill(left, top, right, bottom, STONE)
        for (y in top until bottom step BRICK_H) {
            fill(left, y, right, y + 1, MORTAR)
            val offset = if ((y - top) / BRICK_H % 2 == 0) 0 else BRICK_W / 2
            for (x in left + offset until right step BRICK_W) fill(x, y, x + 1, y + BRICK_H, MORTAR)
        }
    }

    private fun drawTorch(flame: FlameField, centerX: Int, bracketTop: Int) {
        fill(centerX - 1, bracketTop, centerX + 1, bracketTop + BRACKET_H, WOOD)
        val left = centerX - flame.width / 2
        val top = bracketTop - flame.height
        for (y in 0 until flame.height) {
            for (x in 0 until flame.width) {
                val h = flame.heatAt(x, y)
                if (h > 0) set(left + x, top + y, FIRE[h])
            }
        }
    }

    private fun fill(left: Int, top: Int, right: Int, bottom: Int, color: Int) {
        for (y in top.coerceAtLeast(0) until bottom.coerceAtMost(height)) {
            pixels.fill(color, y * width + left.coerceAtLeast(0), y * width + right.coerceAtMost(width))
        }
    }

    private fun set(x: Int, y: Int, color: Int) {
        if (x in 0 until width && y in 0 until height) pixels[y * width + x] = color
    }

    companion object {
        const val DEFAULT_PLAQUE_CENTER = 0.78f
        const val PLAQUE_H = 9
        private const val FLAME_W = 7
        private const val FLAME_H = 14
        private const val BRACKET_H = 5
        private const val BRICK_H = 4
        private const val BRICK_W = 6
        private const val FLOOR_DIVISOR = 8

        // Original placeholder palette (ARGB).
        private const val SKY_TOP = 0xFF0B0A14.toInt()
        private const val SKY_MID = 0xFF151325.toInt()
        private const val SKY_LOW = 0xFF201B2A.toInt()
        private const val STONE = 0xFF5A5148.toInt()
        private const val STONE_DARK = 0xFF2B2622.toInt()
        private const val MORTAR = 0xFF1A1613.toInt()
        private const val WOOD = 0xFF5B3A1E.toInt()
        private const val PLAQUE = 0xFF7A5A2E.toInt()
        private val FIRE = intArrayOf(
            0x00000000,
            0xFF3A0A05.toInt(),
            0xFF7A1A08.toInt(),
            0xFFB0300A.toInt(),
            0xFFD9560F.toInt(),
            0xFFF2862A.toInt(),
            0xFFF8B848.toInt(),
            0xFFFFE9A0.toInt()
        )
    }
}
