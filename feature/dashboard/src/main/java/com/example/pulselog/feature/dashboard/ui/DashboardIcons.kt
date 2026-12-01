package com.example.pulselog.feature.dashboard.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.example.pulselog.core.model.HabitCategory

internal object DashboardIcons {

    val DashboardFilled: ImageVector by lazy {
        vectorIcon("DashboardFilled") {
            path(fill = SolidColor(Color.Black)) {
                // Top-left rounded rect
                moveTo(3f, 5f)
                quadTo(3f, 3f, 5f, 3f)
                horizontalLineTo(10f)
                quadTo(11f, 3f, 11f, 4f)
                verticalLineTo(10f)
                quadTo(11f, 11f, 10f, 11f)
                horizontalLineTo(4f)
                quadTo(3f, 11f, 3f, 10f)
                close()
                // Top-right rounded rect
                moveTo(13f, 4f)
                quadTo(13f, 3f, 14f, 3f)
                horizontalLineTo(19f)
                quadTo(21f, 3f, 21f, 5f)
                verticalLineTo(7f)
                quadTo(21f, 8f, 20f, 8f)
                horizontalLineTo(14f)
                quadTo(13f, 8f, 13f, 7f)
                close()
                // Bottom-right rounded rect
                moveTo(13f, 11f)
                quadTo(13f, 10f, 14f, 10f)
                horizontalLineTo(20f)
                quadTo(21f, 10f, 21f, 11f)
                verticalLineTo(19f)
                quadTo(21f, 21f, 19f, 21f)
                horizontalLineTo(14f)
                quadTo(13f, 21f, 13f, 20f)
                close()
                // Bottom-left rounded rect
                moveTo(3f, 14f)
                quadTo(3f, 13f, 4f, 13f)
                horizontalLineTo(10f)
                quadTo(11f, 13f, 11f, 14f)
                verticalLineTo(20f)
                quadTo(11f, 21f, 10f, 21f)
                horizontalLineTo(5f)
                quadTo(3f, 21f, 3f, 19f)
                close()
            }
        }
    }

    val JournalOutlined: ImageVector by lazy {
        vectorIcon("JournalOutlined") {
            strokePath {
                moveTo(5f, 4.5f)
                quadTo(5f, 3f, 6.5f, 3f)
                horizontalLineTo(17.5f)
                quadTo(19f, 3f, 19f, 4.5f)
                verticalLineTo(19.5f)
                quadTo(19f, 21f, 17.5f, 21f)
                horizontalLineTo(6.5f)
                quadTo(5f, 21f, 5f, 19.5f)
                close()
                moveTo(9f, 8f)
                horizontalLineTo(15f)
                moveTo(9f, 12f)
                horizontalLineTo(15f)
                moveTo(9f, 16f)
                horizontalLineTo(12.5f)
            }
        }
    }

    val InsightsOutlined: ImageVector by lazy {
        vectorIcon("InsightsOutlined") {
            strokePath {
                moveTo(4f, 19f)
                horizontalLineTo(20f)
                moveTo(7f, 16f)
                verticalLineTo(11f)
                moveTo(12f, 16f)
                verticalLineTo(7f)
                moveTo(17f, 16f)
                verticalLineTo(9f)
            }
        }
    }

