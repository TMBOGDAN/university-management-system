# ProiectPAo

Simple Java console application for managing a university catalog system.

## Features

- User login with PostgreSQL database authentication
- Admin actions:
  - add students
  - add teachers
  - view students
  - view teachers
  - delete students
- Teacher actions:
  - assign grades
  - modify grades
  - delete grades
- Student actions:
  - view grades and average
- Action logging in `actions.csv`

## Project Structure

- `src/main` - application entry point, menu, database config, utilities
- `src/actions` - role-based menu actions
- `src/model` - data models
- `lib` - JDBC drivers
- `database_schema.sql` - database schema

## Requirements

- Java JDK 8 or newer
- PostgreSQL

## Setup

1. Create a PostgreSQL database named `CatalogDB`.
2. Run the SQL script from `database_schema.sql`.
3. Update database credentials in `src/main/DatabaseConfig.java` if needed.
4. Make sure the JDBC libraries from `lib/` are available in your classpath.

## Run

Compile:

```bash
javac -cp "lib/*;src" src/main/App.java
```

Run:

```bash
java -cp "lib/*;src" main.App
```

## Notes

- The application runs in the terminal.
- Users see different actions depending on their role: admin, teacher, or student.
