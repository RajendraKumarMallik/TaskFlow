# TaskFlow Deployment Guide

## Backend Deployment

### Option 1: Docker (Recommended)

```bash
cd backend
docker-compose up --build -d
```

This starts:
- **taskflow-api** on port 8080
- **taskflow-db** (PostgreSQL) on port 5432

### Option 2: Deploy to Render

1. **Create a PostgreSQL database** on Render
2. **Create a new Web Service** pointing to the `backend/` directory
3. **Set build command**: `mvn clean package -DskipTests`
4. **Set start command**: `java -jar target/taskflow-api-1.0.0.jar`
5. **Add environment variables**:
   - `SPRING_PROFILES_ACTIVE=prod`
   - `DATABASE_URL=<your-render-postgres-url>`
   - `DATABASE_USERNAME=<username>`
   - `DATABASE_PASSWORD=<password>`
   - `JWT_SECRET=<generate-256-bit-key>`
   - `CORS_ALLOWED_ORIGINS=*`

### Option 3: Deploy to Railway

1. Connect your GitHub repo to Railway
2. Set the root directory to `backend/`
3. Railway auto-detects Maven/Spring Boot
4. Add a PostgreSQL plugin
5. Set the same environment variables as above

### HTTPS Configuration

For production, always use HTTPS:
- Render and Railway provide automatic HTTPS
- For self-hosted, use a reverse proxy (Nginx) with Let's Encrypt

### CORS Configuration

Update `CORS_ALLOWED_ORIGINS` to include your Android app's domain:
```
CORS_ALLOWED_ORIGINS=https://your-api-domain.com
```

---

## Android Release Build

### 1. Update Production API URL

In `android/app/build.gradle`, update the release `BASE_URL`:
```groovy
release {
    buildConfigField "String", "BASE_URL", '"https://your-production-api.com/api/"'
}
```

### 2. Create Release Keystore

```bash
keytool -genkey -v -keystore taskflow-release.jks -keyalg RSA \
  -keysize 2048 -validity 10000 -alias taskflow
```

Store the keystore securely. **Never commit it to version control.**

### 3. Configure Signing

Create `android/keystore.properties` (gitignored):
```properties
storeFile=../taskflow-release.jks
storePassword=your_keystore_password
keyAlias=taskflow
keyPassword=your_key_password
```

Add to `app/build.gradle`:
```groovy
def keystorePropertiesFile = rootProject.file("keystore.properties")
def keystoreProperties = new Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(new FileInputStream(keystorePropertiesFile))
}

android {
    signingConfigs {
        release {
            storeFile file(keystoreProperties['storeFile'] ?: 'debug.keystore')
            storePassword keystoreProperties['storePassword'] ?: ''
            keyAlias keystoreProperties['keyAlias'] ?: ''
            keyPassword keystoreProperties['keyPassword'] ?: ''
        }
    }
    buildTypes {
        release {
            signingConfig signingConfigs.release
        }
    }
}
```

### 4. Generate Signed AAB

```bash
cd android
./gradlew bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

### 5. Test Release Build

```bash
./gradlew assembleRelease
# Install on device
adb install app/build/outputs/apk/release/app-release.apk
```

---

## Google Play Store Preparation

### App Listing

- **App Name**: TaskFlow
- **Short Description**: Organize your tasks, set reminders, and stay productive
- **Full Description**: TaskFlow is a powerful, beautifully designed task management app that helps you organize your daily tasks, set smart reminders, track your productivity, and stay on top of your goals. Features include offline support, task categories, priority levels, recurring tasks, and detailed statistics.

### Required Assets

| Asset | Dimensions | Format |
|-------|------------|--------|
| App Icon | 512 x 512 px | PNG (32-bit) |
| Feature Graphic | 1024 x 500 px | PNG or JPEG |
| Phone Screenshots | Min 2, 320-3840 px | PNG or JPEG |
| Tablet Screenshots | Optional | PNG or JPEG |

### Privacy Policy

Required for apps that handle user data. Include:
- What data is collected (email, name, task data)
- How data is stored (encrypted, server-side)
- Data retention policy
- User rights (delete account, export data)
- Contact information

### Permissions Justification

| Permission | Reason |
|------------|--------|
| `INTERNET` | Sync tasks with server |
| `POST_NOTIFICATIONS` | Task reminders |
| `RECEIVE_BOOT_COMPLETED` | Reschedule reminders after reboot |
| `SCHEDULE_EXACT_ALARM` | Precise reminder timing |

### Release Checklist

- [ ] Production API URL configured
- [ ] Release keystore created and secured
- [ ] ProGuard/R8 enabled and tested
- [ ] All test cases passing
- [ ] App tested on multiple devices/API levels
- [ ] Privacy policy published
- [ ] Screenshots captured
- [ ] App icon and feature graphic created
- [ ] Version code and name updated
- [ ] google-services.json for production Firebase project
- [ ] Sensitive logging removed
- [ ] HTTPS enforced
