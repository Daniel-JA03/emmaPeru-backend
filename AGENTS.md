# AGENTS.md — Backend (`emmaperu`)

## Estado actual y stack real

- **Java 17** (toolchain de Gradle), **Spring Boot 4.1.2**, Gradle wrapper **9.9.1**, plugin `io.spring.dependency-management` 1.1.7.
- Hibernate ORM **7.4.13.Final** (resuelto por `spring-boot-starter-data-jpa`), Spring Security 7 y Spring WebMVC 7.
- Grupo `com.emmaperu`, versión `0.0.1-SNAPSHOT`; build con Gradle (`build.gradle`, `.\gradlew.bat` en Windows).
- Dependencias declaradas:
  - `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-webmvc`
  - `com.mysql:mysql-connector-j` (runtime)
  - Lombok (`compileOnly`/`annotationProcessor`)
  - `spring-boot-devtools` (`developmentOnly`)
  - JJWT `0.11.5`: `jjwt-api`, `jjwt-impl`, `jjwt-jackson`
  - Tests: starters `spring-boot-starter-data-jpa-test`, `-security-test`, `-webmvc-test`, JUnit Platform Launcher; JUnit 5.
- **No declarado:** `spring-boot-starter-validation`, Flyway/Liquibase, MapStruct, dependencia de correo (aunque `application.yaml` tiene configuración SMTP), Testcontainers ni base de datos en memoria (H2).
- `src/main/resources/application.yaml` configura datasource MySQL por variables de entorno (`DB_HOST`, `DB_PORT`, `DB_NAME`, `USER_NAME`, `PASSWORD_DB`), JPA con `ddl-auto: update`, correo SMTP y JWT (`SECRET`, `expiration`). No hay perfiles ni migraciones versionadas configuradas. El dialecto Hibernate ya no se fija manualmente: la propiedad obsoleta `MySQL8Dialect` (eliminada en Hibernate 7) se retiró y Hibernate detecta el dialecto desde la conexión JDBC.
- Código real: `EmmaperuApplication`, `EmmaperuApplicationTests`, **19 entidades JPA** del núcleo en `domain.entity` (nombres en español, con `EntidadAuditable`, `CategoriaEventoId` y la relación ManyToMany `Usuario.roles` mediante `user_roles`), **12 enums** en español en `domain.enums`, `IUsuarioRepository` en `domain.repository` y la configuración/componentes de seguridad en `security` (`SecurityConfig`, `CustomUserDetailService`, `JwtAuthenticationFilter`, `JwtUtil`). El resto de paquetes existe como directorio vacío; **no hay DTO, mappers, services, controllers, manejo de excepciones ni migraciones implementados**.
- La entidad `Miembro` y su tabla `members` fueron retiradas del modelo JPA y del alcance funcional (`/members` ya no forma parte del proyecto backend). En bases de datos existentes la tabla `members` puede permanecer hasta que se apruebe una migración específica; **no ejecutar `DROP TABLE members` ni migraciones destructivas**.
- `EmmaperuApplicationTests.contextLoads` requiere las variables de entorno del datasource y un MySQL accesible. En un entorno sin esas variables el contexto falla al resolver `DB_HOST:DB_PORT` (no por el dialecto). Ver "Pruebas".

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
│   ├── enums/               (12 enums en español)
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

## Modelo de dominio JPA (19 entidades)

Todas las entidades tienen JavaDoc funcional que describe qué representa, qué sección pública alimenta, en qué módulo administrativo futuro se gestiona y su responsabilidad. Nombres Java en español; tablas y columnas en inglés `snake_case`.

