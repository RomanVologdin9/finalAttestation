-- Создание таблицы статусов заказов
CREATE TABLE IF NOT EXISTS order_status (
    id SERIAL PRIMARY KEY,
    status_name VARCHAR(50) NOT NULL UNIQUE
);

COMMENT ON TABLE order_status IS 'Справочник статусов заказов';
COMMENT ON COLUMN order_status.id IS 'Уникальный идентификатор статуса';
COMMENT ON COLUMN order_status.status_name IS 'Название статуса (например, "обработан", "доставляется")';

-- Создание таблицы товаров
CREATE TABLE IF NOT EXISTS product (
    id SERIAL PRIMARY KEY,
    description TEXT NOT NULL,
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    quantity INT NOT NULL CHECK (quantity >= 0),
    category VARCHAR(100) NOT NULL
);

COMMENT ON TABLE product IS 'Таблица товаров';
COMMENT ON COLUMN product.id IS 'Уникальный идентификатор товара';
COMMENT ON COLUMN product.price IS 'Стоимость товара (неотрицательная)';
COMMENT ON COLUMN product.quantity IS 'Количество на складе (неотрицательное)';

-- Создание таблицы покупателей
CREATE TABLE IF NOT EXISTS customer (
    id SERIAL PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(100)
);

COMMENT ON TABLE customer IS 'Таблица покупателей';
COMMENT ON COLUMN customer.first_name IS 'Имя покупателя';
COMMENT ON COLUMN customer.email IS 'Электронная почта покупателя';

-- Создание таблицы заказов
CREATE TABLE IF NOT EXISTS order_header (
    id SERIAL PRIMARY KEY,
    product_id INT NOT NULL REFERENCES product(id),
    customer_id INT NOT NULL REFERENCES customer(id),
    order_date DATE NOT NULL DEFAULT CURRENT_DATE,
    quantity INT NOT NULL CHECK (quantity > 0),
    status_id INT NOT NULL REFERENCES order_status(id)
);

COMMENT ON TABLE order_header IS 'Таблица заказов';
COMMENT ON COLUMN order_header.order_date IS 'Дата заказа';
COMMENT ON COLUMN order_header.quantity IS 'Количество товара в заказе';

-- Создание индексов для ускорения запросов
CREATE INDEX IF NOT EXISTS idx_order_product_id ON order_header(product_id);
CREATE INDEX IF NOT EXISTS idx_order_customer_id ON order_header(customer_id);
CREATE INDEX IF NOT EXISTS idx_order_order_date ON order_header(order_date);
CREATE INDEX IF NOT EXISTS idx_order_status_id ON order_header(status_id);