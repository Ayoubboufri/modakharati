# مدخراتي — Modakharati

> تطبيق أندرويد احترافي لإدارة الراتب والمصاريف اليومية والادخار — بأي عملة، وبالعربية والإنجليزية.
> A professional Android app to manage your salary, daily spending and savings — in any currency, in Arabic and English.

![Android](https://img.shields.io/badge/Android-14%2B-3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0.20-7F52FF)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)
![License](https://img.shields.io/badge/License-MIT-green)

---

## 🇦🇪 العربية

### فكرة التطبيق
**مدخراتي** يساعدك على التحكم في راتبك الشهري من أول يوم في الشهر إلى آخره:

1. **أدخل دخلك الشهري** بأي عملة تريدها (دينار جزائري، دولار، يورو، ريال سعودي، درهم، جنيه مصري، ليرة تركية، جنيه إسترليني... وأكثر من 20 عملة).
2. **قسّم راتبك بالمبالغ مباشرة** (بلا نسب مئوية): اكتب كم للادخار 🪙، كم للاحتياجات، كم للتسوق — والمصروف اليومي هو الباقي تلقائياً، مع تنبيه إذا تجاوز المجموع دخلك.
3. **خطط مصروف كل يوم** في الشهر: اختر الشهر والسنة (السابق/التالي)، حدّد مبلغاً واحداً وطبّقه على كل الأيام دفعة واحدة أو على الأيام المكوشاة فقط، أو وزّع الباقي بالتساوي على الأيام المفتوحة. اليوم الذي تحدد له مبلغاً يصبح مقفلاً 🔒 — لا يعاد تحديده، فقط يُعدَّل. الأيام بنفس المبلغ تشترك في لون واحد مع دليل ألوان وأسماء أيام الأسبوع.
4. **سجّل مصروف اليوم واحذفه** متى شئت. مصروف اليوم يتكون من: احتياجات، فطور، غداء، عشاء، تسوق، مصاريف أخرى. كوّش أياماً في المخطط ثم أضف مصروفاً واحداً فيُضاف إلى كل الأيام المكوشاة بنفس النوع والمبلغ. الحذف بالتحديد (تكويش) والتعديل في المكان، والمجاميع تتحدث فوراً.
5. **تابع ادخارك** وتقدّمك خلال الشهر من لوحة التحكم.

### المميزات
- 🌍 **أي عملة**: اختيار العملة محفوظ، ويظهر رمزها في كل المبالغ.
- 🌐 **لغتان**: العربية (RTL) والإنجليزية (LTR) — تبديل فوري من الإعدادات.
- 📅 **تقسيم الراتب على أيام الشهر**: يحسب تلقائياً المبلغ اليومي حسب عدد أيام الشهر الحالي.
- 🧾 **مصاريف مفصلة بالفئات**: احتياجات / فطور / غداء / عشاء / تسوق / أخرى.
- 💾 **حفظ محلي 100%**: كل بياناتك تبقى على جهازك (Room + DataStore) وتبقى محفوظة بعد الخروج، شهراً بشهر — لا حساب إجباري، لا خوادم، لا أسرار. تسجيل الدخول اختياري (اسم + بريد) والوضع كضيف هو الافتراضي.
- 🎨 **واجهة عصرية وسلسة**: Jetpack Compose + Material 3، بألوان أزرق بترولي #0C5B6E وكهرماني #D97E06، بطاقات حادة (10dp)، وأرقام لاتينية 1,2,3 دائماً.

### كيف تبني التطبيق (APK)
لا تحتاج Android Studio لبناء نسخة تجريبية:

1. افتح صفحة المستودع على GitHub ← تبويب **Actions**.
2. اختر workflow **Build APK** ← **Run workflow** (أو يُبنى تلقائياً عند كل push على `main`).
3. بعد انتهاء البناء، حمّل ملف `modakharati-debug.apk` من قسم **Artifacts**.

أو محلياً:
```bash
gradle assembleDebug
# الملف الناتج:
# app/build/outputs/apk/debug/app-debug.apk
```

### المتطلبات
- Android 8.0 (API 26) فأحدث
- JDK 17 — Gradle 8.5 — Android Gradle Plugin 8.5.2 — Kotlin 2.0.20

### الخصوصية
التطبيق لا يجمع أي بيانات ولا يرسلها إلى أي خادم. كل شيء محفوظ محلياً على جهازك فقط.

---

## 🇬🇧 English

### The idea
**Modakharati (My Savings)** helps you control your monthly salary from the first day of the month to the last:

1. **Enter your monthly income** in any currency (DZD, USD, EUR, SAR, AED, EGP, TRY, GBP and 20+ more).
2. **Divide your salary with direct amounts** (no percentages): type how much for savings 🪙, needs and shopping — the daily amount is the remainder automatically, with a warning if the total exceeds your income.
3. **Plan every day's spending**: pick the month and year (prev/next), set one amount and apply it to all days at once or only to the ticked days, or distribute the rest evenly over the open days. A day with a planned amount becomes locked 🔒 — it cannot be re-selected, only edited. Days with the same amount share one color, with a legend and weekday names.
4. **Add and delete today's expense** any time. A day's expense consists of: needs, breakfast, lunch, dinner, shopping, other expenses. Tick days in the planner, then add one expense and it is added to all ticked days with the same type/amount. Delete by selection (checkboxes) and edit in place; totals update immediately.
5. **Track your savings** and your progress through the month from the dashboard.

### Features
- 🌍 **Any currency**: your currency choice is saved and its symbol appears on every amount.
- 🌐 **Two languages**: Arabic (RTL) and English (LTR) — instant switch from Settings.
- 📅 **Salary divided over the days of the month**: the daily amount is calculated automatically from the number of days in the current month.
- 🧾 **Expenses by category**: needs / breakfast / lunch / dinner / shopping / other.
- 💾 **100% local storage**: all your data stays on your device (Room + DataStore) and stays saved after you exit, month by month. No mandatory account, no servers, no secrets. Login is optional (name + email); guest mode is the default.
- 🎨 **Modern, smooth UI**: Jetpack Compose + Material 3, petrol blue #0C5B6E and amber #D97E06, sharp cards (10dp), and Latin digits 1,2,3 always.

### How to build the APK
1. Open the repo on GitHub → **Actions** tab.
2. Select the **Build APK** workflow → **Run workflow** (it also runs automatically on every push to `main`).
3. When it finishes, download `modakharati-debug.apk` from **Artifacts**.

Or locally:
```bash
gradle assembleDebug
# Output:
# app/build/outputs/apk/debug/app-debug.apk
```

### Requirements
- Android 8.0 (API 26) or newer
- JDK 17 — Gradle 8.5 — Android Gradle Plugin 8.5.2 — Kotlin 2.0.20

### Privacy
The app collects no data and sends nothing to any server. Everything is stored locally on your device only.

---

## 📁 Project structure

```
modakharati/
├── app/src/main/java/com/ayoub/modakharati/
│   ├── MainActivity.kt            # Navigation + language/locale handling
│   ├── data/
│   │   ├── AppDatabase.kt         # Room: expenses + day budgets
│   │   ├── Currencies.kt          # Currency list (code, symbol, names)
│   │   └── SettingsStore.kt       # DataStore: income, currency, language, division
│   └── ui/
│       ├── MainViewModel.kt       # State + all business logic
│       ├── theme/Theme.kt         # Material 3 theme
│       └── screens/               # Home, Income, Division, Planner, Expenses, Settings
├── app/src/main/res/
│   ├── values/strings.xml         # English strings
│   └── values-ar/strings.xml      # Arabic strings
└── .github/workflows/build-apk.yml
```

## 📄 License
MIT — free to use, modify and publish.
