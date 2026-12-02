# JK SIGNAL NAME – Floating Signal App

A complete, professional, real-working Android application named **JK SIGNAL NAME** featuring a Floating Mod Menu UI matching the reference design exactly, powered by Supabase PostgreSQL (Auth, Realtime, DB) and a fully responsive web-based Admin Panel.

---

## Architecture & Features

1. **User App (Kotlin & Jetpack Compose)**:
   - **Floating Mod Menu**: Draggable overlay menu appearing over other apps (requires `SYSTEM_ALERT_WINDOW` permission).
   - **Exact UI Match**:
     - Header: **JK SIGNAL NAME**
     - Bet Time: **⏳ BET TIME** (cyan/blue glowing border, dark blue glossy background)
     - Cashout: **💸 CASHOUT** (golden-yellow text, gold glowing border)
     - Register Button: Purple/magenta gradient button opening admin-configured registration URL in external browser.
     - Minimize Menu: Outlined button with glowing purple/white borders collapsing into a draggable circular floating icon.
   - **Realtime Synchronization**: Subscribes to Supabase Realtime updates so admin signal updates reflect instantly without restarting.
   - **Authentication**: Secure email/password login and registration using Supabase Auth.

2. **Web-based Admin Panel**:
   - Secure Admin Login (role-based verification via Supabase `profiles` table).
   - Publish New Signal (Bet Time, Cashout, Status).
   - Edit, delete, and toggle signal status (active/expired).
   - Global App Settings: Update the Registration URL instantly.
   - Responsive design for desktop and mobile browsers.

3. **Supabase Database Schema**:
   - `profiles` table with RLS and role control (`admin` vs `user`).
   - `signals` table for live prediction data.
   - `app_settings` table for the registration link.
   - Realtime publication enabled.

4. **Automated CI/CD**:
   - GitHub Actions workflow (`build-apk.yml`) to automatically compile and package the debug APK.

---

## Setup Instructions

### 1. Supabase Backend Setup
1. Create a new project on [Supabase](https://supabase.com).
2. Open the SQL Editor in your Supabase dashboard and run the SQL script located in `/supabase/schema.sql`.
3. In your Supabase Authentication settings, create your admin user account (or insert a user and set their role to `'admin'` in the `profiles` table).
4. Note your Supabase Project URL and Anon Public Key.

### 2. Configure Credentials in App
1. Open `.env` (or configure via AI Studio Secrets panel).
2. Set your Supabase URL and Anon Key:
   ```env
   SUPABASE_URL=https://your-project.supabase.co
   SUPABASE_ANON_KEY=your-anon-key
   ```

### 3. Deploy Admin Panel
1. The web-based admin panel is located in `/admin/`.
2. Host it on GitHub Pages, Vercel, Netlify, or any static web host.
3. Access `index.html`, enter your Supabase URL and Anon Key when prompted, and log in with your admin credentials.

### 4. Build Android App
- Build locally using Android Studio or Gradle (`gradle assembleDebug`), or push to GitHub to trigger the automated GitHub Actions workflow to build and download the APK.
