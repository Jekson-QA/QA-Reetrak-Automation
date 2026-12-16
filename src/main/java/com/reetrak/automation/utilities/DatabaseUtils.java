package com.reetrak.automation.utilities;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class DatabaseUtils {

    private static final String BATCH_REQUEST_TABLE = "batchrequest";
    private static final String BATCH_REQUEST_ID_COLUMN = "id";
    private static final String BATCH_REQUEST_MODE_COLUMN = "mode";
    private static final int ONLINE_MODE_VALUE = 0;
    private static final String EXECUTION_PROCEDURE = "BatchExecutionSOP";

    private DatabaseUtils() {
    }

    // public static void updateMode(int batchId) {
    // String sql = "UPDATE " + BATCH_REQUEST_TABLE
    // + " SET " + BATCH_REQUEST_MODE_COLUMN + " = ?"
    // + " WHERE " + BATCH_REQUEST_ID_COLUMN + " = ?";

    // try (Connection connection = openConnection();
    // PreparedStatement statement = connection.prepareStatement(sql)) {
    // statement.setInt(1, ONLINE_MODE_VALUE);
    // statement.setInt(2, batchId);
    // int updatedRows = statement.executeUpdate();
    // if (updatedRows == 0) {
    // throw new IllegalStateException("No " + BATCH_REQUEST_TABLE + " row updated
    // for batch id: " + batchId);
    // }
    // } catch (SQLException exception) {
    // throw new IllegalStateException("Unable to update batch mode for batch id: "
    // + batchId, exception);
    // }
    // }
    public static void updateMode(int batchId) {
        String updateBatchRequest = "UPDATE batchrequest SET mode=0 WHERE id = ?";
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try (
                    PreparedStatement updateStmt = connection.prepareStatement(updateBatchRequest);) {
                updateStmt.setInt(1, batchId);
                updateStmt.executeUpdate();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to close batch with id: " + batchId, e);
        }
    }

    public static int getBatchId(String batchName) {
        String sql = "SELECT id FROM batchrequest WHERE batchName = ? ORDER BY id DESC";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, batchName.trim());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
            throw new IllegalStateException(
                    "No batchrequest row found for batch name: " + batchName);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to get batch id for batch name: " + batchName, e);
        }
    }

    public static int getFinalStatus(int batchId) {
        String sql = "SELECT finalStatus FROM batchrequest WHERE id = ?";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, batchId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("finalStatus");
                }
            }
            throw new IllegalStateException("No batchrequest row found for batch id: " + batchId);
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to get finalStatus for batch id: " + batchId, e);
        }
    }

    public static int getIsActive(int batchId) {
        String sql = "SELECT isactive FROM batchrequest WHERE id = ?";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, batchId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("isactive");
                }
            }
            throw new IllegalStateException("No batchrequest row found for batch id: " + batchId);
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to get isactive for batch id: " + batchId, e);
        }
    }

    public static boolean isLineSelectionWithReopenBatchEnabled() {
        return isCommonSettingEnabled("LINE_SELECTION_WITH_REOPEN_BATCH", false);
    }

    /**
     * Checks common_setting for ISHIERARCHY (1 = enabled, 0 = disabled).
     */
    public static boolean isHierarchyEnabled() {
        return isCommonSettingEnabled("ISHIERARCHY", true);
    }

    private static boolean isCommonSettingEnabled(String fieldName, boolean defaultValue) {
        String sql = "SELECT field_value FROM common_setting WHERE field_name = ?";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fieldName);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    String val = rs.getString("field_value");
                    if (val != null) {
                        val = val.trim();
                        if ("true".equalsIgnoreCase(val) || "1".equals(val) || "yes".equalsIgnoreCase(val)) {
                            return true;
                        }
                        if ("false".equalsIgnoreCase(val) || "0".equals(val) || "no".equalsIgnoreCase(val)) {
                            return false;
                        }
                    }
                }
            }
            return defaultValue;
        } catch (SQLException e) {
            System.err.println(
                    "Warning: Unable to get " + fieldName + " setting from database. Defaulting to "
                            + defaultValue + ". Error: " + e.getMessage());
            return defaultValue;
        }
    }

    public static void closeBatch(int batchId) {
        updateFinalStatusAndClearLineManager(batchId, 7);
    }

    public static void temporaryCloseBatch(int batchId) {
        int currentStatus = getFinalStatus(batchId);
        if (currentStatus != 0) {
            System.out.println(" >>>>> Batch is not in running mode.");
            return;
        }
        updateFinalStatusAndClearLineManager(batchId, 2);
    }

    public static void temporaryCloseBatchByName(String batchName) {
        int batchId = getBatchId(batchName);
        temporaryCloseBatch(batchId);
    }

    private static void updateFinalStatusAndClearLineManager(int batchId, int finalStatus) {
        String updateBatchRequest = "UPDATE batchrequest SET finalStatus = ? WHERE id = ?";
        String deleteLineBatchManager = "DELETE FROM line_batch_manager WHERE batchid = ?";
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            try (
                    PreparedStatement updateStmt = connection.prepareStatement(updateBatchRequest);
                    PreparedStatement deleteStmt = connection.prepareStatement(deleteLineBatchManager)) {
                updateStmt.setInt(1, finalStatus);
                updateStmt.setInt(2, batchId);
                updateStmt.executeUpdate();
                deleteStmt.setInt(1, batchId);
                deleteStmt.executeUpdate();
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to update batch finalStatus to " + finalStatus + " for id: " + batchId, e);
        }
    }

    public static int executeBatchByName(String batchName) {
        int batchId = getBatchId(batchName);
        int currentStatus = getFinalStatus(batchId);
        if (currentStatus != 0) {
            System.out.println("Batch is not in running mode");
            return batchId;
        }
        executeBatchExecutionProcedure(batchId);
        return batchId;
    }

    public static void executeBatchExecutionProcedure(int batchId) {
        String dbType = ConfigReader.get("database.type", "mysql").toLowerCase();
        String dbName = ConfigReader.get("database.name", "");

        String scriptPath;
        if ("mssql".equals(dbType) || "sqlserver".equals(dbType)) {
            scriptPath = "scripts/stored-procedures/batch_execution_mssql.sql";
        } else {
            scriptPath = "scripts/stored-procedures/batch_execution_mysql.sql";
        }

        String sql = null;
        try {
            sql = readScriptFromClasspath(scriptPath);
        } catch (Exception e) {
            System.err.println("Could not load script " + scriptPath
                    + ", falling back to stored procedure call. Error: " + e.getMessage());
        }

        if (sql != null && !sql.trim().isEmpty()) {
            String resolvedSql = sql
                    .replace("${databaseName}", dbName)
                    .replace("${batchId}", String.valueOf(batchId));

            try (Connection connection = openConnection();
                    java.sql.Statement statement = connection.createStatement()) {
                boolean hasResults = statement.execute(resolvedSql);
                while (hasResults || statement.getUpdateCount() != -1) {
                    hasResults = statement.getMoreResults();
                }
            } catch (SQLException exception) {
                throw new IllegalStateException("Unable to execute SQL script " + scriptPath
                        + " for batch id: " + batchId, exception);
            }
        } else {
            try (Connection connection = openConnection();
                    CallableStatement statement = connection.prepareCall("{call " + EXECUTION_PROCEDURE + "(?)}")) {
                statement.setInt(1, batchId);
                statement.execute();
            } catch (SQLException exception) {
                throw new IllegalStateException("Unable to execute " + EXECUTION_PROCEDURE
                        + " for batch id: " + batchId, exception);
            }
        }
    }

    private static String readScriptFromClasspath(String resourcePath) {
        try (InputStream inputStream = DatabaseUtils.class.getClassLoader()
                .getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalStateException("SQL script file not found on classpath: " + resourcePath);
            }
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            return new String(outputStream.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to read SQL script file from classpath: " + resourcePath, ex);
        }
    }

    private static Connection openConnection() throws SQLException {
        loadDriverIfConfigured();
        return DriverManager.getConnection(buildJdbcUrl(),
                ConfigReader.getRequired("database.username"),
                ConfigReader.get("database.password", ""));
    }

    private static String buildJdbcUrl() {
        String configuredUrl = ConfigReader.get("database.url", "");
        if (!configuredUrl.isBlank()) {
            return configuredUrl;
        }

        String type = ConfigReader.getRequired("database.type").toLowerCase();
        String host = ConfigReader.getRequired("database.ip");
        String database = ConfigReader.getRequired("database.name");

        if ("mysql".equals(type)) {
            String port = ConfigReader.getRequired("database.port");
            return "jdbc:mysql://" + host + ":" + port + "/" + database + "?allowMultiQueries=true";
        }
        if ("mssql".equals(type) || "sqlserver".equals(type)) {
            String port = ConfigReader.get("database.port", "");
            String instance = ConfigReader.get("database.instance", "");
            if (instance.isBlank()) {
                instance = ConfigReader.get("database.instanceName", "");
            }

            if (port.isBlank() && instance.isBlank()) {
                throw new IllegalStateException(
                        "Either database.port or database.instance must be configured for mssql");
            }

            StringBuilder urlBuilder = new StringBuilder("jdbc:sqlserver://").append(host);
            if (!instance.isBlank()) {
                urlBuilder.append("\\").append(instance);
            }
            if (!port.isBlank()) {
                urlBuilder.append(":").append(port);
            }
            urlBuilder.append(";databaseName=").append(database);
            urlBuilder.append(";encrypt=false;trustServerCertificate=true");
            return urlBuilder.toString();
        }

        throw new IllegalStateException("Unsupported database.type: " + type);
    }

    private static void loadDriverIfConfigured() {
        String driverClass = ConfigReader.get("database.driver-class", "");
        if (driverClass.isBlank()) {
            String type = ConfigReader.get("database.type", "").toLowerCase();
            if ("mysql".equals(type)) {
                driverClass = "com.mysql.cj.jdbc.Driver";
            } else if ("mssql".equals(type) || "sqlserver".equals(type)) {
                driverClass = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            }
        }

        if (driverClass.isBlank()) {
            return;
        }

        try {
            Class.forName(driverClass);
        } catch (ClassNotFoundException exception) {
            throw new IllegalStateException("Database JDBC driver is not available: " + driverClass, exception);
        }
    }

    public static boolean checkProductExists(String productCode) {
        String sql = "SELECT COUNT(*) FROM product WHERE code = ?";
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, productCode.trim());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to check product existence for: " + productCode, e);
        }
        return false;
    }

    public static java.util.Map<String, Object> getProductDetails(String productCode) {
        String sql = "SELECT id, companyPrefixID, gtin1, gtin2, gtin3, gtin4, gtin5, gtin6 FROM product WHERE code = ?";
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, productCode.trim());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    java.util.Map<String, Object> details = new java.util.HashMap<>();
                    details.put("id", rs.getLong("id"));
                    details.put("companyPrefixID", rs.getObject("companyPrefixID"));
                    details.put("gtin1", rs.getString("gtin1"));
                    details.put("gtin2", rs.getString("gtin2"));
                    details.put("gtin3", rs.getString("gtin3"));
                    details.put("gtin4", rs.getString("gtin4"));
                    details.put("gtin5", rs.getString("gtin5"));
                    details.put("gtin6", rs.getString("gtin6"));
                    return details;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to get product details for: " + productCode, e);
        }
        return null;
    }

    public static java.util.Map<String, Object> getCompanyPrefixDetails(String name) {
        String sql = "SELECT cp.id, pcm.type AS targetType, cp.pcmType "
                + "FROM companyprefix cp "
                + "LEFT JOIN productcompanymapping pcm ON cp.pcmType = pcm.id "
                + "WHERE cp.name = ?";
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    java.util.Map<String, Object> details = new java.util.HashMap<>();
                    details.put("id", rs.getLong("id"));
                    Object typeObj = rs.getObject("targetType");
                    int typeVal = (typeObj != null) ? rs.getInt("targetType") : rs.getInt("pcmType");
                    details.put("pcmType", typeVal);
                    details.put("type", typeVal);
                    return details;
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to get company prefix details for: " + name, e);
        }
        return null;
    }

    public static void updateProductCompanyPrefix(String productCode, long targetCompanyPrefixId) {
        String sql = "UPDATE product SET companyPrefixID = ? WHERE code = ?";
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, targetCompanyPrefixId);
            statement.setString(2, productCode.trim());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update companyPrefixID for product code: " + productCode, e);
        }
    }

    public static void updateExtLevelCodesType(int level, long productId, String gtin, int type) {
        String tableName = "ext_level" + level + "tp_codes";
        String sql = "UPDATE " + tableName + " SET type = ? WHERE productid = ? AND gtin = ?";
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, type);
            statement.setLong(2, productId);
            statement.setString(3, gtin);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update " + tableName + " for productid: " + productId, e);
        }
    }

    public static int getExtLevelCodesCount(int level, long productId, String gtin) {
        String tableName = "ext_level" + level + "tp_codes";
        String sql = "SELECT COUNT(*) FROM " + tableName + " WHERE productid = ? AND gtin = ?";
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setLong(1, productId);
            statement.setString(2, gtin.trim());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to get code count for " + tableName + " and productid: " + productId, e);
        }
        return 0;
    }

    public static void updateEpcisEventConfiguration() {
        String[] queries = {
                "UPDATE epcis_event SET status=0,specimen=0,isactive=1 WHERE id=25",
                "UPDATE epcis_event SET status=0,specimen=1,isactive=1 WHERE id=26",
                "UPDATE epcis_event SET status=1,specimen=1,isactive=1 WHERE id=27",
                "UPDATE epcis_event SET status=1,specimen=2,isactive=0 WHERE id=28",
                "UPDATE epcis_event SET status=2,specimen=0,isactive=1 WHERE id=29",
                "UPDATE epcis_event SET status=-1,specimen=-1,isactive=0 WHERE id=30",
                "UPDATE epcis_event SET status=1,specimen=0,isactive=1 WHERE id=31",
                "UPDATE epcis_event SET status=1,specimen=0,isactive=1 WHERE id=32",
                "UPDATE epcis_event SET status=-1,specimen=-1,isactive=0 WHERE id=33",
                "UPDATE epcis_event SET status=-1,specimen=-1,isactive=1 WHERE id=34"
        };
        try (Connection conn = openConnection();
                java.sql.Statement stmt = conn.createStatement()) {
            for (String sql : queries) {
                stmt.addBatch(sql);
            }
            stmt.executeBatch();
            System.out.println("epcis_event configuration updated successfully in database.");
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update epcis_event table in database", e);
        }
    }

    public static String getFilePathFromBusinessRuleDetails(String companyPrefixName) {
        String pcmSql = "SELECT pcmType FROM companyprefix WHERE name LIKE ? OR name = ?";
        String filePathSql = "SELECT filepath FROM businessruledetails WHERE id = ?";
        try (Connection conn = openConnection()) {
            int pcmType = 2;
            try (PreparedStatement stmt = conn.prepareStatement(pcmSql)) {
                String searchName = (companyPrefixName != null && !companyPrefixName.isBlank())
                        ? companyPrefixName.trim()
                        : "TRACELINK 14";
                stmt.setString(1, "%" + searchName + "%");
                stmt.setString(2, searchName);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        int typeVal = rs.getInt("pcmType");
                        if (typeVal > 0) {
                            pcmType = typeVal;
                        }
                    }
                }
            } catch (SQLException e) {
                System.out.println("pcmType lookup warning: " + e.getMessage());
            }

            try (PreparedStatement stmt = conn.prepareStatement(filePathSql)) {
                stmt.setInt(1, pcmType);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String filePath = rs.getString("filepath");
                        System.out
                                .println("Retrieved businessruledetails filepath for id=" + pcmType + ": " + filePath);
                        return filePath;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to query businessruledetails filepath: " + e.getMessage());
        }
        return null;
    }

    /**
     * Checks that the given batch is associated with a "Serialization with Aggregation"
     * product (packagingtype = 1). Returns null when valid, or a descriptive validation
     * message otherwise.
     */
    public static String validateSerializationWithAggregationBatch(String batchName) {
        int batchId = getBatchId(batchName);
        int packagingType = getBatchPackagingType(batchId);
        if (packagingType != 1) {
            return "Validation Error: Repacking is only allowed for 'Serialization with Aggregation' products "
                    + "(packagingtype = 1). Batch '" + batchName + "' (batchId=" + batchId
                    + ") is associated with a '" + describePackagingType(packagingType)
                    + "' product (packagingtype = " + packagingType + "). Repacking operation aborted.";
        }
        return null;
    }

    /**
     * Resolves a valid parent code for Repacking (De-Aggregation / Re-Aggregation) from the
     * database using the batch name and level input from Excel, mapping SSCC vs Non-SSCC
     * tables from batchlevel.
     */
    public static String getRepackingParentCode(String batchName, String levelInput) {
        String validationError = validateSerializationWithAggregationBatch(batchName);
        if (validationError != null) {
            System.out.println(validationError);
            throw new IllegalStateException(validationError);
        }

        int batchId = getBatchId(batchName);
        int levelNumber = resolveNumericBatchLevel(levelInput);
        int isSscc = getBatchLevelSsccFlag(batchId, levelNumber);
        String tableName = resolveBatchLevelTable(levelNumber, isSscc);

        String dbType = ConfigReader.get("database.type", "mysql").toLowerCase();
        boolean isMssql = "mssql".equals(dbType) || "sqlserver".equals(dbType);
        String levelFilter = "ssccdetail".equalsIgnoreCase(tableName) ? " AND level = ?" : "";
        String sql = (isMssql ? "SELECT TOP 1 code FROM " : "SELECT code FROM ")
                + tableName
                + " WHERE batchid = ? AND status = 1 AND isSpecimen = 0" + levelFilter
                + " ORDER BY id ASC"
                + (isMssql ? "" : " LIMIT 1");

        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, batchId);
            if (!levelFilter.isEmpty()) {
                statement.setInt(2, levelNumber);
            }
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    String code = rs.getString("code");
                    System.out.println("Resolved Repacking parent code from " + tableName
                            + " (batch=" + batchName + ", batchId=" + batchId
                            + ", level=" + levelNumber + ", SSCC=" + isSscc + "): " + code);
                    return code;
                }
            }
            throw new IllegalStateException("No executed parent code found in table '" + tableName
                    + "' for batchName=" + batchName + " (batchId=" + batchId + ", level=" + levelNumber + ")");
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to fetch Repacking parent code from table '"
                    + tableName + "' for batchName=" + batchName, e);
        }
    }

    private static int resolveNumericBatchLevel(String levelInput) {
        if (levelInput == null || levelInput.isBlank()) {
            throw new IllegalArgumentException("Batch Level must not be blank.");
        }
        String normalized = levelInput.trim().toLowerCase();
        if (normalized.matches("\\d+")) {
            return Integer.parseInt(normalized);
        }
        if (normalized.contains("primary") || normalized.contains("level 1") || normalized.contains("1st")) {
            return 1;
        }
        if (normalized.contains("secondary") || normalized.contains("level 2") || normalized.contains("2nd")) {
            return 2;
        }
        if (normalized.contains("tertiary") || normalized.contains("level 3") || normalized.contains("3rd")) {
            return 3;
        }
        if (normalized.contains("fourth") || normalized.contains("level 4") || normalized.contains("4th")) {
            return 4;
        }
        if (normalized.contains("fifth") || normalized.contains("level 5") || normalized.contains("5th")) {
            return 5;
        }
        if (normalized.contains("pallet") || normalized.contains("level 6") || normalized.contains("6th")) {
            return 6;
        }
        Integer dbLevelId = findLevelIdByName(levelInput.trim());
        if (dbLevelId != null) {
            return dbLevelId;
        }
        throw new IllegalArgumentException("Unsupported Batch Level value: " + levelInput);
    }

    private static int getBatchPackagingType(int batchId) {
        String sql = "SELECT p.packagingtype FROM batchrequest br "
                + "INNER JOIN product p ON p.id = br.productId WHERE br.id = ?";
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, batchId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("packagingtype");
                }
            }
            throw new IllegalStateException("No associated product found for batchId=" + batchId);
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to read packagingtype for batchId=" + batchId, e);
        }
    }

    private static String describePackagingType(int packagingType) {
        return switch (packagingType) {
            case 0 -> "Serialization";
            case 1 -> "Serialization with Aggregation";
            case 4 -> "Non Serialization";
            default -> "Unknown (" + packagingType + ")";
        };
    }

    private static int getBatchLevelSsccFlag(int batchId, int levelNumber) {
        return getBatchLevelIntColumn(batchId, levelNumber, "SSCC");
    }

    private static int getBatchLevelInterval(int batchId, int levelNumber) {
        return getBatchLevelIntColumn(batchId, levelNumber, "inter_val");
    }

    private static int getBatchLevelIntColumn(int batchId, int levelNumber, String columnName) {
        String sql = "SELECT " + columnName + " FROM batchlevel WHERE batchId = ? AND level = ?";
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, batchId);
            statement.setInt(2, levelNumber);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(columnName);
                }
            }
            throw new IllegalStateException("No batchlevel row found for batchId=" + batchId
                    + " and level=" + levelNumber);
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to read " + columnName + " from batchlevel for batchId="
                    + batchId + " and level=" + levelNumber, e);
        }
    }

    /**
     * Finds a parent code for the given batch whose {@code qty} column already equals or exceeds
     * pack-size ({@code inter_val}), used to verify Re-Aggregation pack-size validation.
     */
    public static String getFullParentCodeForBatch(String batchName, String childLevelInput, String parentLevelInput) {
        String validationError = validateSerializationWithAggregationBatch(batchName);
        if (validationError != null) {
            System.out.println(validationError);
            throw new IllegalStateException(validationError);
        }

        int batchId = getBatchId(batchName);
        int childLevel = resolveNumericBatchLevel(childLevelInput);
        int parentLevel = resolveNumericBatchLevel(parentLevelInput);
        int parentSscc = getBatchLevelSsccFlag(batchId, parentLevel);
        int interval = resolvePackSizeInterval(batchId, childLevel, parentLevel);

        String parentTable = resolveBatchLevelTable(parentLevel, parentSscc);
        String dbType = ConfigReader.get("database.type", "mysql").toLowerCase();
        boolean isMssql = "mssql".equals(dbType) || "sqlserver".equals(dbType);
        boolean parentIsSscc = "ssccdetail".equalsIgnoreCase(parentTable);

        String sql = (isMssql ? "SELECT TOP 1 code FROM " : "SELECT code FROM ")
                + parentTable
                + " WHERE batchid = ? AND status = 1 AND isSpecimen = 0 AND qty >= ?"
                + (parentIsSscc ? " AND level = ?" : "")
                + " ORDER BY id ASC"
                + (isMssql ? "" : " LIMIT 1");

        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            int idx = 1;
            statement.setInt(idx++, batchId);
            statement.setInt(idx++, interval);
            if (parentIsSscc) {
                statement.setInt(idx, parentLevel);
            }

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    String code = rs.getString("code");
                    System.out.println("Resolved full parent code from " + parentTable
                            + " (batch=" + batchName + ", batchId=" + batchId
                            + ", parentLevel=" + parentLevel + ", qty >= " + interval + "): " + code);
                    return code;
                }
            }
            throw new IllegalStateException("No full parent code (qty >= " + interval + ") found in '"
                    + parentTable + "' for batchName=" + batchName + " (batchId=" + batchId + ")");
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to fetch full parent code for batchName=" + batchName, e);
        }
    }

    /**
     * Reads the {@code qty} column (Available Child count) for the specified parent code.
     */
    public static int getParentAvailableChildQty(String batchName, String parentLevelInput, String parentCode) {
        int batchId = getBatchId(batchName);
        int parentLevel = resolveNumericBatchLevel(parentLevelInput);
        int parentSscc = getBatchLevelSsccFlag(batchId, parentLevel);
        String parentTable = resolveBatchLevelTable(parentLevel, parentSscc);
        boolean parentIsSscc = "ssccdetail".equalsIgnoreCase(parentTable);

        String sql = "SELECT qty FROM " + parentTable
                + " WHERE batchid = ? AND code = ?"
                + (parentIsSscc ? " AND level = ?" : "");

        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, batchId);
            statement.setString(2, parentCode.trim());
            if (parentIsSscc) {
                statement.setInt(3, parentLevel);
            }
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("qty");
                }
            }
            throw new IllegalStateException("Parent code '" + parentCode + "' not found in '"
                    + parentTable + "' for batchName=" + batchName);
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to read qty for parent code '" + parentCode + "'", e);
        }
    }

    /**
     * Resolves the highest active level name from {@code batchlevel} + {@code leveldetail}
     * for De-Aggregation (e.g., Pallet for 1-2-3-6 or 1-2-3-4-5-6, Fifth for 2-3-4-5).
     */
    public static String getDefaultDeaggregationLevelName(String batchName) {
        java.util.List<BatchLevelInfo> levels = getOrderedActiveBatchLevels(batchName);
        if (levels.size() < 2) {
            throw new IllegalStateException("At least 2 active batch levels are required for Repacking on batch: "
                    + batchName);
        }
        BatchLevelInfo topLevel = levels.get(levels.size() - 1);
        System.out.println("Resolved dynamic De-Aggregation level for batch '" + batchName + "': "
                + topLevel.name() + " (level=" + topLevel.level() + ")");
        return topLevel.name();
    }

    /**
     * Resolves the immediate child level name (second-highest active level) from
     * {@code batchlevel} + {@code leveldetail} for Re-Aggregation.
     */
    public static String getDefaultReaggregationChildLevelName(String batchName) {
        java.util.List<BatchLevelInfo> levels = getOrderedActiveBatchLevels(batchName);
        if (levels.size() < 2) {
            throw new IllegalStateException("At least 2 active batch levels are required for Re-Aggregation on batch: "
                    + batchName);
        }
        BatchLevelInfo childLevel = levels.get(levels.size() - 2);
        System.out.println("Resolved dynamic Re-Aggregation child level for batch '" + batchName + "': "
                + childLevel.name() + " (level=" + childLevel.level() + ")");
        return childLevel.name();
    }

    /**
     * Resolves the top-most parent level name (highest active level) from
     * {@code batchlevel} + {@code leveldetail} for Re-Aggregation.
     */
    public static String getDefaultReaggregationParentLevelName(String batchName) {
        return getDefaultDeaggregationLevelName(batchName);
    }

    private static java.util.List<BatchLevelInfo> getOrderedActiveBatchLevels(String batchName) {
        int batchId = getBatchId(batchName);
        String sql = "SELECT bl.level, ld.name "
                + "FROM batchlevel bl "
                + "INNER JOIN leveldetail ld ON ld.id = bl.level "
                + "WHERE bl.batchId = ? AND ld.isActive = 1 "
                + "ORDER BY bl.level ASC";
        java.util.List<BatchLevelInfo> levels = new java.util.ArrayList<>();
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, batchId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    levels.add(new BatchLevelInfo(rs.getInt("level"), rs.getString("name").trim()));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to fetch ordered levels from batchlevel/leveldetail for batch="
                    + batchName + " (batchId=" + batchId + ")", e);
        }
        if (levels.isEmpty()) {
            throw new IllegalStateException("No active batchlevel rows found for batch="
                    + batchName + " (batchId=" + batchId + ")");
        }
        return levels;
    }

    private static Integer findLevelIdByName(String levelName) {
        String sql = "SELECT id FROM leveldetail WHERE LOWER(name) = LOWER(?) AND isActive = 1";
        try (Connection conn = openConnection();
                PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, levelName);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException ignored) {
            // Fall through to caller error handling
        }
        return null;
    }

    private record BatchLevelInfo(int level, String name) {
    }

    /**
     * Builds the expected Re-Aggregation pack-size validation message using DB qty,
     * selected child count, and batchlevel inter_val.
     */
    public static String buildPackSizeValidationMessage(String batchName, String childLevelInput,
            String parentLevelInput, String parentCode, int requestedChildCount) {
        int batchId = getBatchId(batchName);
        int childLevel = resolveNumericBatchLevel(childLevelInput);
        int parentLevel = resolveNumericBatchLevel(parentLevelInput);
        int availableChild = getParentAvailableChildQty(batchName, parentLevelInput, parentCode);
        int packSize = resolvePackSizeInterval(batchId, childLevel, parentLevel);
        return "Available Child : " + availableChild + ",\n"
                + "Request to assign child : " + requestedChildCount + ",\n"
                + "Pack size(Interval) : " + packSize + ",\n"
                + "Select child codes according request to assign child.";
    }

    private static int resolvePackSizeInterval(int batchId, int childLevel, int parentLevel) {
        int interval = getBatchLevelInterval(batchId, parentLevel);
        return (interval > 0) ? interval : getBatchLevelInterval(batchId, childLevel);
    }

    private static String resolveBatchLevelTable(int levelNumber, int isSscc) {
        return switch (levelNumber) {
            case 1 -> "primarycode";
            case 2 -> "secondary";
            case 3 -> (isSscc == 1) ? "ssccdetail" : "tertiary";
            case 4 -> (isSscc == 1) ? "ssccdetail" : "fourthcode";
            case 5 -> (isSscc == 1) ? "ssccdetail" : "fifthcode";
            case 6 -> "palletdetail";
            default -> throw new IllegalArgumentException("Unsupported numeric batch level: " + levelNumber);
        };
    }

}