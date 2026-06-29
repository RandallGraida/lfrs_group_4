# Database Schema: Lost and Found Reporting System (LFRS)

This document contains the database schema for the LFRS application, implemented using SQLite.

## Deterministic Seed Data

Fresh SQLite and PostgreSQL databases receive 9 users, 5 categories, 10 original
items, 651 generated historical items, and 10 archived high-value record
snapshots. Archived seeds use reserved `original_item_id` values `900001` through
`900010`; initialization inserts missing snapshots but never overwrites an
existing archive with the same original item ID.

## DBML (Database Markup Language)
Use this code in [dbdiagram.io](https://dbdiagram.io) to generate a visual Entity-Relationship (ER) diagram.

```dbml
Table users {
  id integer [primary key, increment]
  name varchar
  email varchar [unique]
  password varchar
  role varchar // "Standard User", "Administrator"
  student_no varchar
  program varchar
  section varchar
}

Table categories {
  id integer [primary key, increment]
  category_name varchar // "Electronics", "Wallets", "Documents"
}

Table items {
  id integer [primary key, increment]
  description text
  image_path varchar
  date_reported timestamp [default: `now()`]
  status varchar // "Lost", "Found", "Claimed"
  location varchar // e.g., "Library", "Canteen"
  category_id integer
  reporter_id integer
  is_high_value boolean // Required for newly registered lost items
}

Table archived_items {
  id integer [primary key, increment]
  original_item_id integer [unique]
  title varchar
  description text
  image_path varchar
  date_reported timestamp
  status varchar
  location varchar
  category_name varchar
  reporter_name varchar
  is_high_value boolean
  archived_at timestamp
}

Table claimants {
  id integer [primary key, increment]
  name varchar
  id_number varchar // Verification detail
}

Table claims {
  id integer [primary key, increment]
  item_id integer
  claimant_id integer
  claim_date timestamp [default: `now()`]
}

// Relationships
Ref: items.category_id > categories.id // Many items belong to one category
Ref: items.reporter_id > users.id     // Many items reported by one user
Ref: claims.item_id > items.id         // Many claims can be made for one item
Ref: claims.claimant_id > claimants.id // Many claims can be made by one claimant
```

## SQLite Implementation Scripts
The following SQL commands are used to initialize the SQLite database. Note the use of `INSERT OR REPLACE` in seeding scripts to maintain referential integrity.

```sql
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    role TEXT DEFAULT 'Standard User',
    student_no TEXT,
    program TEXT,
    section TEXT,
    avatar_path TEXT
);

CREATE TABLE IF NOT EXISTS categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    category_name TEXT UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    image_path TEXT,
    date_reported DATETIME DEFAULT CURRENT_TIMESTAMP,
    status TEXT NOT NULL, -- "Lost", "Found", "Claimed"
    location TEXT,
    category_id INTEGER,
    reporter_id INTEGER,
    FOREIGN KEY (category_id) REFERENCES categories (id),
    FOREIGN KEY (reporter_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS claimants (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    id_number TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS claims (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    item_id INTEGER,
    claimant_id INTEGER,
    claim_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (item_id) REFERENCES items (id),
    FOREIGN KEY (claimant_id) REFERENCES claimants (id)
);
```

---

## 🔀 PostgreSQL Dialect Compatibility

For production deployment on Railway, the system dynamically translates the database schema using compatible DDL structures. The core difference lies in key generation and auto-increment mechanisms:

| Data Type / Constraint | SQLite Syntax | PostgreSQL Syntax (Railway) |
| :--- | :--- | :--- |
| **Auto-Incrementing Key** | `INTEGER PRIMARY KEY AUTOINCREMENT` | `SERIAL PRIMARY KEY` |
| **Default Timestamps** | `DATETIME DEFAULT CURRENT_TIMESTAMP` | `TIMESTAMP DEFAULT CURRENT_TIMESTAMP` |
| **Text Columns** | `TEXT` | `TEXT` / `VARCHAR` |
| **Foreign Key Enforcement** | Requires `PRAGMA foreign_keys = ON` | Handled natively by PostgreSQL server |
