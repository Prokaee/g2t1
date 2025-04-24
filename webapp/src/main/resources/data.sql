BEGIN;
-- Drop the not null constraint (you can use ALTER TABLE depending on your database)
ALTER TABLE USERX ALTER COLUMN CREATE_USER_ID DROP NOT NULL;

-- Insert users into USERX table
INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE)
VALUES (TRUE, 'Admin', 'Istrator', '{noop}passwd', 'admin', NULL, '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE)
VALUES (TRUE, 'Susi', 'Kaufgern', '{noop}passwd', 'user1', NULL, '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE)
VALUES (TRUE, 'Max', 'Mustermann', '{noop}passwd', 'user2', NULL, '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE)
VALUES (TRUE, 'Elvis', 'The King', '{noop}passwd', 'elvis', NULL, '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

-- Insert roles into USERX_USERX_ROLE table by looking up the corresponding user ID
INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'admin'), 'SYSTEM_ADMIN')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'admin'), 'NET_USER')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'user1'), 'NET_ADMIN')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'user1'), 'NET_USER')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'user2'), 'NET_USER')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'elvis'), 'SYSTEM_ADMIN')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'elvis'), 'NET_USER')
    ON CONFLICT DO NOTHING;

-- Update CREATE_USER_ID fields after the initial insert
UPDATE USERX SET CREATE_USER_ID = (SELECT ID FROM USERX WHERE USERNAME = 'admin') WHERE USERNAME = 'admin';
UPDATE USERX SET CREATE_USER_ID = (SELECT ID FROM USERX WHERE USERNAME = 'admin') WHERE USERNAME = 'user1';
UPDATE USERX SET CREATE_USER_ID = (SELECT ID FROM USERX WHERE USERNAME = 'admin') WHERE USERNAME = 'user2';
UPDATE USERX SET CREATE_USER_ID = (SELECT ID FROM USERX WHERE USERNAME = 'elvis') WHERE USERNAME = 'elvis';

-- Add the not null constraint back
ALTER TABLE USERX ALTER COLUMN CREATE_USER_ID SET NOT NULL;


-- insert songs into SONG table
INSERT INTO song (SECONDS, ARTIST, TITLE) VALUES
                                              (172, 'John Doe', 'Johnny'),
                                              (183, 'The Beatles', 'Hey Jude'),
                                              (210, 'Taylor Swift', 'Shake It Off'),
                                              (199, 'Adele', 'Rolling in the Deep'),
                                              (245, 'Drake', 'Gods Plan'),
                                              (180, 'Queen', 'Dont Stop Me Now'),
                                              (200, 'Ed Sheeran', 'Shape of You'),
                                              (230, 'Billie Eilish', 'Bad Guy'),
                                              (215, 'Red Hot Chili Peppers', 'Californication'),
                                              (198, 'Red Hot Chili Peppers', 'Under the Bridge'),
                                              (190, 'Red Hot Chili Peppers', 'Otherside'),
                                              (185, 'Nirvana', 'Smells Like Teen Spirit'),
                                              (240, 'ACDC', 'Back In Black'),
                                              (195, 'Led Zeppelin', 'Stairway to Heaven'),
                                              (205, 'Metallica', 'Enter Sandman'),
                                              (200, 'Pink Floyd', 'Comfortably Numb'),
                                              (188, 'Foo Fighters', 'Everlong'),
                                              (220, 'Guns N Roses', 'Sweet Child O Mine');


-- insert playlists into PLAYLIST table
INSERT INTO playlist (ID, CREATED_BY_ID, TITLE, VISIBILITY) VALUES
                                                                (1, 1, 'Chill Vibes', 'PRIVATE'),
                                                                (2, 2, 'Workout Rock', 'PUBLIC'),
                                                                (3, 3, 'Roadtrip Anthems', 'INTERN'),
                                                                (4, 4, 'Sunday Mellow', 'PRIVATE'),
                                                                (5, 1, 'Party Starters', 'PUBLIC'),
                                                                (6, 2, 'Focus Mode', 'INTERN'),
                                                                (7, 3, '90s Rock Revival', 'PUBLIC'),
                                                                (8, 4, 'Late Night Jams', 'PRIVATE'),
                                                                (9, 1, 'Summer Hits', 'INTERN'),
                                                                (10, 2, 'Classic Rock Essentials', 'PUBLIC');


-- insert songs into PLAYLIST_SONGS table
-- TODO: might break at any point of schema is fixed
INSERT INTO playlist_songs (PLAYLIST_ID, STUDENT_ID) VALUES
                                                         (1, 1),  -- Chill Vibes
                                                         (1, 2),  -- Chill Vibes
                                                         (1, 3),  -- Chill Vibes
                                                         (2, 2),  -- Workout Rock
                                                         (2, 4),  -- Workout Rock
                                                         (2, 3),  -- Workout Rock
                                                         (3, 3),  -- Roadtrip Anthems
                                                         (3, 1),  -- Roadtrip Anthems
                                                         (3, 4),  -- Roadtrip Anthems
                                                         (4, 4),  -- Sunday Mellow
                                                         (4, 1),  -- Sunday Mellow
                                                         (5, 2),  -- Party Starters
                                                         (5, 1),  -- Party Starters
                                                         (5, 3),  -- Party Starters
                                                         (6, 4),  -- Focus Mode
                                                         (6, 2),  -- Focus Mode
                                                         (7, 1),  -- 90s Rock Revival
                                                         (7, 3),  -- 90s Rock Revival
                                                         (7, 4),  -- 90s Rock Revival
                                                         (8, 1),  -- Late Night Jams
                                                         (8, 2),  -- Late Night Jams
                                                         (9, 3),  -- Summer Hits
                                                         (9, 4),  -- Summer Hits
                                                         (9, 1),  -- Summer Hits
                                                         (10, 2),  -- Classic Rock Essentials
                                                         (10, 3),  -- Classic Rock Essentials
                                                         (10, 4);  -- Classic Rock Essentials


