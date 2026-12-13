package com.example.wetteruhrwidget

import android.content.ComponentName
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Bundle
import android.provider.Settings
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import kotlinx.coroutines.*
import com.google.android.material.button.MaterialButton

class MainActivity : ComponentActivity() {
    private lateinit var settings: CockpitSettings
    private var activeController: MediaController? = null
    private val uiScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            findViewById<TextView>(R.id.tvLang)?.text = settings.lang
        renderMedia(activeController)
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            findViewById<TextView>(R.id.tvLang)?.text = settings.lang
        renderMedia(activeController)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settings = CockpitSettings(this)
        setContentView(R.layout.activity_main)

        findViewById<ImageButton>(R.id.btnMediaPrev)?.setOnClickListener { onMedia("PREV") }
        findViewById<ImageButton>(R.id.btnMediaPlayPause)?.setOnClickListener { onMedia("TOGGLE") }
        findViewById<ImageButton>(R.id.btnMediaNext)?.setOnClickListener { onMedia("NEXT") }
        findViewById<MaterialButton>(R.id.btnLaunchAndroidAuto)?.setOnClickListener {
            CockpitHelpers.openAndroidAuto(this)
        }

        bindFavs()
        findViewById<TextView>(R.id.tvTemperature)?.apply {
            setOnClickListener { settings.useCelsius = !settings.useCelsius; render() }
            setOnLongClickListener { settings.lang = if (settings.lang == "DE") "EN" else "DE"; render(); true }
        }
        refreshMediaSession()
    }

    override fun onStart() {
        super.onStart()
        refreshMediaSession()
    }

    override fun onDestroy() {
        uiScope.cancel()
        activeController?.unregisterCallback(controllerCallback)
        activeController = null
        super.onDestroy()
    }

    private fun bindFavs() {
        val bar = findViewById<LinearLayout>(R.id.favoritesIconsContainer) ?: return
        bar.removeAllViews()
        val fallbacks = listOf(
            R.drawable.ic_fav_home,
            R.drawable.ic_fav_music,
            R.drawable.ic_fav_map,
            R.drawable.ic_fav_weather,
            R.drawable.ic_fav_plus
        )
        val sz = (44 * resources.displayMetrics.density).toInt()
        val gap = (14 * resources.displayMetrics.density).toInt()
        fallbacks.forEachIndexed { i, fb ->
            val pkg = settings.favPkg(i)
            val b = ImageButton(this).apply {
                layoutParams = LinearLayout.LayoutParams(sz, sz).apply { if (i > 0) marginStart = gap }
                background = null
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageDrawable(WhiteAppIconHelper.appIcon(this@MainActivity, pkg, fb))
                setOnClickListener {
                    val cur = settings.favPkg(i)
                    if (cur.isNullOrBlank()) openPicker(i) else WhiteAppIconHelper.launch(this@MainActivity, cur)
                }
                setOnLongClickListener {
                    openPicker(i)
                    true
                }
            }
            bar.addView(b)
        }
    }

    private fun openPicker(i: Int) {
        WhiteAppIconHelper.pickApp(this) { pkg ->
            settings.setFavPkg(i, pkg)
            bindFavs()
        }
    }

    private fun refreshMediaSession() {
        activeController?.unregisterCallback(controllerCallback)
        activeController = null

        val listenerComponent = ComponentName(this, CockpitNotificationListener::class.java)
        val mgr = getSystemService(MediaSessionManager::class.java)
        val controllers = runCatching { mgr?.getActiveSessions(listenerComponent) }.getOrNull().orEmpty()
        val controller = controllers.firstOrNull()

        if (controller != null) {
            activeController = controller
            controller.registerCallback(controllerCallback)
            renderMedia(controller)
        } else {
            showDemo()
        }
    }

    private fun onMedia(a: String) {
        val controller = activeController ?: run {
            refreshMediaSession()
            activeController
        }
        val controls = controller?.transportControls
        if (controls == null) {
            if (!isNotificationListenerEnabled()) {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            return
        }
        when (a) {
            "PREV" -> controls.skipToPrevious()
            "NEXT" -> controls.skipToNext()
            "TOGGLE" -> {
                val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
                if (playing) controls.pause() else controls.play()
            }
        }
    }

    private fun isNotificationListenerEnabled(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
        val comp = ComponentName(this, CockpitNotificationListener::class.java)
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == comp }
    }

    private fun renderMedia(controller: MediaController?) {
        val meta = controller?.metadata
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
        val album = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM)

        if (title.isNullOrBlank() && artist.isNullOrBlank() && album.isNullOrBlank()) {
            showDemo()
            return
        }

        val line = MediaCockpitFormatter.format(artist, title, album, lang = settings.lang)
        findViewById<TextView>(R.id.tvTrackArtistTitle)?.text = line.artistTitle
        findViewById<TextView>(R.id.tvStationOrAlbum)?.text = line.secondary

        val artwork = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val coverView = findViewById<ImageView>(R.id.ivCoverArt)
        if (artwork != null) {
            coverView?.setImageBitmap(artwork)
        } else {
            coverView?.setImageDrawable(null)
        }

        val isPlaying = controller?.playbackState?.state == PlaybackState.STATE_PLAYING
        val playBtn = findViewById<ImageButton>(R.id.btnMediaPlayPause)
        playBtn?.setImageResource(
            if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        )
    }

    private fun renderWeather() {
        val c = settings.weatherCity ?: "Großalmerode"
        findViewById<TextView>(R.id.tvTemperature)?.text = CockpitHelpers.tempText(settings.weatherTempC ?: 14.0, settings.useCelsius)
        findViewById<TextView>(R.id.tvCity)?.text = c
        if (System.currentTimeMillis() - settings.weatherUpdatedAt > 900_000L) uiScope.launch {
            val s = OpenMeteoClient.fetch(51.2536, 9.8031, c) ?: return@launch
            settings.weatherTempC = s.tempC; settings.weatherCode = s.weatherCode; settings.weatherCity = s.city ?: c; settings.weatherUpdatedAt = System.currentTimeMillis()
            findViewById<TextView>(R.id.tvTemperature)?.text = CockpitHelpers.tempText(s.tempC, settings.useCelsius)
            findViewById<TextView>(R.id.tvCity)?.text = settings.weatherCity ?: c
        }
    }
    private fun render() { renderWeather(); findViewById<TextView>(R.id.tvLang)?.text = settings.lang; renderMedia(activeController) }

    private fun showDemo() {
        findViewById<TextView>(R.id.tvLang)?.text = settings.lang
        val m = MediaCockpitFormatter.format("Kontra K", "Kampfgeist", "Radio / Album", lang = settings.lang)
        findViewById<TextView>(R.id.tvTrackArtistTitle)?.text = m.artistTitle
        findViewById<TextView>(R.id.tvStationOrAlbum)?.text = m.secondary
        findViewById<ImageView>(R.id.ivCoverArt)?.setImageDrawable(null)
        findViewById<ImageButton>(R.id.btnMediaPlayPause)?.setImageResource(android.R.drawable.ic_media_play)
        findViewById<TextView>(R.id.tvTemperature)?.text = CockpitHelpers.tempText(14.0, settings.useCelsius)
    }
}
