# Guía breve para explicar y demostrar CampusTech Hub

Esta guía ayuda al equipo a recorrer el código y explicar las decisiones del sistema durante la sustentación. No reemplaza la lectura de las clases ni la práctica con la aplicación.

## 1. Resumen del sistema

CampusTech Hub permite publicar talleres técnicos, consultar cupos e inscribir participantes. La solución está dividida en un backend Spring Boot que ofrece una API REST y un frontend estático en HTML, CSS y JavaScript que consume esa API. PostgreSQL conserva los usuarios, talleres e inscripciones.

Un flujo de inscripción se puede seguir así:

1. El usuario inicia sesión en el frontend; `Auth` envía sus credenciales a `POST /api/auth/login`.
2. El backend autentica con Spring Security y devuelve un JWT con la identidad y el rol.
3. El frontend conserva el token y `Api` lo envía como `Authorization: Bearer ...`.
4. `JwtAuthenticationFilter` valida el token y asigna el usuario autenticado al contexto de seguridad.
5. `EnrollmentController` obtiene la identidad del contexto y delega la operación a `EnrollmentService`.
6. El servicio comprueba que el taller exista, siga PROGRAMADO, tenga cupo y que el usuario no esté inscrito. Guarda la inscripción dentro de una transacción.
7. El frontend vuelve a consultar los datos y muestra la disponibilidad actualizada.

## 2. Cómo está organizado el backend

| Paquete | Responsabilidad | Ejemplos |
|---|---|---|
| `config` | Beans, seguridad, CORS, documentación e inicialización | `SecurityConfig`, `OpenApiConfig`, `DataInitializer` |
| `controller` | Rutas HTTP; recibe y devuelve DTOs | `WorkshopController`, `EnrollmentController` |
| `dto` | Contratos de entrada y salida y validación | `WorkshopRequest`, `WorkshopResponse` |
| `exception` | Errores de negocio y respuesta JSON común | `GlobalExceptionHandler`, `ApiErrorResponse` |
| `model` | Entidades JPA y enumeraciones | `User`, `Workshop`, `Enrollment`, `Role` |
| `repository` | Consultas a PostgreSQL con Spring Data JPA | `WorkshopRepository`, `EnrollmentRepository` |
| `security` | Lectura, validación y conversión del JWT en autenticación | `JwtService`, `JwtAuthenticationFilter` |
| `service` | Reglas de negocio y transacciones | `WorkshopService`, `EnrollmentService` |

Las dependencias se reciben por constructor. Así quedan explícitas y los servicios se pueden probar sin construir dependencias dentro de cada clase.

## 3. Decisiones de datos y reglas de negocio

- `User` tiene correo único y un rol `ADMIN` o `USER`.
- `Enrollment` conecta a un usuario con un taller mediante `ManyToOne`; la restricción única `(user_id, workshop_id)` evita duplicados incluso si llegan solicitudes repetidas.
- `Workshop` mantiene la capacidad. Los cupos ocupados se cuentan desde las inscripciones, y los disponibles se calculan como capacidad menos ocupados.
- La inscripción bloquea la fila del taller con `PESSIMISTIC_WRITE` dentro de una transacción. Dos solicitudes simultáneas no pueden confirmar el mismo último cupo.
- Solo se acepta inscribir o cancelar mientras el taller está PROGRAMADO. La cancelación elimina la inscripción y libera el cupo.
- El usuario ADMIN inicial se crea al iniciar si no existe otro ADMIN. Si falta `APP_ADMIN_PASSWORD`, la aplicación detiene el arranque y muestra el requisito en el error; así no queda funcionando sin una cuenta de acceso.

## 4. Seguridad y roles

