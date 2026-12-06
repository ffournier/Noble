package com.noble.browser.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Crisp 24x24 2dp-stroke Lucide-style vector icons for Noble Browser.
 */
object LucideIcons {

    private fun lucideIcon(name: String, builder: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(builder).build()

    private val stroke = SolidColor(Color.Black)

    val Shield: ImageVector by lazy {
        lucideIcon("lucide_shield") {
            path(
                stroke = stroke,
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20f, 13f)
                curveTo(20f, 18f, 16.5f, 20.5f, 12.34f, 21.95f)
                curveTo(12.12f, 22.02f, 11.88f, 22.02f, 11.66f, 21.95f)
                curveTo(7.5f, 20.5f, 4f, 18f, 4f, 13f)
                verticalLineTo(6f)
                curveTo(4f, 5.45f, 4.45f, 5f, 5f, 5f)
                curveTo(7f, 5f, 9.5f, 3.8f, 11.24f, 2.28f)
                curveTo(11.68f, 1.91f, 12.32f, 1.91f, 12.76f, 2.28f)
                curveTo(14.51f, 3.81f, 17f, 5f, 19f, 5f)
                curveTo(19.55f, 5f, 20f, 5.45f, 20f, 6f)
                close()
            }
        }
    }

    val Lock: ImageVector by lazy {
        lucideIcon("lucide_lock") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 11f)
                horizontalLineTo(19f)
                arcTo(2f, 2f, 0f, false, true, 21f, 13f)
                verticalLineTo(20f)
                arcTo(2f, 2f, 0f, false, true, 19f, 22f)
                horizontalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 3f, 20f)
                verticalLineTo(13f)
                arcTo(2f, 2f, 0f, false, true, 5f, 11f)
                close()
                moveTo(7f, 11f)
                verticalLineTo(7f)
                arcTo(5f, 5f, 0f, false, true, 17f, 7f)
                verticalLineTo(11f)
            }
        }
    }

    val Globe: ImageVector by lazy {
        lucideIcon("lucide_globe") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(22f, 12f)
                arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                close()
                moveTo(12f, 2f)
                arcTo(14.5f, 14.5f, 0f, false, false, 12f, 22f)
                arcTo(14.5f, 14.5f, 0f, false, false, 12f, 2f)
                moveTo(2f, 12f)
                horizontalLineTo(22f)
            }
        }
    }

    val Search: ImageVector by lazy {
        lucideIcon("lucide_search") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19f, 11f)
                arcTo(8f, 8f, 0f, true, true, 3f, 11f)
                arcTo(8f, 8f, 0f, true, true, 19f, 11f)
                close()
                moveTo(21f, 21f)
                lineTo(16.66f, 16.66f)
            }
        }
    }

    val ArrowLeft: ImageVector by lazy {
        lucideIcon("lucide_arrow_left") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 19f)
                lineTo(5f, 12f)
                lineTo(12f, 5f)
                moveTo(19f, 12f)
                horizontalLineTo(5f)
            }
        }
    }

    val ArrowRight: ImageVector by lazy {
        lucideIcon("lucide_arrow_right") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 12f)
                horizontalLineTo(19f)
                moveTo(12f, 5f)
                lineTo(19f, 12f)
                lineTo(12f, 19f)
            }
        }
    }

    val RotateCw: ImageVector by lazy {
        lucideIcon("lucide_rotate_cw") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, true, true, 18.36f, 5.64f)
                lineTo(21f, 8f)
                moveTo(21f, 3f)
                verticalLineTo(8f)
                horizontalLineTo(16f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        lucideIcon("lucide_plus") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 12f)
                horizontalLineTo(19f)
                moveTo(12f, 5f)
                verticalLineTo(19f)
            }
        }
    }

    val X: ImageVector by lazy {
        lucideIcon("lucide_x") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 6f)
                lineTo(6f, 18f)
                moveTo(6f, 6f)
                lineTo(18f, 18f)
            }
        }
    }

    val MoreHorizontal: ImageVector by lazy {
        lucideIcon("lucide_more_horizontal") {
            path(stroke = stroke, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 12f)
                horizontalLineTo(12.01f)
                moveTo(19f, 12f)
                horizontalLineTo(19.01f)
                moveTo(5f, 12f)
                horizontalLineTo(5.01f)
            }
        }
    }

    val Layers: ImageVector by lazy {
        lucideIcon("lucide_layers") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 2f)
                lineTo(2f, 7f)
                lineTo(12f, 12f)
                lineTo(22f, 7f)
                close()
                moveTo(2f, 17f)
                lineTo(12f, 22f)
                lineTo(22f, 17f)
                moveTo(2f, 12f)
                lineTo(12f, 17f)
                lineTo(22f, 12f)
            }
        }
    }

    val Bookmark: ImageVector by lazy {
        lucideIcon("lucide_bookmark") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(19f, 21f)
                lineTo(12f, 17f)
                lineTo(5f, 21f)
                verticalLineTo(5f)
                arcTo(2f, 2f, 0f, false, true, 7f, 3f)
                horizontalLineTo(17f)
                arcTo(2f, 2f, 0f, false, true, 19f, 5f)
                close()
            }
        }
    }

    val History: ImageVector by lazy {
        lucideIcon("lucide_history") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 12f)
                arcTo(9f, 9f, 0f, true, false, 5.64f, 5.64f)
                lineTo(3f, 8f)
                moveTo(3f, 3f)
                verticalLineTo(8f)
                horizontalLineTo(8f)
                moveTo(12f, 7f)
                verticalLineTo(12f)
                lineTo(16f, 14f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        lucideIcon("lucide_settings") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 15f)
                arcTo(3f, 3f, 0f, true, true, 12f, 9f)
                arcTo(3f, 3f, 0f, true, true, 12f, 15f)
                close()
                moveTo(19.4f, 15f)
                lineTo(21f, 16.5f)
                lineTo(19.5f, 19.5f)
                lineTo(17.4f, 18.8f)
                lineTo(15.6f, 19.8f)
                lineTo(15f, 22f)
                horizontalLineTo(9f)
                lineTo(8.4f, 19.8f)
                lineTo(6.6f, 18.8f)
                lineTo(4.5f, 19.5f)
                lineTo(3f, 16.5f)
                lineTo(4.6f, 15f)
                verticalLineTo(9f)
                lineTo(3f, 7.5f)
                lineTo(4.5f, 4.5f)
                lineTo(6.6f, 5.2f)
                lineTo(8.4f, 4.2f)
                lineTo(9f, 2f)
                horizontalLineTo(15f)
                lineTo(15.6f, 4.2f)
                lineTo(17.4f, 5.2f)
                lineTo(19.5f, 4.5f)
                lineTo(21f, 7.5f)
                lineTo(19.4f, 9f)
                close()
            }
        }
    }

    val EyeOff: ImageVector by lazy {
        lucideIcon("lucide_eye_off") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(10.73f, 5.08f)
                arcTo(10.7f, 10.7f, 0f, false, true, 21f, 12f)
                arcTo(10.7f, 10.7f, 0f, false, true, 17.6f, 15.8f)
                moveTo(6.61f, 6.61f)
                arcTo(10.7f, 10.7f, 0f, false, false, 3f, 12f)
                arcTo(10.7f, 10.7f, 0f, false, false, 14f, 18.8f)
                moveTo(2f, 2f)
                lineTo(22f, 22f)
            }
        }
    }

    val Share2: ImageVector by lazy {
        lucideIcon("lucide_share_2") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 8f)
                arcTo(3f, 3f, 0f, true, true, 18f, 2f)
                arcTo(3f, 3f, 0f, true, true, 18f, 8f)
                close()
                moveTo(6f, 15f)
                arcTo(3f, 3f, 0f, true, true, 6f, 9f)
                arcTo(3f, 3f, 0f, true, true, 6f, 15f)
                close()
                moveTo(18f, 22f)
                arcTo(3f, 3f, 0f, true, true, 18f, 16f)
                arcTo(3f, 3f, 0f, true, true, 18f, 22f)
                close()
                moveTo(8.59f, 13.51f)
                lineTo(15.42f, 17.49f)
                moveTo(15.41f, 6.51f)
                lineTo(8.59f, 10.49f)
            }
        }
    }

    val Monitor: ImageVector by lazy {
        lucideIcon("lucide_monitor") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(2f, 3f)
                horizontalLineTo(22f)
                arcTo(2f, 2f, 0f, false, true, 24f, 5f)
                verticalLineTo(15f)
                arcTo(2f, 2f, 0f, false, true, 22f, 17f)
                horizontalLineTo(2f)
                close()
                moveTo(8f, 21f)
                horizontalLineTo(16f)
                moveTo(12f, 17f)
                verticalLineTo(21f)
            }
        }
    }

    val Trash2: ImageVector by lazy {
        lucideIcon("lucide_trash_2") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 6f)
                horizontalLineTo(21f)
                moveTo(19f, 6f)
                verticalLineTo(20f)
                arcTo(2f, 2f, 0f, false, true, 17f, 22f)
                horizontalLineTo(7f)
                arcTo(2f, 2f, 0f, false, true, 5f, 20f)
                verticalLineTo(6f)
                moveTo(8f, 6f)
                verticalLineTo(4f)
                arcTo(2f, 2f, 0f, false, true, 10f, 2f)
                horizontalLineTo(14f)
                arcTo(2f, 2f, 0f, false, true, 16f, 4f)
                verticalLineTo(6f)
            }
        }
    }

    val Pin: ImageVector by lazy {
        lucideIcon("lucide_pin") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 17f)
                verticalLineTo(22f)
                moveTo(9f, 10.76f)
                arcTo(2f, 2f, 0f, false, true, 7.89f, 12.55f)
                lineTo(6.11f, 13.45f)
                arcTo(2f, 2f, 0f, false, false, 5f, 15.24f)
                verticalLineTo(16f)
                arcTo(1f, 1f, 0f, false, false, 6f, 17f)
                horizontalLineTo(18f)
                arcTo(1f, 1f, 0f, false, false, 19f, 16f)
                verticalLineTo(15.24f)
                arcTo(2f, 2f, 0f, false, false, 17.89f, 13.45f)
                lineTo(16.11f, 12.55f)
                arcTo(2f, 2f, 0f, false, true, 15f, 10.76f)
                verticalLineTo(7f)
                arcTo(1f, 1f, 0f, false, true, 16f, 6f)
                arcTo(2f, 2f, 0f, false, false, 16f, 2f)
                horizontalLineTo(8f)
                arcTo(2f, 2f, 0f, false, false, 8f, 6f)
                arcTo(1f, 1f, 0f, false, true, 9f, 7f)
                close()
            }
        }
    }

    val ChevronUp: ImageVector by lazy {
        lucideIcon("lucide_chevron_up") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 15f)
                lineTo(12f, 9f)
                lineTo(6f, 15f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        lucideIcon("lucide_chevron_down") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        lucideIcon("lucide_sparkles") {
            path(stroke = stroke, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                lineTo(13.8f, 8.2f)
                lineTo(19f, 10f)
                lineTo(13.8f, 11.8f)
                lineTo(12f, 17f)
                lineTo(10.2f, 11.8f)
                lineTo(5f, 10f)
                lineTo(10.2f, 8.2f)
                close()
            }
        }
    }
}
