# AGENTS.md — Backend (`emmaperu`)

## Estado actual y stack real

- **Java 17** (toolchain de Gradle), **Spring Boot 4.1.2**, Gradle wrapper **9.9.1**, plugin `io.spring.dependency-management` 1.1.7.
- Grupo `com.emmaperu`, versión `0.0.1-SNAPSHOT`; build con Gradle (`build.gradle`, `.\gradlew.bat` en Windows).
- Dependencias declaradas:
  - `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-webmvc`
  - `com.mysql:mysql-connector-j` (runtime)
  - Lombok (`compileOnly`/`annotationProcessor`)
  - `spring-boot-devtools` (`developmentOnly`)
  - JJWT `0.11.5`: `jjwt-api`, `jjwt-impl`, `jjwt-jackson`
  - Tests: starters `spring-boot-starter-data-jpa-test`, `-security-test`, `-webmvc-test`, JUnit Platform Launcher; JUnit 5.
- **No declarado:** `spring-boot-starter-validation`, Flyway/Liquibase, MapStruct, correo, Testcontainers ni base de datos en memoria.
- `src/main/resources/application.yaml` solo contiene `spring.application.name: emmaperu`. No hay datasource, JPA, perfiles, JWT, CORS ni correo configurados.
- Código real: `EmmaperuApplication`, `EmmaperuApplicationTests`, las 19 entidades JPA del núcleo en `domain.entity` (con `AuditableEntity` y `EventCategoryId`, y la relación ManyToMany `User.roles` mediante `user_roles`) y los enums en `domain.enums`. El resto de paquetes existe como directorio vacío; **no hay repositories, DTO, mappers, services, controllers, seguridad ni configuración de datasource/migraciones implementados**.

## Arquitectura backend

Estructura actual de paquetes bajo `com.emmaperu`:

```text
com.emmaperu
├── EmmaperuApplication.java
├── application
│   ├── dto/                 (vacío)
│   ├── mapper/              (vacío)
│   └── service/impl/        (vacío)
├── domain
│   ├── entity/              (entidades JPA del núcleo, AuditableEntity y EventCategoryId)
│   ├── enums/               (enums de estados y tipos)
│   └── repository/          (vacío)
├── security
│   ├── filter/              (vacío)
│   └── util/                (vacío)
└── web
    ├── config/              (vacío)
    ├── controller/          (vacío)
    └── exception/           (vacío)
```

Responsabilidades previstas:

- `web.controller`: endpoints REST y adaptación HTTP; sin lógica de negocio.
- `web.exception`: excepciones de dominio/aplicación y manejo global de errores.
- `web.config`: configuración web, CORS, serialización y propiedades.
- `application.service` e `impl`: casos de uso, reglas de negocio y transacciones.
- `application.dto`: DTO de entrada y salida.
- `application.mapper`: conversión entre entidades y DTO.
- `domain.entity`: entidades JPA; `domain.repository`: repositorios Spring Data.
- `security.filter` y `security.util`: filtros, JWT y utilidades de seguridad. La configuración de seguridad (`security.config`) no existe todavía; crearla cuando se implemente Spring Security.

Dirección de dependencias: `web → application → domain`; `security` es transversal. Los controladores no deben acceder directamente a repositorios ni devolver entidades JPA.

## Convenciones para entidades JPA

> Aplicadas a las entidades JPA del núcleo ya implementadas en `domain.entity`.

