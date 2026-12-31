package io.github.alexf6.guiacriolla;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Configuración de {@code guiacriolla} ({@code config/guiacriolla.json}). Manda la del servidor.
 *
 * @param giveGuideOnFirstJoin   dar el libro a cada jugador la primera vez que entra
 * @param unlockRecipes          poner en el libro de recetas las de los mods del pack
 */
public record GuiaCriollaConfig(boolean giveGuideOnFirstJoin, boolean unlockRecipes) {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static GuiaCriollaConfig defaults() {
        return new GuiaCriollaConfig(true, true);
    }

    public static GuiaCriollaConfig load() {
        return loadOrCreate(FabricLoader.getInstance().getConfigDir().resolve("guiacriolla.json"));
    }

    /** Lee {@code path} y lo reescribe completo. Si está dañado, lo guarda como {@code .bak} y lo regenera. */
    static GuiaCriollaConfig loadOrCreate(Path path) {
        GuiaCriollaConfig config = defaults();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                Raw raw = GSON.fromJson(reader, Raw.class);
                config = raw == null ? config : raw.over(config);
            } catch (JsonParseException | java.nio.charset.CharacterCodingException e) {
                GuiaCriollaMod.LOGGER.warn("Configuración dañada en {}; se guarda como .bak y se regenera.", path, e);
                backup(path);
            } catch (IOException e) {
                GuiaCriollaMod.LOGGER.warn("No se pudo leer {}; se usan los valores por defecto.", path, e);
                return config;
            }
        }
        write(path, config);
        return config;
    }

    private static void backup(Path path) {
        try {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            GuiaCriollaMod.LOGGER.warn("No se pudo respaldar {}", path, e);
        }
    }

    private static void write(Path path, GuiaCriollaConfig config) {
        try {
            Files.createDirectories(path.toAbsolutePath().getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            GuiaCriollaMod.LOGGER.warn("No se pudo guardar {}", path, e);
        }
    }

    /** Claves tal como vienen en el JSON; {@code null} si faltan. */
    private static final class Raw {
        Boolean giveGuideOnFirstJoin;
        Boolean unlockRecipes;

        GuiaCriollaConfig over(GuiaCriollaConfig base) {
            return new GuiaCriollaConfig(
                    giveGuideOnFirstJoin != null ? giveGuideOnFirstJoin : base.giveGuideOnFirstJoin,
                    unlockRecipes != null ? unlockRecipes : base.unlockRecipes);
        }
    }
}
