package in.ganeshpandey.hibernate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HibernateApplication {

	public static void main(String[] args) {
		SpringApplication.run(HibernateApplication.class, args);

		/**
		 * ===================================================================
		 * HIBERNATE ORM — STEP-BY-STEP LEARNING GUIDE
		 * ===================================================================
		 *
		 * This application demonstrates Hibernate ORM concepts step by step.
		 * All executable examples are in the HibernateExamples class.
		 * Uncomment the method you want to run below.
		 *
		 * See README.md for a detailed walkthrough of each step, including
		 * the errors you'll encounter and how to fix them.
		 *
		 * ===================================================================
		 * THE JOURNEY — How we got here
		 * ===================================================================
		 *
		 * STEP 1: Created a POJO class (Users) with fields: id, name, email, password, address
		 *
		 * STEP 2: Tried session.save(user)
		 *   → Error: save() method not found
		 *   → Reason: save() was deprecated in Hibernate 6.x and removed in 7.x
		 *   → Fix: Use persist() instead (JPA standard)
		 *
		 * STEP 3: Used persist() but got error
		 *   → Error: "Unable to determine dialect without JDBC metadata"
		 *   → Reason: No database configuration provided to Hibernate
		 *   → Fix: Call configuration.configure() to load config file
		 *
		 * STEP 4: Called configure() but got error
		 *   → Error: "Could not locate cfg.xml resource [hibernate.cfg.xml]"
		 *   → Reason: hibernate.cfg.xml file doesn't exist yet
		 *   → Fix: Create src/main/resources/hibernate.cfg.xml with DB connection details
		 *
		 * STEP 5: Created hibernate.cfg.xml and ran again
		 *   → Error: "Unknown entity type" / "Unable to locate persister"
		 *   → Reason: Hibernate doesn't know about our Users class
		 *   → Fix: Register it via configuration.addAnnotatedClass(Users.class)
		 *
		 * STEP 6: Added addAnnotatedClass() but same error persists
		 *   → Error: Still "Unknown entity type"
		 *   → Reason: The class needs @Entity annotation to be recognized
		 *   → Fix: Add @Entity annotation on the Users class
		 *
		 * STEP 7: Added @Entity but got new error
		 *   → Error: "Entity has no identifier (every @Entity class must declare @Id)"
		 *   → Reason: Every database table needs a primary key
		 *   → Fix: Add @Id annotation on the id field
		 *
		 * STEP 8: Added @Id, persist() runs without error but data not saved!
		 *   → Reason: Write operations must be wrapped in a Transaction
		 *   → Fix: Use session.beginTransaction() + transaction.commit()
		 *
		 * STEP 9: Added Transaction but got SQL error
		 *   → Error: "syntax error at or near 'User'" (if class was named User)
		 *   → Reason: "user" is a reserved keyword in PostgreSQL
		 *   → Fix: Rename class to Users, or use @Table(name="users")
		 *
		 * STEP 10: Fixed naming but table doesn't exist
		 *   → Error: "relation 'users' does not exist"
		 *   → Reason: Hibernate doesn't auto-create tables by default
		 *   → Fix: Add <property name="hibernate.hbm2ddl.auto">create</property>
		 *          (hbm2ddl = Hibernate Mapping to DDL)
		 *
		 * STEP 11: Everything works! 🎉
		 *   → Table is created, record is persisted
		 *   → Changed hbm2ddl.auto to "update" so data isn't lost on restart
		 *
		 * ===================================================================
		 * ADDITIONAL CONCEPTS
		 * ===================================================================
		 *
		 * JPA (Jakarta Persistence API):
		 *   Hibernate is one of many ORM tools (TopLink, EclipseLink, etc.).
		 *   JPA provides a STANDARD specification so that all ORM tools use
		 *   the same interfaces. This makes your code portable — you can switch
		 *   from Hibernate to another JPA-compliant ORM without rewriting code.
		 *   The persist() method and @Entity, @Id annotations are JPA standards.
		 *
		 * Session vs SessionFactory:
		 *   - SessionFactory is HEAVYWEIGHT — create once, reuse across app
		 *   - Session is LIGHTWEIGHT — open per operation, then close
		 *   - Use try-with-resources to auto-close sessions
		 *
		 * Transactions:
		 *   - Required for write operations (persist, merge, remove)
		 *   - NOT required for read operations (get, find)
		 *   - commit() = save changes to DB
		 *   - rollback() = undo changes on error
		 *
		 * merge() vs persist():
		 *   - persist() inserts a new record; throws error if ID already exists
		 *   - merge() does upsert: updates if exists, inserts if not
		 *   - merge() sets unset fields to null (replaces entire record)
		 *
		 * Customizing names:
		 *   - @Table(name="...") changes the database table name
		 *   - @Column(name="...") changes a column name
		 *   - @Entity(name="...") changes the entity name (affects HQL queries!)
		 *   - Prefer @Table over @Entity(name) to avoid HQL confusion
		 *
		 * ===================================================================
		 * EXAMPLES — Uncomment one method to run
		 * ===================================================================
		 */

		// Insert a new user into the database
		HibernateExamples.persistUser();

		// Fetch a user by ID (no transaction needed)
		// HibernateExamples.fetchUser();

		// Update or insert a user (upsert)
		// HibernateExamples.mergeUser();

		// Delete a user by ID
		// HibernateExamples.deleteUser();
	}
}
