# Inventory Service

Manajemen inventory

---

# Teknologi

- **Java 21**
- **Spring Boot 4**
- **Spring Data JPA**
- **Hibernate**
- **MySQL**
- **Maven**
- **Lombok**

---

# Arsitektur

- Clean
- Hexagonal
- DDD
---

# How to run

### 1. Buat DB (MySQL)
```sql
CREATE DATABASE test_db;
```

### 2. Makesure Env sesuai
Pastikan **JDK 21** dan **Maven** terinstal
```bash
java -version
mvn -version
```

### 3. Build
```bash
mvn clean install
```

### 4. Run service
```bash
mvn spring-boot:run
```
```bash
java -jar target/test-0.0.1-SNAPSHOT.jar
```

### 5. Testing

# Payload

**Endpoint:** `POST /api/items` 

```json
{
  "name": "Kaos Polos Cotton Combed 30s",
  "description": "Kaos berkualitas tinggi, nyaman dipakai.",
  "variants": [
    {
      "sku": "TSHIRT-BLK-L",
      "color": "Black",
      "size": "L",
      "price": 75000.00,
      "stock": 50
    }
  ]
}
```
