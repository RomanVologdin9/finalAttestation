package org.example;

import java.sql.*;
import java.util.Properties;
import java.io.InputStream;

public class App {

    private static String url;
    private static String user;
    private static String password;

    public static void main(String[] args) {
        // Загружаем настройки из файла
        loadProperties();

        // Демонстрация CRUD операций в транзакции
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            // Отключаем авто-коммит для управления транзакциями вручную
            connection.setAutoCommit(false);

            System.out.println("=== Демонстрация CRUD операций ===");

            // 1. Вставка нового товара и покупателя
            System.out.println("\n1. Вставка нового товара и покупателя:");
            int newProductId = insertProduct(connection, "Новая механическая клавиатура", 7500.00, 25, "Электроника");
            int newCustomerId = insertCustomer(connection, "Андрей", "Зайцев", "+79111234567", "zaytsev@mail.ru");

            // 2. Создание заказа для нового покупателя
            System.out.println("\n2. Создание заказа:");
            createOrder(connection, newProductId, newCustomerId, 2, 1); // status_id=1 (Обрабатывается)

            // 3. Чтение и вывод последних 5 заказов
            System.out.println("\n3. Последние 5 заказов:");
            readLast5Orders(connection);

            // 4. Обновление цены и количества товара
            System.out.println("\n4. Обновление товара:");
            updateProduct(connection, 1, 56000.00, 8); // Обновляем ноутбук

            // 5. Удаление тестовых записей (новых заказов, покупателей, товаров)
            System.out.println("\n5. Удаление тестовых данных:");
            deleteTestData(connection, newCustomerId, newProductId);

            // Если всё прошло успешно - коммитим транзакцию
            connection.commit();
            System.out.println("\n>>> Все операции выполнены успешно. Транзакция закоммичена.");

        } catch (SQLException e) {
            System.err.println(">>> Произошла ошибка SQL: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println(">>> Произошла общая ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void loadProperties() {
        Properties props = new Properties();
        try (InputStream input = App.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("Не найден файл application.properties");
            }
            props.load(input);

            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");

            System.out.println("Настройки загружены: " + url);

        } catch (Exception e) {
            throw new RuntimeException("Ошибка загрузки настроек: " + e.getMessage(), e);
        }
    }

    // --- CRUD METHODS ---

    private static int insertProduct(Connection conn, String description, double price, int quantity, String category) throws SQLException {
        String sql = "INSERT INTO product (description, price, quantity, category) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, description);
            pstmt.setDouble(2, price);
            pstmt.setInt(3, quantity);
            pstmt.setString(4, category);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    System.out.println("Добавлен товар с ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Не удалось получить ID нового товара.");
                }
            }
        }
    }

    private static int insertCustomer(Connection conn, String firstName, String lastName, String phone, String email) throws SQLException {
        String sql = "INSERT INTO customer (first_name, last_name, phone, email) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, firstName);
            pstmt.setString(2, lastName);
            pstmt.setString(3, phone);
            pstmt.setString(4, email);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    System.out.println("Добавлен покупатель с ID: " + id);
                    return id;
                } else {
                    throw new SQLException("Не удалось получить ID нового покупателя.");
                }
            }
        }
    }

    private static void createOrder(Connection conn, int productId, int customerId, int quantity, int statusId) throws SQLException {
        String sql = "INSERT INTO order_header (product_id, customer_id, quantity, status_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.setInt(2, customerId);
            pstmt.setInt(3, quantity);
            pstmt.setInt(4, statusId);
            pstmt.executeUpdate();
            System.out.println("Создан заказ для покупателя ID: " + customerId + " на товар ID: " + productId);
        }
    }

    private static void readLast5Orders(Connection conn) throws SQLException {
        String sql = """
                SELECT po.id, c.first_name, c.last_name, p.description, po.order_date, po.quantity, os.status_name
                FROM order_header po
                JOIN customer c ON po.customer_id = c.id
                JOIN product p ON po.product_id = p.id
                JOIN order_status os ON po.status_id = os.id
                ORDER BY po.order_date DESC
                LIMIT 5
                """;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.printf("Заказ #%d | Покупатель: %s %s | Товар: %s | Дата: %s | Кол-во: %d | Статус: %s%n",
                        rs.getInt("id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("description"),
                        rs.getDate("order_date"),
                        rs.getInt("quantity"),
                        rs.getString("status_name"));
            }
        }
    }

    private static void updateProduct(Connection conn, int productId, double newPrice, int newQuantity) throws SQLException {
        String sql = "UPDATE product SET price = ?, quantity = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newPrice);
            pstmt.setInt(2, newQuantity);
            pstmt.setInt(3, productId);
            int rowsUpdated = pstmt.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("Обновлен товар с ID: " + productId);
            } else {
                System.out.println("Товар с ID " + productId + " не найден.");
            }
        }
    }

    private static void deleteTestData(Connection conn, int customerId, int productId) throws SQLException {
        // Сначала удаляем заказы, чтобы не нарушить внешние ключи
        String deleteOrdersSql = "DELETE FROM order_header WHERE customer_id = ? OR product_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(deleteOrdersSql)) {
            pstmt.setInt(1, customerId);
            pstmt.setInt(2, productId);
            int ordersDeleted = pstmt.executeUpdate();
            System.out.println("Удалено заказов: " + ordersDeleted);
        }

        // Затем удаляем покупателя и товар
        String deleteCustomerSql = "DELETE FROM customer WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(deleteCustomerSql)) {
            pstmt.setInt(1, customerId);
            int customersDeleted = pstmt.executeUpdate();
            System.out.println("Удалено покупателей: " + customersDeleted);
        }

        String deleteProductSql = "DELETE FROM product WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(deleteProductSql)) {
            pstmt.setInt(1, productId);
            int productsDeleted = pstmt.executeUpdate();
            System.out.println("Удалено товаров: " + productsDeleted);
        }
    }
}