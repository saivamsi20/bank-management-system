# 🏦 SecureBank - Bank Management System

A modern, feature-rich Bank Management System built with **Spring Boot** and **PostgreSQL**. This application provides a complete banking solution with user account management, transactions, and an admin panel.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

## ✨ Features

### User Features
- 🔐 **Secure Authentication** - BCrypt password hashing with Spring Security
- 💰 **Account Management** - View balance, deposit, and withdraw funds
- 📊 **Transaction History** - Complete transaction records with pagination
- 📈 **Dashboard Statistics** - View total deposits, withdrawals, and transaction counts
- 🎨 **Modern UI** - Beautiful, responsive design with glass-morphism effects

### Admin Features
- 👥 **Account Management** - View all user accounts
- 🔒 **Account Control** - Block/unblock user accounts
- 📊 **System Statistics** - Total accounts, active/blocked accounts, total balance
- 📄 **Pagination** - Efficient data display for large datasets

### Security Features
- 🔒 Password encryption using BCrypt
- 🛡️ Spring Security integration
- 🚫 Protected routes with role-based access control
- ✅ Input validation and error handling
- 📝 Comprehensive logging

## 🛠️ Technology Stack

- **Backend:** Spring Boot 3.2.0
- **Database:** PostgreSQL 15+
- **Security:** Spring Security with BCrypt
- **Template Engine:** Thymeleaf
- **Build Tool:** Maven
- **Java Version:** 17
- **ORM:** Hibernate/JPA

## 📋 Prerequisites

Before you begin, ensure you have the following installed:
- Java 17 or higher
- Maven 3.6+
- PostgreSQL 15 or higher
- Git (for cloning the repository)

## 🚀 Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd bank-management-system
```

### 2. Set Up PostgreSQL Database

#### Create Database
```sql
-- Connect to PostgreSQL
psql -U postgres

-- Create database
CREATE DATABASE bank_db;

-- Connect to the database
\c bank_db

-- Run the schema file
\i database-schema.sql
```

Or run the SQL commands directly:
```sql
CREATE DATABASE bank_db;
```

Then execute the `database-schema.sql` file which will:
- Create `accounts` and `transactions` tables
- Set up proper indexes
- Create sample admin and user accounts

### 3. Configure Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/bank_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD_HERE
```

Replace `YOUR_PASSWORD_HERE` with your PostgreSQL password.

### 4. Build the Project
```bash
mvn clean install
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 👤 Default Login Credentials

### Admin Account
- **Email:** admin@bank.com
- **Password:** admin123

### User Account
- **Email:** user@bank.com
- **Password:** user123

**⚠️ Important:** Change these passwords in production!

## 📱 Application Pages

| Page | URL | Access |
|------|-----|--------|
| Login | `/login` | Public |
| Register | `/register` | Public |
| User Dashboard | `/dashboard` | Authenticated Users |
| Transaction History | `/transactions` | Authenticated Users |
| Admin Dashboard | `/admin/dashboard` | Admin Only |

## 🎨 Design Features

The application features a premium banking aesthetic with:
- **Navy Blue & Gold Color Scheme** - Professional and trustworthy
- **Glass-morphism Effects** - Modern, translucent UI elements
- **Smooth Animations** - Enhanced user experience
- **Responsive Design** - Works on all devices
- **Premium Typography** - Playfair Display & Poppins fonts

## 📊 Database Schema

### Accounts Table
```sql
- account_id (BIGSERIAL PRIMARY KEY)
- name (VARCHAR)
- email (VARCHAR UNIQUE)
- password (VARCHAR) - BCrypt hashed
- balance (DECIMAL)
- status (VARCHAR) - ACTIVE/BLOCKED
- role (VARCHAR) - ROLE_USER/ROLE_ADMIN
- created_at (TIMESTAMP)
```

### Transactions Table
```sql
- transaction_id (BIGSERIAL PRIMARY KEY)
- account_id (BIGINT FOREIGN KEY)
- type (VARCHAR) - DEPOSIT/WITHDRAW
- amount (DECIMAL)
- transaction_date (TIMESTAMP)
```

## 🔧 API Endpoints

### Authentication
- `GET /` - Redirect to login
- `GET /login` - Login page
- `POST /login` - Process login
- `GET /register` - Registration page
- `POST /register` - Process registration
- `POST /logout` - Logout user

### User Operations
- `GET /dashboard` - User dashboard
- `POST /deposit` - Deposit money
- `POST /withdraw` - Withdraw money
- `GET /transactions` - Transaction history (paginated)

### Admin Operations
- `GET /admin/dashboard` - Admin panel
- `POST /admin/block/{id}` - Block account
- `POST /admin/unblock/{id}` - Unblock account

## 🧪 Testing

### Manual Testing Checklist

**User Registration:**
- [ ] Register new user
- [ ] Check email validation
- [ ] Check password encryption in database

**Login:**
- [ ] Login with correct credentials
- [ ] Login with wrong password
- [ ] Access dashboard without login

**Transactions:**
- [ ] Deposit money
- [ ] Withdraw money (sufficient balance)
- [ ] Withdraw money (insufficient balance)
- [ ] View transaction history

**Admin:**
- [ ] View all accounts
- [ ] Block user account
- [ ] Unblock user account
- [ ] View statistics

## 🔒 Security Considerations

1. **Password Security:** All passwords are hashed using BCrypt
2. **SQL Injection Protection:** Using JPA with parameterized queries
3. **CSRF Protection:** Enabled in production (disabled for simplicity in dev)
4. **Session Management:** Automatic session timeout
5. **Input Validation:** Server-side validation for all inputs

## 📝 Logging

The application uses SLF4J for logging:
- **Console Logs:** Real-time application activity
- **File Logs:** `bank-app.log` in project root
- **Log Levels:** DEBUG for application, INFO for Spring

## 🚀 Production Deployment

### Before Deploying:

1. **Enable CSRF Protection:**
```java
// In SecurityConfig.java
http.csrf(csrf -> csrf
    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
);
```

2. **Change Default Passwords:**
```sql
-- Update admin password
UPDATE accounts SET password = 'NEW_BCRYPT_HASH' WHERE email = 'admin@bank.com';
```

3. **Update Application Properties:**
```properties
spring.jpa.hibernate.ddl-auto=validate
logging.level.org.springframework.security=INFO
```

4. **Set Strong Database Password**

5. **Use Environment Variables:**
```properties
spring.datasource.password=${DB_PASSWORD}
```

## 🐛 Troubleshooting

### Database Connection Issues
```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Verify database exists
psql -U postgres -l
```

### Port Already in Use
```properties
# Change port in application.properties
server.port=8081
```

### Build Failures
```bash
# Clean and rebuild
mvn clean install -U
```

## 📚 Project Structure

```
bank-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/bank/bankmanagement/
│   │   │   ├── config/          # Security configuration
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── exception/       # Exception handlers
│   │   │   ├── model/           # Entity classes
│   │   │   ├── repository/      # JPA repositories
│   │   │   ├── service/         # Business logic
│   │   │   └── BankManagementSystemApplication.java
│   │   └── resources/
│   │       ├── templates/       # Thymeleaf templates
│   │       └── application.properties
├── database-schema.sql
├── pom.xml
└── README.md
```

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📄 License

This project is licensed under the MIT License.

## 👨‍💻 Author

Created with ❤️ for learning Spring Boot and PostgreSQL

## 📞 Support

For issues and questions:
1. Check the troubleshooting section
2. Review application logs
3. Open an issue on GitHub

---

**Happy Banking! 💰🏦**
