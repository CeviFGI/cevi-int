package tools.cevi.fixture;

import io.quarkus.hibernate.orm.panache.Panache;
import java.util.List;
import java.util.Map;
import org.hibernate.Session;

/**
 * Plain SQL for the tests that need what the entities cannot express: SQLite triggers that make a
 * write fail, rows moved back in time, a look at the schema. Every method runs in the transaction
 * of the caller. The untyped {@code jakarta.persistence.Query} methods are marked for removal, so
 * statements go through Hibernate's mutation query and reads through a typed query.
 */
public final class NativeSql {
    private NativeSql() {
    }

    /** Runs one statement that changes data or schema. */
    public static int execute(String sql) {
        return execute(sql, Map.of());
    }

    /** Runs one statement that changes data, with named parameters. */
    public static int execute(String sql, Map<String, Object> parameters) {
        var query = Panache.getEntityManager().unwrap(Session.class).createNativeMutationQuery(sql);
        parameters.forEach(query::setParameter);
        return query.executeUpdate();
    }

    /** The first column of every row, read as text. */
    public static List<String> strings(String sql) {
        return Panache.getEntityManager().createNativeQuery(sql, String.class).getResultList();
    }

    /** The one value the query returns, read as text. */
    public static String string(String sql) {
        return Panache.getEntityManager().createNativeQuery(sql, String.class).getSingleResult();
    }

    /** The one number the query returns. */
    public static long number(String sql) {
        return Panache.getEntityManager().createNativeQuery(sql, Long.class).getSingleResult();
    }
}
