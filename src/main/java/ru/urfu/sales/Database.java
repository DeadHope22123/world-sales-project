package ru.urfu.sales;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Database {
    private final String url;

    public Database(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
    }

    private Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(url);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public void createTables() throws SQLException {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS regions (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS countries (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL, region_id INTEGER NOT NULL, FOREIGN KEY (region_id) REFERENCES regions(id))");
            stmt.execute("CREATE TABLE IF NOT EXISTS item_types (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE NOT NULL)");
            stmt.execute("CREATE TABLE IF NOT EXISTS sales (id INTEGER PRIMARY KEY AUTOINCREMENT, country_id INTEGER NOT NULL, item_type_id INTEGER NOT NULL, sales_channel TEXT NOT NULL, order_priority TEXT NOT NULL, order_date TEXT NOT NULL, units_sold INTEGER NOT NULL, total_profit REAL NOT NULL, FOREIGN KEY (country_id) REFERENCES countries(id), FOREIGN KEY (item_type_id) REFERENCES item_types(id))");
        }
    }

    public void saveAll(List<Sale> sales) throws SQLException {
        createTables();
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (Statement clear = conn.createStatement()) {
                clear.execute("DELETE FROM sales");
                clear.execute("DELETE FROM countries");
                clear.execute("DELETE FROM regions");
                clear.execute("DELETE FROM item_types");
            }

            Map<String, Integer> regionIds = new HashMap<>();
            Map<String, Integer> countryIds = new HashMap<>();
            Map<String, Integer> itemIds = new HashMap<>();

            String sql = "INSERT INTO sales (country_id, item_type_id, sales_channel, order_priority, order_date, units_sold, total_profit) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Sale s : sales) {
                    int regionId = getOrInsert(conn, regionIds, s.getRegion(), "INSERT INTO regions(name) VALUES (?)");
                    int countryId = getOrInsertCountry(conn, countryIds, s.getCountry(), regionId);
                    int itemId = getOrInsert(conn, itemIds, s.getItemType(), "INSERT INTO item_types(name) VALUES (?)");

                    ps.setInt(1, countryId);
                    ps.setInt(2, itemId);
                    ps.setString(3, s.getSalesChannel());
                    ps.setString(4, s.getOrderPriority());
                    ps.setString(5, s.getOrderDate().toString());
                    ps.setInt(6, s.getUnitsSold());
                    ps.setDouble(7, s.getTotalProfit());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        }
    }

    public List<Sale> loadAll() throws SQLException {
        List<Sale> result = new ArrayList<>();
        String sql = "SELECT r.name, c.name, i.name, s.sales_channel, s.order_priority, s.order_date, s.units_sold, s.total_profit "
                + "FROM sales s "
                + "JOIN countries c ON s.country_id = c.id "
                + "JOIN regions r ON c.region_id = r.id "
                + "JOIN item_types i ON s.item_type_id = i.id";

        try (Connection conn = connect(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(new Sale(
                        rs.getString(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        LocalDate.parse(rs.getString(6)),
                        rs.getInt(7),
                        rs.getDouble(8)
                ));
            }
        }
        return result;
    }

    public Map<String, Long> queryUnitsByRegion() throws SQLException {
        Map<String, Long> map = new LinkedHashMap<>();
        String sql = "SELECT r.name, SUM(s.units_sold) AS total FROM sales s "
                + "JOIN countries c ON s.country_id = c.id "
                + "JOIN regions r ON c.region_id = r.id "
                + "GROUP BY r.name ORDER BY total DESC";
        try (Connection conn = connect(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString(1), rs.getLong(2));
            }
        }
        return map;
    }

    public String queryTopEuropeAsia() throws SQLException {
        String sql = "SELECT c.name, r.name, s.total_profit FROM sales s "
                + "JOIN countries c ON s.country_id = c.id "
                + "JOIN regions r ON c.region_id = r.id "
                + "WHERE r.name IN ('Europe', 'Asia') "
                + "ORDER BY s.total_profit DESC LIMIT 1";
        try (Connection conn = connect(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return String.format(Locale.US, "%s (%s) — %,.2f", rs.getString(1), rs.getString(2), rs.getDouble(3));
            }
        }
        return "Не найдено";
    }

    public String queryTopAfricaInRange() throws SQLException {
        String sql = "SELECT c.name, r.name, s.total_profit FROM sales s "
                + "JOIN countries c ON s.country_id = c.id "
                + "JOIN regions r ON c.region_id = r.id "
                + "WHERE r.name IN ('Middle East and North Africa', 'Sub-Saharan Africa') "
                + "AND s.total_profit BETWEEN 420000 AND 440000 "
                + "ORDER BY s.total_profit DESC LIMIT 1";
        try (Connection conn = connect(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return String.format(Locale.US, "%s (%s) — %,.2f", rs.getString(1), rs.getString(2), rs.getDouble(3));
            }
        }
        return "Не найдено";
    }

    private int getOrInsert(Connection conn, Map<String, Integer> cache, String value, String sql) throws SQLException {
        if (cache.containsKey(value)) {
            return cache.get(value);
        }
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, value);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                cache.put(value, id);
                return id;
            }
        }
    }

    private int getOrInsertCountry(Connection conn, Map<String, Integer> cache, String country, int regionId) throws SQLException {
        if (cache.containsKey(country)) {
            return cache.get(country);
        }
        String sql = "INSERT INTO countries(name, region_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, country);
            ps.setInt(2, regionId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                cache.put(country, id);
                return id;
            }
        }
    }
}
