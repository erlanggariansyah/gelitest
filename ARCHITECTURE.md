## Production-Ready Spring Boot Project - Clean Architecture Implementation

### Final Project Structure

```
com.geli.test/
│
├── domain/                          # Domain Layer (Business Rules)
│   ├── entity/
│   │   ├── Item.java               # Aggregate Root - manages consistency
│   │   └── Variant.java            # Entity - owned by Item
│   ├── service/
│   │   ├── StockValidationStrategy.java  # Strategy interface
│   │   └── StrictStockValidation.java    # Strict validation implementation
│   ├── port/
│   │   └── ItemRepositoryPort.java # Repository abstraction (hexagonal boundary)
│   ├── exception/
│   │   ├── ItemNotFoundException.java
│   │   ├── VariantNotFoundException.java
│   │   ├── OutOfStockException.java
│   │   └── VariantAlreadyExistsException.java
│   ├── valueobject/
│   │   └── Money.java              # Value Object - immutable
│   └── constant/
│       └── BusinessConstant.java
│
├── application/                     # Application Layer (Orchestration)
│   ├── usecase/
│   │   └── item/
│   │       ├── CreateItemUseCase.java      # Create new item with variants
│   │       ├── GetItemUseCase.java         # Retrieve single item
│   │       ├── GetAllItemsUseCase.java     # Retrieve all items
│   │       ├── DeleteItemUseCase.java      # Delete item
│   │       └── SellItemUseCase.java        # Sell variant quantity
│   └── dto/
│       ├── CreateItemCommand.java          # Command DTO for creating items
│       ├── CreateVariantCommand.java       # Command DTO for variants
│       └── SellItemCommand.java            # Command DTO for selling
│
├── adapter/                         # Adapter Layer (External Interfaces)
│   ├── web/
│   │   ├── controller/
│   │   │   └── ItemController.java         # Thin REST controller
│   │   ├── dto/
│   │   │   ├── request/
│   │   │   │   ├── ItemRequest.java
│   │   │   │   ├── VariantRequest.java
│   │   │   │   └── SellRequest.java
│   │   │   └── response/
│   │   │       ├── ItemResponse.java
│   │   │       ├── VariantResponse.java
│   │   │       └── ApiErrorResponse.java
│   │   ├── mapper/
│   │   │   ├── ItemResponseMapper.java     # Domain -> Response mapping
│   │   │   ├── CreateItemCommandMapper.java # Request -> Command mapping
│   │   │   └── SellItemCommandMapper.java   # Request -> Command mapping
│   │   └── handler/
│   │       └── GlobalExceptionHandler.java # Centralized error handling
│   │
│   └── persistence/
│       ├── entity/
│       │   ├── ItemEntity.java             # JPA entity (database model)
│       │   └── VariantEntity.java
│       ├── repository/
│       │   └── ItemJpaRepository.java      # Spring Data JPA repository
│       ├── mapper/
│       │   └── ItemMapper.java             # Entity <-> Domain mapping
│       └── implementation/
│           └── ItemRepositoryAdapter.java  # Repository Port implementation
│
├── config/                          # Configuration Classes
│   ├── PersistenceConfig.java
│   └── ApplicationConfig.java
│
├── common/                          # Common Utilities
│   └── (future utilities)
│
└── TestApplication.java             # Spring Boot main class
```

---

### Architectural Principles Applied

#### 1. **Dependency Direction**
```
Controller (Web) → Mapper → UseCase (Application) → Service → Port (Domain) → Adapter (Persistence)

NEVER:
- Domain ← Spring
- Domain ← Persistence
- Application ← Adapter (except through ports)
```

#### 2. **Layer Responsibilities**

**Domain Layer** (Business Rules)
- Rich domain models with strong encapsulation
- Private fields with public getters only (no setters on aggregates)
- All state changes through business methods
- Invariant validation
- Factory methods for object creation
- No Spring dependencies
- No persistence concerns

**Application Layer** (Orchestration)
- Use cases that orchestrate business flow
- One use case = One user story
- Thin orchestration (no business logic)
- @Transactional boundaries
- Command DTOs for request boundary

**Adapter Layer** (External Interfaces)
- REST controllers (thin - only HTTP concerns)
- Mappers (translate between layers)
- Repositories (persistence)
- Exception handlers (error formatting)
- All Spring and framework dependencies here

