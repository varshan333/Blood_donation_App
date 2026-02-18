# BDC Notify Server

This small Node.js server accepts POST requests when a user responds to a blood request and forwards a push notification to the original requester via FCM.

Two modes supported:
- Firebase Admin SDK: provide a `serviceAccountKey.json` in this folder and set `USE_ADMIN=1` (or set `GOOGLE_APPLICATION_CREDENTIALS` to its path). Recommended for production.
- Legacy server key: set environment variable `SERVER_KEY` to your FCM server key.

Endpoint:

POST /api/notify_respond

Body JSON (example):

{
  "requestId": "1",
  "responderToken": "<responder-device-token>",
  "bloodGroup": "B+",
  "patientName": "John Doe"
}

The server looks up the target (requester's) token from `request_tokens.json` by `requestId`, or you may include `targetToken` directly in the request body.

Run locally:

1. Install dependencies

```bash
cd server
npm install
```

2a. Using Firebase Admin (recommended):

 - Place service account JSON in `server/serviceAccountKey.json` or set `GOOGLE_APPLICATION_CREDENTIALS` env var.
 - Start server with `USE_ADMIN=1`:

```bash
USE_ADMIN=1 node index.js
```

2b. Using legacy server key:

```bash
export SERVER_KEY="AAA..."
node index.js
```

Then from the Android app, replace the placeholder URL in `MainActivity.kt` with `http://<your-host>:3000/api/notify_respond` and include `requestId`.