- Usar `@Entity` y `@Table(name = "...")` con tablas en plural y `snake_case` (por ejemplo, `events`, `event_ticket_types`). Columnas en `snake_case`; atributos Java en `camelCase`.
- Clave primaria `Long id` con `@GeneratedValue(strategy = GenerationType.IDENTITY)`.
- Dinero con `BigDecimal` (`precision = 10, scale = 2`); porcentajes/tarifas con `BigDecimal` (por ejemplo, `precision = 5, scale = 4`); nunca `double`/`float`.
- Fechas: `Instant` para instantes en UTC (`DATETIME(6)`), `LocalDate` para fechas sin hora (`DATE`). Configurar la aplicación y MySQL en UTC.
- Enums persistidos con `@Enumerated(EnumType.STRING)` (columna `VARCHAR`); nunca ordinales.
- Relaciones `@ManyToOne`/`@OneToOne` con `fetch = FetchType.LAZY` cuando corresponda; usar `mappedBy` en el lado inverso y cargar relaciones necesarias con `@EntityGraph` o consultas específicas.
- Evitar `@Data` de Lombok en entidades JPA; usar `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor` y `@Builder` (con `@Builder.Default` en colecciones y valores iniciales), reservando `@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)` sobre el identificador. No generar `toString` sobre relaciones lazy.
- Campos de auditoría `createdAt`/`updatedAt`; usar `active` o un campo de estado en lugar de borrado físico cuando exista historial.
- Las restricciones e índices (FK, `UNIQUE`, `CHECK`, índices de consulta) deben reflejarse en migraciones SQL, no solo en anotaciones.
- No modelar todavía reglas de negocio no decididas: tipo de cambio de evento/competición, precio por evento vs. por entrada vs. por categoría, cupo por evento/entrada/categoría, impuestos, inscripción individual vs. múltiple, etc. Confirmar primero.

## DTO y mappers

- DTO como `record` de Java en `application.dto`, separados por caso de uso y con nombres `*Request`/`*Response`. No exponer entidades JPA en la API.
- Campos JSON en `camelCase`; fechas en ISO-8601 (UTC para instantes); importes como `BigDecimal`.
- La dependencia de Bean Validation no está declarada. Si se usan `@Valid` o anotaciones `jakarta.validation`, agregar `spring-boot-starter-validation` con aprobación previa y documentarlo.
- Contrato de login pendiente: el frontend guarda `usuarioId` y `expirateAt`, mientras algunos comentarios mencionan `expiresAt`. Acordar el contrato antes de crear el DTO definitivo.
- Mappers manuales como componentes Spring en `application.mapper`; no añadir MapStruct mientras no se apruebe.
- Reglas de mapeo: entidad → DTO de salida; calcular en mapper/servicio campos derivados (`spotsLeft`, `available`, `hasResults`, etiquetas de estado). No disparar consultas lazy fuera de la transacción.

## Repositories, services y controllers

### Repositories

- Interfaces en `domain.repository` que extienden `JpaRepository<Entidad, Long>`.
- Métodos derivados o `@Query`; sin lógica de negocio en repositorios.
- Búsquedas únicas por email, slug, código o documento según el modelo aprobado.
- Para control de cupos, bloquear la fila correspondiente dentro de una transacción (`@Lock(LockModeType.PESSIMISTIC_WRITE)` o actualización atómica) una vez definida la regla de capacidad.

### Services

- Interfaz en `application.service` e implementación en `application.service.impl`; constructor injection, `@Service`.
- `@Transactional` en escrituras y `@Transactional(readOnly = true)` en lecturas cuando aplique.
- Las reglas de negocio viven aquí: validación de estados, cálculo de precios/tarifas/impuestos/cupos, generación única de códigos, expiración de reservas y confirmación de pagos.
- Los pagos y webhooks deben ser idempotentes; un pago aprobado no debe confirmar dos veces una inscripción. No almacenar número de tarjeta, vencimiento, CVV ni tokens sensibles.
- Cualquier integración con pasarela de pago debe quedar detrás de una abstracción acordada; hoy no hay proveedor definido ni código de pagos.
- No implementar autenticación, inscripción, pagos ni módulos administrativos hasta que el contrato y las decisiones de negocio estén confirmados.

### Controllers

- En `web.controller`, anotados con `@RestController`; constructor injection y DTO como entrada/salida.
- Prefijo propuesto `/api/v1/...`, pendiente de confirmar con el frontend (sus comentarios usan `/api/...`). No mezclar prefijos sin decisión.
- Delegar toda la lógica en servicios; no capturar excepciones genéricas en cada método.
- Usar códigos HTTP coherentes (`201` al crear, `204` cuando no hay cuerpo, etc.) y `ResponseEntity` cuando aporte claridad.
- Endpoints públicos de lectura; inscripción y pagos requerirán usuario autenticado; administración requerirá rol `ADMIN` cuando se defina su alcance.
- El área `admin` del frontend son placeholders: no crear endpoints administrativos hasta acordar módulos y permisos.

