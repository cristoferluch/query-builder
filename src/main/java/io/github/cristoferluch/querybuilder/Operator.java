package io.github.cristoferluch.querybuilder;

public class Operator {
    final String operator;
    final Object value;

    private Operator(String operator, Object value) {
        this.operator = operator;
        this.value = value;
    }
    public static Operator like(Object value) {
        return new Operator("LIKE", value);
    }

    public static Operator eq(Object value) {
        return new Operator("=", value);
    }

    public static Operator in(Object... values) {
        return new Operator("IN", values);
    }

    public static Operator gt(Object value) {
        return new Operator(">", value);
    }

    public static Operator lt(Object value) {
        return new Operator("<", value);
    }

    public static Operator gte(Object value) {
        return new Operator(">=", value);
    }

    public static Operator lte(Object value) {
        return new Operator("<=", value);
    }

    public static Operator neq(Object value) {
        return new Operator("!=", value);
    }

    public static Operator notIn(Object... values) {
        return new Operator("NOT IN", values);
    }
}
