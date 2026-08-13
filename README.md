# Hibernate ORM — Step-by-Step Learning Guide

A hands-on, step-by-step guide to learning **Hibernate ORM** with **PostgreSQL** and **Spring Boot**. Each section walks you through a concept, shows you the code, explains the error you'll encounter, and tells you how to fix it.

---

## Table of Contents

1. [Project Setup](#1-project-setup)
2. [Creating the Entity (POJO)](#2-creating-the-entity-pojo)
3. [Saving an Object — The Concept](#3-saving-an-object--the-concept)
4. [Introducing Configuration](#4-introducing-configuration)
5. [`save()` is Gone — Use `persist()`](#5-save-is-gone--use-persist)
6. [JPA — Why Standards Matter](#6-jpa--why-standards-matter)
7. [Adding `configure()` — The Config File](#7-adding-configure--the-config-file)
8. [Registering the Entity Class](#8-registering-the-entity-class)
9. [Adding `@Entity` Annotation](#9-adding-entity-annotation)
10. [Adding `@Id` — The Primary Key](#10-adding-id--the-primary-key)
11. [Wrapping in a Transaction](#11-wrapping-in-a-transaction)
12. [Reserved Keywords — `User` in PostgreSQL](#12-reserved-keywords--user-in-postgresql)
13. [Auto DDL — Let Hibernate Create Tables](#13-auto-ddl--let-hibernate-create-tables)
14. [Updating Records with `merge()`](#14-updating-records-with-merge)
15. [Fetching Records — No Transaction Needed](#15-fetching-records--no-transaction-needed)
16. [Key Concepts & Best Practices](#16-key-concepts--best-practices)
17. [Customizing Table and Column Names](#17-customizing-table-and-column-names)

---

## 1. Project Setup

### Dependencies

This project is built with **Spring Boot 4.1.0** and uses **Hibernate ORM 7.x** with **PostgreSQL**.

Add the following dependencies to your `pom.xml`:

```xml
<!-- Hibernate ORM Core -->
<!-- Source: https://mvnrepository.com/artifact/org.hibernate.orm/hibernate-core -->
<dependency>
    <groupId>org.hibernate.orm</groupId>
    <artifactId>hibernate-core</artifactId>
    <version>7.4.5.Final</version>
    <scope>compile</scope>
</dependency>

<!-- PostgreSQL JDBC Driver -->
<!-- Source: https://mvnrepository.com/artifact/org.postgresql/postgresql -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.7.13</version>
    <scope>compile</scope>
</dependency>
```

### Full `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
        <relativePath/>
    </parent>
    <groupId>in.ganeshpandey</groupId>
    <artifactId>hibernate</artifactId>
    <version>0.0.1-SNAPSHOT</version>

    <properties>
        <java.version>25</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>

        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>7.4.5.Final</version>
            <scope>compile</scope>
        </dependency>

        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <version>42.7.13</version>
            <scope>compile</scope>
        </dependency>

        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

### Prerequisites

- Java 25+
- PostgreSQL running on `localhost:5432`
- A database named `gdb` created in PostgreSQL

```sql
CREATE DATABASE gdb;
```

---

## 2. Creating the Entity (POJO)

First, create a simple Java class that represents the data you want to store. At this stage, it's just a plain POJO (Plain Old Java Object) — no annotations yet.

```java
package in.ganeshpandey.hibernate.users;

public class Users {
    private Long id;
    private String name;
    private String email;
    private String password;
    private String address;

    public Users() {}

    public Users(Long id, String name, String email, String password, String address) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.address = address;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
}
```

Now let's create an object we want to persist:

```java
Users user = new Users();
user.setId(1L);
user.setName("Ganesh");
user.setEmail("testemail@gmail.com");
user.setPassword("confidential_password");
user.setAddress("123 Main St");
```

You have an entity object, and you want to save it to a database. Hibernate provides methods to do exactly this. Let's walk through the journey step by step.

---

## 3. Saving an Object — The Concept

Hibernate provides a `save()` method to persist an entity to the database. But `save()` doesn't exist in isolation — it belongs to a **Session**.

### What is a Session?

When you connect a Java application to a database, you need a **Session** (from `org.hibernate`). A Session is an interface — you **cannot** instantiate it directly with `new Session()`.

### What is a SessionFactory?

To obtain a Session, you need a **SessionFactory** (also from `org.hibernate`). The SessionFactory creates and manages sessions.

### First Attempt

```java
SessionFactory factory = null; // How do we create this?

Session session = factory.openSession();
session.save(user);
```

> **Problem**: We have no way to create the `SessionFactory` yet, and we haven't told Hibernate anything about our database (PostgreSQL vs MySQL, URL, credentials, etc.).

---

## 4. Introducing Configuration

Hibernate needs to know about your database. The **`Configuration`** class (from `org.hibernate.cfg`) reads your configuration settings and helps build a `SessionFactory`.

```java
Configuration configuration = new Configuration();

SessionFactory factory = configuration.buildSessionFactory();

Session session = factory.openSession();
session.save(user);
```

### ❌ Error: `save()` method not found

```
error: cannot find symbol
    session.save(user);
           ^
  symbol:   method save(Users)
```

### 💡 Why?

The `save()` method was **deprecated in Hibernate 6.x** and **completely removed in Hibernate 7.x**.

### ✅ Fix

Use `persist()` instead of `save()`.

---

## 5. `save()` is Gone — Use `persist()`

In newer versions of Hibernate (6.x+), the `save()` method has been replaced by `persist()`:

```java
Configuration configuration = new Configuration();

SessionFactory factory = configuration.buildSessionFactory();

Session session = factory.openSession();
session.persist(user); // ✅ Use persist() instead of save()
```

The `persist()` method is part of the **JPA standard**, which brings us to an important concept...

---

## 6. JPA — Why Standards Matter

### What is JPA?

**JPA** stands for **Jakarta Persistence API** (formerly Java Persistence API). It is a **specification** — a set of standards that define how ORM tools should work.

### Why do we need standards?

Hibernate is not the only ORM tool in the market. There are others like **TopLink**, **EclipseLink**, etc. Each tool originally had its own proprietary way of doing things.

**The problem**: Imagine a large enterprise using Hibernate with a massive codebase. If they want to switch to another ORM tool, they'd have to rewrite huge portions of code because each tool has incompatible APIs.

**The solution**: JPA provides a **standard set of interfaces and annotations** that all ORM tools agree to implement.

```
┌──────────────────────────────────────────────┐
│               JPA Specification              │
│  (Standard interfaces: persist, merge, etc.) │
└──────────┬──────────┬──────────┬─────────────┘
           │          │          │
     ┌─────▼───┐  ┌───▼────┐  ┌──▼────────┐
     │Hibernate│  │TopLink │  │EclipseLink│
     │  (impl) │  │ (impl) │  │  (impl)   │
     └─────────┘  └────────┘  └───────────┘
```

Most ORM tools now follow JPA standards — including Hibernate. The `persist()` method we're using is part of this JPA standard.

> **Key takeaway**: When you see annotations coming from `jakarta.persistence.*` (like `@Entity`, `@Id`), those are **JPA annotations**, not Hibernate-specific. This means your code is portable across different ORM implementations.

---

## 7. Adding `configure()` — The Config File

### ❌ Error: Unable to determine dialect

If you run the code from Step 5 as-is, you get:

```
Unable to determine dialect without JDBC metadata
(please set jakarta.persistence.jdbc.url)
```

### 💡 Why?

We created a `Configuration` object but never told it to actually **load** any configuration! We need to call `configure()`:

```java
Configuration configuration = new Configuration();
configuration.configure(); // 👈 This loads the config file
```

### ❌ New Error: Config file not found

```
Could not locate cfg.xml resource [hibernate.cfg.xml]
```

### 💡 Why?

By default, `configuration.configure()` looks for a file named `hibernate.cfg.xml` in the classpath (i.e., `src/main/resources/`). We haven't created this file yet.

### ✅ Fix: Create `hibernate.cfg.xml`

Create the file `src/main/resources/hibernate.cfg.xml`:

```xml
<hibernate-configuration xmlns="http://www.hibernate.org/xsd/orm/cfg">
    <session-factory>
        <property name="hibernate.connection.driver_class">org.postgresql.Driver</property>
        <property name="hibernate.connection.url">jdbc:postgresql://localhost:5432/gdb</property>
        <property name="hibernate.connection.username">postgres</property>
        <property name="hibernate.connection.password">postgres</property>
        <property name="hibernate.dialect">org.hibernate.dialect.PostgreSQLDialect</property>
        <property name="hibernate.show_sql">true</property>
        <property name="format_sql">true</property>
    </session-factory>
</hibernate-configuration>
```

**Key properties explained:**

| Property | Purpose |
|---|---|
| `hibernate.connection.driver_class` | JDBC driver class for PostgreSQL |
| `hibernate.connection.url` | Database URL (host, port, database name) |
| `hibernate.connection.username` | Database username |
| `hibernate.connection.password` | Database password |
| `hibernate.dialect` | Tells Hibernate which SQL dialect to generate |
| `hibernate.show_sql` | Prints generated SQL to the console |
| `format_sql` | Pretty-prints the SQL output |

> **Tip**: If you name your config file something other than `hibernate.cfg.xml`, pass the filename explicitly:
> ```java
> configuration.configure("my-custom-config.xml");
> ```

> **⚠️ Common Mistake**: Make sure the XML namespace is `http://www.hibernate.org/xsd/orm/cfg` (with **xsd**). Using `csd` instead of `xsd` will cause: `Cannot find the declaration of element 'hibernate-configuration'`.

### Updated code

```java
Configuration configuration = new Configuration();
configuration.configure(); // Loads hibernate.cfg.xml from classpath

SessionFactory factory = configuration.buildSessionFactory();

Session session = factory.openSession();
session.persist(user);
```

---

## 8. Registering the Entity Class

### ❌ Error: Unknown entity type

Running the code from Step 7:

```
org.hibernate.UnknownEntityTypeException: Unknown entity type 'in.ganeshpandey.hibernate.users.Users'
```

Or possibly:

```
Unable to locate persister
```

### 💡 Why?

We created a `Users` class and defined all its properties, but **Hibernate has no idea this class exists**. There might be dozens of classes in our project — we need to explicitly tell Hibernate which ones it should manage.

### ✅ Fix: Register the class with `addAnnotatedClass()`

```java
Configuration configuration = new Configuration();
configuration.addAnnotatedClass(Users.class); // 👈 Register entity
configuration.configure("hibernate.cfg.xml");

SessionFactory factory = configuration.buildSessionFactory();

Session session = factory.openSession();
session.persist(user);
```

> **Note**: By default, `configure()` looks for `hibernate.cfg.xml`. We've passed the name explicitly here just to demonstrate that you can. Both `configure()` and `configure("hibernate.cfg.xml")` work the same way when using the default filename.

---

## 9. Adding `@Entity` Annotation

### ❌ Error: Same error persists

Even after calling `addAnnotatedClass()`, you still get:

```
Unknown entity type 'in.ganeshpandey.hibernate.users.Users'
```

### 💡 Why?

We registered the class using `addAnnotatedClass()`, which means Hibernate expects the class to have a **Hibernate/JPA annotation** marking it as an entity. Without `@Entity`, Hibernate doesn't recognize it as a managed entity.

### ✅ Fix: Add `@Entity` to the class

```java
import jakarta.persistence.Entity;

@Entity // 👈 Marks this class as a JPA entity
public class Users {
    private Long id;
    private String name;
    private String email;
    private String password;
    private String address;

    // ... constructors, getters, setters
}
```

> **Notice**: The `@Entity` annotation comes from `jakarta.persistence`, not from Hibernate. This means it's a **JPA standard annotation** — your entity class is portable across ORM implementations.

---

## 10. Adding `@Id` — The Primary Key

### ❌ Error: No identifier

```
org.hibernate.AnnotationException: Entity 'in.ganeshpandey.hibernate.users.Users' has no identifier
(every '@Entity' class must declare or inherit at least one '@Id' or '@EmbeddedId' property)
```

### 💡 Why?

In relational databases, every table must have a **primary key**. Hibernate enforces this — every entity class must declare at least one field as its identifier.

### ✅ Fix: Add `@Id` to the primary key field

```java
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Users {
    @Id // 👈 Marks this field as the primary key
    private Long id;
    private String name;
    private String email;
    private String password;
    private String address;

    // ... constructors, getters, setters
}
```

Now the entity has a primary key. Running the code now will **not produce any errors**... but there's a catch.

---

## 11. Wrapping in a Transaction

### The Silent Bug: Data Not Persisted

After adding `@Entity` and `@Id`, the application runs without errors. The `persist()` call succeeds silently. But if you check your database — **no data was saved!**

### 💡 Why?

In database operations, whenever you perform **write operations** (INSERT, UPDATE, DELETE), they must be wrapped inside a **transaction**. Without a transaction:
- The operation is executed in memory
- But it's never committed to the database

### ✅ Fix: Use `beginTransaction()` and `commit()`

```java
Configuration configuration = new Configuration();
configuration.addAnnotatedClass(Users.class);
configuration.configure("hibernate.cfg.xml");

SessionFactory factory = configuration.buildSessionFactory();

Session session = factory.openSession();
Transaction transaction = session.beginTransaction(); // 👈 Start transaction
session.persist(user);
transaction.commit(); // 👈 Commit — data is actually saved here!
```

**How transactions work:**

```
beginTransaction()  →  perform operations  →  commit()
                                              ↓
                                    Data saved to DB
        
        If something goes wrong:    →  rollback()
                                              ↓
                                    All changes undone
```

> **Key insight**: `Transaction` is an interface (from `org.hibernate`), so you can't instantiate it directly. The `Session.beginTransaction()` method creates one for you.

> **Important**: The `commit()` call is where the data is actually saved to the database. Without it, nothing is persisted.

---

## 12. Reserved Keywords — `User` in PostgreSQL

### ❌ Error: Syntax error at or near "User"

```
org.hibernate.exception.SQLGrammarException: could not execute statement
[ERROR: syntax error at or near "User" Position: 13]
[insert into User (address,email,name,password,id) values (?,?,?,?,?)]
```

Or during table creation:

```
ERROR: syntax error at or near "User"
  Position: 19
```

### 💡 Why?

**`user` is a reserved keyword in PostgreSQL.** It refers to the current database user/role. When Hibernate generates SQL like `INSERT INTO User (...)`, PostgreSQL's parser fails because it interprets `User` as the reserved keyword rather than a table name.

By default, Hibernate derives the table name from the **entity name**, which defaults to the **class name**. So a class named `User` → table `User` → conflict with PostgreSQL's reserved word.

### ✅ Fix Options

**Option 1: Rename the class** (simplest — what we did)

```java
@Entity
public class Users { // 👈 "Users" instead of "User"
    // ...
}
```

**Option 2: Use `@Table` to specify a different table name**

```java
@Entity
@Table(name = "users") // 👈 Forces table name to "users"
public class User {
    // ...
}
```

**Option 3: Quote the table name**

```java
@Entity
@Table(name = "\"user\"") // 👈 Quoted identifier
public class User {
    // ...
}
```

**Option 4: Auto-quote all reserved keywords in `hibernate.cfg.xml`**

```xml
<property name="hibernate.auto_quote_keyword">true</property>
```

---

## 13. Auto DDL — Let Hibernate Create Tables

### ❌ Error: Relation does not exist

Even after fixing the reserved keyword issue, you get:

```
ERROR: relation "users" does not exist
```

### 💡 Why?

Hibernate knows how to generate SQL, but it doesn't know that you expect it to **create the table** for you. By default, Hibernate assumes the table already exists in the database.

### ✅ Fix: Add `hibernate.hbm2ddl.auto` property

Add this property to `hibernate.cfg.xml`:

```xml
<property name="hibernate.hbm2ddl.auto">create</property>
```

> **hbm2ddl** stands for **Hibernate Mapping to DDL** (Data Definition Language — `CREATE TABLE`, `ALTER TABLE`, etc.)

### `hbm2ddl.auto` Options

| Value | Behavior |
|---|---|
| `create` | Drops all existing tables and recreates them on every startup |
| `update` | Updates the schema (adds new columns/tables) without dropping existing data |
| `create-drop` | Same as `create`, but also drops tables when the SessionFactory is closed |
| `validate` | Validates the schema against the entities but makes no changes |
| `none` | Does nothing — you manage the schema yourself |

> **⚠️ Warning**: **Never use `create` in production!** It will drop all your tables and data on every application restart. Use `update` or `validate` in production, and manage schema changes with migration tools like **Flyway** or **Liquibase**.

### Final `hibernate.cfg.xml`

```xml
<hibernate-configuration xmlns="http://www.hibernate.org/xsd/orm/cfg">
    <session-factory>
        <property name="hibernate.connection.driver_class">org.postgresql.Driver</property>
        <property name="hibernate.connection.url">jdbc:postgresql://localhost:5432/gdb</property>
        <property name="hibernate.connection.username">postgres</property>
        <property name="hibernate.connection.password">postgres</property>
        <property name="hibernate.dialect">org.hibernate.dialect.PostgreSQLDialect</property>
        <property name="hibernate.hbm2ddl.auto">update</property>
        <property name="hibernate.show_sql">true</property>
        <property name="format_sql">true</property>
    </session-factory>
</hibernate-configuration>
```

### ✅ Working Code — Persisting a User

```java
Configuration configuration = new Configuration();
configuration.addAnnotatedClass(Users.class);
configuration.configure("hibernate.cfg.xml");

SessionFactory factory = configuration.buildSessionFactory();

Session session = factory.openSession();
Transaction transaction = session.beginTransaction();
session.persist(user);
transaction.commit();
```

**Run the application now — the table is created and the record is saved! 🎉**

---

## 14. Updating Records with `merge()`

Now that we can insert records, let's learn how to **update** them.

### Using `session.merge()`

The `merge()` method does a smart **upsert** (update or insert):
- If a record with the given ID **exists** → it updates the record
- If a record with the given ID **does not exist** → it inserts a new record

```java
Users user = new Users();
user.setId(3L);
user.setName("Ganesh");
user.setEmail("updatedEmail@gmail.com");
// Note: password and address are NOT set

Configuration configuration = new Configuration();
configuration.addAnnotatedClass(Users.class);
configuration.configure("hibernate.cfg.xml");

SessionFactory factory = configuration.buildSessionFactory();

Session session = factory.openSession();
Transaction transaction = session.beginTransaction();
session.merge(user); // 👈 Updates if exists, inserts if not
transaction.commit();
```

> **⚠️ Important**: If you do not set a value for a field, `merge()` will set it to `null` in the database. This is because `merge()` replaces the **entire** record with the state of the passed object. Fields you don't set default to `null`.

### `persist()` vs `merge()` — Quick Comparison

| Aspect | `persist()` | `merge()` |
|---|---|---|
| **New record** | Inserts it | Inserts it |
| **Existing record (same ID)** | Throws exception | Updates it |
| **Return value** | `void` | Returns the managed entity |
| **Detached entities** | Cannot handle | Can handle (re-attaches) |

---

## 15. Fetching Records — No Transaction Needed

When **reading** data from the database, you do **not** need a transaction. Transactions are only required for write operations (INSERT, UPDATE, DELETE).

### Fetching by ID

```java
Configuration configuration = new Configuration();
configuration.addAnnotatedClass(Users.class);
configuration.configure("hibernate.cfg.xml");

SessionFactory factory = configuration.buildSessionFactory();

Session session = factory.openSession();

// No transaction needed for reads!
Users fetchedUser = session.get(Users.class, 1L); // 👈 Fetch by primary key

if (fetchedUser != null) {
    System.out.println("Name: " + fetchedUser.getName());
    System.out.println("Email: " + fetchedUser.getEmail());
} else {
    System.out.println("User not found!");
}
```

> The `session.get()` method takes the **entity class** and the **primary key value**, and returns the entity object or `null` if not found.

---

## 16. Key Concepts & Best Practices

### Session vs SessionFactory

| Aspect | Session | SessionFactory |
|---|---|---|
| **Weight** | Lightweight | Heavyweight |
| **Lifecycle** | Short-lived — open per operation, then close | Long-lived — one per application |
| **Thread safety** | NOT thread-safe | Thread-safe |
| **Creation** | Cheap to create/destroy | Expensive to create (loads resources, metadata) |

```java
// ✅ Good practice: One SessionFactory, many Sessions
SessionFactory factory = configuration.buildSessionFactory(); // Once

// For each operation:
Session session = factory.openSession();     // Open
// ... do work ...
session.close();                              // Close

// Or use try-with-resources:
try (Session session = factory.openSession()) {
    // ... do work ...
}
```

> **Best practice**: Create the `SessionFactory` **once** at application startup and reuse it. If you forget to close it, use **try-with-resources** to ensure automatic cleanup.

### Transaction Rules

- **Read operations** (`session.get()`, queries) → No transaction needed
- **Write operations** (`persist()`, `merge()`, `remove()`) → Must be wrapped in a transaction

```java
// READ — no transaction
Session session = factory.openSession();
Users user = session.get(Users.class, 1L);

// WRITE — transaction required
Session session = factory.openSession();
Transaction tx = session.beginTransaction();
session.persist(user);
tx.commit();
```

---

## 17. Customizing Table and Column Names

Hibernate automatically derives names from your Java code:
- **Table name** ← Entity name ← Class name
- **Column names** ← Field names

You can customize these using annotations.

### Changing the Table Name

**Option 1: Via `@Entity(name = "...")`**

```java
@Entity(name = "user_table")
public class Users {
    // Table name becomes "user_table"
}
```

> **⚠️ Caution**: Changing the entity name via `@Entity(name=...)` also changes the name used in **HQL** (Hibernate Query Language). In HQL, you query using entity names, not table names. An entity class `Users` with entity name `user_table` might create confusion when writing HQL queries.

**Option 2: Via `@Table(name = "...")` (Recommended)**

```java
@Entity
@Table(name = "user_table")
public class Users {
    // Table name becomes "user_table"
    // Entity name remains "Users" (used in HQL)
}
```

> **Recommended**: Use `@Table(name=...)` to change table names. This only changes the database table name and leaves the entity name (used in HQL) untouched.

### Changing Column Names

Use the `@Column` annotation:

```java
import jakarta.persistence.Column;

@Entity
@Table(name = "app_users")
public class Users {
    @Id
    private Long id;

    @Column(name = "full_name")
    private String name; // Maps to column "full_name" instead of "name"

    @Column(name = "email_address", nullable = false, unique = true)
    private String email; // "email_address", must not be null, must be unique

    @Column(length = 100)
    private String password; // Column type will be VARCHAR(100)

    private String address; // Column name defaults to "address"
}
```

### How Name Derivation Works

```
Class Name: Users
    ↓
Entity Name: Users  (override with @Entity(name="..."))
    ↓
Table Name: Users   (override with @Table(name="..."))

Field Name: email
    ↓
Column Name: email  (override with @Column(name="..."))
```

---

## Running the Examples

The project includes a `HibernateExamples` class with separate methods for each operation.

You can call any of these methods from `HibernateApplication.main()`:

```java
public static void main(String[] args) {
    SpringApplication.run(HibernateApplication.class, args);

    // Uncomment the example you want to run:
    HibernateExamples.persistUser();    // Insert a new user
    // HibernateExamples.fetchUser();   // Fetch a user by ID
    // HibernateExamples.mergeUser();   // Update/upsert a user
    // HibernateExamples.deleteUser();  // Delete a user
}
```

See `HibernateExamples.java` for the full implementation of each method.

---

## Summary of the Journey

| Step | What You Did | Error | Root Cause | Fix |
|---|---|---|---|---|
| 1 | `session.save(user)` | Method not found | `save()` removed in Hibernate 7.x | Use `persist()` |
| 2 | `configuration.buildSessionFactory()` | Unable to determine dialect | No database config provided | Call `configure()` |
| 3 | `configuration.configure()` | Could not locate cfg.xml | No config file exists | Create `hibernate.cfg.xml` |
| 4 | `session.persist(user)` | Unknown entity type | Entity not registered | Use `addAnnotatedClass()` |
| 5 | `addAnnotatedClass()` | Still unknown entity | Class lacks annotation | Add `@Entity` |
| 6 | `@Entity` on class | No identifier | No primary key | Add `@Id` |
| 7 | `persist()` runs | Data not saved | No transaction | Wrap in `beginTransaction()` + `commit()` |
| 8 | With transaction | Syntax error at "User" | PostgreSQL reserved keyword | Rename class to `Users` |
| 9 | With `Users` class | Relation does not exist | Table not created | Add `hbm2ddl.auto=create` |
| 10 | Everything works! | ✅ No error | — | 🎉 |
