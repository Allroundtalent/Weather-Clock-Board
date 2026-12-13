package com.example.wetteruhrwidget
import android.os.Bundle; import android.widget.*; import androidx.activity.ComponentActivity
import com.google.android.material.button.MaterialButton
class MainActivity : ComponentActivity() {
    private lateinit var settings: CockpitSettings
    override fun onCreate(s: Bundle?) {
        super.onCreate(s); settings = CockpitSettings(this); setContentView(R.layout.activity_main)
        findViewById<ImageButton>(R.id.btnMediaPrev)?.setOnClickListener { onMedia("PREV") }
        findViewById<ImageButton>(R.id.btnMediaPlayPause)?.setOnClickListener { onMedia("TOGGLE") }
        findViewById<ImageButton>(R.id.btnMediaNext)?.setOnClickListener { onMedia("NEXT") }
        findViewById<MaterialButton>(R.id.btnLaunchAndroidAuto)?.setOnClickListener { CockpitHelpers.openAndroidAuto(this) }
        bindFavs(); showDemo()
    }
    private fun bindFavs() {
        val bar = findViewById<LinearLayout>(R.id.favoritesIconsContainer) ?: return; bar.removeAllViews()
        val fallbacks = listOf(R.drawable.ic_fav_home, R.drawable.ic_fav_music, R.drawable.ic_fav_map, R.drawable.ic_fav_weather, R.drawable.ic_fav_plus)
        val sz = (44 * resources.displayMetrics.density).toInt(); val gap = (14 * resources.displayMetrics.density).toInt()
        fallbacks.forEachIndexed { i, fb ->
            val pkg = settings.favPkg(i)
            val b = ImageButton(this).apply {
                layoutParams = LinearLayout.LayoutParams(sz, sz).apply { if (i > 0) marginStart = gap }
                background = null; scaleType = ImageView.ScaleType.FIT_CENTER
                setImageDrawable(WhiteAppIconHelper.appIcon(this@MainActivity, pkg, fb))
                setOnClickListener { val cur = settings.favPkg(i); if (cur.isNullOrBlank()) openPicker(i) else WhiteAppIconHelper.launch(this@MainActivity, cur) }
                setOnLongClickListener { openPicker(i); true }
            }; bar.addView(b)
        }
    }
    private fun openPicker(i: Int) { WhiteAppIconHelper.pickApp(this) { pkg -> settings.setFavPkg(i, pkg); bindFavs() } }
    private fun onMedia(a: String) {}
    private fun showDemo() {
        val m = MediaCockpitFormatter.format("Kontra K", "Kampfgeist", "Radio / Album")
        findViewById<TextView>(R.id.tvTrackArtistTitle)?.text = m.artistTitle
        findViewById<TextView>(R.id.tvStationOrAlbum)?.text = m.secondary
        findViewById<TextView>(R.id.tvTemperature)?.text = CockpitHelpers.tempText(14.0, settings.useCelsius)
    }
}
