package com.stagecraft.storage;

import com.stagecraft.exception.InvalidBudgetException;
import com.stagecraft.model.*;
import com.stagecraft.security.PasswordUtil;
import java.io.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Handles persistent storage for StageCraft using MySQL via JDBC.
 * Loads relational records into DataContainer at startup and saves
 * in-memory state back inside a JDBC transaction.
 * Falls back to local serialized storage if MySQL is unavailable.
 */
public class DataManager {
    private static final String BACKUP_FILE = "data/stagecraft_data.ser";

    public static boolean saveData(DataContainer container) {
        if (container == null) {
            return false;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureSchema(conn);
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                clearAllTables(conn);
                insertProductions(conn, container);
                insertLocations(conn, container);
                insertEquipment(conn, container);
                insertCrewMembers(conn, container);
                insertActors(conn, container);
                insertScenes(conn, container);
                insertSceneEquipment(conn, container);
                insertExpenses(conn, container);
                insertCrewTasks(conn, container);
                insertMaintenanceRecords(conn, container);
                insertAuditions(conn, container);
                insertUsers(conn, container);

                conn.commit();
                System.out.println(">> [DataManager] Data successfully saved to MySQL database.");
                return true;
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println(">> [DataManager] Rollback failed: " + rollbackEx.getMessage());
                }
                System.err.println(">> [DataManager] Error saving data to MySQL: " + e.getMessage());
                return false;
            } finally {
                try {
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            System.err.println(">> [DataManager] MySQL unavailable (" + e.getMessage() + "). Saving local backup...");
            return saveBackupSerialized(container);
        }
    }

    public static DataContainer loadData() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            ensureSchema(conn);

            if (isDatabaseEmpty(conn)) {
                System.out.println(">> [DataManager] MySQL database is empty. Seeding initial StageCraft records...");
                DataContainer seed = createSampleData();
                saveData(seed);
                return seed;
            }

            DataContainer container = new DataContainer();
            loadProductions(conn, container);
            loadLocations(conn, container);
            loadEquipment(conn, container);
            loadCrewMembers(conn, container);
            loadActors(conn, container);
            loadScenes(conn, container);
            loadSceneEquipment(conn, container);
            loadExpenses(conn, container);
            loadCrewTasks(conn, container);
            loadMaintenanceRecords(conn, container);
            loadAuditions(conn, container);
            loadUsers(conn, container);
            if (container.getUsers().isEmpty()) {
                seedDefaultUsers(container);
                insertUsers(conn, container);
            }

