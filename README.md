# Meli Item Detail API

## Vista General
Este proyecto implementa una API de productos diseñada para simular el consumo típico de una página de “Item Detail” (detalle de producto).
Incluye:
* Diseño basado en DDD + Clean Architecture
* Repositorio JPA y entidad relacional independiente del modelo de dominio (Adapter Pattern)
* Validaciones, excepciones centralizadas y mapeos claros DTO ↔ Dominio
* H2 Database en memoria
* Caché con Caffeine (product list y product by ID)
* Tests unitarios, integrados y JPA
* Documentación API con Swagger / OpenAPI 3

# 📊 2. Diagramas

---

## Diagrama de Flujo

```mermaid
flowchart TD

A[Usuario abre página de Producto] 
    --> B[Frontend envía GET /products/:id]

B --> C[ProductController valida ID]

C -->|ID válido| D[ProductService getProductById]
C -->|ID inválido| Z[Error 400 UUID inválido]

D --> E{Está en cache?}

E -->|Sí| F[Retorna producto desde cache]
E -->|No| G[Consultar repositorio]

G --> H[Repository findById]

H -->|Encontrado| I[Convertir entidad a dominio]
H -->|No encontrado| Y[Error 404 NoSuchResourceFound]

I --> J[Convertir dominio a ResponseDTO]

J --> K[Controller retorna JSON]

K --> L[Frontend renderiza detalles]
```

## Diagrama de Secuencia

```mermaid
sequenceDiagram
    autonumber

    participant U as Usuario
    participant FE as Frontend Web
    participant C as ProductController
    participant S as ProductService
    participant Cache as Cache (productsById)
    participant R as Repository (IProductRelationalDB)
    participant DB as H2 Database

    U ->> FE: Abre página de detalle
    FE ->> C: GET /products/:id

    C ->> S: getProductById(id)

    S ->> Cache: Buscar producto en cache
    alt Está en cache
        Cache -->> S: Producto cacheado
        S -->> C: Retorna producto
    else No está en cache
        Cache -->> S: NULL
        S ->> R: findById(id)
        R ->> DB: SELECT * FROM products
        DB -->> R: Entidad encontrada
        R -->> S: ProductRelationalDB

        S ->> S: Convertir a modelo de dominio
        S ->> Cache: Guardar en cache
        S -->> C: Producto en dominio
    end

    C ->> C: Convertir a ProductResponseDTO
    C -->> FE: JSON con datos del producto
    FE -->> U: Renderiza pantalla de detalle
```

## Diagrama de Secuencia — Crear Producto (POST /products)

```mermaid
sequenceDiagram
    autonumber

    participant U as Usuario
    participant FE as Frontend Web
    participant C as ProductController
    participant S as ProductService
    participant Adapter as ProductAdapter
    participant R as Repository (IProductRelationalDB)
    participant DB as H2 Database
    participant Cache as Cache (products & productsById)

    U ->> FE: Completa formulario de producto
    FE ->> C: POST /products\n(ProductRequestDTO)

    C ->> Adapter: Convertir DTO → Domain Product
    Adapter -->> C: Product (dominio)

    C ->> S: createProduct(product)

    S ->> R: save(ProductRelationalDB)
    R ->> DB: INSERT INTO products
    DB -->> R: Registro persistido
    R -->> S: ProductRelationalDB

    S ->> Adapter: Convertir DBModel → Domain
    Adapter -->> S: Product (dominio)

    S ->> Cache: Evict caches\n(products, productsById)

    S -->> C: Product creado (dominio)
    C ->> Adapter: Convertir Domain → ResponseDTO
    Adapter -->> C: ProductResponseDTO

    C -->> FE: 201 Created\n(JSON con producto)
    FE -->> U: Muestra producto creado
```

## Diagrama de Secuencia — DELETE /products/{id}

