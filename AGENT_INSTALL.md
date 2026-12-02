# CuteBot (ربات بامزه) - install and run guide for an agent

Target: Xiaomi M2010J19CG, Android 10 (API 29). Package: com.example.cutebot

## 1. Get the APK
- Repo: raminhalakoei1383-boop/cute-phone-bot (private, needs GitHub access)
- Go to Releases, open the newest "build-N" release, download app-debug.apk.
- Direct URL pattern: https://github.com/raminhalakoei1383-boop/cute-phone-bot/releases/download/build-N/app-debug.apk

## 2. Install
- Allow installing unknown apps for the browser or file manager that opened the APK.
- Open app-debug.apk and tap Install.
- If Play Protect blocks it, choose "Install anyway" (this is a self-built debug app).
- Via ADB (PC): adb install -r app-debug.apk

## 3. First run (inside the app, "ربات بامزه")
- Step 1: tap "اجازه نمایش روی برنامه‌ها" and enable overlay for CuteBot.
- Step 2: tap "فعال‌سازی کنترل گوشی", open the service "CuteBot" or "ربات بامزه" under Accessibility, and turn it on. Accept the warning.
- Step 3: return to the app and tap "بیدار کردن ربات". A blue robot face appears on screen.

## 4. Verify
- Drag the robot: it should move.
- Tap the robot: a menu opens. Tap "خداحافظ" to stop it.
- Tap the menu item "دستور صوتی" and say "خانه" (home). The phone should go to the home screen.
- Other voice examples: "برگرد", "چراغ رو روشن کن", "صدا بیشتر", "باتری", "تایمر", "دوربین", "اسکرول", "باز کن یوتیوب".
- Voice needs Google speech recognition (Google app). If it is missing, the app shows a message.

## 5. Troubleshooting
- Robot does not appear: overlay permission is missing (step 1).
- Control buttons say "اول کنترل گوشی را فعال کن": accessibility service is off (step 2).
- Voice says the device has no speech recognizer: install or update the Google app.
- APK install fails with a parse error: download again, the file may be incomplete.
- If the build is newer than the installed APK, uninstall first, then install again.

## 6. Limits
- Screenshot and reading screen text are not implemented.
- Tapping arbitrary text on screen (clickText) exists in code but is not wired to voice yet.