            System.out.println(">> [DataManager] Loaded records from MySQL database.");
            return container;
        } catch (SQLException e) {
            System.err.println(">> [DataManager] Could not connect to MySQL: " + e.getMessage());
            System.err.println(">> [DataManager] Falling back to local serialized storage...");
            return loadBackupSerialized();
        }
    }

    private static void ensureSchema(Connection conn) throws SQLException {
        String[] ddlStatements = {
                "CREATE TABLE IF NOT EXISTS productions (" +
                        "production_id VARCHAR(30) PRIMARY KEY, " +
                        "title VARCHAR(150) NOT NULL, " +
                        "genre VARCHAR(80) NOT NULL, " +
                        "description TEXT, " +
                        "estimated_budget DOUBLE NOT NULL, " +
                        "start_date DATE NOT NULL, " +
                        "end_date DATE NOT NULL, " +
                        "status VARCHAR(30) NOT NULL, " +
                        "director_id VARCHAR(30) NULL)",
                "CREATE TABLE IF NOT EXISTS locations (" +
                        "location_id VARCHAR(30) PRIMARY KEY, " +
                        "name VARCHAR(150) NOT NULL, " +
                        "address VARCHAR(255) NOT NULL, " +
                        "daily_rate DOUBLE NOT NULL, " +
                        "booked BOOLEAN NOT NULL DEFAULT FALSE)",
                "CREATE TABLE IF NOT EXISTS equipment (" +
                        "equipment_id VARCHAR(30) PRIMARY KEY, " +
                        "name VARCHAR(150) NOT NULL, " +
                        "category VARCHAR(80) NOT NULL, " +
                        "daily_rate DOUBLE NOT NULL, " +
                        "booked BOOLEAN NOT NULL DEFAULT FALSE, " +
                        "eq_condition VARCHAR(30) NOT NULL DEFAULT 'OPERATIONAL', " +
                        "next_maintenance_due DATE NULL)",
                "CREATE TABLE IF NOT EXISTS crew_members (" +
                        "member_id VARCHAR(30) PRIMARY KEY, " +
                        "role_type VARCHAR(30) NOT NULL, " +
                        "name VARCHAR(120) NOT NULL, " +
                        "contact_info VARCHAR(150) NOT NULL, " +
                        "base_compensation DOUBLE NOT NULL, " +
                        "department VARCHAR(80) NOT NULL, " +
                        "experience_years INT NOT NULL, " +
                        "specialty VARCHAR(255) NOT NULL)",
                "CREATE TABLE IF NOT EXISTS actors (" +
                        "member_id VARCHAR(30) PRIMARY KEY, " +
                        "name VARCHAR(120) NOT NULL, " +
                        "contact_info VARCHAR(150) NOT NULL, " +
                        "base_compensation DOUBLE NOT NULL, " +
                        "character_name VARCHAR(120) NOT NULL, " +
                        "assigned_production_id VARCHAR(30) NULL, " +
                        "CONSTRAINT fk_actor_production FOREIGN KEY (assigned_production_id) " +
                        "REFERENCES productions(production_id) ON DELETE SET NULL ON UPDATE CASCADE)",
                "CREATE TABLE IF NOT EXISTS scenes (" +
                        "scene_id VARCHAR(30) PRIMARY KEY, " +
                        "scene_name VARCHAR(150) NOT NULL, " +
                        "production_id VARCHAR(30) NOT NULL, " +
                        "shooting_date DATE NOT NULL, " +
                        "start_time TIME NOT NULL, " +
                        "end_time TIME NOT NULL, " +
                        "location_id VARCHAR(30) NULL, " +
                        "status VARCHAR(30) NOT NULL, " +
                        "priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', " +
                        "deadline DATE NULL, " +
                        "CONSTRAINT fk_scene_production FOREIGN KEY (production_id) " +
                        "REFERENCES productions(production_id) ON DELETE CASCADE ON UPDATE CASCADE, " +
                        "CONSTRAINT fk_scene_location FOREIGN KEY (location_id) " +
                        "REFERENCES locations(location_id) ON DELETE SET NULL ON UPDATE CASCADE)",
                "CREATE TABLE IF NOT EXISTS scene_equipment (" +
                        "scene_id VARCHAR(30) NOT NULL, " +
                        "equipment_id VARCHAR(30) NOT NULL, " +
                        "PRIMARY KEY (scene_id, equipment_id), " +
                        "CONSTRAINT fk_se_scene FOREIGN KEY (scene_id) REFERENCES scenes(scene_id) ON DELETE CASCADE ON UPDATE CASCADE, " +
                        "CONSTRAINT fk_se_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(equipment_id) ON DELETE CASCADE ON UPDATE CASCADE)",
                "CREATE TABLE IF NOT EXISTS expenses (" +
                        "expense_id VARCHAR(30) PRIMARY KEY, " +
                        "production_id VARCHAR(30) NOT NULL, " +
                        "category VARCHAR(100) NOT NULL, " +
                        "description TEXT, " +
                        "amount DOUBLE NOT NULL, " +
                        "expense_date DATE NOT NULL, " +
                        "CONSTRAINT fk_expense_production FOREIGN KEY (production_id) " +
                        "REFERENCES productions(production_id) ON DELETE CASCADE ON UPDATE CASCADE)",
                "CREATE TABLE IF NOT EXISTS crew_tasks (" +
                        "task_id VARCHAR(30) PRIMARY KEY, " +
                        "title VARCHAR(150) NOT NULL, " +
                        "description TEXT, " +
                        "assigned_crew_id VARCHAR(30) NOT NULL, " +
                        "production_id VARCHAR(30) NULL, " +
                        "priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', " +
                        "deadline DATE NOT NULL, " +
                        "status VARCHAR(20) NOT NULL DEFAULT 'PENDING', " +
                        "CONSTRAINT fk_task_crew FOREIGN KEY (assigned_crew_id) " +
                        "REFERENCES crew_members(member_id) ON DELETE CASCADE ON UPDATE CASCADE)",
                "CREATE TABLE IF NOT EXISTS maintenance_records (" +
                        "record_id VARCHAR(30) PRIMARY KEY, " +
                        "equipment_id VARCHAR(30) NOT NULL, " +
                        "maintenance_date DATE NOT NULL, " +
                        "repair_cost DOUBLE NOT NULL, " +
                        "description TEXT, " +
                        "CONSTRAINT fk_maint_equipment FOREIGN KEY (equipment_id) " +
                        "REFERENCES equipment(equipment_id) ON DELETE CASCADE ON UPDATE CASCADE)",
                "CREATE TABLE IF NOT EXISTS auditions (" +
                        "audition_id VARCHAR(30) PRIMARY KEY, " +
                        "candidate_name VARCHAR(120) NOT NULL, " +
                        "contact_info VARCHAR(150) NOT NULL, " +
                        "production_id VARCHAR(30) NULL, " +
                        "character_role VARCHAR(120) NOT NULL, " +
                        "audition_score DOUBLE NOT NULL DEFAULT 0.0, " +
                        "feedback TEXT, " +
                        "status VARCHAR(20) NOT NULL DEFAULT 'REGISTERED')",
                "CREATE TABLE IF NOT EXISTS users (" +
                        "user_id VARCHAR(30) PRIMARY KEY, " +
                        "name VARCHAR(120) NOT NULL, " +
                        "username VARCHAR(60) NOT NULL UNIQUE, " +
                        "password_hash VARCHAR(128) NOT NULL, " +
                        "role VARCHAR(30) NOT NULL, " +
                        "linked_member_id VARCHAR(30) NULL)"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String ddl : ddlStatements) {
                stmt.executeUpdate(ddl);
            }
        }

        // Safely add new columns if upgrading an existing database
        tryAddColumn(conn, "equipment", "eq_condition VARCHAR(30) NOT NULL DEFAULT 'OPERATIONAL'");
        tryAddColumn(conn, "equipment", "next_maintenance_due DATE NULL");
        tryAddColumn(conn, "scenes", "priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM'");
        tryAddColumn(conn, "scenes", "deadline DATE NULL");
    }

    private static void tryAddColumn(Connection conn, String table, String columnDef) {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + columnDef);
        } catch (SQLException ignored) {
            // Column already exists
        }
    }

    private static boolean isDatabaseEmpty(Connection conn) throws SQLException {
        String[] tables = {"productions", "actors", "crew_members", "locations", "equipment", "scenes", "expenses"};
        for (String table : tables) {
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void clearAllTables(Connection conn) throws SQLException {
        String[] tables = {
                "users", "auditions", "maintenance_records", "crew_tasks",
                "scene_equipment", "expenses", "scenes", "actors",
                "crew_members", "equipment", "locations", "productions"
        };
        try (Statement stmt = conn.createStatement()) {
            for (String table : tables) {
                stmt.executeUpdate("DELETE FROM " + table);
            }
        }
    }

    private static void insertProductions(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO productions (production_id, title, genre, description, estimated_budget, start_date, end_date, status, director_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Production p : container.getProductions().values()) {
                ps.setString(1, p.getProductionId());
                ps.setString(2, p.getTitle());
                ps.setString(3, p.getGenre());
                ps.setString(4, p.getDescription());
                ps.setDouble(5, p.getEstimatedBudget());
                ps.setDate(6, Date.valueOf(p.getStartDate()));
                ps.setDate(7, Date.valueOf(p.getEndDate()));
                ps.setString(8, p.getStatus().name());
                setNullableString(ps, 9, p.getDirectorId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertLocations(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO locations (location_id, name, address, daily_rate, booked) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Location loc : container.getLocations().values()) {
                ps.setString(1, loc.getLocationId());
                ps.setString(2, loc.getName());
                ps.setString(3, loc.getAddress());
                ps.setDouble(4, loc.getDailyRate());
                ps.setBoolean(5, loc.isBooked());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertEquipment(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO equipment (equipment_id, name, category, daily_rate, booked, eq_condition, next_maintenance_due) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Equipment eq : container.getEquipment().values()) {
                ps.setString(1, eq.getEquipmentId());
                ps.setString(2, eq.getName());
                ps.setString(3, eq.getCategory());
                ps.setDouble(4, eq.getDailyRate());
                ps.setBoolean(5, eq.isBooked());
                ps.setString(6, eq.getCondition().name());
                if (eq.getNextMaintenanceDueDate() != null) {
                    ps.setDate(7, Date.valueOf(eq.getNextMaintenanceDueDate()));
                } else {
                    ps.setNull(7, Types.DATE);
                }
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertCrewMembers(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO crew_members (member_id, role_type, name, contact_info, base_compensation, department, experience_years, specialty) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (CrewMember cm : container.getCrewMembers().values()) {
                ps.setString(1, cm.getMemberId());
                ps.setString(2, resolveRoleType(cm));
                ps.setString(3, cm.getName());
                ps.setString(4, cm.getContactInfo());
                ps.setDouble(5, cm.getBaseCompensation());
                ps.setString(6, cm.getDepartment());
                ps.setInt(7, cm.getExperienceYears());
                ps.setString(8, resolveSpecialty(cm));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertActors(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO actors (member_id, name, contact_info, base_compensation, character_name, assigned_production_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Actor a : container.getActors().values()) {
                ps.setString(1, a.getMemberId());
                ps.setString(2, a.getName());
                ps.setString(3, a.getContactInfo());
                ps.setDouble(4, a.getBaseCompensation());
                ps.setString(5, a.getCharacterName());
                String prodId = a.getAssignedProductionId();
                if (prodId != null && !container.getProductions().containsKey(prodId)) {
                    prodId = null;
                }
                setNullableString(ps, 6, prodId);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertScenes(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO scenes (scene_id, scene_name, production_id, shooting_date, start_time, end_time, location_id, status, priority, deadline) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Scene s : container.getScenes().values()) {
                if (!container.getProductions().containsKey(s.getProductionId())) {
                    continue;
                }
                ps.setString(1, s.getSceneId());
                ps.setString(2, s.getSceneName());
                ps.setString(3, s.getProductionId());
                ps.setDate(4, Date.valueOf(s.getShootingDate()));
                ps.setTime(5, Time.valueOf(s.getStartTime()));
                ps.setTime(6, Time.valueOf(s.getEndTime()));
                String locId = s.getLocationId();
                if (locId != null && !container.getLocations().containsKey(locId)) {
                    locId = null;
                }
                setNullableString(ps, 7, locId);
                ps.setString(8, s.getStatus().name());
                ps.setString(9, s.getPriority().name());
                if (s.getDeadline() != null) {
                    ps.setDate(10, Date.valueOf(s.getDeadline()));
                } else {
                    ps.setNull(10, Types.DATE);
                }
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertSceneEquipment(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO scene_equipment (scene_id, equipment_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Scene s : container.getScenes().values()) {
                if (!container.getProductions().containsKey(s.getProductionId())) {
                    continue;
                }
                for (String eqId : s.getRequiredEquipmentIds()) {
                    if (container.getEquipment().containsKey(eqId)) {
                        ps.setString(1, s.getSceneId());
                        ps.setString(2, eqId);
                        ps.addBatch();
                    }
                }
            }
            ps.executeBatch();
        }
    }

    private static void insertExpenses(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO expenses (expense_id, production_id, category, description, amount, expense_date) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Expense e : container.getExpenses()) {
                if (!container.getProductions().containsKey(e.getProductionId())) {
                    continue;
                }
                ps.setString(1, e.getExpenseId());
                ps.setString(2, e.getProductionId());
                ps.setString(3, e.getCategory());
                ps.setString(4, e.getDescription());
                ps.setDouble(5, e.getAmount());
                ps.setDate(6, Date.valueOf(e.getExpenseDate()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertCrewTasks(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO crew_tasks (task_id, title, description, assigned_crew_id, production_id, priority, deadline, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (CrewTask t : container.getCrewTasks().values()) {
                if (!container.getCrewMembers().containsKey(t.getAssignedCrewId())) {
                    continue;
                }
                ps.setString(1, t.getTaskId());
                ps.setString(2, t.getTitle());
                ps.setString(3, t.getDescription());
                ps.setString(4, t.getAssignedCrewId());
                setNullableString(ps, 5, t.getProductionId());
                ps.setString(6, t.getPriority().name());
                ps.setDate(7, Date.valueOf(t.getDeadline()));
                ps.setString(8, t.getStatus().name());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertMaintenanceRecords(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO maintenance_records (record_id, equipment_id, maintenance_date, repair_cost, description) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (MaintenanceRecord mr : container.getMaintenanceRecords()) {
                if (!container.getEquipment().containsKey(mr.getEquipmentId())) {
                    continue;
                }
                ps.setString(1, mr.getRecordId());
                ps.setString(2, mr.getEquipmentId());
                ps.setDate(3, Date.valueOf(mr.getMaintenanceDate()));
                ps.setDouble(4, mr.getRepairCost());
                ps.setString(5, mr.getDescription());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertAuditions(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO auditions (audition_id, candidate_name, contact_info, production_id, character_role, audition_score, feedback, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (AuditionCandidate a : container.getAuditions().values()) {
                ps.setString(1, a.getAuditionId());
                ps.setString(2, a.getCandidateName());
                ps.setString(3, a.getContactInfo());
                setNullableString(ps, 4, a.getProductionId());
                ps.setString(5, a.getCharacterRole());
                ps.setDouble(6, a.getAuditionScore());
                ps.setString(7, a.getFeedback());
                ps.setString(8, a.getStatus().name());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertUsers(Connection conn, DataContainer container) throws SQLException {
        String sql = "INSERT INTO users (user_id, name, username, password_hash, role, linked_member_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (User u : container.getUsers().values()) {
                ps.setString(1, u.getUserId());
                ps.setString(2, u.getName());
                ps.setString(3, u.getUsername());
                ps.setString(4, u.getPasswordHash());
                ps.setString(5, u.getRole().name());
                setNullableString(ps, 6, u.getLinkedMemberId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void loadProductions(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT production_id, title, genre, description, estimated_budget, start_date, end_date, status, director_id FROM productions";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                try {
                    Production p = new Production(
                            rs.getString("production_id"),
                            rs.getString("title"),
                            rs.getString("genre"),
                            rs.getString("description"),
                            rs.getDouble("estimated_budget"),
                            rs.getDate("start_date").toLocalDate(),
                            rs.getDate("end_date").toLocalDate(),
                            ProductionStatus.valueOf(rs.getString("status"))
                    );
                    p.setDirectorId(rs.getString("director_id"));
                    container.getProductions().put(p.getProductionId(), p);
                } catch (InvalidBudgetException e) {
                    System.err.println(">> [DataManager] Skipped invalid production row: " + e.getMessage());
                }
            }
        }
    }

    private static void loadLocations(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT location_id, name, address, daily_rate, booked FROM locations";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Location loc = new Location(
                        rs.getString("location_id"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getDouble("daily_rate")
                );
                if (rs.getBoolean("booked")) {
                    loc.book();
                }
                container.getLocations().put(loc.getLocationId(), loc);
            }
        }
    }

    private static void loadEquipment(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT equipment_id, name, category, daily_rate, booked, eq_condition, next_maintenance_due FROM equipment";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Equipment eq = new Equipment(
                        rs.getString("equipment_id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("daily_rate")
                );
                String cond = rs.getString("eq_condition");
                if (cond != null && !cond.isEmpty()) {
                    try {
                        eq.setCondition(EquipmentCondition.valueOf(cond));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                Date dueDate = rs.getDate("next_maintenance_due");
                if (dueDate != null) {
                    eq.setNextMaintenanceDueDate(dueDate.toLocalDate());
                }
                if (rs.getBoolean("booked") && eq.getCondition() == EquipmentCondition.OPERATIONAL) {
                    eq.book();
                }
                container.getEquipment().put(eq.getEquipmentId(), eq);
            }
        }
    }

    private static void loadCrewMembers(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT member_id, role_type, name, contact_info, base_compensation, department, experience_years, specialty FROM crew_members";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CrewMember member = buildCrewMember(
                        rs.getString("role_type"),
                        rs.getString("member_id"),
                        rs.getString("name"),
                        rs.getString("contact_info"),
                        rs.getDouble("base_compensation"),
                        rs.getInt("experience_years"),
                        rs.getString("specialty")
                );
                container.getCrewMembers().put(member.getMemberId(), member);
            }
        }
    }

    private static void loadActors(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT member_id, name, contact_info, base_compensation, character_name, assigned_production_id FROM actors";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Actor actor = new Actor(
                        rs.getString("member_id"),
                        rs.getString("name"),
                        rs.getString("contact_info"),
                        rs.getDouble("base_compensation"),
                        rs.getString("character_name"),
                        rs.getString("assigned_production_id")
                );
                container.getActors().put(actor.getMemberId(), actor);
            }
        }
    }

    private static void loadScenes(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT scene_id, scene_name, production_id, shooting_date, start_time, end_time, location_id, status, priority, deadline FROM scenes";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                LocalDate shootDate = rs.getDate("shooting_date").toLocalDate();
                Date dl = rs.getDate("deadline");
                LocalDate deadline = (dl != null) ? dl.toLocalDate() : shootDate;
                PriorityLevel priority = PriorityLevel.MEDIUM;
                String prioStr = rs.getString("priority");
                if (prioStr != null && !prioStr.isEmpty()) {
                    try {
                        priority = PriorityLevel.valueOf(prioStr);
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                Scene scene = new Scene(
                        rs.getString("scene_id"),
                        rs.getString("scene_name"),
                        rs.getString("production_id"),
                        shootDate,
                        rs.getTime("start_time").toLocalTime(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getString("location_id"),
                        priority,
                        deadline
                );
                scene.setStatus(SceneStatus.valueOf(rs.getString("status")));
                container.getScenes().put(scene.getSceneId(), scene);
            }
        }
    }

    private static void loadSceneEquipment(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT scene_id, equipment_id FROM scene_equipment";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Scene scene = container.getScenes().get(rs.getString("scene_id"));
                if (scene != null) {
                    scene.addEquipment(rs.getString("equipment_id"));
                }
            }
        }
    }

    private static void loadExpenses(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT expense_id, production_id, category, description, amount, expense_date FROM expenses";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                try {
                    Expense expense = new Expense(
                            rs.getString("expense_id"),
                            rs.getString("production_id"),
                            rs.getString("category"),
                            rs.getString("description"),
                            rs.getDouble("amount"),
                            rs.getDate("expense_date").toLocalDate()
                    );
                    container.getExpenses().add(expense);
                } catch (InvalidBudgetException e) {
                    System.err.println(">> [DataManager] Skipped invalid expense row: " + e.getMessage());
                }
            }
        }
    }

    private static void loadCrewTasks(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT task_id, title, description, assigned_crew_id, production_id, priority, deadline, status FROM crew_tasks";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                CrewTask task = new CrewTask(
                        rs.getString("task_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("assigned_crew_id"),
                        rs.getString("production_id"),
                        PriorityLevel.valueOf(rs.getString("priority")),
                        rs.getDate("deadline").toLocalDate()
                );
                task.setStatus(TaskStatus.valueOf(rs.getString("status")));
                container.getCrewTasks().put(task.getTaskId(), task);
            }
        }
    }

    private static void loadMaintenanceRecords(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT record_id, equipment_id, maintenance_date, repair_cost, description FROM maintenance_records";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                MaintenanceRecord mr = new MaintenanceRecord(
                        rs.getString("record_id"),
                        rs.getString("equipment_id"),
                        rs.getDate("maintenance_date").toLocalDate(),
                        rs.getDouble("repair_cost"),
                        rs.getString("description")
                );
                container.getMaintenanceRecords().add(mr);
            }
        }
    }

    private static void loadAuditions(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT audition_id, candidate_name, contact_info, production_id, character_role, audition_score, feedback, status FROM auditions";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                AuditionCandidate candidate = new AuditionCandidate(
                        rs.getString("audition_id"),
                        rs.getString("candidate_name"),
                        rs.getString("contact_info"),
                        rs.getString("production_id"),
                        rs.getString("character_role")
                );
                candidate.setAuditionScore(rs.getDouble("audition_score"));
                candidate.setFeedback(rs.getString("feedback"));
                candidate.setStatus(AuditionStatus.valueOf(rs.getString("status")));
                container.getAuditions().put(candidate.getAuditionId(), candidate);
            }
        }
    }

    private static void loadUsers(Connection conn, DataContainer container) throws SQLException {
        String sql = "SELECT user_id, name, username, password_hash, role, linked_member_id FROM users";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                try {
                    User user = new User(
                            rs.getString("user_id"),
                            rs.getString("name"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            Role.valueOf(rs.getString("role")),
                            rs.getString("linked_member_id")
                    );
                    container.getUsers().put(user.getUserId(), user);
                } catch (IllegalArgumentException e) {
                    System.err.println(">> [DataManager] Skipped invalid user row: " + e.getMessage());
                }
            }
        }
    }

    private static void seedDefaultUsers(DataContainer container) {
        String defaultHash = PasswordUtil.hashPassword("pass123");
        User[] defaults = new User[]{
                new User("USR-01", "Gauri Khan", "producer", defaultHash, Role.PRODUCER, null),
                new User("USR-02", "Atlee Kumar", "director", defaultHash, Role.DIRECTOR, "CRW-01"),
                new User("USR-03", "Vikram Malhotra", "equipmgr", defaultHash, Role.EQUIPMENT_MANAGER, null),
                new User("USR-04", "Mukesh Chhabra", "castingmgr", defaultHash, Role.CASTING_MANAGER, null),
                new User("USR-05", "Rohan Sippy", "crewmgr", defaultHash, Role.CREW_MANAGER, null),
                new User("USR-06", "G. K. Vishnu", "crew", defaultHash, Role.CREW_MEMBER, "CRW-02"),
                new User("USR-07", "Shah Rukh Khan", "actor", defaultHash, Role.ACTOR, "ACT-01")
        };
        for (User u : defaults) {
            container.getUsers().put(u.getUserId(), u);
        }
    }

    private static String resolveRoleType(CrewMember member) {
        if (member instanceof Director) return "DIRECTOR";
        if (member instanceof Cinematographer) return "CINEMATOGRAPHER";
        if (member instanceof Editor) return "EDITOR";
        if (member instanceof SoundEngineer) return "SOUND_ENGINEER";
        if (member instanceof ProductionAssistant) return "PRODUCTION_ASSISTANT";
        return "PRODUCTION_ASSISTANT";
    }

    private static String resolveSpecialty(CrewMember member) {
        if (member instanceof Director) return ((Director) member).getArtisticVision();
        if (member instanceof Cinematographer) return ((Cinematographer) member).getCameraPreference();
        if (member instanceof Editor) return ((Editor) member).getEditingSoftware();
        if (member instanceof SoundEngineer) return ((SoundEngineer) member).getAudioSystem();
        if (member instanceof ProductionAssistant) return ((ProductionAssistant) member).getAssignedArea();
        return "General Operations";
    }

    private static CrewMember buildCrewMember(String roleType, String id, String name, String contact,
                                              double compensation, int experienceYears, String specialty) {
        if ("DIRECTOR".equalsIgnoreCase(roleType)) {
            return new Director(id, name, contact, compensation, experienceYears, specialty);
        }
        if ("CINEMATOGRAPHER".equalsIgnoreCase(roleType)) {
            return new Cinematographer(id, name, contact, compensation, experienceYears, specialty);
        }
        if ("EDITOR".equalsIgnoreCase(roleType)) {
            return new Editor(id, name, contact, compensation, experienceYears, specialty);
        }
        if ("SOUND_ENGINEER".equalsIgnoreCase(roleType)) {
            return new SoundEngineer(id, name, contact, compensation, experienceYears, specialty);
        }
        return new ProductionAssistant(id, name, contact, compensation, experienceYears, specialty);
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    private static boolean saveBackupSerialized(DataContainer container) {
        File file = new File(BACKUP_FILE);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(container);
            System.out.println(">> [DataManager] Backup data saved to " + BACKUP_FILE);
            return true;
        } catch (IOException e) {
            System.err.println(">> [DataManager] Error saving backup file: " + e.getMessage());
            return false;
        }
    }

    private static DataContainer loadBackupSerialized() {
        File file = new File(BACKUP_FILE);
        if (!file.exists()) {
            System.out.println(">> [DataManager] Initializing fresh sample production data...");
            DataContainer seed = createSampleData();
            saveBackupSerialized(seed);
            return seed;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            DataContainer loaded = (DataContainer) ois.readObject();
            if (loaded.getUsers().isEmpty()) {
                seedDefaultUsers(loaded);
                saveBackupSerialized(loaded);
            }
            System.out.println(">> [DataManager] Loaded backup data from " + BACKUP_FILE);
            return loaded;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println(">> [DataManager] Backup file incompatible or unreadable (" + e.getMessage() + "). Re-seeding sample data...");
            DataContainer seed = createSampleData();
            saveBackupSerialized(seed);
            return seed;
        }
    }

    private static DataContainer createSampleData() {
        DataContainer container = new DataContainer();

        try {
            // 1. Production Projects (2 productions for cross-production financial comparison)
            Production movie1 = new Production(
                    "PRD-101",
                    "Jawan 2: Return of Rathore",
                    "Action Thriller",
                    "High-octane patriotic espionage thriller following Vikram Rathore and his special task unit unmasking an international syndicate.",
                    2500000000.0,
                    LocalDate.of(2026, 12, 1),
                    LocalDate.of(2027, 8, 30),
                    ProductionStatus.IN_PRODUCTION
            );
            Production movie2 = new Production(
                    "PRD-102",
                    "Kalki 2: Dawn of Kali",
                    "Sci-Fi Epic",
                    "Mythological sci-fi sequel set in Kashi and the Complex.",
                    100000000.0,
                    LocalDate.of(2026, 11, 1),
                    LocalDate.of(2027, 5, 20),
                    ProductionStatus.PRE_PRODUCTION
            );
            container.getProductions().put(movie1.getProductionId(), movie1);
            container.getProductions().put(movie2.getProductionId(), movie2);

            // 2. Cast Members
            Actor actor1 = new Actor("ACT-01", "Shah Rukh Khan", "srk@redchillies.com", 1000000000.0, "Vikram Rathore / Azad", "PRD-101");
            Actor actor2 = new Actor("ACT-02", "Deepika Padukone", "deepika@kaaproductions.com", 250000000.0, "Aishwarya Rathore", "PRD-101");
            Actor actor3 = new Actor("ACT-03", "Vijay Sethupathi", "vjs@tamilcinema.in", 200000000.0, "Kalee Gaikwad", "PRD-101");
            Actor actor4 = new Actor("ACT-04", "Nayanthara", "nayanthara@rowdypictures.com", 150000000.0, "Narmada Rai", "PRD-101");

            container.getActors().put(actor1.getMemberId(), actor1);
            container.getActors().put(actor2.getMemberId(), actor2);
            container.getActors().put(actor3.getMemberId(), actor3);
            container.getActors().put(actor4.getMemberId(), actor4);

            // 3. Crew Members
            Director director = new Director("CRW-01", "Atlee Kumar", "atlee@aforapple.in", 500000000.0, 12, "Mass-action emotional spectacle with stylized slo-mo hero elevations");
            Cinematographer dp = new Cinematographer("CRW-02", "G. K. Vishnu", "vishnu@dop.in", 40000000.0, 14, "ARRI Alexa Mini LF - Master Anamorphic Primes");
            Editor editor = new Editor("CRW-03", "Ruben", "ruben@editbay.in", 25000000.0, 15, "Avid Media Composer & DaVinci Resolve");
            SoundEngineer sound = new SoundEngineer("CRW-04", "Resul Pookutty", "resul@soundcraft.in", 30000000.0, 26, "Dolby Atmos 128-Channel Immersive Console");
            ProductionAssistant pa = new ProductionAssistant("CRW-05", "Aman Sharma", "aman@redchillies.com", 1500000.0, 5, "Film City Stage 5 & Bandra Outdoor Basecamp");

            movie1.setDirectorId(director.getMemberId());

            container.getCrewMembers().put(director.getMemberId(), director);
            container.getCrewMembers().put(dp.getMemberId(), dp);
            container.getCrewMembers().put(editor.getMemberId(), editor);
            container.getCrewMembers().put(sound.getMemberId(), sound);
            container.getCrewMembers().put(pa.getMemberId(), pa);

            // 4. Locations
            Location loc1 = new Location("LOC-01", "Film City Soundstage 5", "Goregaon East, Mumbai, Maharashtra", 350000.0);
            Location loc2 = new Location("LOC-02", "Amer Fort & Maota Lake", "Jaipur, Rajasthan", 750000.0);
            Location loc3 = new Location("LOC-03", "Ramoji Film City - Central Prison Set", "Hayathnagar, Hyderabad, Telangana", 500000.0);

            container.getLocations().put(loc1.getLocationId(), loc1);
            container.getLocations().put(loc2.getLocationId(), loc2);
            container.getLocations().put(loc3.getLocationId(), loc3);

            // 5. Equipment (including maintenance schedule & one item under maintenance)
            Equipment eq1 = new Equipment("EQ-01", "ARRI Alexa Mini LF Cinema Camera", "Camera", 95000.0);
            eq1.setNextMaintenanceDueDate(LocalDate.now().plusDays(5));
            Equipment eq2 = new Equipment("EQ-02", "RED V-Raptor 8K Camera Rig", "Camera", 75000.0);
            eq2.setNextMaintenanceDueDate(LocalDate.now().plusDays(30));
            Equipment eq3 = new Equipment("EQ-03", "SuperTechno 50 Telescopic Crane", "Grip", 60000.0);
            eq3.setCondition(EquipmentCondition.UNDER_MAINTENANCE);
            eq3.setNextMaintenanceDueDate(LocalDate.now().plusDays(2));
            Equipment eq4 = new Equipment("EQ-04", "ARRI SkyPanel S360-C LED Arrays", "Lighting", 40000.0);
            eq4.setNextMaintenanceDueDate(LocalDate.now().plusDays(14));
            Equipment eq5 = new Equipment("EQ-05", "Sennheiser MKH 416 & Sound Devices 888", "Audio", 25000.0);
            eq5.setNextMaintenanceDueDate(LocalDate.now().plusDays(45));

            container.getEquipment().put(eq1.getEquipmentId(), eq1);
            container.getEquipment().put(eq2.getEquipmentId(), eq2);
            container.getEquipment().put(eq3.getEquipmentId(), eq3);
            container.getEquipment().put(eq4.getEquipmentId(), eq4);
            container.getEquipment().put(eq5.getEquipmentId(), eq5);

            // 6. Maintenance Records
            container.getMaintenanceRecords().add(new MaintenanceRecord(
                    "MNT-01", "EQ-03", LocalDate.now().minusDays(2), 45000.0,
                    "Hydraulic arm pressure valve replacement and safety calibration"));
            container.getMaintenanceRecords().add(new MaintenanceRecord(
                    "MNT-02", "EQ-01", LocalDate.now().minusDays(25), 18500.0,
                    "Sensor cleaning and PL-mount alignment check"));

            // 7. Scenes (with priorities & deadlines, including one delayed scene for demo)
            Scene sc1 = new Scene("SCN-01", "Mumbai Metro Train Rescue", "PRD-101",
                    LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), LocalTime.of(13, 0),
                    "LOC-01", PriorityLevel.HIGH, LocalDate.of(2026, 12, 10));
            sc1.addEquipment("EQ-01");
            sc1.addEquipment("EQ-04");
            sc1.addEquipment("EQ-05");

            Scene sc2 = new Scene("SCN-02", "Amer Fort Desert Highway Ambush", "PRD-101",
                    LocalDate.of(2026, 12, 10), LocalTime.of(14, 0), LocalTime.of(18, 0),
                    "LOC-02", PriorityLevel.MEDIUM, LocalDate.of(2026, 12, 12));
            sc2.addEquipment("EQ-02");

            Scene sc3 = new Scene("SCN-03", "Central Prison Infiltration & Escape", "PRD-101",
                    LocalDate.of(2026, 12, 15), LocalTime.of(10, 0), LocalTime.of(16, 0),
                    "LOC-03", PriorityLevel.HIGH, LocalDate.of(2026, 12, 15));
            sc3.addEquipment("EQ-01");
            sc3.addEquipment("EQ-04");

            Scene sc4 = new Scene("SCN-04", "Opening Title Stunt Pre-Shoot", "PRD-101",
                    LocalDate.now().minusDays(3), LocalTime.of(8, 0), LocalTime.of(11, 0),
                    "LOC-01", PriorityLevel.HIGH, LocalDate.now().minusDays(2));
            sc4.addEquipment("EQ-02");

            container.getScenes().put(sc1.getSceneId(), sc1);
            container.getScenes().put(sc2.getSceneId(), sc2);
            container.getScenes().put(sc3.getSceneId(), sc3);
            container.getScenes().put(sc4.getSceneId(), sc4);

            // 8. Expenses (PRD-102 intentionally > 80% utilization to demonstrate 80% warning)
            container.getExpenses().add(new Expense("EXP-01", "PRD-101", "ASI Heritage Clearances", "Amer Fort & Rajasthan highway permissions", 4500000.0, LocalDate.of(2026, 11, 20)));
            container.getExpenses().add(new Expense("EXP-02", "PRD-101", "Set Construction", "Full-scale replica of Mumbai metro train coach & elevated track", 38500000.0, LocalDate.of(2026, 11, 25)));
            container.getExpenses().add(new Expense("EXP-03", "PRD-101", "Stunt & Pyrotechnics", "Action vehicle rigs, breakaway glass, and controlled squibs", 18000000.0, LocalDate.of(2026, 11, 28)));
            container.getExpenses().add(new Expense("EXP-04", "PRD-102", "VFX Pre-Visualization", "CGI world-building and motion capture tests", 62000000.0, LocalDate.of(2026, 11, 18)));
            container.getExpenses().add(new Expense("EXP-05", "PRD-102", "Costume & Props", "Futuristic armor prototypes and weaponry", 24000000.0, LocalDate.of(2026, 11, 29)));

            // 9. Crew Tasks (including one overdue task)
            CrewTask t1 = new CrewTask("TSK-01", "Finalize Metro Lighting Rig", "Test LED flicker-free sync at 120fps",
                    "CRW-02", "PRD-101", PriorityLevel.HIGH, LocalDate.now().plusDays(2));
            t1.setStatus(TaskStatus.IN_PROGRESS);
            CrewTask t2 = new CrewTask("TSK-02", "Deliver Rough Assembly Cut", "Assemble teaser footage for studio review",
                    "CRW-03", "PRD-101", PriorityLevel.HIGH, LocalDate.now().minusDays(2));
            CrewTask t3 = new CrewTask("TSK-03", "Book Catering & Basecamp Vans", "Arrange 120-person unit meals for Jaipur schedule",
                    "CRW-05", "PRD-101", PriorityLevel.MEDIUM, LocalDate.now().plusDays(4));

            container.getCrewTasks().put(t1.getTaskId(), t1);
            container.getCrewTasks().put(t2.getTaskId(), t2);
            container.getCrewTasks().put(t3.getTaskId(), t3);

            // 10. Audition Candidates
            AuditionCandidate a1 = new AuditionCandidate("AUD-01", "Raghav Juyal", "raghav@talent.in", "PRD-101", "Task Force Hacker");
            a1.setAuditionScore(9.1);
            a1.setFeedback("Strong comic timing and sharp screen presence.");
            a1.setStatus(AuditionStatus.SHORTLISTED);

            AuditionCandidate a2 = new AuditionCandidate("AUD-02", "Sanya Malhotra", "sanya@casting.in", "PRD-101", "Intelligence Analyst");
            a2.setAuditionScore(9.5);
            a2.setFeedback("Exceptional dramatic range and action readiness.");
            a2.setStatus(AuditionStatus.SHORTLISTED);

            AuditionCandidate a3 = new AuditionCandidate("AUD-03", "Kabir Mehra", "kabir@actors.in", "PRD-102", "Rebel Commander");
            a3.setAuditionScore(7.2);
            a3.setFeedback("Good voice projection; needs stunt rehearsal.");
            a3.setStatus(AuditionStatus.REGISTERED);

            container.getAuditions().put(a1.getAuditionId(), a1);
            container.getAuditions().put(a2.getAuditionId(), a2);
            container.getAuditions().put(a3.getAuditionId(), a3);

            // 11. Pre-Seeded Role-Based User Accounts (Password: pass123)
            seedDefaultUsers(container);

        } catch (InvalidBudgetException e) {
            System.err.println("Sample data creation failed: " + e.getMessage());
        }

        return container;
    }
}
