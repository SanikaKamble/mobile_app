# Setup Instructions for Nurture Smart Spending

## Prerequisites
- Android Studio Hedgehog or later
- JDK 17 or higher
- Android SDK

## Setup Steps

### 1. Generate Gradle Wrapper Files
The project is missing the `gradle-wrapper.jar` file. To fix this:

**Option A: Using Android Studio (Recommended)**
1. Open the project in Android Studio
2. Go to `File > Project Structure > Project`
3. Set Gradle version to `7.6.1`
4. Android Studio will automatically generate the wrapper files

**Option B: Using Gradle Command Line**
```bash
# Install Gradle first, then run:
gradle wrapper --gradle-version 7.6.1
```

### 2. Sync Gradle
1. In Android Studio, click `File > Sync Project with Gradle Files`
2. Wait for sync to complete

### 3. Build the Project
1. Click `Build > Make Project` or press `Ctrl+F9`
2. Wait for the build to complete

### 4. Run the App
1. Connect an Android device or start an emulator
2. Click the Run button (green play icon)
3. The app will install and launch

## Common Issues

### Issue: "Gradle wrapper JAR not found"
**Solution:** Follow Step 1 above to generate the wrapper files.

### Issue: "Android Gradle Plugin compatibility error"
**Solution:** The project uses AGP 7.4.2 which requires:
- Gradle 7.6.1 (configured correctly)
- Java 17 or higher
- Android Studio Hedgehog or later

### Issue: "Build failed with deprecation warnings"
**Solution:** These are warnings, not errors. The project will still build and run.

## Project Structure
```
app/src/main/
├── java/com/nurturesmartspending/     # Java source files
├── res/                               # Resources (layouts, strings, etc.)
├── assets/                            # HTML templates for charts
└── AndroidManifest.xml                # App configuration
```

## HTML Files Location
The HTML chart template is located at:
- `app/src/main/assets/chart_template.html`

The insights are generated dynamically in:
- `app/src/main/java/com/nurturesmartspending/InsightsActivity.java`
