# Guía Técnica de Arquitectura, Patrones y Conceptos - Aerolínea API

Este documento proporciona una explicación profunda de los patrones de diseño, estrategias arquitectónicas y tecnologías empresariales aplicadas durante la refactorización completa del proyecto **aerolineaapi**. Su objetivo es servir como manual técnico para comprender el "por qué" y el "cómo" de cada decisión de diseño a la luz de los principios SOLID, Clean Architecture y desarrollo listo para producción en Java 21 y Spring Boot 4.

---

## Índice
1. [Estrategia General y Arquitectura Limpia](#1-estrategia-general-y-arquitectura-limpia)
2. [DTOs (Data Transfer Objects) e Inmutabilidad](#2-dtos-data-transfer-objects-e-inmutabilidad)
3. [JPA & Hibernate: Herencia Joined y Carga Perezosa (LAZY)](#3-jpa--hibernate-herencia-joined-y-carga-perezosa-lazy)
4. [JWT (JSON Web Tokens) y Seguridad Sin Estado](#4-jwt-json-web-tokens-y-seguridad-sin-estado)
5. [Concurrencia y Procesamiento Asíncrono Seguro](#5-concurrencia-y-procesamiento-asíncrono-seguro)
6. [Validaciones en Capa de Entrada (Jakarta Validation)](#6-validaciones-en-capa-de-entrada-jakarta-validation)
7. [Manejo Global de Errores y Excepciones](#7-manejo-global-de-errores-y-excepciones)
8. [Selección de Asientos, Concurrencia Pesimista y Expiración por Timeout](#8-selección-de-asientos-concurrencia-pesimista-y-expiración-por-timeout)

---

## 1. Estrategia General y Arquitectura Limpia

La refactorización se centró en aplicar **Clean Architecture** (Arquitectura Limpia), aislando las reglas de negocio de los detalles técnicos (bases de datos, frameworks, UI).

```text
[Cliente/Navegador] 
       │ (JSON de entrada)
       ▼
 [Controlador REST] <─── DTOs (Records inmutables + Validaciones)
       │
       ▼
 [Capa de Servicio] <─── Interfaces que encapsulan las Reglas de Negocio
       │
       ▼
 [Repositorios JPA] <─── Acceso a datos independiente del motor SQL
       │
       ▼
 [Base de Datos] (PostgreSQL)
```

### Principios SOLID Aplicados
*   **Single Responsibility Principle (SRP - Responsabilidad Única):** Cada clase tiene una sola razón para cambiar. Los controladores manejan peticiones HTTP, los mappers traducen objetos, los servicios ejecutan lógica, y las entidades representan el estado de persistencia.
*   **Open/Closed Principle (OCP - Abierto/Cerrado):** La lógica de negocio está expuesta mediante interfaces (`VueloService`, `ReservaService`). Si en el futuro cambia la implementación, no es necesario modificar los controladores que las consumen.
*   **Dependency Inversion Principle (DIP - Inversión de Dependencias):** Los controladores dependen de interfaces de servicios, y los servicios dependen de interfaces de repositorios. Spring inyecta las implementaciones en tiempo de ejecución, eliminando el acoplamiento duro (`new ...`).

---

## 2. DTOs (Data Transfer Objects) e Inmutabilidad

### ¿Qué es un DTO y por qué es peligroso exponer Entidades?
Las **Entidades JPA** representan tablas en la base de datos y contienen relaciones complejas, claves primarias/foráneas e información sensible (como contraseñas o tokens). 
Exponer una entidad directamente en un endpoint de la API REST presenta serios riesgos:
1.  **Seguridad:** Podríamos filtrar el password cifrado de un usuario o permitir que un cliente modifique campos internos enviando un JSON malicioso.
2.  **Ciclos de Serialización (Recursividad):** Si un Vuelo tiene Reservas y una Reserva tiene un Vuelo, la librería Jackson (que convierte Java a JSON) entrará en un ciclo infinito de serialización y la petición fallará con un error de stack overflow.
3.  **Acoplamiento:** Cualquier cambio en la columna de una base de datos rompería inmediatamente el contrato JSON firmado con el cliente/frontend.

### La Solución: Java 21 Records como DTOs
Los **Records** de Java 21 son clases de datos especiales que por diseño son **inmutables** (sus variables son `final`), tienen una sintaxis limpia de una sola línea, y autogeneran métodos como `constructor`, `equals()`, `hashCode()` y `toString()`.

#### Ejemplo de Código: VueloRequest (DTO de Entrada)
```java
public record VueloRequest(
    @NotBlank(message = "El origen es obligatorio")
    @Size(min = 3, max = 100)
    String origen,

    @NotBlank(message = "El destino es obligatorio")
    @Size(min = 3, max = 100)
    String destino,

    @NotNull(message = "La fecha y hora son obligatorias")
    @Future(message = "La fecha debe ser en el futuro")
    LocalDateTime fechaHora,

    @NotNull(message = "El estado es obligatorio")
    EstadoVuelo estado
) {}
```

#### Traducción Transparente mediante Mappers Dedicados
Los **Mappers** son componentes funcionales que aíslan la conversión entre Entidades y DTOs:
```java
@Component
public class VueloMapper {
    
    public VueloResponse toResponse(Vuelo entity) {
        if (entity == null) return null;
        return new VueloResponse(
            entity.getId(),
            entity.getOrigen(),
            entity.getDestino(),
            entity.getFechaHora(),
            entity.getEstado()
        );
    }
}
```

---

## 3. JPA & Hibernate: Herencia Joined y Carga Perezosa (LAZY)

### JPA vs Hibernate
*   **JPA (Java Persistence API / Jakarta Persistence):** Es una **especificación** estándar de Java (un conjunto de reglas e interfaces) que define cómo mapear objetos Java a bases de datos relacionales de forma declarativa.
*   **Hibernate:** Es la **implementación** u ORM (Object-Relational Mapping) concreta. Es el motor real bajo el capó que lee las anotaciones JPA de Spring y genera las sentencias SQL nativas para PostgreSQL.

### Estrategia de Herencia: `InheritanceType.JOINED`
Para modelar que un `Cliente` y un `Trabajador` son tipos específicos de `Usuario`, usamos la estrategia de **Tabla Unida (Joined)**. 

```text
       usuarios (Tabla Base: id, nombre, email, password, etc.)
        /    \
       /      \  (Clave foránea id enlazada a la tabla base)
      ▼        ▼
  clientes    trabajadores (Tablas hijas con datos específicos)
```

*   **¿Por qué no SINGLE_TABLE?** En `SINGLE_TABLE` todas las columnas de clientes y trabajadores se guardan en una sola gran tabla. Esto genera una gran cantidad de columnas `NULL` (las columnas específicas de trabajador son nulas para clientes y viceversa), violando las formas normales de base de datos.
*   **¿Por qué JOINED?** Separa físicamente los datos relacionales. La tabla `usuarios` contiene las credenciales de seguridad. Si el usuario es un cliente, se hace un JOIN implícito a la tabla `clientes` usando la misma clave primaria. Esto garantiza la integridad referencial y optimiza el almacenamiento.

#### Ejemplo de Código: Herencia de Entidades
```java
@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String username;
    
    @Column(nullable = false)
    private String password;
    // ...
}

@Entity
@Table(name = "clientes")
@PrimaryKeyJoinColumn(name = "usuario_id")
public class Cliente extends Usuario {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaCliente categoria;
    
    @OneToMany(mappedBy = "cliente", fetch = FetchType.LAZY)
    private List<Pasajero> pasajeros;
}
```

### Carga Perezosa (`FetchType.LAZY`)
Por defecto, al consultar un objeto que tiene relaciones (por ejemplo, un Cliente que tiene Pasajeros), JPA podría intentar traer automáticamente todos los Pasajeros de la base de datos de forma inmediata (`EAGER`). Esto genera el problema de rendimiento **N+1 Queries** (una consulta para el cliente y N consultas adicionales para sus pasajeros).

Al definir la relación como **`LAZY`**, le indicamos a Hibernate que **no traiga los datos de la relación hasta que explícitamente invoquemos su método getter (`cliente.getPasajeros()`)**. Esto reduce drásticamente el consumo de memoria y la carga sobre la base de datos.

---

## 4. JWT (JSON Web Tokens) y Seguridad Sin Estado

En las arquitecturas web tradicionales, el servidor guarda el estado del usuario en una "Sesión" (`HttpSession`) del lado del servidor y envía una cookie (`JSESSIONID`) al navegador. Sin embargo, en APIs REST empresariales modernas que deben escalar en la nube (con múltiples servidores en paralelo), las sesiones no son viables porque requieren que todos los servidores compartan memoria.

### Autenticación Stateless (Sin Estado)
Usamos **JWT** para lograr una arquitectura totalmente stateless. 
1. El usuario envía sus credenciales al endpoint `/auth/login`.
2. El servidor valida las credenciales contra la base de datos (con **BCrypt** para comparar el hash de la contraseña).
3. Si son válidas, el servidor firma digitalmente un **Token JWT** usando una clave secreta privada y lo devuelve al cliente.
4. Para todas las futuras peticiones a endpoints protegidos, el cliente envía el token en la cabecera `Authorization: Bearer <token>`.
5. El servidor simplemente verifica la firma criptográfica del token recibida en cada petición, sin necesidad de consultar bases de datos de sesión o almacenamiento local.

```text
[Cliente] ──────────────────── Login (username/password) ───────────────────► [Servidor]
[Cliente] ◄─────────────── Retorna Access & Refresh Token ────────────────── [Servidor] (Firma con JWT Secret)

[Cliente] ── Petición HTTP + Cabecera: Bearer <Access Token> ───────────────► [Servidor] (Verifica firma y da acceso)
```

### Access vs Refresh Tokens
*   **Access Token:** Tiene un tiempo de expiración corto (ej: 1 día o minutos) para mitigar el riesgo si el token es interceptado por un tercero.
*   **Refresh Token:** Tiene un tiempo de vida largo (ej: 7 días) y se guarda de forma segura. Sirve exclusivamente para solicitar un nuevo Access Token cuando este expire sin obligar al usuario a iniciar sesión nuevamente.

#### Ejemplo de Código: Validación en JwtAuthenticationFilter
```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        final String jwt = authHeader.substring(7);
        final String username = jwtService.extractUsername(jwt);
        
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
            if (jwtService.isTokenValid(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}
```

---

## 5. Concurrencia y Procesamiento Asíncrono Seguro

Cuando un cliente realiza una reserva, el sistema debe efectuar múltiples pasos:
1. Validar el vuelo y los asientos en la base de datos.
2. Guardar la reserva en estado "PENDIENTE".
3. **Paso Pesado:** Comunicarse con una pasarela bancaria externa de pagos (que puede tardar 2-5 segundos).
4. **Paso Pesado:** Generar un PDF y enviar un correo electrónico de confirmación (que puede tardar otros 2 segundos).

Si ejecutamos todo esto de manera síncrona en el mismo hilo de la petición HTTP (`http-nio-8080-exec-*`), el cliente experimentará una latencia inaceptable (de 5 a 10 segundos esperando a que el navegador cargue), bloqueando recursos del servidor y limitando la capacidad de usuarios concurrentes.

### La Solución: Hilos de Ejecución Asíncronos (`@Async` y `CompletableFuture`)
Dividimos la transacción en dos partes:
*   **Operación Crítica (Síncrona):** Validación rápida e inserción en la base de datos de la reserva en estado PENDIENTE. Retorna una respuesta inmediata al usuario en menos de 100 ms.
*   **Operaciones Secundarias (Asíncronas):** El procesamiento de pago electrónico externo y la generación/envío de notificaciones se delegan a un pool de hilos de trabajo configurado en segundo plano (`AsyncConfig`).

#### Ejemplo de Código: ReservaServiceImpl (Lógica Asíncrona)
```java
@Override
@Transactional
public ReservaResponse save(ReservaRequest request) {
    // 1. Lógica síncrona rápida
    Pasajero pasajero = pasajeroRepository.findById(request.pasajeroId()).orElseThrow(...);
    Vuelo vuelo = vueloRepository.findById(request.vueloId()).orElseThrow(...);
    
    Reserva reserva = new Reserva();
    reserva.setCodigoReserva(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    reserva.setPasajero(pasajero);
    reserva.setVuelo(vuelo);
    reserva.setEstado(EstadoReserva.PENDIENTE);
    
    Reserva guardada = reservaRepository.save(reserva);
    
    // 2. Ejecutar tareas pesadas concurrentemente en segundo plano sin bloquear al cliente
    CompletableFuture.runAsync(() -> {
        procesarPagoYNotificar(guardada, request.metodoPago());
    }, taskExecutor); // Utiliza nuestro ThreadPoolTaskExecutor personalizado
    
    return reservaMapper.toResponse(guardada);
}

private void procesarPagoYNotificar(Reserva reserva, MetodoPago metodoPago) {
    try {
        log.info("Iniciando cobro electrónico de la reserva: {}", reserva.getCodigoReserva());
        Thread.sleep(3000); // Simulación de retraso de red con el banco
        
        reserva.setEstado(EstadoReserva.CONFIRMADA);
        reservaRepository.save(reserva);
        log.info("Pago exitoso. Reserva {} CONFIRMADA", reserva.getCodigoReserva());
        
        // Simular envío de correo electrónico
        Thread.sleep(1500);
        log.info("Notificación de reserva enviada al cliente.");
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        log.error("Error en la ejecución asíncrona de la reserva", e);
    }
}
```

---

## 6. Validaciones en Capa de Entrada (Jakarta Validation)

La validación es la primera línea de defensa del sistema. En lugar de procesar datos erróneos y esperar a que la base de datos falle con restricciones de integridad (lo cual es costoso e inseguro), validamos la sintaxis tan pronto como el JSON entra al controlador REST usando el framework **Jakarta Validation** (anteriormente conocido como JSR-380 / Hibernate Validator).

### Ventajas de Validar en el DTO
*   **Defensa Temprana:** Si el cliente envía un correo con formato inválido o una fecha pasada, la petición se rechaza inmediatamente en la capa HTTP sin consumir recursos de base de datos.
*   **Respuestas Limpias:** Permite interceptar las validaciones fallidas y construir una respuesta legible indicando exactamente qué campo falló y por qué.

#### Ejemplo de Código: Controller interceptor (`@Valid`)
```java
@PostMapping
@Operation(summary = "Crear un nuevo vuelo")
public ResponseEntity<VueloResponse> createVuelo(@Valid @RequestBody VueloRequest request) {
    VueloResponse response = vueloService.save(request);
    return new ResponseEntity<>(response, HttpStatus.CREATED);
}
```

Las anotaciones decoradoras del Record (`@NotBlank`, `@NotNull`, `@Size`, `@Future`) actúan como reglas estrictas de entrada de datos validadas automáticamente por el framework antes de ejecutar el código del controlador.

---

## 7. Manejo Global de Errores y Excepciones

Un API empresarial para producción nunca debe mostrar al cliente final trazas de error Java (StackTrace) ni páginas genéricas de error del servidor de aplicaciones (como las típicas pantallas HTML de Tomcat con estado 500). Esto expone detalles de infraestructura interna (riesgo de seguridad) y ofrece una mala experiencia de integración.

### Centralización con `@RestControllerAdvice`
Utilizamos `@RestControllerAdvice` para crear un interceptor global que captura cualquier excepción no controlada en el flujo de negocio y la transforma automáticamente en un objeto JSON con estructura estandarizada y el código de estado HTTP adecuado.

#### Ejemplo de Código: GlobalExceptionHandler
```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Captura excepciones de validación de esquemas JSON (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request - Errores de Validación");
        body.put("message", errors);
        body.put("path", request.getRequestURI());

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    // 2. Captura cuando un recurso solicitado no existe en la base de datos
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.NOT_FOUND.value());
        body.put("error", "Not Found");
        body.put("message", ex.getMessage());
        body.put("path", request.getRequestURI());

        return new ResponseEntity<>(body, HttpStatus.NOT_FOUND);
    }
}
```

### Respuestas Resultantes Uniformes
Si un cliente intenta buscar un vuelo con un ID que no existe, en lugar de un error genérico, recibe:
```json
{
  "timestamp": "2026-05-20T22:05:00",
  "status": 404,
  "error": "Not Found",
  "message": "Vuelo no encontrado con ID: 99",
  "path": "/vuelos/99"
}
```
Y si intenta crear un vuelo con campos vacíos, recibe:
```json
{
  "timestamp": "2026-05-20T22:05:30",
  "status": 400,
  "error": "Bad Request - Errores de Validación",
  "message": {
    "origen": "El origen es obligatorio",
    "fechaHora": "La fecha y hora del vuelo deben ser en el futuro"
  },
  "path": "/vuelos"
}
```
Esto le permite al frontend procesar el error programáticamente y mostrar alertas sumamente claras al usuario final.

---

## 8. Selección de Asientos, Concurrencia Pesimista y Expiración por Timeout

Para brindar soporte al pasajero en la selección de asientos y garantizar la integridad referencial y de negocio frente a múltiples peticiones concurrentes, se ha diseñado un ciclo de vida robusto para la retención y asignación de asientos.

### 1. Bloqueo de Asientos para Evitar Solapamientos concurrentes (Condición de Carrera)

Cuando múltiples usuarios intentan apartar el **mismo asiento** en el **mismo vuelo** en el mismo milisegundo, existe el riesgo de que ambos vean el asiento como "libre" y la base de datos acepte ambas reservas (solapamiento).
Para evitar esto, aplicamos un **Bloqueo Pesimista de Escritura** (`PESSIMISTIC_WRITE`) a nivel de base de datos sobre la entidad `Vuelo` antes de validar la disponibilidad del asiento:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT v FROM Vuelo v WHERE v.id = :id")
Optional<Vuelo> findByIdWithLock(@Param("id") Long id);
```

#### Flujo de la Transacción en `ReservaServiceImpl.save()`:
1. Se abre una transacción base.
2. Se solicita el vuelo con `vueloRepository.findByIdWithLock(request.vueloId())`. Esto genera un `SELECT ... FOR UPDATE` en SQL, bloqueando ese registro de vuelo para cualquier otra transacción concurrente.
3. Se verifica si el asiento está ocupado mediante el método `isAsientoOcupado(...)`.
4. Si está disponible, se guarda la reserva en estado `PENDIENTE`.
5. Se confirma la transacción (Commit), lo cual libera el bloqueo en la fila del vuelo y permite que otras peticiones evalúen sus propios asientos.
Esto garantiza un orden secuencial (serializable) estricto de asignación para cada vuelo, eliminando por completo condiciones de carrera y sobre-ventas.

### 2. Tiempo Límite de Proceso de Reserva (Timeout de Checkout)

Para evitar que un asiento quede indefinidamente bloqueado si el usuario abandona la pasarela de pagos o cierra su navegador, implementamos un mecanismo de expiración por tiempo (Timeout):
* Al guardar la reserva en estado `PENDIENTE`, se establece el campo `fechaExpiracion` a exactamente **10 minutos en el futuro** (`LocalDateTime.now().plusMinutes(10)`).
* La consulta de disponibilidad `isAsientoOcupado(...)` considera que un asiento está ocupado solo si la reserva está activa (`PENDIENTE` o `CONFIRMADA`) y la `fechaExpiracion` es futura o nula:
  ```sql
  SELECT COUNT(r) > 0 FROM Reserva r 
  WHERE r.vuelo.id = :vueloId AND r.asiento.id = :asientoId 
    AND r.estadoReserva IN :estados 
    AND (r.fechaExpiracion IS NULL OR r.fechaExpiracion > :now)
  ```
* Si pasan los 10 minutos sin realizar el pago, el asiento queda libre automáticamente para que otros pasajeros puedan seleccionarlo.

### 3. Liberación Programada en Segundo Plano (Scheduler)

Además de liberar el asiento automáticamente para nuevas búsquedas, un programador periódico (`ReservaScheduler`) se ejecuta cada 60 segundos buscando reservas pendientes expiradas y actualizándolas formalmente en la base de datos a estado `CANCELADA`:

```java
@Scheduled(fixedRate = 60000)
@Transactional
public void liberarReservasExpiradas() {
    LocalDateTime now = LocalDateTime.now();
    List<Reserva> expiradas = reservaRepository.findByEstadoReservaAndFechaExpiracionBefore(
        EstadoReserva.PENDIENTE, 
        now
    );
    for (Reserva reserva : expiradas) {
        reserva.setEstadoReserva(EstadoReserva.CANCELADA);
        reserva.setFechaExpiracion(null);
        reservaRepository.save(reserva);
    }
}
```

Este esquema de tres capas (Locking Pesimista -> Expiración en Query -> Sweep del Scheduler) provee una solución industrial para sistemas de reservas de alta concurrencia.
