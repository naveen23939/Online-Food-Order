-- =====================================================================
-- Seed data — 10 well-known restaurants (Tamil Nadu regional favorites +
-- national chains) with menus, so the app has real-looking data out of
-- the box instead of an empty state.
--
-- Uses INSERT IGNORE so re-running this on every app restart (which
-- Spring Boot does automatically via spring.sql.init.mode=always) never
-- throws a duplicate-key error — rows only insert once, the first time.
-- =====================================================================

INSERT IGNORE INTO restaurants (id, owner_user_id, name, address, city, phone, description, latitude, longitude, approval_status, created_at) VALUES
(1,  1, 'Thalappakatti Biryani',        'Salem Road, Dindigul',            'Dindigul',   '04512435678', 'Home of the original Dindigul-style biryani since 1957', 10.3624, 77.9695, 'ACTIVE', NOW()),
(2,  1, 'Saravana Bhavan',              'GN Chetty Road, T Nagar',         'Chennai',    '04428151510', 'South India''s favorite vegetarian restaurant chain',    13.0418, 80.2341, 'ACTIVE', NOW()),
(3,  1, 'Ponnusamy Hotel',              'Egmore High Road',                'Chennai',    '04428192345', 'Classic Chennai non-veg restaurant since 1963',           13.0732, 80.2609, 'ACTIVE', NOW()),
(4,  1, 'Anjappar Chettinad Restaurant','Nungambakkam High Road',          'Chennai',    '04428330123', 'Authentic fiery Chettinad cuisine',                       13.0569, 80.2425, 'ACTIVE', NOW()),
(5,  1, 'Domino''s Pizza',              'Anna Nagar 2nd Avenue',           'Chennai',    '04426211234', 'Pizza delivered hot and fast',                            13.0850, 80.2101, 'ACTIVE', NOW()),
(6,  1, 'KFC',                          'Phoenix Marketcity, Velachery',   'Chennai',    '04422461234', 'Finger lickin'' good fried chicken',                       12.9815, 80.2180, 'ACTIVE', NOW()),
(7,  1, 'McDonald''s',                  'Lattice Bridge Road, Adyar',      'Chennai',    '04424412345', 'Global favorite burgers and fries',                       13.0067, 80.2570, 'ACTIVE', NOW()),
(8,  1, 'Pizza Hut',                    'DB Road, RS Puram',               'Coimbatore', '04222451234', 'Pan pizzas and pasta',                                    11.0018, 76.9528, 'ACTIVE', NOW()),
(9,  1, 'Subway',                       'KK Nagar Main Road',              'Madurai',    '04522345678', 'Fresh-built submarine sandwiches',                        9.9394,  78.1210, 'ACTIVE', NOW()),
(10, 1, 'Burger King',                  'Old Mahabalipuram Road',          'Chennai',    '04424971234', 'Home of the flame-grilled Whopper',                       12.9010, 80.2279, 'ACTIVE', NOW());

INSERT IGNORE INTO menu_items (id, restaurant_id, name, description, price, category, available, prep_time_minutes) VALUES
-- 1. Thalappakatti Biryani
(101, 1, 'Dindigul Mutton Biryani', 'The original recipe, slow-cooked with seeraga samba rice', 320.00, 'BIRYANI', 1, 30),
(102, 1, 'Chicken Biryani',         'Seeraga samba rice with tender chicken',                     280.00, 'BIRYANI', 1, 25),
(103, 1, 'Egg Biryani',             'Fragrant biryani rice with boiled eggs',                     180.00, 'BIRYANI', 1, 20),
(104, 1, 'Chicken 65',              'Spicy deep-fried chicken starter',                           220.00, 'STARTER', 1, 15),

-- 2. Saravana Bhavan
(201, 2, 'Ghee Pongal',    'Rice and lentils cooked in ghee with cashews',   90.00, 'SOUTH_INDIAN', 1, 15),
(202, 2, 'Masala Dosa',    'Crispy dosa with spiced potato filling',        110.00, 'SOUTH_INDIAN', 1, 15),
(203, 2, 'Idli Sambar',    'Steamed rice cakes with lentil sambar',          70.00, 'SOUTH_INDIAN', 1, 10),
(204, 2, 'Filter Coffee',  'Classic South Indian filter coffee',             40.00, 'BEVERAGE',     1, 5),

