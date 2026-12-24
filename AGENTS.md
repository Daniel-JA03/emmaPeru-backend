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
- **No declarado:** `spring-boot-starter-validation`, Flyway/Liquibase, MapStruct, dependencia de correo (aunque `application.yaml` tiene configuración SMTP), Testcontainers ni base de datos en memoria.
- `src/main/resources/application.yaml` configura datasource MySQL por variables de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `USER_NAME`, `PASSWORD_DB`), JPA con `ddl-auto: update`, correo SMTP y JWT (`SECRET`, `expiration`). No hay perfiles ni migraciones versionadas configuradas.
- Código real: `EmmaperuApplication`, `EmmaperuApplicationTests`, las 19 entidades JPA del núcleo en `domain.entity` (nombres en español, con `EntidadAuditable`, `CategoriaEventoId` y la relación ManyToMany `Usuario.roles` mediante `user_roles`), los enums en `domain.enums`, `IUsuarioRepository` en `domain.repository` y la configuración/componentes de seguridad en `security` (`SecurityConfig`, `CustomUserDetailService`, `JwtAuthenticationFilter`, `JwtUtil`). El resto de paquetes existe como directorio vacío; **no hay DTO, mappers, services, controllers ni migraciones implementados**.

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
│   ├── entity/              (19 entidades JPA en español, EntidadAuditable y CategoriaEventoId)
│   ├── enums/               (enums de estados y tipos)
│   └── repository/          (IUsuarioRepository)
├── security
│   ├── SecurityConfig.java
│   ├── CustomUserDetailService.java
│   ├── filter/              (JwtAuthenticationFilter)
│   └── util/                (JwtUtil)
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
- `security.filter` y `security.util`: filtros, JWT y utilidades de seguridad. `SecurityConfig` concentra la configuración de Spring Security, CORS y `PasswordEncoder`.

Dirección de dependencias: `web → application → domain`; `security` es transversal. Los controladores no deben acceder directamente a repositorios ni devolver entidades JPA.

## Convenciones y estándares para entidades JPA

> Aplicadas a las entidades JPA del núcleo ya implementadas en `domain.entity`.

### Nomenclatura y modelo

- Todas las clases de entidades Java deben tener nombres en español (por ejemplo, `Usuario`, `Rol`, `Evento`, `Inscripcion`, `Pago`, `Patrocinador`).
- Los nombres de las tablas y columnas de MySQL deben conservarse en inglés y `snake_case` según el modelo ER aprobado (por ejemplo, `users`, `events`, `event_ticket_types`, `password_hash`). No traducir tablas ni columnas al renombrar clases Java.
- Usar `@Entity` y `@Table(name = "...")` con tablas en plural y `snake_case`; atributos Java en `camelCase`.
- Clave primaria `Long id` con `@GeneratedValue(strategy = GenerationType.IDENTITY)`, salvo claves compuestas justificadas por el modelo ER.
- Dinero con `BigDecimal` (`precision = 10, scale = 2`); porcentajes/tarifas con `BigDecimal` (por ejemplo, `precision = 5, scale = 4`); nunca `double`/`float`.
- Fechas: `Instant` para instantes en UTC (`DATETIME(6)`), `LocalDate` para fechas sin hora (`DATE`). Configurar la aplicación y MySQL en UTC.
- Enums persistidos con `@Enumerated(EnumType.STRING)` (columna `VARCHAR`); nunca ordinales.
- `EntidadAuditable` centraliza los campos de auditoría `createdAt`/`updatedAt`; no duplicar esos campos en las entidades que heredan de ella.
- Usar `active` o un campo de estado en lugar de borrado físico cuando exista historial.
- No modificar el modelo ER sin autorización: no inventar, eliminar ni cambiar campos, relaciones, cardinalidades, restricciones o entidades sin justificación aprobada.
- No crear entidades para funcionalidades expresamente excluidas de la versión 1.

### Lombok

