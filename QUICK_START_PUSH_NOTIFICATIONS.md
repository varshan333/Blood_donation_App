# Quick Start Guide - Push Notifications on Respond

## What's Changed

Push notifications are now enabled when someone clicks the "Respond" button on a blood request. Here's what happens:

1. ✅ Responder clicks "Respond" button
2. ✅ Local notification shown to responder
3. ✅ Response saved to Firestore
4. ✅ **NEW: Push notification sent to request owner's device via backend API**

## Files Modified

1. **app/src/main/java/com/example/bdc/MainActivity.kt**
   - Added OkHttp imports
   - Added Coroutines imports
   - Added `httpClient` and `coroutineScope` fields
   - Added `sendPushNotificationToOwner()` function
   - Modified `respondToRequest()` to call the new function

2. **app/build.gradle.kts**
   - Added OkHttp dependency: `com.squareup.okhttp3:okhttp:4.11.0`

3. **Created: PUSH_NOTIFICATION_SETUP.md**
   - Complete setup and configuration guide
   - Troubleshooting steps
   - Development/testing instructions

## Critical Configuration Required

**In MainActivity.kt line ~246, update the backend URL:**

```kotlin
// BEFORE (current):
.url("http://your-backend-url:3000/api/notify_respond")

// AFTER (your actual URL):
.url("http://192.168.1.100:3000/api/notify_respond")  // for local dev
// OR
.url("https://your-production-server.com/api/notify_respond")  // for production
```

## How It Works

### When Respond Button is Clicked:

```
respondToRequest()
├─ Show local notification to responder
├─ Save response to Firestore
└─ sendPushNotificationToOwner()
   └─ POST to backend: /api/notify_respond
      ├─ requestId
      ├─ responderToken
      ├─ bloodGroup
      ├─ patientName
      └─ targetToken (request owner's FCM token)
         ↓
      Backend sends FCM notification to request owner
```

### Backend Endpoint

**URL**: `POST /api/notify_respond`

**Request Body**:
```json
{
  "requestId": "1",
  "responderToken": "FCM_TOKEN_OF_RESPONDER",
  "bloodGroup": "B+",
  "patientName": "John Doe",
  "targetToken": "FCM_TOKEN_OF_REQUEST_OWNER"
}
```

The backend endpoint at `server/index.js` is already configured to handle this.

## Permissions

✅ Already configured in AndroidManifest.xml:
- `android.permission.INTERNET` - for HTTP requests
- `android.permission.POST_NOTIFICATIONS` - for notifications

## Next Steps

1. **Update the backend URL** in MainActivity.kt (line ~246)
2. **Sync Gradle**: Android Studio will prompt to sync
3. **Test locally**: 
   - Use two devices or emulators
   - Create a request on Device A
   - Click respond on Device B
   - Verify Device A receives notification
4. **Deploy**: Configure production backend URL and deploy

## Testing Checklist

- [ ] Local notification appears when responding ✅
- [ ] Firestore response document is created ✅
- [ ] Backend receives the API call (check server logs)
- [ ] Request owner receives push notification
- [ ] App handles network errors gracefully

## Logging

Check Android Logcat for these tags:
- `PushNotification` - Push notification API calls
- `FCM_TOKEN` - FCM token generation
- `Firestore` - Firestore operations

## Troubleshooting

See detailed troubleshooting in `PUSH_NOTIFICATION_SETUP.md`.

Common issues:
1. Backend URL not updated → Update in MainActivity.kt
2. Request owner token is null → Ensure `ownerToken` is set when creating requests
3. Network timeout → Check firewall and backend URL
4. Firebase not configured → Verify `google-services.json` exists in app folder
