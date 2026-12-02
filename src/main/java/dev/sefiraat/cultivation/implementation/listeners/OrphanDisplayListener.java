package dev.sefiraat.cultivation.implementation.listeners;

import dev.sefiraat.cultivation.Cultivation;
import dev.sefiraat.cultivation.implementation.utils.Keys;
import dev.sefiraat.sefilib.entity.display.DisplayGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import me.mrCookieSlime.CSCoreLibPlugin.Configuration.Config;
import me.mrCookieSlime.Slimefun.api.BlockStorage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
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
import java.util.function.BiPredicate;

/**
 * Seguro de integridad de los Displays de Cultivation.
 *
 * <p>Cada grupo de Displays (planta, arbusto, crop sticks o mesa de cocina) cuelga de una
 * Interaction cuyo UUID guarda en BlockStorage el bloque que lo creo. Si ese bloque ya no lo
 * guarda, porque la planta se rompio o se perdio por una via que no limpio sus entidades, o
 * porque una reparacion dejo un grupo duplicado, sus ItemDisplay/BlockDisplay quedan huerfanos
 * y se borran junto con su Interaction.
 *
 * <p>En un bloque de Cultivation tambien se borra cualquier Interaction de grupo que el bloque no
 * referencie, para que en cada ubicacion solo quede la planta que BlockStorage tiene registrada.
 *
 * <p>La revision corre al cargar las entidades de cada chunk, una vez al arrancar (para los chunks
 * que ya estaban cargados antes que el plugin) y en cada inspeccion periodica de una planta o
 * arbusto via {@code DisplayGroupGenerators.purgeOrphanedDisplaysAt}.
 */
public class OrphanDisplayListener implements Listener {

    /** Largest horizontal offset between a Display and its parent in DisplayGroupGenerators. */
    private static final double MAX_PARENT_OFFSET = 0.5;

    /** Clave con la que SefiLib marca la Interaction raiz de un DisplayGroup. */
    private static final NamespacedKey SEFILIB_GROUP = NamespacedKey.fromString("sefilib:child_display_list");

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntitiesLoad(@Nonnull EntitiesLoadEvent event) {
        List<Entity> entities = event.getEntities();
        // Un tick despues, con el chunk ya asentado, para no borrar entidades dentro del evento de carga.
        Bukkit.getScheduler().runTask(Cultivation.getInstance(), () -> sweep(entities));
    }

    /**
     * Revisa todos los Displays e Interactions de los mundos cargados.
     *
     * @return cuantas entidades sobrantes se borraron
     */
    public static int sweepLoadedWorlds() {
        int removed = 0;
        for (World world : Bukkit.getWorlds()) {
            removed += sweep(world.getEntitiesByClasses(Display.class, Interaction.class));
        }
        return removed;
    }