```mermaid
sequenceDiagram
    autonumber

    participant U as Usuario
    participant FE as Frontend Web
    participant C as ProductController
    participant S as ProductService
    participant R as Repository (IProductRelationalDB)
    participant Adapter as ProductAdapter
    participant DB as H2 Database
    participant Cache as Cache (products & productsById)

    U ->> FE: Click en "Eliminar producto"
    FE ->> C: DELETE /products/{id}

    C ->> S: deleteProductById(id)

    S ->> R: findById(id)
    R ->> DB: SELECT * FROM products WHERE id=?
    DB -->> R: Producto encontrado
    R -->> S: ProductRelationalDB

    S ->> R: delete(product)
    R ->> DB: DELETE FROM products WHERE id=?
    DB -->> R: OK

    S ->> Adapter: Convertir DBModel → Domain
    Adapter -->> S: Product

    S ->> Cache: Evict "products" y "productsById"

    S -->> C: Product eliminado
    C ->> Adapter: Domain → ProductResponseDTO
    Adapter -->> C: ResponseDTO

    C -->> FE: 200 OK (producto eliminado)
    FE -->> U: Confirmación en pantalla
```

## Diagrama de Secuencia — GET /products con filtros + paginación

```mermaid
sequenceDiagram
    autonumber

    participant U as Usuario
    participant FE as Frontend Web
    participant C as ProductController
    participant S as ProductService
    participant R as Repository (IProductRelationalDB)
    participant Adapter as ProductAdapter
    participant Cache as Cache ("products")
    participant DB as H2 Database

    U ->> FE: Abre página de productos
    FE ->> C: GET /products?category&minPrice&maxPrice&page&size

    C ->> S: getAllProducts(category, min, max, page, size)

    S ->> Cache: Buscar en cache "products"
    Cache -->> S: MISS

    S ->> R: findAll()
    R ->> DB: SELECT * FROM products
    DB -->> R: Lista productos
    R -->> S: Lista ProductRelationalDB

    S ->> Adapter: Mapear DB → Domain
    Adapter -->> S: Lista Product

    S ->> S: Filtrar por category/min/max\nOrdenar por price\nAplicar paginación

    S ->> Cache: Guardar resultado paginado

    S -->> C: Lista Product
    C ->> Adapter: Domain → DTO
    Adapter -->> C: Lista ProductResponseDTO

    C -->> FE: 200 OK (JSON)
    FE -->> U: Muestra productos
```

## Diagrama de clases UML

```mermaid
classDiagram
    %% ========== DOMAIN ==========
    class Product {
        +String id
        +String name
        +Category category
        +BigDecimal price
    }

    class Category {
        <<enum>>
        ELECTRONICS
        BOOKS
        CLOTHING
        HOME_APPLIANCES
    }

    %% ========== DTOs ==========
    class ProductRequestDTO {
        +String name
        +String category
        +BigDecimal price
    }

    class ProductResponseDTO {
        +String id
        +String name
        +String category
        +BigDecimal price
    }

    %% ========== CONTROLLER ==========
    class ProductController {
        +createNewProduct(ProductRequestDTO)
        +deleteProductById(String)
        +getAllProducts(...)
        +getProductById(String)
    }

    ProductController --> ProductRequestDTO
    ProductController --> ProductResponseDTO
    ProductController --> IProductService

    %% ========== SERVICE ==========
    class IProductService {
        <<interface>>
        +createProduct(Product): Product
        +deleteProductById(String): Product
        +getProductById(String): Product
        +getAllProducts(...): List~Product~
    }

    class ProductServiceImpl {
        -IProductRelationalDB productRepository
        +createProduct(Product): Product
        +deleteProductById(String): Product
        +getProductById(String): Product
        +getAllProducts(...): List~Product~
    }

    IProductService <|.. ProductServiceImpl
    ProductServiceImpl --> Product
    ProductServiceImpl --> IProductRelationalDB

    %% ========== ADAPTERS ==========
    class ApplicationProductAdapter {
        +toEntity(ProductRequestDTO): Product
        +toDTO(Product): ProductResponseDTO
    }

    class InfrastructureProductAdapter {
        +toDBModel(Product): ProductRelationalDB
        +toDomainModel(ProductRelationalDB): Product
    }

    ApplicationProductAdapter --> ProductRequestDTO
    ApplicationProductAdapter --> ProductResponseDTO
    ApplicationProductAdapter --> Product

    InfrastructureProductAdapter --> ProductRelationalDB
    InfrastructureProductAdapter --> Product

    %% ========== INFRASTRUCTURE ==========
    class ProductRelationalDB {
        +String id
        +String name
        +String category
        +BigDecimal price
    }

    class IProductRelationalDB {
        <<interface>>
        +findById(String)
        +save(ProductRelationalDB)
        +findAll()
        +delete(ProductRelationalDB)
    }

    IProductRelationalDB --> ProductRelationalDB
```
## Diagramas C4

