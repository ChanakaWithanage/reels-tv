CREATE TABLE IF NOT EXISTS visitors(day TEXT, device TEXT, country TEXT, client TEXT, seconds INTEGER DEFAULT 0, PRIMARY KEY(day, device, client));
CREATE TABLE IF NOT EXISTS activity(day TEXT, title TEXT, kind TEXT, total INTEGER, PRIMARY KEY(day,title,kind));
