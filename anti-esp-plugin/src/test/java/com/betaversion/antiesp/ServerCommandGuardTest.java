package com.betaversion.antiesp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerCommandGuardTest {
    @Test
    void normalizesOptionalSlashAndWhitespace() {
        assertEquals("say hello", ServerCommandGuard.normalize("  /say hello  "));
    }

    @Test
    void rejectsRecursiveAntiEspCommandsIncludingNamespacedForm() {
        assertTrue(ServerCommandGuard.isAntiEspCommand("/antiesp console say hello"));
        assertTrue(ServerCommandGuard.isAntiEspCommand("AntiEspPaper:antiesp reset player"));
        assertFalse(ServerCommandGuard.isAntiEspCommand("say hello"));
    }
}