| # | Entidad | Tabla | Extiende | Sección pública / uso | Módulo admin futuro |
|---|---|---|---|---|---|
| 1 | `Usuario` | `users` | `EntidadAuditable` | Login y cuenta | Usuarios y seguridad |
| 2 | `Rol` | `roles` | — | Autorización (`ADMIN`, `USER`) | Usuarios y seguridad |
| 3 | `Categoria` | `categories` | `EntidadAuditable` | Calendario, inscripción, resultados | Eventos → Categorías |
| 4 | `Evento` | `events` | `EntidadAuditable` | Inicio, Calendario, Inscripción | Eventos → Eventos |
| 5 | `CategoriaEvento` | `event_categories` | `EntidadAuditable` | Categorías habilitadas por evento | Eventos → Eventos / Categorías |
| 6 | `TipoEntradaEvento` | `event_ticket_types` | `EntidadAuditable` | Wizard de Inscripción | Eventos → Tipos de entrada |
| 7 | `Inscripcion` | `registrations` | `EntidadAuditable` | Wizard de Inscripción | Inscripciones |
| 8 | `ParticipanteInscripcion` | `registration_participants` | `EntidadAuditable` | Datos de participantes | Inscripciones → Participantes |
| 9 | `Pago` | `payments` | `EntidadAuditable` | Pago de inscripción | Pagos |
| 10 | `EventoWebhookPago` | `payment_webhook_events` | — | Interno (pasarela) | Pagos → Webhooks |
| 11 | `InvitacionPatrocinador` | `sponsor_invitations` | `EntidadAuditable` | Inscripción patrocinada | Inscripciones → Invitaciones de patrocinador |
| 12 | `Patrocinador` | `sponsors` | `EntidadAuditable` | Patrocinadores e Inicio | Patrocinadores |
| 13 | `HojaResultados` | `result_sheets` | `EntidadAuditable` | Resultados | Resultados |
| 14 | `ResultadoCompetencia` | `competition_results` | `EntidadAuditable` | Resultados | Resultados |
| 15 | `CronicaEvento` | `event_reports` | `EntidadAuditable` | Crónicas de eventos e Inicio | Crónicas de eventos |
| 16 | `ArticuloNoticia` | `news_articles` | `EntidadAuditable` | Noticias e Inicio | Noticias |
| 17 | `SuscriptorBoletin` | `newsletter_subscribers` | `EntidadAuditable` | Newsletter (footer) | Newsletter |
| 18 | `MensajeContacto` | `contact_messages` | `EntidadAuditable` | Contacto | Mensajes de contacto |
| 19 | `IntegranteEquipo` | `team_members` | `EntidadAuditable` | Quién es EMMA Perú | Equipo de Emma Perú |

`CategoriaEventoId` es un `@Embeddable`, no una entidad. `EntidadAuditable` es un `@MappedSuperclass`. No existen `Miembro`, `UsuarioRol`, `DocumentoReglamento`, `NivelMembresia` ni entidades de dashboard.

### Enums (todos en español, persistidos con `@Enumerated(EnumType.STRING)`)

| Enum | Valores | Campo |
|---|---|---|
| `TipoDocumento` | `DNI`, `PASAPORTE`, `CEDULA` | `ParticipanteInscripcion.documentType` (`document_type`) |
| `MetodoPago` | `TARJETA`, `YAPE` | `Pago.method` (`method`) |
| `EstadoPago` | `PENDIENTE`, `APROBADO`, `RECHAZADO`, `CANCELADO` | `Pago.status` (`status`) |
| `EstadoInscripcion` | `PENDIENTE_PAGO`, `CONFIRMADA`, `CANCELADA`, `EXPIRADA` | `Inscripcion.status` (`status`) |
| `EstadoHojaResultados` | `PENDIENTE`, `PUBLICADA` | `HojaResultados.status` (`status`) |
| `EstadoInvitacionPatrocinador` | `ACTIVA`, `REVOCADA`, `EXPIRADA`, `AGOTADA` | `InvitacionPatrocinador.status` (`status`) |
| `EstadoEventoWebhook` | `RECIBIDO`, `NO_COINCIDENTE`, `PROCESADO`, `IGNORADO`, `ERROR` | `EventoWebhookPago.status` (`status`) |
| `EstadoEvento` | `BORRADOR`, `PUBLICADO`, `CANCELADO` | `Evento.status` (`status`) |
| `EstadoPublicacion` | `BORRADOR`, `PUBLICADO`, `ARCHIVADO` | `CronicaEvento.status`, `ArticuloNoticia.status` |
| `CategoriaNoticia` | `REGLAMENTO`, `EVENTOS`, `COMUNIDAD`, `TECNICA` | `ArticuloNoticia.category` (`category`) |
| `EstadoSuscripcion` | `ACTIVO`, `DESUSCRITO` | `SuscriptorBoletin.status` (`status`) |
| `EstadoMensajeContacto` | `NUEVO`, `LEIDO`, `ARCHIVADO` | `MensajeContacto.status` (`status`) |

