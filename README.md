# تقویم شمسی — Android Home-screen Widget

A small native Android app that adds a Solar Hijri date widget to the home screen.
The widget shows the current weekday, day number, month, and year. Tapping the widget
opens a complete month grid with previous/next-month navigation. Fridays are marked
in red and the current date is highlighted.

## Target device

Designed for recent Samsung Galaxy devices, including the Galaxy A36. It uses standard
Android App Widgets and has no third-party runtime dependencies. The date is calculated
from the phone's local date/time zone.

## Build in Android Studio

1. Install Android Studio with Android SDK Platform 36 and a JDK 17 Gradle runtime.
2. Open this `solar_hijri_widget` folder in Android Studio.
3. Allow Gradle to sync. The project uses Android Gradle Plugin 8.13.0 and Java 17.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. The debug APK will be created at `app/build/outputs/apk/debug/app-debug.apk`.
6. Transfer the APK to the Galaxy A36 and install it. Approve the Android prompt to allow
   installation from that source if asked.

## Add the widget on the Galaxy A36

1. Install and open **تقویم شمسی** once.
2. Return to the home screen and long-press an empty area.
3. Tap **Widgets**, find **تقویم شمسی**, and choose the widget size.
4. Drag it onto the home screen. Tap the widget to open the full month view.

## Notes

- The calendar uses the Solar Hijri/Jalaali break-year conversion algorithm and does not
  depend on the phone's display language.
- The widget refreshes when the system date, time, time zone, or device locale changes,
  and periodically (Android enforces a minimum 30-minute periodic widget interval).
- No permissions or network access are required.
- This delivery is the Android Studio source project. It has not been compiled into an APK
  in this environment because the Android SDK and Gradle build tools are not installed.
