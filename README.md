# Sonido Vivo - Backend

API REST con Spring Boot, MySQL, Flyway, Swagger/OpenAPI y autenticación JWT.

## Requisitos

- JDK 17
- MySQL en ejecución

## Configuración y ejecución

La aplicación crea la base `sonidovivo_db` y ejecuta las migraciones Flyway al iniciar. Flyway crea las tablas, normaliza los roles existentes y carga las categorías iniciales del catálogo. Por defecto se conecta a MySQL local como `root` sin contraseña. Si tu instalación usa otros datos, configura estas variables de entorno antes de iniciar:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET` (clave privada de al menos 32 bytes; no la publiques ni la subas al repositorio)

En PowerShell:

```powershell
$env:JWT_SECRET = Read-Host "Ingresa una clave aleatoria de al menos 32 caracteres"
.\mvnw.cmd spring-boot:run
```

Swagger queda disponible en `http://localhost:8080/swagger-ui.html`.

## Usuarios y roles

Al iniciar, la aplicación crea el administrador `admin@sonidovivo.cl` con contraseña `admin@123` si ese correo aún no existe en la base de datos. La contraseña se guarda con BCrypt. Las credenciales se pueden configurar con `ADMIN_EMAIL` y `ADMIN_PASSWORD`; cambia la contraseña predeterminada antes de desplegar en producción. Si el usuario ya existe, el inicializador no modifica su cuenta ni su contraseña.

El registro en `POST /api/auth/register` crea siempre cuentas `USER`. La cuenta inicial se crea en la base de datos configurada, por lo que distintas instancias que usan esa misma base comparten el mismo administrador. Para iniciar en otra computadora con la misma cuenta, configura la conexión a esa base mediante `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.

Las lecturas del catálogo son públicas. La creación, actualización y eliminación de productos, categorías y marcas, así como la administración de usuarios, requieren un JWT de un `ADMIN`. `GET /api/auth/me` requiere cualquier sesión válida.

## Endpoints principales

- `POST /api/auth/register` y `POST /api/auth/login`
- `GET /api/auth/me`
- CRUD de productos: `/api/v1/productos`
- CRUD de categorías: `/api/v1/categorias`
- CRUD de marcas: `/api/v1/marcas`
- Swagger/OpenAPI: `/swagger-ui.html`
