# Basic Growth — Android

Native Android version of Basic Growth, based on the supplied web application and Figma reference.

## Features
- Firebase Authentication: sign in, registration, password reset, and sign out
- Home dashboard with muscle-group selection and exercise recommendations
- Exercise instructions and adding an exercise to a selected date
- Monthly workout calendar with previous/next month and Today navigation
- Day planning: add exercises, mark a day as a rest day, mark exercises complete, or remove them
- Profile statistics and completed-workout history
- About page and four-tab bottom navigation
- Workout schedules saved to Cloud Firestore at `users/{uid}/days/{yyyy-MM-dd}`

## Open in Android Studio
1. Open this folder (`BasicGrowth-Android`) in Android Studio.
2. Allow Gradle sync to finish.
3. Confirm `app/google-services.json` belongs to the same Firebase project used for your web app.
4. In Firebase Console, enable **Email/Password** under Authentication.
5. Create/enable **Cloud Firestore** and apply the rules below.
6. Run the app on an Android device or emulator.

## Firestore rules
The Android app uses the same per-user schedule structure as the web app. Apply the rules from `firestore.rules` in the Firebase Console.

## Notes
- The visual style follows the supplied Figma reference: deep green backgrounds, lime accents, rounded cards, and bottom navigation.
- The body graphic is a simplified native illustration; muscle groups are selectable from the labeled list below it.
- The project could not be Gradle-built in this environment because the Gradle distribution could not be downloaded (network access was unavailable). Open it in Android Studio to sync and build locally.
