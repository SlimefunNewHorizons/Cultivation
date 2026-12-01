package dev.sefiraat.cultivation.managers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ConfigManagerTest {

    @Test
    void replacesTheFileWholeAndLeavesNoTemporary(@TempDir Path folder) throws IOException {
        Path codex = folder.resolve("codex.yml");
        Files.writeString(codex, "old: true\n", StandardCharsets.UTF_8);

        ConfigManager.writeAtomically(codex, "player:\n  seed: true\n");

        assertEquals("player:\n  seed: true\n", Files.readString(codex, StandardCharsets.UTF_8));
        assertFalse(Files.exists(folder.resolve("codex.yml.tmp")));
    }

    @Test
    void createsTheFileOnFirstSave(@TempDir Path folder) throws IOException {
        Path exp = folder.resolve("exp.yml");

        ConfigManager.writeAtomically(exp, "exp: 1\n");

        assertEquals("exp: 1\n", Files.readString(exp, StandardCharsets.UTF_8));
    }
}
