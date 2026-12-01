package dev.sefiraat.cultivation.managers;

import com.google.common.base.Preconditions;
import dev.sefiraat.cultivation.Cultivation;
import dev.sefiraat.cultivation.implementation.listeners.OrphanDisplayListener;
import org.bukkit.Bukkit;

/**
 * This class is used to run Runnables from one place
 */
public class TaskManager {

    private static TaskManager instance;

    public TaskManager() {
        Preconditions.checkArgument(instance == null, "Cannot create a new instance of the TaskManager");
        instance = this;
        Cultivation plugin = Cultivation.getInstance();
        // Los chunks cargados antes que el plugin (spawn) no lanzan EntitiesLoadEvent para nosotros:
        // se revisan en el primer tick, cuando Slimefun ya cargo su BlockStorage.
        Bukkit.getScheduler().runTask(plugin, () -> {
            int removed = OrphanDisplayListener.sweepLoadedWorlds();
            if (removed > 0) {
                plugin.getLogger().info("Displays huerfanos eliminados al arrancar: " + removed);
            }
        });
    }

    public static TaskManager getInstance() {
        return instance;
    }
}
