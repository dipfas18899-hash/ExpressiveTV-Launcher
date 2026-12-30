package com.expressivetv.launcher.system

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import com.expressivetv.launcher.data.DynamicPaletteColors

object WallpaperPaletteExtractor {

    fun extract(bitmap: Bitmap): DynamicPaletteColors {
        val scaled = if (bitmap.width > 160 || bitmap.height > 160) {
            val scale = minOf(160f / bitmap.width, 160f / bitmap.height)
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt().coerceAtLeast(1),
                (bitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            bitmap
        }

        val palette = Palette.from(scaled).maximumColorCount(16).generate()
        if (scaled !== bitmap) {
            scaled.recycle()
        }

        val seedPrimary = palette.vibrantSwatch?.rgb
            ?: palette.lightVibrantSwatch?.rgb
            ?: palette.dominantSwatch?.rgb
            ?: 0xFFFFB4A2.toInt()

        val seedSecondary = palette.lightMutedSwatch?.rgb
            ?: palette.mutedSwatch?.rgb
            ?: palette.lightVibrantSwatch?.rgb
            ?: 0xFFD0BCFF.toInt()

        val primary = ensureBrightAccent(seedPrimary, targetMinLuminance = 0.45f)
        val secondary = ensureBrightAccent(seedSecondary, targetMinLuminance = 0.55f)

        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(seedPrimary, hsl)
        val hue = hsl[0]
        val baseSat = hsl[1].coerceIn(0.14f, 0.28f)

        // Pure opaque dark plum/charcoal-depth tonal surfaces harmonized to the wallpaper hue.
        val background = ColorUtils.HSLToColor(floatArrayOf(hue, baseSat, 0.105f))
        val surface = ColorUtils.HSLToColor(floatArrayOf(hue, baseSat.coerceAtMost(0.24f), 0.165f))
        val raised = ColorUtils.HSLToColor(floatArrayOf(hue, baseSat.coerceAtMost(0.24f), 0.215f))

        return DynamicPaletteColors(
            primaryArgb = opaqueLong(primary),
            secondaryArgb = opaqueLong(secondary),
            backgroundArgb = opaqueLong(background),
            surfaceArgb = opaqueLong(surface),
            surfaceContainerHighArgb = opaqueLong(raised)
        )
    }

    private fun ensureBrightAccent(color: Int, targetMinLuminance: Float): Int {
        val hsl = FloatArray(3)
        ColorUtils.colorToHSL(color, hsl)
        hsl[1] = hsl[1].coerceIn(0.32f, 0.85f)
        if (ColorUtils.calculateLuminance(ColorUtils.HSLToColor(hsl)) < targetMinLuminance) {
            hsl[2] = hsl[2].coerceAtLeast(0.70f).coerceAtMost(0.84f)
        }
        return Color.argb(
            255,
            Color.red(ColorUtils.HSLToColor(hsl)),
            Color.green(ColorUtils.HSLToColor(hsl)),
            Color.blue(ColorUtils.HSLToColor(hsl))
        )
    }

    private fun opaqueLong(argb: Int): Long = (argb or (0xFF shl 24)).toLong() and 0xFFFFFFFFL
}
