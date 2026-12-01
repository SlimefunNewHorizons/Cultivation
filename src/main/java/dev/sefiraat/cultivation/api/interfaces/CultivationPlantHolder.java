package dev.sefiraat.cultivation.api.interfaces;

import dev.sefiraat.cultivation.implementation.utils.DisplayGroupGenerators;
import dev.sefiraat.sefilib.entity.display.DisplayGroup;
import me.mrCookieSlime.CSCoreLibPlugin.Configuration.Config;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.UUID;

public interface CultivationPlantHolder {

    String PLANT = "plant_display_present";
    String GROUP_PARENT = "plant_display_group";

    default boolean hasDisplayPlant(@Nonnull Block block) {
        return hasDisplayPlant(block.getLocation());
    }

    default boolean hasDisplayPlant(@Nonnull Location location) {
        String hasPlant = BlockStorage.getLocationInfo(location, PLANT);
        return Boolean.parseBoolean(hasPlant);
    }

    default boolean hasDisplayPlant(@Nonnull Config config) {
        String hasPlant = config.getString(PLANT);
        return Boolean.parseBoolean(hasPlant);
    }

    default void removePlant(@Nonnull Location location) {
        removePlantDisplayGroup(location);
        BlockStorage.addBlockInfo(location, PLANT, null);
        BlockStorage.addBlockInfo(location, GROUP_PARENT, null);
    }

    default void addDisplayPlant(@Nonnull Location location) {
        // Entities load after blocks: a parent that cannot be found yet is not lost, so do not spawn a copy.
        if (!location.getChunk().isEntitiesLoaded()) {
            return;
        }
        DisplayGroup displayGroup = DisplayGroupGenerators.generatePlant(location.clone().add(0.5, 0, 0.5));
        // Interaction entities are non-responsive by default on modern Paper.
        // Without this flag players can see the plant but cannot attack it to
        // trigger the synthetic BlockBreakEvent used for removal.
        displayGroup.getParentDisplay().setResponsive(true);
        BlockStorage.addBlockInfo(location, PLANT, "true");
        BlockStorage.addBlockInfo(location, GROUP_PARENT, displayGroup.getParentUUID().toString());
        // Con el grupo nuevo ya registrado, el anterior deja de estar referenciado y se borra.
        DisplayGroupGenerators.purgeOrphanedDisplaysAt(location);
    }

    default void addItemsToDisplay(@Nonnull Location location, @Nonnull ItemStack itemStack) {
        if (hasDisplayPlant(location)) {
            DisplayGroup group = getPlantDisplayGroup(location);
            if (group == null) {
                // The parent interaction was lost (e.g. chunk reload or cleanup), so rebuild the
                // plant display instead of leaving an untouchable ghost.
                addDisplayPlant(location);
                group = getPlantDisplayGroup(location);
            }
            if (group != null) {
                DisplayGroupGenerators.addItemsToPlant(group, itemStack);
            }
        }
    }

    default void removeItems(@Nonnull Location location) {
        if (hasDisplayPlant(location)) {
            DisplayGroup group = getPlantDisplayGroup(location);
            if (group != null) {
                DisplayGroupGenerators.removeItemsFromPlant(group);
            }
        }
    }

    @Nullable
    default UUID getPlantDisplayGroupUUID(@Nonnull Location location) {
        String uuid = BlockStorage.getLocationInfo(location, GROUP_PARENT);
        if (uuid == null) {
            return null;
        }
        try {
            return UUID.fromString(uuid);
        } catch (IllegalArgumentException exception) {
            BlockStorage.addBlockInfo(location, GROUP_PARENT, null);
            return null;
        }
    }

    @Nullable
    default DisplayGroup getPlantDisplayGroup(@Nonnull Location location) {
        UUID uuid = getPlantDisplayGroupUUID(location);
        if (uuid == null) {
            return null;
        }
        DisplayGroup displayGroup = DisplayGroup.fromUUID(uuid);
        if (displayGroup != null) {
            // Repara displays de builds antiguas al leerlos, pero solo si hace falta:
            // setResponsive reenvia metadatos de entidad a todos los jugadores cercanos.
            if (!displayGroup.getParentDisplay().isResponsive()) {
                displayGroup.getParentDisplay().setResponsive(true);
            }
        }
        return displayGroup;
    }

    default void removePlantDisplayGroup(@Nonnull Location location) {
        DisplayGroup displayGroup = getPlantDisplayGroup(location);
        if (displayGroup != null) {
            displayGroup.remove();
        }
        DisplayGroupGenerators.purgeOrphanedDisplaysAt(location);
    }
}
