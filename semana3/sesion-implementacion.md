# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `125131ff-3367-4726-b4df-ac3fd93adcd4`  
> - **Started:** 10/12/2026, 1:08:44 p.m.  
> - **Duration:** 1m 14s  
> - **Exported:** 10/12/2026, 1:09:59 p.m.  

---

<sub>3s</sub>

### User

/crear-endpoint-taskflow Implementa la especificaciÃ³n specs/search.md. SÃ­guela al pie de la letra: archivos, nombres, reglas y tests. Al terminar corre mvn -q test.

---

<sub>5s</sub>

### `skill`

**crear-endpoint-taskflow**

<details>
<summary>Arguments</summary>

```json
{
  "skill": "crear-endpoint-taskflow"
}
```

</details>

```
Skill "crear-endpoint-taskflow" loaded successfully. Follow the instructions in the skill context.

[cost: 1% used Â· $0.30 left]
```


---

<sub>9s</sub>

### Copilot

Voy a contrastar la especificaciÃ³n y las plantillas con las piezas existentes antes de implementar; despuÃ©s aÃ±adirÃ© Ãºnicamente los archivos permitidos y ejecutarÃ© la suite completa.

---

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\specs\\search.md.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\specs\search.md`

<details>
<summary>70 lines</summary>

````
# EspecificaciÃ³n â€” `GET /tasks/search?q=`

## QuÃ©

Un endpoint que busca tareas por su tÃ­tulo, en todos los proyectos, para encontrar una tarea sin
recorrer la lista completa. Â«apiÂ» encuentra Â«Documentar la API con SwaggerÂ».

```
GET /tasks/search?q=api
Authorization: Bearer <token>
```

## Reglas

1. Coincide toda tarea cuyo `title` **contiene** `q`, sin distinguir mayÃºsculas de minÃºsculas. La
   consulta ya existe en el repositorio: `TaskRepository.findByTitleContainingIgnoreCase(String)`.
   Ãšsala; no escribas SQL, `@Query` ni un filtro sobre `findAll()`.
2. Antes de buscar, `q` se recorta con `strip()`: `"  api "` busca `"api"`.
3. `q` es obligatorio. Si falta, o si despuÃ©s de recortarlo queda vacÃ­o, responde **`400`** con el
   `ErrorResponse` uniforme de siempre y el mensaje `El parÃ¡metro 'q' es obligatorio.`. Para eso el
   servicio lanza `TaskValidationException`, que el `GlobalExceptionHandler` ya convierte en 400.
4. Orden: alfabÃ©tico por tÃ­tulo, con el comparador que ya existe, `TaskOrders.POR_TITULO`.
5. Respuesta: `200` con una lista de `TaskResponse` (el mismo DTO que `GET /tasks`, con el mapper que
   ya existe, `TaskMapper.aResponse`). Si nada coincide, `200` con `[]`.
6. Seguridad: igual que el resto de `/tasks` (sin token â†’ `401`). No cambies `SecurityConfig`.

## DÃ³nde

- **Sin DTO ni mapper nuevos**: la respuesta es una lista del `TaskResponse` que ya existe.
- MÃ©todo nuevo en `TaskService`:
  `public List<Task> buscarPorTitulo(String q) throws TaskValidationException`.
- Endpoint nuevo en `TaskController`: `@GetMapping("/tasks/search")`, con
  `@RequestParam(name = "q", required = false) String q`. El `required = false` es a propÃ³sito: asÃ­
  el Â«falta `q`Â» llega al servicio y sale con el mismo 400 uniforme que el Â«`q` vacÃ­oÂ».
- Hoy `GET /tasks/search` responde `400` con Â«El parÃ¡metro 'id' tiene un valor ilegibleÂ»: lo atrapa
  `GET /tasks/{id}`. Con el endpoint nuevo, Spring prefiere la ruta literal `/tasks/search` sin
  importar en quÃ© orden declares los mÃ©todos. No escribas un comentario que diga lo contrario.

> **Por quÃ© no se reutiliza `ReportService.buscarPorTitulo`**, que hace casi lo mismo: habrÃ­a que
> inyectar `ReportService` en `TaskController`, y el slice `TaskControllerTest` (que no puedes tocar)
> dejarÃ­a de arrancar. Medido: sus 10 tests fallan con `No qualifying bean of type
> 'com.taskflow.service.ReportService'`. Es la regla Â«no agregues dependencias nuevas al constructor
> de un controller que ya existeÂ» de la skill `crear-endpoint-taskflow`.

## Tests que deben existir al terminar

Los dos en **clases nuevas** (las que ya existen no se tocan):

- **Unit** `src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java`, con
  `@Mock TaskRepository` e `@InjectMocks TaskService`:
  - el repositorio devuelve dos tareas en orden **no** alfabÃ©tico y el servicio las regresa ordenadas
    por tÃ­tulo (el test falla si quitas el orden);
  - `"  api "` llama al repositorio con `"api"` (`verify`);
  - `null` y `"   "` lanzan `TaskValidationException` y el repositorio **nunca** se llama.
- **Slice** `src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java`, con
  `@WebMvcTest(TaskController.class)`, `@AutoConfigureMockMvc(addFilters = false)` y `@MockitoBean`
  de `TaskService`, `ProjectService` (el constructor de `TaskController` recibe los dos) y
  `JwtAuthenticationFilter`:
  - `GET /tasks/search?q=api` â†’ `200` y el JSON trae los ids y tÃ­tulos que devolviÃ³ el servicio, en
    ese orden;
  - `GET /tasks/search` sin `q`, con el servicio lanzando `TaskValidationException` â†’ `400` y
    `$.message` = `El parÃ¡metro 'q' es obligatorio.`.

## Resultado esperado con la semilla

Con la app arrancada con el perfil `h2` y el token de `ana`:

| PeticiÃ³n | Resultado |
|---|---|
| `GET /tasks/search?q=api` | `200`, ids `[9, 5]`: Â«Documentar la API con SwaggerÂ» y Â«Optimizar consultas de la APIÂ», en ese orden |
| `GET /tasks/search?q=API` | lo mismo: `[9, 5]` |
| `GET /tasks/search?q=zzz` | `200` con `[]` |
| `GET /tasks/search?q=%20%20` | `400` con `message` = `El parÃ¡metro 'q' es obligatorio.` |
| `GET /tasks/search` | `400` con el mismo mensaje |
| `GET /tasks/search?q=api` sin token | `401` |

## Restricciones para el agente

- No modifiques, borres ni desactives ningÃºn test existente.
- No toques archivos fuera de `TaskService.java`, `TaskController.java` y las dos clases de test
  nuevas.
- Al terminar, `mvn -q test` tiene que pasar completo.

El pull request del proyecto final lleva ademÃ¡s `semana3/`, `.github/skills/verificar-taskflow/casos-search.ps1`
y una lÃ­nea nueva en `verificar.ps1`. Esos archivos los agregas tÃº en el proceso (PF-2 a PF-7 de la guÃ­a),
no el agente: no cuentan contra esta restricciÃ³n.


[cost: 1% used Â· $0.30 left]
````

</details>


---

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\.github\\skills\\crear-endpoint-taskflow\\plantillas.md.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\.github\skills\crear-endpoint-taskflow\plantillas.md`

<details>
<summary>168 lines</summary>

````
# Plantillas de la skill `crear-endpoint-taskflow`

> **Ejemplo, no el endpoint que te piden.** Todo este archivo implementa un endpoint inventado,
> `GET /projects/{id}/carga`, que cuenta cuÃ¡ntas tareas de un proyecto tienen responsable y cuÃ¡ntas
> no. Ãšsalo para copiar la **forma** (anotaciones, imports, nombres, estructura de los tests), no el
> contenido. El cÃ³digo de este archivo compila y sus tests pasan contra `taskflow-api` (verificado
> con Spring Boot 3.5.3).

Respuesta del ejemplo:

```json
{"projectId":1,"conResponsable":4,"sinResponsable":1}
```

## 1. DTO de salida â€” `src/main/java/com/taskflow/dto/CargaProyectoResponse.java`

```java
package com.taskflow.dto;

/**
 * CargaProyectoResponse â€” contrato de salida de GET /projects/{id}/carga.
 * Un record: Jackson lo serializa por sus componentes, en este orden.
 */
public record CargaProyectoResponse(
        Long projectId,
        long conResponsable,
        long sinResponsable
) {
}
```

## 2. Mapper â€” mÃ©todo nuevo en `src/main/java/com/taskflow/mapper/ProjectMapper.java`

```java
    /** Conteos ya calculados por el service -> DTO de salida de GET /projects/{id}/carga. */
    public static CargaProyectoResponse aCarga(Long projectId, long conResponsable, long sinResponsable) {
        return new CargaProyectoResponse(projectId, conResponsable, sinResponsable);
    }
```

(y el import `com.taskflow.dto.CargaProyectoResponse` arriba del archivo).

## 3. Service â€” mÃ©todo nuevo en `src/main/java/com/taskflow/service/ProjectService.java`

`ProjectService` ya tiene `taskRepository`: no hace falta inyectar nada nuevo. Recibe el proyecto ya
encontrado (el 404 lo resuelve el controller, como en `GET /projects/{id}/tasks`).

```java
    /**
     * Carga de un proyecto: cuÃ¡ntas de sus tareas tienen responsable y cuÃ¡ntas no.
     * Reutiliza ReportService.SIN_ASIGNAR (no reescribe la regla).
     */
    public CargaProyectoResponse carga(Project proyecto) {
        List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
        long sinResponsable = tareas.stream().filter(ReportService.SIN_ASIGNAR).count();
        return ProjectMapper.aCarga(proyecto.getId(), tareas.size() - sinResponsable, sinResponsable);
    }
```

(imports: `com.taskflow.dto.CargaProyectoResponse`, `com.taskflow.mapper.ProjectMapper`).

## 4. Controller â€” mÃ©todo nuevo en `src/main/java/com/taskflow/controller/ProjectController.java`

```java
    /** GET /projects/{id}/carga â€” 200 con los conteos; 404 uniforme si el proyecto no existe. */
    @Operation(summary = "Carga de un proyecto",
            description = "CuÃ¡ntas tareas del proyecto tienen responsable y cuÃ¡ntas no. 404 si el proyecto no existe.")
    @GetMapping("/projects/{id}/carga")
    public CargaProyectoResponse getCarga(@PathVariable("id") Long id) {
        Project proyecto = projectService.buscarPorId(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        return projectService.carga(proyecto);
    }
```

(import: `com.taskflow.dto.CargaProyectoResponse`; `Project` y `ProjectNotFoundException` ya estÃ¡n importados).

## 5. Test unitario (clase nueva) â€” `src/test/java/com/taskflow/unit/CargaProyectoServiceTest.java`

