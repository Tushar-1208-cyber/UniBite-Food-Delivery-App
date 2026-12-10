# UniBite

UniBite is an Android food ordering app for a campus. Students browse the menu, add
dishes to the cart, place an order, and track the delivery.

## Features

- Email login and registration with Firebase Authentication. The user must verify the email before the first login.
- Profile photo upload to Firebase Storage.
- Home screen with a search-free category strip, deal of the day, and four filters: Recommended, Popular, Healthy, Sale.
- Dish detail screen with price, description, calories, fat values, and an add to cart button.
- Cart with quantity control, live subtotal, delivery fee, and tax. The cart is saved on the phone, so it stays after the app restarts.
- "Place Order" creates an order id, clears the cart, and opens the track order screen. The order is saved on the phone and stays after a restart.
- Order history lists every placed order. Tap an order to open its track order screen.
- Track order screen with the real order id, order time, progress steps, and a call button for the delivery partner.
- Profile screen with name, email, address, phone, and logout.
- "Ask AI" chat: Gemini answers food questions and picks a dish from the menu. If the AI
  service is busy, the app shows a local menu pick instead.
- Register screen checks the email format, the 6 character password, and the 10 digit phone number.

## Tech stack

- Java, Android SDK 34, minimum SDK 33
- Firebase Authentication, Realtime Database, Firestore, Storage
- Material Components, ConstraintLayout, RecyclerView, Glide, Picasso

## Build and run

1. Open the project in Android Studio, or use the command line.
2. Build the debug APK:

   ```bash
   ./gradlew assembleDebug
   ```

3. Install it on a device or emulator:

   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

4. Start the app:

   ```bash
   adb shell am start -n com.example.fooddelievery/com.example.OpeningPage
   ```

Firebase settings are read from `app/google-services.json`. Replace that file with your
own project file to use a different Firebase project.

The AI chat needs a Gemini API key. Add this line to `local.properties` (the file is not
in git), then rebuild:

```properties
GEMINI_API_KEY=your_key_here
```

## Screens

| Screen | Class |
| --- | --- |
| Opening | `OpeningPage` |
| Login | `Login` |
| Register | `Register` |
| Photo picker | `profilepicker` |
| Home and menu | `main` |
| Dish detail | `itemPage` |
| Cart | `CartPage` |
| Track order | `TrackOrderPage` |
| Order history | `OrderHistoryPage` |
| Profile | `ProfilePage` |
| AI chat | `AiAssistantPage` |

## Tests

The cart and order logic have local unit tests. Run them with:

```bash
./gradlew testDebugUnitTest
```

The app icon is an adaptive icon (brand yellow with a dark cookie mark) in
`res/drawable/ic_launcher_background.xml` and `res/drawable/ic_launcher_foreground.xml`.