### C4 – Nivel 1: Context Diagram
```mermaid
flowchart LR
    User([Usuario Web / Postman]) --> API[Producto API<br/>Spring Boot]

    API --> Repo[(Base de Datos H2/PostgreSQL)]
    API --> Cache[(Caffeine Cache)]

    subgraph External Systems
        Meli[Mercado Libre Frontend o Integraciones]
    end

    Meli --> API
```

### C4 – Nivel 2: Container Diagram
```mermaid
flowchart TB

User([Usuario / Cliente Frontend])

User --> Controller[REST Controller<br/>Spring Web MVC]

Controller --> Service[ProductServiceImpl<br/>Business Logic]

Service --> Cache[Caffeine Cache<br/>@Cacheable / @CacheEvict]

Service --> Adapter[InfrastructureProductAdapter<br/>DB ↔ Domain Mapping]

Adapter --> JPARepo[IProductRelationalDB<br/>Spring Data JPA]

JPARepo --> DB[(H2 / PostgreSQL)]
```

### C4 – Nivel 3: Component Diagram (Product Module)
```mermaid
flowchart LR

%% ===== Controller Layer =====
subgraph Controller_Layer["Controller Layer"]
    PC["ProductController<br/>REST Endpoints"]
end

%% ===== Service Layer =====
subgraph Service_Layer["Service Layer"]
    SVC["ProductServiceImpl<br/>Business Logic + Cache"]
    IProductService["IProductService<br/>(Interface)"]
end

%% ===== Domain Layer =====
subgraph Domain_Layer["Domain Layer"]
    Product["Product<br/>Domain Model"]
end

%% ===== Application Layer =====
subgraph Application_Layer["Application Layer (Mappers)"]
    AppAdapter["ApplicationProductAdapter<br/>DTO ↔ Domain"]
end

%% ===== Infrastructure Layer =====
subgraph Infrastructure_Layer["Infrastructure Layer"]
    InfraAdapter["InfrastructureProductAdapter<br/>Domain ↔ DB Model"]
    JPA["IProductRelationalDB<br/>Spring Data JPA"]
    DBModel["ProductRelationalDB<br/>Entity"]
end

%% ===== RELATIONS =====
PC --> AppAdapter
AppAdapter --> Product
PC --> SVC

SVC --> Product
SVC --> InfraAdapter

InfraAdapter --> DBModel
InfraAdapter --> Product

JPA --> DBModel
```

