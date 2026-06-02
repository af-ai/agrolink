# AgroLink

Plataforma web "Vitrina Digital" que conecta proveedores de insumos agrícolas con agricultores. Catálogo público, gestión de pedidos e integración con WhatsApp para cerrar transacciones fuera de la app.

## Stack

- **Backend:** Java 17 + Spring Boot 3.2 (Monolito Modular) + Spring Security 6 + JWT
- **Frontend:** Angular 17 (Standalone components + Signals)
- **Base de datos:** PostgreSQL 15
- **Contenedores:** Docker + Docker Compose
- **Gestor de BD (opcional):** Adminer

## Estructura

```
agrolink/
├── backend/                # Spring Boot API
│   ├── src/main/java/com/agrolink/
│   │   ├── auth/          # Login, registro, JWT
│   │   ├── user/          # Usuarios y roles
│   │   ├── product/       # ProductDefinition + ProductItem
│   │   ├── order/         # Solicitudes de pedido
│   │   ├── customer/      # CRM simple para proveedores
│   │   ├── whatsapp/      # Constructor de enlaces wa.me
│   │   └── common/        # Excepciones, seed, DTOs comunes
│   ├── Dockerfile
│   └── pom.xml
├── frontend/              # Angular 17
│   ├── src/app/
│   │   ├── core/          # Servicios HTTP, guards, interceptors
│   │   ├── features/      # auth, public-catalog, proveedor, admin, orders
│   │   └── shared/        # Componentes reutilizables
│   ├── Dockerfile
│   └── package.json
├── docker-compose.yml
└── README.md
```

## Ejecución rápida (Docker)

```bash
# Levantar todo el stack
docker compose up --build

# Servicios disponibles
# - Frontend Angular:  http://localhost:4200
# - Backend Spring:    http://localhost:8080
# - PostgreSQL:        localhost:5432  (user: agrolink / pass: agrolink123)
# - Adminer:           http://localhost:8081
```

## Usuarios demo (seed automático)

| Rol         | Email                  | Password    |
|-------------|------------------------|-------------|
| Admin       | admin@agrolink.com     | Admin123!   |
| Proveedor   | proveedor@agrolink.com | Proveedor1! |
| Agricultor  | agricultor@agrolink.com| Agricultor1!|

## Endpoints principales

### Auth (públicos)
- `POST /api/auth/register` – Registro
- `POST /api/auth/login` – Login (devuelve JWT)
- `GET  /api/auth/me` – Usuario autenticado

### Catálogo público
- `GET /api/public/products` – Lista pública con filtros `?category=&minPrice=&maxPrice=&q=`
- `GET /api/public/products/{id}`

### Productos (rol PROVEEDOR)
- `POST/PUT/DELETE /api/products/definitions`
- `POST/PUT/DELETE /api/products/items`

### Pedidos
- `POST /api/orders` – Crea solicitud (rol AGRICULTOR). Devuelve `whatsappUrl`
- `GET  /api/orders` – Lista (proveedor ve los suyos, agricultor los propios)
- `PATCH /api/orders/{id}/status` – Cambia estado (rol PROVEEDOR)

### Clientes / CRM (rol PROVEEDOR)
- `GET /api/customers`

## Desarrollo local sin Docker

### Backend
```bash
cd backend
./mvnw spring-boot:run
```
Requiere PostgreSQL corriendo localmente y las vars en `application.yml`.

### Frontend
```bash
cd frontend
npm install
npm start  # http://localhost:4200
```

## Notas arquitectónicas

- **Producto vs. Ítem:** `ProductDefinition` (genérico) ≠ `ProductItem` (instancia comercial con precio, stock, lote, vencimiento).
- **Soft delete:** Todas las entidades de catálogo usan `active=false` en lugar de borrar.
- **Auditoría de estado:** Cada cambio de estado en un pedido se persiste en `order_status_history`.
- **WhatsApp:** Sin API externa. Se genera URL `wa.me/<phone>?text=<urlencoded>` dinámica.
