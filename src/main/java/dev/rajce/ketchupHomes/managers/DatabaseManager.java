package dev.rajce.ketchupHomes.managers;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import dev.rajce.ketchupHomes.KetchupHomes;
import dev.rajce.ketchupHomes.models.Home;
import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;

import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class DatabaseManager {

    private final KetchupHomes plugin;
    private final Logger logger;
    private HikariDataSource dataSource;

    public DatabaseManager(KetchupHomes plugin) {
        this.plugin = plugin;
        this.logger = plugin.getSLF4JLogger();
        initialize();
    }

    /** Setup database connection pool using HikariCP */


    public void initialize(){
        setupDataSource();
        createTables();
    }

    private void setupDataSource() {
        boolean isRemote = plugin.getConfig().getBoolean("use-remote-database", false);

        if (isRemote) {
            try {
                setupMariaDB();
                // Test connection immediately
                try (Connection conn = dataSource.getConnection()) {
                    plugin.getSLF4JLogger().info("Connected to MariaDB successfully.");
                    return;
                }
            } catch (Exception e) {
                plugin.getSLF4JLogger().error("MariaDB connection failed! Falling back to SQLite. Error: " + e.getMessage());
                if (dataSource != null && !dataSource.isClosed()) {
                    dataSource.close();
                }
            }
        }

        setupSQLite();
    }

    private void setupMariaDB() {
        HikariConfig config = new HikariConfig();

        String host = plugin.getConfig().getString("database.hostname", "localhost");
        int port = plugin.getConfig().getInt("database.port", 3306);
        String database = plugin.getConfig().getString("database.name", "minecraft");
        String user = plugin.getConfig().getString("database.username", "root");
        String pass = plugin.getConfig().getString("database.password", "");
        String params = plugin.getConfig().getString("database.parameters", "");

        if (!params.isEmpty() && !params.startsWith("?")) {
            params = "?" + params;
        }
        String url = String.format("jdbc:mariadb://%s:%d/%s%s", host, port, database, params);

        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(pass);
        config.setDriverClassName("org.mariadb.jdbc.Driver");

        config.setMaximumPoolSize(10);
        config.setConnectionTimeout(5000); // 5s timeout for fast fallback
        config.setPoolName("KetchupHomes-MariaDB");

        this.dataSource = new HikariDataSource(config);
    }

    private void setupSQLite() {
        HikariConfig config = new HikariConfig();
        File dbFile = new File(plugin.getDataFolder(), "homes.db");

        config.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        config.setDriverClassName("org.sqlite.JDBC");
        config.setMaximumPoolSize(1);
        config.setPoolName("KetchupHomes-SQLite");

        this.dataSource = new HikariDataSource(config);
    }


    private void createTables() {
        boolean isRemote = plugin.getConfig().getBoolean("use-remote-database");

        // Dynamická syntaxe pro různé DB
        String autoInc = isRemote ? "INT AUTO_INCREMENT PRIMARY KEY" : "INTEGER PRIMARY KEY AUTOINCREMENT";
        String uuidType = isRemote ? "VARCHAR(36)" : "TEXT";

        String sql = "CREATE TABLE IF NOT EXISTS ketchup_homes (" +
                "id " + autoInc + "," +
                "uuid " + uuidType + " NOT NULL," +
                "home_name VARCHAR(64) NOT NULL," +
                "world VARCHAR(64) NOT NULL," +
                "x DOUBLE NOT NULL," +
                "y DOUBLE NOT NULL," +
                "z DOUBLE NOT NULL," +
                "yaw FLOAT NOT NULL," +
                "pitch FLOAT NOT NULL," +
                "UNIQUE (uuid, home_name)" +
                ");";

        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            logger.error("Failed to create tables", e);
        }
    }


    public CompletableFuture<Map<String, Home>> loadHomesAsync(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            Map<String, Home> homes = new LinkedHashMap<>();
            String sql = "SELECT * FROM ketchup_homes WHERE uuid = ? ORDER BY id ASC";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, uuid.toString());
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    String name = rs.getString("home_name");
                    homes.put(name.toLowerCase(), new Home(
                            name,
                            rs.getString("world"),
                            rs.getDouble("x"),
                            rs.getDouble("y"),
                            rs.getDouble("z"),
                            rs.getFloat("yaw"),
                            rs.getFloat("pitch")

                    ));
                }
            } catch (SQLException e) {
                logger.error("Could not load homes for " + uuid, e);
            }
            return homes;
        });
    }

    public CompletableFuture<Boolean> saveHomeAsync(UUID uuid, Home home) {
        return CompletableFuture.supplyAsync(() -> {

            String sql = "INSERT INTO ketchup_homes (uuid, home_name, world, x, y, z, yaw, pitch) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, uuid.toString());
                ps.setString(2, home.getName());
                ps.setString(3, home.getWorldName());
                ps.setDouble(4, home.getX());
                ps.setDouble(5, home.getY());
                ps.setDouble(6, home.getZ());
                ps.setFloat(7, home.getYaw());
                ps.setFloat(8, home.getPitch());

                ps.executeUpdate();
                return true;
            } catch (SQLException e) {

                return false;
            }
        });
    }

    public CompletableFuture<Boolean> deleteHomeAsync(UUID uuid, String homeName) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "DELETE FROM ketchup_homes WHERE uuid = ? AND home_name = ?";
            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, uuid.toString());
                ps.setString(2, homeName);


                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                logger.error("Could not delete home " + homeName + " for " + uuid, e);
                return false;
            }
        });
    }

    public boolean executeBatchInsert(List<UUID> uuids, List<Home> homes) {
        String sql = "INSERT INTO ketchup_homes (uuid, home_name, world, x, y, z, yaw, pitch) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            con.setAutoCommit(false);

            for (int i = 0; i < homes.size(); i++) {
                Home home = homes.get(i);
                UUID uuid = uuids.get(i);

                ps.setString(1, uuid.toString());
                ps.setString(2, home.getName());
                ps.setString(3, home.getWorldName());
                ps.setDouble(4, home.getX());
                ps.setDouble(5, home.getY());
                ps.setDouble(6, home.getZ());
                ps.setFloat(7, home.getYaw());
                ps.setFloat(8, home.getPitch());

                ps.addBatch();
            }

            ps.executeBatch();
            con.commit();
            return true;

        } catch (SQLException e) {
            plugin.getLogger().severe("Database error during batch insert: " + e.getMessage());
            return false;
        }
    }
    public CompletableFuture<List<String>> fetchHomesNamesAsync(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            List<String> homeNames = new ArrayList<>();
            String sql = "SELECT home_name FROM ketchup_homes WHERE uuid = ? ORDER BY id ASC";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        homeNames.add(rs.getString("home_name"));
                    }
                }
            } catch (SQLException e) {
                logger.error("Could not fetch home names for " + uuid, e);
            }
            return homeNames;
        });
    }

    public CompletableFuture<Home> fetchHomeAsync(UUID uuid, String homeName) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM ketchup_homes WHERE uuid = ? AND home_name = ? ORDER BY id ASC";

            try (Connection conn = dataSource.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, uuid.toString());
                ps.setString(2, homeName);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Home(
                                rs.getString("home_name"),
                                rs.getString("world"),
                                rs.getDouble("x"),
                                rs.getDouble("y"),
                                rs.getDouble("z"),
                                rs.getFloat("yaw"),
                                rs.getFloat("pitch")
                        );
                    }
                }
            } catch (SQLException e) {
                logger.error("Could not fetch home " + homeName + " for " + uuid, e);
            }
            return null;
        });
    }


    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Database connection pool closed.");
        }
    }
}