package id.netify.agen

object AppConfig {
    const val SPA_HOST = "agen.netify.id"
    const val SPA_BASE_URL = "https://agen.netify.id/"
    const val VERSION_CHECK_PATH = "version.js"

    const val API_BASE_URL = "https://api2.netify.id/api/v1"
    const val AUTH_LOCAL_STORAGE_KEY = "auth"

    const val PREFS_NAME = "netify_agen_prefs"
    const val KEY_SAVED_SPA_VERSION = "saved_spa_version"
    const val KEY_AUTH_TOKEN = "auth_jwt_token"
    const val KEY_FCM_TOKEN = "fcm_device_token"
    const val KEY_LAST_NOTIFIED_ID = "last_notified_id"

    const val NOTIF_CHANNEL_ID = "netify_agen_notifications"
    const val EXTRA_NOTIF_TARGET_URL = "extra_notif_target_url"

    const val NOTIF_WORK_NAME = "netify_agen_notification_sync_work"
}
