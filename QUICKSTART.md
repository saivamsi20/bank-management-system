# 🚀 Quick Start Guide - SecureBank

Get up and running in 5 minutes!

## Step 1: Install Prerequisites (5-10 minutes)

### Install Java 17
**Windows:**
- Download from [Oracle](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- Install and add to PATH

**Mac:**
```bash
brew install openjdk@17
```

**Linux:**
```bash
sudo apt install openjdk-17-jdk
```

Verify:
```bash
java -version
```

### Install PostgreSQL
**Windows:**
- Download from [PostgreSQL](https://www.postgresql.org/download/windows/)
- Remember the password you set!

**Mac:**
```bash
brew install postgresql@15
brew services start postgresql@15
```

**Linux:**
```bash
sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
```

### Install Maven (Optional - included in project)
**All Platforms:**
- Download from [Maven](https://maven.apache.org/download.cgi)
- Or use the included Maven wrapper: `./mvnw` (Linux/Mac) or `mvnw.cmd` (Windows)

## Step 2: Set Up Database (2 minutes)

### Create Database
```bash
# Connect to PostgreSQL
psql -U postgres

# In PostgreSQL prompt:
CREATE DATABASE bank_db;
\q
```

### Run Schema
```bash
# From project directory
psql -U postgres -d bank_db -f database-schema.sql
```

## Step 3: Configure Application (1 minute)

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.password=YOUR_POSTGRES_PASSWORD
```

Replace `YOUR_POSTGRES_PASSWORD` with your PostgreSQL password.

## Step 4: Run Application (2 minutes)

### Option 1: Using Maven
```bash
mvn spring-boot:run
```

### Option 2: Using Maven Wrapper (if Maven not installed)
**Linux/Mac:**
```bash
./mvnw spring-boot:run
```

**Windows:**
```cmd
mvnw.cmd spring-boot:run
```

### Option 3: Build JAR and Run
```bash
mvn clean package
java -jar target/bankmanagement-1.0.0.jar
```

## Step 5: Access Application

Open your browser and go to:
```
http://localhost:8080
```

## 🔐 Default Login Credentials

### Admin Login
```
Email: admin@bank.com
Password: admin123
```

### User Login
```
Email: user@bank.com
Password: user123
```

## ✅ Test Everything Works

1. **Login as User:**
   - Go to http://localhost:8080/login
   - Login with user@bank.com / user123
   - Deposit ₹1000
   - Withdraw ₹500
   - View transaction history

2. **Login as Admin:**
   - Logout
   - Login with admin@bank.com / admin123
   - View all accounts
   - Block/unblock a user account

## 🎉 You're Done!

The application is now running with:
- ✅ PostgreSQL database
- ✅ User authentication
- ✅ Banking operations
- ✅ Admin panel

## 🐛 Common Issues & Solutions

### Issue: "Port 8080 already in use"
**Solution:** Change port in `application.properties`:
```properties
server.port=8081
```

### Issue: "Could not connect to database"
**Solution:** 
1. Check PostgreSQL is running:
```bash
# Linux/Mac
sudo systemctl status postgresql

# Mac (Homebrew)
brew services list

# Windows
# Check Services app for PostgreSQL service
```

2. Verify credentials in `application.properties`

### Issue: "BUILD FAILURE"
**Solution:** Clean and rebuild:
```bash
mvn clean install
```

### Issue: "Table doesn't exist"
**Solution:** Run the schema file:
```bash
psql -U postgres -d bank_db -f database-schema.sql
```

## 📚 Next Steps

- Read the full [README.md](README.md) for detailed documentation
- Customize the UI colors in HTML templates
- Add new features
- Deploy to production

## 🆘 Need Help?

Check the logs:
- Console output shows real-time logs
- `bank-app.log` file in project root

---

**Enjoy using SecureBank! 🏦💰**
