# Mini Billing CLI (Java + PostgreSQL)

A straightforward command-line billing application built with core Java, plain JDBC, and PostgreSQL.

I built this without any UI, Spring Boot, or ORM (like Hibernate/JPA) on purpose—the goal was to practice writing real SQL queries, managing relational tables directly in `psql`, and wiring everything together through raw JDBC.

minibilling.java is the main code file
Also completed in python(psql) But I need to go through it once.
used psycopg to connect to psql.
wrote queries inside function itself in py file, Unlike this java loaded from queries.sql file
Just created a function for calculating Invoice, need to make more effective
Any suggestions would be helpful
## Project Structure

```text
billing-app/
-minibilling.java        # Main CLI application (Java 8+ compatible)
-queries.sql             # Named SQL queries loaded by Java via JDBC
-postgresql-42.x.x.jar   # PostgreSQL JDBC driver (downloaded separately)
