INSERT INTO hotels (name, address) VALUES ('Nord Hotel', 'Berlin, Mitte');
INSERT INTO hotels (name, address) VALUES ('River Stay', 'Berlin, Friedrichshain');

INSERT INTO rooms (hotel_id, number, available, times_booked) VALUES (1, '101', TRUE, 2);
INSERT INTO rooms (hotel_id, number, available, times_booked) VALUES (1, '102', TRUE, 0);
INSERT INTO rooms (hotel_id, number, available, times_booked) VALUES (1, '103', FALSE, 5);

INSERT INTO rooms (hotel_id, number, available, times_booked) VALUES (2, '201', TRUE, 1);
INSERT INTO rooms (hotel_id, number, available, times_booked) VALUES (2, '202', TRUE, 1);
INSERT INTO rooms (hotel_id, number, available, times_booked) VALUES (2, '203', TRUE, 3);