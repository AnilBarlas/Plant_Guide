# 🌿 Plant Guide Management System

A Java-based desktop application built with Java Swing and SQLite. The **Plant Guide Management System** is designed to manage, search, and export botanical data. It features a robust role-based access control (RBAC) system, dividing functionalities between **Administrators** and **Regular Users**.

## ✨ Features

### 🔐 Authentication System
* Secure Login and Registration system.
* Password length validation (minimum 5 characters) and visibility toggle.
* Role assignment (Admin / Regular User).

### 🛡️ Admin Panel
* **Plant Management:** Add, Update, Delete, Search, and View details of different plant types (Vascular and Non-Vascular).
* **User Management:** Add, Update, Delete, Search, and View registered users.
* **Export Data:** Export specific plant details or a list of all plants/users to `.txt` files for reporting.

### 👤 Regular User Panel
* **Explore Plants:** View the complete list of available plants.
* **Search & Filter:** Search for specific plants by name or scientific name.
* **View Details:** Read in-depth botanical information (e.g., water needs, reproduction types, endangered status).
* **Export Data:** Save selected plant details or the entire plant list to a `.txt` file.
* **Account Settings:** Update personal profile details and password.

## 🛠️ Tech Stack & Concepts
* **Language:** Java
* **GUI Framework:** Java Swing (`javax.swing`, `java.awt`)
* **Database:** SQLite (JDBC)
* **Design Patterns & OOP:**
  * Inheritance & Polymorphism (e.g., `Plant` -> `VascularPlant` / `NonVascularPlant`)
  * Abstraction (e.g., Abstract `User` class extended by `Admin` and `RegularUser`)
  * Singleton Pattern (Used in the `Database` connection class)
  * File I/O Operations

## 📂 Project Structure

```text
src/
├── database/     # SQLite Database connection and queries
├── file/         # File operations for exporting data to .txt
├── frames/       # GUI components (Login, Register, Admin, User frames)
├── plants/       # Plant models and hierarchy (Vascular, NonVascular)
└── users/        # User models and hierarchy (Admin, RegularUser)
