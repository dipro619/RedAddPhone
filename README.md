# RedAddPhone

Digital wellbeing + fitness + eco habits for Android 10 (API 29)+.
Kotlin, Jetpack Compose (Material 3), MVVM, Room, WorkManager, foreground services.

## Open & run
1. Android Studio Koala (2024.1) or newer -> **Open** this folder -> let Gradle sync (JDK 17).
2. Run on a **physical device** (step sensor + usage access are not reliable on emulators).
3. In the app: **Profile tab -> Permissions**, grant each row:
   - Usage access (screen time, unlocks)
   - Accessibility service -> enable "RedAddPhone" (app launch detection for limits / mindful pause)
   - Display over other apps (lets the block / breathing screen appear over other apps on Android 10+)
   - Physical activity, Notifications, Do Not Disturb access

## Project layout (MVVM)
```
app/src/main/java/com/redaddphone/app
  RedAddApp.kt  MainActivity.kt
  data/     Entities, Daos, AppDatabase (Room), Prefs, AppRepository  <- single source of truth
  util/     UsageStatsHelper, Permissions, Notifier, EcoMath
  service/  StepCounterService (health FGS), FocusService (Pomodoro + DND),
            AppMonitorService (AccessibilityService), BootReceiver
  worker/   ReminderWorker + ReminderScheduler (20-20-20, hydration)
  ui/       RedAddRoot (bottom nav), theme/, components/ (glass UI, ring, tree),
            dashboard/, focus/, fitness/, profile/  (each: Screen + ViewModel),
            block/ (BlockActivity, MindfulPauseActivity)
```

## Room schema (v1)
| table | columns |
|---|---|
| daily_stats | **date** PK, steps, screenTimeMs, unlockCount, ecoPoints, focusMinutes, cyclingKm |
| app_limits | **packageName** PK, label, dailyLimitMin (0 = none), mindfulPause |
| eco_log | **date + challengeId** PK, points |
| focus_sessions | **id** PK (auto), startedAt, minutes, completed |

## Notes
- The gradle-wrapper JAR is not included; Android Studio will use/download Gradle 8.7 automatically.
- Accessibility-based blocking is allowed on Google Play only with a clear in-app disclosure and a
  Play Console declaration. Keep the "reads only the foreground app name" wording.
- Step counting: TYPE_STEP_COUNTER is cumulative since boot; AppRepository.computeSteps() turns it into
  per-day steps and handles midnight and reboots.
- CO2 estimate: 0.75 m stride, 192 g CO2/km for an average car.
