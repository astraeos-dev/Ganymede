package com.joviansapps.ganymede.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.Group
import androidx.compose.ui.graphics.vector.Path
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The Astræos logo: the name, whose æ joins a "ə" and an "e", and its gold dot.
 *
 * It draws itself the first time it is seen: the æ in one stroke, the dot, then the letters from the æ outwards.
 * When the animations of the phone are turned off, it is complete at once.
 *
 * The drawing, the steps and the colors are those of the files of the Astræos design system:
 * https://github.com/astraeos-dev/Gaia/tree/main/public/astraeos
 *
 * @param modifier Optional modifier to apply to the logo.
 * @param height The height of the drawing. Its width, 5.6 times larger, should not go under 96 dp.
 */
@Composable
fun AstraeosLogo(modifier: Modifier = Modifier, height: Dp = 30.dp) {
    val onLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val ink = SolidColor(if (onLight) Color(0xFF141A24) else Color(0xFFE8ECF2))
    val gold = SolidColor(if (onLight) Color(0xFF8F5C00) else Color(0xFFF2B84B))

    val inPreview = LocalInspectionMode.current
    var played by rememberSaveable { mutableStateOf(inPreview) }
    var visible by remember { mutableStateOf(false) }
    val seconds = remember { Animatable(if (played) DURATION else 0f) }
    LaunchedEffect(visible) {
        if (visible && !played) {
            played = true
            seconds.animateTo(DURATION, tween((DURATION * 1000).toInt(), easing = LinearEasing))
        }
    }

    val painter = rememberVectorPainter(
        defaultWidth = height * (WIDTH / HEIGHT),
        defaultHeight = height,
        viewportWidth = WIDTH,
        viewportHeight = HEIGHT,
        name = "Astræos"
    ) { _, _ ->
        val stroke = seconds.value.step(0.2f, 1.3f, STROKE_EASING)
        val dot = seconds.value.step(1.45f, 0.4f, DOT_EASING)
        Group(translationX = -LEFT, translationY = -TOP) {
            LETTERS.forEach { (rank, letter) ->
                Path(
                    pathData = letter,
                    pathFillType = PathFillType.EvenOdd,
                    fill = ink,
                    fillAlpha = seconds.value.step(1.7f + rank / 10f, 0.5f, LETTER_EASING)
                )
            }
            Path(
                pathData = AE,
                stroke = ink,
                strokeAlpha = if (stroke > 0f) 1f else 0f,
                strokeLineWidth = 8.81f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                trimPathEnd = stroke
            )
            Group(translationX = 196.42f, translationY = 33.96f, scaleX = dot, scaleY = dot) {
                Path(pathData = DOT, fill = gold)
            }
        }
    }

    Image(
        painter = painter,
        contentDescription = "Astræos",
        modifier = modifier
            .size(width = height * (WIDTH / HEIGHT), height = height)
            .onGloballyPositioned { if (it.boundsInWindow().height >= it.size.height / 2f) visible = true }
    )
}

/** Progress, from 0 to 1, of a step of the animation which starts at [start] and lasts [duration] seconds. */
private fun Float.step(start: Float, duration: Float, easing: Easing): Float =
    easing.transform(((this - start) / duration).coerceIn(0f, 1f))

private const val DURATION = 2.5f

// The box of the drawing, in the units of its paths
private const val LEFT = 1.45f
private const val TOP = 27.86f
private const val WIDTH = 272.05f
private const val HEIGHT = 48.97f

private val STROKE_EASING = CubicBezierEasing(0.45f, 0f, 0.55f, 1f)
private val DOT_EASING = CubicBezierEasing(0.3f, 1.6f, 0.6f, 1f)
private val LETTER_EASING = CubicBezierEasing(0f, 0f, 0.58f, 1f)

private val AE = addPathNodes(
    "M143.88 46.95A14.42 14.42 0 1 1 138.73 58L196.42 58A14.42 14.42 0 1 0 191.27 69.05"
)

private val DOT = addPathNodes("M5.61 0A5.61 5.61 0 1 1 -5.61 0A5.61 5.61 0 1 1 5.61 0Z")

