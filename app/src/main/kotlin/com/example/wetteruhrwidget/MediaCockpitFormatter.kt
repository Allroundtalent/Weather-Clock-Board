package com.example.wetteruhrwidget
data class MediaLine(val artistTitle: String, val secondary: String)
object MediaCockpitFormatter {
    fun format(artist: String?, title: String?, secondary: String?, radioStation: String? = null): MediaLine {
        val a = artist?.trim().orEmpty(); val t = title?.trim().orEmpty(); val r = radioStation?.trim().orEmpty()
        val main = when { a.isNotEmpty() && t.isNotEmpty() -> "$a - $t"; t.isNotEmpty() -> t; r.isNotEmpty() -> r; a.isNotEmpty() -> a; else -> "Kein Titel" }
        val sub = when { r.isNotEmpty() && r != main -> r; else -> secondary?.trim().orEmpty() }
        return MediaLine(main, sub)
    }
}
