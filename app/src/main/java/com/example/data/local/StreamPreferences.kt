package com.example.data.local

import android.content.Context
import com.example.data.model.LogoSlotConfig
import com.example.data.model.OverlayPosition
import com.example.data.model.StreamDestination
import com.example.data.model.StreamSettings
import com.example.data.model.VideoQualityPreset

class StreamPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): StreamSettings {
        val destinationName = prefs.getString(KEY_DEST, StreamDestination.FACEBOOK.name)
        val destination = StreamDestination.entries.firstOrNull { it.name == destinationName }
            ?: StreamDestination.FACEBOOK
        val qualityName = prefs.getString(KEY_QUALITY, VideoQualityPreset.HD_720P.name)
        val quality = VideoQualityPreset.entries.firstOrNull { it.name == qualityName }
            ?: VideoQualityPreset.HD_720P
        val posName = prefs.getString(KEY_OVERLAY_POS, OverlayPosition.BOTTOM.name)
        val pos = OverlayPosition.entries.firstOrNull { it.name == posName }
            ?: OverlayPosition.BOTTOM

        return StreamSettings(
            destination = destination,
            serverUrl = prefs.getString(KEY_SERVER_URL, destination.defaultServerUrl)
                ?: destination.defaultServerUrl,
            streamKey = prefs.getString(KEY_STREAM_KEY, "") ?: "",
            quality = quality,
            fps = prefs.getInt(KEY_FPS, 30),
            bitrateKbps = prefs.getInt(KEY_BITRATE, quality.defaultBitrateKbps),
            tournamentTitle = prefs.getString(KEY_TOURNAMENT, "স্থানীয় চ্যাম্পিয়নশিপ কাপ")
                ?: "স্থানীয় চ্যাম্পিয়নশিপ কাপ",
            channelName = prefs.getString(KEY_CHANNEL, "খেলা লাইভ") ?: "খেলা লাইভ",
            showTickerOnStream = prefs.getBoolean(KEY_SHOW_TICKER, true),
            overlayPosition = pos,
            logoTopLeft = LogoSlotConfig(
                filePath = prefs.getString(KEY_LOGO_TL_PATH, "") ?: "",
                enabled = prefs.getBoolean(KEY_LOGO_TL_ENABLED, true),
                label = "বাম কর্নার"
            ),
            logoTopRight = LogoSlotConfig(
                filePath = prefs.getString(KEY_LOGO_TR_PATH, "") ?: "",
                enabled = prefs.getBoolean(KEY_LOGO_TR_ENABLED, true),
                label = "ডান কর্নার"
            ),
            logoThird = LogoSlotConfig(
                filePath = prefs.getString(KEY_LOGO_3_PATH, "") ?: "",
                enabled = prefs.getBoolean(KEY_LOGO_3_ENABLED, true),
                label = "৩য় স্পনসর লোগো"
            ),
            logoSizeScale = prefs.getFloat(KEY_LOGO_SCALE, 1.0f).coerceIn(0.7f, 1.5f),
            showLogoBackdrop = prefs.getBoolean(KEY_LOGO_BACKDROP, true),
            showLogosOnStream = prefs.getBoolean(KEY_SHOW_LOGOS, true)
        )
    }

    fun save(settings: StreamSettings) {
        prefs.edit()
            .putString(KEY_DEST, settings.destination.name)
            .putString(KEY_SERVER_URL, settings.serverUrl.trim())
            .putString(KEY_STREAM_KEY, settings.streamKey.trim())
            .putString(KEY_QUALITY, settings.quality.name)
            .putInt(KEY_FPS, settings.fps)
            .putInt(KEY_BITRATE, settings.bitrateKbps)
            .putString(KEY_TOURNAMENT, settings.tournamentTitle.trim())
            .putString(KEY_CHANNEL, settings.channelName.trim())
            .putBoolean(KEY_SHOW_TICKER, settings.showTickerOnStream)
            .putString(KEY_OVERLAY_POS, settings.overlayPosition.name)
            .putString(KEY_LOGO_TL_PATH, settings.logoTopLeft.filePath)
            .putBoolean(KEY_LOGO_TL_ENABLED, settings.logoTopLeft.enabled)
            .putString(KEY_LOGO_TR_PATH, settings.logoTopRight.filePath)
            .putBoolean(KEY_LOGO_TR_ENABLED, settings.logoTopRight.enabled)
            .putString(KEY_LOGO_3_PATH, settings.logoThird.filePath)
            .putBoolean(KEY_LOGO_3_ENABLED, settings.logoThird.enabled)
            .putFloat(KEY_LOGO_SCALE, settings.logoSizeScale.coerceIn(0.7f, 1.5f))
            .putBoolean(KEY_LOGO_BACKDROP, settings.showLogoBackdrop)
            .putBoolean(KEY_SHOW_LOGOS, settings.showLogosOnStream)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "khela_live_stream_prefs"
        private const val KEY_DEST = "destination"
        private const val KEY_SERVER_URL = "server_url"
        private const val KEY_STREAM_KEY = "stream_key"
        private const val KEY_QUALITY = "quality"
        private const val KEY_FPS = "fps"
        private const val KEY_BITRATE = "bitrate"
        private const val KEY_TOURNAMENT = "tournament_title"
        private const val KEY_CHANNEL = "channel_name"
        private const val KEY_SHOW_TICKER = "show_ticker"
        private const val KEY_OVERLAY_POS = "overlay_position"
        private const val KEY_LOGO_TL_PATH = "logo_tl_path"
        private const val KEY_LOGO_TL_ENABLED = "logo_tl_enabled"
        private const val KEY_LOGO_TR_PATH = "logo_tr_path"
        private const val KEY_LOGO_TR_ENABLED = "logo_tr_enabled"
        private const val KEY_LOGO_3_PATH = "logo_3_path"
        private const val KEY_LOGO_3_ENABLED = "logo_3_enabled"
        private const val KEY_LOGO_SCALE = "logo_scale"
        private const val KEY_LOGO_BACKDROP = "logo_backdrop"
        private const val KEY_SHOW_LOGOS = "show_logos"
    }
}
