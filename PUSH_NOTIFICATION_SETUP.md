# Push Notification Setup - Respond Button

This document explains the push notification feature that sends notifications to request owners when someone clicks the respond button.

## Overview

When a user clicks the "Respond" button on a blood request, the following happens:

1. **Local Notification**: The responder receives a local notification confirming their response
2. **Firestore Update**: A response document is stored in Firestore
3. **Push Notification**: If the request owner is on a different device, they receive a push notification via Firebase Cloud Messaging (FCM)

## Architecture

### Backend (`server/index.js`)
- **Endpoint**: `POST /api/notify_respond`
- **Purpose**: Receives respond events and sends FCM push notifications to request owners
- **Parameters**:
  - `requestId`: ID of the blood request
  - `responderToken`: FCM token of the responder
  - `bloodGroup`: Blood group of the request
  - `patientName`: Name of the patient
  - `targetToken`: FCM token of the request owner

### Android App (`app/src/main/java/com/example/bdc/`)
- **MainActivity.kt**: 
  - Contains `respondToRequest()` function that handles response logic
  - Contains new `sendPushNotificationToOwner()` function that calls the backend API
  - Uses OkHttp to make HTTP requests to the backend
  - Uses Kotlin Coroutines for async HTTP calls

- **BloodRequestAdapter.kt**: 
  - Contains the "Respond" button that triggers the response flow

- **NotificationHelper.kt**: 
  - Handles local notifications for the responder

## Configuration Steps

### 1. Update Backend URL

In [MainActivity.kt](app/src/main/java/com/example/bdc/MainActivity.kt), find the `sendPushNotificationToOwner()` function and update the backend URL:

```kotlin
val httpRequest = Request.Builder()
    .url("http://YOUR_BACKEND_URL:3000/api/notify_respond")  // <-- Update this
    .post(requestBody)
    .build()
```

**Examples**:
- Local development: `http://192.168.1.100:3000/api/notify_respond`
- Production server: `https://your-domain.com/api/notify_respond`

**Note**: For HTTPS URLs, ensure you have proper certificates. For HTTP URLs on Android 9+, update `network_security_config.xml`.

### 2. Backend Configuration

Ensure your backend (`server/index.js`) has:
- Firebase Admin SDK initialized with valid credentials
- OR `SERVER_KEY` environment variable set for legacy FCM API

### 3. Dependencies Added

The following new dependencies were added to [app/build.gradle.kts](app/build.gradle.kts):
```gradle
implementation("com.squareup.okhttp3:okhttp:4.11.0")
```

### 4. Permissions

The following permissions are already configured in [AndroidManifest.xml](app/src/main/AndroidManifest.xml):
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

## For Localhost/Development

If testing with a local backend on your computer:

1. **Get your computer's IP**: 
   - Windows: Run `ipconfig` in terminal, find IPv4 address
   - Update MainActivity.kt with this IP: `http://192.168.x.x:3000/api/notify_respond`

2. **Allow Android requests**:
   - Make sure your backend port (3000) is accessible from the device/emulator
   - Configure firewall if needed

3. **For HTTPS Local Testing**:
   - Create `res/xml/network_security_config.xml`:
   ```xml
   <?xml version="1.0" encoding="utf-8"?>
   <network-security-config>
       <domain-config cleartextTrafficPermitted="true">
           <domain includeSubdomains="true">192.168.1.100</domain>
       </domain-config>
   </network-security-config>
   ```
   - Reference it in AndroidManifest.xml under `<application>`:
   ```xml
   android:networkSecurityConfig="@xml/network_security_config"
   ```

## Flow Diagram

```
User clicks "Respond" Button
    ↓
showRespondDialog() displays confirmation
    ↓
User confirms
    ↓
respondToRequest() is called
    ├─→ Show local notification to responder
    ├─→ Save response to Firestore
    └─→ sendPushNotificationToOwner()
         └─→ HTTP POST to backend API
              └─→ Backend sends FCM notification to owner
                  └─→ Owner receives push notification
```

## Testing

### 1. Test Local Notification
- Click respond button
- Confirm the dialog
- Verify notification appears for responder

### 2. Test Push Notification
- Open app on Device A (request owner)
- Open app on Device B (responder)
- Device B: Click respond on a request from Device A
- Device A: Should receive push notification

### 3. Check Logs
- Android Logcat:
  ```
  PushNotification: Push notification sent successfully
  ```
- Backend server logs should show the request received

## Error Handling

If push notifications aren't being sent:

1. **Check FCM tokens**:
   - Look at Logcat: `FCM_TOKEN` tag
   - Verify tokens are being saved correctly

2. **Check backend connectivity**:
   - Verify the URL is correct
   - Check firewalls/network configuration
   - Look at backend server logs for errors

3. **Check Firebase setup**:
   - Verify `google-services.json` is present in `app/`
   - Check Firebase console for messaging configuration
   - Ensure FCM is enabled in Firebase project

4. **Check request owner token**:
   - Ensure `request.ownerToken` is populated when creating requests
   - Look at Firestore to verify tokens are stored

## Code Changes Summary

### Added to MainActivity.kt:
- Import statements for OkHttp and Coroutines
- `httpClient: OkHttpClient` field
- `coroutineScope: CoroutineScope` field
- `sendPushNotificationToOwner()` function
- Call to `sendPushNotificationToOwner()` in `respondToRequest()`

### Updated build.gradle.kts:
- Added OkHttp dependency

## Future Enhancements

- Add retry logic for failed push notifications
- Add config file for backend URL instead of hardcoding
- Add analytics to track response rates
- Add rich notifications with patient image/details
- Add notification actions (accept/decline directly from notification)
