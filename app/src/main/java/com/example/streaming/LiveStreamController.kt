package com.example.streaming

import android.content.Context
import android.graphics.Bitmap
import android.view.SurfaceHolder
import com.example.data.model.StreamConnectionState
import com.example.data.model.StreamSettings
import com.pedro.common.ConnectChecker
import com.pedro.encoder.input.gl.render.filters.`object`.ImageObjectFilterRender
import com.pedro.library.rtmp.RtmpCamera2
import com.pedro.library.view.OpenGlView

class LiveStreamController(
    private val context: Context,
    private val onStateChanged: (StreamConnectionState, String) -> Unit,
    private val onBitrateUpdate: (Long) -> Unit
) : ConnectChecker {

    private var rtmpCamera: RtmpCamera2? = null
    private var openGlView: OpenGlView? = null
    private var overlayFilter: ImageObjectFilterRender? = null
    private var currentOverlayBitmap: Bitmap? = null
    private var isSurfaceReady = false
    private var overlayVisible = true

    fun attachView(view: OpenGlView, hasCameraPermission: Boolean) {
        if (openGlView === view && rtmpCamera != null) {
            if (hasCameraPermission && isSurfaceReady) {
                safeStartPreview()
            }
            return
        }
        openGlView = view
        rtmpCamera = runCatching { RtmpCamera2(view, this) }.getOrNull()

        view.holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                isSurfaceReady = true
                setupOverlayFilter()
                if (hasCameraPermission) {
                    safeStartPreview()
                }
            }

            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                if (hasCameraPermission) {
                    safeStartPreview()
                }
            }

            override fun surfaceDestroyed(holder: SurfaceHolder) {
                isSurfaceReady = false
                safeStopPreview()
            }
        })
    }

    private fun setupOverlayFilter() {
        val cam = rtmpCamera ?: return
        runCatching {
            val filter = ImageObjectFilterRender()
            filter.setScale(100f, 100f)
            filter.setPosition(0f, 0f)
            cam.glInterface.setFilter(filter)
            overlayFilter = filter
            currentOverlayBitmap?.let { bmp ->
                if (overlayVisible && !bmp.isRecycled) {
                    filter.setImage(bmp)
                }
            }
        }
    }

    fun updateOverlayBitmap(bitmap: Bitmap, visible: Boolean) {
        overlayVisible = visible
        currentOverlayBitmap = bitmap
        val filter = overlayFilter ?: return
        runCatching {
            if (visible && !bitmap.isRecycled) {
                filter.setImage(bitmap)
            } else {
                val blank = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
                filter.setImage(blank)
            }
        }
    }

    fun safeStartPreview() {
        val cam = rtmpCamera ?: return
        if (!isSurfaceReady) return
        runCatching {
            if (!cam.isOnPreview) {
                cam.startPreview()
            }
        }
    }

    fun safeStopPreview() {
        val cam = rtmpCamera ?: return
        runCatching {
            if (cam.isStreaming) {
                cam.stopStream()
                onStateChanged(StreamConnectionState.IDLE, "লাইভ বন্ধ হয়েছে")
            }
            if (cam.isOnPreview) {
                cam.stopPreview()
            }
        }
    }

    fun startStream(settings: StreamSettings) {
        val url = settings.fullRtmpUrl
        if (url.isBlank()) {
            onStateChanged(StreamConnectionState.ERROR, "ফেসবুক ট্যাব থেকে আগে Stream Key সেভ করুন")
            return
        }
        val cam = rtmpCamera
        if (cam == null) {
            onStateChanged(StreamConnectionState.ERROR, "এই ডিভাইসে লাইভ ক্যামেরা এনকোডার চালু করা যায়নি")
            return
        }
        runCatching {
            if (cam.isStreaming) return
            val preparedAudio = cam.prepareAudio(128 * 1024, 44100, true)
            val preparedVideo = cam.prepareVideo(
                settings.quality.width,
                settings.quality.height,
                settings.fps,
                settings.bitrateKbps * 1024,
                0
            )
            if (preparedAudio && preparedVideo) {
                onStateChanged(StreamConnectionState.CONNECTING, "ফেসবুক সার্ভারে সংযোগ হচ্ছে...")
                cam.startStream(url)
            } else {
                onStateChanged(StreamConnectionState.ERROR, "ভিডিও বা অডিও এনকোডার প্রস্তুত করা যায়নি")
            }
        }.onFailure { e ->
            onStateChanged(StreamConnectionState.ERROR, e.localizedMessage ?: "লাইভ শুরু করতে সমস্যা হয়েছে")
        }
    }

    fun stopStream() {
        runCatching {
            rtmpCamera?.stopStream()
        }
        onStateChanged(StreamConnectionState.IDLE, "লাইভ বন্ধ হয়েছে")
    }

    fun switchCamera() {
        runCatching {
            rtmpCamera?.switchCamera()
        }
    }

    fun setMuted(muted: Boolean) {
        runCatching {
            if (muted) rtmpCamera?.disableAudio() else rtmpCamera?.enableAudio()
        }
    }

    fun setTorch(enabled: Boolean): Boolean {
        return runCatching {
            val cam = rtmpCamera ?: return false
            if (enabled) cam.enableLantern() else cam.disableLantern()
            enabled
        }.getOrDefault(false)
    }

    fun captureReplayFrame(onFrame: (Bitmap) -> Unit) {
        val cam = rtmpCamera ?: return
        if (!isSurfaceReady || !cam.isOnPreview) return
        runCatching {
            cam.glInterface.takePhoto { bitmap ->
                val targetW = 480
                val targetH = 270
                val scaled = runCatching {
                    Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
                }.getOrNull()
                if (scaled != null) {
                    if (scaled !== bitmap) bitmap.recycle()
                    onFrame(scaled)
                }
            }
        }
    }

    fun release() {
        runCatching {
            rtmpCamera?.stopStream()
            rtmpCamera?.stopPreview()
        }
        rtmpCamera = null
        openGlView = null
        overlayFilter = null
    }

    // ConnectChecker callbacks
    override fun onConnectionStarted(url: String) {
        onStateChanged(StreamConnectionState.CONNECTING, "সংযোগ স্থাপন হচ্ছে...")
    }

    override fun onConnectionSuccess() {
        onStateChanged(StreamConnectionState.LIVE, "সরাসরি লাইভ চলছে!")
    }

    override fun onConnectionFailed(reason: String) {
        runCatching { rtmpCamera?.stopStream() }
        onStateChanged(StreamConnectionState.ERROR, "সংযোগ ব্যর্থ: $reason")
    }

    override fun onNewBitrate(bitrate: Long) {
        onBitrateUpdate(bitrate / 1000L)
    }

    override fun onDisconnect() {
        onStateChanged(StreamConnectionState.IDLE, "স্ট্রিমিং বিচ্ছিন্ন হয়েছে")
    }

    override fun onAuthError() {
        onStateChanged(StreamConnectionState.ERROR, "Stream Key ভুল অথবা মেয়াদোত্তীর্ণ")
    }

    override fun onAuthSuccess() {
        onStateChanged(StreamConnectionState.CONNECTING, "অনুমোদন সম্পন্ন")
    }
}
