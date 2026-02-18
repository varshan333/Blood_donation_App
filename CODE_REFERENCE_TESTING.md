# Code Reference & Testing Guide

## Code Structure Overview

### New Function Added: `sendPushNotificationToOwner()`

**Location**: `MainActivity.kt` (after `respondToRequest()` function, around line 240)

```kotlin
private fun sendPushNotificationToOwner(request: BloodRequest, responderToken: String?) {
    // Launches on Main thread, HTTP call happens on background thread
    coroutineScope.launch {
        try {
            // 1. Build JSON payload with all necessary data
            val jsonBody = JSONObject().apply {
                put("requestId", request.id)
                put("responderToken", responderToken ?: "")
                put("bloodGroup", request.bloodGroup)
                put("patientName", request.patientName)
                put("targetToken", request.ownerToken ?: "")
            }
            
            // 2. Convert JSON to request body
            val requestBody = jsonBody.toString()
                .toRequestBody("application/json".toMediaType())
            
            // 3. Build HTTP request
            val httpRequest = Request.Builder()
                .url("http://your-backend-url:3000/api/notify_respond")
                .post(requestBody)
                .build()
            
            // 4. Execute request (blocking call in coroutine context)
            val response = httpClient.newCall(httpRequest).execute()
            val responseBody = response.body?.string()
            
            // 5. Log results
            if (response.isSuccessful) {
                android.util.Log.d("PushNotification", "Push notification sent successfully: $responseBody")
            } else {
                android.util.Log.e("PushNotification", "Failed to send push notification: ${response.code}")
            }
        } catch (e: Exception) {
            android.util.Log.e("PushNotification", "Error sending push notification", e)
        }
    }
}
```

## API Request Format

### Endpoint
```
POST /api/notify_respond
Content-Type: application/json
```

### Request Body Example
```json
{
  "requestId": "1",
  "responderToken": "eM_ZpJ5kS9Q:APA91bH2L_PQ3h...",
  "bloodGroup": "B+",
  "patientName": "John Doe",
  "targetToken": "dG_XpK6kT9R:APA92cI3M_QR4i..."
}
```

### Response Examples

#### Success (200)
```json
{
  "ok": true,
  "method": "admin",
  "resp": "message-id-12345"
}
```

#### Error - Token Not Found (404)
```json
{
  "error": "Target token not found for given requestId"
}
```

#### Error - Missing Fields (400)
```json
{
  "error": "requestId or targetToken is required"
}
```

## Integration Testing Guide

### Manual Testing Procedure

#### Setup
1. Two Android devices/emulators
2. Backend server running on accessible URL
3. Firebase configured with valid credentials

#### Test Case 1: Basic Response Flow

```
Step 1: Device A (Owner) - Create Request
- Open app on Device A
- Click FAB (+) button
- Fill form:
  - Patient Name: "Test Patient"
  - Blood Group: "B+"
  - Hospital: "Test Hospital"
  - Contact: "123456789"
  - Urgency: "Emergency"
- Submit
- Note the generated request ID

Step 2: Device B (Responder) - Respond to Request
- Open app on Device B
- Find the request from Device A in the list
- Click "Respond" button
- Click "Yes" in confirmation dialog
- Observe: Local notification appears on Device B

Step 3: Verify Backend Call
- Check backend server logs
- Should see POST request to /api/notify_respond
- Check request body has all 5 fields

Step 4: Device A - Verify Push Notification
- Device A should receive push notification
- If app is closed, notification appears in notification tray
- If app is open, handled by BloodRequestMessagingService
```

#### Test Case 2: Error Handling - No Internet

```
Step 1: Disable network on Device B
- Go to Settings → Airplane Mode: ON
- OR disconnect from WiFi

Step 2: Click Respond on Device B
- Local notification appears (confirms app still works)
- Check Logcat for error: "Error sending push notification"

Step 3: Re-enable network
- No automatic retry (by design, to avoid delays)
- User can try responding again if needed
```

#### Test Case 3: Same Device Response

```
Step 1: Device A creates request
- Note Device A's FCM token from Logcat (FCM_TOKEN tag)
- Observe that request has ownerToken = A's token

Step 2: On same Device A, click Respond
- Local notification should appear immediately
- No HTTP call to backend (skipped as optimization)
- Check Logcat: "Response written (local)"
```