---

### Key Design Patterns Implemented

#### 1. **Aggregate Root Pattern (Item)**
```java
// Item is aggregate root - responsible for variant consistency
Item item = Item.create(id, name, description);
item.addVariant(variant);  // All variant operations through Item
item.sellVariant(sku, qty); // Consistency guaranteed
```

**Benefits:**
- Single consistency boundary
- All variants managed through Item
- Invariants enforced at aggregate level
- Clear transactional boundary

#### 2. **Value Object Pattern (Money)**
```java
public record Money(BigDecimal amount) {
    public Money {
        Objects.requireNonNull(amount);
        if (amount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException();
    }
}
```

**Benefits:**
- Immutable
- Type-safe money handling
- Business logic encapsulated

#### 3. **Strategy Pattern (Stock Validation)**
```java
public interface StockValidationStrategy {
    void validateForSale(Item item, String variantSku, int quantity);
}

@Component
public class StrictStockValidation implements StockValidationStrategy {
    // Implementation
}
```

**Benefits:**
- Flexible validation policies
- Easy to extend new strategies
- Decoupled from domain

#### 4. **Repository Pattern (ItemRepositoryPort)**
```java
// Port (Domain)
public interface ItemRepositoryPort {
    Item save(Item item);
    Optional<Item> findById(String id);
    List<Item> findAll();
    void deleteById(String id);
}

// Adapter (Persistence)
@Repository
public class ItemRepositoryAdapter implements ItemRepositoryPort {
    // JPA-specific implementation
}
```

**Benefits:**
- Domain independent of persistence
- Easy to mock for testing
- Can swap persistence layer

#### 5. **Mapper Pattern (Layer Translation)**
```java
// Domain → Response
ItemResponseMapper itemResponseMapper;
ItemResponse response = itemResponseMapper.toItemResponse(domainItem);

// Request → Command
CreateItemCommandMapper createItemCommandMapper;
CreateItemCommand command = createItemCommandMapper.fromItemRequest(httpRequest);
```

**Benefits:**
- Clean layer boundaries
- Domain models not exposed in API
- Single responsibility per mapper

#### 6. **Factory Method (Object Creation)**
```java
// Aggregate creation
Item item = Item.create(id, name, description);

// Reconstruction from persistence
Item restored = Item.reconstruct(id, name, description, variants);

// Value object creation
Variant variant = Variant.create(sku, color, size, price, stock);
```

**Benefits:**
- Invariant validation during creation
- Flexible initialization strategies
- Clear intent

#### 7. **Command Pattern (UseCase Input)**
```java
@Service
public class CreateItemUseCase {
    public String execute(CreateItemCommand command) {
        // Execute domain logic
    }
}
```

**Benefits:**
- Decoupled from HTTP layer
- Reusable from different interfaces
- Easy to test

---

### Rich Domain Model Example

```java
public class Item {
    private final String id;
    private final String name;
    private final String description;
    private final List<Variant> variants;  // Only private access

    // Factory methods only way to create
    public static Item create(String id, String name, String description) { }
    public static Item reconstruct(String id, String name, String description, List<Variant> variants) { }

    // Aggregate root behavior
    public void addVariant(Variant variant) {
        if (findVariantBySku(variant.getSku()).isPresent())
            throw new VariantAlreadyExistsException(variant.getSku());
        variants.add(variant);
    }

    // Delegate to owned entity
    public void sellVariant(String variantSku, int quantity) {
        Variant variant = findVariantBySku(variantSku)
            .orElseThrow(() -> new VariantNotFoundException(variantSku, id));
        variant.decreaseStock(quantity);  // Variant manages its own state
    }

    // Immutable list
    public List<Variant> getVariants() {
        return Collections.unmodifiableList(variants);
    }

    // Getter only - no public setter
    public String getId() { return id; }
}
```

**Key Features:**
- Private fields
- Getter-only access for properties
- Business methods for state changes
- Invariant validation in methods
- Immutable return values
- Factory methods for creation

---

### Thin Controller Example