    val Add: ImageVector by lazy {
        vectorIcon("Add") {
            strokePath(strokeWidth = 2.2f) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val Check: ImageVector by lazy {
        vectorIcon("Check") {
            strokePath(strokeWidth = 2.4f) {
                moveTo(5.5f, 12.5f)
                lineTo(10f, 17f)
                lineTo(18.5f, 7.5f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        vectorIcon("ChevronRight") {
            strokePath(strokeWidth = 2f) {
                moveTo(9.5f, 6.5f)
                lineTo(15f, 12f)
                lineTo(9.5f, 17.5f)
            }
        }
    }

    val Flame: ImageVector by lazy {
        vectorIcon("Flame") {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(12.6f, 2.4f)
                curveTo(12.9f, 5.2f, 15.8f, 6.7f, 17.5f, 9.4f)
                curveTo(19.1f, 11.9f, 18.8f, 15.7f, 16.6f, 18.2f)
                curveTo(15.3f, 19.7f, 13.7f, 20.5f, 12f, 20.5f)
                curveTo(8.3f, 20.5f, 5.5f, 17.7f, 5.5f, 13.8f)
                curveTo(5.5f, 11.2f, 6.8f, 8.9f, 8.6f, 7.4f)
                curveTo(8.5f, 9.1f, 9.3f, 10.3f, 10.3f, 10.8f)
                curveTo(9.8f, 8.0f, 10.7f, 4.9f, 12.6f, 2.4f)
                close()
            }
        }
    }

    val Trophy: ImageVector by lazy {
        vectorIcon("Trophy") {
            strokePath {
                moveTo(8f, 4f)
                horizontalLineTo(16f)
                verticalLineTo(10f)
                curveTo(16f, 12.5f, 14.2f, 14.3f, 12f, 14.3f)
                curveTo(9.8f, 14.3f, 8f, 12.5f, 8f, 10f)
                close()
                moveTo(8f, 6f)
                horizontalLineTo(5f)
                curveTo(4.4f, 6f, 4f, 6.5f, 4f, 7.2f)
                curveTo(4f, 9.4f, 5.5f, 11f, 8f, 11f)
                moveTo(16f, 6f)
                horizontalLineTo(19f)
                curveTo(19.6f, 6f, 20f, 6.5f, 20f, 7.2f)
                curveTo(20f, 9.4f, 18.5f, 11f, 16f, 11f)
                moveTo(12f, 14.5f)
                verticalLineTo(19f)
                moveTo(8.5f, 19.5f)
                horizontalLineTo(15.5f)
            }
        }
    }

    val Sparkles: ImageVector by lazy {
        vectorIcon("Sparkles") {
            path(fill = SolidColor(Color.Black)) {
                // Primary 4-point star
                moveTo(10.5f, 3.5f)
                lineTo(12.2f, 8.3f)
                lineTo(17f, 10f)
                lineTo(12.2f, 11.7f)
                lineTo(10.5f, 16.5f)
                lineTo(8.8f, 11.7f)
                lineTo(4f, 10f)
                lineTo(8.8f, 8.3f)
                close()
                // Secondary small star
                moveTo(18f, 14f)
                lineTo(18.9f, 16.4f)
                lineTo(21.3f, 17.3f)
                lineTo(18.9f, 18.2f)
                lineTo(18f, 20.6f)
                lineTo(17.1f, 18.2f)
                lineTo(14.7f, 17.3f)
                lineTo(17.1f, 16.4f)
                close()
            }
        }
    }

    val Heart: ImageVector by lazy {
        vectorIcon("Heart") {
            strokePath {
                moveTo(12f, 19.5f)
                curveTo(12f, 19.5f, 4.5f, 14.6f, 4.5f, 9.2f)
                curveTo(4.5f, 6.5f, 6.6f, 4.5f, 9.1f, 4.5f)
                curveTo(10.6f, 4.5f, 11.5f, 5.2f, 12f, 6.1f)
                curveTo(12.5f, 5.2f, 13.4f, 4.5f, 14.9f, 4.5f)
                curveTo(17.4f, 4.5f, 19.5f, 6.5f, 19.5f, 9.2f)
                curveTo(19.5f, 14.6f, 12f, 19.5f, 12f, 19.5f)
                close()
            }
        }
    }

    val Mindfulness: ImageVector by lazy {
        vectorIcon("Mindfulness") {
            strokePath {
                moveTo(12f, 4.5f)
                curveTo(14.8f, 7.2f, 15.5f, 10.6f, 12f, 14.5f)
                curveTo(8.5f, 10.6f, 9.2f, 7.2f, 12f, 4.5f)
                close()
                moveTo(5.5f, 11.5f)
                curveTo(8.5f, 11.2f, 10.8f, 12.6f, 12f, 15.5f)
                curveTo(9f, 16.2f, 6.3f, 14.7f, 5.5f, 11.5f)
                close()
                moveTo(18.5f, 11.5f)
                curveTo(15.5f, 11.2f, 13.2f, 12.6f, 12f, 15.5f)
                curveTo(15f, 16.2f, 17.7f, 14.7f, 18.5f, 11.5f)
                close()
                moveTo(7f, 19f)
                horizontalLineTo(17f)
            }
        }
    }

    val Productivity: ImageVector by lazy {
        vectorIcon("Productivity") {
            strokePath {
                moveTo(13.2f, 3.5f)
                lineTo(6f, 13.2f)
                horizontalLineTo(12f)
                lineTo(10.8f, 20.5f)
                lineTo(18f, 10.8f)
                horizontalLineTo(12f)
                close()
            }
        }
    }

    val Fitness: ImageVector by lazy {
        vectorIcon("Fitness") {
            strokePath {
                moveTo(3.5f, 12f)
                horizontalLineTo(7f)
                lineTo(9.2f, 7f)
                lineTo(12.2f, 17f)
                lineTo(15f, 9.5f)
                lineTo(17f, 12f)
                horizontalLineTo(20.5f)
            }
        }
    }

    val Learning: ImageVector by lazy {
        vectorIcon("Learning") {
            strokePath {
                moveTo(12f, 6.5f)
                curveTo(10f, 5.2f, 7f, 4.8f, 4f, 5.5f)
                verticalLineTo(17.5f)
                curveTo(7f, 16.8f, 10f, 17.2f, 12f, 18.5f)
                curveTo(14f, 17.2f, 17f, 16.8f, 20f, 17.5f)
                verticalLineTo(5.5f)
                curveTo(17f, 4.8f, 14f, 5.2f, 12f, 6.5f)
                close()
                moveTo(12f, 6.5f)
                verticalLineTo(18.5f)
            }
        }
    }

    val Other: ImageVector by lazy {
        vectorIcon("Other") {
            strokePath {
                moveTo(12f, 4f)
                lineTo(14.3f, 8.8f)
                lineTo(19.6f, 9.5f)
                lineTo(15.8f, 13.2f)
                lineTo(16.7f, 18.5f)
                lineTo(12f, 16f)
                lineTo(7.3f, 18.5f)
                lineTo(8.2f, 13.2f)
                lineTo(4.4f, 9.5f)
                lineTo(9.7f, 8.8f)
                close()
            }
        }
    }

    fun forCategory(category: HabitCategory): ImageVector = when (category) {
        HabitCategory.HEALTH -> Heart
        HabitCategory.MINDFULNESS -> Mindfulness
        HabitCategory.PRODUCTIVITY -> Productivity
        HabitCategory.FITNESS -> Fitness
        HabitCategory.LEARNING -> Learning
        HabitCategory.OTHER -> Other
    }

    private inline fun vectorIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    private inline fun ImageVector.Builder.strokePath(
        strokeWidth: Float = 1.9f,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }
}
