package com.sergio.Consultoria;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Valida que los modulos respeten sus limites: un modulo solo puede depender de
 * otro a traves de su interfaz publica (paquete raiz), nunca de sus internos.
 */
class ModularityTests {

    static final ApplicationModules MODULES = ApplicationModules.of(ConsultoriaApplication.class);

    @Test
    void losModulosRespetanSusLimites() {
        MODULES.verify();
    }
}
