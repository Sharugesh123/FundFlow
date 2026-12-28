package demo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

final class Database {
    static final String URL = System.getenv("DB_URL");
    static final boolean LOCAL = URL == null || URL.isBlank();

    static Connection open() throws SQLException {
        if (LOCAL) {
            return DriverManager.getConnection(
                "jdbc:h2:mem:bank;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        }
        return DriverManager.getConnection(URL, System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
    }

    static void init() throws Exception {
        Class.forName(LOCAL ? "org.h2.Driver" : "com.mysql.cj.jdbc.Driver");
        try (Connection c = open();
             InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            String schema = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String sql : schema.split(";")) {
                if (!sql.isBlank()) update(c, sql);
            }
            c.setAutoCommit(false);
            try {
                Seed.load(c);
                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            }
        }
    }

    static PreparedStatement bind(Connection c, String sql, Object... values) throws SQLException {
        PreparedStatement statement = c.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) statement.setObject(i + 1, values[i]);
        return statement;
    }

    static int update(Connection c, String sql, Object... values) throws SQLException {
        try (var st = bind(c, sql, values)) {
            return st.executeUpdate();
        }
    }

    static List<Map<String, Object>> rows(Connection c, String sql, Object... values) throws SQLException {
        try (var st = bind(c, sql, values); var rs = st.executeQuery()) {
            var result = new ArrayList<Map<String, Object>>();
            var meta = rs.getMetaData();
            while (rs.next()) {
                var row = new LinkedHashMap<String, Object>();
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    Object value = rs.getObject(i);
                    if (value instanceof java.util.Date || value instanceof java.time.temporal.TemporalAccessor)
                        value = value.toString();
                    row.put(meta.getColumnLabel(i).toLowerCase(Locale.ROOT), value);
                }
                result.add(row);
            }
            return result;
        }
    }
}
