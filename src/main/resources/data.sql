-- Create a admin user (password is 'admin' BCrypt encoded)
-- password - admin
INSERT IGNORE INTO users (id, username, password, role) 
VALUES (1, 'admin', '$2a$12$Hj7EGJSS9Ec/S0Hq66y77e24tBZDySpHJTpP3GSwvZXZ38tj6Lkc2', 'ROLE_ADMIN');


-- Create a user user (password is 'user' BCrypt encoded)
-- password - user
INSERT IGNORE INTO users (id, username, password, role) 
VALUES (2, 'user', '$2a$12$AGOyYI.J0YSigIRa7zDEfehVHZFiR9HREjLh945OUThz2xuPfsV02', 'ROLE_USER');
-- Create a user user (password is 'password' BCrypt encoded)
INSERT IGNORE INTO users (id, username, password, role) 
VALUES (3, 'user2', '$2a$12$AGOyYI.J0YSigIRa7zDEfehVHZFiR9HREjLh945OUThz2xuPfsV02', 'ROLE_USER');
-- Create a user user (password is 'password' BCrypt encoded)
INSERT IGNORE INTO users (id, username, password, role) 
VALUES (4, 'user3', '$2a$12$AGOyYI.J0YSigIRa7zDEfehVHZFiR9HREjLh945OUThz2xuPfsV02', 'ROLE_USER');
-- Create a user user (password is 'password' BCrypt encoded)
INSERT IGNORE INTO users (id, username, password, role) 
VALUES (5, 'user4', '$2a$12$AGOyYI.J0YSigIRa7zDEfehVHZFiR9HREjLh945OUThz2xuPfsV02', 'ROLE_USER');
-- Create a user user (password is 'password' BCrypt encoded)
INSERT IGNORE INTO users (id, username, password, role) 
VALUES (6, 'user5', '$2a$12$AGOyYI.J0YSigIRa7zDEfehVHZFiR9HREjLh945OUThz2xuPfsV02', 'ROLE_USER');


-- Add a test product
INSERT IGNORE INTO product (id, name, description, price, quantity, category, version) 
VALUES (1, 'Macbook Air M4 Pro', 'Macbook 512GB Storage', 189000.00, 10, 'ELECTRONICS', 0);

-- Add a test product
INSERT IGNORE INTO product (id, name, description, price, quantity, category, version) 
VALUES (2, 'Iphone 17 Pro MAX', 'Iphone 512 GB Storage', 14900.00, 10, 'MOBILE', 0);

-- Add a test product
INSERT IGNORE INTO product (id, name, description, price, quantity, category, version) 
VALUES (3, 'Iphone 16 Pro MAX', 'Iphone 512 GB Storage', 11900.00, 10, 'MOBILE', 0);

-- Add a test product
INSERT IGNORE INTO product (id, name, description, price, quantity, category, version) 
VALUES (4, 'Macbook Air M1 Pro', 'Macbook 512GB Storage', 109000.00, 10, 'ELECTRONICS', 0);

-- Add a test product
INSERT IGNORE INTO product (id, name, description, price, quantity, category, version) 
VALUES (5, 'Dell Latitude', '512GB Storage, 16GB DDR5X RAM, Intel Ultra 7 225H series Processor', 109000.00, 10, 'ELECTRONICS', 0);