```java
@RestController
@RequestMapping("/api/items")
public class ItemController {
    // Inject use cases
    private final CreateItemUseCase createItemUseCase;
    private final GetItemUseCase getItemUseCase;

    // Inject mappers
    private final ItemResponseMapper itemResponseMapper;
    private final CreateItemCommandMapper createItemCommandMapper;

    @PostMapping
    public ResponseEntity<ItemResponse> createItem(@Valid @RequestBody ItemRequest request) {
        // 1. Map request to command
        var command = createItemCommandMapper.fromItemRequest(request);
        
        // 2. Execute usecase
        String itemId = createItemUseCase.execute(command);
        
        // 3. Fetch created item
        var item = getItemUseCase.execute(itemId);
        
        // 4. Map to response
        var response = itemResponseMapper.toItemResponse(item);
        
        // 5. Return HTTP response
        return ResponseEntity.created(URI.create("/api/items/" + itemId))
            .body(response);
    }
}
```

**Key Characteristics:**
- Only HTTP concerns (routing, status codes)
- No business logic
- All mapping delegated
- Use cases called directly
- Very easy to test and understand

---

### Clean UseCase Example

```java
@Service
@Transactional
public class SellItemUseCase {
    private final ItemRepositoryPort itemRepository;
    private final StockValidationStrategy stockValidation;

    public void execute(String itemId, SellItemCommand command) {
        // 1. Load aggregate root
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new ItemNotFoundException(itemId));

        // 2. Validate using strategy
        stockValidation.validateForSale(item, command.variantSku(), command.quantity());

        // 3. Execute domain behavior
        item.sellVariant(command.variantSku(), command.quantity());

        // 4. Persist changes
        itemRepository.save(item);
    }
}
```

**Key Characteristics:**
- Pure orchestration
- No business logic here
- Business logic in domain layer
- Strategy pattern for policies
- Clear transactional boundary
- One unit of work

---

### MySQL Configuration (application.yml)

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/test_db?serverTimezone=UTC&useUnicode=true&characterEncoding=utf-8
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 10
      idle-timeout: 600000
  
  jpa:
    hibernate:
      ddl-auto: update  # Creates/updates schema automatically
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        jdbc:
          batch_size: 20
          fetch_size: 50
          batch_versioned_data: true
        order_inserts: true
        order_updates: true
```

**Configuration Details:**
- `serverTimezone=UTC`: Handle timezone
- `useUnicode=true&characterEncoding=utf-8`: UTF-8 support
- `batch_size`: Batch insert/update for performance
- `fetch_size`: Batch select for performance
- `order_inserts/updates`: Optimize database operations

---

### Exception Handling Strategy

**Domain Exceptions** (Business Exceptions)
```java
// Owned by domain layer
public class ItemNotFoundException extends RuntimeException { }
public class OutOfStockException extends RuntimeException { }
public class VariantNotFoundException extends RuntimeException { }
public class VariantAlreadyExistsException extends RuntimeException { }
```

**Global Exception Handler**
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ItemNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleItemNotFound(ItemNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(404)
                .error("ITEM_NOT_FOUND")
                .message(ex.getMessage())
                .build());
    }
}
```

**Standard Error Response**
```json
{
  "timestamp": "2026-05-08T12:34:56",
  "status": 404,
  "error": "ITEM_NOT_FOUND",
  "message": "Item not found with ID: xyz",
  "path": "/api/items/xyz",
  "details": null
}
```

---

### Transaction Management Best Practice

```java
// UseCase layer - defines transaction boundaries
@Service
@Transactional  // Write operation
public class CreateItemUseCase {
    public String execute(CreateItemCommand command) {
        Item item = Item.create(...);
        item.addVariant(variant);
        return itemRepository.save(item).getId();
    }
}

@Service
@Transactional(readOnly = true)  // Read operation
public class GetItemUseCase {
    public Item execute(String itemId) {
        return itemRepository.findById(itemId)
            .orElseThrow(...);
    }
}
```

**Benefits:**
- Clear transaction boundaries
- Optimized queries (readOnly = true)
- Automatic rollback on exceptions
- Lazy loading handled properly

---

### Production Readiness Checklist

✅ **Architecture**
- Clean Architecture principles
- Hexagonal Architecture pattern
- DDD Lite approach
- Proper layer separation
- Clear dependency direction

✅ **Domain**
- Rich domain models
- Strong encapsulation
- Aggregate root pattern
- Value objects
- Business invariants validated

