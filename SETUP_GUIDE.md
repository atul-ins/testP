# QuoteVault - Detailed Setup Guide

## Step-by-Step Supabase Setup

### 1. Create Supabase Project

1. Go to [supabase.com](https://supabase.com)
2. Click "Start your project"
3. Sign in with GitHub
4. Click "New Project"
5. Fill in:
   - Name: `quotevault`
   - Database Password: (generate strong password)
   - Region: Choose closest to you
6. Click "Create new project"
7. Wait 2-3 minutes for setup

### 2. Get API Credentials

1. In your Supabase dashboard, go to Settings → API
2. Copy these values:
   - **Project URL**: `https://xxxxx.supabase.co`
   - **anon public key**: `eyJhbGc...` (long string)

### 3. Update Android App

Open `app/src/main/java/com/example/quotevault/data/remote/SupabaseConfig.kt`

Replace:
```kotlin
private const val SUPABASE_URL = "YOUR_SUPABASE_URL"
private const val SUPABASE_KEY = "YOUR_SUPABASE_ANON_KEY"
```

With your actual values:
```kotlin
private const val SUPABASE_URL = "https://xxxxx.supabase.co"
private const val SUPABASE_KEY = "eyJhbGc..."
```

### 4. Create Database Tables

1. In Supabase dashboard, go to SQL Editor
2. Click "New query"
3. Copy and paste the following SQL:

```sql
-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Quotes table
CREATE TABLE quotes (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  text TEXT NOT NULL,
  author TEXT NOT NULL,
  category TEXT NOT NULL,
  created_at TIMESTAMP DEFAULT NOW()
);

-- Enable Row Level Security
ALTER TABLE quotes ENABLE ROW LEVEL SECURITY;

-- Allow anyone to read quotes
CREATE POLICY "Quotes are viewable by everyone" 
ON quotes FOR SELECT 
USING (true);

-- Favorites table
CREATE TABLE favorites (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
  quote_id UUID REFERENCES quotes(id) ON DELETE CASCADE,
  created_at TIMESTAMP DEFAULT NOW(),
  UNIQUE(user_id, quote_id)
);

ALTER TABLE favorites ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own favorites" 
ON favorites FOR SELECT 
USING (auth.uid() = user_id);

CREATE POLICY "Users can insert their own favorites" 
ON favorites FOR INSERT 
WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can delete their own favorites" 
ON favorites FOR DELETE 
USING (auth.uid() = user_id);

-- Collections table
CREATE TABLE collections (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE,
  name TEXT NOT NULL,
  created_at TIMESTAMP DEFAULT NOW()
);

ALTER TABLE collections ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own collections" 
ON collections FOR SELECT 
USING (auth.uid() = user_id);

CREATE POLICY "Users can insert their own collections" 
ON collections FOR INSERT 
WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can delete their own collections" 
ON collections FOR DELETE 
USING (auth.uid() = user_id);

-- Collection quotes junction table
CREATE TABLE collection_quotes (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  collection_id UUID REFERENCES collections(id) ON DELETE CASCADE,
  quote_id UUID REFERENCES quotes(id) ON DELETE CASCADE,
  created_at TIMESTAMP DEFAULT NOW(),
  UNIQUE(collection_id, quote_id)
);

ALTER TABLE collection_quotes ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can manage their collection quotes" 
ON collection_quotes FOR ALL 
USING (
  EXISTS (
    SELECT 1 FROM collections 
    WHERE collections.id = collection_quotes.collection_id 
    AND collections.user_id = auth.uid()
  )
);

-- User settings table
CREATE TABLE user_settings (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID REFERENCES auth.users(id) ON DELETE CASCADE UNIQUE,
  is_dark_mode BOOLEAN DEFAULT FALSE,
  theme_color TEXT DEFAULT 'BLUE',
  font_size TEXT DEFAULT 'MEDIUM',
  notification_time TEXT DEFAULT '09:00',
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW()
);

ALTER TABLE user_settings ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own settings" 
ON user_settings FOR SELECT 
USING (auth.uid() = user_id);

CREATE POLICY "Users can insert their own settings" 
ON user_settings FOR INSERT 
WITH CHECK (auth.uid() = user_id);

CREATE POLICY "Users can update their own settings" 
ON user_settings FOR UPDATE 
USING (auth.uid() = user_id);
```

4. Click "Run" to execute

### 5. Seed Quote Data

1. In SQL Editor, create a new query
2. Copy the contents from `supabase_seed.sql` file
3. Click "Run" to insert 105 quotes

### 6. Configure Authentication

1. Go to Authentication → Settings
2. Under "Site URL", add: `quotevault://`
3. Under "Redirect URLs", add: `quotevault://callback`
4. Enable Email provider (should be enabled by default)
5. Disable email confirmation for testing:
   - Go to Authentication → Settings → Email Auth
   - Uncheck "Enable email confirmations"

### 7. Test the Setup

1. Build and run the app
2. Create a test account
3. Verify you can:
   - Sign up
   - Sign in
   - See quotes
   - Add favorites
   - Create collections

## Troubleshooting

### Issue: "Failed to connect to Supabase"
- Check your internet connection
- Verify SUPABASE_URL and SUPABASE_KEY are correct
- Ensure no extra spaces in the credentials

### Issue: "Authentication failed"
- Check if email confirmations are disabled
- Verify auth policies are set correctly
- Check Supabase logs in Dashboard → Logs

### Issue: "No quotes showing"
- Verify quotes table has data
- Check RLS policies allow SELECT for everyone
- Run seed SQL again

### Issue: "Favorites not syncing"
- Verify user is logged in
- Check favorites table RLS policies
- Ensure user_id matches auth.uid()

## Additional Configuration

### Enable Realtime (Optional)

For real-time updates:

1. Go to Database → Replication
2. Enable replication for:
   - quotes
   - favorites
   - collections
   - collection_quotes

### Storage Setup (For Quote Images)

1. Go to Storage
2. Create bucket: `quote-images`
3. Set as public
4. Update policies for authenticated users

## Development Tips

### Testing with Multiple Users

1. Use different email addresses
2. Or use email+tag format: `test+1@email.com`, `test+2@email.com`

### Viewing Database

1. Go to Table Editor in Supabase
2. Browse and edit data directly
3. Use SQL Editor for complex queries

### Monitoring

1. Check Logs for errors
2. Monitor API usage in Settings
3. Set up alerts for issues

## Production Checklist

Before deploying:

- [ ] Enable email confirmations
- [ ] Set proper redirect URLs
- [ ] Review and tighten RLS policies
- [ ] Set up proper error logging
- [ ] Configure rate limiting
- [ ] Add database backups
- [ ] Set up monitoring alerts

## Support

For issues:
1. Check Supabase documentation: [supabase.com/docs](https://supabase.com/docs)
2. Review app logs in Android Studio
3. Check Supabase dashboard logs
4. Contact: lazyme2305@gmail.com
