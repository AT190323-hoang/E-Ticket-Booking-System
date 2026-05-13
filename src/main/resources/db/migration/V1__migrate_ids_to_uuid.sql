-- Migrate bigint IDs to UUID while preserving existing relationships.
-- Requires pgcrypto for gen_random_uuid().

BEGIN;

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Add UUID columns for primary keys
ALTER TABLE users ADD COLUMN id_uuid uuid;
ALTER TABLE movies ADD COLUMN id_uuid uuid;
ALTER TABLE theaters ADD COLUMN id_uuid uuid;
ALTER TABLE showtimes ADD COLUMN id_uuid uuid;
ALTER TABLE bookings ADD COLUMN id_uuid uuid;
ALTER TABLE payments ADD COLUMN id_uuid uuid;
ALTER TABLE reviews ADD COLUMN id_uuid uuid;
ALTER TABLE seats ADD COLUMN id_uuid uuid;

-- Populate UUID primary keys
UPDATE users SET id_uuid = gen_random_uuid();
UPDATE movies SET id_uuid = gen_random_uuid();
UPDATE theaters SET id_uuid = gen_random_uuid();
UPDATE showtimes SET id_uuid = gen_random_uuid();
UPDATE bookings SET id_uuid = gen_random_uuid();
UPDATE payments SET id_uuid = gen_random_uuid();
UPDATE reviews SET id_uuid = gen_random_uuid();
UPDATE seats SET id_uuid = gen_random_uuid();

-- Add UUID columns for foreign keys
ALTER TABLE showtimes ADD COLUMN movie_id_uuid uuid;
ALTER TABLE showtimes ADD COLUMN theater_id_uuid uuid;
ALTER TABLE bookings ADD COLUMN user_id_uuid uuid;
ALTER TABLE bookings ADD COLUMN showtime_id_uuid uuid;
ALTER TABLE payments ADD COLUMN booking_id_uuid uuid;
ALTER TABLE reviews ADD COLUMN movie_id_uuid uuid;
ALTER TABLE reviews ADD COLUMN user_id_uuid uuid;
ALTER TABLE seats ADD COLUMN showtime_id_uuid uuid;

-- Populate UUID foreign keys
UPDATE showtimes st SET movie_id_uuid = m.id_uuid FROM movies m WHERE st.movie_id = m.id;
UPDATE showtimes st SET theater_id_uuid = t.id_uuid FROM theaters t WHERE st.theater_id = t.id;
UPDATE bookings b SET user_id_uuid = u.id_uuid FROM users u WHERE b.user_id = u.id;
UPDATE bookings b SET showtime_id_uuid = st.id_uuid FROM showtimes st WHERE b.showtime_id = st.id;
UPDATE payments p SET booking_id_uuid = b.id_uuid FROM bookings b WHERE p.booking_id = b.id;
UPDATE reviews r SET movie_id_uuid = m.id_uuid FROM movies m WHERE r.movie_id = m.id;
UPDATE reviews r SET user_id_uuid = u.id_uuid FROM users u WHERE r.user_id = u.id;
UPDATE seats s SET showtime_id_uuid = st.id_uuid FROM showtimes st WHERE s.showtime_id = st.id;

-- Drop existing constraints (FK/PK/unique) to allow column swaps
DO $$
DECLARE r record;
BEGIN
  FOR r IN SELECT conname, conrelid::regclass AS table_name
           FROM pg_constraint
           WHERE contype IN ('f','p','u')
             AND conrelid::regclass::text IN (
               'users','movies','theaters','showtimes','bookings','payments','reviews','seats'
             )
  LOOP
    EXECUTE format('ALTER TABLE %s DROP CONSTRAINT %I', r.table_name, r.conname);
  END LOOP;
END $$;

-- Swap primary key columns
ALTER TABLE users DROP COLUMN id;
ALTER TABLE users RENAME COLUMN id_uuid TO id;

ALTER TABLE movies DROP COLUMN id;
ALTER TABLE movies RENAME COLUMN id_uuid TO id;

ALTER TABLE theaters DROP COLUMN id;
ALTER TABLE theaters RENAME COLUMN id_uuid TO id;

ALTER TABLE showtimes DROP COLUMN id;
ALTER TABLE showtimes RENAME COLUMN id_uuid TO id;

ALTER TABLE bookings DROP COLUMN id;
ALTER TABLE bookings RENAME COLUMN id_uuid TO id;

ALTER TABLE payments DROP COLUMN id;
ALTER TABLE payments RENAME COLUMN id_uuid TO id;

ALTER TABLE reviews DROP COLUMN id;
ALTER TABLE reviews RENAME COLUMN id_uuid TO id;

ALTER TABLE seats DROP COLUMN id;
ALTER TABLE seats RENAME COLUMN id_uuid TO id;

-- Swap foreign key columns
ALTER TABLE showtimes DROP COLUMN movie_id;
ALTER TABLE showtimes DROP COLUMN theater_id;
ALTER TABLE showtimes RENAME COLUMN movie_id_uuid TO movie_id;
ALTER TABLE showtimes RENAME COLUMN theater_id_uuid TO theater_id;

