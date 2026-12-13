package com.example.wetteruhrwidget
import android.app.AlertDialog; import android.content.Context; import android.content.Intent; import android.graphics.PorterDuff; import android.graphics.drawable.Drawable
object WhiteAppIconHelper {
    fun white(d: Drawable?): Drawable? = d?.mutate()?.apply { setColorFilter(0xFFFFFFFF.toInt(), PorterDuff.Mode.SRC_IN) }
    fun appIcon(ctx: Context, pkg: String?, fallbackRes: Int): Drawable? {
        val raw = if (!pkg.isNullOrBlank()) runCatching { ctx.packageManager.getApplicationIcon(pkg) }.getOrNull() else ctx.getDrawable(fallbackRes)
        return white(raw)
    }
    fun launch(ctx: Context, pkg: String?) {
        if (pkg.isNullOrBlank()) return
        ctx.packageManager.getLaunchIntentForPackage(pkg)?.let { ctx.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
    fun pickApp(ctx: Context, onPick: (String) -> Unit) {
        val pm = ctx.packageManager
        val apps = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.loadLabel(pm).toString() to it.activityInfo.packageName }.distinctBy { it.second }.sortedBy { it.first.lowercase() }
        AlertDialog.Builder(ctx).setTitle("App wählen").setItems(apps.map { it.first }.toTypedArray()) { _, w -> onPick(apps[w].second) }.show()
    }
}
