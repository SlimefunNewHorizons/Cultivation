package dev.sefiraat.cultivation.managers;

import dev.sefiraat.cultivation.Cultivation;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;

/**
 * This class is used to create and manage/save custom configuration files
 */
public class ConfigManager {

    public static final String FILE_NAME_EXP = "exp.yml";
    public static final String FILE_NAME_CODEX = "codex.yml";

    // Player exp
    private final FileConfiguration exp;
    private final FileConfiguration codex;

    private final AtomicLong saveSequence = new AtomicLong();
    private long writtenSequence;

    public ConfigManager() {
        setupDefaultConfig();
        this.exp = getConfig(FILE_NAME_EXP);
        this.codex = getConfig(FILE_NAME_CODEX);
    }

    private void setupDefaultConfig() {
        Cultivation plugin = Cultivation.getInstance();
        InputStream inputStream = plugin.getResource("config.yml");

        if (inputStream == null) {
            // Not sure how? Regardless cannot copy over new keys
            return;
        }

        File existingFile = new File(plugin.getDataFolder(), "config.yml");
        Reader reader = new InputStreamReader(inputStream);
        FileConfiguration resourceConfig = YamlConfiguration.loadConfiguration(reader);
        FileConfiguration existingConfig = YamlConfiguration.loadConfiguration(existingFile);

        for (String key : resourceConfig.getKeys(false)) {
            checkKey(existingConfig, resourceConfig, key);
        }

        try {
            existingConfig.save(existingFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @ParametersAreNonnullByDefault
    private void checkKey(FileConfiguration existingConfig, FileConfiguration resourceConfig, String key) {
        Object currentValue = existingConfig.get(key);
        Object newValue = resourceConfig.get(key);
        if (newValue instanceof ConfigurationSection section) {
            for (String sectionKey : section.getKeys(false)) {
                checkKey(existingConfig, resourceConfig, key + "." + sectionKey);
            }
        } else if (currentValue == null) {
            existingConfig.set(key, newValue);
        }
    }

    @Nonnull
    @SuppressWarnings("ResultOfMethodCallIgnored")
    private FileConfiguration getConfig(@Nonnull String fileName) {
        Cultivation plugin = Cultivation.getInstance();
        File file = new File(plugin.getDataFolder(), fileName);

        try {
            if (!file.exists()) {
                file.getParentFile().mkdirs();
                file.createNewFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    public void saveAll() {
        Cultivation.getInstance().getLogger().info("Cultivation saving data.");
        write(saveSequence.incrementAndGet(), exp.saveToString(), codex.saveToString());
    }

    /**
     * Guarda exp.yml y codex.yml sin bloquear el hilo principal: serializa aqui (los
     * FileConfiguration no son thread-safe) y escribe en un hilo asincrono.
     */
    public void saveAllAsync() {
        long sequence = saveSequence.incrementAndGet();
        String expData = exp.saveToString();
        String codexData = codex.saveToString();
        Bukkit.getScheduler().runTaskAsynchronously(
            Cultivation.getInstance(),
            () -> write(sequence, expData, codexData)
        );
    }

    private synchronized void write(long sequence, @Nonnull String expData, @Nonnull String codexData) {
        if (sequence < writtenSequence) {
            // Un guardado mas nuevo ya escribio: no pisarlo con una foto vieja.
            return;
        }
        writtenSequence = sequence;
        File folder = Cultivation.getInstance().getDataFolder();
        try {
            writeAtomically(new File(folder, FILE_NAME_EXP).toPath(), expData);
            writeAtomically(new File(folder, FILE_NAME_CODEX).toPath(), codexData);
        } catch (IOException exception) {
            Cultivation.getInstance().getLogger().log(Level.SEVERE, "No se pudieron guardar los datos de Cultivation", exception);
        }
    }

    /**
     * Escribe a un temporal sincronizado con el disco y lo mueve encima del archivo final. Un corte
     * a mitad de guardado deja el archivo anterior entero, nunca uno truncado.
     */
    static void writeAtomically(@Nonnull Path target, @Nonnull String data) throws IOException {
        Path temporary = target.resolveSibling(target.getFileName() + ".tmp");
        Files.writeString(
            temporary,
            data,
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING,
            StandardOpenOption.WRITE,
            StandardOpenOption.SYNC
        );
        try {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public FileConfiguration getExp() {
        return exp;
    }

    public FileConfiguration getCodex() {
        return codex;
    }

    public boolean isAutoUpdate() {
        return Cultivation.getInstance().getConfig().getBoolean("auto-update");
    }

    public boolean isDebugMessages() {
        return Cultivation.getInstance().getConfig().getBoolean("debug-messages");
    }

}
