package com.example.wetteruhrwidget
import android.content.Context
class CockpitSettings(context: Context) {
    private val p = context.getSharedPreferences("wetteruhrwidget_settings", Context.MODE_PRIVATE)
    var lang: String get() = p.getString("lang", "DE") ?: "DE"; set(v) = p.edit().putString("lang", v).apply()
    var useCelsius: Boolean get() = celsius; set(v) { celsius = v }
    var celsius: Boolean get() = p.getBoolean("celsius", true); set(v) = p.edit().putBoolean("celsius", v).apply()
    var weatherTempC: Double? get() = if (p.contains("weather_temp_c")) p.getFloat("weather_temp_c", 0f).toDouble() else null; set(v) { if (v == null) p.edit().remove("weather_temp_c").apply() else p.edit().putFloat("weather_temp_c", v.toFloat()).apply() }
    var weatherCode: Int? get() = if (p.contains("weather_code")) p.getInt("weather_code", 0) else null; set(v) { if (v == null) p.edit().remove("weather_code").apply() else p.edit().putInt("weather_code", v).apply() }
    var weatherCity: String? get() = p.getString("weather_city", null); set(v) = p.edit().putString("weather_city", v).apply()
    var weatherUpdatedAt: Long get() = p.getLong("weather_updated_at", 0L); set(v) = p.edit().putLong("weather_updated_at", v).apply()
    fun favPkg(i: Int): String? = p.getString("fav_$i", null)
    fun setFavPkg(i: Int, pkg: String?) = p.edit().putString("fav_$i", pkg).apply()
}