## Logcat Debugging

### Important Logs to Monitor

#### FCM Token Registration
```
I/FCM_TOKEN: Token: eM_ZpJ5kS9Q:APA91bH2L_PQ3h...
```

#### Response to Request
```
D/Firestore: Response written
```

#### Push Notification Success
```
D/PushNotification: Push notification sent successfully: {"ok":true,"method":"admin",...}
```

#### Push Notification Error
```
E/PushNotification: Failed to send push notification: 404
E/PushNotification: Error sending push notification: java.net.UnknownHostException: your-backend-url
```

#### Network Configuration
```
D/Network: Connecting to http://192.168.1.100:3000/api/notify_respond
```

## Mock Server Testing (Optional)

If you don't have the Node backend running, you can test the Android app locally:

### Using `requests` Python library to simulate backend:
```bash
pip install flask
```

Create `mock_backend.py`:
```python
from flask import Flask, request, jsonify

app = Flask(__name__)

@app.route('/api/notify_respond', methods=['POST'])
def notify_respond():
    data = request.json
    print(f"Received: {data}")
    return jsonify({
        "ok": True,
        "method": "mock",
        "resp": "mock-message-id"
    })

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=3000)
```

Run: `python mock_backend.py`

Then use IP:3000 as your backend URL.

## Debugging Checklist

- [ ] Check if backend URL is correct in MainActivity.kt
- [ ] Verify backend server is running
- [ ] Check network connectivity between Android and backend
- [ ] Verify both devices have valid FCM tokens (check Logcat)
- [ ] Ensure request.ownerToken is populated (check Firestore)
- [ ] Check backend logs for incoming requests
- [ ] Verify Firebase Messaging Service is registered (check AndroidManifest.xml)
- [ ] Confirm notification permission is granted on target device
- [ ] Monitor Logcat for any exceptions

## Performance Considerations

- HTTP request timeout: Default OkHttp timeout (30 seconds)
- No retry logic: First attempt only (can be added if needed)
- Async execution: Doesn't block UI thread
- Small payload: ~200 bytes JSON
- Network usage: ~1KB per response including headers

## Security Considerations

1. **FCM Tokens**: Currently transmitted in plain JSON
   - In production, consider encrypting tokens
   - Use HTTPS for all network calls

2. **Authentication**: Currently no API authentication
   - Add API key or bearer token in production
   - Validate requests on backend

3. **HTTPS**: Use HTTPS URLs in production
   - Configure proper SSL certificates
   - Certificate pinning recommended for critical apps

4. **Data Validation**: Backend should validate all fields

## Example Integration in Custom Code

If you want to trigger notifications from other places:

```kotlin
// From any Activity/Fragment with access to MainActivity context
private fun triggerResponse(request: BloodRequest) {
    val mainActivity = context as? MainActivity
    // Note: sendPushNotificationToOwner is private, you'd need to make it internal/public
    // Or call respondToRequest directly
}
```

To make sendPushNotificationToOwner accessible:

```kotlin
// Option 1: Make it public (in MainActivity.kt)
fun sendPushNotificationToOwner(request: BloodRequest, responderToken: String?) {
    // ... implementation
}

// Option 2: Create a utility function
object NotificationManager {
    fun sendResponseNotification(
        context: Context,
        request: BloodRequest,
        responderToken: String?
    ) {
        // Implementation
    }
}
```

## API Rate Limiting (Future Enhancement)

If needed, add to `sendPushNotificationToOwner()`:
```kotlin
private var lastNotificationTime = 0L
private val NOTIFICATION_THROTTLE_MS = 1000 // 1 second

private fun shouldSendNotification(): Boolean {
    val now = System.currentTimeMillis()
    return (now - lastNotificationTime) >= NOTIFICATION_THROTTLE_MS
        .also { lastNotificationTime = now }
}
```

---

**For configuration instructions, see**: `BACKEND_URL_CONFIGURATION.md`
**For complete setup guide, see**: `PUSH_NOTIFICATION_SETUP.md`
