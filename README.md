# QueryBuilder

A lightweight, fluent SQL query builder for Java. No ORM, no magic — just clean, safe SQL construction with full `PreparedStatement` support.

```java
Query query = new QueryBuilder()
        .select("users.name", "orders.total")
        .from("users")
        .innerJoin("orders", "users.id = orders.user_id")
        .where("users.active", true)
        .and("users.city_id", in(1, 2, 3))
        .orderBy("orders.total DESC")
        .build();

PreparedStatement statement = conn.prepareStatement(query.getSql());
query.bindParams(statement);
```

Generated SQL:

```sql
SELECT users.name, orders.total
FROM users
INNER JOIN orders ON users.id = orders.user_id
WHERE users.active = ?
AND users.city_id IN (?,?,?)
ORDER BY orders.total DESC
```

---

## Features

- Fluent builder API
- Type-safe parameter binding via `PreparedStatement`
- `WHERE` / `AND` with operators: `eq`, `neq`, `gt`, `gte`, `lt`, `lte`, `like`, `in`, `notIn`
- `INNER`, `LEFT` and `RIGHT` JOIN support
- `GROUP BY` and `ORDER BY`
- Immutable `Query` object — calling `build()` multiple times is safe
- Validation with clear error messages

---

## Installation


Clone the repository and add the source files to your project, or build the jar with Gradle:

```bash
./gradlew build
```

---

## Usage

### Basic SELECT

```java
Query query = new QueryBuilder()
    .select("id", "name", "email")
    .from("users")
    .build();
```

---

### WHERE with operators

```java
import static io.github.cristoferluch.querybuilder.Operator.*;

Query query = new QueryBuilder()
    .select("name")
    .from("users")
    .where("active", true)
    .and("age", gte(18))
    .and("name", like("%john%"))
    .and("role", in("admin", "editor"))
    .and("status", notIn("banned", "suspended"))
    .build();
```
---

### JOINs

```java
Query query = new QueryBuilder()
    .select("users.name", "orders.total")
    .from("users")
    .innerJoin("orders", "users.id = orders.user_id")
    .leftJoin("cities", "users.city_id = cities.id")
    .where("users.active", true)
    .build();
```

---

### GROUP BY and ORDER BY

```java
Query query = new QueryBuilder()
    .select("category_id", "count(id) as total")
    .from("products")
    .where("active", true)
    .groupBy("category_id")
    .orderBy("total DESC")
    .build();
```

Generated SQL:

```sql
SELECT category_id, count(id) as total
FROM products
WHERE active = ?
GROUP BY category_id
ORDER BY total DESC
```

---

### Executing the query

```java
Query query = new QueryBuilder()
    .select("name")
    .from("users")
    .where("id", 1)
    .build();

try (PreparedStatement statement = conn.prepareStatement(query.getSql())) {
    query.bindParams(statement);
    try (ResultSet resultSet = statement.executeQuery()) {
        // process results
    }
}
```

---

## Operators

| Method             | SQL                  |
|--------------------|----------------------|
| `eq(value)`        | `= ?`                |
| `neq(value)`       | `!= ?`               |
| `gt(value)`        | `> ?`                |
| `gte(value)`       | `>= ?`               |
| `lt(value)`        | `< ?`                |
| `lte(value)`       | `<= ?`               |
| `like(value)`      | `LIKE ?`             |
| `in(values...)`    | `IN (?, ?, ...)`     |
| `notIn(values...)` | `NOT IN (?, ?, ...)` |

---

## Supported param types

`String`, `Integer`, `Long`, `Double`, `Boolean`, `BigDecimal`, `java.sql.Date`, `java.sql.Timestamp`

---

## Roadmap

- [ ] `LIMIT` and `OFFSET`
- [ ] Subqueries in `WHERE`
- [ ] `OR` conditions
- [ ] `SELECT *` shorthand

---

## License

MIT