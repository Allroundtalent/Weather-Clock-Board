package com.example.wetteruhrwidget
import android.content.Context; import android.content.Intent; import kotlin.math.roundToInt
object CockpitHelpers {
    fun tempText(c: Double, useCelsius: Boolean): String {
        val v = if (useCelsius) c else (c * 9.0 / 5.0 + 32.0)
        return "${v.roundToInt()}°${if (useCelsius) "C" else "F"}"
    }
    fun openAndroidAuto(ctx: Context) {
        val intent = ctx.packageManager.getLaunchIntentForPackage("com.google.android.projection.gearhead")
            ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
