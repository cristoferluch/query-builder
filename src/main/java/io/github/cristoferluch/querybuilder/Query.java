package io.github.cristoferluch.querybuilder;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class Query {
    private final String sql;
    private final List<Object> params;

    Query(String sql, List<Object> params) {
        this.sql = sql;
        this.params = List.copyOf(params);
    }

    public String getSql() {
        return this.sql;
    }

    public List<Object> getParams() {
        return this.params;
    }

    public void bindParams(PreparedStatement statement) throws SQLException {
        for (int i = 0; i < this.params.size(); i++) {
            final Object arg = this.params.get(i);
            final var index = i + 1;

            if (arg == null) {
                statement.setNull(index, java.sql.Types.NULL);
                continue;
            }
            if (arg instanceof String) {
                statement.setString(index, (String) arg);
                continue;
            }
            if (arg instanceof Integer) {
                statement.setInt(index, (Integer) arg);
                continue;
            }
            if (arg instanceof Long) {
                statement.setLong(index, (Long) arg);
                continue;
            }
            if (arg instanceof Double) {
                statement.setDouble(index, (Double) arg);
                continue;
            }
            if (arg instanceof Boolean) {
                statement.setBoolean(index, (Boolean) arg);
                continue;
            }
            if (arg instanceof BigDecimal) {
                statement.setBigDecimal(index, (BigDecimal) arg);
                continue;
            }
            if (arg instanceof java.sql.Date) {
                statement.setDate(index, (java.sql.Date) arg);
                continue;
            }
            if (arg instanceof java.sql.Timestamp) {
                statement.setTimestamp(index, (java.sql.Timestamp) arg);
                continue;
            }
            statement.setObject(index, arg);
        }
    }

}
