package com.zyon.horizonte

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.WindowManager
import java.io.ByteArrayOutputStream

class ScreenCaptureService : Service() {
    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var workerThread: HandlerThread? = null
    @Volatile private var stopped = false
    private var nextCaptureAt = 0L

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopCapture()
            stopSelf()
            return START_NOT_STICKY
        }

        if (projection != null) return START_NOT_STICKY
        startCaptureForeground()

        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val resultData = if (Build.VERSION.SDK_INT >= 33) {
            intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(EXTRA_RESULT_DATA)
        }
        if (resultData == null) {
            sendFailure("Permissão de captura ausente.")
            stopCapture()
            stopSelf()
            return START_NOT_STICKY
        }

        try {
            val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            projection = manager.getMediaProjection(resultCode, resultData)
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            (getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)

            workerThread = HandlerThread("screen-capture").also { it.start() }
            val handler = Handler(workerThread!!.looper)
            imageReader = ImageReader.newInstance(
                metrics.widthPixels, metrics.heightPixels, PixelFormat.RGBA_8888, 2
            )
            nextCaptureAt = SystemClock.elapsedRealtime() + CAPTURE_INTERVAL_MS

            imageReader!!.setOnImageAvailableListener({ reader ->
                val image = reader.acquireLatestImage() ?: return@setOnImageAvailableListener
                try {
                    if (!stopped && SystemClock.elapsedRealtime() >= nextCaptureAt) {
                        nextCaptureAt = SystemClock.elapsedRealtime() + CAPTURE_INTERVAL_MS
                        if (AutonomyCore.isEnabled(this@ScreenCaptureService)) {
                        val plane = image.planes[0]
                        val buffer = plane.buffer
                        val pixelStride = plane.pixelStride
                        val rowPadding = plane.rowStride - pixelStride * image.width
                        val paddedBitmap = Bitmap.createBitmap(
                            image.width + rowPadding / pixelStride,
                            image.height,
                            Bitmap.Config.ARGB_8888
                        )
                        paddedBitmap.copyPixelsFromBuffer(buffer)
                        val bitmap = Bitmap.createBitmap(paddedBitmap, 0, 0, image.width, image.height)
                        paddedBitmap.recycle()
                        val output = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, output)
                        bitmap.recycle()
                        sendImage(output.toByteArray())
                        }
                    }
                } catch (_: Exception) {
                    sendFailure("Falha ao processar uma captura de tela.")
                } finally {
                    image.close()
                }
            }, handler)

            projection!!.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() {
                    stopCapture()
                    stopSelf()
                }
            }, handler)

            // Aguarda 10 segundos para a pessoa retornar ao jogo antes da primeira imagem.
            handler.postDelayed({
                if (!stopped && projection != null) {
                    virtualDisplay = projection!!.createVirtualDisplay(
                        "HorizonteAutoHelperCapture",
                        metrics.widthPixels,
                        metrics.heightPixels,
                        metrics.densityDpi,
                        DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                        imageReader!!.surface,
                        null,
                        handler
                    )
                }
            }, CAPTURE_INTERVAL_MS)
        } catch (e: Exception) {
            sendFailure("Não foi possível iniciar a captura: ${e.localizedMessage ?: "erro desconhecido"}")
            stopCapture()
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun startCaptureForeground() {
        val channelId = "screen_capture"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Captura contínua da tela", NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        val notification = builder.setContentTitle("Horizonte Auto Helper")
            .setContentText("Captura visual ativa: uma imagem a cada 10 segundos.")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(
                41, notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )
        } else {
            startForeground(41, notification)
        }
    }

    private fun sendImage(bytes: ByteArray) {
        sendBroadcast(
            Intent(ACTION_IMAGE_READY).setPackage(packageName)
                .putExtra(EXTRA_IMAGE_BYTES, bytes)
        )
    }

    private fun sendFailure(message: String) {
        sendBroadcast(
            Intent(ACTION_IMAGE_READY).setPackage(packageName)
                .putExtra(EXTRA_ERROR_MESSAGE, message)
        )
    }

    private fun stopCapture() {
        if (stopped) return
        stopped = true
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.setOnImageAvailableListener(null, null) }
        runCatching { imageReader?.close() }
        imageReader = null
        val activeProjection = projection
        projection = null
        runCatching { activeProjection?.stop() }
        workerThread?.quitSafely()
        workerThread = null
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        stopCapture()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_IMAGE_READY = "com.zyon.horizonte.SCREEN_IMAGE_READY"
        const val ACTION_STOP = "com.zyon.horizonte.STOP_SCREEN_CAPTURE"
        const val EXTRA_RESULT_CODE = "capture_result_code"
        const val EXTRA_RESULT_DATA = "capture_result_data"
        const val EXTRA_IMAGE_BYTES = "capture_image_bytes"
        const val EXTRA_ERROR_MESSAGE = "capture_error_message"
        private const val CAPTURE_INTERVAL_MS = 10_000L
    }
}
