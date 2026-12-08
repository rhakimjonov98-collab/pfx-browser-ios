# PFX Browser

- iOS: `PFXBrowser/` (SwiftUI)
- Android: `android/` (Kotlin + Jetpack Compose)

## iOS

iPhone uchun `.pfx` (PKCS#12) kalitlarini o'qib, ular yordamida mTLS/client-certificate autentifikatsiyasi bilan saytlarga kirish imkonini beruvchi, o'zida brauzeri bor SwiftUI ilovasi.

## Tuzilma

```
PFXBrowser/
├── PFXBrowserApp.swift          # @main entry point
├── Models/
│   └── Certificate.swift        # PFXCertificate modeli
├── Services/
│   └── CertificateStore.swift   # PFX import + Keychain saqlash
└── Views/
    ├── ContentView.swift        # TabView (Certificates / Browser)
    ├── CertificateListView.swift # Ro'yxat + fayl import
    └── BrowserView.swift       # WKWebView + client cert challenge
```

## Xcode'da ochish

1. Xcode'da yangi **iOS App** loyiha yarating (SwiftUI, Swift).
2. Barcha `PFXBrowser/` fayllarini loyihaga qo'shing (target membership yoqilgan holda).
3. Deployment target: iOS 15.0+.
4. Build & Run.

> Eslatma: Ushbu muhitda (Windows) Xcode mavjud emas, shuning uchun kod qo'lda tayyorlangan va kompilyatsiya qilinmagan. Iltimos, macOS/Xcode'da ochib tekshiring.

## Foydalanish

1. **Certificates** tabida `+` tugmasini bosing va `.pfx` faylni tanlang.
2. Parolni kiriting — kalit Keychain'ga saqlanadi va keyingi ishga tushirishda avtomatik yuklanadi.
3. Kerakli sertifikatni tanlang (checkmark).
4. **Browser** tabida URL kiriting va Go bosing. Server client-certificate talab qilsa, tanlangan PFX ishlatiladi.

## Cheklovlar

- `.pfx` import `SecPKCS12Import` orqali amalga oshiriladi.
- Client certificate challenge `WKNavigationDelegate.webView(_:didReceive:completionHandler:)` orqali hal qilinadi.
- Faqat bitta tanlangan sertifikat ishlatiladi.
