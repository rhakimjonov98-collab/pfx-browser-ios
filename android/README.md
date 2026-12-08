# PFX Browser (Android)

Android (Kotlin + Jetpack Compose) versiyasi: `.pfx` (PKCS#12) kalitlarini o'qib, ular yordamida mTLS/client-certificate autentifikatsiyasi bilan saytlarga kirish imkonini beruvchi, o'zida brauzeri bor ilova. iOS versiyasining barcha imkoniyatlarini saqlagan holda premium qo'shimchalar bilan.

## Imkoniyatlar
- `.pfx` / `.p12` import (fayl tanlash + parol).
- Kalitlar EncryptedSharedPreferences orqali xavfsiz saqlanadi va qayta ishga tushirishda avtomatik yuklanadi.
- WebView orqali mTLS client certificate challenge hal qilinadi.
- Luxury dizayn: charcoal fon, oltin aksentlar, serif shriftlar.
- Sertifikat tafsilotlari: subject, issuer, serial, fingerprint (SHA-256), amal qilish muddati, kalit algoritmi.
- Brauzer: URL satr, orqaga/oldinga, yangilash, bosh sahifa, progress, HTTPS indikatori.
- Bookmarks va tarix.
- Sozlamalar: bosh sahifa URL, desktop user agent, biometrik ilova qulfi.
- App icon (luxury).

## Build
1. Android Studio'da `android/` papkasini oching.
2. Sync Gradle, keyin Run.

Yoki terminal:
```
cd android
./gradlew assembleDebug
```
APK: `android/app/build/outputs/apk/debug/app-debug.apk`.

## Foydalanish
1. Vault tabida `+` tugmasini bosing va `.pfx` faylni tanlang.
2. Parolni kiriting — kalit xavfsiz saqlanadi.
3. Kerakli sertifikatni tanlang.
4. Browser tabida URL kiriting va Go bosing. Server client-certificate talab qilsa, tanlangan PFX ishlatiladi.