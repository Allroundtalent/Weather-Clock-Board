package com.example.wetteruhrwidget
data class MediaLine(val artistTitle: String, val secondary: String)
object MediaCockpitFormatter {
    fun format(artist: String?, title: String?, secondary: String?, radioStation: String? = null, lang: String = "DE"): MediaLine {
        val a = artist?.trim().orEmpty(); val t = title?.trim().orEmpty(); val r = radioStation?.trim().orEmpty()
        val emptyLabel = if (lang.equals("EN", true)) "No Title" else "Kein Titel"
        val main = when { a.isNotEmpty() && t.isNotEmpty() -> "$a - $t"; t.isNotEmpty() -> t; r.isNotEmpty() -> r; a.isNotEmpty() -> a; else -> emptyLabel }
        val sub = when { r.isNotEmpty() && r != main -> r; else -> secondary?.trim().orEmpty() }
        return MediaLine(main, sub)
    }
}