No crear enums para moneda, categorías de patrocinador ni roles: se mantienen como `String` según lo aprobado. No añadir `PLIN`, estados de reembolso/expirados ni `TipoMiembro`.

## Convenciones y estándares para entidades JPA

### Nomenclatura y modelo

- Todas las clases de entidades Java deben tener nombres en español (por ejemplo, `Usuario`, `Rol`, `Evento`, `Inscripcion`, `Pago`, `Patrocinador`, `IntegranteEquipo`).
- Los nombres de las tablas y columnas de MySQL deben conservarse en inglés y `snake_case` según el modelo ER aprobado (por ejemplo, `users`, `events`, `event_ticket_types`, `team_members`, `password_hash`). No traducir tablas ni columnas al renombrar clases Java.
- Usar `@Entity` y `@Table(name = "...")` con tablas en plural y `snake_case`; atributos Java en `camelCase`.
- Clave primaria `Long id` con `@GeneratedValue(strategy = GenerationType.IDENTITY)`, salvo claves compuestas justificadas por el modelo ER (`CategoriaEventoId`).
- Dinero con `BigDecimal` (`precision = 10, scale = 2`); porcentajes/tarifas con `BigDecimal` (por ejemplo, `precision = 5, scale = 4`); nunca `double`/`float`.
- Fechas: `Instant` para instantes en UTC (`DATETIME(6)`), `LocalDate` para fechas sin hora (`DATE`). Configurar la aplicación y MySQL en UTC.
- Enums persistidos con `@Enumerated(EnumType.STRING)` (columna `VARCHAR`); nunca ordinales.
- `EntidadAuditable` centraliza los campos de auditoría `createdAt`/`updatedAt`; no duplicar esos campos en las entidades que heredan de ella. `Rol` y `EventoWebhookPago` no heredan de `EntidadAuditable`.
- Usar `active` o un campo de estado en lugar de borrado físico cuando exista historial.
- No modificar el modelo ER sin autorización: no inventar, eliminar ni cambiar campos, relaciones, cardinalidades, restricciones o entidades sin justificación aprobada.
- No crear entidades para funcionalidades expresamente excluidas de la versión 1 (`Miembro`, `DocumentoReglamento`, `NivelMembresia`, entidad de Dashboard).
- Documentar cada entidad con JavaDoc funcional (qué representa, sección pública, módulo administrativo futuro, relaciones y responsabilidad de negocio); no usar comentarios genéricos.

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

