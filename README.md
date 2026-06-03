# Proiect PAO - Catalog Studenti

Aplicatie Java de consola pentru gestionarea unui catalog universitar, cu roluri pentru admin, profesori si studenti.

## Cerinte

- Java 17
- PostgreSQL
- Driver PostgreSQL JDBC inclus in `lib/postgresql-42.7.1.jar`

## Setup baza de date

1. Creeaza baza de date in PostgreSQL:

```sql
CREATE DATABASE "CatalogDb";
```

2. Conecteaza-te la baza `CatalogDb`.
3. Ruleaza scriptul `database_schema.sql`.

Scriptul recreeaza tabelele si adauga date demo:

- 1 admin
- 5 studenti
- 3 profesori
- discipline, inscrieri si note

## Configurare conexiune

Aplicatia citeste configurarea din variabile de mediu:

- `DB_URL`, implicit `jdbc:postgresql://localhost:5432/CatalogDb`
- `DB_USER`, implicit `postgres`
- `DB_PASS`, implicit gol

Exemplu PowerShell:

```powershell
$env:DB_PASS = "parola_ta_postgres"
```

## Build si rulare

Din folderul proiectului:

```powershell
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& 'C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot\bin\javac.exe' --release 17 -cp 'lib\postgresql-42.7.1.jar' -d bin $sources
& 'C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot\bin\java.exe' -cp 'bin;lib\postgresql-42.7.1.jar' main.App
```

## Conturi demo

```text
Admin:   admin@gmail.com / 123
Teacher: prof.info@gmail.com / 123
Student: matei@student.com / 123
```

## Structura proiectului

- `src/main` - pornirea aplicatiei, meniul consolei, conexiunea la baza de date
- `src/model` - clasele model
- `src/actions` - actiunile disponibile pentru fiecare rol
- `database_schema.sql` - script PostgreSQL pentru recrearea bazei de date
- `lib` - dependinte JDBC locale
