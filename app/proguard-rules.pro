# Pertahankan JavaScriptInterface agar tidak di-obfuscate saat build release
-keepattributes *Annotation*
-keepclassmembers class id.netify.agen.NetifyJsBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keep public class id.netify.agen.NetifyJsBridge { *; }

# Pertahankan Worker & FCM Messaging Service
-keep public class id.netify.agen.NotificationSyncWorker { *; }
-keep public class id.netify.agen.NetifyFirebaseMessagingService { *; }
