# Verificación de requisitos de CampusTech Hub

**Base de la revisión:** rama `main` del repositorio remoto, revisión realizada el 2026-12-04.  
**Criterios:** documento de actividad compartido por el equipo y estructura del código fuente.

Esta es una revisión estática del código. Las funcionalidades no se consideran probadas en ejecución hasta completar los pasos de verificación al final.

## Estado por criterio

| Criterio de evaluación | Evidencia en el proyecto | Estado de la revisión |
|---|---|---|
| Dominio y conocimiento del código | Capas de backend documentadas en README y [Guía de sustentación](GUIA_SUSTENTACION.md) | El código se puede explicar; el dominio del equipo se confirma durante la sustentación, no leyendo archivos. |
| Spring Boot, inyección y Java Beans | `backend/src/main/java/com/campustech/hub/config/`, `controller/`, `service/`; dependencias por constructor | Presente en el código. |
| JPA y persistencia | `model/`, `repository/`, `database/schema.sql`; inscripción transaccional con bloqueo pesimista | Presente en el código; falta confirmación con PostgreSQL en ejecución. |
| API REST y DTOs | `controller/` y `dto/`; validación y respuestas HTTP | Presente en el código. |
| Swagger / OpenAPI | `config/OpenApiConfig.java` y anotaciones en controladores | Presente en el código; falta abrir Swagger con el servidor activo. |
| Manejo global de excepciones | `exception/GlobalExceptionHandler.java` y manejadores JSON de seguridad en `SecurityConfig.java` | Presente en el código. |
| Spring Security, JWT y registro interno | `security/`, `SecurityConfig.java`, `UserController.java`, `DataInitializer.java` | Presente con configuración necesaria: definir `APP_ADMIN_PASSWORD` para crear el primer ADMIN. Si falta y aún no existe una cuenta ADMIN, el backend ahora falla al iniciar con un mensaje explícito. |
| CORS e integración frontend | `SecurityConfig.java`, `frontend/index.html`, `frontend/js/`, `frontend/styles.css` | Presente en el código. La pantalla y componentes recibieron una mejora visual; falta verlos funcionando contra el backend. |
| Git, ramas remotas y documentación | Ramas `main`, `develop`, `dev/jesus-sanchez`, `dev/juan-montoya`; `README.md`, `AI_USAGE.md` | El repositorio ya muestra ramas de los integrantes. Para esta entrega quedan pendientes un commit y la integración por PR de los cambios de esta asistencia; esta carpeta local no tiene historia Git conectada. No pude auditar aquí el ritmo completo de commits. |

## Puntaje de la rúbrica compartida

Los ocho criterios con puntaje visible suman **68 puntos**. Sus porcentajes suman **88,4 %**. Por redondeo, parece faltar una fila de **9 puntos (11,7 %)**, probablemente correspondiente al criterio de Git, ramas remotas y documentación, pero el puntaje debe confirmarse con la rúbrica completa del docente.

## Verificaciones pendientes antes de entregar

1. Configurar `APP_ADMIN_PASSWORD`, `JWT_SECRET` y variables de PostgreSQL; iniciar la aplicación y comprobar que aparece el ADMIN inicial.
2. Ejecutar `database/demo-workshops.sql` para la presentación si se quieren cargar talleres ficticios.
3. Ejecutar `cd backend; .\gradlew.bat test` con Java 21 instalado y `JAVA_HOME` configurado.
4. Probar el recorrido de ADMIN y USER en navegador y Swagger: alta de usuario desde ADMIN, inscripción, cupo lleno, duplicado y cancelación.
5. Crear una rama de trabajo en un clon conectado al remoto, commitear estos cambios y abrir un Pull Request hacia `develop` o la rama que el equipo esté usando. No trabajar directamente en `main`.
6. Pedir la fila completa de puntaje faltante para poder cerrar la matriz de evaluación.
