-- Insert users into USERX table
INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE) 
VALUES (1000, TRUE, 'Admin', 'Istrator', 'passwd', 'admin', 1000, '2024-01-01 00:00:00');

INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE) 
VALUES (2000, TRUE, 'Susi', 'Kaufgern', 'passwd', 'user1', 1000, '2024-01-01 00:00:00');

INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE) 
VALUES (3000, TRUE, 'Max', 'Mustermann', 'passwd', 'user2', 1000, '2024-01-01 00:00:00');

INSERT INTO USERX (ID, ENABLED, FIRST_NAME, LAST_NAME, PASSWORD, USERNAME, CREATE_USER_ID, CREATE_DATE) 
VALUES (4000, TRUE, 'Elvis', 'The King', 'passwd', 'elvis', 1000, '2024-01-01 00:00:00');

-- Insert roles into USERX_USERX_ROLE table by looking up the corresponding user ID
INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'admin'), 'SYSTEM_ADMIN');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'admin'), 'NET_USER');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'user1'), 'NET_ADMIN');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'user1'), 'NET_USER');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'user2'), 'NET_USER');

INSERT INTO USERX_USERX_ROLE (USERX_ID, ROLES) 
VALUES ((SELECT ID FROM USERX WHERE USERNAME = 'elvis'), 'NET_USER');

insert into network(id, name)
values
    (1, 'Technik'),
    (2 , 'Sowi');

INSERT INTO cluster(id, name, network_id, eco_mode_enabled, timed_playback_enabled)
VALUES
    (1, 'Viktor-Franz-Hess-Cluster', 1, FALSE, FALSE),
    (2, 'Architektur-Cluster', 2 , FALSE, FALSE),
    (3, 'Bauingenieur-Cluster', 1, FALSE, FALSE);

INSERT INTO building(id, name)
VALUES
        (1, 'Viktor-Franz-Hess-Haus'),
        (2, 'Bauingenieur-Gebäude'),
        (3, 'Architektur-Gebäude');

INSERT into room(id, name, building_id, cluster_id)
values
        (1, 'HSA', 1, 1),
        (2, 'HSB', 1, 1),
        (3, 'Gr-HS', 2, 3),
        (4, 'RR-14', 3, 2);

insert into speaker(id, room_id)
values
        (1, 1),
        (2, 4);



insert into raspberry_pi(id, cluster_id)
VALUES (1, 1),
       (2, 2),
       (3,3);

insert into sensor_station(id, room_id, raspberry_pi_id)
values (1, 1, 1),
       (2, 3, 3),
       (3,4, 2);

insert into network_user(network_id, userx_id)
VALUES (1, 2000),
       (1, 3000);

insert into playlist(id, title, created_by_id, visibility)
values
    (1, 'playlist1', 3000, 'PRIVATE'),
    (2, 'playlist2', 3000, 'INTERN'),
    (3, 'playlist3', 3000, 'PUBLIC');






