# Virtual Scroll Access System (VSAS)

A web-based document management system for uploading, organizing, and accessing PDF scrolls with role-based user authentication and administrative controls.

## Team Members
- ahan0638 ~ Allegra Handa Robles
- smod0242 ~ Siya Modi
- bsal0437 ~ Bhakthi Salimath
- ttra0551 ~ Charlie Tran

## 📋 Table of Contents
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Usage](#usage)
- [Database](#database)
- [Testing](#testing)
- [API Endpoints](#api-endpoints)
- [User Roles & Permissions](#user-roles--permissions)
- [Contributing](#contributing)

## ✨ Features

### Core Functionality
- **Document Management**: Upload, view, download, and organize PDF scrolls
- **User Authentication**: Secure login system with BCrypt password hashing
- **Role-Based Access**: Different permissions for admins, registered users, and guests
- **Search & Filtering**: Advanced search and filtering of documents
- **Statistics Dashboard**: Comprehensive analytics for administrators

### User Features
- **Guest Access**: Browse and download public scrolls without registration
- **User Registration**: Create accounts to upload and manage personal scrolls
- **Admin Panel**: Full system administration and user management
- **Profile Management**: Update personal information and preferences
- **Download Tracking**: Monitor document access statistics

## 🛠 Technology Stack

- **Language**: Java 21
- **Build Tool**: Gradle
- **Database**: SQLite
- **Web Server**: Custom HTTP server implementation
- **Security**: BCrypt password hashing
- **Testing**: JUnit 4 with JaCoCo code coverage
- **CI/CD**: Jenkins pipeline
- **Frontend**: HTML templates with CSS

## 📋 Prerequisites

- **Java 21** or higher
- **Gradle** (wrapper included)
- **SQLite** (automatically managed)

## 🚀 Installation

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd A2-T29-01
   ```

2. **Build the project**:
   ```bash
   ./gradlew build
   ```

3. **Initialize the database**:
   The database is automatically created and initialized when the server starts.

## 🎯 Usage

### Starting the Application

```bash
./gradlew run
```

The server will start on `http://localhost:8081`

### Default Admin Account

- **Username**: `admin`
- **Password**: `admin123`
- **Email**: `admin@test.com`

### Reset Admin Password

If you need to reset the admin password:

```bash
./gradlew resetAdminPassword --args="admin newpassword"
```

## 🗄 Database

### Schema Overview

The application uses SQLite with the following main tables:

- **users**: User accounts with authentication and profile information
- **scrolls**: PDF documents with metadata
- **stats**: Download statistics and analytics

### Database File
- Location: `vsas.db`
- Automatically created on first run
- Contains default admin and user accounts

### Default Accounts

| Username | Password | Role | Email |
|----------|----------|------|-------|
| admin | admin123 | Administrator | admin@test.com |
| user | user.12345 | Regular User | user@gmail.com |

## 🧪 Testing

### Run All Tests
```bash
./gradlew test
```

### Generate Test Coverage Report
```bash
./gradlew jacocoTestReport
```

The coverage report will be generated in `build/reports/jacoco/test/html/index.html`

### Test Coverage Requirements
- Minimum coverage: 75%
- Reports: HTML, XML formats

## 🌐 API Endpoints

The application provides the following main functionality:

### Authentication
- `GET /login` - Login page
- `POST /login` - Process login
- `GET /signup` - Registration page
- `POST /signup` - Process registration
- `POST /logout` - Logout

### Guest Access
- `GET /` - Home page
- `GET /guest/dashboard` - Guest dashboard
- `GET /guest/view-all-scrolls` - Browse all scrolls
- `GET /guest/scroll-preview?id={id}` - Preview scroll

### User Access (Logged In)
- `GET /logged/dashboard` - User dashboard
- `GET /logged/view-all-scrolls` - Browse all scrolls
- `GET /logged/my-scrolls` - User's uploaded scrolls
- `POST /logged/upload` - Upload new scroll
- `POST /logged/delete?id={id}` - Delete user's scroll
- `GET /logged/profile` - User profile management

### Admin Access
- `GET /admin/dashboard` - Admin dashboard
- `GET /admin/view-all-scrolls` - All scrolls (admin view)
- `GET /admin/my-scrolls` - Admin's scrolls
- `GET /admin/user-management` - User management
- `GET /admin/statistics` - System statistics
- `POST /admin/upload` - Admin upload
- `POST /admin/update-user-type` - Change user roles

## 👥 User Roles & Permissions

### Guest Users
- Browse and download public scrolls
- No account required
- Limited access to system features

### Regular Users
- All guest permissions
- Upload personal scrolls
- Manage own profile and documents
- View personal statistics

### Administrators
- All user permissions
- Manage all users and documents
- Access system-wide statistics
- Upload scrolls on behalf of others
- Change user roles and permissions

## 🤝 Contributing

1. **Fork the repository**
2. **Create a feature branch**: `git checkout -b feature/your-feature`
3. **Make your changes**
4. **Run tests**: `./gradlew test`
5. **Ensure coverage**: `./gradlew jacocoTestReport`
6. **Commit changes**: `git commit -am 'Add your feature'`
7. **Push to branch**: `git push origin feature/your-feature`
8. **Create a Pull Request**

### Code Style
- Follow Java naming conventions
- Maintain test coverage above 75%
- Use meaningful commit messages
- Document new features in this README

## 📊 Project Structure

```
A2-T29-01/
├── src/main/java/           # Java source files
│   ├── Database.java        # Database operations
│   ├── Web_Server.java      # Main server application
│   ├── Password.java        # Password utilities
│   └── [Controller classes] # Request handlers
├── src/test/java/           # Test files
├── resources/               # Application resources
├── static/                  # Static web assets
├── uploads/                 # Uploaded PDF files
├── build.gradle             # Build configuration
├── Jenkinsfile              # CI/CD pipeline
└── README.md               # This file
```

## 🔧 Development Notes

- **Port**: Server runs on port 8081
- **Database**: SQLite file `vsas.db` in project root
- **Uploads**: PDF files stored in `uploads/` directory
- **Templates**: HTML templates in `archive/resources/templates/`
- **Java Version**: Requires Java 21 for compilation and runtime

## 📄 License

This project is developed as part of a university assignment. Please refer to your course guidelines for usage permissions.
