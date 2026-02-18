## UPDATE REQUIRED - Backend URL Configuration

### Location
File: `app/src/main/java/com/example/bdc/MainActivity.kt`
Function: `sendPushNotificationToOwner()` (around line 245)

### Current Code (Line 245-246):
```kotlin
                val httpRequest = Request.Builder()
                    .url("http://your-backend-url:3000/api/notify_respond")
                    .post(requestBody)
                    .build()
```

### What You Need to Do

Replace `http://your-backend-url:3000` with your actual backend URL:

## Examples:

### Local Development (Device/Emulator → Local PC)
```kotlin
.url("http://192.168.1.100:3000/api/notify_respond")
```
- Get your PC's IP: Run `ipconfig` in Windows terminal
- Find the IPv4 Address (usually starts with 192.168.x.x or 10.0.x.x)
- Use that IP instead of 192.168.1.100
- Port 3000 is the default (change if your server runs on different port)

### Localhost (Only works on emulator with special setup)
```kotlin
.url("http://10.0.2.2:3000/api/notify_respond")
```
- This is Android emulator's way of accessing host machine's localhost

### Production Server
```kotlin
.url("https://your-domain.com/api/notify_respond")
```
- Use your production server domain
- Make sure domain/certificate is valid

### Alternative: AWS/Cloud Server
```kotlin
.url("https://api.example-cloud.com/api/notify_respond")
```
- Get your server's public URL
- Ensure HTTPS if public

## Note for HTTP (non-HTTPS) URLs

If using HTTP in production/non-local, you may need to configure `network_security_config.xml`:

1. Create: `app/src/main/res/xml/network_security_config.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">your-ip-or-domain</domain>
    </domain-config>
</network-security-config>
```

2. Reference in AndroidManifest.xml under `<application>` tag:
```xml
android:networkSecurityConfig="@xml/network_security_config"
```

## After Making Changes

1. Sync Gradle in Android Studio
2. Rebuild the app
3. Test with two devices or emulators
