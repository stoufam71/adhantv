# Data safety form: draft answers

Play Console › Policy and programs › App content › Data safety. Each answer marked **confirm** is a judgement call you should check against Google's current definitions before submitting.

## Data collection and security

- Does your app collect or share any of the required user data types? **Yes**. Firebase Analytics and Crashlytics send usage, crash reports and app IDs to Google for the developer. The TV's IP address also goes to ipwho.is, which returns an approximate location.
- Is all of the user data collected by your app encrypted in transit? **Yes**. Every request uses HTTPS.
- Do you provide a way for users to request that their data is deleted? **Yes**: by email to the contact address in the privacy policy. Firebase Analytics data is deleted through the Firebase console (User deletion API) on request; Crashlytics reports expire after 90 days.

## Data types

- **Location › Approximate location**
  - Collected: **Yes** (confirm). Shared: **No**. Requests to a service provider acting for the app are not sharing.
  - Processed ephemerally: **Yes**. Only the city name is kept, on the device.
  - Required or optional: **Optional** (confirm). The user can pick a city by hand, and a picked city is never re-detected unless they choose "Deteksi ulang".
  - Purpose: **App functionality** (prayer times for the user's city), and **Analytics** (Google Analytics derives country and city from the IP address).
- **App activity › App interactions** (Firebase Analytics: screens opened, time in app)
  - Collected: **Yes**. Shared: **No** (Google is a service provider). Processed ephemerally: **No**.
  - Required or optional: **Required** (there is no in-app opt-out).
  - Purpose: **Analytics**.
- **App info and performance › Crash logs** and **› Diagnostics** (Firebase Crashlytics; Analytics also reports app start and engagement)
  - Collected: **Yes**. Shared: **No**. Processed ephemerally: **No**. Required.
  - Purpose: **Analytics** and **App functionality** (fixing crashes).
- **Device or other IDs** (Firebase app instance ID and Firebase installation ID; not the advertising ID, which the app removes)
  - Collected: **Yes**. Shared: **No**. Processed ephemerally: **No**. Required.
  - Purpose: **Analytics** and **App functionality**.
- Every other data type (personal info, financial info, health, messages, photos, audio, files, calendar, contacts, web browsing): **not collected, not shared**.
- Advertising ID declaration (App content › Advertising ID): **No**. The app removes `com.google.android.gms.permission.AD_ID` and turns off ad ID collection in Firebase Analytics.

## Other App content forms

- Ads: **No ads**.
- App access: **All functionality available without special access** (no login).
- Target audience: **18 and over** is the simplest choice for a general-audience utility (confirm); a younger audience triggers the Families policy.
- Content rating: complete the questionnaire as a utility with no user-generated content, no violence and no purchases.
- News app: **No**. Government app: **No**. Health app: **No**. Financial features: **None**.
