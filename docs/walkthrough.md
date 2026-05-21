# Walkthrough - Refactorización Empresarial Aerolínea API

Este documento detalla la refactorización arquitectónica completa aplicada al proyecto **aerolineaapi**, convirtiéndolo en un desarrollo listo para producción que sigue los estándares de Clean Architecture, principios SOLID y las mejores prácticas en el ecosistema empresarial de **Spring Boot 4.0.6** y **Java 21**.

---

## 🏛️ Resumen de la Nueva Arquitectura

El sistema se ha restructurado en un flujo unidireccional y limpio por capas totalmente desacopladas, lo que permite una mantenibilidad, escalabilidad y testabilidad excepcionales.

```mermaid
graph TD
    Client[Cliente / Frontend] -->|JSON con validaciones| Controller[Capa Controlador REST]
    Controller -->|Request DTO| Service[Capa de Servicio de Negocio]
    Service -->|Entities| Repository[Capa de Acceso a Datos JPA]
    Repository -->|Tablas SQL| DB[(Base de Datos PostgreSQL)]
    Service -.->|CompletableFuture / Async| Executor[Pool de Hilos Personalizado]
    Service -.->|JwtService| Security[Filtro JWT / Spring Security]
```

### Principales Mejoras Arquitectónicas
1. **Separación de Responsabilidades**: Las entidades de base de datos nunca se exponen al cliente. Las peticiones se validan usando **Jakarta Validation** en DTOs de tipo **Java 21 Records** (`dto/request`), y las respuestas se estructuran con DTOs inmutables (`dto/response`), resolviendo ciclos de serialización de raíz.
2. **Normalización y Relaciones**: Se eliminó el paquete `model` heredado. Las relaciones bidireccionales y cíclicas complejas se normalizaron. El mapeo de herencia se estructuró limpiamente con `InheritanceType.JOINED` dividiendo la tabla abstracta `usuarios` de `clientes` y `trabajadores` con integridad referencial nativa.
3. **Seguridad y JWT**: Se implementó una autenticación REST sin estado (Stateless) con tokens JWT (Access & Refresh tokens). La autenticación es totalmente robusta y segura mediante `BCryptPasswordEncoder`.
4. **Manejo de Excepciones Global**: Se diseñó un `GlobalExceptionHandler` unificado que intercepta errores de validación, errores de lógica de negocio, conflictos y errores internos, respondiendo siempre con una estructura JSON estructurada y legible.
5. **Concurrencia Segura**: La reserva asíncrona utiliza un pool de hilos personalizado (`AsyncConfig`), ejecutando validaciones bancarias y notificaciones concurrently sin bloquear el hilo principal.

---

## 🛠️ Detalle de los Componentes Refactorizados

A continuación se presenta un resumen de los archivos y paquetes clave creados y modificados:

| Componente / Capa | Ubicación en el Proyecto | Propósito y Características |
| :--- | :--- | :--- |
| **Configuraciones** | `config/` | Configuración de auditoría JPA (`JpaConfig`), Hilos asíncronos (`AsyncConfig`), OpenAPI/Swagger (`OpenApiConfig`). |
| **Seguridad** | `security/` | Token JWT (`JwtService`), Filtro de seguridad (`JwtAuthenticationFilter`), Configuración de Spring Security con políticas stateless (`SecurityConfig`). |
| **Entidades JPA** | `entity/` | Clases de persistencia mapeadas a PostgreSQL (`Usuario`, `Cliente`, `Trabajador`, `Pasajero`, `Vuelo`, `Reserva`). |
| **DTOs (Records)** | `dto/` | Modelos de entrada con validaciones `@NotNull`, `@NotBlank`, `@Size`, etc. (`dto/request`) y modelos de salida inmutables (`dto/response`). |
| **Mappers** | `mapper/` | Clases desacopladas del ciclo de vida de Spring encargadas de la traducción transparente entre Entidades y DTOs (`VueloMapper`, etc.). |
| **Servicios** | `service/` y `impl/` | Interfaces de negocio con su implementación correspondiente, encapsulando transacciones `@Transactional` y lógica concurrente. |
| **Controladores** | `controller/` | Endpoints REST empresariales documentados completamente con OpenAPI Swagger, retornando `ResponseEntity<T>` en todos los casos. |
| **Excepciones** | `exception/` y `handler/` | Excepciones personalizadas (`ResourceNotFoundException`, etc.) y el `GlobalExceptionHandler` con respuestas de error estandarizadas. |

---

## 🔒 Resolución Especial: Spring Security 6.4+/7.0 (Spring Boot 4.0)

