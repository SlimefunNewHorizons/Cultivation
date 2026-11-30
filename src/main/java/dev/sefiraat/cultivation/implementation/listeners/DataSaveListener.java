package dev.sefiraat.cultivation.implementation.listeners;

import dev.sefiraat.cultivation.Cultivation;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldSaveEvent;

import javax.annotation.Nonnull;

/**
 * Guarda los datos propios de Cultivation (exp.yml y codex.yml) en cada autoguardado del mundo.
 *
 * <p>Antes solo se guardaban al apagar el plugin, asi que un cierre brusco perdia toda la
 * experiencia y los descubrimientos desde el arranque. El BlockStorage de las plantas ya lo guarda
 * Slimefun en este mismo evento; asi ambos quedan guardados en el mismo momento que el mundo.
 */
public class DataSaveListener implements Listener {

    private boolean saveScheduled;

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldSave(@Nonnull WorldSaveEvent event) {
        if (saveScheduled) {
            return;
        }
        // WorldSaveEvent llega una vez por mundo: un solo guardado por tanda.
        saveScheduled = true;
        Bukkit.getScheduler().runTask(Cultivation.getInstance(), () -> {
            saveScheduled = false;
            Cultivation.getConfigManager().saveAllAsync();
        });
    }
}
