package dev.sefiraat.cultivation.implementation.listeners;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrphanDisplayListenerTest {

    private static final UUID GROUP = UUID.fromString("7f1b6a52-6a7c-4c2e-9a0e-2f1d3c4b5a69");

    @Test
    void keepsGroupReferencedByItsBlock() {
        // Planta viva: el bloque guarda el UUID del grupo junto a sus otros datos.
        List<String> blockData = List.of("CULTIVATION_WHEAT", "2", GROUP.toString());
        assertFalse(OrphanDisplayListener.isOrphan(GROUP, true, true, blockData));
    }

    @Test
    void removesGroupWhenThePlantNoLongerExists() {
        // Bloque sin datos de Slimefun: la planta se rompio sin limpiar sus Displays.
        assertTrue(OrphanDisplayListener.isOrphan(GROUP, true, true, List.of()));
    }

    @Test
    void removesDuplicateGroupNotReferencedByItsBlock() {
        // La planta existe pero apunta a otro grupo: este es un duplicado de una reparacion.
        List<String> blockData = List.of("CULTIVATION_WHEAT", UUID.randomUUID().toString());
        assertTrue(OrphanDisplayListener.isOrphan(GROUP, true, true, blockData));
    }

    @Test
    void removesDisplayWhoseParentIsGone() {
        assertTrue(OrphanDisplayListener.isOrphan(GROUP, false, true, List.of()));
    }

    @Test
    void neverRemovesBlindWhenBlockStorageIsNotLoaded() {
        assertFalse(OrphanDisplayListener.isOrphan(GROUP, true, false, List.of()));
    }
}
