# Architecture Diagram - Push Notifications System

## System Architecture

```
┌────────────────────────────────────────────────────────────────────────┐
│                         BLOOD DONATION CHAIN                           │
└────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────┐                    ┌──────────────────────────┐
│   DEVICE A              │                    │   DEVICE B               │
│  (Request Owner)        │                    │  (Responder)             │
│                         │                    │                          │
│ ┌─────────────────────┐ │                    │ ┌────────────────────┐   │
│ │  Blood Request App  │ │                    │ │  Blood Request App │   │
│ │  FCM Token: A123    │ │                    │ │  FCM Token: B456   │   │
│ │                     │ │                    │ │                    │   │
│ │ [Request Details]   │ │                    │ │ [Request List]     │   │
│ │ • Patient: John     │ │                    │ │ • John's B+ Req    │   │
│ │ • Blood: B+         │ │                    │ │ • Jane's O- Req    │   │
│ │ • Urgency: Emergency│ │                    │ │                    │   │
│ │ • Owner Token: A123 │ │                    │ │ [Respond Button]   │   │
│ │                     │ │                    │ │                    │   │
│ └──────────┬──────────┘ │                    │ └────────┬───────────┘   │
│            │            │                    │          │               │
│         Creates         │                    │      Clicks             │
│         Request         │                    │      Respond             │
│            │            │                    │          │               │
│            └───────────────────────┬──────────────────────┘               │
│                                    │                                      │
└────────────────────────────────────┼──────────────────────────────────────┘
                                     │
                     ┌───────────────┴───────────────┐
                     │                               │
                     ▼                               ▼
            ┌─────────────────┐          ┌────────────────────┐
            │  FIREBASE FCM   │          │   GOOGLE FIRESTORE │
            │   Service       │          │     Database       │
            │                 │          │                    │
            │ • Manages       │          │ Collections:       │
            │   tokens        │          │ • requests         │
            │ • Routes msgs   │          │ • responses        │
            │                 │          │ • users            │
            └────────┬────────┘          └────────────────────┘
                     │
                     │ ┌─────────────────────────────────────┐
                     │ │ NEW FLOW: Push Notification        │
                     │ │ (What we implemented)              │
                     └─┤                                     │
                       └─────────────────────────────────────┘
                     │
        ┌────────────┴────────────┐
        │                         │
        │   Message Payload       │
        │   ┌──────────────────┐  │
        │   │ title: Someone   │  │
        │   │ responded...     │  │
        │   │                  │  │
        │   │ data: {          │  │
        │   │  requestId: #1   │  │
        │   │  bloodGroup: B+  │  │
        │   │ }                │  │
        │   └──────────────────┘  │
        │                         │
        └────────────────────────────┐
                                     │
                     ┌───────────────┴───────────────┐
                     │                               │
                     ▼                               ▼
            ┌─────────────────┐          ┌──────────────────────┐
            │  BACKEND API    │          │  DEVICE A            │
            │ /api/notify_    │          │  NotificationManager │
            │  respond        │          │                      │
            │                 │          │ Shows notification:  │
            │ ┌─────────────┐ │          │ "A responder has     │
            │ │ Receives:   │ │          │  offered to help"    │
            │ │ request     │ │          │                      │
            │ │ responder   │ │          │ User taps → Opens    │
            │ │ blood group │ │          │ request details      │
            │ │ patient name│ │          │                      │
            │ │ target      │ │          └──────────────────────┘
            │ │ token       │ │
            │ └────────┬────┘ │
            │          │      │
            │     Validates   │
            │     & Sends via │
            │     FCM Admin   │
            │   or Legacy API │
            │          │      │
            └──────────┬──────┘
                       │
                       ▼
              Send to Device A's
              FCM Token: A123
```

## Detailed Flow Sequence Diagram

