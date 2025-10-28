# How to Run Nurture Smart Spending App in Android Studio

## Step 1: Open the Project in Android Studio

1. Open Android Studio
2. Click on **"Open"** (not "New Project")
3. Navigate to: `E:\mobile_app`
4. Click **"OK"**
5. Wait for Gradle to sync (this may take a few minutes)

## Step 2: Connect Your Android Device or Use Emulator

### Option A: Use Real Android Device (Recommended)
1. Enable **Developer Options** on your phone:
   - Go to Settings → About Phone
   - Tap "Build Number" 7 times
   - Developer Options will appear in Settings

2. Enable **USB Debugging**:
   - Go to Settings → Developer Options
   - Turn on "USB Debugging"
   - Connect phone to computer via USB

3. Your device will appear in Android Studio

### Option B: Use Android Emulator
1. In Android Studio, click the **"Device Manager"** icon (phone/tablet icon)
2. Click **"Create Device"**
3. Select a device (e.g., Pixel 5)
4. Select a system image (recommend API 30 or higher)
5. Click **"Finish"**

## Step 3: Run the App

### Method 1: Click the Green Play Button
1. At the top of Android Studio, you'll see a green "play" button (▶️)
2. Make sure your device/emulator is selected in the dropdown next to it
3. Click the **"Run"** button (▶️) or press **Shift + F10**

### Method 2: Using the Menu
1. Click **"Run"** in the top menu
2. Select **"Run 'app'"** or press **Ctrl + R** (Windows) / **Cmd + R** (Mac)

### Method 3: Right-click on app folder
1. In the Project view (left sidebar), right-click on **"app"** folder
2. Select **"Run 'app'"**

## Step 4: Wait for Build and Install

1. Android Studio will:
   - Build the APK
   - Install it on your device
   - Launch the app

2. You'll see progress at the bottom:
   - "Build: app:assembleDebug" 
   - "Installing APK..."
   - "Launching app..."

## Step 5: Test the App

Once the app launches:

1. **Sign Up** with a new account (name, email, password)
2. After signup, you'll be redirected to **Sign In**
3. Login with your credentials
4. You'll see the **Dashboard**

5. **Look for the "🎯 All Challenges" button** (green button below Eco Dashboard)
6. Click it to see all 50 challenges

7. Click **"🌱 Eco Dashboard"** to see:
   - Your eco score
   - Your current level (Beginner 🌱)
   - Progress towards next level

## Troubleshooting

### If "Build Failed" appears:
- Click **"Sync Project with Gradle Files"** (elephant icon at top)
- Wait for sync to complete
- Try running again

### If device not detected:
- Make sure USB Debugging is enabled
- Try unplugging and replugging USB cable
- Click **"Run" → "Edit Configurations"** → Check deployment target

### If "No connected devices":
- Start an emulator from Device Manager
- Or connect a real device with USB debugging enabled

### If app crashes on launch:
- Check the **Logcat** at the bottom for error messages
- Make sure you have an internet connection for first launch
- Try rebuilding: **Build → Clean Project**, then **Build → Rebuild Project**

## Quick Tips

- **View Logs**: Bottom panel → "Logcat" tab
- **Debug**: Set breakpoints and click Debug button (🐛) instead of Run
- **Build APK**: Build → Build Bundle(s) / APK(s) → Build APK(s)
- **Stop App**: Click the red square button (⬛) or Shift + F9

## What You Should See

✅ **Main Dashboard** with:
- Your name and email at top
- Income/Expense summary
- **"🎯 All Challenges"** button (GREEN)
- **"🌱 Eco Dashboard"** button (GREEN)
- Sustainable Tips section at bottom

✅ **All Challenges Page** shows 50 challenges with progress

✅ **Eco Dashboard** shows your level and eco score

Good luck! 🌱

