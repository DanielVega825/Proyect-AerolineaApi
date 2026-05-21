# Plan de Refactorización - Aerolínea API (Arquitectura Limpia & SOLID)

Este documento detalla el plan técnico para refactorizar completamente el proyecto de la aerolínea, cumpliendo con todos los requerimientos de buenas prácticas, seguridad con JWT, concurrencia, validación y documentación OpenAPI/Swagger en Spring Boot 4 y Java 21.

---

## User Review Required

> [!IMPORTANT]
> **Compatibilidad de Versiones (Spring Boot 4 y Java 21)**
> Dado que la versión del parent en el `pom.xml` está configurada como `4.0.6` (una versión simulada o experimental para este ejercicio), se mantendrán las APIs de Spring 6 / Spring Boot 3 que son la base de Java 21 y Jakarta EE 10. Se configurarán dependencias compatibles para JWT, Validación y Swagger.

> [!WARNING]
> **Modelo de Herencia para Usuario**
> Se propone usar la estrategia `InheritanceType.JOINED` para la clase abstracta `Usuario` y sus hijas `Cliente` y `Trabajador`. Esto dividirá las tablas físicamente en la base de datos PostgreSQL, compartiendo la clave primaria (ID) y evitando columnas nulas masivas (lo que ocurriría en `SINGLE_TABLE`).

---

## Open Questions

> [!NOTE]
> **Estrategia para Registro de Usuarios (`/auth/register`)**
> Por defecto, el endpoint de registro creará un usuario de tipo `Cliente` con categoría `BRONCE` y estado `ACTIVO`. Si es necesario registrar trabajadores (como `ADMIN` o `AZAFATA`), se propone que sea mediante un endpoint administrativo `/trabajadores` que solo un `ADMIN` existente pueda consumir, garantizando la seguridad del sistema.

---

## Proposed Changes

Se reorganizará el proyecto completo bajo los paquetes definidos en los requerimientos. Se eliminará el paquete actual `com.generation.daniel.aerolineaapi.model` a favor de `entity` y `enums`.

```mermaid
graph TD
    controller --> service
    service --> service.impl
    service.impl --> repository
    repository --> entity
    service.impl --> mapper
    entity --> enums
    controller --> dto
    dto --> dto.request
    dto --> dto.response
```

---

### 1. Dependencias y Configuración Base

#### [MODIFY] [pom.xml](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/pom.xml)
Se agregarán las dependencias necesarias:
* `spring-boot-starter-security`
* `spring-boot-starter-validation`
* `io.jsonwebtoken:jjwt-api:0.12.5`
* `io.jsonwebtoken:jjwt-impl:0.12.5`
* `io.jsonwebtoken:jjwt-jackson:0.12.5`
* `org.projectlombok:lombok` (para reducir boilerplate en entidades y builders)

#### [NEW] [application.yml](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/resources/application.yml)
Se migrará `application.properties` a un archivo YAML unificado que contendrá perfiles `dev` y `prod`, configuraciones de JWT, base de datos PostgreSQL y configuraciones de auditoría.

---

### 2. Capa de Modelos, Entidades y Enums

Se crearán las entidades relacionales limpias sin ciclos de serialización.

#### [NEW] [Enums](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/enums)
* `EstadoUsuario`: `ACTIVO`, `INACTIVO`, `BLOQUEADO`, `SUSPENDIDO`
* `RolTrabajador`: `ADMIN`, `PILOTO`, `COPILOTO`, `AZAFATA`, `SOPORTE`, `GERENTE`, `OPERADOR`, `SEGURIDAD`, `TECNICO`, `CONTABILIDAD`
* `CategoriaCliente`: `BRONCE`, `PLATA`, `ORO`, `PLATINO`
* `TipoPasajero`: `ADULTO`, `NINO`, `INFANTE`
* `EstadoVuelo`: `PROGRAMADO`, `EN_VUELO`, `ATERRIZANDO`, `CANCELADO`
* `ClaseVuelo`: `ECONOMICA`, `EJECUTIVA`, `PRIMERA_CLASE`
* `EstadoReserva`: `PENDIENTE`, `CONFIRMADA`, `CANCELADA`
* `MetodoPago`: `TARJETA_CREDITO`, `TARJETA_DEBITO`, `PAYPAL`, `TRANSFERENCIA`