- **Usuario y Rol:** `Usuario.roles` es `@ManyToMany(fetch = FetchType.LAZY)` con `@JoinTable(name = "user_roles")`, `joinColumns = user_id`, `inverseJoinColumns = role_id`, `Set<Rol>` y `@Builder.Default`. La combinación `user_id + role_id` es única (`uk_user_roles_user_role`). `Rol` no tiene colección inversa de usuarios. No mantener `UsuarioRol` ni `UsuarioRolId`.
- **Usuario:** conservar `password_hash` (`passwordHash` en Java), no una columna `password`. `username` y `email` son únicos. El correo electrónico es el identificador de inicio de sesión; `username` es el nombre visible. Conservar `failedAttempts` (`failed_attempts`) y `accountLocked` (`account_locked`): la política de incremento, bloqueo y desbloqueo está pendiente y no debe inventarse.
- **Rol:** `name` único (`uk_roles_name`). No crear enum de roles.
- **IntegranteEquipo:** tabla `team_members`; campos `nombre` (`name`), `cargo` (`position`), `descripcion` (`description`), `imagenUrl` (`image_url`), `email`, `orden` (`sort_order`) y `activo` (`active`). Sin relaciones con otras entidades. No confundir con el extinto `Miembro` ni con `Usuario`.
- **Evento:** `status` usa `EstadoEvento`. Conservar `capacity` sin derivar cupos. La ventana de inscripción se representa con `registrationOpensAt` (`registration_opens_at`) y `registrationClosesAt` (`registration_closes_at`), ambas opcionales. No agregar campos derivados `spotsLeft`/`available` ni valores por defecto que abran o cierren inscripciones.
- **Categorías y tipos de entrada:** `categories.code` único; `event_ticket_types` tiene unicidad por `event_id + code`; `event_categories` tiene PK/unicidad por `event_id + category_id`.
- **Pagos:** `payments.provider_reference` y `payments.idempotency_key` son únicos; `approved_registration_id` es único y nullable, respaldado por una columna generada en MySQL que solo toma `registration_id` cuando el pago está aprobado (`approvedRegistrationId` es escalar de solo lectura, no una relación JPA). `EventoWebhookPago.payment_id` es nullable y `provider + provider_event_id` es único. Conservar `refunded_at` aunque no exista flujo de reembolso.
- **Inscripciones:** conservar importes y tarifas en `BigDecimal`, estados con `@Enumerated(EnumType.STRING)` y la relación opcional con la invitación de patrocinador mediante `sponsor_invitation_id`. Conservar `quantity`, `reservationExpiresAt` y `confirmedAt` sin alterar reglas de cupo, reserva ni cantidad.
- **Invitaciones de patrocinador:** `InvitacionPatrocinador` no se relaciona con `Patrocinador`; su código se guarda como hash (`code_hash` único). Su relación con `Evento` es obligatoria y con `Inscripcion` es opcional a través de `Inscripcion.sponsorInvitation`.
- **Patrocinadores:** `Patrocinador` e `InvitacionPatrocinador` son entidades diferentes. `Patrocinador.category` sigue siendo `String` (no enum). No fusionar ambas entidades.
- **Participantes:** `ParticipanteInscripcion` pertenece a una `Inscripcion`; la combinación `registration_id + document_type + document_number` es única. La categoría del participante es opcional.
- **Resultados:** `HojaResultados` tiene una relación única con `Evento` (`UNIQUE(event_id)`). `CronicaEvento` permite varias crónicas por evento. `ResultadoCompetencia` conserva las unicidades por hoja/división/posición y por hoja/participante.
- **Contenido y comunicación:** `ArticuloNoticia` y `CronicaEvento` usan `EstadoPublicacion`; `ArticuloNoticia.category` usa `CategoriaNoticia`; `SuscriptorBoletin.email` es único con `EstadoSuscripcion`; `MensajeContacto` usa `EstadoMensajeContacto`.
- **Reglamento:** el contenido del Reglamento es estático en el frontend (PDFs); no existe ni debe crearse `DocumentoReglamento`.
- No modelar todavía reglas de negocio no decididas: moneda, impuestos/IGV vs. tarifa de servicio, cupo por evento/entrada/categoría, relación cantidad de entradas vs. cantidad de participantes, participantes obligatorios, vencimiento/liberación de reservas, pasarela de pago, reembolsos. Confirmar primero.

## Secciones públicas y panel administrativo

### Secciones públicas y su origen

