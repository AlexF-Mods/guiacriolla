package io.github.alexf6.guiacriolla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GuiaCriollaConfigTest {

    @TempDir
    Path dir;

    private GuiaCriollaConfig load() {
        return GuiaCriollaConfig.loadOrCreate(dir.resolve("guiacriolla.json"));
    }

    @Test
    void createsTheFileWithDefaults() {
        assertEquals(GuiaCriollaConfig.defaults(), load());
        assertTrue(Files.exists(dir.resolve("guiacriolla.json")));
    }

    @Test
    void missingKeysTakeTheDefault() throws IOException {
        Files.writeString(dir.resolve("guiacriolla.json"), "{\"unlockRecipes\": false}");
        assertEquals(new GuiaCriollaConfig(true, false), load());
        Files.writeString(dir.resolve("guiacriolla.json"), "");
        assertEquals(GuiaCriollaConfig.defaults(), load());
    }

    @Test
    void brokenFilesAreBackedUpAndRegenerated() throws IOException {
        Path file = dir.resolve("guiacriolla.json");
        for (String broken : new String[] {"{no es json", "{\"unlockRecipes\": [1]}"}) {
            Files.writeString(file, broken);
            assertEquals(GuiaCriollaConfig.defaults(), load());
            assertEquals(broken, Files.readString(dir.resolve("guiacriolla.json.bak")));
            assertEquals(GuiaCriollaConfig.defaults(), load());
        }
        Files.write(file, new byte[] {'{', (byte) 0xFF, (byte) 0xFE, '}'});
        assertEquals(GuiaCriollaConfig.defaults(), load());
    }
}
