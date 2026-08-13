package in.ganeshpandey.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import in.ganeshpandey.hibernate.users.Users;

/**
 * A collection of self-contained examples demonstrating Hibernate ORM concepts.
 * Each method illustrates a specific operation and can be called independently
 * from HibernateApplication.main().
 *
 * Prerequisites:
 * - PostgreSQL running on localhost:5432
 * - Database "gdb" exists
 * - hibernate.cfg.xml is properly configured in src/main/resources/
 */
public class HibernateExamples {

    /**
     * Builds and returns a SessionFactory configured for the Users entity.
     *
     * SessionFactory is a heavyweight object — it loads configuration, validates
     * mappings, and sets up connection pools. You should create it once and reuse it.
     *
     * Session, on the other hand, is lightweight — open one per operation, then close it.
     *
     * @return a configured SessionFactory
     */
    private static SessionFactory getSessionFactory() {
        Configuration configuration = new Configuration();
        configuration.addAnnotatedClass(Users.class);
        configuration.configure("hibernate.cfg.xml");
        return configuration.buildSessionFactory();
    }

    // ==========================================
    // INSERT — Persist a new user
    // ==========================================

    /**
     * Demonstrates inserting a new record into the database using session.persist().
     *
     * Key concepts:
     * - persist() is the JPA-standard method for inserting entities (replaces deprecated save())
     * - Write operations (INSERT, UPDATE, DELETE) MUST be wrapped in a Transaction
     * - beginTransaction() starts the transaction, commit() saves the data to DB
     * - Without commit(), the data is NOT persisted even if persist() runs without errors
     */
    public static void persistUser() {
        Users user = new Users();
        user.setId(1L);
        user.setName("Ganesh");
        user.setEmail("ganesh@gmail.com");
        user.setPassword("confidential_password");
        user.setAddress("123 Main St");

        try (SessionFactory factory = getSessionFactory();
             Session session = factory.openSession()) {

            Transaction transaction = session.beginTransaction();
            session.persist(user);
            transaction.commit();

            System.out.println("✅ User persisted successfully with ID: " + user.getId());
        }
    }

    // ==========================================
    // READ — Fetch a user by ID
    // ==========================================

    /**
     * Demonstrates fetching a record from the database using session.get().
     *
     * Key concepts:
     * - Read operations do NOT require a Transaction
     * - session.get(EntityClass, primaryKey) returns the entity or null if not found
     */
    public static void fetchUser() {
        try (SessionFactory factory = getSessionFactory();
             Session session = factory.openSession()) {

            // No transaction needed for reads!
            Users fetchedUser = session.get(Users.class, 1L);

            if (fetchedUser != null) {
                System.out.println("✅ User found!");
                System.out.println("   ID:       " + fetchedUser.getId());
                System.out.println("   Name:     " + fetchedUser.getName());
                System.out.println("   Email:    " + fetchedUser.getEmail());
                System.out.println("   Address:  " + fetchedUser.getAddress());
            } else {
                System.out.println("❌ User not found with ID: 1");
            }
        }
    }

    // ==========================================
    // UPDATE / UPSERT — Merge a user record
    // ==========================================

    /**
     * Demonstrates updating (or upserting) a record using session.merge().
     *
     * Key concepts:
     * - merge() updates the record if it exists, inserts if it doesn't (upsert behavior)
     * - Fields that are NOT set on the object will be saved as NULL in the database
     * - merge() returns the managed entity instance
     * - Transaction is required because this is a write operation
     */
    public static void mergeUser() {
        Users user = new Users();
        user.setId(3L);
        user.setName("Ganesh");
        user.setEmail("newEmail@gmail.com");
        user.setPassword("password");
        user.setAddress("123 Main St");

        try (SessionFactory factory = getSessionFactory();
             Session session = factory.openSession()) {

            Transaction transaction = session.beginTransaction();
            session.merge(user);
            transaction.commit();

            System.out.println("✅ User merged (upserted) successfully with ID: " + user.getId());
        }
    }

    // ==========================================
    // DELETE — Remove a user record
    // ==========================================

    /**
     * Demonstrates deleting a record from the database using session.remove().
     *
     * Key concepts:
     * - First fetch the entity, then pass it to session.remove()
     * - Transaction is required because this is a write operation
     * - remove() is the JPA-standard method (replaces deprecated delete())
     */
    public static void deleteUser() {
        try (SessionFactory factory = getSessionFactory();
             Session session = factory.openSession()) {

            Transaction transaction = session.beginTransaction();

            Users user = session.get(Users.class, 1L);
            if (user != null) {
                session.remove(user);
                transaction.commit();
                System.out.println("✅ User deleted successfully with ID: " + user.getId());
            } else {
                transaction.rollback();
                System.out.println("❌ User not found, nothing to delete.");
            }
        }
    }
}