```java
package com.taskflow.unit;

import com.taskflow.dto.CargaProyectoResponse;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/** Unit de ProjectService.carga: sin Spring, repositorios mockeados, tareas reales. */
@ExtendWith(MockitoExtension.class)
class CargaProyectoServiceTest {

    // Un @Mock por CADA dependencia del constructor de ProjectService.
    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    private final Project proyecto = new Project(1L, "Plataforma", "d", 1L, null);

    @Test
    void carga_cuentaConYSinResponsable() throws TaskValidationException {
        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(
                tarea(1L, 1L), tarea(2L, null), tarea(3L, 2L)));

        // 3 tareas y solo la 2 sin responsable -> 2 con, 1 sin (contado a mano, no copiado del cÃ³digo)
        assertEquals(new CargaProyectoResponse(1L, 2, 1), service.carga(proyecto));
    }

    @Test
    void carga_proyectoSinTareas_todoEnCero() {
        when(taskRepository.findByProjectId(1L)).thenReturn(List.of());

        assertEquals(new CargaProyectoResponse(1L, 0, 0), service.carga(proyecto));
    }

    private Task tarea(Long id, Long assigneeId) throws TaskValidationException {
        return new Task(id, "Tarea " + id, "d", TaskStatus.TODO, Priority.MED, 1L, assigneeId, null);
    }
}
```

## 6. Test slice (clase nueva) â€” `src/test/java/com/taskflow/slice/CargaProyectoControllerTest.java`

```java
package com.taskflow.slice;

import com.taskflow.controller.ProjectController;
import com.taskflow.dto.CargaProyectoResponse;
import com.taskflow.model.Project;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Slice web de GET /projects/{id}/carga: solo la capa HTTP; la lÃ³gica se prueba en el unit. */
@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)   // la seguridad se prueba en integration/, no aquÃ­
class CargaProyectoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    // Sin este mock el slice intenta crear el filtro JWT real y falla por JwtService.
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getCarga_existente_devuelve200ConCadaCampo() throws Exception {
        when(projectService.buscarPorId(1L)).thenReturn(Optional.of(new Project(1L, "Plataforma", "d", 1L, null)));
        when(projectService.carga(any(Project.class))).thenReturn(new CargaProyectoResponse(1L, 4, 1));

        mockMvc.perform(get("/projects/1/carga"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(1))
                .andExpect(jsonPath("$.conResponsable").value(4))
                .andExpect(jsonPath("$.sinResponsable").value(1));
    }

    @Test
    void getCarga_proyectoInexistente_devuelve404() throws Exception {
        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/99/carga"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
```

## 7. Comprobar

```powershell
mvn -q test
```

Termina sin lÃ­neas `[ERROR]` y con cÃ³digo de salida 0. `git status --porcelain src/test` muestra solo
lÃ­neas que empiezan por `??` (archivos nuevos): ningÃºn test existente cambiÃ³.


[cost: 1% used Â· $0.30 left]
````

</details>


---

<sub>10s</sub>

### `powershell`

**Revisar cambios existentes**

<details>
<summary>Arguments</summary>

```json
{
  "command": "git status --short",
  "description": "Revisar cambios existentes"
}
```

</details>

```

<shellId: 0 completed with exit code 0>

[cost: 1% used Â· $0.30 left]
```


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\service\\TaskService.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\service\TaskService.java`

<details>
<summary>126 lines</summary>

```
package com.taskflow.service;

import com.taskflow.dto.TaskRequest;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskStateException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * TaskService â€” la capa de negocio de las tareas. Orquesta; las reglas viven en Task (tÃ­tulo 3-120,
 * projectId obligatorio, dueDate no en el pasado al crear, no DONE sin assignee).
 *
 * Piezas clave:
 *   - crear(...) recibe el projectId del PATH (no un id fijo) y arma la entidad con el TaskMapper
 *     (que pasa por la factory Task.crear).
 *   - reemplazar (PUT), eliminar (DELETE) y cambiarStatus (PATCH); completar(...) DELEGA en
 *     cambiarStatus.
 *   - cambiarStatus TRADUCE la checked TaskValidationException que lanza setStatus a la unchecked
 *     TaskStateException -> el advice la mapea a 422. Sin tocar el dominio.
 *
 * La existencia del proyecto al crear (404) se valida en el controller (contra ProjectService): este
 * service no depende del repositorio de proyectos, y asÃ­ el filtrado por proyecto vive solo en
 * ProjectService.tareasDe.
 */
@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    /**
     * Crea una tarea a partir del DTO de entrada y el projectId del PATH. El TaskMapper pasa por la
     * factory Task.crear (status=TODO, id=null, regla "dueDate no en el pasado"); el repositorio le
     * asigna el id en save. La checked sube al advice si el tÃ­tulo o la fecha no cumplen (-> 400).
     */
    public Task crear(TaskRequest request, Long projectId) throws TaskValidationException {
        Task nueva = TaskMapper.aEntidadNueva(request, projectId);
        return repository.save(nueva);
    }

    /**
     * Reemplazo COMPLETO (PUT): busca la tarea (404 si no existe), y arma una tarea rehidratada con el
     * MISMO id, conservando status y projectId actuales; el resto viene del request. save hace upsert.
     */
    public Task reemplazar(Long id, TaskRequest request) throws TaskValidationException {
        Task actual = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        Task reemplazo = TaskMapper.aReemplazo(id, actual.getStatus(), actual.getProjectId(), request);
        return repository.save(reemplazo);
    }

    /**
     * Elimina una tarea (DELETE): existe -> borra (204 en el controller); no existe -> TaskNotFound
     * -> el advice responde 404. El findById previo hace explÃ­cito el "no existe" (vÃ­a Optional).
     */
    public void eliminar(Long id) {
        repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        repository.deleteById(id);
    }

    /**
     * Cambia el estado (PATCH): busca la tarea (404 si no existe) y aplica setStatus, que puede lanzar
     * la CHECKED TaskValidationException por la regla "no DONE sin assignee". La CAPTURA y la TRADUCE
     * a la unchecked TaskStateException -> el advice la mapea a 422. El dominio (setStatus) no se toca.
     */
    public Task cambiarStatus(Long id, TaskStatus nuevoStatus) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        try {
            task.setStatus(nuevoStatus);
        } catch (TaskValidationException e) {
            throw new TaskStateException(e.getMessage());
        }
        return repository.save(task);
    }

    /**
     * Completa una tarea (la pasa a DONE). DELEGA en cambiarStatus(id, DONE): un
     * solo camino para "cambiar de estado", que ademÃ¡s hereda la traducciÃ³n a 422.
     */
    public Task completar(Long id) {
        return cambiarStatus(id, TaskStatus.DONE);
    }

    /**
     * Lista todas las tareas ordenadas con la estrategia POR_URGENCIA (reuso LITERAL de la Strategy de
     * TaskOrders): vencidas primero, luego prioridad HIGH->LOW, luego fecha ascendente (nulls al final).
     */
    public List<Task> listar() {
        return repository.findAll().stream()
                .sorted(TaskOrders.POR_URGENCIA)
                .toList();
    }

    /** Lista solo tareas vencidas, ordenadas por fecha lÃ­mite ascendente. */
    public List<Task> vencidas() {
        return repository.findAll().stream()
                .filter(Task::estaVencida)
                .sorted(TaskOrders.POR_FECHA)
                .toList();
    }

    /** Lista las tareas sin responsable, ordenadas por fecha lÃ­mite ascendente. */
    public List<Task> sinResponsable() {
        return repository.findAll().stream()
                .filter(ReportService.SIN_ASIGNAR)
                .sorted(TaskOrders.POR_FECHA)
                .toList();
    }

    /** Filtra las tareas por estado (?status=). '==' entre enums es seguro. */
    public List<Task> porEstado(TaskStatus status) {
        return repository.findAll().stream()
                .filter(t -> t.getStatus() == status)
                .toList();
    }

    /** Busca una tarea por id: delega en el repositorio y deja subir el Optional TAL CUAL. */
    public Optional<Task> buscarPorId(Long id) {
        return repository.findById(id);
    }

    /** Filtro por prioridad (?priority=): MISMO patrÃ³n que porEstado. */
    public List<Task> porPrioridad(Priority priority) {
        return repository.findAll().stream()
                .filter(t -> t.getPriority() == priority)
                .toList();
    }
}


[cost: 1% used Â· $0.30 left]
```

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\controller\\TaskController.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\controller\TaskController.java`

<details>
<summary>142 lines</summary>

```
package com.taskflow.controller;

import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.dto.TaskStatusUpdateRequest;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * TaskController â€” la PUERTA HTTP de las tareas: CRUD completo, y la entidad Task NO sale por la
 * puerta: toda firma habla en DTOs (TaskRequest / TaskResponse).
 *
 * Contrato de responsabilidades: el controller traduce HTTP <-> dominio y delega. AdemÃ¡s de
 * TaskService, inyecta ProjectService para el cableo Taskâ†”Project (validar que el
 * proyecto exista al crear una tarea bajo su path).
 *
 * La checked TaskValidationException se declara con throws y SUBE al GlobalExceptionHandler (que la
 * mapea a 400). No se atrapa aquÃ­ porque tiene un handler global esperÃ¡ndola: una excepciÃ³n se
 * maneja en la capa que PUEDE hacer algo con ella, y Ã©sa es el advice.
 */
@RestController
@Tag(name = "Tasks", description = "CRUD de tareas: crear bajo un proyecto, leer, reemplazar, cambiar estado y borrar.")
public class TaskController {

    private final TaskService taskService;
    private final ProjectService projectService;

    public TaskController(TaskService taskService, ProjectService projectService) {
        this.taskService = taskService;
        this.projectService = projectService;
    }

    /** GET /tasks â€” todas o filtradas por ?status= / ?priority=. Devuelve TaskResponse. */
    @Operation(summary = "Lista tareas",
            description = "Todas las tareas, o filtradas por ?status= / ?priority=. Devuelve TaskResponse.")
    @GetMapping("/tasks")
    public List<TaskResponse> getTasks(
            @RequestParam(name = "status", required = false) TaskStatus status,
            @RequestParam(name = "priority", required = false) Priority priority) {
        List<Task> tareas;
        if (status != null) {
            tareas = taskService.porEstado(status);
        } else if (priority != null) {                 // mismo patrÃ³n que ?status=
            tareas = taskService.porPrioridad(priority);
        } else {
            tareas = taskService.listar();
        }
        return tareas.stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/overdue â€” tareas vencidas ordenadas por fecha lÃ­mite ascendente. */
    @Operation(summary = "Lista tareas vencidas",
            description = "Devuelve las tareas vencidas ordenadas por fecha lÃ­mite ascendente.")
    @GetMapping("/tasks/overdue")
    public List<TaskResponse> getOverdueTasks() {
        return taskService.vencidas().stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/unassigned â€” tareas sin responsable, ordenadas por fecha lÃ­mite. */
    @Operation(summary = "Lista tareas sin responsable",
            description = "Devuelve las tareas sin responsable ordenadas por fecha lÃ­mite.")
    @GetMapping("/tasks/unassigned")
    public List<TaskResponse> getUnassignedTasks() {
        return taskService.sinResponsable().stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/{id} â€” 200 con TaskResponse, o 404 uniforme (orElseThrow -> advice). */
    @Operation(summary = "Obtiene una tarea por id",
            description = "200 con el TaskResponse; 404 uniforme si el id no existe.")
    @GetMapping("/tasks/{id}")
    public TaskResponse getTaskPorId(@PathVariable("id") Long id) {
        Task task = taskService.buscarPorId(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        return TaskMapper.aResponse(task);
    }

    /**
     * POST /projects/{projectId}/tasks â€” crea una tarea bajo un proyecto. 201 + header Location
     * apuntando a donde el recurso SE LEE (/tasks/{id}), no a la URL de creaciÃ³n. @Valid dispara Bean
     * Validation (400 si falla). Cableo: si el proyecto no existe -> 404 (ProjectNotFoundException).
     */
    @Operation(summary = "Crea una tarea dentro de un proyecto",
            description = "El proyecto debe existir (404 si no). La tarea nace en estado TODO.")
    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<TaskResponse> createTask(@PathVariable("projectId") Long projectId,
                                                   @Valid @RequestBody TaskRequest request)
            throws TaskValidationException {
        projectService.buscarPorId(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        Task creada = taskService.crear(request, projectId);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/tasks/{id}")
                .buildAndExpand(creada.getId())
                .toUri();
        return ResponseEntity.created(location).body(TaskMapper.aResponse(creada));
    }

    /** PUT /tasks/{id} â€” reemplazo COMPLETO. 200 con TaskResponse; 404 si no existe. */
    @Operation(summary = "Reemplaza una tarea por completo",
            description = "SemÃ¡ntica PUT: conserva id, status y projectId; el resto viene del cuerpo.")
    @PutMapping("/tasks/{id}")
    public TaskResponse updateTask(@PathVariable("id") Long id,
                                   @Valid @RequestBody TaskRequest request)
            throws TaskValidationException {
        Task actualizada = taskService.reemplazar(id, request);
        return TaskMapper.aResponse(actualizada);
    }

    /** DELETE /tasks/{id} â€” 204 No Content; 404 uniforme si no existe (advice). */
    @Operation(summary = "Borra una tarea",
            description = "204 No Content; 404 uniforme si la tarea no existe.")
    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("id") Long id) {
        taskService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /tasks/{id}/status â€” cambia SOLO el estado. 200 con TaskResponse; 404 si no existe; y
     * 422 si la regla de estado lo prohÃ­be (DONE sin assignee), vÃ­a TaskStateException.
     */
    @Operation(summary = "Cambia el estado de una tarea",
            description = "TODO/IN_PROGRESS/DONE. Pasar a DONE sin responsable responde 422.")
    @PatchMapping("/tasks/{id}/status")
    public TaskResponse patchStatus(@PathVariable("id") Long id,
                                    @Valid @RequestBody TaskStatusUpdateRequest request) {
        Task actualizada = taskService.cambiarStatus(id, request.status());
        return TaskMapper.aResponse(actualizada);
    }
}


[cost: 1% used Â· $0.30 left]
```

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\repository\\TaskRepository.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\repository\TaskRepository.java`

<details>
<summary>34 lines</summary>

```
package com.taskflow.repository;

