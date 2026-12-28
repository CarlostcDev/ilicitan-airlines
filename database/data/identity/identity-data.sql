INSERT INTO role (id, code, name) VALUES
(1, 'SUPER_ADMIN', 'Superadministrator'),
(2, 'FLIGHT_ADMIN', 'Flight Administrator'),
(3, 'USER_ADMIN', 'User Administrator'),
(4, 'USER', 'User');

INSERT INTO user_account (id, role_id, first_name, last_name, email, phone, profile_photo_url, status, email_verified_at) VALUES
(1, 3, 'Lucia', 'Fernandez', 'lucia.fernandez@ilicitan-airlines.com', NULL, 'https://assets.ilicitan-airlines.com/avatars/default.webp', 'ACTIVE', UTC_TIMESTAMP(6)),
(2, 3, 'Javier', 'Molina', 'javier.molina@ilicitan-airlines.com', NULL, 'https://assets.ilicitan-airlines.com/avatars/default.webp', 'ACTIVE', UTC_TIMESTAMP(6)),
(3, 2, 'Elena', 'Torres', 'elena.torres@ilicitan-airlines.com', NULL, 'https://assets.ilicitan-airlines.com/avatars/default.webp', 'ACTIVE', UTC_TIMESTAMP(6)),
(4, 2, 'David', 'Navarro', 'david.navarro@ilicitan-airlines.com', NULL, 'https://assets.ilicitan-airlines.com/avatars/default.webp', 'ACTIVE', UTC_TIMESTAMP(6)),
(5, 1, 'Marta', 'Romero', 'superadmin@ilicitan-airlines.com', NULL, 'https://assets.ilicitan-airlines.com/avatars/default.webp', 'ACTIVE', UTC_TIMESTAMP(6));

INSERT INTO auth_account (id, user_id, provider, provider_subject, password_hash) VALUES
(1, 1, 'EMAIL', 'lucia.fernandez@ilicitan-airlines.com', '$argon2id$v=19$m=19456,t=2,p=1$FL5J9vU0T1yHKl1/4UNHWA$K5aWKHurpw99V0jQaq90gr7t5uug/RZbXJ2a3hflf7Y'),
(2, 2, 'EMAIL', 'javier.molina@ilicitan-airlines.com', '$argon2id$v=19$m=19456,t=2,p=1$/a9RbdbUppGsJjkg3UEBiw$mVgcuuslOEHdQK5gEwxnm2uoQP8YU8xTVnw3h5dm1js'),
(3, 3, 'EMAIL', 'elena.torres@ilicitan-airlines.com', '$argon2id$v=19$m=19456,t=2,p=1$5ZB1Sz69CPj0rAQqqfa9GQ$bBPDWYqToLMudxDPNMjs+Bvt/2PHX8wnpiHU+nU5alA'),
(4, 4, 'EMAIL', 'david.navarro@ilicitan-airlines.com', '$argon2id$v=19$m=19456,t=2,p=1$dume/1wxYqLlcaZfUw/G9Q$1ueORWvf06aAGmkLdY8G7c/uFxvRpZnA4QezKGO42Lo'),
(5, 5, 'EMAIL', 'superadmin@ilicitan-airlines.com', '$argon2id$v=19$m=19456,t=2,p=1$n8a2zIUGTsxWHwpsbYBsJA$Oue0TSWFKOEbH2YMRCp/VyTi7ITGtchX5NCWAEXhOXw');
