<p align="center">
  <img src="assets/icon.svg" width="128" alt="NT icon" />
</p>

<h1 align="center">NT — Network Toolkit</h1>

<p align="center">
  تطبيق أدوات شبكة عربي أصلي بـ Kotlin وJetpack Compose، بواجهة عصرية ووضع داكن كامل.
</p>

<p align="center">
  <a href="https://github.com/hsabatanstadykray-coder/nt-toolkit/releases/latest/download/NT.apk"><b>تحميل APK مباشر</b></a>
  ·
  <a href="https://github.com/hsabatanstadykray-coder/nt-toolkit/releases/latest/download/NT-splits.apks"><b>تحميل Split APKs</b></a>
</p>

## المزايا

- **10 أدوات شبكة**: Ping، DNS، فحص المنافذ، فاحص HTTP، اختبار السرعة، حاسبة CIDR، ترميز URL/Base64/Hex، بصمات SHA-256/SHA-1/MD5، معلومات IP العام، وتشخيص الشبكة.
- **واجهة احترافية** بتصميم Glassmorphism، خلفية متحركة، بطاقات معلومات، ورسوم انتقال سلسة.
- **وضع داكن كامل** مع خيار أسود عميق AMOLED، ألوان تمييز متعددة، ودعم ألوان النظام على أندرويد 12+.
- **إعدادات غنية**: الثيم، لون التمييز، الحركات، الاهتزاز، التحديث التلقائي، وحفظ السجل.
- **سجل محلي** لكل النتائج مع نسخ ومشاركة وتصدير.
- **أيقونة تكيفية** وشاشة Splash أصلية مع أنيميشن.
- **Split APKs + Universal APK** يتم بناؤهما تلقائيًا عبر GitHub Actions.
- لا إعلانات، لا حسابات، ولا خادم وسيط.

## التثبيت

### الأسهل: Universal APK

نزّل `NT.apk` من صفحة **Releases** وثبّته مباشرة. يعمل على أندرويد 8.0 (API 26) أو أحدث.

### Split APKs

نزّل `NT-splits.apks` وافتحه بواسطة تطبيق يدعم صيغة APKS مثل **SAI (Split APKs Installer)**. هذا الخيار أصغر حجمًا ويستخدم الأجزاء المناسبة لجهازك. إذا كان لديك ADB يمكنك أيضًا استخدام:

```bash
adb install-multiple base-master.apk split_config.*.apk
```

## الأدوات

| الأداة | الوظيفة |
|---|---|
| Ping | اختبار الوصول وزمن الاستجابة لمضيف |
| DNS | عرض عناوين IPv4/IPv6 للنطاق |
| فحص المنافذ | فحص المنافذ الشائعة وفتحها |
| HTTP | الحالة والبروتوكول والترويسات وزمن الاستجابة |
| السرعة | قياس سرعة التنزيل عبر Cloudflare |
| CIDR | حساب الشبكة والبث والنطاق وعدد المضيفين |
| الترميز | URL وBase64 وHex |
| البصمات | SHA-256 وSHA-1 وMD5 |
| IP العام | الدولة والمدينة والمزود والمنطقة الزمنية |
| معلومات الشبكة | IP المحلي والبوابة وDNS وحالة VPN |

## البناء

```bash
./gradlew :app:assembleRelease
```

أو ارفع المشروع إلى GitHub؛ سيقوم `.github/workflows/android.yml` ببناء APK وAAB وSplit APKs ونشرها في **Releases**.

متطلبات البناء: JDK 17، Android SDK 35، Gradle 8.9.

## الخصوصية

- السجلات والإعدادات محفوظة محليًا على الجهاز فقط.
- طلبات الشبكة تذهب مباشرة إلى الوجهة التي يحددها المستخدم.
- لا توجد مفاتيح API أو حسابات أو خدمات تتبع.
- خدمة `ipwho.is` تُستخدم فقط عند فتح أداة IP العام أو تحديث بطاقة الشبكة.

## البنية

```text
app/src/main/java/app/nt/toolkit/
├── data/       الإعدادات والسجل والنماذج
├── network/    بيانات الشبكة ومحرك الأدوات
├── ui/         Compose screens, components, theme
├── NtApp.kt
└── MainActivity.kt
```

## الترخيص

هذا المشروع مخصص للاستخدام الشخصي. لا تفحص شبكات أو منافذ لا تملك صلاحية فحصها.
