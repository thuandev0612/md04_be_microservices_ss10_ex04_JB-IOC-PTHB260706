CREATE TABLE IF NOT EXISTS medicines (
    id BIGINT PRIMARY KEY,
    medicine_name VARCHAR(100) NOT NULL,
    price NUMERIC(14, 2) NOT NULL CHECK (price >= 0),
    stock INTEGER NOT NULL CHECK (stock >= 0)
);

CREATE TABLE IF NOT EXISTS orders (
    id VARCHAR(100) PRIMARY KEY,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    price_sell NUMERIC(14, 2) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    timestamp TIMESTAMPTZ NOT NULL,
    total_amount NUMERIC(24, 2) NOT NULL
);

INSERT INTO medicines (id, medicine_name, price, stock) VALUES
    (1, 'Paracetamol', 10000, 100),
    (2, 'Vitamin C', 15000, 50)
ON CONFLICT (id) DO NOTHING;
