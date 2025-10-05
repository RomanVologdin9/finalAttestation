-- ==========================================
-- 5 ЗАПРОСОВ НА ЧТЕНИЕ (SELECT)
-- ==========================================

-- 1. Последние 5 заказов с именем покупателя и описанием товара
SELECT po.id, c.first_name, c.last_name, p.description, po.order_date, po.quantity, os.status_name
FROM order_header po
JOIN customer c ON po.customer_id = c.id
JOIN product p ON po.product_id = p.id
JOIN order_status os ON po.status_id = os.id
ORDER BY po.order_date DESC
LIMIT 5;

-- 2. Топ-3 самых популярных товаров (по количеству проданных единиц)
SELECT 
    p.description as product_name,
    p.category,
    SUM(o.quantity) as total_sold,
    COUNT(o.id) as order_count
FROM product p
JOIN order_header o ON p.id = o.product_id
GROUP BY p.id, p.description, p.category
ORDER BY total_sold DESC
LIMIT 3;

-- 3. Покупатели с наибольшей суммой заказов
SELECT 
    c.id,
    c.first_name || ' ' || c.last_name as customer_name,
    c.email,
    COUNT(o.id) as total_orders,
    SUM(o.quantity * p.price) as total_spent
FROM customer c
JOIN order_header o ON c.id = o.customer_id
JOIN product p ON o.product_id = p.id
GROUP BY c.id, customer_name, c.email
ORDER BY total_spent DESC;

-- 4. Товары, которых осталось мало на складе (менее 10 шт)
SELECT 
    description,
    price,
    quantity,
    category
FROM product
WHERE quantity < 10
ORDER BY quantity ASC;

-- 5. Ежемесячная статистика продаж по категориям
SELECT 
    TO_CHAR(o.order_date, 'YYYY-MM') as month,
    p.category,
    COUNT(o.id) as order_count,
    SUM(o.quantity) as items_sold,
    SUM(o.quantity * p.price) as revenue
FROM order_header o
JOIN product p ON o.product_id = p.id
GROUP BY TO_CHAR(o.order_date, 'YYYY-MM'), p.category
ORDER BY month DESC, revenue DESC;

-- ==========================================
-- 3 ЗАПРОСА НА ИЗМЕНЕНИЕ (UPDATE)
-- ==========================================

-- 6. Обновление количества на складе после продажи (уменьшение на 1 для товара ID=1)
UPDATE product 
SET quantity = quantity - 1 
WHERE id = 1 AND quantity > 0;

-- 7. Повышение цен на 10% для товаров категории "Электроника"
UPDATE product 
SET price = price * 1.1 
WHERE category = 'Электроника';

-- 8. Изменение статуса заказа на "выполнен" для заказов старше 3 дней
UPDATE order_header 
SET status_id = (SELECT id FROM order_status WHERE status_name = 'выполнен')
WHERE order_date < CURRENT_DATE - INTERVAL '3 days'
AND status_id != (SELECT id FROM order_status WHERE status_name = 'выполнен');

-- ==========================================
-- 2 ЗАПРОСА НА УДАЛЕНИЕ (DELETE)
-- ==========================================

-- 9. Удаление клиентов без заказов
DELETE FROM customer 
WHERE id NOT IN (SELECT DISTINCT customer_id FROM order_header);

-- 10. Удаление товаров, которых нет на складе и которые никогда не заказывались
DELETE FROM product 
WHERE quantity = 0 
AND id NOT IN (SELECT DISTINCT product_id FROM order_header);

-- ==========================================
-- ДОПОЛНИТЕЛЬНЫЕ ПРОВЕРОЧНЫЕ ЗАПРОСЫ
-- ==========================================

-- Проверка обновленных цен
SELECT description, price, category 
FROM product 
WHERE category = 'Электроника';

-- Проверка клиентов после удаления
SELECT COUNT(*) as remaining_customers FROM customer;