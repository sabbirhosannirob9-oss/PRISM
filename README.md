# PRISM — Connected Intelligence Platform

Native Android Java + XML foundation. Package: `com.prism.intelligence`.

## Included
- Android Gradle project (JDK 17 / Gradle 8.9 / AGP 8.7.3)
- Splash screen and 3-step onboarding
- Supabase email/password sign-up and sign-in through Auth REST
- Session persistence in app-private SharedPreferences
- Five-tab native dashboard shell
- GitHub Actions workflow to build and upload a debug APK

## Build
GitHub Actions -> PRISM Android Build -> Run workflow. The APK is uploaded as `PRISM-debug-apk`.

## Supabase
The app contains only the project's publishable key. Never add a service-role key, FCM service-account JSON, or server secret to this repository or Android app.

## Onboarding backgrounds
Current backgrounds are lightweight native gradient drawables. Replace `bg_space_one.xml`, `bg_space_two.xml`, and `bg_space_three.xml` with photo-backed resources when final approved images are supplied.