## Persistencia con MySQL

> La persistencia aún no está configurada; estas son convenciones previstas.

- El driver `mysql-connector-j` está declarado, pero `application.yaml` no tiene datasource. Configurar URL, usuario y contraseña por variables de entorno o perfiles; nunca en el repositorio. La versión de MySQL no está declarada: confirmarla antes de asumir características específicas.
- Cuando se implemente el esquema, usar migraciones versionadas (Flyway o Liquibase; decisión pendiente) y `spring.jpa.hibernate.ddl-auto=validate`. Evitar `create`/`update` en producción.
- Motor InnoDB, charset `utf8mb4`; claves `BIGINT`; nombres `snake_case`; restricciones `UNIQUE` para slugs, códigos, emails normalizados y referencias de proveedor; índices en claves foráneas y columnas de filtro/orden.
- Importes `DECIMAL(10,2)`; moneda `CHAR(3)`; timestamps `DATETIME(6)` en UTC.
- Integridad y concurrencia: una inscripción debe reservar cupo de forma transaccional; las pendientes de pago deben expirar tras un tiempo configurable (decisión de negocio pendiente); los pagos necesitan clave de idempotencia/referencia única; no duplicar una inscripción ni un pago por reintentos.
- Las operaciones con historial no se eliminan físicamente.

## Seguridad y manejo de excepciones

### Seguridad

- Spring Security y JJWT están declarados, pero **no hay** `SecurityFilterChain`, autenticación, JWT funcional, `UserDetailsService`, `PasswordEncoder` ni CORS configurados.
- Implementación prevista: API stateless con JWT (filtro en `security.filter`, utilidades en `security.util`), contraseñas con hash (por ejemplo, BCrypt mediante `PasswordEncoder`) y roles `ADMIN`/`USER` como mínimo, según lo observado en el frontend.
- La política de login del frontend (3 intentos, bloqueo de 30 s, respuesta 423) es una simulación local. Si se traslada al backend, persistir intentos/bloqueo y acordar el contrato de error antes de implementarla.
- Configurar CORS con orígenes permitidos explícitos y credenciales según despliegue; no usar comodines inseguros.
- No registrar tokens, contraseñas, datos de tarjetas ni datos personales completos en logs. Los secretos JWT y de base de datos van por variables de entorno.
- Los webhooks de pago, cuando existan, deben validar firma y ser idempotentes.

### Excepciones

- `web.exception` está vacío. Cuando se implemente, definir excepciones de dominio/aplicación y un manejador global con `@RestControllerAdvice`.
- Respuesta de error uniforme (por ejemplo, `timestamp`, `status`, `code`, `message`, `path` y `fieldErrors`), sin stack traces ni detalles internos.
- Mapear a códigos HTTP adecuados: `400` validación, `401` no autenticado, `403` sin permiso, `404` no encontrado, `409` conflicto/duplicado, `423` bloqueo si se confirma, `500` error interno.
- No manejar errores de negocio con `try/catch` repetidos en controladores; centralizar en el manejador global.

## Pruebas y reglas de modificación

- Existe solo `EmmaperuApplicationTests.contextLoads`. Los starters de test JPA/Security/WebMVC y JUnit 5 están disponibles; no hay Testcontainers ni H2.
- Cuando se agregue lógica, cubrir servicios con pruebas unitarias, controladores con `@WebMvcTest` y repositorios con `@DataJpaTest`; usar pruebas de integración con MySQL cuando el entorno lo permita. Ejecutar `.\gradlew.bat test` y `.\gradlew.bat build`.
- Leer el `AGENTS.md` raíz y este archivo antes de cambiar código.
- No afirmar que existe una funcionalidad no implementada. Si se añade una entidad, endpoint o configuración, actualizar este documento.
- No agregar dependencias, cambiar versiones ni crear configuración de infraestructura sin justificación y aprobación.
- Acordar primero el contrato con el frontend; no inventar rutas, DTO ni reglas de negocio. Mantener los cambios mínimos y respetar la estructura de paquetes existente.