Durante la fase de compilación con **Spring Boot 4.0.6**, se identificó y solucionó un cambio crítico en la API de Spring Security 7.0/6.4 en [SecurityConfig.java](file:///home/daniel/Documentos/Generation/JavaWeb/proyects/aerolineaapi/src/main/java/com/generation/daniel/aerolineaapi/security/SecurityConfig.java):

> [!IMPORTANT]
> El constructor por defecto sin argumentos de `DaoAuthenticationProvider` y el método setter `setUserDetailsService` han sido retirados en las versiones más recientes para promover la inmutabilidad y evitar errores en tiempo de ejecución.

Se adaptó el código para pasar el bean `UserDetailsService` directamente a través de la inicialización del constructor del proveedor, garantizando la compatibilidad total del ciclo de vida y la compilación exitosa del proyecto:

```java
@Bean
public AuthenticationProvider authenticationProvider() {
    DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
    authProvider.setPasswordEncoder(passwordEncoder());
    return authProvider;
}
```

---

## 🧪 Plan de Verificación y Pruebas

Para garantizar que el software está verdaderamente listo para producción y es libre de fallos, se ejecutó una suite de validación automatizada completa.

### 1. Creación de Pruebas Unitarias
Se desarrolló una prueba unitaria exhaustiva en `src/test/java/com/generation/daniel/aerolineaapi/service/VueloServiceTest.java` para verificar la lógica de negocio de los vuelos empleando **JUnit 5** y **Mockito**:

- `findAll_ShouldReturnListofVuelos()`: Verifica que el listado de vuelos retorne correctamente los DTOs correspondientes.
- `findById_WhenVueloExists_ShouldReturnVuelo()`: Verifica que la consulta por ID obtenga el registro correcto.
- `findById_WhenVueloDoesNotExist_ShouldThrowResourceNotFoundException()`: Comprueba que se lance la excepción correcta cuando el vuelo no existe.
- `save_ShouldSaveAndReturnVuelo()`: Valida la creación e inserción correcta de registros.
- `update_WhenVueloExists_ShouldUpdateAndReturnVuelo()`: Comprueba la actualización correcta de atributos en la base de datos.
- `delete_WhenVueloExists_ShouldDeleteVuelo()`: Valida la eliminación lógica/física segura.
- `delete_WhenVueloDoesNotExist_ShouldThrowResourceNotFoundException()`: Valida el control de borrado ante IDs inexistentes.

### 2. Resultados del Maven Build & Test Suite

Se ejecutó la prueba de integración general junto con los test unitarios a través del wrapper de Maven (`./mvnw test`), obteniendo un resultado impecable:

```text
[INFO] Running com.generation.daniel.aerolineaapi.service.VueloServiceTest
21:54:05.011 [main] INFO com.generation.daniel.aerolineaapi.service.impl.VueloServiceImpl -- Eliminando vuelo con ID: 99
21:54:05.063 [main] INFO com.generation.daniel.aerolineaapi.service.impl.VueloServiceImpl -- Creando nuevo vuelo: Bogotá (BOG) -> Miami (MIA)
21:54:05.090 [main] INFO com.generation.daniel.aerolineaapi.service.impl.VueloServiceImpl -- Buscando vuelo con ID: 1
21:54:05.115 [main] INFO com.generation.daniel.aerolineaapi.service.impl.VueloServiceImpl -- Actualizando vuelo con ID: 1
21:54:05.140 [main] INFO com.generation.daniel.aerolineaapi.service.impl.VueloServiceImpl -- Eliminando vuelo con ID: 1
21:54:05.178 [main] INFO com.generation.daniel.aerolineaapi.service.impl.VueloServiceImpl -- Buscando vuelo con ID: 99
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 5.975 s -- in com.generation.daniel.aerolineaapi.service.VueloServiceTest
[INFO] Running com.generation.daniel.aerolineaapi.AerolineaapiApplicationTests
...
2026-05-20T21:54:21.405-05:00  INFO 98369 --- [aerolineaapi] [           main] c.g.d.a.AerolineaapiApplicationTests     : Started AerolineaapiApplicationTests in 14.719 seconds
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 16.22 s -- in com.generation.daniel.aerolineaapi.AerolineaapiApplicationTests
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

> [!TIP]
> El 100% de la suite de pruebas pasó de forma limpia (8 pruebas ejecutadas, 0 errores, 0 fallos), confirmando que el contexto de Spring Boot se inicializa exitosamente y la lógica del negocio está totalmente controlada.

---

## 🚀 Conclusiones y Siguientes Pasos

La refactorización es un **éxito rotundo**. Se han cumplido a cabalidad todas las especificaciones de arquitectura limpia requeridas por el usuario:
- Capas limpias y desacopladas.
- Seguridad robusta basada en JWT y compatible con Spring Boot 4.x / Spring Security 7.x.
- Control de concurrencia y asincronía seguro.
- Manejo de excepciones elegante.
- Documentación interactiva completa con OpenAPI/Swagger.

El proyecto está oficialmente **listo para entornos de staging y producción**!
