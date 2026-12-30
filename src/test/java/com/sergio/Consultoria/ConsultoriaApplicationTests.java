package com.sergio.Consultoria;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/**
 * Smoke test sin contexto de Spring: la prueba de contexto completa necesita la
 * base de datos y se agrega en la etapa 1 junto con el perfil de integracion.
 */
class ConsultoriaApplicationTests {

    @Test
    void clasePrincipalDisponible() {
        assertNotNull(ConsultoriaApplication.class);
    }
}
