package com.taskflow.unit;

import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Pruebas unitarias de la búsqueda y ordenamiento de tareas por título. */
@ExtendWith(MockitoExtension.class)
class BusquedaTareasServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    @Test
    void buscarPorTitulo_resultadosNoOrdenados_devuelveOrdenAlfabetico() throws TaskValidationException {
        Task zeta = tarea(1L, "Zeta API");
        Task alfa = tarea(2L, "Alfa API");
        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of(zeta, alfa));

        assertEquals(List.of(alfa, zeta), service.buscarPorTitulo("api"));
    }

    @Test
    void buscarPorTitulo_consultaConEspacios_buscaConsultaRecortada() throws TaskValidationException {
        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of());

        service.buscarPorTitulo("  api ");

        verify(repository).findByTitleContainingIgnoreCase("api");
    }

    @Test
    void buscarPorTitulo_consultaNula_lanzaExcepcionSinConsultarRepositorio() {
        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(null));

        verifyNoInteractions(repository);
    }

    @Test
    void buscarPorTitulo_consultaEnBlanco_lanzaExcepcionSinConsultarRepositorio() {
        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo("   "));

        verifyNoInteractions(repository);
    }

    private Task tarea(Long id, String titulo) throws TaskValidationException {
        return new Task(id, titulo, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
    }
}
