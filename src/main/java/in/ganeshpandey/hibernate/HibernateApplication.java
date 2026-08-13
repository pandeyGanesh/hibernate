package in.ganeshpandey.hibernate;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import in.ganeshpandey.hibernate.users.Users;

@SpringBootApplication
public class HibernateApplication {

	public static void main(String[] args) {
		SpringApplication.run(HibernateApplication.class, args);

		/**
		 * Do not put entity name as User as this is a reserved keywork in PostgresSQL.
		 * You can keep entity name as Users or any other name
		 */

		Users user = new Users();
		user.setId(3L);
		user.setName("Ganesh");
		user.setEmail("newEmail@gmail.com");
		user.setPassword("password");
		user.setAddress("123 Main St");

		// You have an entity but you want to save the object in Database.
		// Hibernate provides a save() method with which we can save the object in
		// Database.
		// For this, let's first add the dependency of Hibernate and Postgres SQL

		/**
		 * Hibernate provides a save() method to save an entity in Database.
		 * But the save() method is incomplete without any context, the compiler does
		 * not know
		 * who provides the save() method. So we need to tell me compiler which Class or
		 * Interface
		 * does this method save() belongs to so that the compiler can provide us with
		 * the necessary implementation.
		 * 
		 * When you try to connect Java application with your database, you need a
		 * session
		 * (which comes from org.hibernate package). The session is an interface so we
		 * cannot
		 * create an instance of it like new Session(). Instead we need to get the
		 * session from
		 * SessionFactory (which also comes from org.hibernate package). The
		 * SessionFactory
		 * is a class so we can create an instance of it like new SessionFactory().
		 */

		// SessionFactory factory = null;

		// Session session = factory.openSession();
		// session.save(user);

		/**
		 * Now we have a session factory which provides a session , and then we use the
		 * Session
		 * to save the Object into our database. But hibernate still doesn't know
		 * anything about
		 * our database, it doesn't know if we are using postgres, or MySQL, it does not
		 * know
		 * about the username, password and url. We need to provide the database
		 * configuration
		 * details so that the hibernate can connect to our database.
		 * 
		 * For this, we need to add a configuration file somewhere, which we will do
		 * later on,
		 * and then we need to create an Object to Configuration class (from
		 * org.hibernate) which
		 * will read our configuration and help us build a Session factory from the
		 * configuration
		 */

		// Configuration configuration = new Configuration();

		// SessionFactory factory = configuration.buildSessionFactory();

		// Session session = factory.openSession();
		// session.save(user);

		/**
		 * Here we still get error on save() method. This is because method save() was
		 * deprecated
		 * in the new version of hibernate (i.e. 6.x) and the method was completely
		 * removed in
		 * hibernate 7.x.
		 * 
		 * In newer versions of hibernate, we use persist() method instead of save()
		 * method. So we
		 * can replace save() with persist() method.
		 */

		// Configuration configuration = new Configuration();

		// SessionFactory factory = configuration.buildSessionFactory();

		// Session session = factory.openSession();
		// session.persist(user);

		/**
		 * If you go to Hibernate documentation, you will find that there it is
		 * mentioned,
		 * "Jakarta Persistence (JPA) compatibility".
		 * What happens is, Hibernate is an ORM tool, which means you can simply give
		 * hibernate
		 * an object and it will handle all the complex SQL to store the object in
		 * Database.
		 * But hibernate is not the only tool in the market, there are multiple tools
		 * who
		 * claim too be an ORM tool and every tool has its own way of doing things.
		 * 
		 * TopLink and other ORM tools have their own way of doing things
		 * 
		 * Which is good but what happens if a large enterprise with a huge code base is
		 * using
		 * hibernate as an ORM tool, and in future if they wish to switch to another ORM
		 * tool
		 * they have to make lot of changes and suddenly they can't switch to another
		 * ORM tool
		 * because they have a completely different way of doing things which might not
		 * be
		 * compatible with Hibernate way and there's no simple way of migrating existing
		 * methods.
		 * 
		 * Having multiple tools is good, but we should have a standard way of doing
		 * thigs,
		 * that's where we got JPA stnadards (Jakarta Persistence API or Java
		 * Persistance API).
		 * The standard tells us how your methods should be, this is how it should get
		 * called etc.
		 * 
		 * Most of the tools started following JPA standards and hibernate followed as
		 * well.
		 * This persist() method is also part of JPA standard.
		 */

		/**
		 * Running the code now gives error "Unable to determine dialect without JDBC
		 * metadata"
		 * (please set jakarta.persistence.jdbc.url). So we have to mention these
		 * details
		 * 
		 * But where to mention these details ?
		 * We will first call the configure() method on the configuration file so that
		 * the
		 * configure object actually configures the provided configuration, and now when
		 * you
		 * start the application you will get error that "Could not locate cfg.xml
		 * resource [hibernate.cfg.xml]"
		 * 
		 * So we will add this file in resource folder with following lines of code
		 * ```
		 * <hibernate-configuration xmlns="http://www.hibernate.org/xsd/orm/cfg">
		 * <session-factory>
		 * <property name=
		 * "hibernate.connection.driver_class">org.postgresql.Driver</property>
		 * <property name=
		 * "hibernate.connection.url">jdbc:postgresql://localhost:5432/gdb</property>
		 * <property name="hibernate.connection.username">postgres</property>
		 * <property name="hibernate.connection.password">postgres</property>
		 * <property name=
		 * "hibernate.dialect">org.hibernate.dialect.PostgreSQLDialect</property>
		 * <property name="hibernate.show_sql">true</property>
		 * <property name="format_sql">true</property>
		 * </session-factory>
		 * </hibernate-configuration>
		 * ```
		 * 
		 */

		// Configuration configuration = new Configuration();
		// configuration.configure();

		// SessionFactory factory = configuration.buildSessionFactory();

		// Session session = factory.openSession();
		// session.persist(user);

		/**
		 * With this, when you start the application, you will get error
		 * Caused by: org.hibernate.UnknownEntityTypeException: Unknown entity type
		 * 'in.ganeshpandey.hibernate.users.User'
		 * or Maybe
		 * Unable to locare persister
		 * 
		 * The issue is that we have created a User class, and defined all properties
		 * for it. But still Hibernate configuration
		 * has no idea about the User class. We have to mention which class we want
		 * hibernate to handle because there might be
		 * multiple classes in our project and we don't want hibernate to take care of
		 * only certain classes.
		 * One way of doing this is
		 */

		// Configuration configuration = new Configuration();
		// configuration.addAnnotatedClass(in.ganeshpandey.hibernate.users.User.class);
		// configuration.configure("hibernate.cfg.xml");
		// /**
		// * Also, by default, the configuration.configure() methods looks for file with
		// name "hibernate.cfg.xml"
		// * But if you are using a different name for file, make sure to pass it like
		// we did above (we have currently
		// * used the default file name, but also passed it just to show how it works)
		// */

		// SessionFactory factory = configuration.buildSessionFactory();

		// Session session = factory.openSession();
		// session.persist(user);

		/**
		 * Running the code now should work, but we still get the same error.
		 * This is because we are using method addAnnotatedClass and so we have to add a
		 * hibernate annotation
		 * on top of the class to tell that this class is eligible for hibernate.
		 * To do this, we add @Entity annotation on top of User class.
		 * 
		 * Observer that the Entity annotation is coming from jakarta.persistance so
		 * this means, the annotation
		 * is provided by JPA.
		 */

		/**
		 * Running the code now gives error message
		 * Exception in thread "main" org.hibernate.AnnotationException: Entity
		 * 'in.ganeshpandey.hibernate.users.User' has no identifier (every '@Entity'
		 * class must declare or inherit at least one '@Id' or '@EmbeddedId' property)
		 * 
		 * When you work with hibernate and you want Hibernate to store data for an
		 * entity. Every entity should have a primary key
		 * We can do this via @Id annotation on the primary key field in the Entity
		 * class.
		 * 
		 * Running the code now does not produce any error, but while inspecting the
		 * database provided in configuration, we
		 * can verify that no data is persisted, even though the persist() statement
		 * worked and did not throw any error.
		 * 
		 * For database related concepts, whenver we are saying save() or update() or
		 * delete() or anything related to database, we have to
		 * wrap these operations inside a transaction.
		 * 
		 * So we have to start a transaction, then perform the operation, then commit
		 * it, and if something goes wrong, we have to
		 * rollback the transaction.
		 * 
		 * So, after creating a session, we will first create a Transaction (of
		 * org.hibernate package). But we cannot simply
		 * create an object of Transaction as it is an interface class, so we will
		 * explore and find that Session object gives a
		 * method called beginTransaction() which creates an object of Transaction for
		 * us.
		 * After this we perform all the operations that we need to be performed and
		 * then we call the commit() method on transaction.
		 * The commit() is where the data is actually saved in database.
		 */

		// Configuration configuration = new Configuration();
		// configuration.addAnnotatedClass(in.ganeshpandey.hibernate.users.Users.class);
		// configuration.configure("hibernate.cfg.xml");

		// SessionFactory factory = configuration.buildSessionFactory();

		// Session session = factory.openSession();
		// Transaction transaction = session.beginTransaction();
		// session.persist(user);
		// transaction.commit();

		/**
		 * Running the application now gives us error that
		 * org.hibernate.exception.SQLGrammarException: could not execute statement
		 * [ERROR: syntax error at or near "User" Position: 13] [insert into User
		 * (address,email,name,password,id) values (?,?,?,?,?)
		 * 
		 * Or maybe the error is like
		 * relation "user" does not exist
		 * 
		 * In world of DBMS, relations are Table. so error message is telling us that
		 * the table is not present.
		 * So we have to create a table, with appropriate properties as defined in our
		 * entity so that the save operation is successful.
		 * 
		 * But if you remember, hibernate simply takes our Java object and persist it
		 * into database. We can take control of creating
		 * tables, and add our own restrictions is we want, but Hibernate should be able
		 * to do it on its own.
		 * We are expecting hibernate to create table for us, but hibernate has no idea
		 * that we have such an expectation.
		 * So we have to tell it to do that. We can do this by adding the following
		 * property in configuration.
		 * <property name="hibernate.hbm2ddl.auto">create</property>
		 * 
		 * hbm2ddl means Hibernate to DDL (Data Definition Language)
		 * When you execute the application now, it will create the table, and save the
		 * entity object.
		 */

		/**
		 * Session is a very lightweight object. Every time you perform a transaction,
		 * you open a session
		 * But SessionFactory is a very heavyweight object because it loads lots of
		 * resources.
		 * 
		 * You can open / close session multiple times.
		 * But Sesssion factory should be one for the whole application. And if you
		 * forgot to close it, it should be auto closed
		 * so you can either do try-with-resource or you can close the session factory
		 * at the end of code.
		 */

		/**
		 * While fetch a record from database, we do not need Transaction so we can get
		 * rid of
		 * Transaction. It is only required when we are performing some insert / update
		 * / delete operation on database.
		 */

		/**
		 * Now we will udpate a record using the session.merge() method
		 * If you do not pass a value, it will be set as null in table.
		 * Also, if an entry is not present in table, it will be inserted.
		 */

		Configuration configuration = new Configuration();
		configuration.addAnnotatedClass(in.ganeshpandey.hibernate.users.Users.class);
		configuration.configure("hibernate.cfg.xml");

		SessionFactory factory = configuration.buildSessionFactory();

		Session session = factory.openSession();
		Transaction transaction = session.beginTransaction();
		session.merge(user);
		transaction.commit();

		/**
		 * The table name, column names and the data type of the columns are automatically derived by the hibernate
		 * based on the entity you have created, 
		 * if you wish to change the name of column or type, use the 
		 * @Column annotation on top of each field for which you wish to change the name.
		 * 
		 * For changing the table name, you can pass the table name as part of @Entity annotation.
		 * Class name derives the Entity name and then Entity name derives the table name.
		 * By changing the Entity name, we are effetively changing the Table name.
		 * We can also update the table name directly by using the @Table annotation on top of the class.
		 * 
		 * For Java, Entity name or Table does not matter, because we interact with Classes,
		 * but if you change the Entity name, rather than Table name, it might impact HQL (Hibernate Query Langugae) where
		 * you write Entity Names and not the Table names, and so an Entity class Users with entity name (user_table) might
		 * create confusion
		 */
	}

}