✅ **Persistence**
- MySQL integration
- JPA/Hibernate best practices
- Proper entity mapping
- Repository pattern
- Mapper pattern for translation

✅ **Web Layer**
- Thin controllers
- Dedicated mappers
- Centralized error handling
- Standard error response format
- Request validation

✅ **Performance**
- Lazy loading on relationships
- Batch processing configured
- Connection pooling (HikariCP)
- Transaction optimization
- Read-only transactions

✅ **Maintainability**
- Clear class responsibilities
- Professional naming
- Comprehensive documentation
- Easy to extend
- Easy to test

✅ **Scalability**
- Modular package structure
- Use cases isolated
- Easy to add new features
- Repository abstraction for switching persistence
- Strategy pattern for flexible policies

---

### Common Operations

**Create Item with Variants**
```java
CreateItemCommand cmd = new CreateItemCommand(
    "T-Shirt",
    "Cotton T-Shirt",
    List.of(
        new CreateVariantCommand("TS-001", "Red", "M", new BigDecimal("99.99"), 50),
        new CreateVariantCommand("TS-002", "Blue", "L", new BigDecimal("99.99"), 30)
    )
);
String itemId = createItemUseCase.execute(cmd);
```

**Sell Variant**
```java
SellItemCommand cmd = new SellItemCommand("TS-001", 5);
sellItemUseCase.execute(itemId, cmd);
// Validates stock, updates, persists automatically
```

**Retrieve Item**
```java
Item item = getItemUseCase.execute(itemId);
// All variants loaded with lazy loading
```

---

### Testing Strategy

**Domain Testing** (No Spring)
```java
@Test
public void testAddVariant() {
    Item item = Item.create("1", "Test", "Test Item");
    Variant variant = Variant.create("SKU1", "Red", "M", new Money(BigDecimal.TEN), 10);
    item.addVariant(variant);
    
    assertEquals(1, item.getVariants().size());
}
```

**UseCase Testing** (Mock Repository)
```java
@ExtendWith(MockitoExtension.class)
class SellItemUseCaseTest {
    @Mock
    private ItemRepositoryPort repository;
    
    @Test
    public void testSellItem() {
        // Setup
        Item item = Item.create("1", "Item", "Desc");
        item.addVariant(Variant.create("SKU1", "Red", "M", new Money(BigDecimal.TEN), 10));
        when(repository.findById("1")).thenReturn(Optional.of(item));
        
        // Execute
        sut.execute("1", new SellItemCommand("SKU1", 5));
        
        // Verify
        verify(repository).save(argThat(i -> i.findVariantBySku("SKU1").get().getStock() == 5));
    }
}
```

**Controller Testing** (MockMvc)
```java
@WebMvcTest(ItemController.class)
class ItemControllerTest {
    @MockBean
    private GetItemUseCase getItemUseCase;
    
    @Test
    public void testGetItem() throws Exception {
        // Setup
        Item item = Item.create("1", "Item", "Desc");
        when(getItemUseCase.execute("1")).thenReturn(item);
        
        // Execute & Assert
        mockMvc.perform(get("/api/items/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("1"));
    }
}
```

---

### Summary of Improvements

| Aspect | Before | After |
|--------|--------|-------|
| Domain Models | Anemic (@Data) | Rich (private fields, factory methods) |
| UseCase | Generic, mixed logic | Specific, pure orchestration |
| Controller | Manual mapping, logic | Thin, mapping delegated |
| Exceptions | Ad-hoc | Centralized, consistent |
| Persistence | Direct in domain | Adapter with mapper |
| Transaction | Implicit | Explicit boundaries |
| Validation | Scattered | Domain-centric |
| Naming | Generic (Manager) | Professional (UseCase) |
| Architecture | Unclear | Clean, Hexagonal, DDD |
| Scalability | Limited | Highly modular |
| Testability | Difficult | Easy (domain isolated) |

This refactored architecture is now:
- **Production-Ready**: Follows industry best practices
- **Scalable**: Modular design for enterprise growth
- **Maintainable**: Clear responsibility, easy to understand
- **Testable**: Layers isolated, easy to mock
- **Clean**: SOLID principles applied
- **Professional**: Enterprise-grade code quality
