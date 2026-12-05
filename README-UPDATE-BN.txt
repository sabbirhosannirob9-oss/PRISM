PRISM UPDATE PATCH

এই ZIP-টি বিদ্যমান PRISM GitHub project-এর উপর update patch; সম্পূর্ণ standalone Android project নয়।

ফাইল প্রতিস্থাপন:
1) app/src/main/java/com/prism/intelligence/PrismApi.java
2) app/src/main/java/com/prism/intelligence/PrismNavigation.java
3) app/src/main/java/com/prism/intelligence/SplashActivity.java
4) app/src/main/res/layout/activity_splash.xml

নতুন SQL:
supabase/migrations/004_prism_complete_features.sql

গুরুত্বপূর্ণ:
- PrismConfig.java, AuthActivity.java, MainActivity.java, OnboardingActivity.java, AndroidManifest.xml,
  app/build.gradle, google-services.json, drawable/icon.png এবং raw/prism_notify.wav অপরিবর্তিত রাখুন।
- SQL migration-টি PRISM_001_initial_schema.sql সফলভাবে চালানো ডেটাবেসে একবার চালানোর জন্য।
- এই migration-এ message reactions, comment replies, typing state, inbox archive/pin/hide,
  delivery timestamp এবং profile privacy metadata যোগ করা হয়েছে।
- JWT expired হলে API স্বয়ংক্রিয়ভাবে refresh token দিয়ে একবার retry করবে; refresh token বাতিল হলে
  session clear করে স্বাভাবিক re-login message দেবে।
- Navigation icon-only; কোনো label নেই।
- Splash screen-এ app/src/main/res/drawable/icon.png দেখাবে।

এটি সম্পূর্ণ ১৫-বিভাগের production app নয়। বিদ্যমান MainActivity-তে feed, friend requests, shared spaces,
messages-এর প্রাথমিক UI আছে; কিন্তু FCM token registration/service, actual WebSocket Realtime,
Cloudinary upload UI, full group management, full admin console, read receipts sync, archive/pin UI,
threaded comment UI এবং complete profile editor এখনো আলাদা বাস্তবায়ন ও server-side deployment চায়।
এসবকে এই patch-এ সম্পন্ন বলে দাবি করা হচ্ছে না।

Build verification: এই প্যাকেজে Android SDK/Gradle build চালানো হয়নি। GitHub Actions-এ build করে
প্রথমে compile error যাচাই করুন; APK install/device test ছাড়া production-ready ধরে নেবেন না।