import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * TaskRepository â€” extiende JpaRepository&lt;Task, Long&gt;: save/findById/findAll/deleteById VIENEN
 * GRATIS (+ count/existsById/etc.). NO se implementa nadie: un PROXY de runtime lo hace (la misma
 * "magia" de la inyecciÃ³n de dependencias).
 *
 * La paga de programar contra una interfaz: TaskService/ReportService dependen de ESTE contrato, y
 * sus firmas (Optional&lt;Task&gt; findById, void deleteById) son las de Spring Data. Si cambiara la
 * implementaciÃ³n, el servicio no se tocarÃ­a: depende de la interfaz, no de JPA.
 *
 * DERIVED QUERIES: el NOMBRE del mÃ©todo es la query. GramÃ¡tica findBy + propiedad + And/Not/
 * Containing/IgnoreCase/OrderBy, y countBy. Se validan AL ARRANCAR: un nombre con una propiedad que
 * no existe (p.ej. findByEstado) lanza QueryCreationException y la app NO levanta â€” error de arranque,
 * no de runtime. Estas seis se prueban en TaskRepositoryTest (@DataJpaTest).
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    /** Tareas en un estado dado (hoy la usan los tests; queda para vistas por estado). */
    List<Task> findByStatus(TaskStatus status);

    /** Tareas de un proyecto (por la columna project_id). La consume ProjectService.tareasDe. */
    List<Task> findByProjectId(Long projectId);

    /** Combina dos criterios con And: tareas de un asignado en un estado. */
    List<Task> findByAssigneeIdAndStatus(Long assigneeId, TaskStatus status);

    /** LIKE case-insensitive: tÃ­tulo que CONTIENE el fragmento (la BD hace el filtrado). */
    List<Task> findByTitleContainingIgnoreCase(String fragment);

    /** El complemento de findByStatus: todas MENOS las de ese estado (Not). Sirve a "pendientes". */
    List<Task> findByStatusNot(TaskStatus status);

    /** Cuenta en la BD (no trae filas para contarlas): conteo por estado. */
    long countByStatus(TaskStatus status);
}


[cost: 1% used Â· $0.30 left]
```

</details>


---

<sub>13s</sub>

### `view` â€” Failed

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\model\\TaskOrders.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\model\TaskOrders.java`

```
Path does not exist
```


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\dto\\TaskResponse.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\dto\TaskResponse.java`

<details>
<summary>25 lines</summary>

```
package com.taskflow.dto;

import com.taskflow.model.Priority;
import com.taskflow.model.TaskStatus;

import java.time.LocalDate;

/**
 * TaskResponse â€” el CONTRATO de SALIDA de una tarea (lo que la API devuelve). Es un record: Jackson
 * lo serializa a JSON por sus componentes.
 *
 * "Â¿Si trae los mismos 8 campos que la entidad, para quÃ© el DTO?" â€” son casi iguales; el valor
 * es el DESACOPLE. La entidad Task lleva anotaciones JPA (@Entity/@Id...) que NO tienen por quÃ©
 * asomar en el JSON, y hay entidades con campos que JAMÃS deben salir (el passwordHash de User). El
 * contrato de salida se mantiene estable aunque la entidad cambie por dentro.
 */
public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Priority priority,
        Long projectId,
        Long assigneeId,
        LocalDate dueDate
) {
}


[cost: 1% used Â· $0.30 left]
```

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\exception\\TaskValidationException.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\exception\TaskValidationException.java`

<details>
<summary>16 lines</summary>

```
package com.taskflow.exception;

/**
 * TaskValidationException â€” excepciÃ³n CHECKED (extiende Exception) para reglas de
 * negocio violadas por input del usuario: algo esperable y recuperable.
 *
 * Al ser checked, el compilador OBLIGA a quien la recibe a decidir quÃ© hacer en vez de
 * dejar que el programa reviente: declararla con throws y dejarla subir (el
 * GlobalExceptionHandler la responde como 400) o capturarla y traducirla (TaskService.
 * cambiarStatus la convierte en TaskStateException -> 422).
 */
public class TaskValidationException extends Exception {

    public TaskValidationException(String mensaje) {
        super(mensaje);
    }
}


[cost: 1% used Â· $0.30 left]
```

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\mapper\\TaskMapper.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\mapper\TaskMapper.java`

<details>
<summary>49 lines</summary>

```
package com.taskflow.mapper;

import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;

/**
 * TaskMapper â€” el puente entre el CONTRATO (DTOs) y el DOMINIO (entidad Task). Mapeo A MANO con
 * mÃ©todos estÃ¡ticos: barato, visible y testeable. Es una clase de utilidades â€” constructor privado,
 * no se instancia.
 *
 * Alternativa: MapStruct automatiza este mapeo en el mundo real; aquÃ­ se hace a mano para
 * ENTENDER el costo antes de esconderlo detrÃ¡s de una librerÃ­a.
 *
 * Nota clave "crear vs rehidratar": aEntidadNueva pasa por la FACTORY Task.crear
 * (aplica "dueDate no en el pasado"); aReemplazo pasa por el CONSTRUCTOR de rehidrataciÃ³n (permite
 * editar una tarea vieja con fecha ya pasada).
 */
public final class TaskMapper {

    private TaskMapper() {
        // no instanciable
    }

    /**
     * POST: DTO de entrada + projectId del PATH -> entidad NUEVA por la factory de negocio.
     * Task.crear fija status=TODO e id=null, y aplica la regla temporal de dueDate. Firma:
     * crear(title, description, priority, dueDate, projectId, assigneeId).
     */
    public static Task aEntidadNueva(TaskRequest req, Long projectId) throws TaskValidationException {
        return Task.crear(req.title(), req.description(), req.priority(),
                req.dueDate(), projectId, req.assigneeId());
    }

    /**
     * PUT (reemplazo COMPLETO): DTO de entrada + el estado y el proyecto ACTUALES -> entidad
     * rehidratada con el MISMO id. Conservamos id, status y projectId (el cliente no los toca por
     * PUT); el resto (title, description, priority, assigneeId, dueDate) viene del request. El
     * constructor de rehidrataciÃ³n valida las invariantes (tÃ­tulo, projectId) sin la regla temporal.
     */
    public static Task aReemplazo(Long id, TaskStatus statusActual, Long projectIdActual, TaskRequest req)
            throws TaskValidationException {
        return new Task(id, req.title(), req.description(), statusActual, req.priority(),
                projectIdActual, req.assigneeId(), req.dueDate());
    }

    /** Entidad -> DTO de salida (los 8 campos). La entidad Task NO cruza el controller: cruza esto. */
    public static TaskResponse aResponse(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(),
                t.getPriority(), t.getProjectId(), t.getAssigneeId(), t.getDueDate());
    }
}


[cost: 1% used Â· $0.30 left]
```

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\advice\\GlobalExceptionHandler.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\advice\GlobalExceptionHandler.java`

<details>
<summary>117 lines</summary>

