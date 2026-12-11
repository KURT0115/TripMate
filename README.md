# TripMate Firebase Authentication

## Run the project

The Firebase configuration for tripmate-0515 is included in app/google-services.json.

1. Under Authentication → Sign-in method, enable Email/Password and save.
2. Open the TourGuideApp folder in the latest stable Android Studio, sync Gradle, and run the app on an internet-connected emulator or phone. Accept any prompts for the project's Android SDK 37.
3. Register a fresh demo account. Open Profile, confirm the email, and tap Log out. Try logging in with a wrong password, then the correct one. Log out again and press Back to check that the dashboard stays closed.

## Screen recording and voice-over

Aim for about four minutes. Use a demo account and keep the password masked.

| Time | Show on screen | Suggested voice-over |
| --- | --- | --- |
| 0:00–0:20 | TripMate login screen | “Hi, I’m Kurt Vidal. TripMate is my Android travel guide. It shows an upcoming trip, notifications, and popular destinations. I added accounts so users sign in before opening the dashboard.” |
| 0:20–1:00 | Tap Create an account. Enter your name, a fresh demo email and a password. Tap Register. | “I’ll create an account using an email and password. Once Firebase confirms the registration, TripMate opens the dashboard.” |
| 1:00–1:35 | Show your Home greeting, tap Trips, select a day, then tap Profile. Show the email and tap Log out. | “This is the Tokyo trip from my original app. In Profile I can see which account is active. Logging out ends the session and takes me back to the login screen.” |
| 1:35–2:00 | Log in with the same account. | “This time I’m using the account I just registered. Firebase checks the credentials before the dashboard opens.” |
| 2:00–2:40 | Show the app module’s build.gradle.kts, then highlight the filename google-services.json in the project tree. | “This configuration file connects my Android package to my Firebase project. The Google services plugin reads it during the build. The Firebase Authentication dependency lets my Java code register and sign in users.” |
| 2:40–3:25 | Open AuthActivity.java and show authenticate(), observeRequest(), and onStart(). | “Here I check the email and password fields. Register calls createUserWithEmailAndPassword. Login calls signInWithEmailAndPassword. The app waits for the result before opening the dashboard, and shows a message if the request fails. When the app reopens, it checks whether the user is already signed in.” |
| 3:25–4:00 | Show profile() in TripPages.java and openLogin() in MainActivity.java. Return to the emulator, log out, and press Back. | “The logout button calls signOut, then clears the previous screens. Pressing Back after logout can’t reopen the dashboard. That completes registration, login, and logout in TripMate.” |

Submit your voice-over recording as `KurtJershonVidal_FirestoreAuth.mp4` and include your GitHub repository link.