| Sección pública (frontend) | Soporte en backend |
|---|---|
| Inicio | Agregador de eventos, noticias, crónicas y patrocinadores; sin entidad propia |
| Quién es EMMA Perú (`/about/quien-es`) | `IntegranteEquipo` activos ordenados |
| Sobre nosotros (`/about/sobre-nosotros`) | Contenido estático del frontend; sin entidad |
| Reglamento (`/competition/rules`) | PDFs estáticos del frontend; sin entidad |
| Calendario (`/competition/calendar`) | `Evento` + `CategoriaEvento`/`Categoria` |
| Resultados (`/competition/resultlists`) | `HojaResultados` publicadas + `ResultadoCompetencia` |
| Crónicas de eventos (`/competition/eventreports`) | `CronicaEvento` publicadas |
| Noticias (`/news`) | `ArticuloNoticia` publicadas |
| Patrocinadores (`/sponsors`) | `Patrocinador` activos |
| Inscripción (`/competition/inscription`) | `Evento`, `TipoEntradaEvento`, `Inscripcion`, `ParticipanteInscripcion`, `Pago`, `InvitacionPatrocinador` |
| Contacto (`/about/contacto`) | `MensajeContacto`; datos de oficina estáticos en frontend |
| Newsletter (footer) | `SuscriptorBoletin` |
| Login | `Usuario` + `Rol` con JWT |
| `/members` | **Fuera de alcance**: sin entidad, tabla ni módulo. La ruta del frontend aún existe y queda pendiente de limpieza futura en el frontend |

### Estructura futura del panel administrativo

No existe código backend de administración todavía. Cuando se apruebe el contrato, los módulos previstos son:

- **Dashboard:** agregador de métricas; no tiene entidad propia.
- **Eventos:** Eventos (`Evento`), Categorías (`Categoria` y `CategoriaEvento`), Tipos de entrada (`TipoEntradaEvento`).
- **Inscripciones:** Inscripciones (`Inscripcion`), Participantes (`ParticipanteInscripcion`), Invitaciones de patrocinador (`InvitacionPatrocinador`).
- **Pagos:** Pagos (`Pago`), Webhooks (`EventoWebhookPago`).
- **Resultados:** `HojaResultados` y `ResultadoCompetencia`.
- **Crónicas de eventos:** `CronicaEvento`.
- **Noticias:** `ArticuloNoticia`.
- **Patrocinadores:** `Patrocinador`.
- **Equipo de Emma Perú:** `IntegranteEquipo`.
- **Mensajes de contacto:** `MensajeContacto`.
- **Newsletter:** `SuscriptorBoletin`.
- **Usuarios y seguridad:** `Usuario` y `Rol`.

Las secciones Sobre nosotros y Reglamento no tienen módulo administrativo de contenido porque son estáticas. El detalle completo está en `../docs/arquitectura-backend.md`.

## DTO y mappers