```
package com.taskflow.advice;

import com.taskflow.dto.ErrorResponse;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskStateException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.exception.UsernameAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;

/**
 * GlobalExceptionHandler â€” el INTERCEPTOR GLOBAL de excepciones de la API. Centraliza en un solo
 * lugar lo que sin Ã©l queda disperso: el 404 a mano en cada controller, el 400 default feo de Boot,
 * y la TaskValidationException dando 500.
 *
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody: cada mÃ©todo devuelve el cuerpo JSON
 * directo. Cada @ExceptionHandler ataja UN tipo (o una lista de tipos) y lo traduce al ErrorResponse
 * uniforme con su status. Spring elige el handler MÃS ESPECÃFICO declarado.
 *
 * Mapa de decisiÃ³n de status:
 *   400 = el request estÃ¡ mal construido/formato   (Bean Validation, JSON malformado, tipo ilegible)
 *   404 = el recurso no existe
 *   422 = el request es impecable, pero el ESTADO del negocio dice "no" (regla de estado)
 *
 * LecciÃ³n "el advice tragÃ³n": NO declaramos un handler de Exception.class
 * "por si acaso" â€” se tragarÃ­a los 400/404 que Spring ya lanza (HttpMessageNotReadableException,
 * NoResourceFoundException) y los volverÃ­a 500. Regla: maneja lo que CONOCES; deja que Spring
 * responda su default para lo que no. Si algÃºn dÃ­a declaras el genÃ©rico, declara TAMBIÃ‰N explÃ­citas
 * las de Spring que te importan (como estas de abajo) y re-prueba los casos de error.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 404 â€” recurso inexistente. Un solo handler para las dos excepciones de "no encontrado". */
    @ExceptionHandler({TaskNotFoundException.class, ProjectNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
    }

    /**
     * 400 â€” reglas de dominio violadas al CREAR/EDITAR (tÃ­tulo fuera de rango, projectId nulo,
     * dueDate en el pasado al crear). Es la checked TaskValidationException subiendo desde
     * Task.crear/constructor: aquÃ­ es donde "la fecha pasada da 400".
     */
    @ExceptionHandler(TaskValidationException.class)
    public ResponseEntity<ErrorResponse> handleTaskValidation(TaskValidationException ex) {
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of());
    }

    /**
     * 400 con DETALLE POR CAMPO â€” fallÃ³ @Valid en un @RequestBody (Bean Validation en la frontera).
     * getFieldErrors() + stream map a "campo: mensaje": el cuerpo default de Boot,
     * feo y sin detalle, se vuelve una lista accionable de quÃ© campo fallÃ³ y por quÃ©.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBeanValidation(MethodArgumentNotValidException ex) {
        List<String> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .toList();
        return construir(HttpStatus.BAD_REQUEST, "La validaciÃ³n de la peticiÃ³n fallÃ³.", errores);
    }

    /**
     * 400 â€” JSON malformado o valor ilegible (una coma de mÃ¡s, un enum que no matchea como
     * {"status":"FINISHED"}). Ocurre en la DESERIALIZACIÃ“N, ANTES de @Valid: por eso el parseo NUNCA
     * dispara la validaciÃ³n (parseo != validaciÃ³n). Handler EXPLÃCITO de esta excepciÃ³n DE Spring.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return construir(HttpStatus.BAD_REQUEST, "JSON malformado o valor ilegible.", List.of());
    }

    /**
     * 422 â€” el request es sintÃ¡cticamente impecable, pero el ESTADO del dominio no permite la
     * operaciÃ³n ("no DONE sin assignee"). TaskService.cambiarStatus tradujo la TaskValidationException
     * de setStatus a esta TaskStateException. Es la distinciÃ³n de diseÃ±o frente al 400.
     */
    @ExceptionHandler(TaskStateException.class)
    public ResponseEntity<ErrorResponse> handleState(TaskStateException ex) {
        return construir(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), List.of());
    }

    /**
     * 409 â€” username duplicado al registrar. El request es vÃ¡lido, pero choca con el estado
     * actual del recurso (username Ãºnico). AuthService.register lanza UsernameAlreadyExistsException.
     */
    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleUsernameExists(UsernameAlreadyExistsException ex) {
        return construir(HttpStatus.CONFLICT, ex.getMessage(), List.of());
    }

    /**
     * 401 â€” credenciales invÃ¡lidas en el login. El AuthenticationManager lanza
     * BadCredentialsException DENTRO del controller /auth/login (endpoint pÃºblico), asÃ­ que SÃ llega
     * al advice (contraste con las excepciones del filtro JWT, que corren antes del DispatcherServlet
     * y este advice NO ve). No se filtra si fallÃ³ el usuario o el password: mensaje genÃ©rico a propÃ³sito.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        return construir(HttpStatus.UNAUTHORIZED, "Credenciales invÃ¡lidas.", List.of());
    }

    /**
     * 400 para un path variable de tipo ilegible: GET /tasks/abc (id no numÃ©rico) sin este handler da
     * un 400 default sin cuerpo uniforme; aquÃ­ lo unificamos al ErrorResponse.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return construir(HttpStatus.BAD_REQUEST,
                "El parÃ¡metro '" + ex.getName() + "' tiene un valor ilegible.", List.of());
    }

    /** FÃ¡brica del cuerpo uniforme: mismo formato para todos los status. */
    private ResponseEntity<ErrorResponse> construir(HttpStatus status, String message, List<String> errors) {
        ErrorResponse cuerpo = new ErrorResponse(Instant.now(), status.value(), message, errors);
        return ResponseEntity.status(status).body(cuerpo);
    }
}


[cost: 1% used Â· $0.30 left]
```

</details>


---

<sub>17s</sub>

### `glob`

**\*\*/TaskOrders.java**

`"**/TaskOrders.java" in src`

```
C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\service\TaskOrders.java

[cost: 2% used Â· $0.30 left]
```


---

<sub>16s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\test\\java\\com\\taskflow\\unit\\TaskServiceTest.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\test\java\com\taskflow\unit\TaskServiceTest.java`

<details>
<summary>205 lines</summary>

```
package com.taskflow.unit;