#### [NEW] [Usuario.java](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/entity/Usuario.java)
Clase abstracta base. Implementará `UserDetails` de Spring Security para una integración directa y limpia. Usará auditoría de Spring Data (`@CreatedDate`, `@LastModifiedDate`).

#### [NEW] [Cliente.java](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/entity/Cliente.java)
Hereda de `Usuario`. Relación `@OneToMany` hacia `Pasajero` con FetchType.LAZY.

#### [NEW] [Trabajador.java](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/entity/Trabajador.java)
Hereda de `Usuario`. Agrega campos laborales y lógica específica.

#### [NEW] [Pasajero.java](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/entity/Pasajero.java)
Tiene `@ManyToOne` hacia `Cliente`. No contendrá referencias bidireccionales hacia `Reserva`.

#### [NEW] [Vuelo.java](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/entity/Vuelo.java)
Entidad de vuelo. Sin relaciones hacia `Reserva`.

#### [NEW] [Reserva.java](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/entity/Reserva.java)
Propietaria única de las relaciones:
* `Reserva -> @ManyToOne -> Pasajero` (LAZY)
* `Reserva -> @ManyToOne -> Vuelo` (LAZY)

---

### 3. Capa DTO y Mapeadores (Mappers)

Usaremos **Records** de Java 21 para DTOs altamente optimizados e inmutables. Los mappers se crearán como componentes funcionales dedicados.

#### [NEW] [DTOs de Request & Response](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/dto)
* Requests con anotaciones de validación `@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Positive`, `@Future`, `@Past`.
* Responses completamente limpios sin passwords ni dependencias cíclicas.
* Ejemplos de esquemas Swagger para simular llamadas rápidas desde Swagger UI.

---

### 4. Seguridad y Autenticación JWT

#### [NEW] [Security Configs](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/security)
* `JwtService`: Para generar, validar y renovar Access & Refresh Tokens.
* `JwtAuthenticationFilter`: Filtro interceptor para validar la cabecera `Authorization: Bearer <token>`.
* `CustomUserDetailsService`: Consulta la tabla unificada de `usuarios` para cargar credenciales y authorities.
* `SecurityConfig`: Configura la cadena de filtros, CORS, CSRF deshabilitado para APIs REST, y protección de endpoints basados en roles.

---

### 5. Manejo Global de Excepciones

#### [NEW] [Exception Package](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/exception)
* Excepciones personalizadas (`ResourceNotFoundException`, `BadRequestException`, etc.).
* `GlobalExceptionHandler`: Captura excepciones y genera una respuesta consistente en formato:
  ```json
  {
    "timestamp": "2026-05-20T21:22:21Z",
    "status": 400,
    "error": "Bad Request",
    "message": "Detalles del error",
    "path": "/api/v1/vuelos"
  }
  ```

---

### 6. Concurrencia y Lógica de Negocio Async

#### [NEW] [AsyncConfig](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/config/AsyncConfig.java)
Configura un `ThreadPoolTaskExecutor` dedicado para procesar tareas en segundo plano.

#### [MODIFY] [ReservaServiceImpl](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/service/impl/ReservaServiceImpl.java)
Implementa procesos concurrentes para la creación de reservas mediante `@Async` y `CompletableFuture` (ej. cobro electrónico simulado y envío asíncrono de confirmaciones por correo).

---

## Verification Plan

### Automated Tests
* Ejecución de pruebas del contexto de Spring Boot:
  `mvn test`
* Agregaremos pruebas unitarias con JUnit 5 y Mockito para `VueloService` y `ReservaService`.

### Manual Verification
* Lanzar la aplicación usando `mvn spring-boot:run`.
* Probar el login y registro de usuarios, verificar la generación del token JWT.
* Acceder a Swagger UI en `http://localhost:8080/swagger-ui/index.html` para validar toda la especificación OpenAPI y probar endpoints protegidos.