-- insert networks into NETWORK table
INSERT INTO network (ID, CREATED_BY_ID, NAME) VALUES
                                                  (1, 1, 'NETWORK 1'),
                                                  (2, 1, 'NETWORK 2'),
                                                  (3, 1, 'NETWORK 3');


-- insert network users into NETWORK_USER table
INSERT INTO network_user (NETWORK_ID, USERX_ID) VALUES
                                                    (1, 1),
                                                    (1, 2),
                                                    (2, 2),
                                                    (2, 3),
                                                    (3, 3),
                                                    (3, 4),
                                                    (1, 4);


-- insert clusters into CLUSTER table
INSERT INTO cluster (TIMED_PLAYBACK_START, CREATED_BY_ID, ID, NETWORK_ID, PLAYLIST1_id, PLAYLIST2_id, NAME) VALUES
                                                                                                                (NULL, 2, 1, 1, 1, 2, 'Morning Vibes'),
                                                                                                                ('2025-04-24 08:00:00', 2, 2, 2, 3, 4, 'Workout Motivation'),
                                                                                                                ('2025-04-24 18:30:00', 2, 3, 3, 5, 6, 'Chill Evening'),
                                                                                                                (NULL, 2, 4, 1, 7, 8, 'Party Time'),
                                                                                                                ('2025-04-24 22:00:00', 2, 5, 3, 9, 10, 'Late Night Grooves');


-- insert network-clusters into NETWORK_CLUSTER table
-- TODO: this might break at any point when one network_cluster gets deleted
INSERT INTO network_clusters (CLUSTERS_ID, NETWORK_ID) VALUES
                                                           (1, 1),
                                                           (2, 1),
                                                           (3, 2),
                                                           (4, 2),
                                                           (5, 3);

-- insert buildings into BUILDING table
INSERT INTO building (ID, NAME) VALUES
                                    (1, 'Victor Franz Hess'),
                                    (2, 'Agnes Heller'),
                                    (3, 'Einstein Tower'),
                                    (4, 'Galileo Building');

-- insert rooms into ROOM table
INSERT INTO room (
    ECO_MODE_COOLDOWN,
    ECO_MODE_ENABLED,
    END_TIME,
    NIGHT_MODE_ENABLED,
    START_TIME,
    TIMED_PLAYBACK_ENABLED,
    TIMED_PLAYBACK_START,
    BUILDING_ID,
    CLUSTER_ID,
    ID,
    NAME
) VALUES
      (20,
       TRUE,
       '23:59:59',
       TRUE,
       '08:00:00',
       TRUE,
       '08:00:00',
       1,
       2,
       1,
       'Conference Room A'),
      (15,
       FALSE,
       NULL,
       FALSE,
       NULL,
       FALSE,
       NULL,
       2,
       3,
       2,
       'Meeting Room B'
      ),
      (
          10,
          TRUE,
          '22:00:00',
          TRUE,
          '10:00:00',
          TRUE,
          '10:00:00',
          3,
          1,
          3,
          'Break Room'
      ),
      (
          25,
          TRUE,
          '20:00:00',
          TRUE,
          '11:00:00',
          FALSE,
          NULL,
          1,
          2,
          4,
          'Training Room'
      ),
      (
          30,
          FALSE,
          NULL,
          FALSE,
          NULL,
          TRUE,
          '12:00:00',
          2,
          3,
          5,
          'Innovation Hub'
      );


-- TODO: insert data for raspberry_pi, sensor_station, speaker
-- insert raspberry_pis into RASPBERYY_PI table // TODO: check generated_id and ip_address if it fits schema
INSERT INTO raspberry_pi (CLUSTER_ID, GENERATE_ID, ID, IP_ADDRESS) VALUES
                                                                       (1, 123123, 1, '192.168.0.1'),
                                                                       (2, 456456, 2, '192.168.186'),
                                                                       (3, 789789, 3, '127.0.0.1'),
                                                                       (3, 158158, 4, '210.231.0.12'),
                                                                       (4, 951753, 5, '192.168.4.100'),
                                                                       (5, 357159, 6, '192.168.5.101');

-- insert sensor-stations into SENSOR_STATION table
INSERT INTO sensor_station (GENERATE_ID, ID, RASPBERRY_PI_ID, ROOM_ID) VALUES
                                                                           (111001, 1, 1, 1),
                                                                           (111002, 2, 2, 2),
                                                                           (111003, 3, 3, 3),
                                                                           (111004, 4, 4, 4),
                                                                           (111005, 5, 5, 5),
                                                                           (111006, 6, 6, 1);

-- insert speakers into SPEAKER table
INSERT INTO speaker (ID, ROOM_ID, SENSOR_STATION_ID) VALUES
                                                         (1, 1, 1),
                                                         (2, 2, 2),
                                                         (3, 3, 3),
                                                         (4, 4, 4),
                                                         (5, 5, 5),
                                                         (6, 1, 6);


COMMIT;