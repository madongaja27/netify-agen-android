# Netify Agen Android (WebView + FCM)

Aplikasi Android WebView untuk mengakses SPA `https://agen.netify.id/` dengan dukungan penuh **Notifikasi real-time FCM**, **Upload Foto Kamera/Galeri** (bukti topup, gangguan, PSB, pengajuan agen), **Simpan Gambar Voucher PNG ke Galeri**, dan **Update Cache Otomatis saat `version.js` naik**.

## Cara Build Signed Release APK via GitHub Actions

1. Push folder `netify-agen-android` ke repository GitHub baru (mis. `netify-agen-android`).
2. Di Firebase Console (bisa di project yang sama `netify-mobile-3d44b`), tambahkan aplikasi Android baru dengan package name **`id.netify.agen.app`**, lalu unduh `google-services.json`.
3. Tambahkan secret berikut di **Settings → Secrets and variables → Actions**:
   - `GOOGLE_SERVICES_JSON_BASE64`: hasil `base64 -i ~/Downloads/google-services.json`
   - `NETIFY_API_KEY`: API key dari `core/api.js` (cadangan worker notifikasi)
   - *(Opsional untuk distribusi permanen)* `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
4. Buka tab **Actions** → unduh artefak **`NetifyAgen-release-apk`** (`NetifyAgen-v2.0.14-release.apk`).
