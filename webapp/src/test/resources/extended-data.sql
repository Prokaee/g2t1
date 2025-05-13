
insert into network(id, name)
values
    (1, 'Technik'),
    (2 , 'Sowi');

insert into playlist(id, title, created_by_id, visibility)
values
    (1, 'playlist1', 3000, 'PRIVATE'),
    (2, 'playlist2', 3000, 'INTERN'),
    (3, 'playlist3', 3000, 'PUBLIC');

INSERT INTO cluster(id, name, network_id, playlist1_id, playlist2_id)
VALUES
    (1, 'Viktor-Franz-Hess-Cluster', 1, 1, 2),
    (2, 'Architektur-Cluster', 2, 2, 3),
    (3, 'Bauingenieur-Cluster', 1, 3, 1);

INSERT INTO building(id, name)
VALUES
    (1, 'Viktor-Franz-Hess-Haus'),
    (2, 'Bauingenieur-Gebäude'),
    (3, 'Architektur-Gebäude');

INSERT into room(id, name, building_id, cluster_id, eco_mode_enabled, timed_playback_enabled)
values
    (1, 'HSA', 1, 1, FALSE, FALSE),
    (2, 'HSB', 1, 1, FALSE, FALSE),
    (3, 'Gr-HS', 2, 3, FALSE, FALSE),
    (4, 'RR-14', 3, 2, FALSE, FALSE);

insert into raspberry_pi(id, cluster_id, generate_id)
VALUES (1, 1, 15),
       (2, 2, 16),
       (3,3, 17);

insert into sensor_station(id, room_id, raspberry_pi_id)
values (1, 1, 1),
       (2, 3, 3),
       (3,4, 2);

insert into speaker(id, room_id, sensor_station_id)
values
    (1, 1, 1),
    (2, 4, 3);

insert into network_user(network_id, userx_id)
VALUES (1, 2000),
       (1, 1000),
       (1, 3000);

ALTER TABLE room ALTER COLUMN id RESTART WITH 100;
ALTER TABLE cluster ALTER COLUMN id RESTART WITH 100;
ALTER TABLE speaker ALTER COLUMN id RESTART WITH 100;
ALTER TABLE sensor_station ALTER COLUMN id RESTART WITH 100;
ALTER table raspberry_pi ALTER COLUMN id RESTART WITH 100;

