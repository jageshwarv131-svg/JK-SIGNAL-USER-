-- JK Signal Name Supabase Database Schema

-- 1. Profiles table (linked to auth.users)
create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    email text,
    role text default 'user',
    created_at timestamptz default now()
);

-- Enable RLS on profiles
alter table public.profiles enable row level security;

create policy "Public profiles are viewable by everyone."
    on public.profiles for select
    using (true);

create policy "Users can update their own profile."
    on public.profiles for update
    using (auth.uid() = id);

-- 2. Signals table
create table if not exists public.signals (
    id uuid primary key default gen_random_uuid(),
    bet_time text not null,
    cashout numeric(10,2) not null,
    status text default 'active',
    created_at timestamptz default now(),
    updated_at timestamptz default now()
);

-- Enable RLS on signals
alter table public.signals enable row level security;

create policy "Anyone can read active signals."
    on public.signals for select
    using (true);

-- 3. App Settings table (for registration URL & game login URL)
create table if not exists public.app_settings (
    id integer primary key default 1,
    registration_url text default 'https://example.com/register',
    game_login_url text default 'https://example.com/login',
    updated_at timestamptz default now()
);

-- Insert default settings row if not exists
insert into public.app_settings (id, registration_url, game_login_url)
values (1, 'https://example.com/register', 'https://example.com/login')
on conflict (id) do update set 
    registration_url = coalesce(app_settings.registration_url, 'https://example.com/register'),
    game_login_url = coalesce(app_settings.game_login_url, 'https://example.com/login');

-- Enable RLS on app_settings
alter table public.app_settings enable row level security;

create policy "Anyone can read app settings."
    on public.app_settings for select
    using (true);

-- Enable Realtime for signals and app_settings
alter publication supabase_realtime add table public.signals;
alter publication supabase_realtime add table public.app_settings;
