package io.github.cristoferluch.querybuilder;

class Join {
    final String type;
    final String table;
     final String on;

    Join(String type, String table, String on) {
        this.type = type;
        this.table = table;
        this.on = on;
    }
}
