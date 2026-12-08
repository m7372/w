وكيل Alameeere — Android source
================================

المتطلبات:
- JDK 17
- Android SDK Platform 35
- Android Build Tools 35.0.0
- اتصال إنترنت عند أول تشغيل لـ ./gradlew لتنزيل Gradle 8.7

البناء محلياً:
  ./gradlew clean :app:assembleDebug

مكان APK:
  app/build/outputs/apk/debug/app-debug.apk

البناء على GitHub:
1) ارفع محتويات هذا المجلد إلى جذر مستودع GitHub.
2) افتح Actions وشغّل Build Alameeere Agent APK أو ادفع commit جديداً.
3) بعد نجاح المهمة، افتح تشغيل Workflow ونزّل Artifact باسم AlameeereAgent-debug-apk.

المحادثة:
تستخدم Kilo Gateway بنمط OpenAI-compatible عبر HTTPS. مفتاح Kilo اختياري ويؤخذ من إعدادات التطبيق؛ لا تضع أسراراً داخل ملفات المصدر أو GitHub.

تنزيل Artifacts:
يحتاج GitHub Token بصلاحيات قراءة Actions artifacts في المستودع الخاص. في المستودعات العامة قد تكون بعض البيانات متاحة دون صلاحيات إضافية، لكن التطبيق الحالي يستخدم التوكن المخزن.

ملاحظات تحقق مهمة:
- تم التحقق من سلامة صياغة ملفات XML محلياً.
- لم يتمكن بيئة إعداد هذه الحزمة من تنزيل Gradle أو Android SDK (لا يوجد اتصال DNS خارجي)، لذلك لم ينفذ بناء Android محلياً ولم يتم اختبار APK على جهاز.
- لا تعتبر البناء ناجحاً حتى تظهر علامة النجاح الخضراء في GitHub Actions.
