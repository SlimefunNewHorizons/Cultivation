package dev.sefiraat.cultivation.implementation.listeners;

import dev.sefiraat.cultivation.Cultivation;
import dev.sefiraat.cultivation.implementation.utils.Keys;
import me.mrCookieSlime.CSCoreLibPlugin.Configuration.Config;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Interaction;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.persistence.PersistentDataType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Seguro de integridad de los Displays de Cultivation.
 *
 * <p>Cada grupo de Displays (planta, arbusto, crop sticks o mesa de cocina) cuelga de una
 * Interaction cuyo UUID guarda en BlockStorage el bloque que lo creo. Si ese bloque ya no lo
 * guarda, porque la planta se rompio o se perdio por una via que no limpio sus entidades, o
 * porque una reparacion dejo un grupo duplicado, sus ItemDisplay/BlockDisplay quedan huerfanos
 * y se borran junto con su Interaction.
 *
 * <p>La revision corre al cargar las entidades de cada chunk y una vez al arrancar, para los
 * chunks que ya estaban cargados antes que el plugin.
 */
public class OrphanDisplayListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntitiesLoad(@Nonnull EntitiesLoadEvent event) {
        List<Entity> entities = event.getEntities();
        // Un tick despues, con el chunk ya asentado, para no borrar entidades dentro del evento de carga.
        Bukkit.getScheduler().runTask(Cultivation.getInstance(), () -> sweep(entities));
    }

    /**
     * Revisa todos los Displays de los mundos cargados.
     *
     * @return cuantos Displays huerfanos se borraron
     */
    public static int sweepLoadedWorlds() {
        int removed = 0;
        for (World world : Bukkit.getWorlds()) {
            removed += sweep(world.getEntitiesByClass(Display.class));
        }
        return removed;
    }

    static int sweep(@Nonnull Collection<? extends Entity> entities) {
        Map<UUID, Boolean> orphanGroups = new HashMap<>();
        int removed = 0;
        for (Entity entity : entities) {
            if (!(entity instanceof Display display) || !display.isValid()) {
                continue;
            }
            String parentTag = display.getPersistentDataContainer().get(Keys.DISPLAY_ENTITY, PersistentDataType.STRING);
            if (parentTag == null) {
                // No es un Display de Cultivation.
                continue;
            }
            UUID parentUuid = parseUuid(parentTag);
            boolean orphan = parentUuid == null
                || orphanGroups.computeIfAbsent(parentUuid, uuid -> removeIfOrphanGroup(display.getWorld(), uuid));
            if (orphan) {
                display.remove();
                removed++;
            }
        }
        return removed;
    }

    /**
     * Juzga el grupo una sola vez por pasada y, si es huerfano, borra tambien su Interaction.
     */
    private static boolean removeIfOrphanGroup(@Nonnull World world, @Nonnull UUID parentUuid) {
        Entity parent = world.getEntity(parentUuid);
        boolean parentAlive = parent instanceof Interaction && parent.isValid();
        boolean storageLoaded = BlockStorage.isWorldLoaded(world);
        Collection<String> blockValues = parentAlive && storageLoaded
            ? storedValues(parent.getLocation().getBlock().getLocation())
            : List.of();
        boolean orphan = isOrphan(parentUuid, parentAlive, storageLoaded, blockValues);
        if (orphan && parentAlive) {
            parent.remove();
        }
        return orphan;
    }

    /**
     * @param parentUuid    UUID de la Interaction padre que lleva el Display en su etiqueta
     * @param parentAlive   la Interaction padre sigue en el mundo
     * @param storageLoaded el BlockStorage del mundo ya esta cargado
     * @param blockValues   valores que BlockStorage guarda para el bloque de la Interaction
     * @return {@code true} si el grupo ya no pertenece a ningun bloque y hay que borrarlo
     */
    static boolean isOrphan(@Nonnull UUID parentUuid,
                            boolean parentAlive,
                            boolean storageLoaded,
                            @Nonnull Collection<String> blockValues
    ) {
        if (!parentAlive) {
            // Los hijos se colocan dentro de la columna del bloque del padre, asi que comparten chunk:
            // si el padre no esta cargado junto a ellos, ya no existe.
            return true;
        }
        if (!storageLoaded) {
            // Sin BlockStorage (mundo sin Slimefun o aun cargando) no hay contra que comparar: nunca borrar a ciegas.
            return false;
        }
        return !blockValues.contains(parentUuid.toString());
    }

    @Nonnull
    private static Collection<String> storedValues(@Nonnull Location location) {
        Config data = BlockStorage.getLocationInfo(location);
        List<String> values = new ArrayList<>();
        if (data != null) {
            for (String key : data.getKeys()) {
                values.add(data.getString(key));
            }
        }
        return values;
    }

    @Nullable
    private static UUID parseUuid(@Nonnull String raw) {
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
