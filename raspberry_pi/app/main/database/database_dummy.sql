
-- DDL: Create tables based on models
-- DML: Insert dummy data

-- Clusters
INSERT INTO cluster (id, name, playlist1_id, playlist2_id) VALUES
(1, 'Cluster Alpha', 1, 2),
(2, 'Cluster Beta', 3, 4);

-- Playlists
INSERT INTO playlist (id, title, visibility) VALUES
(1, 'Morning Vibes', 'PUBLIC'),
(2, 'Night Chill', 'PRIVATE'),
(3, 'Internal Mix', 'INTERN'),
(4, 'Top Hits', 'PUBLIC');

-- Songs
INSERT INTO song (song_id, song_name, artist, seconds, song_path) VALUES
(1, 'Sunrise Melody', 'Artist A', 210, '/music/sunrise.mp3'),
(2, 'Midnight Groove', 'Artist B', 185, '/music/midnight.mp3'),
(3, 'Office Beat', 'Artist C', 240, '/music/office.mp3'),
(4, 'Top Chart', 'Artist D', 200, '/music/top.mp3');

-- playlist_songs (associations)
INSERT INTO playlist_songs (playlist_id, song_id) VALUES
(1, 1),
(1, 3),
(2, 2),
(4, 4);

-- Rooms
INSERT INTO room (id, name, nightModeEnabled, startTime, endTime, ecoModeEnabled, ecoModeCooldown, timedPlaybackEnabled, timedPlaybackStart, cluster_id) VALUES
(1, 'Living Room', TRUE, '22:00:00', '06:00:00', TRUE, 5000, TRUE, '09:00:00', 1),
(2, 'Bedroom', FALSE, '00:00:00', '00:00:00', TRUE, 5000, FALSE, '00:00:00', 2);


-- Sensor Stations
INSERT INTO sensor_station (id, generateId, room_id, raspberry_pi_id) VALUES
(1, 5001, 1, 1),
(2, 5002, 2, 2);

-- Speakers
INSERT INTO speaker (id, room_id, sensorStation_id) VALUES
(1, 1, 1),
(2, 2, 2);
