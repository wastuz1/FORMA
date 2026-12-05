package com.example.widgets

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.MainActivity
import com.example.R
import com.example.data.local.WidgetGlassStyle

data class WidgetGlassPalette(
    @DrawableRes val backgroundRes: Int,
    @DrawableRes val pillBgRes: Int,
    @DrawableRes val rowBgRes: Int,
    @DrawableRes val rowDoneBgRes: Int,
    @DrawableRes val checkUncheckedBgRes: Int,
    @DrawableRes val checkHabitCheckedBgRes: Int,
    @DrawableRes val checkTodoCheckedBgRes: Int,
    val isLightSurface: Boolean,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentTerracotta: Color,
    val accentSage: Color,
    val accentOchre: Color,
    val checkEmptyBg: Color,
    val ringTrack: Color,
    val heatmapLevels: List<Color>,
)

object WidgetGlassPalettes {

    fun resolve(style: WidgetGlassStyle): WidgetGlassPalette {
        return when (style) {
            WidgetGlassStyle.CLEAR -> WidgetGlassPalette(
                backgroundRes = R.drawable.bg_widget_liquid_clear,
                pillBgRes = R.drawable.bg_widget_pill_light,
                rowBgRes = R.drawable.bg_widget_row_light,
                rowDoneBgRes = R.drawable.bg_widget_row_done_light,
                checkUncheckedBgRes = R.drawable.bg_widget_check_unchecked_light,
                checkHabitCheckedBgRes = R.drawable.bg_widget_check_checked_habit,
                checkTodoCheckedBgRes = R.drawable.bg_widget_check_checked_todo,
                isLightSurface = false,
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFFE5DFD9),
                accentTerracotta = Color(0xFFEF8264),
                accentSage = Color(0xFF7BC48D),
                accentOchre = Color(0xFFF2BE5C),
                checkEmptyBg = Color(0x3DFFFFFF),
                ringTrack = Color(0x4DFFFFFF),
                heatmapLevels = listOf(
                    Color(0x2EFFFFFF),
                    Color(0x66EF8264),
                    Color(0x99EF8264),
                    Color(0xCC7BC48D),
                    Color(0xFF7BC48D),
                ),
            )

            WidgetGlassStyle.FROST_LIGHT -> WidgetGlassPalette(
                backgroundRes = R.drawable.bg_widget_liquid_frost,
                pillBgRes = R.drawable.bg_widget_pill_dark,
                rowBgRes = R.drawable.bg_widget_row_dark,
                rowDoneBgRes = R.drawable.bg_widget_row_done_dark,
                checkUncheckedBgRes = R.drawable.bg_widget_check_unchecked_dark,
                checkHabitCheckedBgRes = R.drawable.bg_widget_check_checked_habit,
                checkTodoCheckedBgRes = R.drawable.bg_widget_check_checked_todo,
                isLightSurface = true,
                textPrimary = Color(0xFF1F1B18),
                textSecondary = Color(0xFF5D534B),
                accentTerracotta = Color(0xFFC2593F),
                accentSage = Color(0xFF4B7355),
                accentOchre = Color(0xFFC88A2B),
                checkEmptyBg = Color(0x221F1B18),
                ringTrack = Color(0x261F1B18),
                heatmapLevels = listOf(
                    Color(0x201F1B18),
                    Color(0x4DC2593F),
                    Color(0x88C2593F),
                    Color(0xB84B7355),
                    Color(0xFF4B7355),
                ),
            )

            WidgetGlassStyle.SMOKED_DARK -> WidgetGlassPalette(
                backgroundRes = R.drawable.bg_widget_liquid_dark,
                pillBgRes = R.drawable.bg_widget_pill_light,
                rowBgRes = R.drawable.bg_widget_row_light,
                rowDoneBgRes = R.drawable.bg_widget_row_done_light,
                checkUncheckedBgRes = R.drawable.bg_widget_check_unchecked_light,
                checkHabitCheckedBgRes = R.drawable.bg_widget_check_checked_habit,
                checkTodoCheckedBgRes = R.drawable.bg_widget_check_checked_todo,
                isLightSurface = false,
                textPrimary = Color(0xFFFBF8F3),
                textSecondary = Color(0xFFCFC6BC),
                accentTerracotta = Color(0xFFEB7D5F),
                accentSage = Color(0xFF74B383),
                accentOchre = Color(0xFFE8B04F),
                checkEmptyBg = Color(0x33FFFFFF),
                ringTrack = Color(0x3DFFFFFF),
                heatmapLevels = listOf(
                    Color(0x26FFFFFF),
                    Color(0x5CEB7D5F),
                    Color(0x99EB7D5F),
                    Color(0xCC74B383),
                    Color(0xFF74B383),
                ),
            )

            WidgetGlassStyle.WARM_TINT -> WidgetGlassPalette(
                backgroundRes = R.drawable.bg_widget_liquid_warm,
                pillBgRes = R.drawable.bg_widget_pill_dark,
                rowBgRes = R.drawable.bg_widget_row_dark,
                rowDoneBgRes = R.drawable.bg_widget_row_done_dark,
                checkUncheckedBgRes = R.drawable.bg_widget_check_unchecked_dark,
                checkHabitCheckedBgRes = R.drawable.bg_widget_check_checked_habit,
                checkTodoCheckedBgRes = R.drawable.bg_widget_check_checked_todo,
                isLightSurface = true,
                textPrimary = Color(0xFF231C18),
                textSecondary = Color(0xFF6B5B51),
                accentTerracotta = Color(0xFFC2593F),
                accentSage = Color(0xFF4B7355),
                accentOchre = Color(0xFFC88A2B),
                checkEmptyBg = Color(0x24C2593F),
                ringTrack = Color(0x29C2593F),
                heatmapLevels = listOf(
                    Color(0x249E7D6A),
                    Color(0x55C2593F),
                    Color(0x99C2593F),
                    Color(0xBF4B7355),
                    Color(0xFF4B7355),
                ),
            )
        }
    }

    fun renderProgressRingBitmap(
        fraction: Float,
        sizePx: Int = 112,
        strokeWidthPx: Float = 13f,
        activeColor: Color,
        trackColor: Color,
    ): Bitmap {
        val clamped = fraction.coerceIn(0f, 1f)
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val pad = strokeWidthPx / 2f + 2f
        val rect = RectF(pad, pad, sizePx - pad, sizePx - pad)

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx
            color = trackColor.toArgb()
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawArc(rect, 0f, 360f, false, trackPaint)

        if (clamped > 0.005f) {
            val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokeWidthPx
                color = activeColor.toArgb()
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawArc(rect, -90f, clamped * 360f, false, activePaint)
        }
        return bitmap
    }

    fun openAppIntent(context: Context, openQuickAddTodo: Boolean = false): Intent {
        return Intent(context, MainActivity::class.java).apply {
            action = if (openQuickAddTodo) ACTION_QUICK_ADD_TODO else ACTION_OPEN_TODAY
            putExtra(EXTRA_QUICK_ADD_TODO, openQuickAddTodo)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
    }

    const val ACTION_OPEN_TODAY = "com.example.widgets.ACTION_OPEN_TODAY"
    const val ACTION_QUICK_ADD_TODO = "com.example.widgets.ACTION_QUICK_ADD_TODO"
    const val EXTRA_QUICK_ADD_TODO = "extra_quick_add_todo"
}