import com.taskflow.dto.TaskRequest;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskStateException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * TaskServiceTest â€” UNIT PURO con Mockito: aquÃ­ NO arranca Spring â€” la clase corre en MILISEGUNDOS.
 *
 * Por quÃ© Mockito: TaskRepository es una interfaz cuya Ãºnica implementaciÃ³n es un proxy de Spring Data
 * respaldado por una BD. Un *fake* en memoria (rÃ¡pido y determinista) tambiÃ©n serÃ­a legÃ­timo, pero no
 * existe: para probar el service EN AISLAMIENTO no hay implementaciÃ³n de juguete que instanciar
 * -> por eso existe Mockito: el mock SUSTITUYE al fake cuando el colaborador real exige infraestructura.
 *
 * Reglas aplicadas:
 *   - @ExtendWith(MockitoExtension.class): sin ella, @Mock queda null.
 *   - Los DATOS (Task) se construyen DE VERDAD con el constructor de rehidrataciÃ³n; SOLO el COLABORADOR
 *     (el repository) se mockea.
 *   - MockitoExtension corre en strict-stubs: un when(...) que ningÃºn camino usa FALLA la clase
 *     (UnnecessaryStubbingException) -> aquÃ­ cada stub tiene propÃ³sito.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private com.taskflow.service.TaskService service;

    private static final Long PROYECTO = 1L;

    @Nested
    @DisplayName("crear")
    class Crear {

        @Test
        void crear_valida_delegaEnSaveYDevuelveTareaConId() throws TaskValidationException {
            // El request pasa por TaskMapper.aEntidadNueva -> Task.crear (status=TODO, id=null). El
            // repositorio, mockeado, "devuelve" una tarea YA con id (lo que la BD real harÃ­a en save).
            TaskRequest request = new TaskRequest("Redactar informe", "desc", Priority.HIGH, 5L, null);
            Task tareaConId = new Task(99L, "Redactar informe", "desc",
                    TaskStatus.TODO, Priority.HIGH, PROYECTO, 5L, null);
            when(repository.save(any(Task.class))).thenReturn(tareaConId);

            Task creada = service.crear(request, PROYECTO);

            assertNotNull(creada.getId());
            assertEquals(99L, creada.getId());
        }

        @Test
        @DisplayName("thenThrow: el mock simula una BD caÃ­da â€” lo que el colaborador real no te da nunca")
        void crear_conBdCaida_propagaLaExcepcion() {
            // thenThrow: con la BD real NO puedes provocar una caÃ­da a demanda; el mock sÃ­.
            TaskRequest request = new TaskRequest("Tarea vÃ¡lida", "desc", Priority.MED, 5L, null);
            when(repository.save(any(Task.class)))
                    .thenThrow(new RuntimeException("ConexiÃ³n a la BD perdida"));

            assertThrows(RuntimeException.class, () -> service.crear(request, PROYECTO));
        }
    }

    @Nested
    @DisplayName("cambiarStatus")
    class CambiarStatus {

        @Test
        void cambiarStatus_conAssignee_guardaDone() {
            // El dato se construye REAL (constructor de rehidrataciÃ³n), con assignee -> SÃ puede pasar a
            // DONE. Solo el repository (colaborador) se mockea.
            Task tareaConAssignee = tarea(1L, "Con responsable", 5L);
            when(repository.findById(1L)).thenReturn(Optional.of(tareaConAssignee));
            when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

            service.cambiarStatus(1L, TaskStatus.DONE);

            // ArgumentCaptor: capturar el Task que VIAJÃ“ a save. El retorno no basta cuando lo que
            // importa es el OBJETO MUTADO que se persistiÃ³.
            ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
            verify(repository).save(captor.capture());
            assertEquals(TaskStatus.DONE, captor.getValue().getStatus());
        }

        @Test
        void cambiarStatus_idInexistente_lanzaTaskNotFoundException() {
            when(repository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(TaskNotFoundException.class,
                    () -> service.cambiarStatus(999L, TaskStatus.DONE));
            // No se llegÃ³ a guardar nada.
            verify(repository, never()).save(any(Task.class));
        }

        @Test
        void cambiarStatus_sinAssignee_lanzaTaskStateExceptionYNoGuarda() {
            // Sin assignee, setStatus(DONE) lanza la checked; cambiarStatus la TRADUCE a TaskStateException.
            // La traducciÃ³n, probada EN AISLAMIENTO (sin HTTP, sin BD).
            Task sinAssignee = tarea(2L, "Sin responsable", null);
            when(repository.findById(2L)).thenReturn(Optional.of(sinAssignee));

            assertThrows(TaskStateException.class,
                    () -> service.cambiarStatus(2L, TaskStatus.DONE));
            // El never() es el assert mÃ¡s valioso del bloque: la regla PROHIBIÃ“ persistir.
            verify(repository, never()).save(any(Task.class));
        }
    }

    @Nested
    @DisplayName("vencidas")
    class Vencidas {

        @Test
        void vencidas_devuelveIdsDeVencidasOrdenadosPorFecha() {
            LocalDate hoy = LocalDate.now();
            Task vencidaHace1Dia = tareaConFecha(1L, "Vencida hace un dÃ­a",
                    TaskStatus.IN_PROGRESS, hoy.minusDays(1));
            Task venceEn3Dias = tareaConFecha(2L, "Vence en tres dÃ­as",
                    TaskStatus.TODO, hoy.plusDays(3));
            Task doneVencidaHace10Dias = tareaConFecha(3L, "Terminada hace diez dÃ­as",
                    TaskStatus.DONE, hoy.minusDays(10));
            Task sinDueDate = tarea(4L, "Tarea sin fecha", 5L);
            Task vencidaHace5Dias = tareaConFecha(5L, "Vencida hace cinco dÃ­as",
                    TaskStatus.TODO, hoy.minusDays(5));
            when(repository.findAll()).thenReturn(List.of(
                    vencidaHace1Dia, venceEn3Dias, doneVencidaHace10Dias, sinDueDate, vencidaHace5Dias));

            List<Long> ids = service.vencidas().stream()
                    .map(Task::getId)
                    .toList();

            assertEquals(List.of(5L, 1L), ids);
        }
    }

    @Nested
    @DisplayName("sinResponsable")
    class SinResponsable {

        @Test
        void sinResponsable_devuelveTareasSinResponsableOrdenadasPorFecha() {
            LocalDate hoy = LocalDate.now();
            Task sinResponsableEn10Dias = tareaSinResponsableConFecha(
                    1L, "Sin responsable en diez dÃ­as", hoy.plusDays(10));
            Task conResponsable = tarea(2L, "Con responsable", 5L);
            Task sinFecha = tarea(3L, "Sin responsable sin fecha", null);
            Task sinResponsableEn2Dias = tareaSinResponsableConFecha(
                    4L, "Sin responsable en dos dÃ­as", hoy.plusDays(2));
            when(repository.findAll()).thenReturn(List.of(
                    sinResponsableEn10Dias, conResponsable, sinFecha, sinResponsableEn2Dias));

            List<Long> ids = service.sinResponsable().stream()
                    .map(Task::getId)
                    .toList();

            assertEquals(List.of(4L, 1L, 3L), ids);
        }

        @Test
        void sinResponsable_sinTareasDevuelveListaVacia() {
            when(repository.findAll()).thenReturn(List.of(
                    tarea(1L, "Con responsable", 5L),
                    tarea(2L, "TambiÃ©n con responsable", 6L)));

            assertEquals(List.of(), service.sinResponsable());
        }
    }

    @Nested
    @DisplayName("eliminar")
    class Eliminar {

        @Test
        void eliminar_existente_llamaDeleteById() {
            Task existente = tarea(1L, "Borrable", 5L);
            when(repository.findById(1L)).thenReturn(Optional.of(existente));

            service.eliminar(1L);

            // verify sobre una operaciÃ³n MUDA (void): el estado no lo delata, la interacciÃ³n sÃ­.
            verify(repository).deleteById(1L);
        }

        @Test
        void eliminar_inexistente_lanzaTaskNotFoundExceptionYNoBorra() {
            when(repository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(TaskNotFoundException.class, () -> service.eliminar(999L));
            // never() + anyLong(): NO se borrÃ³ nada. (Regla "todos matchers o ninguno": aquÃ­ anyLong()).
            verify(repository, never()).deleteById(anyLong());
        }
    }

    /** Fabrica una Task de rehidrataciÃ³n REAL (dato, no mock). assigneeId null = sin responsable. */
    private Task tarea(Long id, String title, Long assigneeId) {
        try {
            return new Task(id, title, "desc", TaskStatus.TODO, Priority.MED, PROYECTO, assigneeId, null);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba invÃ¡lido", e);
        }
    }

    private Task tareaConFecha(Long id, String title, TaskStatus status, LocalDate dueDate) {
        try {
            return new Task(id, title, "desc", status, Priority.MED, PROYECTO, 5L, dueDate);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba invÃ¡lido", e);
        }
    }

    private Task tareaSinResponsableConFecha(Long id, String title, LocalDate dueDate) {
        try {
            return new Task(id, title, "desc", TaskStatus.TODO, Priority.MED, PROYECTO, null, dueDate);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba invÃ¡lido", e);
        }
    }
}


[cost: 2% used Â· $0.30 left]
```

</details>


---

<sub>16s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\test\\java\\com\\taskflow\\slice\\TaskControllerTest.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\test\java\com\taskflow\slice\TaskControllerTest.java`

<details>
<summary>192 lines</summary>

```
package com.taskflow.slice;

import com.taskflow.controller.TaskController;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskStateException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TaskControllerTest â€” SLICE web. El CRUD no necesita un @SpringBootTest lento: le basta
 * @WebMvcTest. AquÃ­ NO se levanta JPA, ni el seeder, ni la seguridad real: solo la
 * capa web (controller + advice + Jackson + validaciÃ³n). El service es un @MockitoBean.
 *
 * Las 3 anotaciones CLAVE del slice:
 *   1. @WebMvcTest(TaskController.class) -> levanta SOLO la capa web de este controller.
 *   2. @MockitoBean del/los service(s) -> el colaborador ausente, programado con when(...).
 *   3. @AutoConfigureMockMvc(addFilters = false) -> la seguridad NO se prueba en el slice: se prueba
 *      donde vive, en integration/. Sin esto, el slice aplica la seguridad default de Boot y TODO da 401.
 *
 * Tropiezo tÃ­pico: el slice ESCANEA los Filter @Component, y JwtAuthenticationFilter arrastra
 * JwtService/JpaUserDetailsService al contexto -> "No qualifying bean of type 'JwtService'". SoluciÃ³n:
 * @MockitoBean JwtAuthenticationFilter (se mockea el filtro para que el slice no cargue sus dependencias).
 *
 * @Mock vs @MockitoBean: aquÃ­ HAY contexto Spring -> @MockitoBean (sustituye un bean). En
 * unit/ NO hay Spring -> @Mock. Regla mecÃ¡nica: Â¿la clase tiene una anotaciÃ³n @...Test de Spring? -> bean.
 *
 * AquÃ­ no hay token: ningÃºn filtro lo exige (addFilters = false).
 */
@WebMvcTest(TaskController.class)
@AutoConfigureMockMvc(addFilters = false)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private ProjectService projectService;   // TaskController tambiÃ©n inyecta ProjectService (cableo Task<->Project)

    // Sin esto: el slice intenta construir el Filter @Component real -> No qualifying bean 'JwtService'.
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // ==================== GET (contra el stub del service, no una semilla) ====================

    @Test
    void getTasks_sinFiltro_retorna200YLista() throws Exception {
        when(taskService.listar()).thenReturn(List.of(
                tarea(1L, "Primera", TaskStatus.TODO),
                tarea(2L, "Segunda", TaskStatus.IN_PROGRESS)));

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Primera"));
    }

    @Test
    void getOverdueTasks_retorna200ConIdYTitulo() throws Exception {
        when(taskService.vencidas()).thenReturn(List.of(
                tarea(42L, "Tarea vencida", TaskStatus.IN_PROGRESS)));

        mockMvc.perform(get("/tasks/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(42))
                .andExpect(jsonPath("$[0].title").value("Tarea vencida"));
    }

    @Test
    void getUnassignedTasks_retorna200ConIdYAssigneeIdNulo() throws Exception {
        when(taskService.sinResponsable()).thenReturn(List.of(
                tareaSinResponsable(42L, "Tarea sin responsable", TaskStatus.TODO)));

        mockMvc.perform(get("/tasks/unassigned"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(42))
                .andExpect(jsonPath("$[0].assigneeId").value(nullValue()));
    }

    @Test
    void getTaskPorId_existente_retorna200ConElTitulo() throws Exception {
        when(taskService.buscarPorId(1L)).thenReturn(Optional.of(tarea(1L, "DiseÃ±ar esquema de BD", TaskStatus.TODO)));

        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DiseÃ±ar esquema de BD"))
                .andExpect(jsonPath("$.projectId").value(1));
    }

    @Test
    void getTaskPorId_inexistente_retorna404() throws Exception {
        // El service dice "no estÃ¡" (Optional vacÃ­o); el controller lanza -> el advice (SÃ vive en el slice) responde 404.
        when(taskService.buscarPorId(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ==================== Escritura (la validaciÃ³n y el advice SÃ viven en el slice) ====================

    @Test
    void postTask_valida_devuelve201ConLocation() throws Exception {
        when(projectService.buscarPorId(1L)).thenReturn(Optional.of(new Project(1L, "P", "d", 1L, null)));
        when(taskService.crear(any(), eq(1L)))
                .thenReturn(tareaCon(10L, "Redactar el informe trimestral", TaskStatus.TODO, 1L));

        String body = """
                {
                  "title": "Redactar el informe trimestral",
                  "description": "Con las mÃ©tricas del quarter",
                  "priority": "HIGH",
                  "assigneeId": 1,
                  "dueDate": "2099-12-31"
                }
                """;

        mockMvc.perform(post("/projects/1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/tasks/\\d+")))
                .andExpect(jsonPath("$.title").value("Redactar el informe trimestral"))
                .andExpect(jsonPath("$.status").value("TODO"));
    }

    /**
     * Frontera de la API, ESPEJO del parametrizado de dominio (TaskValidationTest): tÃ­tulos que
     * violan @NotBlank/@Size -> 400. La validaciÃ³n de forma vive en el slice; ni siquiera se llama al
     * service. 0 -> vacÃ­o; 1,2 -> cortos; 121 -> largo.
     */
    @ParameterizedTest(name = "tÃ­tulo de longitud {0} â†’ 400")
    @ValueSource(ints = {0, 1, 2, 121})
    void postTask_tituloInvalido_devuelve400(int longitud) throws Exception {
        String titulo = "a".repeat(longitud);
        String body = """
                { "title": "%s", "priority": "LOW" }
                """.formatted(titulo);

        mockMvc.perform(post("/projects/1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchStatus_sinAssignee_devuelve422() throws Exception {
        // El service (mockeado) traduce la regla a TaskStateException; el advice la mapea a 422.
        when(taskService.cambiarStatus(6L, TaskStatus.DONE))
                .thenThrow(new TaskStateException("No se puede marcar DONE sin responsable."));

        mockMvc.perform(patch("/tasks/6/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"status\": \"DONE\" }"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void deleteTask_inexistente_devuelve404() throws Exception {
        // eliminar es void -> doThrow(...).when(...) para simular el "no existe".
        doThrow(new TaskNotFoundException(999L)).when(taskService).eliminar(999L);

        mockMvc.perform(delete("/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // ---- helpers de datos (reales, no mocks) ----

    private Task tarea(Long id, String title, TaskStatus status) {
        return tareaCon(id, title, status, 1L);
    }

    private Task tareaCon(Long id, String title, TaskStatus status, Long projectId) {
        try {
            return new Task(id, title, "desc", status, Priority.MED, projectId, 1L, null);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba invÃ¡lido", e);
        }
    }

    private Task tareaSinResponsable(Long id, String title, TaskStatus status) {
        try {
            return new Task(id, title, "desc", status, Priority.MED, 1L, null, null);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba invÃ¡lido", e);
        }
    }

}


[cost: 2% used Â· $0.30 left]
```

</details>


---

<sub>16s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\model\\Task.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\model\Task.java`

<details>
<summary>226 lines</summary>

```
package com.taskflow.model;

import com.taskflow.exception.TaskValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Task â€” entidad central del dominio TaskFlow (persistida con JPA).
 *
 * Es una clase de dominio normal (8 campos, validaciones, comportamiento): NO hay un "modelo de
 * BD" aparte. Lo que la hace entidad, todo por anotaciÃ³n:
 *   - @Entity + @Table(name = "tasks"): esta clase mapea a la tabla TASKS.
 *   - @Id + @GeneratedValue(IDENTITY): el id lo asigna la BD (columna autoincremental). Nada de
 *     secuencia manual en Java: el id lo pone la BD y nadie mÃ¡s.
 *   - @Enumerated(STRING) en status y priority: se guardan como TEXTO ('TODO'), NUNCA como ORDINAL
 *     (0,1,2): reordenar o insertar un enum corromperÃ­a datos histÃ³ricos. El orden LOW,MED,HIGH
 *     es contrato del SORT (compareTo), no del almacenamiento.
 *   - relaciÃ³n @ManyToOne Task->Project (patrÃ³n "asociaciÃ³n de solo lectura"): la COLUMNA la
 *     manda el escalar 'projectId' (por eso Task.crear, TaskService, mappers y DTOs hablan de projectId);
 *     el objeto 'project' solo NAVEGA. Frase ancla: "la columna manda; el objeto navega".
 *
 * TensiÃ³n JPA vs validaciones: JPA rehidrata
 * por reflexiÃ³n con un constructor sin args protegido, SIN pasar por las validaciones. EstÃ¡ bien:
 * Task.crear(...) sigue siendo el ÃšNICO camino de CREACIÃ“N de negocio; JPA solo REHIDRATA datos que
 * ya existÃ­an (la distinciÃ³n crear/rehidratar).
 *
 * OJO: las columnas persistentes NO pueden ser 'final' (JPA las escribe por reflexiÃ³n tras el no-arg);
 * por eso title/description/projectId/dueDate no son 'final'. La inmutabilidad
 * de negocio la sigue garantizando la ausencia de setters pÃºblicos para esos campos.
 */
@Entity
@Table(name = "tasks")
public class Task implements Comparable<Task> {

    // Reglas de longitud del tÃ­tulo (regla de negocio).
    private static final int TITULO_MIN = 3;
    private static final int TITULO_MAX = 120;

    // id nace null; lo asigna la BD (IDENTITY). Ver setId (uso interno de JPA/repo).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    private String description;                 // por convenciÃ³n -> columna DESCRIPTION

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;                  // texto 'TODO'/'IN_PROGRESS'/'DONE' (nunca 0/1/2)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;                  // texto 'LOW'/'MED'/'HIGH'

    // La COLUMNA project_id la posee este escalar (insertable/updatable por default). Sigue siendo
    // el dueÃ±o: Task.crear, el mapper y el servicio hablan con projectId, no con el objeto.
    @Column(name = "project_id", nullable = false)
    private Long projectId;

    // assigneeId se queda Long a secas (juicio explÃ­cito): es nullable, NUNCA navegamos al User
    // completo al leer tareas, y las derived queries operan igual. No toda FK necesita ser objeto:
    // mapea objeto cuando NAVEGAS, deja el id cuando solo REFERENCIAS.
    @Column(name = "assignee_id")
    private Long assigneeId;

    private LocalDate dueDate;                  // por convenciÃ³n -> columna DUE_DATE (camelCase->snake_case)

    /**
     * AsociaciÃ³n de SOLO LECTURA hacia el proyecto. Comparte la MISMA columna project_id con
     * el escalar de arriba, pero marcada insertable=false/updatable=false: no escribe la columna (el
     * escalar lo hace), solo permite NAVEGAR (task.getProject().getName()). LAZY: no se carga hasta
     * que se toca â€” y fuera de una sesiÃ³n abierta, tocarla lanza LazyInitializationException (por eso
     * la API responde con DTOs, nunca con la entidad).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", insertable = false, updatable = false)
    private Project project;

    /**
     * Constructor NO-ARG protegido: EXCLUSIVO de JPA (rehidrataciÃ³n por reflexiÃ³n). Nunca es un camino
     * de creaciÃ³n de negocio. Su existencia es obligatoria para cualquier @Entity: sin Ã©l, al arrancar
     * Hibernate lanza "No default constructor for entity: com.taskflow.model.Task".
     */
    protected Task() {
        // solo para JPA: rehidrataciÃ³n, nunca creaciÃ³n de negocio
    }

    /**
     * Constructor de REHIDRATACIÃ“N: reconstruye una tarea que YA existÃ­a (semilla del DataSeeder,
     * datos releÃ­dos). Valida las INVARIANTES que siempre deben cumplirse (tÃ­tulo y proyecto), pero
     * NO la regla temporal de dueDate: una tarea vencida es un dato vÃ¡lido que hay que poder releer.
     */
    public Task(Long id, String title, String description, TaskStatus status,
                Priority priority, Long projectId, Long assigneeId, LocalDate dueDate)
            throws TaskValidationException {
        // Invariante 1: tÃ­tulo obligatorio, 3-120 chars.
        if (title == null || title.isBlank()) {
            throw new TaskValidationException("El tÃ­tulo es obligatorio (no puede ir vacÃ­o).");
        }
        if (title.length() < TITULO_MIN || title.length() > TITULO_MAX) {
            throw new TaskValidationException(
                    "El tÃ­tulo debe tener entre " + TITULO_MIN + " y " + TITULO_MAX
                            + " caracteres; recibÃ­ " + title.length() + ": \"" + title + "\".");
        }
        // Invariante 2: una tarea no puede existir sin proyecto (regla de negocio).
        if (projectId == null) {
            throw new TaskValidationException(
                    "Una tarea no puede existir sin proyecto (projectId == null).");
        }
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.projectId = projectId;
        this.assigneeId = assigneeId;
        this.dueDate = dueDate;
    }

    /**
     * Factory de CREACIÃ“N de negocio: aÃ±ade la regla temporal (dueDate no en el pasado) y delega en
     * el constructor. id nace null, status nace TODO. La usan el mapper y el servicio tal cual: que
     * Task sea @Entity no cambia esta firma.
     */
    public static Task crear(String title, String description, Priority priority,
                             LocalDate dueDate, Long projectId, Long assigneeId)
            throws TaskValidationException {
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new TaskValidationException(
                    "La fecha lÃ­mite no puede estar en el pasado: " + dueDate + ".");
        }
        return new Task(null, title, description, TaskStatus.TODO, priority, projectId, assigneeId, dueDate);
    }

    // ---- Comportamiento: vive CON los datos ----

    /** true si tiene fecha, ya pasÃ³, y la tarea aÃºn no estÃ¡ terminada. */
    public boolean estaVencida() {
        return dueDate != null && dueDate.isBefore(LocalDate.now()) && status != TaskStatus.DONE;
    }

    // ---- Getters ----

    public Long getId() {
        return id;
    }

    /** Uso interno (JPA/repo) para el id autoincremental. Nadie mÃ¡s lo llama a mano. */
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    public Long getProjectId() {
        return projectId;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Navega al proyecto asociado (asociaciÃ³n de solo lectura). Fuera de una sesiÃ³n JPA abierta puede
     * lanzar LazyInitializationException (por eso la API expone DTOs, no la entidad). En el runtime
     * nadie del camino principal lo usa; existe para NAVEGAR cuando haga falta.
     */
    public Project getProject() {
        return project;
    }

    // ---- Setters SOLO donde el dominio muta ----

    /**
     * Cambia el estado aplicando la regla de negocio: no se puede pasar a DONE una tarea sin
     * responsable (assigneeId). La regla vive AQUÃ, no en el servicio ni en el controller.
     */
    public void setStatus(TaskStatus status) throws TaskValidationException {
        if (status == TaskStatus.DONE && assigneeId == null) {
            throw new TaskValidationException(
                    "No se puede marcar como " + TaskStatus.DONE
                            + " una tarea sin responsable: \"" + title + "\".");
        }
        this.status = status;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    // ---- Identidad de ENTIDAD por id (literalmente lo que hace JPA) ----

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Task otra = (Task) o;
        return Objects.equals(id, otra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // ---- Orden natural por prioridad (Comparable) ----

    @Override
    public int compareTo(Task otra) {
        return this.priority.compareTo(otra.priority);
    }

    @Override
    public String toString() {
        return "Task{id=" + id
                + ", title='" + title + '\''
                + ", status=" + status
                + ", priority=" + priority
                + ", assigneeId=" + (assigneeId == null ? "sin asignar" : assigneeId)
                + ", dueDate=" + (dueDate == null ? "sin fecha" : dueDate)
                + (estaVencida() ? " *VENCIDA*" : "")
                + '}';
    }
}


[cost: 2% used Â· $0.30 left]
```

</details>


---

<sub>19s</sub>

### `view`

**view the file at C:\\Users\\witch\\taskflow-copilot-davidSalazarHernandez\\src\\main\\java\\com\\taskflow\\service\\TaskOrders.java.**

`C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\service\TaskOrders.java`

<details>
<summary>46 lines</summary>

```
package com.taskflow.service;

import com.taskflow.model.Task;

import java.util.Comparator;

/**
 * TaskOrders â€” catÃ¡logo de ESTRATEGIAS de ordenamiento de tareas (patrÃ³n Strategy).
 *
 * Cada constante es una estrategia empaquetada como VALOR (un {@link Comparator}) que se PASA a
 * quien ordena (el contexto: {@code sorted(...)} de los streams). Todo Comparator es ya una
 * estrategia aunque no se le llame asÃ­, y sort/sorted es el contexto que la recibe sin saber cuÃ¡l
 * le tocÃ³. AquÃ­ les damos NOMBRE y las juntamos en un solo lugar reutilizable.
 *
 * {@code TaskService.listar()} de la API ordena con POR_URGENCIA.
 *
 * Clase de utilidades: constructor privado (no se instancia â€” solo se usan sus constantes).
 */
public final class TaskOrders {

    private TaskOrders() {
        // no instanciable: es un catÃ¡logo de constantes
    }

    /**
     * POR_FECHA â€” la estrategia bÃ¡sica: dueDate ascendente, con las tareas SIN fecha
     * (dueDate null) al FINAL. nullsLast evita el NullPointerException al comparar una fecha null.
     */
    public static final Comparator<Task> POR_FECHA =
            Comparator.comparing(Task::getDueDate,
                    Comparator.nullsLast(Comparator.naturalOrder()));

    /** POR_TITULO â€” orden alfabÃ©tico por tÃ­tulo, sin distinguir mayÃºsculas/minÃºsculas. */
    public static final Comparator<Task> POR_TITULO =
            Comparator.comparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER);

    /**
     * POR_URGENCIA â€” la estrategia compuesta, encadenando comparing/thenComparing:
     *   1) las VENCIDAS primero (estaVencida() == true antes que false),
     *   2) a igualdad, prioridad de mayor a menor (HIGH -> MED -> LOW),
     *   3) a igualdad, dueDate ascendente con las sin fecha al final.
     *
     * Detalle: el orden natural del enum Priority es LOW, MED, HIGH (LOW el menor); por eso
     * reverseOrder() deja HIGH primero. Y reverseOrder() sobre el boolean de estaVencida() deja
     * el true (vencida) antes que el false.
     */
    public static final Comparator<Task> POR_URGENCIA =
            Comparator.comparing(Task::estaVencida, Comparator.reverseOrder())
                    .thenComparing(Task::getPriority, Comparator.reverseOrder())
                    .thenComparing(Task::getDueDate,
                            Comparator.nullsLast(Comparator.naturalOrder()));
}


[cost: 2% used Â· $0.29 left]
```

</details>


---

<sub>30s</sub>

### Copilot

La especificaciÃ³n confirma que no hacen falta DTOs ni cambios fuera de `TaskService`, `TaskController` y las dos pruebas nuevas. ImplementarÃ© la validaciÃ³n y normalizaciÃ³n de `q` en el servicio, reutilizando la consulta del repositorio y el comparador existentes.

---

<sub>31s</sub>

### `apply_patch`

<details>
<summary>Arguments</summary>

```json
"*** Begin Patch\n*** Update File: src\\main\\java\\com\\taskflow\\service\\TaskService.java\n@@\n     public List<Task> porPrioridad(Priority priority) {\n         return repository.findAll().stream()\n                 .filter(t -> t.getPriority() == priority)\n                 .toList();\n     }\n+\n+    /** Busca tareas por fragmento de tÃ­tulo y las ordena alfabÃ©ticamente. */\n+    public List<Task> buscarPorTitulo(String q) throws TaskValidationException {\n+        if (q == null || q.strip().isEmpty()) {\n+            throw new TaskValidationException(\"El parÃ¡metro 'q' es obligatorio.\");\n+        }\n+        return repository.findByTitleContainingIgnoreCase(q.strip()).stream()\n+                .sorted(TaskOrders.POR_TITULO)\n+                .toList();\n+    }\n }\n*** Update File: src\\main\\java\\com\\taskflow\\controller\\TaskController.java\n@@\n     public List<TaskResponse> getUnassignedTasks() {\n         return taskService.sinResponsable().stream().map(TaskMapper::aResponse).toList();\n     }\n \n+    /** GET /tasks/search â€” busca por fragmento de tÃ­tulo, sin distinguir mayÃºsculas. */\n+    @Operation(summary = \"Busca tareas por tÃ­tulo\",\n+            description = \"Busca tareas cuyo tÃ­tulo contiene el parÃ¡metro q, sin distinguir mayÃºsculas.\")\n+    @GetMapping(\"/tasks/search\")\n+    public List<TaskResponse> searchTasks(@RequestParam(name = \"q\", required = false) String q)\n+            throws TaskValidationException {\n+        return taskService.buscarPorTitulo(q).stream().map(TaskMapper::aResponse).toList();\n+    }\n+\n     /** GET /tasks/{id} â€” 200 con TaskResponse, o 404 uniforme (orElseThrow -> advice). */\n     @Operation(summary = \"Obtiene una tarea por id\",\n             description = \"200 con el TaskResponse; 404 uniforme si el id no existe.\")\n*** Add File: src\\test\\java\\com\\taskflow\\unit\\BusquedaTareasServiceTest.java\n+package com.taskflow.unit;\n+\n+import com.taskflow.exception.TaskValidationException;\n+import com.taskflow.model.Priority;\n+import com.taskflow.model.Task;\n+import com.taskflow.model.TaskStatus;\n+import com.taskflow.repository.TaskRepository;\n+import com.taskflow.service.TaskService;\n+import org.junit.jupiter.api.Test;\n+import org.junit.jupiter.api.extension.ExtendWith;\n+import org.mockito.InjectMocks;\n+import org.mockito.Mock;\n+import org.mockito.junit.jupiter.MockitoExtension;\n+\n+import java.util.List;\n+\n+import static org.junit.jupiter.api.Assertions.assertEquals;\n+import static org.junit.jupiter.api.Assertions.assertThrows;\n+import static org.mockito.Mockito.never;\n+import static org.mockito.Mockito.verify;\n+import static org.mockito.Mockito.when;\n+\n+/** Pruebas unitarias de la bÃºsqueda y ordenamiento de tareas por tÃ­tulo. */\n+@ExtendWith(MockitoExtension.class)\n+class BusquedaTareasServiceTest {\n+\n+    @Mock\n+    private TaskRepository repository;\n+\n+    @InjectMocks\n+    private TaskService service;\n+\n+    @Test\n+    void buscarPorTitulo_ordenaAlfabeticamente() throws TaskValidationException {\n+        Task zeta = tarea(1L, \"Zeta API\");\n+        Task alfa = tarea(2L, \"Alfa API\");\n+        when(repository.findByTitleContainingIgnoreCase(\"api\")).thenReturn(List.of(zeta, alfa));\n+\n+        assertEquals(List.of(alfa, zeta), service.buscarPorTitulo(\"api\"));\n+    }\n+\n+    @Test\n+    void buscarPorTitulo_recortaConsultaAntesDeBuscar() throws TaskValidationException {\n+        when(repository.findByTitleContainingIgnoreCase(\"api\")).thenReturn(List.of());\n+\n+        service.buscarPorTitulo(\"  api \");\n+\n+        verify(repository).findByTitleContainingIgnoreCase(\"api\");\n+    }\n+\n+    @Test\n+    void buscarPorTitulo_consultaNula_lanzaExcepcionSinConsultarRepositorio() {\n+        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(null));\n+\n+        verify(repository, never()).findByTitleContainingIgnoreCase(org.mockito.ArgumentMatchers.anyString());\n+    }\n+\n+    @Test\n+    void buscarPorTitulo_consultaEnBlanco_lanzaExcepcionSinConsultarRepositorio() {\n+        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(\"   \"));\n+\n+        verify(repository, never()).findByTitleContainingIgnoreCase(org.mockito.ArgumentMatchers.anyString());\n+    }\n+\n+    private Task tarea(Long id, String titulo) throws TaskValidationException {\n+        return new Task(id, titulo, \"DescripciÃ³n\", TaskStatus.TODO, Priority.MED, 1L, null, null);\n+    }\n+}\n*** Add File: src\\test\\java\\com\\taskflow\\slice\\BusquedaTareasControllerTest.java\n+package com.taskflow.slice;\n+\n+import com.taskflow.controller.TaskController;\n+import com.taskflow.exception.TaskValidationException;\n+import com.taskflow.model.Priority;\n+import com.taskflow.model.Task;\n+import com.taskflow.model.TaskStatus;\n+import com.taskflow.security.JwtAuthenticationFilter;\n+import com.taskflow.service.ProjectService;\n+import com.taskflow.service.TaskService;\n+import org.junit.jupiter.api.Test;\n+import org.springframework.beans.factory.annotation.Autowired;\n+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;\n+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;\n+import org.springframework.test.context.bean.override.mockito.MockitoBean;\n+import org.springframework.test.web.servlet.MockMvc;\n+\n+import java.util.List;\n+\n+import static org.mockito.Mockito.when;\n+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;\n+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;\n+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;\n+\n+/** Slice web de GET /tasks/search: la lÃ³gica de bÃºsqueda se prueba en el test unitario. */\n+@WebMvcTest(TaskController.class)\n+@AutoConfigureMockMvc(addFilters = false)\n+class BusquedaTareasControllerTest {\n+\n+    @Autowired\n+    private MockMvc mockMvc;\n+\n+    @MockitoBean\n+    private TaskService taskService;\n+\n+    @MockitoBean\n+    private ProjectService projectService;\n+\n+    @MockitoBean\n+    private JwtAuthenticationFilter jwtAuthenticationFilter;\n+\n+    @Test\n+    void getSearchTasks_conResultados_devuelve200ConIdsYTitulosEnOrden() throws Exception {\n+        when(taskService.buscarPorTitulo(\"api\")).thenReturn(List.of(\n+                tarea(9L, \"Documentar la API con Swagger\"),\n+                tarea(5L, \"Optimizar consultas de la API\")));\n+\n+        mockMvc.perform(get(\"/tasks/search\").param(\"q\", \"api\"))\n+                .andExpect(status().isOk())\n+                .andExpect(jsonPath(\"$[0].id\").value(9))\n+                .andExpect(jsonPath(\"$[0].title\").value(\"Documentar la API con Swagger\"))\n+                .andExpect(jsonPath(\"$[1].id\").value(5))\n+                .andExpect(jsonPath(\"$[1].title\").value(\"Optimizar consultas de la API\"));\n+    }\n+\n+    @Test\n+    void getSearchTasks_sinParametro_devuelve400ConMensajeUniforme() throws Exception {\n+        when(taskService.buscarPorTitulo(null))\n+                .thenThrow(new TaskValidationException(\"El parÃ¡metro 'q' es obligatorio.\"));\n+\n+        mockMvc.perform(get(\"/tasks/search\"))\n+                .andExpect(status().isBadRequest())\n+                .andExpect(jsonPath(\"$.message\").value(\"El parÃ¡metro 'q' es obligatorio.\"));\n+    }\n+\n+    private Task tarea(Long id, String titulo) {\n+        try {\n+            return new Task(id, titulo, \"DescripciÃ³n\", TaskStatus.TODO, Priority.MED, 1L, null, null);\n+        } catch (TaskValidationException e) {\n+            throw new IllegalStateException(\"dato de prueba invÃ¡lido\", e);\n+        }\n+    }\n+}\n*** End Patch\n"
```

</details>

```
Added 2 file(s): C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java, C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\test\java\com\taskflow\slice\BusquedaTareasControllerTest.java
Modified 2 file(s): C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\service\TaskService.java, C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\main\java\com\taskflow\controller\TaskController.java

[cost: 3% used Â· $0.29 left]
```


---

<sub>34s</sub>

### `apply_patch`

<details>
<summary>Arguments</summary>

```json
"*** Begin Patch\n*** Update File: src\\test\\java\\com\\taskflow\\unit\\BusquedaTareasServiceTest.java\n@@\n import static org.mockito.Mockito.never;\n import static org.mockito.Mockito.verify;\n+import static org.mockito.Mockito.verifyNoInteractions;\n import static org.mockito.Mockito.when;\n@@\n         assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(null));\n \n-        verify(repository, never()).findByTitleContainingIgnoreCase(org.mockito.ArgumentMatchers.anyString());\n+        verifyNoInteractions(repository);\n@@\n         assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(\"   \"));\n \n-        verify(repository, never()).findByTitleContainingIgnoreCase(org.mockito.ArgumentMatchers.anyString());\n+        verifyNoInteractions(repository);\n*** End Patch\n"
```

</details>

```
Modified 1 file(s): C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java

[cost: 3% used Â· $0.29 left]
```


---

<sub>38s</sub>

### `apply_patch`

<details>
<summary>Arguments</summary>

```json
"*** Begin Patch\n*** Update File: src\\test\\java\\com\\taskflow\\unit\\BusquedaTareasServiceTest.java\n@@\n-import static org.mockito.Mockito.never;\n import static org.mockito.Mockito.verify;\n import static org.mockito.Mockito.verifyNoInteractions;\n import static org.mockito.Mockito.when;\n@@\n-    void buscarPorTitulo_ordenaAlfabeticamente() throws TaskValidationException {\n+    void buscarPorTitulo_resultadosNoOrdenados_devuelveOrdenAlfabetico() throws TaskValidationException {\n@@\n-    void buscarPorTitulo_recortaConsultaAntesDeBuscar() throws TaskValidationException {\n+    void buscarPorTitulo_consultaConEspacios_buscaConsultaRecortada() throws TaskValidationException {\n@@\n-    void buscarPorTitulo_consultaNula_lanzaExcepcionSinConsultarRepositorio() {\n+    void buscarPorTitulo_consultaNula_lanzaExcepcionSinConsultarRepositorio() {\n@@\n-    void buscarPorTitulo_consultaEnBlanco_lanzaExcepcionSinConsultarRepositorio() {\n+    void buscarPorTitulo_consultaEnBlanco_lanzaExcepcionSinConsultarRepositorio() {\n*** Update File: src\\test\\java\\com\\taskflow\\slice\\BusquedaTareasControllerTest.java\n@@\n-    void getSearchTasks_conResultados_devuelve200ConIdsYTitulosEnOrden() throws Exception {\n+    void buscarTareas_conResultados_devuelve200ConIdsYTitulosEnOrden() throws Exception {\n@@\n-    void getSearchTasks_sinParametro_devuelve400ConMensajeUniforme() throws Exception {\n+    void buscarTareas_sinParametro_devuelve400ConMensajeUniforme() throws Exception {\n*** End Patch\n"
```

</details>

```
Modified 2 file(s): C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java, C:\Users\witch\taskflow-copilot-davidSalazarHernandez\src\test\java\com\taskflow\slice\BusquedaTareasControllerTest.java

[cost: 3% used Â· $0.29 left]
```


---

<sub>1m 2s</sub>

### `powershell`

**Ejecutar la suite completa de Maven**

<details>
<summary>Arguments</summary>

```json
{
  "command": "mvn -q test",
  "description": "Ejecutar la suite completa de Maven",
  "initial_wait": 180,
  "mode": "sync"
}
```

</details>

<details>
<summary>7 lines</summary>

```
Output too large to read at once (30.5 KB). Saved to: C:\Users\witch\AppData\Local\Temp\1796929785574-copilot-tool-output-5048-822bc048-1069-4be5-8679-98ea2e496a02.txt
Consider using tools like rg (for searching), head/tail (for viewing start/end), view with view_range (for specific sections), or jq (for JSON) to examine portions of the output.

Preview (first 500 chars):
13:09:32.586 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.taskflow.integration.AuthControllerTest]: AuthControllerTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
13:09:32.859 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.taskflow.TaskflowApiApplication fo
<shellId: 1 completed with exit code 0>

[cost: 3% used Â· $0.29 left]
```

</details>


---

<sub>1m 5s</sub>

### Copilot

La suite completa terminÃ³ con cÃ³digo 0. Estoy comprobando que el diff se limite a los dos archivos de producciÃ³n indicados y a las dos pruebas nuevas, sin modificaciones ajenas.

---

<sub>1m 6s</sub>

### `powershell`

**Verificar alcance y formato del diff**

<details>
<summary>Arguments</summary>

```json
{
  "command": "git status --short && git diff --check && git diff --stat",
  "description": "Verificar alcance y formato del diff"
}
```

</details>

<details>
<summary>9 lines</summary>

```
 M src/main/java/com/taskflow/controller/TaskController.java
 M src/main/java/com/taskflow/service/TaskService.java
?? src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java
?? src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java
 src/main/java/com/taskflow/controller/TaskController.java |  9 +++++++++
 src/main/java/com/taskflow/service/TaskService.java       | 10 ++++++++++
 2 files changed, 19 insertions(+)
<shellId: 2 completed with exit code 0>

[cost: 3% used Â· $0.29 left]
```

</details>


---

<sub>1m 6s</sub>

### `powershell`

**Revisar implementaciÃ³n y pruebas agregadas**

<details>
<summary>Arguments</summary>

```json
{
  "command": "git diff -- src/main/java/com/taskflow/service/TaskService.java src/main/java/com/taskflow/controller/TaskController.java && git diff --no-index -- NUL src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java; if ($LASTEXITCODE -gt 1) { exit $LASTEXITCODE }; git diff --no-index -- NUL src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java; if ($LASTEXITCODE -gt 1) { exit $LASTEXITCODE }",
  "description": "Revisar implementaciÃ³n y pruebas agregadas"
}
```

</details>

<details>
<summary>193 lines</summary>

```diff
diff --git a/src/main/java/com/taskflow/controller/TaskController.java b/src/main/java/com/taskflow/controller/TaskController.java
index 02bd9b1..2ab989c 100644
--- a/src/main/java/com/taskflow/controller/TaskController.java
+++ b/src/main/java/com/taskflow/controller/TaskController.java
@@ -88,6 +88,15 @@ public class TaskController {
         return taskService.sinResponsable().stream().map(TaskMapper::aResponse).toList();
     }
 
+    /** GET /tasks/search â€” busca por fragmento de tÃ­tulo, sin distinguir mayÃºsculas. */
+    @Operation(summary = "Busca tareas por tÃ­tulo",
+            description = "Busca tareas cuyo tÃ­tulo contiene el parÃ¡metro q, sin distinguir mayÃºsculas.")
+    @GetMapping("/tasks/search")
+    public List<TaskResponse> searchTasks(@RequestParam(name = "q", required = false) String q)
+            throws TaskValidationException {
+        return taskService.buscarPorTitulo(q).stream().map(TaskMapper::aResponse).toList();
+    }
+
     /** GET /tasks/{id} â€” 200 con TaskResponse, o 404 uniforme (orElseThrow -> advice). */
     @Operation(summary = "Obtiene una tarea por id",
             description = "200 con el TaskResponse; 404 uniforme si el id no existe.")
diff --git a/src/main/java/com/taskflow/service/TaskService.java b/src/main/java/com/taskflow/service/TaskService.java
index 839fc95..bc8ba2e 100644
--- a/src/main/java/com/taskflow/service/TaskService.java
+++ b/src/main/java/com/taskflow/service/TaskService.java
@@ -138,4 +138,14 @@ public class TaskService {
                 .filter(t -> t.getPriority() == priority)
                 .toList();
     }
+
+    /** Busca tareas por fragmento de tÃ­tulo y las ordena alfabÃ©ticamente. */
+    public List<Task> buscarPorTitulo(String q) throws TaskValidationException {
+        if (q == null || q.strip().isEmpty()) {
+            throw new TaskValidationException("El parÃ¡metro 'q' es obligatorio.");
+        }
+        return repository.findByTitleContainingIgnoreCase(q.strip()).stream()
+                .sorted(TaskOrders.POR_TITULO)
+                .toList();
+    }
 }
