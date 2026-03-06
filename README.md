# 📜 Virtual Scroll Access System (VSAS) — Java/Gradle Web App

![Java](https://img.shields.io/badge/Java-21-blue)
![Gradle](https://img.shields.io/badge/Gradle-wrapper-green)
![SQLite](https://img.shields.io/badge/SQLite-3-lightblue)
![Platform](https://img.shields.io/badge/Platform-macOS%20%7C%20Windows%20%7C%20Linux-lightgrey)

A web-based **document management system** for uploading, organizing, and accessing PDF scrolls with **role-based authentication** and administrative controls.

---

## ✨ Features

- **Document Management** — Upload, view, download, and organize PDF scrolls
- **User Authentication** — Secure login with BCrypt password hashing
- **Role-Based Access** — Different permissions for admins, users, and guests
- **Search & Filtering** — Advanced search and filtering of documents
- **Statistics Dashboard** — Analytics for administrators
- **Guest Access** — Browse and download public scrolls without registration
- **User Registration** — Create accounts to upload and manage personal scrolls
- **Admin Panel** — Full system administration and user management
- **Profile Management** — Update personal information and preferences
- **Download Tracking** — Monitor document access statistics

---

## ✅ Versions (Important)

This project is built and tested with:

| Component | Version |
|---|---|
| **Java** | **21** or higher |
| **Gradle** | wrapper (included) |
| **SQLite** | managed automatically |

The database is created and initialized when the server starts — no separate setup required.

---

## 📁 Project Structure (as in this repo)

```
Virtual-Scroll-Access-System-VSAS-/
├── src/
│   ├── main/java/
│   │   ├── Database.java
│   │   ├── Web_Server.java
│   │   ├── Password.java
│   │   ├── Login_Page.java
│   │   ├── Signup_Page.java
│   │   ├── ResetAdminPassword.java
│   │   ├── Admin_BrowseScrolls.java
│   │   ├── Admin_Dashboard.java
│   │   ├── Admin_MyScrolls.java
│   │   ├── Admin_Profile.java
│   │   ├── Admin_ScrollStatistics.java
│   │   ├── Admin_UploadScrolls.java
│   │   ├── Admin_UserList.java
│   │   ├── Guest_Dashboard.java
│   │   ├── Guest_ScrollPreview.java
│   │   ├── Guest_ViewAllScrolls.java
│   │   ├── Logged_BrowseScrolls.java
│   │   ├── Logged_Dashboard.java
│   │   ├── Logged_DeleteScroll.java
│   │   ├── Logged_MyScrolls.java
│   │   ├── Logged_Profile.java
│   │   ├── Logged_ScrollPreview.java
│   │   └── Logged_UploadScrolls.java
│   └── test/
│       ├── java/
│       │   ├── AdminDashboardAndUploadTest.java
│       │   ├── AdminScrollStatisticsTest.java
│       │   ├── AdminUserListTest.java
│       │   ├── DatabaseTest.java
│       │   ├── GuestViewAllScrollsTest.java
│       │   ├── LoggedBrowseScrollsTest.java
│       │   ├── LoggedDashboardTest.java
│       │   ├── LoggedDeleteScrollTest.java
│       │   ├── PageRenderSmokeTest.java
│       │   ├── PasswordTest.java
│       │   ├── UploadPagesTest.java
│       │   ├── WebServerAdditionalTest.java
│       │   ├── WebServerComprehensiveTest.java
│       │   ├── WebServerLowCoverageTest.java
│       │   ├── WebServerRoutingTest.java
│       │   └── WebServerUtilityTest.java
│       └── LoginPage
├── archive/
│   ├── java/
│   │   ├── controller/
│   │   │   ├── AdminController.java
│   │   │   ├── AuthController.java
│   │   │   ├── GuestController.java
│   │   │   ├── UserController.java
│   │   │   └── VsasApplication.java
│   │   ├── model/
│   │   │   └── Scroll.java
│   │   └── service/
│   │       └── ScrollService.java
│   └── resources/
│       ├── application.yml
│       └── templates/
│           ├── admindashboard.html
│           ├── adminstats.html
│           ├── adminuploadscrolls.html
│           ├── adminusermanagement.html
│           ├── adminviewallscrolls.html
│           ├── adminviewmyscrolls.html
│           ├── guestdashboard.html
│           ├── guestviewallscrolls.html
│           ├── index.html
│           ├── loggeddashboard.html
│           ├── loggeduploadscrolls.html
│           ├── loggedviewallscrolls.html
│           ├── loggedviewmyscrolls.html
│           ├── login.html
├── gradle/
│   ├── wrapper/
│   │   ├── gradle-wrapper.jar
│   │   └── gradle-wrapper.properties
│   └── gradlew.bat
├── static/
│   ├── 1.png
│   ├── 2.png
│   ├── 3.png
│   ├── 4.png
│   └── 5.png
├── uploads/                 # PDFs; created at runtime
├── .gitignore
├── build.gradle
├── gradlew
├── Jenkinsfile
├── README.md
├── sqlite-jdbc.jar
└── vsas.db                  # created on first run
```

> Note: `build/` and `.gradle/` are generated locally and **should not be committed**.

---

## 🚀 Quick Start (Mac / Linux)

### 1) Clone and enter the project

```bash
git clone <repository-url>
cd Virtual-Scroll-Access-System-VSAS-
```

### 2) Build the project

```bash
./gradlew build
```

### 3) Run the server

```bash
./gradlew run
```

The server starts on **http://localhost:8081**

---

## 🪟 Quick Start (Windows)

```bat
git clone <repository-url>
cd Virtual-Scroll-Access-System-VSAS-
gradlew.bat build
gradlew.bat run
```

---

## 🎯 Usage

### Default admin account

| Username | Password | Email |
|----------|----------|--------|
| admin | admin123 | admin@test.com |

### Reset admin password

```bash
./gradlew resetAdminPassword --args="admin newpassword"
```

---

## 🗄 Database

### Schema overview

- **users** — User accounts, authentication, profile information
- **scrolls** — PDF documents and metadata
- **stats** — Download statistics and analytics

### Database file

- **Location:** `vsas.db` (project root, created on first run)
- **Default accounts:** included (admin + sample user)

| Username | Password | Role | Email |
|----------|----------|------|-------|
| admin | admin123 | Administrator | admin@test.com |
| user | user.12345 | Regular User | user@gmail.com |

---

## 🌐 API Endpoints

### Authentication

- `GET /login` — Login page  
- `POST /login` — Process login  
- `GET /signup` — Registration page  
- `POST /signup` — Process registration  
- `POST /logout` — Logout  

### Guest

- `GET /` — Home  
- `GET /guest/dashboard` — Guest dashboard  
- `GET /guest/view-all-scrolls` — Browse scrolls  
- `GET /guest/scroll-preview?id={id}` — Preview scroll  

### Logged-in users

- `GET /logged/dashboard` — User dashboard  
- `GET /logged/view-all-scrolls` — Browse scrolls  
- `GET /logged/my-scrolls` — User's scrolls  
- `POST /logged/upload` — Upload scroll  
- `POST /logged/delete?id={id}` — Delete own scroll  
- `GET /logged/profile` — Profile management  

### Admin

- `GET /admin/dashboard` — Admin dashboard  
- `GET /admin/view-all-scrolls` — All scrolls  
- `GET /admin/my-scrolls` — Admin's scrolls  
- `GET /admin/user-management` — User management  
- `GET /admin/statistics` — System statistics  
- `POST /admin/upload` — Admin upload  
- `POST /admin/update-user-type` — Change user roles  

---

## 👥 User Roles & Permissions

**Guest** — Browse and download public scrolls; no account required.  

**Regular user** — Guest permissions + upload scrolls, manage own profile and documents, view personal statistics.  

**Administrator** — All user permissions + manage all users and documents, system-wide statistics, upload on behalf of others, change roles.  

---

## 🏗️ Architecture (Technical)

### `Database.java`

- SQLite connection and init
- User and scroll CRUD
- Stats and profile queries

### `Web_Server.java`

- Custom HTTP server (port 8081)
- Request routing and handlers
- Auth, static files, PDF serve
- Cookie/session handling

### `Password.java`

- BCrypt hashing and verification

### Controller / page classes

- `Login_Page`, `Signup_Page` — Auth UI
- `Admin_*`, `Logged_*`, `Guest_*` — Role-specific dashboards, browse, upload, profile, etc.

---

## 🧪 Tests

Tests live under:

```
src/test/java/
```

Run all tests:

```bash
./gradlew test
```

Generate JaCoCo coverage:

```bash
./gradlew jacocoTestReport
```

Report: `build/reports/jacoco/test/html/index.html`  
**Minimum coverage:** 75% (HTML + XML reports)

---

## 🧯 Troubleshooting (Common Fixes)

### 1) Port 8081 already in use

Another process is using the port. Stop it or change the server port in code.

### 2) `Permission denied` running `./gradlew`

```bash
chmod +x gradlew
./gradlew run
```

### 3) Database locked or corrupted

Remove `vsas.db` and restart the server; it will be recreated with default data.

### 4) Gradle or JDK mismatch

Use the **included wrapper** (`./gradlew` or `gradlew.bat`), not a global `gradle` install, so the project uses the correct Gradle and Java version.

---

## 🤝 Contributing

1. Fork the repository  
2. Create a feature branch: `git checkout -b feature/your-feature`  
3. Make your changes  
4. Run tests: `./gradlew test` and `./gradlew jacocoTestReport`  
5. Commit and push  
6. Open a Pull Request  

**Code style:** Java naming conventions, keep coverage ≥ 75%, document new features in this README.

---

## 👩‍💻 Authors

- **ahan0638** — Allegra Handa Robles  
- **smod0242** — Siya Modi  
- **bsal0437** — Bhakthi Salimath  
- **ttra0551** — Charlie Tran  

University group assignment.

---

## 📄 License

This project was developed as part of a university assignment. Please refer to your course guidelines for usage permissions.
