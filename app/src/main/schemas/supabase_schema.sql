-- Enable necessary extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1. Create all tables without foreign keys initially
CREATE TABLE IF NOT EXISTS public.user_profiles (
    id uuid PRIMARY KEY,
    username TEXT UNIQUE,
    display_name TEXT,
    bio TEXT,
    avatar_url TEXT,
    website TEXT,
    is_author BOOLEAN DEFAULT FALSE,
    follower_count INTEGER DEFAULT 0,
    following_count INTEGER DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.content (
    id uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
    author_id uuid,
    type TEXT NOT NULL CHECK (type IN ('ebook', 'audiobook', 'podcast')),
    title TEXT NOT NULL,
    description TEXT,
    tags JSONB DEFAULT '[]'::jsonb,
    language TEXT DEFAULT 'en',
    mature BOOLEAN DEFAULT FALSE,
    series TEXT,
    episode TEXT,
    primary_url TEXT NOT NULL,
    cover_url TEXT,
    status TEXT DEFAULT 'draft' CHECK (status IN ('draft', 'processing', 'published', 'archived')),
    views INTEGER DEFAULT 0,
    duration BIGINT, -- seconds for audio content
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    published_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS public.content_stats (
    content_id uuid PRIMARY KEY,
    views INTEGER DEFAULT 0,
    likes INTEGER DEFAULT 0,
    comments INTEGER DEFAULT 0,
    shares INTEGER DEFAULT 0,
    downloads INTEGER DEFAULT 0,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.follows (
    id uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
    follower_id uuid,
    following_id uuid,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(follower_id, following_id)
);

CREATE TABLE IF NOT EXISTS public.comments (
    id uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
    content_id uuid,
    user_id uuid,
    parent_id uuid, -- Foreign key added later
    text TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.likes (
    id uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
    content_id uuid,
    user_id uuid,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(content_id, user_id)
);

CREATE TABLE IF NOT EXISTS public.library (
    id uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id uuid,
    content_id uuid,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(user_id, content_id)
);

CREATE TABLE IF NOT EXISTS public.notifications (
    id uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
    user_id uuid,
    type TEXT NOT NULL CHECK (type IN ('new_content', 'new_follower', 'comment', 'like')),
    title TEXT NOT NULL,
    message TEXT,
    data JSONB DEFAULT '{}'::jsonb,
    read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- 2. Add Foreign Key Constraints
ALTER TABLE IF EXISTS public.user_profiles
    ADD CONSTRAINT fk_user_profiles_auth_users FOREIGN KEY (id) REFERENCES auth.users(id) ON DELETE CASCADE;

ALTER TABLE IF EXISTS public.content
    ADD CONSTRAINT fk_content_author_id FOREIGN KEY (author_id) REFERENCES auth.users(id) ON DELETE CASCADE;

ALTER TABLE IF EXISTS public.content_stats
    ADD CONSTRAINT fk_content_stats_content_id FOREIGN KEY (content_id) REFERENCES public.content(id) ON DELETE CASCADE;

ALTER TABLE IF EXISTS public.follows
    ADD CONSTRAINT fk_follows_follower_id FOREIGN KEY (follower_id) REFERENCES auth.users(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_follows_following_id FOREIGN KEY (following_id) REFERENCES auth.users(id) ON DELETE CASCADE;

ALTER TABLE IF EXISTS public.comments
    ADD CONSTRAINT fk_comments_content_id FOREIGN KEY (content_id) REFERENCES public.content(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_comments_user_id FOREIGN KEY (user_id) REFERENCES auth.users(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_comments_parent_id FOREIGN KEY (parent_id) REFERENCES public.comments(id) ON DELETE CASCADE;

ALTER TABLE IF EXISTS public.likes
    ADD CONSTRAINT fk_likes_content_id FOREIGN KEY (content_id) REFERENCES public.content(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_likes_user_id FOREIGN KEY (user_id) REFERENCES auth.users(id) ON DELETE CASCADE;

ALTER TABLE IF EXISTS public.library
    ADD CONSTRAINT fk_library_user_id FOREIGN KEY (user_id) REFERENCES auth.users(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_library_content_id FOREIGN KEY (content_id) REFERENCES public.content(id) ON DELETE CASCADE;

ALTER TABLE IF EXISTS public.notifications
    ADD CONSTRAINT fk_notifications_user_id FOREIGN KEY (user_id) REFERENCES auth.users(id) ON DELETE CASCADE;

-- 3. Create Indexes
CREATE INDEX IF NOT EXISTS idx_content_author_status ON public.content(author_id, status);
CREATE INDEX IF NOT EXISTS idx_content_type_published ON public.content(type, published_at DESC) WHERE status = 'published';
CREATE INDEX IF NOT EXISTS idx_follows_follower ON public.follows(follower_id);
CREATE INDEX IF NOT EXISTS idx_follows_following ON public.follows(following_id);
CREATE INDEX IF NOT EXISTS idx_comments_content ON public.comments(content_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_library_user_content ON public.library(user_id, content_id);
CREATE INDEX IF NOT EXISTS idx_notifications_user_unread ON public.notifications(user_id, read, created_at DESC);

-- 4. Row Level Security (RLS) policies
ALTER TABLE public.user_profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.content ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.content_stats ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.follows ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.comments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.likes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.library ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.notifications ENABLE ROW LEVEL SECURITY;

-- User profiles policies
CREATE POLICY "User profiles are viewable by everyone" ON public.user_profiles FOR SELECT USING (true);
CREATE POLICY "Users can update own profile" ON public.user_profiles FOR UPDATE USING (auth.uid() = id);
CREATE POLICY "Users can insert own profile" ON public.user_profiles FOR INSERT WITH CHECK (auth.uid() = id);

-- Content policies
CREATE POLICY "Published content viewable by everyone" ON public.content
    FOR SELECT USING (status = 'published' OR author_id = auth.uid());
CREATE POLICY "Authors can manage own content" ON public.content
    FOR ALL USING (auth.uid() = author_id);

-- Content stats policies
CREATE POLICY "Content stats viewable with content" ON public.content_stats
    FOR SELECT USING (
        EXISTS (SELECT 1 FROM public.content WHERE id = content_id AND (status = 'published' OR author_id = auth.uid()))
    );

-- Follows policies
CREATE POLICY "Follows are viewable by everyone" ON public.follows FOR SELECT USING (true);
CREATE POLICY "Users can manage own follows" ON public.follows
    FOR ALL USING (auth.uid() = follower_id);

-- Comments policies
CREATE POLICY "Comments viewable on published content" ON public.comments
    FOR SELECT USING (
        EXISTS (SELECT 1 FROM public.content WHERE id = content_id AND status = 'published')
    );
CREATE POLICY "Users can manage own comments" ON public.comments
    FOR ALL USING (auth.uid() = user_id);

-- Likes policies
CREATE POLICY "Likes viewable on published content" ON public.likes
    FOR SELECT USING (
        EXISTS (SELECT 1 FROM public.content WHERE id = content_id AND status = 'published')
    );
CREATE POLICY "Users can manage own likes" ON public.likes
    FOR ALL USING (auth.uid() = user_id);

-- Library policies
CREATE POLICY "Users can view their own library" ON public.library
    FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users can manage their own library" ON public.library
    FOR ALL USING (auth.uid() = user_id);

-- Notifications policies
CREATE POLICY "Users can view own notifications" ON public.notifications
    FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users can update own notifications" ON public.notifications
    FOR UPDATE USING (auth.uid() = user_id);

-- Functions and triggers for stats updates
CREATE OR REPLACE FUNCTION update_content_stats()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_TABLE_NAME = 'likes' THEN
        IF TG_OP = 'INSERT' THEN
            UPDATE public.content_stats SET likes = likes + 1 WHERE content_id = NEW.content_id;
        ELSIF TG_OP = 'DELETE' THEN
            UPDATE public.content_stats SET likes = likes - 1 WHERE content_id = OLD.content_id;
        END IF;
    ELSIF TG_TABLE_NAME = 'comments' THEN
        IF TG_OP = 'INSERT' THEN
            UPDATE public.content_stats SET comments = comments + 1 WHERE content_id = NEW.content_id;
        ELSIF TG_OP = 'DELETE' THEN
            UPDATE public.content_stats SET comments = comments - 1 WHERE content_id = OLD.content_id;
        END IF;
    END IF;
    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql;

-- Create triggers
CREATE TRIGGER likes_stats_trigger AFTER INSERT OR DELETE ON public.likes
    FOR EACH ROW EXECUTE FUNCTION update_content_stats();

CREATE TRIGGER comments_stats_trigger AFTER INSERT OR DELETE ON public.comments
    FOR EACH ROW EXECUTE FUNCTION update_content_stats();

-- Storage bucket setup (run this in Supabase Dashboard > Storage)
-- Create bucket 'author-content' with public access for published content