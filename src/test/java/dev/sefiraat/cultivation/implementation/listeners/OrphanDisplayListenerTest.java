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

    @Test
    void waitsForTheParentChunkWhenADisplaySitsOnTheNextOne() {
        // Crossed crop stick on block z = 15: parent at z = 15.5 (chunk 0), flat_z_2 at z = 16.0 (chunk 1).
        assertFalse(OrphanDisplayListener.isParentAreaLoaded(8.5, 16.0, (x, z) -> z == 1));
        assertTrue(OrphanDisplayListener.isParentAreaLoaded(8.5, 16.0, (x, z) -> z == 0 || z == 1));
    }

    @Test
    void onlyNeedsItsOwnChunkAwayFromTheEdge() {
        assertTrue(OrphanDisplayListener.isParentAreaLoaded(8.5, 8.5, (x, z) -> x == 0 && z == 0));
    }

    @Test
    void checksTheNeighbourChunkAtNegativeCoordinates() {
        // Parent at x = -0.5 (chunk -1), Display at x = 0.0 (chunk 0).
        assertFalse(OrphanDisplayListener.isParentAreaLoaded(0.0, 8.5, (x, z) -> x == 0));
        assertTrue(OrphanDisplayListener.isParentAreaLoaded(0.0, 8.5, (x, z) -> x == 0 || x == -1));
    }

    @Test
    void removesExtraGroupStandingOnACultivationBlock() {
        // The registered plant points to another group: this Interaction is a stray Cultivation group.
        List<String> blockData = List.of("CULTIVATION_WHEAT", UUID.randomUUID().toString());
        assertTrue(OrphanDisplayListener.isStrayGroup(GROUP, true, true, blockData, true));
    }

    @Test
    void neverRemovesOtherAddonGroupOnCultivationBlock() {
        // Another SefiLib addon's DisplayGroup sitting on a Cultivation block has no cultivation:display-entity child.
        List<String> blockData = List.of("CULTIVATION_WHEAT", UUID.randomUUID().toString());
        assertFalse(OrphanDisplayListener.isStrayGroup(GROUP, true, true, blockData, false));
    }

    @Test
    void keepsEveryGroupTheBlockReferences() {
        // Plant with crop sticks: two groups in the same block, both registered.
        UUID cropSticks = UUID.randomUUID();
        List<String> blockData = List.of("CULTIVATION_WHEAT", GROUP.toString(), cropSticks.toString());
        assertFalse(OrphanDisplayListener.isStrayGroup(GROUP, true, true, blockData, true));
        assertFalse(OrphanDisplayListener.isStrayGroup(cropSticks, true, true, blockData, true));
    }

    @Test
    void neverTouchesGroupsOutsideCultivationBlocks() {
        // May be a DisplayGroup from another SefiLib addon.
        assertFalse(OrphanDisplayListener.isStrayGroup(GROUP, false, true, List.of(), true));
    }

    @Test
    void neverTouchesGroupsBeforeBlockStorageLoads() {
        assertFalse(OrphanDisplayListener.isStrayGroup(GROUP, true, false, List.of(), true));
    }
}
