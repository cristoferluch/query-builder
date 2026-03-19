package io.github.cristoferluch.querybuilder;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.github.cristoferluch.querybuilder.Operator.*;
import static org.junit.jupiter.api.Assertions.*;

class QueryBuilderTest {

    // -------------------------------------------------------------------------
    // SELECT / FROM
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Simple SELECT with one column")
    void shouldBuildSimpleSelect() {
        Query query = new QueryBuilder()
                .select("name")
                .from("users")
                .build();

        assertEquals("SELECT name FROM users", query.getSql());
        assertTrue(query.getParams().isEmpty());
    }

    @Test
    @DisplayName("SELECT with multiple columns")
    void shouldBuildSelectWithMultipleColumns() {
        Query query = new QueryBuilder()
                .select("id", "name", "email")
                .from("users")
                .build();

        assertEquals("SELECT id, name, email FROM users", query.getSql());
    }

    @Test
    @DisplayName("Should throw when SELECT has no columns")
    void shouldThrowWhenNoColumns() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                new QueryBuilder()
                        .from("users")
                        .build()
        );
        assertEquals("SELECT requires at least one column", ex.getMessage());
    }

    @Test
    @DisplayName("Should throw when FROM is missing")
    void shouldThrowWhenNoFrom() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                new QueryBuilder()
                        .select("name")
                        .build()
        );
        assertEquals("FROM clause is required", ex.getMessage());
    }

    // -------------------------------------------------------------------------
    // WHERE
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("WHERE with direct equality")
    void shouldBuildWhereWithDirectEquality() {
        Query query = new QueryBuilder()
                .select("name")
                .from("users")
                .where("id", 1)
                .build();

        assertEquals("SELECT name FROM users WHERE id = ?", query.getSql());
        assertEquals(1, query.getParams().size());
        assertEquals(1, query.getParams().get(0));
    }

    @Test
    @DisplayName("WHERE with eq()")
    void shouldBuildWhereWithEq() {
        Query query = new QueryBuilder()
                .select("name")
                .from("users")
                .where("id", eq(1))
                .build();

        assertEquals("SELECT name FROM users WHERE id = ?", query.getSql());
        assertEquals(1, query.getParams().get(0));
    }

    @Test
    @DisplayName("WHERE with LIKE")
    void shouldBuildWhereWithLike() {
        Query query = new QueryBuilder()
                .select("name")
                .from("users")
                .where("name", like("%john%"))
                .build();

        assertEquals("SELECT name FROM users WHERE name LIKE ?", query.getSql());
        assertEquals("%john%", query.getParams().get(0));
    }

    @Test
    @DisplayName("WHERE with gt()")
    void shouldBuildWhereWithGt() {
        Query query = new QueryBuilder()
                .select("name")
                .from("orders")
                .where("total", gt(100))
                .build();

        assertEquals("SELECT name FROM orders WHERE total > ?", query.getSql());
        assertEquals(100, query.getParams().get(0));
    }

    @Test
    @DisplayName("WHERE with lt()")
    void shouldBuildWhereWithLt() {
        Query query = new QueryBuilder()
                .select("name")
                .from("orders")
                .where("total", lt(500))
                .build();

        assertEquals("SELECT name FROM orders WHERE total < ?", query.getSql());
        assertEquals(500, query.getParams().get(0));
    }

    @Test
    @DisplayName("WHERE with gte()")
    void shouldBuildWhereWithGte() {
        Query query = new QueryBuilder()
                .select("name")
                .from("orders")
                .where("total", gte(100))
                .build();

        assertEquals("SELECT name FROM orders WHERE total >= ?", query.getSql());
    }

    @Test
    @DisplayName("WHERE with lte()")
    void shouldBuildWhereWithLte() {
        Query query = new QueryBuilder()
                .select("name")
                .from("orders")
                .where("total", lte(500))
                .build();

        assertEquals("SELECT name FROM orders WHERE total <= ?", query.getSql());
    }

    @Test
    @DisplayName("WHERE with neq()")
    void shouldBuildWhereWithNeq() {
        Query query = new QueryBuilder()
                .select("name")
                .from("users")
                .where("status", neq("inactive"))
                .build();

        assertEquals("SELECT name FROM users WHERE status != ?", query.getSql());
        assertEquals("inactive", query.getParams().get(0));
    }

    // -------------------------------------------------------------------------
    // AND
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("WHERE with multiple AND conditions")
    void shouldBuildWhereWithMultipleAnds() {
        Query query = new QueryBuilder()
                .select("name")
                .from("users")
                .where("active", true)
                .and("city_id", 5)
                .and("age", gt(18))
                .build();

        assertEquals(
                "SELECT name FROM users WHERE active = ? AND city_id = ? AND age > ?",
                query.getSql()
        );
        assertEquals(3, query.getParams().size());
    }

    @Test
    @DisplayName("AND with IN")
    void shouldBuildAndWithIn() {
        Query query = new QueryBuilder()
                .select("name")
                .from("products")
                .where("active", true)
                .and("category_id", in(1, 2, 3))
                .build();

        assertEquals(
                "SELECT name FROM products WHERE active = ? AND category_id IN (?,?,?)",
                query.getSql()
        );
        assertEquals(4, query.getParams().size());
        assertEquals(1, query.getParams().get(1));
        assertEquals(2, query.getParams().get(2));
        assertEquals(3, query.getParams().get(3));
    }

    @Test
    @DisplayName("AND with NOT IN")
    void shouldBuildAndWithNotIn() {
        Query query = new QueryBuilder()
                .select("name")
                .from("products")
                .where("active", true)
                .and("category_id", notIn(4, 5))
                .build();

        assertEquals(
                "SELECT name FROM products WHERE active = ? AND category_id NOT IN (?,?)",
                query.getSql()
        );
        assertEquals(3, query.getParams().size());
        assertEquals(4, query.getParams().get(1));
        assertEquals(5, query.getParams().get(2));
    }

    @Test
    @DisplayName("Should throw when AND is used without WHERE")
    void shouldThrowWhenAndWithoutWhere() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                new QueryBuilder()
                        .select("name")
                        .from("users")
                        .and("active", true)
                        .build()
        );
        assertEquals("AND clause requires a WHERE clause first", ex.getMessage());
    }

    // -------------------------------------------------------------------------
    // JOIN
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("INNER JOIN")
    void shouldBuildInnerJoin() {
        Query query = new QueryBuilder()
                .select("users.name", "orders.total")
                .from("users")
                .innerJoin("orders", "users.id = orders.user_id")
                .where("users.active", true)
                .build();

        assertEquals(
                "SELECT users.name, orders.total FROM users INNER JOIN orders ON users.id = orders.user_id WHERE users.active = ?",
                query.getSql()
        );
    }

    @Test
    @DisplayName("LEFT JOIN")
    void shouldBuildLeftJoin() {
        Query query = new QueryBuilder()
                .select("users.name")
                .from("users")
                .leftJoin("orders", "users.id = orders.user_id")
                .where("users.active", true)
                .build();

        assertTrue(query.getSql().contains("LEFT JOIN orders ON users.id = orders.user_id"));
    }

    @Test
    @DisplayName("RIGHT JOIN")
    void shouldBuildRightJoin() {
        Query query = new QueryBuilder()
                .select("users.name")
                .from("users")
                .rightJoin("orders", "users.id = orders.user_id")
                .where("users.active", true)
                .build();

        assertTrue(query.getSql().contains("RIGHT JOIN orders ON users.id = orders.user_id"));
    }

    @Test
    @DisplayName("Multiple JOINs")
    void shouldBuildMultipleJoins() {
        Query query = new QueryBuilder()
                .select("users.name", "orders.total", "cities.name")
                .from("users")
                .innerJoin("orders", "users.id = orders.user_id")
                .leftJoin("cities", "users.city_id = cities.id")
                .where("users.active", true)
                .build();

        assertTrue(query.getSql().contains("INNER JOIN orders ON users.id = orders.user_id"));
        assertTrue(query.getSql().contains("LEFT JOIN cities ON users.city_id = cities.id"));
    }

    // -------------------------------------------------------------------------
    // GROUP BY / ORDER BY
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("GROUP BY with multiple columns")
    void shouldBuildGroupBy() {
        Query query = new QueryBuilder()
                .select("category_id", "count")
                .from("products")
                .where("active", true)
                .groupBy("category_id", "count")
                .build();

        assertTrue(query.getSql().contains("GROUP BY category_id, count"));
    }

    @Test
    @DisplayName("ORDER BY with direction")
    void shouldBuildOrderBy() {
        Query query = new QueryBuilder()
                .select("name")
                .from("users")
                .where("active", true)
                .orderBy("name ASC", "id DESC")
                .build();

        assertTrue(query.getSql().contains("ORDER BY name ASC, id DESC"));
    }

    @Test
    @DisplayName("Full query with JOIN, WHERE, GROUP BY and ORDER BY")
    void shouldBuildFullQuery() {
        Query query = new QueryBuilder()
                .select("users.name", "count(orders.id) as total_orders")
                .from("users")
                .innerJoin("orders", "users.id = orders.user_id")
                .where("users.active", true)
                .and("users.city_id", in(1, 2, 3))
                .groupBy("users.name")
                .orderBy("total_orders DESC")
                .build();

        String sql = query.getSql();
        assertTrue(sql.contains("SELECT users.name"));
        assertTrue(sql.contains("INNER JOIN orders"));
        assertTrue(sql.contains("WHERE users.active = ?"));
        assertTrue(sql.contains("AND users.city_id IN (?,?,?)"));
        assertTrue(sql.contains("GROUP BY users.name"));
        assertTrue(sql.contains("ORDER BY total_orders DESC"));
        assertEquals(4, query.getParams().size());
    }

    // -------------------------------------------------------------------------
    // Immutability
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("build() called twice should generate independent Query objects")
    void shouldGenerateIndependentQueriesOnMultipleBuildCalls() {
        QueryBuilder builder = new QueryBuilder()
                .select("name")
                .from("users")
                .where("active", true);

        Query first = builder.build();
        Query second = builder.build();

        assertEquals(first.getSql(), second.getSql());
        assertNotSame(first, second);
    }

    // -------------------------------------------------------------------------
    // Params
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Params should preserve original types")
    void shouldPreserveParamTypes() {
        Query query = new QueryBuilder()
                .select("name")
                .from("users")
                .where("id", 1)
                .and("active", true)
                .and("score", 99.9)
                .build();

        assertInstanceOf(Integer.class, query.getParams().get(0));
        assertInstanceOf(Boolean.class, query.getParams().get(1));
        assertInstanceOf(Double.class, query.getParams().get(2));
    }

    @Test
    @DisplayName("Query params should be immutable")
    void shouldReturnImmutableParams() {
        Query query = new QueryBuilder()
                .select("name")
                .from("users")
                .where("id", 1)
                .build();

        assertThrows(UnsupportedOperationException.class, () ->
                query.getParams().add("unexpected")
        );
    }
}