### Diagrama de Paquetes (DDD)
```mermaid
flowchart TB

%% ===== DOMAIN =====
subgraph Domain["domain layer"]
    DomainModel["Product\n(Aggregate Root)"]
    DomainExceptions["Domain Exceptions"]
    DomainInterfaces["Repository Interfaces (Domain-level)"]
end

%% ===== APPLICATION =====
subgraph Application["application layer"]
    Services["ProductServiceImpl\n(Application Service)"]
    ApplicationPorts["IProductService\n(Ports)"]
    ApplicationAdapters["ApplicationProductAdapter\n(DTO ↔ Domain)"]
    DTOs["DTOs (Request/Response)"]
end

%% ===== INFRASTRUCTURE =====
subgraph Infrastructure["infrastructure layer"]
    Repositories["IProductRelationalDB\n(Spring Data JPA Repo)"]
    DBModels["ProductRelationalDB\n(JPA Entity)"]
    InfraAdapters["InfrastructureProductAdapter\n(Domain ↔ DB Model)"]
end

%% ===== PRESENTATION =====
subgraph Presentation["presentation layer"]
    Controllers["ProductController\n(REST API)"]
    GlobalHandler["GlobalExceptionHandler"]
end

%% ===== DEPENDENCY FLOW =====

Controllers --> DTOs
Controllers --> ApplicationPorts
Controllers --> GlobalHandler

ApplicationPorts --> Services
Services --> DomainModel
Services --> ApplicationAdapters
Services --> InfraAdapters
Services --> Repositories

ApplicationAdapters --> DomainModel
InfraAdapters --> DBModels

Repositories --> DBModels
```


## Endpoints Principales

| Método | Endpoint                        | Descripcion                 |
|--------|---------------------------------|-----------------------------|
| GET    | `/api/v1/products`              | Obtener todos los productos |
| GET    | `/api/v1/products/{id}`         | Obtener producto por ID     |
| POST   | `/api/v1/products`              | Crear producto              |
| PUT    | `/api/v1/products/{id}`         | Actualizar producto         |
| DELETE | `/api/v1/products/{id}`         | Eliminar producto           |

## Decisiones Técnicas & Estrategias de Arquitectura

### DDD simplificado + Clean Architecture
* Controller → entrada
* Service → reglas de negocio + caché
* Domain → entidad central (Product)
* Infrastructure → entidad H2 + JPA
* Mapper → evita acoplar dominio ↔ JPA

### Adapter Pattern
Separación explícita entre:
* Modelo Dominio: Product
* Modelo DB: ProductRelationalDB
* Mapper: transforma entre capas

### Caché Estratégico
* @Cacheable("products")
* @Cacheable("productsById")
* @CacheEvict en mutaciones

### Manejo Global de Errores
GlobalExceptionHandler procesa:
* 404 Not Found
* 400 Bad Request
* 500 Internal Error

### Testing Completo
* Unit tests: service, mappers
* MockMvc: integración + excepciones reales
* DataJpaTest: repositorio JPA real
* Cache tests: validación de hits/evictions

### Persistencia H2 en Memoria
* Tabla products autogenerada
* schema.sql para estructura
* ddl-auto=create-drop

##  Documentación OpenAPI / Swagger
### Acceso
```
http://localhost:8080/swagger-ui/index.html
http://localhost:8080/v3/api-docs
```

##  Herramientas de IA Utilizadas 
### ChatGPT / GitHub Copilot / Claude
* generación inicial de arquitectura
* refactor y optimización de capas
* diseño de patrones (Adapter, DDD)
* creación de diagramas (C4, componentes, paquetes)
* generación de pruebas automatizadas
* documentación técnica y prompts

### Prompts principales
* “Generate a clean DDD structure using Spring Boot.”
* “Create tests for a cached service using @Cacheable/@CacheEvict.”
* “Generate C4 diagrams for a backend API.”
* “Refactor using Adapter pattern between domain and persistence.”

---
## Setup Instructions (Quick Start)

1.	Requisitos
      •	Java 22
      •	Maven 3.9+
      •	Git
2.	Clonar
```
git clone https://github.com/<user>/<repo>.git
cd <repo>
```
3.	Ejecutar
```
mvn spring-boot:run
```
4. H2 Console
```
- URL: http://localhost:8080/h2-console
- JDBC: jdbc:h2:mem:testdb
```
5.	Swagger
```
http://localhost:8080/swagger-ui/index.html
```
6. mvn test
```
mvn test
```