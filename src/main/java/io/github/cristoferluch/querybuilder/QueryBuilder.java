package io.github.cristoferluch.querybuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class QueryBuilder {

    private static final String PARAM_PLACEHOLDER = "?";
    private final List<String> columns = new ArrayList<>();
    private final List<String> orderByColumns = new ArrayList<>();
    private final List<String> groupByColumns = new ArrayList<>();
    private final List<Condition> conditions = new ArrayList<>();
    private final List<Join> joins = new ArrayList<>();
    private Condition whereCondition;
    private String from;

    public QueryBuilder select(String... columns) {
        this.columns.addAll(List.of(columns));
        return this;
    }

    public QueryBuilder from(String table) {
        this.from = table;
        return this;
    }

    public QueryBuilder innerJoin(String table, String on) {
        this.joins.add(new Join("INNER", table, on));
        return this;
    }

    public QueryBuilder leftJoin(String table, String on) {
        this.joins.add(new Join("LEFT", table, on));
        return this;
    }

    public QueryBuilder rightJoin(String table, String on) {
        this.joins.add(new Join("RIGHT", table, on));
        return this;
    }

    public QueryBuilder where(String column, Object value) {
        this.whereCondition = value instanceof Operator
                ? new Condition(column, ((Operator) value).operator, ((Operator) value).value)
                : new Condition(column, "=", value);
        return this;
    }

    public QueryBuilder and(String column, Object value) {
        this.conditions.add(
                value instanceof Operator
                        ? new Condition(column, ((Operator) value).operator, ((Operator) value).value)
                        : new Condition(column, "=", value)
        );
        return this;
    }

    public QueryBuilder groupBy(String... columns) {
        this.groupByColumns.addAll(List.of(columns));
        return this;
    }

    public QueryBuilder orderBy(String... column) {
        this.orderByColumns.addAll(List.of(column));
        return this;
    }

    public Query build() {
        if (this.columns.isEmpty()) {
            throw new IllegalStateException("SELECT requires at least one column");
        }
        if (this.from == null || this.from.isBlank()) {
            throw new IllegalStateException("FROM clause is required");
        }
        if (this.whereCondition == null && !this.conditions.isEmpty()) {
            throw new IllegalStateException("AND clause requires a WHERE clause first");
        }

        final var query = new StringBuilder();
        final var params = new ArrayList<>();

        query
                .append("SELECT ")
                .append(String.join(", ", this.columns))
                .append(" FROM ")
                .append(this.from);

        for (final var join : this.joins) {
            query
                    .append(" ")
                    .append(join.type)
                    .append(" JOIN ")
                    .append(join.table)
                    .append(" ON ")
                    .append(join.on);
        }

        if (this.whereCondition != null) {
            query
                    .append(" WHERE ")
                    .append(this.whereCondition.column)
                    .append(" ")
                    .append(this.whereCondition.operator)
                    .append(" ")
                    .append(PARAM_PLACEHOLDER);

            params.add(this.whereCondition.value);
        }

        for (final var condition : this.conditions) {
            query.append(" AND ");

            if (condition.operator.equals("IN") || condition.operator.equals("NOT IN")) {
                final var values = (Object[]) condition.value;
                final var placeholders = new StringJoiner(",");
                for (int i = 0; i < values.length; i++) {
                    placeholders.add(PARAM_PLACEHOLDER);
                }
                query.append(condition.column)
                        .append(" ")
                        .append(condition.operator)
                        .append(" (")
                        .append(placeholders)
                        .append(")");

                params.addAll(List.of(values));
            } else {
                query
                        .append(condition.column)
                        .append(" ")
                        .append(condition.operator)
                        .append(" ")
                        .append(PARAM_PLACEHOLDER);

                params.add(condition.value);
            }
        }

        if (!this.groupByColumns.isEmpty()) {
            query.append(" GROUP BY ");
            final var groupByJoiner = new StringJoiner(", ");
            for (final var column : this.groupByColumns) {
                groupByJoiner.add(column);
            }
            query.append(groupByJoiner);
        }

        if (!this.orderByColumns.isEmpty()) {
            query.append(" ORDER BY ");
            final var orderByJoiner = new StringJoiner(", ");
            for (final var column : this.orderByColumns) {
                orderByJoiner.add(column);
            }
            query.append(orderByJoiner);
        }

        return new Query(query.toString(), params);
    }
}
