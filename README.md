# Gym CRM - Hibernate

A gym management application written as an EPAM training task. It stores trainees,
trainers and trainings in PostgreSQL using plain Hibernate, without Spring.

## Features

- Create and update trainee and trainer profiles, with generated usernames
- Log in, change password, activate or deactivate a profile
- Passwords are stored as salted PBKDF2 hashes
- Assign trainers to a trainee and list the trainers who are not assigned yet
- Add trainings and filter them by date, name and training type

## Technology

Java 17, Hibernate 6, PostgreSQL, SLF4J with Logback, JUnit 5, Maven

## Data model

- `Trainee` and `Trainer` each have one `User` (one-to-one)
- `Trainee` and `Trainer` are linked many-to-many
- `Training` belongs to one trainee, one trainer and one `TrainingType`

## Run

1. Create a PostgreSQL database named `gymcrm`.
2. Check the username and password in `src/main/resources/hibernate.cfg.xml`.
3. Run `org.example.Main` from your IDE. Tables are created automatically.

Passwords saved by an older version were plain text and no longer work. Start with
an empty database.

## Tests

The tests check the service layer with in-memory DAOs, so they need no database.

```bash
mvn test
```
