
-- DDL: Create tables based on models
-- DML: Insert dummy data


-- Playlists
INSERT INTO playlist (id, title, visibility) VALUES
(1, 'Morning Vibes', 'PUBLIC'),
(2, 'Night Chill', 'PRIVATE'),
(3, 'Internal Mix', 'INTERN'),
(4, 'Top Hits', 'PUBLIC');

-- Songs
INSERT INTO song (song_id, song_name, artist, seconds, song_path) VALUES
(1, 'Sunrise Melody', 'Artist A', 210, '/home/swerasp/g2t1/raspberry_pi/app/songs/15 Seconds Countdown - Epic Electric Timer - 15.mp3'),
(2, 'Midnight Groove', 'Artist B', 185, '/home/swerasp/g2t1/raspberry_pi/app/songs/15 Seconds Countdown - Epic Electric Timer - 15.mp3'),
(3, 'Office Beat', 'Artist C', 240, '/home/swerasp/g2t1/raspberry_pi/app/songs/15 Seconds Countdown - Epic Electric Timer - 15.mp3'),
(4, 'Top Chart', 'Artist D', 200, '/home/swerasp/g2t1/raspberry_pi/app/songs/15 Seconds Countdown - Epic Electric Timer - 15.mp3');

-- playlist_songs (associations)
INSERT INTO playlist_songs (playlist_id, song_id) VALUES
(1, 1),
(1, 3),
(1, 2),
(1, 4);

-- Rooms
INSERT INTO room (id, name, nightModeEnabled, nightModeisNighttime,startTime, endTime, ecoModeEnabled, ecoModeCooldown, timedPlaybackEnabled, timedPlaybackStart, isMuted, cluster_id, sensorStationGeneratedId) VALUES
(1, 'Living Room', FALSE, FALSE,'22:00:00', '06:00:00', FALSE, 5000, TRUE, '09:00:00', TRUE, 1, '[123]'),
(2, 'Bedroom', FALSE, FALSE,'00:00:00', '00:00:00', FALSE, 5000, FALSE, '00:00:00', TRUE, 1, '[345]');


-- Sensor Stations
INSERT INTO sensor_station (id, generateId, room_id) VALUES
(1, 1808, 1);

-- Speakers
INSERT INTO speaker (id, room_id, sensorStation_id) VALUES
(1, 1, 1),
(2, 2, 2);


-- Clusters
INSERT INTO cluster (id, name, playlist1_id, playlist2_id, is_playing, current_song_id, current_playlist_id) VALUES
(1, 'Cluster Alpha', 1, 2, FALSE, 1, 1);