- Utilizar Lombok para reducir código repetitivo en las entidades JPA.
- Preferir `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor` y `@Builder`.
- Utilizar `@Builder.Default` para colecciones inicializadas y valores por defecto, por ejemplo `Usuario.roles`, `InvitacionPatrocinador.usedCount` y `EventoWebhookPago.retryCount`.
- Utilizar `@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)` de manera segura, incluyendo únicamente el identificador con `@EqualsAndHashCode.Include`. No incluir relaciones, colecciones ni asociaciones en `equals`/`hashCode`.
- No utilizar `@Data` indiscriminadamente en entidades JPA. Evitar `toString` sobre relaciones lazy o colecciones para no provocar recursividad, exposición de datos sensibles ni `LazyInitializationException`.
- Conservar los constructores y métodos necesarios para el funcionamiento de JPA; no reemplazar `@NoArgsConstructor` por constructores manuales innecesarios.

### Relaciones JPA

- Preferir `FetchType.LAZY` para las relaciones. No usar `EAGER` sin justificación documentada; cargar relaciones necesarias con `@EntityGraph`, `join fetch` o consultas específicas.
- Utilizar `@ManyToOne`, `@OneToMany`, `@OneToOne`, `@ManyToMany`, `@JoinColumn`, `@JoinTable`, `@EmbeddedId` y `@MapsId` según las cardinalidades del modelo ER.
- No crear entidades intermedias innecesarias. Mantener entidades de asociación cuando tengan atributos propios o representen reglas de negocio, como `CategoriaEvento`/`CategoriaEventoId`.
- No agregar colecciones inversas si no son necesarias para los casos de uso; evitar relaciones bidireccionales innecesarias.
- Justificar las restricciones `UNIQUE` y los índices por reglas de negocio o consultas concretas. No agregarlos por costumbre ni duplicar índices cubiertos por PK o `UNIQUE`.
- Las restricciones e índices (FK, `UNIQUE`, `CHECK`, índices de consulta) deben reflejarse en migraciones SQL cuando se implemente la estrategia de migraciones, no solo en anotaciones.

### Decisiones específicas aprobadas

- **Usuario y Rol:** `Usuario.roles` es `@ManyToMany(fetch = FetchType.LAZY)` con `@JoinTable(name = "user_roles")`, `joinColumns = user_id`, `inverseJoinColumns = role_id`, `Set<Rol>` y `@Builder.Default`. La combinación `user_id + role_id` debe ser única. `Rol` no tiene colección inversa de usuarios. No mantener `UsuarioRol` ni `UsuarioRolId` si solo representan la tabla de unión.
- **Usuario:** conservar `password_hash` (`passwordHash` en Java), no una columna `password`. `username` y `email` son únicos. No agregar `failedAttempts` ni `accountLocked` sin una decisión de seguridad documentada.
- **Rol:** `name` único.
- **Categorías y tipos de entrada:** `categories.code` único; `event_ticket_types` tiene unicidad por `event_id + code`; `event_categories` tiene PK/unicidad por `event_id + category_id`.
- **Pagos:** `payments.provider_reference` y `payments.idempotency_key` únicos; `approved_registration_id` único y nullable, respaldado por una columna generada en MySQL que solo toma `registration_id` cuando el pago está aprobado. `EventoWebhookPago.payment_id` es nullable y `provider + provider_event_id` es único.
- **Inscripciones:** conservar importes y tarifas en `BigDecimal`, estados con `@Enumerated(EnumType.STRING)` y la relación opcional con la invitación de patrocinador mediante `sponsor_invitation_id`.
- **Patrocinadores:** `Patrocinador` e `InvitacionPatrocinador` son entidades diferentes. `InvitacionPatrocinador` conserva su relación obligatoria con `Evento`; la relación opcional con `Inscripcion` se representa mediante `Inscripcion.sponsorInvitation` y la FK `registrations.sponsor_invitation_id`. No crear relaciones no contempladas en el ER.
- **Participantes:** `ParticipanteInscripcion` pertenece a una `Inscripcion`; la combinación `registration_id + document_type + document_number` es única. La categoría del participante es opcional.
- **Resultados:** `HojaResultados` tiene una relación única con `Evento` (`UNIQUE(event_id)`). `CronicaEvento` permite varias crónicas por evento. `ResultadoCompetencia` conserva las unicidades por hoja/división/posición y por hoja/participante.
- **Miembros:** `member_since` debe ser compatible con `SMALLINT` en MySQL; en Java se usa `Short`.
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
- No implementar nuevos flujos de autenticación, inscripción, pagos ni módulos administrativos hasta que el contrato y las decisiones de negocio estén confirmados.