- DTO como `record` de Java en `application.dto`, separados por caso de uso y con nombres `*Request`/`*Response`. No exponer entidades JPA en la API.
- Campos JSON en `camelCase`; fechas en ISO-8601 (UTC para instantes); importes como `BigDecimal`.
- La dependencia de Bean Validation no está declarada. Si se usan `@Valid` o anotaciones `jakarta.validation`, agregar `spring-boot-starter-validation` con aprobación previa y documentarlo.
- Contrato de login pendiente: el frontend guarda `usuarioId` y `expirateAt`, mientras algunos comentarios mencionan `expiresAt`. Acordar el contrato antes de crear el DTO definitivo. El identificador de acceso es el email.
- Mappers manuales como componentes Spring en `application.mapper`; no añadir MapStruct mientras no se apruebe.
- Reglas de mapeo: entidad → DTO de salida; calcular en mapper/servicio campos derivados (`spotsLeft`, `available`, `hasResults`, etiquetas de estado). No disparar consultas lazy fuera de la transacción. Los campos JSON (`perks`, `highlights`) se almacenan como `String` y la API futura definirá su exposición como lista.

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
- Reglas ya reflejadas en el modelo o acordadas para los servicios: el tipo de entrada debe pertenecer al evento; la categoría del participante debe estar habilitada en `CategoriaEvento`; los importes y datos históricos son snapshots; un pago aprobado por inscripción; los webhooks se persisten antes de procesarse y son idempotentes; una hoja de resultados por evento como máximo; sin borrado físico en entidades con historial.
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
- El dialecto se detecta automáticamente desde JDBC; no volver a fijar `org.hibernate.dialect.MySQL8Dialect` (no existe en Hibernate 7).
- Actualmente `spring.jpa.hibernate.ddl-auto` es `update` para desarrollo. Cuando se implemente el esquema, usar migraciones versionadas (Flyway o Liquibase; decisión pendiente) y `spring.jpa.hibernate.ddl-auto=validate`. Evitar `create`/`update` en producción.
- La columna generada `payments.approved_registration_id` y las restricciones/índices deben quedar definidos en migraciones SQL; `ddl-auto: update` no garantiza una columna generada ni renombres de columnas.
- Tabla heredada `members`: puede permanecer en bases existentes; su eliminación requiere migración aprobada. No ejecutar borrados ni migraciones destructivas.
- Motor InnoDB, charset `utf8mb4`; claves `BIGINT`; nombres `snake_case`; restricciones `UNIQUE` para slugs, códigos, emails normalizados y referencias de proveedor; índices en claves foráneas y columnas de filtro/orden.
- Importes `DECIMAL(10,2)`; moneda `CHAR(3)`; timestamps `DATETIME(6)` en UTC.
- Integridad y concurrencia: una inscripción debe reservar cupo de forma transaccional; las pendientes de pago deben expirar tras un tiempo configurable (decisión de negocio pendiente); los pagos necesitan clave de idempotencia/referencia única; no duplicar una inscripción ni un pago por reintentos.
- Las operaciones con historial no se eliminan físicamente.

## Seguridad y manejo de excepciones

### Seguridad

- Spring Security y JJWT están configurados parcialmente: existen `SecurityConfig`, `CustomUserDetailService`, `JwtAuthenticationFilter`, `JwtUtil`, `PasswordEncoder` BCrypt, autenticación stateless y CORS. No hay todavía controlador de login ni endpoints de autenticación implementados.
- La API debe mantenerse stateless con JWT, contraseñas con hash BCrypt y roles `ADMIN`/`USER` como mínimo, según lo observado en el frontend.
- **Login por email:** `CustomUserDetailService.loadUserByUsername` recibe el correo electrónico y busca con `IUsuarioRepository.findByEmail`, que aplica `@EntityGraph(attributePaths = "roles")` para cargar los roles en la misma consulta. El subject del JWT es el email. `findByUsername` queda solo para búsquedas por nombre visible.
- **Banderas de cuenta:** `CustomUserDetailService` traduce `active` a `enabled` y `accountLocked` a `accountNonLocked` en el `UserDetails`, de modo que Spring Security rechaza cuentas inactivas o bloqueadas. `failedAttempts` existe en la entidad pero ningún componente lo incrementa ni lo reinicia todavía; la política de bloqueo/desbloqueo (umbral, duración, respuesta HTTP, desbloqueo automático o administrativo) está pendiente de decisión. La simulación del frontend (3 intentos, bloqueo local de 30 s, HTTP 423) es demo y no debe tomarse como regla implementada.
- Configurar CORS con orígenes permitidos explícitos y credenciales según despliegue; no usar comodines inseguros. La configuración actual son orígenes de desarrollo/demo; se revisará al definir despliegue.
- No registrar tokens, contraseñas, datos de tarjetas ni datos personales completos en logs. Los secretos JWT y de base de datos van por variables de entorno.
- Los webhooks de pago, cuando existan, deben validar firma y ser idempotentes.

### Excepciones