    /**
     * @return cuantas entidades sobrantes se borraron
     */
    public static int sweep(@Nonnull Collection<? extends Entity> entities) {
        Map<UUID, Boolean> orphanGroups = new HashMap<>();
        int removed = 0;
        for (Entity entity : entities) {
            if (entity instanceof Interaction interaction) {
                if (interaction.isValid() && removeIfStrayGroup(interaction)) {
                    removed++;
                }
                continue;
            }
            if (!(entity instanceof Display display) || !display.isValid()) {
                continue;
            }
            String parentTag = display.getPersistentDataContainer().get(Keys.DISPLAY_ENTITY, PersistentDataType.STRING);
            if (parentTag == null) {
                // No es un Display de Cultivation.
                continue;
            }
            UUID parentUuid = parseUuid(parentTag);
            World world = display.getWorld();
            Location at = display.getLocation();
            if (parentUuid != null
                && world.getEntity(parentUuid) == null
                && !isParentAreaLoaded(at.getX(), at.getZ(),
                    (x, z) -> world.isChunkLoaded(x, z) && world.getChunkAt(x, z).isEntitiesLoaded())
            ) {
                // A missing parent proves nothing while a chunk that may hold it has no entities loaded.
                continue;
            }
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
     * Checks every chunk that may hold the parent of a Display. The parent sits at the block centre and some
     * Displays are placed up to {@link #MAX_PARENT_OFFSET} away from it, which can cross into the next chunk.
     *
     * @param x              Display X coordinate
     * @param z              Display Z coordinate
     * @param entitiesLoaded whether the chunk at the given chunk coordinates has its entities loaded
     * @return {@code true} if all of those chunks have their entities loaded
     */
    static boolean isParentAreaLoaded(double x, double z, @Nonnull BiPredicate<Integer, Integer> entitiesLoaded) {
        for (double offsetX : new double[] {-MAX_PARENT_OFFSET, MAX_PARENT_OFFSET}) {
            for (double offsetZ : new double[] {-MAX_PARENT_OFFSET, MAX_PARENT_OFFSET}) {
                int chunkX = (int) Math.floor(x + offsetX) >> 4;
                int chunkZ = (int) Math.floor(z + offsetZ) >> 4;
                if (!entitiesLoaded.test(chunkX, chunkZ)) {
                    return false;
                }
            }
        }
        return true;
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
            // The sweep only gets here once every chunk that could hold the parent is loaded: it no longer exists.
            return true;
        }
        if (!storageLoaded) {
            // Sin BlockStorage (mundo sin Slimefun o aun cargando) no hay contra que comparar: nunca borrar a ciegas.
            return false;
        }
        return !blockValues.contains(parentUuid.toString());
    }

    /**
     * Borra una Interaction de DisplayGroup que esta en un bloque de Cultivation pero que ese bloque
     * no referencia: un duplicado o los restos de otra planta en la misma ubicacion. Sus Displays
     * caen despues como huerfanos.
     */
    private static boolean removeIfStrayGroup(@Nonnull Interaction interaction) {
        if (!interaction.getPersistentDataContainer().has(SEFILIB_GROUP)) {
            // Not a SefiLib DisplayGroup root: may belong to another plugin.
            return false;
        }
        World world = interaction.getWorld();
        boolean storageLoaded = BlockStorage.isWorldLoaded(world);
        Location block = interaction.getLocation().getBlock().getLocation();
        SlimefunItem item = storageLoaded ? BlockStorage.check(block) : null;
        boolean cultivationBlock = item != null && item.getAddon() instanceof Cultivation;
        if (!cultivationBlock) {
            return false;
        }
        Collection<String> blockValues = storedValues(block);
        if (!isOrphan(interaction.getUniqueId(), true, storageLoaded, blockValues)) {
            return false;
        }
        boolean hasCultivationChild = hasCultivationChild(interaction);
        if (!isStrayGroup(interaction.getUniqueId(), cultivationBlock, storageLoaded, blockValues, hasCultivationChild)) {
            return false;
        }
        interaction.remove();
        return true;
    }

    /**
     * Checks whether the SefiLib group owns at least one loaded Display tagged with
     * {@link Keys#DISPLAY_ENTITY}, so stray-group cleanup never deletes another addon's group.
     */
    private static boolean hasCultivationChild(@Nonnull Interaction interaction) {
        final DisplayGroup group;
        try {
            group = DisplayGroup.fromInteraction(interaction);
        } catch (IllegalArgumentException | IllegalStateException ignored) {
            return false;
        }
        if (group == null) {
            return false;
        }
        for (Display display : group.getDisplays().values()) {
            if (display.getPersistentDataContainer().has(Keys.DISPLAY_ENTITY, PersistentDataType.STRING)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param groupUuid           UUID of the root Interaction of the group
     * @param cultivationBlock    whether the Interaction's block is a Cultivation block in BlockStorage
     * @param storageLoaded       whether BlockStorage for the world is loaded
     * @param blockValues         values stored in BlockStorage for that block
     * @param hasCultivationChild whether the group has at least one Display tagged {@code cultivation:display-entity}
     * @return {@code true} if the group is a stray Cultivation group on that block and should be removed
     */
    static boolean isStrayGroup(@Nonnull UUID groupUuid,
                                boolean cultivationBlock,
                                boolean storageLoaded,
                                @Nonnull Collection<String> blockValues,
                                boolean hasCultivationChild
    ) {
        // Outside a Cultivation block, or without a Cultivation-tagged Display child,
        // the Interaction may belong to another SefiLib addon: never touch it.
        return cultivationBlock && hasCultivationChild && isOrphan(groupUuid, true, storageLoaded, blockValues);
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