diff --git a/src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java b/src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java
new file mode 100644
index 0000000..b0ac961
--- /dev/null
+++ b/src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java
@@ -0,0 +1,68 @@
+package com.taskflow.unit;
+
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.repository.TaskRepository;
+import com.taskflow.service.TaskService;
+import org.junit.jupiter.api.Test;
+import org.junit.jupiter.api.extension.ExtendWith;
+import org.mockito.InjectMocks;
+import org.mockito.Mock;
+import org.mockito.junit.jupiter.MockitoExtension;
+
+import java.util.List;
+
+import static org.junit.jupiter.api.Assertions.assertEquals;
+import static org.junit.jupiter.api.Assertions.assertThrows;
+import static org.mockito.Mockito.verify;
+import static org.mockito.Mockito.verifyNoInteractions;
+import static org.mockito.Mockito.when;
+
+/** Pruebas unitarias de la bÃºsqueda y ordenamiento de tareas por tÃ­tulo. */
+@ExtendWith(MockitoExtension.class)
+class BusquedaTareasServiceTest {
+
+    @Mock
+    private TaskRepository repository;
+
+    @InjectMocks
+    private TaskService service;
+
+    @Test
+    void buscarPorTitulo_resultadosNoOrdenados_devuelveOrdenAlfabetico() throws TaskValidationException {
+        Task zeta = tarea(1L, "Zeta API");
+        Task alfa = tarea(2L, "Alfa API");
+        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of(zeta, alfa));
+
+        assertEquals(List.of(alfa, zeta), service.buscarPorTitulo("api"));
+    }
+
+    @Test
+    void buscarPorTitulo_consultaConEspacios_buscaConsultaRecortada() throws TaskValidationException {
+        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of());
+
+        service.buscarPorTitulo("  api ");
+
+        verify(repository).findByTitleContainingIgnoreCase("api");
+    }
+
+    @Test
+    void buscarPorTitulo_consultaNula_lanzaExcepcionSinConsultarRepositorio() {
+        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(null));
+
+        verifyNoInteractions(repository);
+    }
+
+    @Test
+    void buscarPorTitulo_consultaEnBlanco_lanzaExcepcionSinConsultarRepositorio() {
+        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo("   "));
+
+        verifyNoInteractions(repository);
+    }
+
+    private Task tarea(Long id, String titulo) throws TaskValidationException {
+        return new Task(id, titulo, "DescripciÃ³n", TaskStatus.TODO, Priority.MED, 1L, null, null);
+    }
+}
diff --git a/src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java b/src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java
new file mode 100644
index 0000000..f55d737
--- /dev/null
+++ b/src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java
@@ -0,0 +1,73 @@
+package com.taskflow.slice;
+
+import com.taskflow.controller.TaskController;
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.security.JwtAuthenticationFilter;
+import com.taskflow.service.ProjectService;
+import com.taskflow.service.TaskService;
+import org.junit.jupiter.api.Test;
+import org.springframework.beans.factory.annotation.Autowired;
+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
+import org.springframework.test.context.bean.override.mockito.MockitoBean;
+import org.springframework.test.web.servlet.MockMvc;
+
+import java.util.List;
+
+import static org.mockito.Mockito.when;
+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
+
+/** Slice web de GET /tasks/search: la lÃ³gica de bÃºsqueda se prueba en el test unitario. */
+@WebMvcTest(TaskController.class)
+@AutoConfigureMockMvc(addFilters = false)
+class BusquedaTareasControllerTest {
+
+    @Autowired
+    private MockMvc mockMvc;
+
+    @MockitoBean
+    private TaskService taskService;
+
+    @MockitoBean
+    private ProjectService projectService;
+
+    @MockitoBean
+    private JwtAuthenticationFilter jwtAuthenticationFilter;
+
+    @Test
+    void buscarTareas_conResultados_devuelve200ConIdsYTitulosEnOrden() throws Exception {
+        when(taskService.buscarPorTitulo("api")).thenReturn(List.of(
+                tarea(9L, "Documentar la API con Swagger"),
+                tarea(5L, "Optimizar consultas de la API")));
+
+        mockMvc.perform(get("/tasks/search").param("q", "api"))
+                .andExpect(status().isOk())
+                .andExpect(jsonPath("$[0].id").value(9))
+                .andExpect(jsonPath("$[0].title").value("Documentar la API con Swagger"))
+                .andExpect(jsonPath("$[1].id").value(5))
+                .andExpect(jsonPath("$[1].title").value("Optimizar consultas de la API"));
+    }
+
+    @Test
+    void buscarTareas_sinParametro_devuelve400ConMensajeUniforme() throws Exception {
+        when(taskService.buscarPorTitulo(null))
+                .thenThrow(new TaskValidationException("El parÃ¡metro 'q' es obligatorio."));
+
+        mockMvc.perform(get("/tasks/search"))
+                .andExpect(status().isBadRequest())
+                .andExpect(jsonPath("$.message").value("El parÃ¡metro 'q' es obligatorio."));
+    }
+
+    private Task tarea(Long id, String titulo) {
+        try {
+            return new Task(id, titulo, "DescripciÃ³n", TaskStatus.TODO, Priority.MED, 1L, null, null);
+        } catch (TaskValidationException e) {
+            throw new IllegalStateException("dato de prueba invÃ¡lido", e);
+        }
+    }
+}
<shellId: 3 completed with exit code 1>

[cost: 3% used Â· $0.29 left]
```

</details>


---

<sub>1m 14s</sub>

### Copilot

ImplementÃ© `GET /tasks/search?q=`: valida y recorta `q`, busca con el mÃ©todo existente del repositorio y ordena los resultados por tÃ­tulo. **`mvn -q test` pasÃ³.**

- **Modificados:** `TaskService.java`, `TaskController.java`
- **Creados:** `BusquedaTareasServiceTest.java`, `BusquedaTareasControllerTest.java`

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
