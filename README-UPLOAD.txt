PRISM functional update patch

Upload/replace these files at exactly the same paths in your GitHub repository.
Do not delete your existing SplashActivity.java, Gradle wrapper, existing drawables, or google-services.json.

New files:
- PrismApi.java
- PrismNotification.java
- supabase/migrations/003_prism_social_core.sql

Existing files to replace:
- MainActivity.java
- AuthActivity.java
- OnboardingActivity.java
- PrismConfig.java
- AndroidManifest.xml
- app/build.gradle
- styles.xml

Required already-uploaded resources:
app/src/main/res/drawable/icon.png
app/src/main/res/drawable/image1.jpg
app/src/main/res/drawable/image2.jpg
app/src/main/res/drawable/image3.jpg
app/src/main/res/raw/prism_notify.wav
app/google-services.json

Important:
This is a working first social-core implementation, not a finished Facebook/Instagram parity clone.
Implemented in this patch: Supabase REST access, feed read/create, likes, comments, people search,
friend request creation, sign-out, password visibility, onboarding image display, local notification
channel sound, back-to-home/double-back exit.
Not implemented yet: image upload UI, friend request acceptance screen, full conversation UI,
message realtime, FCM token registration/FCM service, comment threading UI, reaction counts/liker
lists, moderation/report UI. These require further code and deployment.
The SQL is additive. Run it once in Supabase SQL Editor after reviewing it.
Security note: do not expose service-role keys or FCM service account JSON in Android.
The SQL policies are a starter set and must be tightened before public production.
Build has not been verified in this environment.
