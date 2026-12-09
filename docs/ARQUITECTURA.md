# Arquitectura de TaskFlow

Esta guía presenta la estructura de la API y sigue una creación de tarea desde la petición HTTP hasta su persistencia.

## Capas y paquetes

El código de producción está bajo `src/main/java/com/taskflow/` y se organiza por responsabilidad:

| Paquete | Responsabilidad |
| --- | --- |
| `com.taskflow.controller` | Define los endpoints HTTP, valida las entradas con `@Valid` y traduce resultados a respuestas HTTP. |
| `com.taskflow.dto` | Define los contratos de entrada y salida de la API; los controladores no exponen entidades JPA. |
| `com.taskflow.service` | Orquesta los casos de uso y coordina dominio y repositorios. |
| `com.taskflow.model` | Contiene las entidades y reglas de dominio, además de tipos como estados y prioridades. |
| `com.taskflow.mapper` | Convierte DTOs en entidades y entidades en DTOs. Los mappers son manuales. |
| `com.taskflow.repository` | Declara interfaces Spring Data JPA para consultar y persistir entidades. |
| `com.taskflow.security` | Contiene componentes relacionados con la autenticación JWT. |
| `com.taskflow.config` | Configura Spring Security y las reglas de acceso HTTP. |
| `com.taskflow.exception` | Define excepciones de aplicación y dominio. |
| `com.taskflow.advice` | Convierte excepciones en respuestas HTTP uniformes. |

El recorrido habitual es `controller` → `service` → `repository` → base de datos. El dominio, en `model`, mantiene las invariantes; los mappers enlazan esos objetos con los DTOs de la API.

## Recorrido de `POST /projects/{projectId}/tasks`

1. `TaskController.createTask` recibe `projectId` de la ruta y un `TaskRequest` del cuerpo. `@Valid` aplica las restricciones declaradas en el DTO; si no se cumplen, Spring responde con un error de validación.
2. Antes de crear la tarea, el controlador llama a `ProjectService.buscarPorId(projectId)`. Si no existe el proyecto, lanza `ProjectNotFoundException`, que `GlobalExceptionHandler` presenta como un 404 uniforme.
3. El controlador invoca `TaskService.crear(request, projectId)`. El servicio delega la conversión al método `TaskMapper.aEntidadNueva`.
4. `TaskMapper` llama a `Task.crear(...)`, pasando los campos del `TaskRequest` y el identificador de proyecto de la ruta. La factoría crea la entidad nueva con estado `TODO` y aplica las reglas de creación del dominio.
5. `TaskService` entrega la entidad a `TaskRepository.save`. `TaskRepository` extiende `JpaRepository<Task, Long>`; Spring Data proporciona la implementación en ejecución y JPA persiste la entidad.
6. La entidad guardada vuelve al controlador. `TaskMapper.aResponse` la convierte en `TaskResponse`, sin exponer la entidad.
7. El controlador responde `201 Created`, incluye `Location` apuntando a `/tasks/{id}` y devuelve el `TaskResponse`.

Las clases y contratos centrales de este recorrido están en `src/main/java/com/taskflow/controller/TaskController.java`, `src/main/java/com/taskflow/dto/TaskRequest.java`, `src/main/java/com/taskflow/dto/TaskResponse.java`, `src/main/java/com/taskflow/service/ProjectService.java`, `src/main/java/com/taskflow/service/TaskService.java`, `src/main/java/com/taskflow/mapper/TaskMapper.java`, `src/main/java/com/taskflow/model/Task.java` y `src/main/java/com/taskflow/repository/TaskRepository.java`.

## Reglas de negocio y errores

Las reglas propias de una tarea viven en `Task`, no en el controlador ni duplicadas en el servicio. `Task.crear(...)` representa la creación: inicializa el estado en `TODO` y rechaza una fecha de vencimiento pasada. El constructor público se usa para rehidratar o reconstruir una tarea y permite conservar una fecha que ya quedó en el pasado. La entidad también exige un título válido y un proyecto, y no permite pasar a `DONE` sin responsable. `Task.estaVencida()` considera vencida una tarea cuya fecha ya pasó y que no está en `DONE`.

`TaskService` coordina estos comportamientos. Por ejemplo, al cambiar el estado, delega la validación a `Task.setStatus`; si la regla impide el cambio, traduce la excepción de validación a `TaskStateException`. `GlobalExceptionHandler` centraliza la conversión de excepciones a respuestas HTTP: validación 400, recurso inexistente 404, estado inválido 422, conflicto por usuario duplicado 409 y errores de autenticación/autorización 401 o 403. No se usa un manejador genérico de `Exception`.

## Seguridad con JWT

La API usa JWT sin estado: el cliente se autentica en `/auth/**` y presenta el token en las solicitudes protegidas. `JwtAuthenticationFilter` procesa la autenticación del token en la cadena de filtros; `SecurityConfig` declara la política de acceso y no mantiene una sesión de servidor.

Son públicos `/auth/**`, `/info`, Swagger, la consola H2 y los archivos de la interfaz estática. El resto de rutas requiere autenticación. La autorización específica también puede restringir operaciones: por ejemplo, borrar un proyecto solo se permite a su dueño o a un usuario `ADMIN`, mediante `@PreAuthorize` y `ProjectSecurity`.

Los componentes principales de seguridad están en `src/main/java/com/taskflow/security/JwtAuthenticationFilter.java` y `src/main/java/com/taskflow/config/SecurityConfig.java`. La autorización de proyectos se implementa en `src/main/java/com/taskflow/security/ProjectSecurity.java`.

## Organización de los tests

Los tests están en `src/test/java/com/taskflow/`, separados por alcance:

| Paquete | Enfoque |
| --- | --- |
| `com.taskflow.unit` | Pruebas unitarias sin levantar Spring; usan JUnit 5 y Mockito para servicios y reglas de validación. |
| `com.taskflow.slice` | Pruebas acotadas de Spring MVC y JPA, por ejemplo con `@WebMvcTest` y `@DataJpaTest`. |
| `com.taskflow.integration` | Pruebas con el contexto de Spring Boot y el perfil `test`, que ejercitan flujos entre componentes. |

Algunos ejemplos son `src/test/java/com/taskflow/unit/TaskServiceTest.java`, `src/test/java/com/taskflow/unit/TaskValidationTest.java`, `src/test/java/com/taskflow/slice/TaskControllerTest.java`, `src/test/java/com/taskflow/slice/TaskRepositoryTest.java` y `src/test/java/com/taskflow/integration/FlujoCompletoE2ETest.java`. Las pruebas `*IT.java`, como `src/test/java/com/taskflow/integration/TaskRepositoryPostgresIT.java`, usan Testcontainers y no se ejecutan con `mvn test` salvo que se habiliten explícitamente con `-Ddocker.tests=true`.