```
Device B                Backend               Firebase            Device A
(Responder)            /api/notify_           Cloud              (Owner)
                       respond               Messaging
   │                      │                     │                   │
   │  User clicks          │                     │                   │
   │  Respond Button       │                     │                   │
   ├─ showRespondDialog()  │                     │                   │
   │                       │                     │                   │
   │  User confirms        │                     │                   │
   │  "Yes"                │                     │                   │
   │                       │                     │                   │
   ├─ respondToRequest()   │                     │                   │
   │  1. Local notification│                     │                   │
   │  2. Save to Firestore │                     │                   │
   │                       │                     │                   │
   ├─ sendPushNotification│                     │                   │
   │  ToOwner()            │                     │                   │
   │                       │                     │                   │
   │  HTTP POST            │                     │                   │
   ├──────────────────────>│                     │                   │
   │  {                    │                     │                   │
   │    requestId: "1"     │                     │                   │
   │    responderToken:    │                     │                   │
   │      "B456"           │                     │                   │
   │    bloodGroup: "B+"   │                     │                   │
   │    patientName: "John"│                     │                   │
   │    targetToken:       │                     │                   │
   │      "A123"           │                     │                   │
   │  }                    │                     │                   │
   │                       │                     │                   │
   │                   Parse & Validate          │                   │
   │                       │                     │                   │
   │                   Lookup Target             │                   │
   │                   Token (A123)              │                   │
   │                       │                     │                   │
   │                   Send FCM Message          │                   │
   │                       ├────────────────────>│                   │
   │                       │  {                  │                   │
   │                       │   to: "A123"        │                   │
   │                       │   title: "Someone   │                   │
   │                       │   responded..."     │                   │
   │                       │   data: {...}       │                   │
   │                       │  }                  │                   │
   │                       │                     │                   │
   │  HTTP 200 OK          │                     │  Deliver via      │
   │<──────────────────────┤                     │  FCM              │
   │  {                    │                     │  │                │
   │    ok: true           │                     │  └───────────────>│
   │  }                    │                     │                   │
   │                       │                     │                Device A
   │  Log Success          │                     │  receives message │
   │                       │                     │                   │
   │  [Process Complete]   │                     │  Display          │
   │                       │                     │  Notification     │
   │                       │                     │  ✓ "A responder   │
   │                       │                     │     offered to    │
   │                       │                     │     help"         │
   │                       │                     │                   │
```

## Component Interaction Diagram

```
┌──────────────────────────────────────────────────────────────┐
│                     BloodRequestAdapter                       │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  respondButton.setOnClickListener {                    │  │
│  │    onRespondClick(request) ──────────────┐            │  │
│  └────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
                                                   │
                                                   ▼
┌──────────────────────────────────────────────────────────────┐
│                       MainActivity                            │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  private fun showRespondDialog(request) {              │  │
│  │    AlertDialog → onPositiveButton →                    │  │
│  │    respondToRequest(request)                           │  │
│  │  }                                                     │  │
│  └────────────────────────────────────────────────────────┘  │
│                           │                                    │
│                           ▼                                    │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  private fun respondToRequest(request) {               │  │
│  │    1. Show local notification (NotificationHelper)     │  │
│  │    2. Save response to Firestore                       │  │
│  │    3. Call sendPushNotificationToOwner()  ────┐        │  │
│  │  }                                            │        │  │
│  └────────────────────────────────────────────────────────┘  │
│                                                    │           │
│                                                    ▼           │
│  ┌────────────────────────────────────────────────────────┐  │
│  │  private fun sendPushNotificationToOwner(..) {          │  │
│  │    coroutineScope.launch {                             │  │
│  │      1. Build JSON Body (JSONObject)                   │  │
│  │      2. Create Request (OkHttp)                        │  │
│  │      3. Execute: httpClient.newCall()                  │  │
│  │      4. Log result (success/error)                     │  │
│  │    }                                                   │  │
│  │  }                                                     │  │
│  └────────────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────┘
         │                               │              │
         │                               │              │
         ▼                               ▼              ▼
    ┌─────────┐                 ┌──────────────┐  ┌──────────┐
    │Firestore│                 │   OkHttp     │  │  Logger  │
    │Database │                 │  HTTP Client │  │  (Logcat)│
    └─────────┘                 └──────────────┘  └──────────┘
                                      │
                                      ▼
                            ┌──────────────────┐
                            │  Backend Server  │
                            │/api/notify_      │
                            │respond           │
                            └──────────────────┘
                                      │
                                      ▼
                            ┌──────────────────┐
                            │ Firebase Admin   │
                            │ SDK / FCM API    │
                            └──────────────────┘
                                      │
                                      ▼
                            ┌──────────────────┐
                            │  Device A FCM    │
                            │  Receives Push   │
                            │  Notification    │
                            └──────────────────┘
```

