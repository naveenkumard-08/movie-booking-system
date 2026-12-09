show databases;

use movie;

select * from booking_details;
select * from booking_seats;
select * from seats


INSERT INTO seat (id, name, seat_type) VALUES
(1, 'A1', 'Recliner'),
(2, 'A2', 'Recliner'),
(3, 'A3', 'Recliner'),
(4, 'B1', 'Premium'),
(5, 'B2', 'Premium'),
(6, 'B3', 'Premium'),
(7, 'C1', 'Regular'),
(8, 'C2', 'Regular'),
(9, 'C3', 'Regular');

CREATE TABLE seat (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) DEFAULT NULL,
    seat_type VARCHAR(10) DEFAULT NULL
);

use booking
select * from seat

CREATE TABLE booking_seats (
    id VARCHAR(50) NOT NULL,
    seatId VARCHAR(30) NOT NULL,
    PRIMARY KEY (id, seatId)
);

select * from booking_details

CREATE TABLE booking_details (
    id VARCHAR(50) NOT NULL PRIMARY KEY,
    status VARCHAR(20) DEFAULT NULL,
    held_by VARCHAR(100) DEFAULT NULL,
    held_at DATETIME DEFAULT NULL,
    last_update_at DATETIME,
    showId VARCHAR(50) DEFAULT NULL,
    INDEX idx_show_id (showId),
    INDEX idx_status (status)
);

use booking

