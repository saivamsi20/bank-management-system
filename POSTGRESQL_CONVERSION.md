# 🔄 MySQL to PostgreSQL Conversion Guide

This document outlines all changes made to convert the Bank Management System from MySQL to PostgreSQL.

## 📊 Database Changes

### Data Types Conversion

| MySQL | PostgreSQL | Notes |
|-------|-----------|-------|
| `AUTO_INCREMENT` | `BIGSERIAL` | Auto-incrementing primary keys |
| `INT` | `INTEGER` | Standard integer |
| `BIGINT` | `BIGINT` | Same in both |
| `DOUBLE` | `DECIMAL(15,2)` | More precise for currency |
| `VARCHAR(n)` | `VARCHAR(n)` | Same in both |
| `DATETIME` | `TIMESTAMP` | PostgreSQL standard |

### Schema Changes

**MySQL Version:**
```sql
CREATE TABLE accounts (
    account_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ...
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

**PostgreSQL Version:**
```sql
CREATE TABLE accounts (
    account_id BIGSERIAL PRIMARY KEY,
    ...
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Key Differences

1. **Auto Increment:**
   - MySQL: `AUTO_INCREMENT`
   - PostgreSQL: `SERIAL` or `BIGSERIAL`

2. **Date/Time:**
   - MySQL: `DATETIME`
   - PostgreSQL: `TIMESTAMP`

3. **Currency Storage:**
   - MySQL: `DOUBLE`
   - PostgreSQL: `DECIMAL(15,2)` (better for money)

4. **Schema Validation:**
   - PostgreSQL enforces stricter type checking
   - Better constraint support

## 🔧 Application Configuration Changes

### pom.xml Dependencies

**Removed (MySQL):**
```xml
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <scope>runtime</scope>
</dependency>
```

**Added (PostgreSQL):**
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

### application.properties Changes

**MySQL Configuration:**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bank_db
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

**PostgreSQL Configuration:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/bank_db
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.jdbc.lob.non_contextual_creation=true
```

## 🎯 Entity Changes

### Account Entity

**MySQL Version:**
```java
@Column(nullable = false)
private Double balance = 0.0;
```

**PostgreSQL Version:**
```java
@Column(nullable = false, precision = 15, scale = 2)
private Double balance = 0.0;
```

Added precision and scale for better decimal handling.

### Transaction Entity

**MySQL Version:**
```java
@Column(name = "transaction_date")
private LocalDateTime transactionDate;
```

**PostgreSQL Version:**
```java
@Column(name = "transaction_date")
private LocalDateTime transactionDate;
```

Same syntax, but PostgreSQL stores with better precision.

## 🚀 Advantages of PostgreSQL

### 1. Better Data Integrity
- Stricter type system
- More robust constraint enforcement
- Better NULL handling

### 2. Advanced Features
- Better JSON support (if needed for future features)
- Full ACID compliance
- Advanced indexing options
- Window functions
- Common Table Expressions (CTEs)

### 3. Performance
- Better query optimizer
- Efficient handling of complex queries
- Better concurrent access handling

### 4. Open Source
- Completely free and open source
- No licensing concerns
- Active community support

### 5. Standards Compliance
- Better SQL standard compliance
- More portable code

## 🔍 Query Differences

### Sequences

**MySQL:**
```sql
INSERT INTO accounts (...) VALUES (...);
SELECT LAST_INSERT_ID();
```

**PostgreSQL:**
```sql
INSERT INTO accounts (...) VALUES (...) RETURNING account_id;
-- Or using SERIAL, it's automatic
```

### String Concatenation

**MySQL:**
```sql
SELECT CONCAT(name, ' ', email) FROM accounts;
```

**PostgreSQL:**
```sql
SELECT name || ' ' || email FROM accounts;
-- or
SELECT CONCAT(name, ' ', email) FROM accounts;
```

### Date Functions

**MySQL:**
```sql
SELECT NOW();
SELECT DATE_FORMAT(created_at, '%Y-%m-%d') FROM accounts;
```

**PostgreSQL:**
```sql
SELECT NOW();
SELECT TO_CHAR(created_at, 'YYYY-MM-DD') FROM accounts;
```

## 📦 Migration Checklist

If migrating an existing MySQL database:

- [ ] Export data from MySQL
```bash
mysqldump -u root -p bank_db > backup.sql
```

- [ ] Convert data types in dump file
- [ ] Create PostgreSQL database
```bash
createdb bank_db
```

- [ ] Import converted data
```bash
psql -U postgres -d bank_db < converted_backup.sql
```

- [ ] Verify data integrity
```sql
SELECT COUNT(*) FROM accounts;
SELECT COUNT(*) FROM transactions;
```

- [ ] Test application thoroughly

## 🧪 Testing After Migration

### Test Database Connections
```bash
psql -U postgres -d bank_db -c "SELECT COUNT(*) FROM accounts;"
```

### Test Application
1. Registration
2. Login
3. Deposit
4. Withdraw
5. Transaction history
6. Admin panel

### Verify Data Types
```sql
-- Check column types
SELECT column_name, data_type 
FROM information_schema.columns 
WHERE table_name = 'accounts';
```

## 📝 Additional PostgreSQL Features Used

### Indexes
```sql
CREATE INDEX idx_account_email ON accounts(email);
CREATE INDEX idx_transaction_date ON transactions(transaction_date DESC);
```

### Constraints
```sql
ALTER TABLE accounts 
ADD CONSTRAINT check_balance_positive 
CHECK (balance >= 0);
```

### Foreign Keys with CASCADE
```sql
CONSTRAINT fk_account 
FOREIGN KEY (account_id) 
REFERENCES accounts(account_id) 
ON DELETE CASCADE
```

## 🎓 Learning Resources

- [PostgreSQL Official Documentation](https://www.postgresql.org/docs/)
- [PostgreSQL Tutorial](https://www.postgresqltutorial.com/)
- [Spring Data JPA with PostgreSQL](https://spring.io/guides/gs/accessing-data-jpa/)

## 💡 Pro Tips

1. **Use Connection Pooling:**
```properties
spring.datasource.hikari.maximum-pool-size=10
```

2. **Enable SQL Logging for Debugging:**
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

3. **Use Proper Indexes:**
```sql
-- Already included in schema
CREATE INDEX idx_account_status ON accounts(status);
```

4. **Regular VACUUM:**
```bash
# Keep database optimized
psql -U postgres -d bank_db -c "VACUUM ANALYZE;"
```

---

**PostgreSQL Migration Complete! 🎉**
