ملف gradle-wrapper.jar الرسمي

لا يحتوي هذا الأرشيف على gradle-wrapper.jar لأن بيئة إعداد الحزمة لم تكن متصلة بالإنترنت، ولا يجوز إنشاء ملف JAR بديل وتسميته رسمياً.

يولّد سير عمل GitHub Actions الملف الرسمي من توزيع Gradle 8.7 باستخدام الأمر:
  gradle wrapper --gradle-version 8.7 --distribution-type bin

ثم يتحقق من وجوده ويستخدمه فعلياً في البناء، ويرفع ملفات Wrapper الناتجة كـ Artifact باسم AlameeereAgent-gradle-wrapper-<run>.

لإضافته إلى المستودع بصورة دائمة: نزّل Artifact الخاص بالـ wrapper من تشغيل ناجح، واستخرج gradle/wrapper/gradle-wrapper.jar مع بقية الملفات إلى المسارات نفسها، ثم ارفعها إلى GitHub.
