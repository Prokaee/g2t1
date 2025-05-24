BEGIN;
-- Drop the not null constraint (you can use ALTER TABLE depending on your database)
ALTER TABLE USERX ALTER COLUMN CREATE_USER_ID DROP NOT NULL;

-- Insert users into USERX table
INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE, LAST_CHECKED_NOTIFICATIONS)
VALUES (TRUE, 'Admin', 'Istrator', '{bcrypt}$2a$10$sja1.WAx1H4Yxk532LWL0.5J.hBSoO4znpiCUdclzsBGippYmcQuO', 'admin', NULL, '2024-01-01 00:00:00', '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE, LAST_CHECKED_NOTIFICATIONS)
VALUES (TRUE, 'Susi', 'Kaufgern', '{bcrypt}$2a$10$sja1.WAx1H4Yxk532LWL0.5J.hBSoO4znpiCUdclzsBGippYmcQuO', 'user1', NULL, '2024-01-01 00:00:00', '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE, LAST_CHECKED_NOTIFICATIONS)
VALUES (TRUE, 'Max', 'Mustermann', '{bcrypt}$2a$10$sja1.WAx1H4Yxk532LWL0.5J.hBSoO4znpiCUdclzsBGippYmcQuO', 'user2', NULL, '2024-01-01 00:00:00', '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX (ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE, LAST_CHECKED_NOTIFICATIONS)
VALUES (TRUE, 'Elvis', 'The King', '{bcrypt}$2a$10$sja1.WAx1H4Yxk532LWL0.5J.hBSoO4znpiCUdclzsBGippYmcQuO', 'elvis', NULL, '2024-01-01 00:00:00', '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

-- Insert roles into USERX_USERX_ROLE table by looking up the corresponding user ID
INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'admin'), 'SYSTEM_ADMIN')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'admin'), 'NET_USER')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES)
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'admin'), 'NET_ADMIN')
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
INSERT INTO song (SECONDS, ARTIST, TITLE, SONG_DATA_PATH) VALUES
                                                              (172, 'John Doe', 'Johnny', '/app/mp3_storage/johnny.mp3'),
                                                              (183, 'The Beatles', 'Hey Jude', '/app/mp3_storage/hey_jude.mp3'),
                                                              (210, 'Taylor Swift', 'Shake It Off', '/app/mp3_storage/shake_it_off.mp3'),
                                                              (199, 'Adele', 'Rolling in the Deep', '/app/mp3_storage/rolling_in_the_deep.mp3'),
                                                              (245, 'Drake', 'Gods Plan', '/app/mp3_storage/gods_plan.mp3'),
                                                              (180, 'Queen', 'Dont Stop Me Now', '/app/mp3_storage/dont_stop_me_now.mp3'),
                                                              (200, 'Ed Sheeran', 'Shape of You', '/app/mp3_storage/shape_of_you.mp3'),
                                                              (230, 'Billie Eilish', 'Bad Guy', '/app/mp3_storage/bad_guy.mp3'),
                                                              (215, 'Red Hot Chili Peppers', 'Californication', '/app/mp3_storage/californication.mp3'),
                                                              (198, 'Red Hot Chili Peppers', 'Under the Bridge', '/app/mp3_storage/under_the_bridge.mp3'),
                                                              (190, 'Red Hot Chili Peppers', 'Otherside', '/app/mp3_storage/otherside.mp3'),
                                                              (185, 'Nirvana', 'Smells Like Teen Spirit', '/app/mp3_storage/smells_like_teen_spirit.mp3'),
                                                              (240, 'ACDC', 'Back In Black', '/app/mp3_storage/back_in_black.mp3'),
                                                              (195, 'Led Zeppelin', 'Stairway to Heaven', '/app/mp3_storage/stairway_to_heaven.mp3'),
                                                              (205, 'Metallica', 'Enter Sandman', '/app/mp3_storage/enter_sandman.mp3'),
                                                              (200, 'Pink Floyd', 'Comfortably Numb', '/app/mp3_storage/comfortably_numb.mp3'),
                                                              (188, 'Foo Fighters', 'Everlong', '/app/mp3_storage/everlong.mp3'),
                                                              (220, 'Guns N Roses', 'Sweet Child O Mine', '/app/mp3_storage/sweet_child_o_mine.mp3');



