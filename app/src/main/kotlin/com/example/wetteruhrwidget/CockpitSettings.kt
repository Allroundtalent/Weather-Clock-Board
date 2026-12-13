package com.example.wetteruhrwidget
import android.content.Context
class CockpitSettings(context: Context) {
    private val p = context.getSharedPreferences("wetteruhrwidget_settings", Context.MODE_PRIVATE)
    var lang: String get() = p.getString("lang", "DE") ?: "DE"; set(v) = p.edit().putString("lang", v).apply()
    var useCelsius: Boolean get() = celsius; set(v) { celsius = v }
    var celsius: Boolean get() = p.getBoolean("celsius", true); set(v) = p.edit().putBoolean("celsius", v).apply()
    fun favPkg(i: Int): String? = p.getString("fav_$i", null)
    fun setFavPkg(i: Int, pkg: String?) = p.edit().putString("fav_$i", pkg).apply()
}
