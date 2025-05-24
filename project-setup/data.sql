BEGIN;
-- Drop the not null constraint (you can use ALTER TABLE depending on your database)
ALTER TABLE USERX ALTER COLUMN CREATE_USER_ID DROP NOT NULL;

-- Insert users into USERX table
INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE, LAST_CHECKED_NOTIFICATIONS)
VALUES (1, TRUE, 'Admin', 'Istrator', '{bcrypt}$2a$10$sja1.WAx1H4Yxk532LWL0.5J.hBSoO4znpiCUdclzsBGippYmcQuO', 'admin', NULL, '2024-01-01 00:00:00', '2024-01-01 00:00:00') ON CONFLICT DO NOTHING;

INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE, LAST_CHECKED_NOTIFICATIONS)
VALUES (2, TRUE, 'Susi', 'Kaufgern', '{bcrypt}$2a$10$sja1.WAx1H4Yxk532LWL0.5J.hBSoO4znpiCUdclzsBGippYmcQuO', 'user1', NULL, '2024-01-01 00:00:00', '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE, LAST_CHECKED_NOTIFICATIONS)
VALUES (3, TRUE, 'Max', 'Mustermann', '{bcrypt}$2a$10$sja1.WAx1H4Yxk532LWL0.5J.hBSoO4znpiCUdclzsBGippYmcQuO', 'user2', NULL, '2024-01-01 00:00:00', '2024-01-01 00:00:00')
    ON CONFLICT DO NOTHING;

INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE, LAST_CHECKED_NOTIFICATIONS)
VALUES (4, TRUE, 'Elvis', 'The King', '{bcrypt}$2a$10$sja1.WAx1H4Yxk532LWL0.5J.hBSoO4znpiCUdclzsBGippYmcQuO', 'elvis', NULL, '2024-01-01 00:00:00', '2024-01-01 00:00:00')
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

-- insert networks into NETWORK table
INSERT INTO network (ID, CREATED_BY_ID, NAME) VALUES
                                              (1, 1, 'NETWORK 1'),
                                              (2, 1, 'NETWORK 2'),
                                              (3, 1, 'NETWORK 3') ON CONFLICT DO NOTHING;


-- insert network users into NETWORK_USER table
INSERT INTO network_user (NETWORK_ID, USERX_ID) VALUES
                                                    (1, 1),
                                                    (1, 2),
                                                    (2, 2),
                                                    (2, 3),
                                                    (3, 3),
                                                    (3, 4),
                                                    (1, 4) ON CONFLICT DO NOTHING;

COMMIT;

BEGIN;
-- insert clusters into CLUSTER table
INSERT INTO cluster (ID, CREATED_BY_ID, NETWORK_ID, NAME) VALUES
                                                                                                            (1, 2, 1, 'Morning Vibes'),
                                                                                                            (2, 2, 2, 'Workout Motivation'),
                                                                                                            (3, 2, 3, 'Chill Evening'),
                                                                                                            (4, 2, 1, 'Party Time'),
                                                                                                            (5, 2, 3, 'Late Night Grooves') ON CONFLICT DO NOTHING;

-- insert buildings into BUILDING table
INSERT INTO building (ID, NAME) VALUES
                                (1, 'Victor Franz Hess'),
                                (2, 'Agnes Heller'),
                                (3, 'Einstein Tower'),
                                (4, 'Galileo Building') ON CONFLICT DO NOTHING;

-- insert rooms into ROOM table
INSERT INTO room (
	ID,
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
      (1,
	  20,
       TRUE,
       '23:59:59',
       TRUE,
       '08:00:00',
       TRUE,
       '08:00:00',
       1,
       2,
       'Conference Room A'),
      (
	  2,
	  15,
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
          3,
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
          4,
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
          5,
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
      ) ON CONFLICT DO NOTHING;

COMMIT;