/** The letters around the æ, with their rank: 0 for the closest ones, which appear first. */
private val LETTERS = listOf(
    // A
    3 to addPathNodes(
        "M35.45 76 31.59 63.72H14.48L10.69 76H1.45L17.59 27.86H28.9L44.9 76ZM23.17 36.14H22.83" +
            "L16.69 55.93H29.38Z"
    ),
    // s
    2 to addPathNodes(
        "M63.24 76.83Q58.07 76.83 54.55 75.07Q51.03 73.31 48.34 70.21L53.72 64.97Q55.72 67.24 58.1 68.55" +
            "Q60.48 69.86 63.59 69.86Q66.76 69.86 68.17 68.76Q69.59 67.66 69.59 65.72Q69.59 64.14 68.59 63.21" +
            "Q67.59 62.28 65.17 61.93L61.59 61.45Q55.72 60.69 52.66 58.1Q49.59 55.52 49.59 50.55" +
            "Q49.59 47.93 50.55 45.83Q51.52 43.72 53.31 42.24Q55.1 40.76 57.62 39.97Q60.14 39.17 63.24 39.17" +
            "Q65.86 39.17 67.9 39.55Q69.93 39.93 71.59 40.66Q73.24 41.38 74.62 42.45Q76 43.52 77.31 44.83" +
            "L72.14 50Q70.55 48.34 68.34 47.24Q66.14 46.14 63.52 46.14Q60.62 46.14 59.34 47.17" +
            "Q58.07 48.21 58.07 49.86Q58.07 51.66 59.14 52.59Q60.21 53.52 62.76 53.93L66.41 54.41" +
            "Q78.07 56.07 78.07 65.03Q78.07 67.66 77 69.83Q75.93 72 74 73.55Q72.07 75.1 69.34 75.97" +
            "Q66.62 76.83 63.24 76.83Z"
    ),
    // t
    1 to addPathNodes(
        "M96.55 76Q92 76 89.62 73.62Q87.24 71.24 87.24 66.83V47.03H81.93V40H84.69Q86.69 40 87.41 39.07" +
            "Q88.14 38.14 88.14 36.28V30.14H96.07V40H103.45V47.03H96.07V68.97H102.9V76Z"
    ),
    // r
    0 to addPathNodes(
        "M111.1 76V40H119.93V47.45H120.28Q120.62 46 121.34 44.66Q122.07 43.31 123.24 42.28" +
            "Q124.41 41.24 126.03 40.62Q127.66 40 129.79 40H131.72V48.34H128.97Q124.48 48.34 122.21 49.66" +
            "Q119.93 50.97 119.93 53.93V76Z"
    ),
    // o
    0 to addPathNodes(
        "M222.32 76.83Q218.46 76.83 215.39 75.52Q212.32 74.21 210.15 71.72Q207.98 69.24 206.81 65.76" +
            "Q205.63 62.28 205.63 57.93Q205.63 53.59 206.81 50.14Q207.98 46.69 210.15 44.24" +
            "Q212.32 41.79 215.39 40.48Q218.46 39.17 222.32 39.17Q226.19 39.17 229.29 40.48" +
            "Q232.39 41.79 234.57 44.24Q236.74 46.69 237.91 50.14Q239.08 53.59 239.08 57.93" +
            "Q239.08 62.28 237.91 65.76Q236.74 69.24 234.57 71.72Q232.39 74.21 229.29 75.52" +
            "Q226.19 76.83 222.32 76.83ZM222.32 69.72Q225.84 69.72 227.84 67.59Q229.84 65.45 229.84 61.31" +
            "V54.62Q229.84 50.55 227.84 48.41Q225.84 46.28 222.32 46.28Q218.88 46.28 216.88 48.41" +
            "Q214.88 50.55 214.88 54.62V61.31Q214.88 65.45 216.88 67.59Q218.88 69.72 222.32 69.72Z"
    ),
    // s
    1 to addPathNodes(
        "M258.67 76.83Q253.5 76.83 249.98 75.07Q246.46 73.31 243.77 70.21L249.15 64.97" +
            "Q251.15 67.24 253.53 68.55Q255.91 69.86 259.02 69.86Q262.19 69.86 263.6 68.76" +
            "Q265.02 67.66 265.02 65.72Q265.02 64.14 264.02 63.21Q263.02 62.28 260.6 61.93L257.02 61.45" +
            "Q251.15 60.69 248.09 58.1Q245.02 55.52 245.02 50.55Q245.02 47.93 245.98 45.83" +
            "Q246.95 43.72 248.74 42.24Q250.53 40.76 253.05 39.97Q255.57 39.17 258.67 39.17" +
            "Q261.29 39.17 263.33 39.55Q265.36 39.93 267.02 40.66Q268.67 41.38 270.05 42.45" +
            "Q271.43 43.52 272.74 44.83L267.57 50Q265.98 48.34 263.77 47.24Q261.57 46.14 258.95 46.14" +
            "Q256.05 46.14 254.77 47.17Q253.5 48.21 253.5 49.86Q253.5 51.66 254.57 52.59" +
            "Q255.64 53.52 258.19 53.93L261.84 54.41Q273.5 56.07 273.5 65.03Q273.5 67.66 272.43 69.83" +
            "Q271.36 72 269.43 73.55Q267.5 75.1 264.77 75.97Q262.05 76.83 258.67 76.83Z"
    )
)

@Preview(showBackground = true)
@Composable
private fun AstraeosLogoPreview() {
    AstraeosLogo()
}
