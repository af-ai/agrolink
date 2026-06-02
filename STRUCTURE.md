# AgroLink - Estructura del proyecto

```
agrolink/
├── README.md
├── docker-compose.yml
├── .env.example
├── .gitignore
│
├── backend/                                  # Spring Boot 3.2 (Java 17)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/agrolink/
│       │   ├── AgrolinkApplication.java      # Entry point
│       │   │
│       │   ├── auth/                         # Modulo 1: Seguridad
│       │   │   ├── config/SecurityConfig.java
│       │   │   ├── controller/AuthController.java
│       │   │   ├── dto/{LoginRequest,RegisterRequest,AuthResponse}.java
│       │   │   ├── jwt/{JwtService,JwtAuthFilter}.java
│       │   │   └── service/AuthService.java
│       │   │
│       │   ├── user/                         # Usuarios y roles
│       │   │   ├── entity/{User,Role,RoleName}.java
│       │   │   ├── repository/{UserRepository,RoleRepository}.java
│       │   │   ├── service/{UserDetailsServiceImpl,AgrolinkUserPrincipal}.java
│       │   │   └── dto/UserDto.java
│       │   │
│       │   ├── product/                      # Modulos 2 y 3: Catalogo
│       │   │   ├── entity/{ProductDefinition,ProductItem}.java
│       │   │   ├── repository/{ProductDefinitionRepository,ProductItemRepository}.java
│       │   │   ├── service/ProductService.java
│       │   │   ├── controller/{ProductController,PublicCatalogController}.java
│       │   │   └── dto/...
│       │   │
│       │   ├── order/                        # Modulo 4: Pedidos
│       │   │   ├── entity/{OrderRequest,OrderStatus,OrderStatusHistory}.java
│       │   │   ├── repository/...
│       │   │   ├── service/OrderService.java
│       │   │   ├── controller/OrderController.java
│       │   │   └── dto/...
│       │   │
│       │   ├── whatsapp/WhatsAppService.java # Modulo 5: WhatsApp deep-link
│       │   │
│       │   ├── customer/                     # Modulo 6: CRM Proveedor
│       │   │   ├── entity/Customer.java
│       │   │   ├── repository/CustomerRepository.java
│       │   │   └── controller/CustomerController.java
│       │   │
│       │   └── common/
│       │       ├── exception/{ApiException,GlobalExceptionHandler}.java
│       │       └── seed/DataSeeder.java
│       │
│       └── resources/application.yml
│
└── frontend/                                 # Angular 17 (standalone + signals)
    ├── Dockerfile
    ├── nginx.conf                            # Sirve la SPA y proxea /api -> backend
    ├── package.json
    ├── angular.json
    ├── tsconfig.json, tsconfig.app.json
    └── src/
        ├── index.html
        ├── main.ts
        ├── styles.scss                       # Sistema de design tokens
        ├── environments/{environment,environment.prod}.ts
        └── app/
            ├── app.component.ts              # Shell con header / footer
            ├── app.config.ts                 # provideRouter + interceptors
            ├── app.routes.ts                 # Rutas lazy + guards
            │
            ├── core/
            │   ├── models/models.ts          # Interfaces compartidas
            │   ├── services/{auth,product,order}.service.ts
            │   ├── interceptors/auth.interceptor.ts
            │   └── guards/{auth,role}.guard.ts
            │
            └── features/                     # Una carpeta por feature
                ├── auth/{login,register}.component.ts
                ├── public-catalog/{catalog,product-detail}.component.ts
                ├── orders/my-orders.component.ts
                ├── proveedor/proveedor-dashboard.component.ts
                └── admin/admin-dashboard.component.ts
```