- `web.exception` está vacío. Cuando se implemente, definir excepciones de dominio/aplicación y un manejador global con `@RestControllerAdvice`.
- Respuesta de error uniforme (por ejemplo, `timestamp`, `status`, `code`, `message`, `path` y `fieldErrors`), sin stack traces ni detalles internos.
- Mapear a códigos HTTP adecuados: `400` validación, `401` no autenticado, `403` sin permiso, `404` no encontrado, `409` conflicto/duplicado, `423` bloqueo si se confirma, `500` error interno.
- No manejar errores de negocio con `try/catch` repetidos en controladores; centralizar en el manejador global.

## Decisiones pendientes

No implementar sin decisión documentada:

- Moneda oficial (USD/PEN/EUR) y formato; hoy `currency` es `String`/`CHAR(3)`.
- Impuestos y tarifas: tarifa de servicio del 5 % mostrada por el wizard frente a IGV 18 % del `CheckoutModal` no usado; actualmente `Inscripcion` solo guarda `serviceFeeRate`/`serviceFee`, sin columna de impuesto.
- Modelo de cupos: `Evento.capacity` existe, pero no hay cupo por entrada/categoría ni cálculo de `spotsLeft`/`available`.
- Relación entre `Inscripcion.quantity` (entradas) y cantidad de `ParticipanteInscripcion`; reglas de participantes obligatorios por tipo de entrada.
- Reglas de reserva: duración, expiración, liberación de cupo, transición de `PENDIENTE_PAGO` a `EXPIRADA`/`CANCELADA`.
- Pasarela de pago real, proveedor, validación de firma de webhooks y flujo de reembolsos. Sin `PLIN`.
- Política de bloqueo de cuentas (`failedAttempts`, `accountLocked`) y contrato de error.
- Envío real de correo (dependencia no declarada), doble opt-in del newsletter y notificación de mensajes de contacto.
- Estrategia de migraciones (Flyway/Liquibase), SQL de la columna generada, retiro de la tabla heredada `members` y renombres de columnas/constraints.
- Contrato REST: prefijo `/api` vs `/api/v1`, DTO de login (`expirateAt` vs `expiresAt`), alcance y permisos del panel administrativo.
- Almacenamiento de imágenes (hoy URLs) y formato definitivo de campos JSON/texto largo (`perks`, `highlights`, `content`, `fullReport`).

## Pruebas y reglas de modificación

- Existe solo `EmmaperuApplicationTests.contextLoads`. Los starters de test JPA/Security/WebMVC y JUnit 5 están disponibles; no hay Testcontainers ni H2.
- `contextLoads` necesita `DB_HOST`, `DB_PORT`, `DB_NAME`, `USER_NAME`, `PASSWORD_DB` y un MySQL accesible. Sin esas variables el test falla al intentar obtener metadatos JDBC (`Failed to parse the host:port pair '${DB_HOST}:${DB_PORT}'`). La causa histórica del dialecto `MySQL8Dialect` ya está corregida. No añadir H2/Testcontainers ni dependencias para forzar el test sin aprobación.
- Cuando se agregue lógica, cubrir servicios con pruebas unitarias, controladores con `@WebMvcTest` y repositorios con `@DataJpaTest`; usar pruebas de integración con MySQL cuando el entorno lo permita. Ejecutar `.\gradlew.bat test` y `.\gradlew.bat build`.
- Leer el `AGENTS.md` raíz y este archivo antes de cambiar código.
- No afirmar que existe una funcionalidad no implementada. Si se añade una entidad, endpoint o configuración, actualizar este documento y `../docs/arquitectura-backend.md`.
- No agregar dependencias, cambiar versiones ni crear configuración de infraestructura sin justificación y aprobación.
- Acordar primero el contrato con el frontend; no inventar rutas, DTO ni reglas de negocio. Mantener los cambios mínimos y respetar la estructura de paquetes existente.
- No crear `DocumentoReglamento`, `NivelMembresia`, `UsuarioRol`, `Miembro`, `TipoMiembro` ni entidad de Dashboard. No modificar el frontend desde tareas de backend.