ALTER TABLE bookings DROP COLUMN user_id;
ALTER TABLE bookings DROP COLUMN showtime_id;
ALTER TABLE bookings RENAME COLUMN user_id_uuid TO user_id;
ALTER TABLE bookings RENAME COLUMN showtime_id_uuid TO showtime_id;

ALTER TABLE payments DROP COLUMN booking_id;
ALTER TABLE payments RENAME COLUMN booking_id_uuid TO booking_id;

ALTER TABLE reviews DROP COLUMN movie_id;
ALTER TABLE reviews DROP COLUMN user_id;
ALTER TABLE reviews RENAME COLUMN movie_id_uuid TO movie_id;
ALTER TABLE reviews RENAME COLUMN user_id_uuid TO user_id;

ALTER TABLE seats DROP COLUMN showtime_id;
ALTER TABLE seats RENAME COLUMN showtime_id_uuid TO showtime_id;

-- Enforce NOT NULL on new UUID columns
ALTER TABLE users ALTER COLUMN id SET NOT NULL;
ALTER TABLE movies ALTER COLUMN id SET NOT NULL;
ALTER TABLE theaters ALTER COLUMN id SET NOT NULL;
ALTER TABLE showtimes ALTER COLUMN id SET NOT NULL;
ALTER TABLE bookings ALTER COLUMN id SET NOT NULL;
ALTER TABLE payments ALTER COLUMN id SET NOT NULL;
ALTER TABLE reviews ALTER COLUMN id SET NOT NULL;
ALTER TABLE seats ALTER COLUMN id SET NOT NULL;

ALTER TABLE showtimes ALTER COLUMN movie_id SET NOT NULL;
ALTER TABLE showtimes ALTER COLUMN theater_id SET NOT NULL;
ALTER TABLE bookings ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE bookings ALTER COLUMN showtime_id SET NOT NULL;
ALTER TABLE payments ALTER COLUMN booking_id SET NOT NULL;
ALTER TABLE reviews ALTER COLUMN movie_id SET NOT NULL;
ALTER TABLE reviews ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE seats ALTER COLUMN showtime_id SET NOT NULL;

-- Recreate primary keys
ALTER TABLE users ADD CONSTRAINT users_pkey PRIMARY KEY (id);
ALTER TABLE movies ADD CONSTRAINT movies_pkey PRIMARY KEY (id);
ALTER TABLE theaters ADD CONSTRAINT theaters_pkey PRIMARY KEY (id);
ALTER TABLE showtimes ADD CONSTRAINT showtimes_pkey PRIMARY KEY (id);
ALTER TABLE bookings ADD CONSTRAINT bookings_pkey PRIMARY KEY (id);
ALTER TABLE payments ADD CONSTRAINT payments_pkey PRIMARY KEY (id);
ALTER TABLE reviews ADD CONSTRAINT reviews_pkey PRIMARY KEY (id);
ALTER TABLE seats ADD CONSTRAINT seats_pkey PRIMARY KEY (id);

-- Recreate unique constraints
ALTER TABLE users ADD CONSTRAINT users_email_key UNIQUE (email);
ALTER TABLE users ADD CONSTRAINT users_phone_key UNIQUE (phone);
ALTER TABLE showtimes ADD CONSTRAINT showtimes_movie_id_theater_id_show_datetime_key UNIQUE (movie_id, theater_id, show_datetime);
ALTER TABLE seats ADD CONSTRAINT seats_showtime_id_seat_number_key UNIQUE (showtime_id, seat_number);
ALTER TABLE payments ADD CONSTRAINT payments_booking_id_key UNIQUE (booking_id);
ALTER TABLE bookings ADD CONSTRAINT bookings_booking_reference_key UNIQUE (booking_reference);

-- Recreate foreign keys
ALTER TABLE showtimes ADD CONSTRAINT showtimes_movie_id_fkey FOREIGN KEY (movie_id) REFERENCES movies(id);
ALTER TABLE showtimes ADD CONSTRAINT showtimes_theater_id_fkey FOREIGN KEY (theater_id) REFERENCES theaters(id);
ALTER TABLE bookings ADD CONSTRAINT bookings_user_id_fkey FOREIGN KEY (user_id) REFERENCES users(id);
ALTER TABLE bookings ADD CONSTRAINT bookings_showtime_id_fkey FOREIGN KEY (showtime_id) REFERENCES showtimes(id);
ALTER TABLE payments ADD CONSTRAINT payments_booking_id_fkey FOREIGN KEY (booking_id) REFERENCES bookings(id);
ALTER TABLE reviews ADD CONSTRAINT reviews_movie_id_fkey FOREIGN KEY (movie_id) REFERENCES movies(id);
ALTER TABLE reviews ADD CONSTRAINT reviews_user_id_fkey FOREIGN KEY (user_id) REFERENCES users(id);
ALTER TABLE seats ADD CONSTRAINT seats_showtime_id_fkey FOREIGN KEY (showtime_id) REFERENCES showtimes(id);

COMMIT;
