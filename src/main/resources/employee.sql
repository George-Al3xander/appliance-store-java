INSERT INTO USERS (NAME, EMAIL, PASSWORD, ROLE_ID)
VALUES ('Phobos', 'phobos@gmail.com', '111', 1),
       ('Moon', 'moon@gmail.com', '222', 1),
       ('Deimos', 'deimos@gmail.com', '333', 1),
       ('Europa', 'europa@gmail.com', '444', 1),
       ('AdminUser', 'admin@example.com', 'adminpass', 3);

INSERT INTO EMPLOYEE (USER_ID, DEPARTMENT)
VALUES (1, 'salle'),
       (2, 'salle'),
       (3, 'security'),
       (4, 'security'),
       (5, 'management');