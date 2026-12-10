# Android FCM setup

The Firebase Android app is registered as `com.vishwas34s.networkersmobile` in project `networkers-family`.

## Backend credentials

`google-services.json` configures the Android client. It is **not** a server credential and must not be used by the backend to send messages.

1. In Firebase Console, open project `networkers-family` and go to **Project settings → Service accounts → Generate new private key**. Download the service-account JSON securely.
2. Base64-encode the complete JSON and set these backend environment variables in the deployment host (and in `backend/.env` for local development):
   - `FIREBASE_PROJECT_ID=networkers-family`
   - `FIREBASE_CREDENTIALS_BASE64=<base64 service-account JSON>`
3. For PowerShell local setup, encode without line breaks:

   ```powershell
   [Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\secure\firebase-service-account.json"))
   ```

4. Restart/redeploy the backend. `GET /api/notifications/fcm/status` (authenticated) returns `{ "configured": true }` under `data` when credentials load.

Never commit, paste into chat, or ship the service-account key in the Android app. The Firebase Android `google-services.json` contains client configuration; keep it in the Android app's `app/` directory according to the Android Gradle plugin setup.

## Authenticated API

All endpoints below use the existing app JWT as `Authorization: Bearer <jwt>`.

- Register or refresh a device token after login and whenever Firebase rotates it:
  `POST /api/notifications/fcm/tokens`
  ```json
  { "token": "<FCM registration token>", "platform": "ANDROID" }
  ```
- Remove the current account's token on logout:
  `DELETE /api/notifications/fcm/tokens`
  ```json
  { "token": "<FCM registration token>" }
  ```

The backend saves an in-app notification first, then independently sends Android FCM and existing browser Web Push. Android FCM messages have high transport priority and include a notification payload through the Android SDK's foreground/background handling plus data fields `title`, `body`, `actionUrl`, `notificationId`, and `type`. The app should use local notifications in foreground and create the `networkers_notifications` high-importance Android notification channel. Android 13+ also requires runtime `POST_NOTIFICATIONS` permission. Delivery/display behavior is still subject to device settings and OS policy.
