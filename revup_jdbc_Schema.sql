-- ==========================================
----------  RevUP Car Store System ----------
-- ==========================================
CREATE TABLE vehicles (
    vehicle_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    vehicle_type VARCHAR(20) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    year INTEGER NOT NULL,
    price NUMERIC(14,2) NOT NULL,
    color VARCHAR(50) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,

    number_of_passenger INTEGER,
    transmission_type VARCHAR(30),
    fuel_type VARCHAR(30),
    bike_type VARCHAR(50),
    has_gears BOOLEAN,
    number_of_gears INTEGER,
    engine_capacity INTEGER,
    image_path VARCHAR(255),

    CONSTRAINT chk_vehicle_type CHECK (vehicle_type IN ('CAR','BIKE','MOTORBIKE')),
    CONSTRAINT chk_vehicle_brand CHECK (length(btrim(brand)) > 0),
    CONSTRAINT chk_vehicle_model CHECK (length(btrim(model)) > 0),
    CONSTRAINT chk_vehicle_color CHECK (length(btrim(color)) > 0),
    CONSTRAINT chk_vehicle_year CHECK (year BETWEEN 1985 AND 2027),
    CONSTRAINT chk_vehicle_price CHECK (price >= 0),
    CONSTRAINT chk_vehicle_subtype CHECK (
        (
            vehicle_type = 'CAR'
            AND number_of_passenger BETWEEN 2 AND 8
            AND transmission_type IS NOT NULL
            AND upper(transmission_type) IN ('AUTOMATIC','MANUAL','ELECTRIC')
            AND fuel_type IS NOT NULL
            AND upper(fuel_type) IN ('PETROL','DIESEL','GAS','ELECTRIC')
            AND bike_type IS NULL AND has_gears IS NULL
            AND number_of_gears IS NULL AND engine_capacity IS NULL
        )
        OR
        (
            vehicle_type = 'BIKE'
            AND bike_type IS NOT NULL AND length(btrim(bike_type)) > 0
            AND has_gears IS NOT NULL AND number_of_gears IS NOT NULL
            AND (
                (has_gears = FALSE AND number_of_gears = 0)
                OR (has_gears = TRUE AND number_of_gears >= 1)
            )
            AND number_of_passenger IS NULL AND transmission_type IS NULL
            AND fuel_type IS NULL AND engine_capacity IS NULL
        )
        OR
        (
            vehicle_type = 'MOTORBIKE'
            AND engine_capacity IS NOT NULL AND engine_capacity > 0
            AND transmission_type IS NOT NULL
            AND upper(transmission_type) IN ('MANUAL','AUTOMATIC','CVT')
            AND number_of_passenger IS NULL AND fuel_type IS NULL
            AND bike_type IS NULL AND has_gears IS NULL
            AND number_of_gears IS NULL
        )
    )
);

CREATE TABLE customers (
    customer_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(150) NOT NULL,
    total_purchases NUMERIC(14,2) NOT NULL DEFAULT 0,
    category VARCHAR(20) NOT NULL DEFAULT 'REGULAR',

    CONSTRAINT chk_customer_name CHECK (length(btrim(name)) >= 3),
    CONSTRAINT chk_customer_phone CHECK (btrim(phone) ~ '^[0-9]{11}$'),
    -- Java regex: ^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$
    CONSTRAINT chk_customer_email CHECK (
        btrim(email) ~ '^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$'
    ),
    CONSTRAINT chk_customer_total CHECK (total_purchases >= 0),
    CONSTRAINT chk_customer_category CHECK (
        (total_purchases < 500000 AND category = 'REGULAR')
        OR (total_purchases >= 500000 AND total_purchases < 1500000 AND category = 'SILVER')
        OR (total_purchases >= 1500000 AND total_purchases < 3000000 AND category = 'GOLD')
        OR (total_purchases >= 3000000 AND category = 'VIP')
    )
);

CREATE TABLE users (
    user_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(30) NOT NULL,
    CONSTRAINT chk_username CHECK (length(btrim(username)) > 0),
    CONSTRAINT chk_full_name CHECK (length(btrim(full_name)) > 0),
    CONSTRAINT chk_password_hash CHECK (
        password_hash ~ '^\$2[aby]\$[0-9]{2}\$[./A-Za-z0-9]{53}$'
    ),
    CONSTRAINT chk_user_role CHECK (role IN ('MANAGER','SALES_EMPLOYEE'))
);

CREATE TABLE sales (
    sale_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id INTEGER NOT NULL REFERENCES customers(customer_id),
    vehicle_id INTEGER NOT NULL UNIQUE REFERENCES vehicles(vehicle_id),
    user_id INTEGER NOT NULL REFERENCES users(user_id),
    sale_date DATE NOT NULL DEFAULT CURRENT_DATE,
    original_price NUMERIC(14,2) NOT NULL,
    discount_amount NUMERIC(14,2) NOT NULL,
    final_price NUMERIC(14,2) NOT NULL,
    CONSTRAINT chk_original_price CHECK (original_price >= 0),
    CONSTRAINT chk_discount CHECK (discount_amount >= 0 AND discount_amount <= original_price),
    CONSTRAINT chk_final_price CHECK (final_price = original_price - discount_amount)
);