- Las rutas públicas son el login y la documentación Swagger.
- El resto requiere un JWT válido; `SecurityConfig` asigna reglas por ruta y rol.
- ADMIN puede crear usuarios y administrar talleres y asistentes.
- USER puede consultar talleres, inscribirse, revisar sus inscripciones y cancelar a tiempo.
- CORS acepta los orígenes indicados en `CORS_ALLOWED_ORIGINS` y los métodos y encabezados que necesita el frontend.
- Las contraseñas se codifican con BCrypt. El frontend no ofrece registro público: las cuentas nuevas se crean desde Gestión de usuarios con sesión ADMIN.

## 5. API, validación y errores

Los controladores usan DTOs y `Bean Validation`. Swagger está disponible en `/swagger-ui.html`; para probar una ruta protegida, primero se ejecuta el login y luego se autoriza con el JWT recibido.

| Operación | Ruta principal | Regla o respuesta que conviene explicar |
|---|---|---|
| Login | `POST /api/auth/login` | Retorna el token y los datos básicos del usuario |
| Crear usuario | `POST /api/users` | ADMIN solamente; `201 Created` |
| Publicar taller | `POST /api/workshops` | ADMIN solamente; comienza PROGRAMADO |
| Filtrar talleres | `GET /api/workshops?status=...&category=...` | ADMIN y USER; incluye disponibilidad calculada |
| Inscribir | `POST /api/workshops/{id}/enroll` | USER; `201`, o `409` si se incumple una regla de negocio |
| Mis inscripciones | `GET /api/enrollments/my` | USER solamente |
| Consultar asistentes | `GET /api/workshops/{id}/enrollments` | ADMIN solamente |

Los errores se convierten en JSON con `timestamp`, `status`, `error`, `message` y `path`. Para explicar la semántica HTTP: `400` indica datos inválidos, `401` falta de autenticación, `403` rol insuficiente, `404` recurso inexistente y `409` una regla de negocio como cupo lleno o inscripción duplicada.

## 6. Cómo está organizado el frontend

- `index.html` contiene el login, las secciones por rol y los modales.
- `styles.css` define la presentación responsive sin frameworks.
- `api.js` centraliza `fetch`, token y mensajes HTTP.
- `auth.js` inicia y cierra sesión y decide la navegación según el rol.
- `workshops.js` presenta catálogo, filtros, detalle e inscripciones USER.
- `admin.js` presenta gestión de talleres, asistentes y creación de usuarios.
- `app.js` conecta navegación y módulos.

## 7. Demostración sugerida

1. Iniciar PostgreSQL y crear la base `campustech_hub`.
2. Configurar `DB_URL`, `DB_USER`, `DB_PASS`, `JWT_SECRET` y `APP_ADMIN_PASSWORD`; arrancar el backend.
3. Ejecutar `database/demo-workshops.sql` para cargar ejemplos si se quiere una demostración con catálogo poblado.
4. Abrir el frontend con Live Server y autenticarse como ADMIN.
5. Mostrar Gestión de talleres, crear o cambiar el estado de un taller y abrir su lista de asistentes.
6. Crear un usuario USER desde Gestión de usuarios; cerrar sesión e iniciar con esa cuenta.
7. Inscribirse, confirmar que baja el cupo, probar una inscripción duplicada y cancelar mientras el taller sigue PROGRAMADO.
8. Abrir Swagger y explicar cómo se autoriza con el token. Evitar mostrar contraseñas reales durante la presentación.

## 8. Preguntas que cada integrante debería poder responder

- ¿Por qué el controlador no devuelve directamente una entidad JPA?
- ¿Qué diferencia hay entre `401` y `403` en este sistema?
- ¿Cómo se evita que dos personas ocupen el último cupo?
- ¿Qué datos contiene el JWT y cómo se valida en cada petición?
- ¿Qué endpoint puede usar cada rol y dónde se comprueba ese permiso?
- ¿Qué pasa con el cupo cuando un participante cancela?
- ¿Cómo se comunica el frontend con el backend y de dónde obtiene el mensaje de error?
- ¿Qué variables debe configurar el equipo antes de iniciar la aplicación?
