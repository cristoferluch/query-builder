package io.github.cristoferluch.querybuilder;

class Condition {
    final String column;
    final String operator;
    final Object value;

    public Condition(String column, String operator, Object value) {
        this.column = column;
        this.operator = operator;
        this.value = value;
    }
}