-- 3. Ponnusamy Hotel
(301, 3, 'Chettinad Chicken Curry', 'Spicy chicken curry in traditional Chettinad masala', 260.00, 'MAIN_COURSE', 1, 25),
(302, 3, 'Mutton Kola Urundai',     'Deep-fried spiced mutton meatballs',                  240.00, 'STARTER',     1, 20),
(303, 3, 'Kothu Parotta',           'Shredded parotta stir-fried with egg and spices',     150.00, 'MAIN_COURSE', 1, 15),
(304, 3, 'Curd Rice',               'Comfort rice with fresh curd and tempering',           80.00, 'SOUTH_INDIAN',1, 10),

-- 4. Anjappar Chettinad Restaurant
(401, 4, 'Chettinad Mutton Chukka', 'Dry-roasted mutton in fiery Chettinad spices', 340.00, 'MAIN_COURSE', 1, 30),
(402, 4, 'Crab Masala',             'Fresh crab cooked in Chettinad masala',        380.00, 'MAIN_COURSE', 1, 35),
(403, 4, 'Parotta (2 pcs)',         'Flaky layered flatbread',                       60.00, 'MAIN_COURSE', 1, 10),
(404, 4, 'Chicken Chettinad',       'Signature Chettinad-style chicken curry',      290.00, 'MAIN_COURSE', 1, 25),

-- 5. Domino's Pizza
(501, 5, 'Margherita Pizza',      'Classic cheese and tomato pizza',        199.00, 'FAST_FOOD', 1, 20),
(502, 5, 'Farmhouse Pizza',       'Loaded with onion, capsicum, tomato, mushroom', 349.00, 'FAST_FOOD', 1, 20),
(503, 5, 'Peppy Paneer Pizza',    'Double paneer with capsicum and red pepper', 329.00, 'FAST_FOOD', 1, 20),
(504, 5, 'Garlic Breadsticks',    'Baked breadsticks with garlic seasoning', 149.00, 'STARTER',   1, 12),

-- 6. KFC
(601, 6, 'Original Recipe Chicken Bucket', '8-piece bucket of KFC''s signature fried chicken', 549.00, 'FAST_FOOD', 1, 20),
(602, 6, 'Zinger Burger',                  'Spicy crispy chicken fillet burger',                199.00, 'FAST_FOOD', 1, 12),
(603, 6, 'Popcorn Chicken',                'Bite-sized crispy fried chicken',                    179.00, 'FAST_FOOD', 1, 10),
(604, 6, 'Krushems',                       'Thick whipped dessert beverage',                      99.00, 'BEVERAGE',  1, 5),

-- 7. McDonald's
(701, 7, 'McAloo Tikki Burger', 'Spiced potato patty burger', 89.00, 'FAST_FOOD', 1, 8),
(702, 7, 'McChicken Burger',    'Crispy chicken patty burger', 159.00, 'FAST_FOOD', 1, 10),
(703, 7, 'McSpicy Paneer',      'Spicy paneer patty burger', 179.00, 'FAST_FOOD', 1, 10),
(704, 7, 'French Fries',        'Golden crispy fries',        99.00, 'FAST_FOOD', 1, 6),

-- 8. Pizza Hut
(801, 8, 'Pan Pizza Margherita', 'Thick-crust classic margherita', 229.00, 'FAST_FOOD',   1, 22),
(802, 8, 'Cheese Burst Pizza',   'Molten cheese-stuffed crust',    399.00, 'FAST_FOOD',   1, 25),
(803, 8, 'Pasta Italiano',       'Creamy white sauce pasta',       229.00, 'MAIN_COURSE', 1, 18),
(804, 8, 'Garlic Bread',         'Toasted garlic herb bread',      129.00, 'STARTER',     1, 10),

-- 9. Subway
(901, 9, 'Veggie Delite Sub',      'Fresh vegetables on choice of bread',  149.00, 'FAST_FOOD', 1, 8),
(902, 9, 'Chicken Teriyaki Sub',   'Grilled teriyaki chicken sub',         219.00, 'FAST_FOOD', 1, 10),
(903, 9, 'Paneer Tikka Sub',       'Spiced paneer tikka sub',              199.00, 'FAST_FOOD', 1, 10),
(904, 9, 'Chocolate Chip Cookie',  'Freshly baked cookie',                  49.00, 'DESSERT',   1, 3),

-- 10. Burger King
(1001, 10, 'Whopper',              'Flame-grilled beef-style patty burger', 209.00, 'FAST_FOOD', 1, 12),
(1002, 10, 'Chicken Whopper',      'Flame-grilled chicken patty burger',    229.00, 'FAST_FOOD', 1, 12),
(1003, 10, 'Crispy Veg Burger',    'Crispy vegetable patty burger',         129.00, 'FAST_FOOD', 1, 10),
(1004, 10, 'Chicken Fries',        'Crispy chicken strips',                 149.00, 'FAST_FOOD', 1, 10);