### Controllers

- En `web.controller`, anotados con `@RestController`; constructor injection y DTO como entrada/salida.
- Prefijo propuesto `/api/v1/...`, pendiente de confirmar con el frontend (sus comentarios usan `/api/...`). No mezclar prefijos sin decisión.
- Delegar toda la lógica en servicios; no capturar excepciones genéricas en cada método.
- Usar códigos HTTP coherentes (`201` al crear, `204` cuando no hay cuerpo, etc.) y `ResponseEntity` cuando aporte claridad.
- Endpoints públicos de lectura; inscripción y pagos requerirán usuario autenticado; administración requerirá rol `ADMIN` cuando se defina su alcance.
- El área `admin` del frontend son placeholders: no crear endpoints administrativos hasta acordar módulos y permisos.

## Persistencia con MySQL

> La persistencia ya tiene datasource configurado; las migraciones versionadas siguen pendientes.

- El driver `mysql-connector-j` está declarado y `application.yaml` configura el datasource mediante variables de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `USER_NAME`, `PASSWORD_DB`). Nunca versionar credenciales reales. La versión de MySQL no está declarada: confirmarla antes de asumir características específicas.
- Actualmente `spring.jpa.hibernate.ddl-auto` es `update` para desarrollo. Cuando se implemente el esquema, usar migraciones versionadas (Flyway o Liquibase; decisión pendiente) y `spring.jpa.hibernate.ddl-auto=validate`. Evitar `create`/`update` en producción.
- La columna generada `payments.approved_registration_id` y las restricciones/índices deben quedar definidos en migraciones SQL; `ddl-auto: update` no garantiza una columna generada ni renombres de columnas.
- Motor InnoDB, charset `utf8mb4`; claves `BIGINT`; nombres `snake_case`; restricciones `UNIQUE` para slugs, códigos, emails normalizados y referencias de proveedor; índices en claves foráneas y columnas de filtro/orden.
- Importes `DECIMAL(10,2)`; moneda `CHAR(3)`; timestamps `DATETIME(6)` en UTC.
- Integridad y concurrencia: una inscripción debe reservar cupo de forma transaccional; las pendientes de pago deben expirar tras un tiempo configurable (decisión de negocio pendiente); los pagos necesitan clave de idempotencia/referencia única; no duplicar una inscripción ni un pago por reintentos.
- Las operaciones con historial no se eliminan físicamente.

## Seguridad y manejo de excepciones

### Seguridad

- Spring Security y JJWT están configurados parcialmente: existen `SecurityConfig`, `CustomUserDetailService`, `JwtAuthenticationFilter`, `JwtUtil`, `PasswordEncoder` BCrypt, autenticación stateless y CORS. No hay todavía controlador de login ni endpoints de autenticación implementados.
- La API debe mantenerse stateless con JWT, contraseñas con hash BCrypt y roles `ADMIN`/`USER` como mínimo, según lo observado en el frontend.
- `CustomUserDetailService` carga `Usuario` con `@EntityGraph(attributePaths = "roles")` en `IUsuarioRepository.findByUsername` para evitar acceder a `roles` lazy fuera de transacción.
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