## Data Flow - The Journey of Notification

```
Stage 1: Response Creation
─────────────────────────
Device B → Creates Response Object
│
├─ requestId: "1"
├─ responderToken: "B456" (Device B's FCM token)
├─ bloodGroup: "B+"
├─ patientName: "John"
└─ targetToken: "A123" (Device A's FCM token from request.ownerToken)


Stage 2: Local Persistence
──────────────────────────
Response → Firebase Firestore.responses collection
│
├─ requestId: "1"
├─ responderToken: "B456"
├─ targetToken: "A123"
└─ timestamp: (server timestamp)


Stage 3: Network Transmission
──────────────────────────────
Device B → HTTP POST to Backend
│
Content-Type: application/json
Body:
{
  "requestId": "1",
  "responderToken": "B456",
  "bloodGroup": "B+",
  "patientName": "John",
  "targetToken": "A123"
}


Stage 4: Backend Processing
───────────────────────────
Backend → FCM SDK
│
├─ Validates targetToken (A123)
├─ Creates FCM Message
├─ Sets title: "Someone responded to your request"
├─ Sets body: "A responder has offered help for B+ blood"
└─ Sends to FCM with token A123


Stage 5: FCM Routing
───────────────────
FCM Cloud Service
│
├─ Receives message for token A123
├─ Looks up Device A's connection
└─ Delivers via Firebase Connection


Stage 6: Device Reception
─────────────────────────
Device A → Receives FCM Message
│
├─ If app is running:
│  └─ BloodRequestMessagingService.onMessageReceived()
│  └─ Show notification using NotificationHelper
│
└─ If app is closed:
   └─ FCM auto-shows notification
   └─ User taps notification to open app
```

## File Dependency Graph

```
                    ┌─────────────────┐
                    │ Google Services │
                    │   (Firebase)    │
                    └────────┬────────┘
                             │
          ┌──────────────────┼──────────────────┐
          │                  │                  │
          ▼                  ▼                  ▼
    ┌──────────────┐  ┌─────────────┐  ┌─────────────┐
    │   Firebase   │  │ Firebase    │  │   Backend   │
    │  Messaging   │  │ Firestore   │  │   Server    │
    │  (FCM)       │  │             │  │   index.js  │
    └──────┬───────┘  └─────┬───────┘  └─────┬───────┘
           │                │                │
           └────────┬───────┴────────┬───────┘
                    │                │
                    ▼                ▼
          ┌────────────────────────────────┐
          │    MainActivity.kt/APK         │
          │  ┌──────────────────────────┐  │
          │  │ OkHttp (HTTP Client)     │  │
          │  │ Coroutines (Async)       │  │
          │  │ JSONObject (Parsing)     │  │
          │  └──────────────────────────┘  │
          │                                 │
          │  ┌──────────────────────────┐  │
          │  │ respondToRequest()       │  │
          │  │ sendPushNotification     │  │
          │  │ ToOwner()                │  │
          │  └──────────────────────────┘  │
          │                                 │
          │  ┌──────────────────────────┐  │
          │  │ NotificationHelper       │  │
          │  │ BloodRequestAdapter      │  │
          │  │ BloodRequest (Model)     │  │
          │  └──────────────────────────┘  │
          └────────────────────────────────┘
```

---

For implementation details, see `CODE_REFERENCE_TESTING.md`
For setup instructions, see `PUSH_NOTIFICATION_SETUP.md`
For quick configuration, see `BACKEND_URL_CONFIGURATION.md`
