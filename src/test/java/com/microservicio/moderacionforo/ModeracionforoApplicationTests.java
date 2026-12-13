package com.microservicio.moderacionforo;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.microservicio.moderacionforo.controllers.ControllerModeracion;
import com.microservicio.moderacionforo.models.SancionContenido;
import com.microservicio.moderacionforo.repository.SancionContenidoRepository;
import com.microservicio.moderacionforo.services.ModeracionServiceImp;

@SpringBootTest
class ModeracionforoApplicationTests {

    @Autowired private SancionContenidoRepository repository;
    @Autowired private ModeracionServiceImp service;
    @Autowired private ControllerModeracion controller;

    @BeforeEach
    void limpiarBaseDePrueba() {
        repository.deleteAll();
    }

    @Test
    void contextLoads() {
        assertNotNull(service);
    }

    @Test
    void creaSancionNormalizandoYAsignandoValoresPorDefecto() {
        SancionContenido input = new SancionContenido();
        input.setTipoObjetivo(" comentario ");
        input.setObjetivoId(12L);
        input.setAdminId(3L);
        input.setMotivo("spam");
        input.setActiva(null);
        input.setFechaSancion(null);

        SancionContenido saved = service.crearSancion(input);

        assertEquals("COMENTARIO", saved.getTipoObjetivo());
        assertTrue(saved.getActiva());
        assertNotNull(saved.getFechaSancion());
        assertEquals(1, service.mostrarSanciones().size());
        assertEquals(saved.getId(), service.obtenerSancion(saved.getId()).getId());
    }

    @Test
    void actualizaSoloLosCamposRecibidosYNotificaCambioDeEstado() {
        SancionContenido original = repository.save(
                new SancionContenido("PUBLICACION", 22L, 5L, "motivo anterior"));
        SancionContenido input = new SancionContenido();
        input.setTipoObjetivo(" comentario ");
        input.setObjetivoId(23L);
        input.setAdminId(6L);
        input.setMotivo("motivo nuevo");
        input.setActiva(false);

        SancionContenido edited = service.editarSancion(original.getId(), input);
        assertEquals("COMENTARIO", edited.getTipoObjetivo());
        assertEquals(23L, edited.getObjetivoId());
        assertEquals(6L, edited.getAdminId());
        assertEquals("motivo nuevo", edited.getMotivo());
        assertFalse(edited.getActiva());

        SancionContenido emptyPatch = new SancionContenido();
        emptyPatch.setActiva(null);
        SancionContenido unchanged = service.editarSancion(original.getId(), emptyPatch);
        assertEquals("COMENTARIO", unchanged.getTipoObjetivo());
        assertEquals(23L, unchanged.getObjetivoId());
        assertEquals("motivo nuevo", unchanged.getMotivo());
        assertFalse(unchanged.getActiva());
    }

    @Test
    void controladoresDeleganOperacionesCrud() {
        SancionContenido created = controller.crearSancion(
                new SancionContenido("PUBLICACION", 45L, 7L, "motivo"));
        assertEquals(1, controller.mostrarSanciones().size());
        assertEquals(created.getId(), controller.mostrarSancion(created.getId()).getId());

        SancionContenido update = new SancionContenido();
        update.setMotivo("actualizado");
        assertEquals("actualizado", controller.editarSancion(created.getId(), update).getMotivo());
        controller.eliminarSancion(created.getId());
        assertTrue(controller.mostrarSanciones().isEmpty());
    }

    @Test
    void informaCuandoLaSancionNoExisteYModelosAceptanSusConstructores() {
        assertThrows(IllegalArgumentException.class, () -> service.obtenerSancion(-1L));
        assertThrows(IllegalArgumentException.class, () -> service.editarSancion(-1L, new SancionContenido()));

        SancionContenido full = new SancionContenido(
                1L, "COMENTARIO", 2L, 3L, "motivo", true, LocalDateTime.now());
        assertEquals(1L, full.getId());
        assertEquals("COMENTARIO", full.getTipoObjetivo());
        assertNotNull(new SancionContenido());
    }
}
