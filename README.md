# Jaafarlock

تطبيق قفل تطبيقات شخصي **بسيط، سريع، فخم، وأوفلاين 100%** مبني بعناية لمحاكاة فلسفة **Apple Design** و **Liquid Glass** — من سرعة الاستجابة الفورية عند اللمس إلى الصوت الزجاجي والاهتزاز المتزامن على نفس الإطار.

> **100% Offline Guarantee:** Android `AndroidManifest.xml` intentionally requests **zero `android.permission.INTERNET`**. Nothing ever leaves your device.

---

## أبرز المميزات (Features)

- **18 مظهر فاخر (6 Themes × Light / Dark / True OLED `#000000`)**
  1. `Liquid Glass` — زجاج شفاف سائل بلمسة iOS
  2. `Aurora` — شفق قطبي ناعم ومتوازن
  3. `Obsidian` — تيتانيوم مطفي فاخر
  4. `Champagne` — ذهبي وردي زجاجي دافئ
  5. `Sapphire` — ياقوتي ليلي عميق
  6. `Emerald` — زمردي مخملي
- **4 أوضاع قفل متكاملة**
  - **قفل التحدي (Challenge Lock):** لوحة أرقام `PIN` زجاجية بكلمة سر عشوائية مشفّرة (`SHA-256 + CSPRNG`) حتى أنت لا تعرفها! كل محاولة تزيد عدّاد المحاولات وتشغّل **مهلة انتظار تصاعدية** (مثال: `5ث ← 15ث ← 30ث ← 60ث`)، وعند بلوغ العدد المحدد يظهر خيار **البصمة** تلقائياً.
  - **قفل عادي (Standard PIN / Biometric)** للاستخدام اليومي.
  - **قفل مجدول (Scheduled Lock)** لأوقات النوم أو التركيز.
  - **وضع التمويه (Disguise Mode):** شاشة أنيقة تظهر كرسالة *"توقف التطبيق مؤقتاً"*. الفتح السري عبر **ضغط مطوّل على زر «موافق» (700ms)** أو **3 نقرات على العنوان**.
- **صوت ولمس يحاكي Apple (`Audio-Haptic Engine`)**
  - أصوات زجاجية قصيرة جداً مولّدة لحظياً في الذاكرة (`Web Audio API` في المعاينة / `AudioTrack PCM` في Android) متزامنة مع الاهتزاز اللمسي + زر كتم سريع.
- **عربي (RTL) افتراضياً** مع تبديل فوري للإنجليزية (LTR).
- **حماية الطوارئ والخصوصية:** بصمتك مطلوبة لفتح Jaafarlock نفسه مع إمكانية إلغاء أي قفل تحدي فوراً للطوارئ ببصمتك.

---

## هيكل المشروع (Project Structure)

```text
Jaafarlock/
├── android/          # تطبيق Android أصلي كامل (Kotlin + Jetpack Compose + BiometricPrompt)
├── web-preview/      # معاينة ويب تفاعلية فخمة مستقلة (100% offline HTML/CSS/JS)
└── docs/
    ├── DESIGN.md     # توثيق فلسفة Apple Design × Liquid Glass
    └── INSTALL_AR.md # دليل تثبيت وتشغيل التطبيق بالعربية
```

---

## التشغيل السريع

- **تجربة المعاينة التفاعلية فوراً:** افتح `web-preview/index.html` بأي متصفح حديث (يعمل أوفلاين بالكامل).
- **بناء تطبيق Android (APK):** راجع [docs/INSTALL_AR.md](docs/INSTALL_AR.md).
