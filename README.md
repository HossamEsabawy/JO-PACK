# JO PACK — Warehouse

تطبيق أندرويد لإدارة مخزن JO PACK: مخزون بمسح الباركود، ملخص عمليات، وحساب إنتاج.

## الشاشات

- **سبلاش**: شاشة بيضاء فيها JO PACK لمدة ثانية، وتحتها Warehouse بخط أصغر.
- **الرئيسية**: ملخص آخر العمليات، والأصناف اللي قربت تخلص.
- **المخزون**: كارت إضافة صنف (باركود بمسح الكاميرا أو إدخال يدوي، الصنف، النوع، الوزن، ميكرون، الكمية، حد التنبيه) وجدول بأعمدة الباركود/الصنف/النوع/الوزن/ميكرون. بدون أسعار.
- **جداول الأعمال**: كارت إضافة واحد (اسم الصنف، الكثافة، السمك) مع اختيار الصنف الأول أو الثاني، وكل صنف بيظهر في الدروب داون بتاعه. تحتهم دروب داون لكل صنف، وكارت «حساب الإنتاج» فيه خانة الكمية المطلوبة للإنتاج ومخرجات الكمية المطلوبة من كل صنف.

## البنية

```
app/src/main/java/com/jopack/app/
  SplashActivity.java        شاشة السبلاش
  MainActivity.java          الهيدر والبار السفلي والصفحات الثلاث
  ui/HomePage.java           الرئيسية
  ui/InventoryPage.java      المخزون (إضافة + مسح باركود)
  ui/InventoryAdapter.java   صفوف جدول المخزون
  ui/TablesPage.java         جداول الأعمال
  data/                      SQLite محلي: Db, Repository, Item, Operation
  calc/ProductionCalculator.java   كل حسابات الإنتاج معزولة هنا
```

- التخزين محلي على الجهاز (SQLite) بدون تسجيل دخول أو مزامنة. كل الوصول للبيانات من `Repository` عشان إضافة مزامنة بعدين تبقى في مكان واحد.
- كل حسابات الإنتاج في `ProductionCalculator` لوحدها، عشان ربط الجداول يتنفذ في مكان واحد بدون لمس الشاشات.
- المتفق عليه لحد الآن: `GSM = الكثافة × السمك`. باقي المعادلة (إزاي من GSM والكمية المطلوبة للإنتاج نطلع كمية كل صنف) لسه مستني توضيح.

## البناء

```bash
# مطلوب: JDK 11+، Android SDK (platform 33، build-tools 33.0.2)
echo "sdk.dir=/path/to/android-sdk" > local.properties
./gradlew assembleRelease -PjopackStore=/path/to/release.jks \
  -PjopackStorePass=*** -PjopackKeyAlias=jopack -PjopackKeyPass=***
```

- `minSdk 26`، `targetSdk 33`، Java 8 source level.
- الإصدار: 1.0.1 (versionCode 2).
