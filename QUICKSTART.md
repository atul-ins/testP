# QuoteVault - Quick Start Guide

Get the app running in 10 minutes!

## Prerequisites Checklist

- [ ] Android Studio Hedgehog or later installed
- [ ] JDK 11+ installed
- [ ] Android device or emulator (API 24+)
- [ ] Supabase account (free tier works)

## 5-Minute Setup

### Step 1: Clone & Open (1 min)
```bash
cd MyApplication
# Open in Android Studio
```

### Step 2: Supabase Setup (3 min)

1. Go to [supabase.com](https://supabase.com) → New Project
2. Copy your **Project URL** and **anon key**
3. Open `app/src/main/java/com/example/quotevault/data/remote/SupabaseConfig.kt`
4. Replace:
```kotlin
private const val SUPABASE_URL = "YOUR_URL_HERE"
private const val SUPABASE_KEY = "YOUR_KEY_HERE"
```

### Step 3: Create Database (2 min)

1. In Supabase → SQL Editor → New Query
2. Copy-paste from `supabase_seed.sql`
3. Click Run

### Step 4: Build & Run (1 min)
```bash
# In Android Studio
1. Sync Gradle
2. Click Run ▶️
```

Done! 🎉

## First Launch

1. **Sign Up**: Create test account (test@example.com)
2. **Browse**: See 105 quotes across 5 categories
3. **Favorite**: Tap heart icon on any quote
4. **Search**: Try searching "success" or "Steve Jobs"
5. **Settings**: Toggle dark mode, change theme color

## Testing Features

### Authentication
```
Email: test@example.com
Password: test123456
```

### Categories
- Motivation (25 quotes)
- Success (25 quotes)
- Love (20 quotes)
- Wisdom (20 quotes)
- Humor (15 quotes)

### Collections
1. Go to Collections (folder icon)
2. Tap + button
3. Create "Morning Motivation"
4. Add quotes to it

### Notifications
1. Go to Settings
2. Set notification time (e.g., "09:00")
3. Wait for scheduled time or test immediately

### Widget
1. Long-press home screen
2. Tap Widgets
3. Find QuoteVault
4. Drag to home screen

## Project Structure

```
app/src/main/java/com/example/quotevault/
├── data/
│   ├── local/          # Room database
│   ├── remote/         # Supabase API
│   └── repository/     # Data sources
├── domain/
│   ├── model/          # Business models
│   └── repository/     # Interfaces
├── presentation/
│   ├── auth/           # Login/SignUp
│   ├── home/           # Main screen
│   ├── favorites/      # Favorites list
│   ├── collections/    # Collections
│   ├── settings/       # Settings
│   └── theme/          # Theming
├── widget/             # Home screen widget
└── worker/             # Background tasks
```

## Common Issues

### "Failed to connect"
- Check internet connection
- Verify Supabase credentials
- Ensure no typos in URL/key

### "No quotes showing"
- Run seed SQL in Supabase
- Check Table Editor → quotes table
- Verify RLS policies allow SELECT

### "Build failed"
- File → Invalidate Caches → Restart
- Delete .gradle folder
- Sync Gradle again

### "Widget not updating"
- Reinstall app
- Remove and re-add widget
- Check widget update interval

## Development Commands

### Clean Build
```bash
./gradlew clean
./gradlew build
```

### Run Tests
```bash
./gradlew test
```

### Generate APK
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

## Customization

### Change App Name
`app/src/main/res/values/strings.xml`
```xml
<string name="app_name">Your App Name</string>
```

### Change Theme Colors
`app/src/main/java/com/example/quotevault/presentation/theme/Theme.kt`
```kotlin
private val BluePrimary = Color(0xFF2196F3)  // Change this
```

### Add More Categories
1. Update `QuoteCategory` enum in `domain/model/Quote.kt`
2. Add quotes with new category in Supabase
3. Category filter will auto-update

### Change Notification Time
Default: 9:00 AM
Change in: Settings screen → Notification Time

## API Reference

### Supabase Tables

**quotes**
- id: UUID
- text: TEXT
- author: TEXT
- category: TEXT

**favorites**
- id: UUID
- user_id: UUID (FK)
- quote_id: UUID (FK)

**collections**
- id: UUID
- user_id: UUID (FK)
- name: TEXT

**collection_quotes**
- id: UUID
- collection_id: UUID (FK)
- quote_id: UUID (FK)

**user_settings**
- id: UUID
- user_id: UUID (FK)
- is_dark_mode: BOOLEAN
- theme_color: TEXT
- font_size: TEXT
- notification_time: TEXT

## Useful Links

- [Full README](README.md)
- [Detailed Setup Guide](SETUP_GUIDE.md)
- [AI Workflow Documentation](AI_WORKFLOW.md)
- [Feature Checklist](FEATURE_CHECKLIST.md)
- [Supabase Docs](https://supabase.com/docs)
- [Jetpack Compose Docs](https://developer.android.com/jetpack/compose)

## Support

**Issues?** Check:
1. This guide
2. SETUP_GUIDE.md for detailed steps
3. Supabase dashboard logs
4. Android Studio logcat

**Still stuck?**
- Email: lazyme2305@gmail.com
- Include: Error message, steps to reproduce

## Next Steps

After getting it running:

1. **Explore Code**: Start with `MainActivity.kt`
2. **Read Docs**: Check AI_WORKFLOW.md for development insights
3. **Customize**: Make it your own!
4. **Deploy**: Build release APK

## Pro Tips

💡 **Use AI**: This app was built 70% faster with AI tools
💡 **Test Early**: Run on real device for best experience
💡 **Check Logs**: Logcat is your friend for debugging
💡 **Iterate**: Start simple, add features incrementally

---

**Happy Coding!** 🚀

Built with ❤️ using Amazon Q Developer, Jetpack Compose, and Supabase