-- insert playlists into PLAYLIST table
INSERT INTO playlist (CREATED_BY_ID, TITLE, VISIBILITY) VALUES
                                                            (1, 'Chill Vibes', 'PRIVATE'),
                                                            (2, 'Workout Rock', 'PUBLIC'),
                                                            (3, 'Roadtrip Anthems', 'INTERN'),
                                                            (4, 'Sunday Mellow', 'PRIVATE'),
                                                            (1, 'Party Starters', 'PUBLIC'),
                                                            (2, 'Focus Mode', 'INTERN'),
                                                            (3, '90s Rock Revival', 'PUBLIC'),
                                                            (4, 'Late Night Jams', 'PRIVATE'),
                                                            (1, 'Summer Hits', 'INTERN'),
                                                            (2, 'Classic Rock Essentials', 'PUBLIC');


-- insert songs into PLAYLIST_SONGS table
INSERT INTO playlist_songs (PLAYLIST_ID, SONG_ID) VALUES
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
INSERT INTO network (CREATED_BY_ID, NAME) VALUES
                                              (1, 'NETWORK 1'),
                                              (1, 'NETWORK 2'),
                                              (1, 'NETWORK 3');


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
INSERT INTO cluster (CREATED_BY_ID, NETWORK_ID, PLAYLIST1_id, PLAYLIST2_id, NAME) VALUES
                                                                                                            (2, 1, 10, 2, 'Morning Vibes'),
                                                                                                            (2, 2, 3, 6, 'Workout Motivation'),
                                                                                                            (2, 3, 5, 6, 'Chill Evening'),
                                                                                                            (2, 1, 7, 5, 'Party Time'),
                                                                                                            (2, 3, 10, 10, 'Late Night Grooves');

-- insert buildings into BUILDING table
INSERT INTO building (NAME) VALUES
                                ('Victor Franz Hess'),
                                ('Agnes Heller'),
                                ('Einstein Tower'),
                                ('Galileo Building');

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
          'Break Room'
      ),
      (
          20,
          TRUE,
          '23:59:59',
          TRUE,
          '08:00:00',
          TRUE,
          '08:00:00',
          1,
          2,
          'Training Room'
      ),
      (
          15,
          FALSE,
          NULL,
          FALSE,
          NULL,
          FALSE,
          NULL,
          2,
          3,
          'Innovation Hub'
      );


INSERT INTO raspberry_pi (CLUSTER_ID, GENERATE_ID, IP_ADDRESS) VALUES
                                                                   (1, 123123, '192.168.0.1'),
                                                                   (2, 456456, '192.168.186'),
                                                                   (3, 789789, '127.0.0.1'),
                                                                   (3, 158158, '210.231.0.12'),
                                                                   (4, 951753, '192.168.4.100'),
                                                                   (5, 357159, '192.168.5.101');

-- insert sensor-stations into SENSOR_STATION table
INSERT INTO sensor_station (GENERATE_ID, RASPBERRY_PI_ID, ROOM_ID) VALUES
                                                                       (111001, 1, 1),
                                                                       (111002, 2, 2),
                                                                       (111003, 3, 3),
                                                                       (111004, 4, 4),
                                                                       (111005, 5, 5),
                                                                       (111006, 6, 1);

-- insert speakers into SPEAKER table
INSERT INTO speaker (ROOM_ID, SENSOR_STATION_ID) VALUES
                                                     (1, 1),
                                                     (2, 2),
                                                     (3, 3),
                                                     (4, 4),
                                                     (5, 5),
                                                     (1, 6);


COMMIT;