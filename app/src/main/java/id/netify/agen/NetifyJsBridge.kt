package id.netify.agen

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Base64
import android.webkit.JavascriptInterface
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream

/**
 * Bridge JavaScript <-> Android Native (window.NetifyAndroid) untuk Netify Agen:
 * - Sinkronisasi sesi multi-akun & token FCM
 * - Menampilkan notifikasi foreground
 * - Menyimpan gambar voucher PNG (html2canvas data:image/png;base64) langsung ke Galeri
 */
class NetifyJsBridge(
    private val context: Context,
    private val onVersionDetected: (String) -> Unit,
    private val onRequestPermissions: () -> Unit
) {

    private val prefs by lazy {
        context.getSharedPreferences(AppConfig.PREFS_NAME, Context.MODE_PRIVATE)
    }
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun syncAuthToken(token: String?) {
        val clean = token?.trim().orEmpty()
        val prev = prefs.getString(AppConfig.KEY_AUTH_TOKEN, "").orEmpty()
        if (clean.isEmpty()) {
            prefs.edit()
                .remove(AppConfig.KEY_AUTH_TOKEN)
                .remove(AppConfig.KEY_LAST_NOTIFIED_ID)
                .apply()
            NotificationSyncWorker.cancel(context)
        } else {
            if (clean != prev) {
                prefs.edit().putString(AppConfig.KEY_AUTH_TOKEN, clean).apply()
            }
            NotificationSyncWorker.schedule(context)
        }
    }

    @JavascriptInterface
    fun getFcmToken(): String {
        return prefs.getString(AppConfig.KEY_FCM_TOKEN, "").orEmpty()
    }

    @JavascriptInterface
    fun showNativeNotification(id: Int, title: String?, body: String?, url: String?) {
        val lastId = prefs.getInt(AppConfig.KEY_LAST_NOTIFIED_ID, 0)
        if (id > 0 && id <= lastId) {
            return
        }
        val effectiveId = if (id > 0) id else (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        if (id > lastId) {
            prefs.edit().putInt(AppConfig.KEY_LAST_NOTIFIED_ID, id).apply()
        }
        NotificationHelper.showNotification(
            context = context,
            notifId = effectiveId,
            title = title.orEmpty().ifBlank { "Notifikasi Netify Agen" },
            body = body.orEmpty(),
            targetUrl = url.orEmpty().ifBlank { "#notifikasi" }
        )
    }

    @JavascriptInterface
    fun onSpaVersionDetected(version: String?) {
        val clean = version?.trim().orEmpty()
        if (clean.isNotEmpty()) {
            onVersionDetected(clean)
        }
    }

    @JavascriptInterface
    fun getNotificationPermissionStatus(): String {
        return if (NotificationHelper.hasNotificationPermission(context)) "granted" else "denied"
    }

    @JavascriptInterface
    fun requestNativePermissions() {
        onRequestPermissions()
    }

    @JavascriptInterface
    fun saveBase64Image(dataUrl: String?, suggestedName: String?) {
        val raw = dataUrl?.trim().orEmpty()
        if (!raw.startsWith("data:image/")) return

        try {
            val commaIdx = raw.indexOf(',')
            if (commaIdx == -1) return
            val base64Part = raw.substring(commaIdx + 1)
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)

            val safeName = suggestedName?.trim()
                ?.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                ?.ifBlank { null }
                ?: "voucher_${System.currentTimeMillis()}.png"
            val finalName = if (safeName.endsWith(".png", true) || safeName.endsWith(".jpg", true)) {
                safeName
            } else {
                "$safeName.png"
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, finalName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Netify Agen")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                }
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "Netify Agen"
                ).apply { mkdirs() }
                val file = File(dir, finalName)
                FileOutputStream(file).use { it.write(bytes) }
            }

            mainHandler.post {
                Toast.makeText(context, "Gambar $finalName disimpan ke Galeri", Toast.LENGTH_SHORT).show()
            }
        } catch (_: Exception) {
            mainHandler.post {
                Toast.makeText(context, "Gagal menyimpan gambar ke Galeri", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
