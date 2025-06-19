DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'userx_id_seq') THEN
    CREATE SEQUENCE userx_id_seq START WITH 10;
  ELSE
    ALTER SEQUENCE userx_id_seq RESTART WITH 10;
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'playlist_id_seq') THEN
    CREATE SEQUENCE playlist_id_seq START WITH 10;
  ELSE
    ALTER SEQUENCE playlist_id_seq RESTART WITH 10;
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'song_id_seq') THEN
    CREATE SEQUENCE song_id_seq START WITH 10;
  ELSE
    ALTER SEQUENCE song_id_seq RESTART WITH 10;
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'room_id_seq') THEN
    CREATE SEQUENCE room_id_seq START WITH 10;
  ELSE
    ALTER SEQUENCE room_id_seq RESTART WITH 10;
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'building_id_seq') THEN
    CREATE SEQUENCE building_id_seq START WITH 10;
  ELSE
    ALTER SEQUENCE building_id_seq RESTART WITH 10;
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'cluster_id_seq') THEN
    CREATE SEQUENCE cluster_id_seq START WITH 10;
  ELSE
    ALTER SEQUENCE cluster_id_seq RESTART WITH 10;
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'network_id_seq') THEN
    CREATE SEQUENCE network_id_seq START WITH 10;
  ELSE
    ALTER SEQUENCE network_id_seq RESTART WITH 10;
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_class WHERE relname = 'entity_notification_id_seq') THEN
    CREATE SEQUENCE entity_notification_id_seq START WITH 10;
  ELSE
    ALTER SEQUENCE entity_notification_id_seq RESTART WITH 10;
  END IF;
END $$;
