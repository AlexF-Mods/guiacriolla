package io.github.alexf6.guiacriolla.client;

import com.google.gson.JsonParseException;
import io.github.alexf6.guiacriolla.GuiaCriollaMod;
import io.github.alexf6.guiacriolla.logic.GuideChapter;
import io.github.alexf6.guiacriolla.logic.GuideFilter;
import io.github.alexf6.guiacriolla.logic.GuideParser;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.server.packs.resources.PreparableReloadListener;

/**
 * Capítulos de la guía. Se leen de {@code assets/<mod>/guia/*.json} de <b>todos</b> los mods y paquetes de recursos, así
 * que cualquiera puede añadir el suyo. Uno dañado se avisa en el log y se salta.
 */
final class GuideLibrary extends SimpleReloadListener<List<GuideChapter>> {

    private static final FileToIdConverter FILES = FileToIdConverter.json("guia");

    private List<GuideChapter> chapters = List.of();

    /** Los que se pueden mostrar con los mods instalados, en orden. */
    List<GuideChapter> chapters() {
        return this.chapters;
    }

    @Override
    protected List<GuideChapter> prepare(PreparableReloadListener.SharedState state) {
        List<GuideChapter> found = new ArrayList<>();
        FILES.listMatchingResources(state.resourceManager()).forEach((file, resource) -> {
            try (Reader reader = resource.openAsReader()) {
                found.add(GuideParser.parse(FILES.fileToId(file).toString(), reader));
            } catch (IOException | JsonParseException e) {
                GuiaCriollaMod.LOGGER.warn("Capítulo de la guía dañado: {}", file, e);
            }
        });
        return GuideFilter.visible(found, FabricLoader.getInstance()::isModLoaded);
    }

    @Override
    protected void apply(List<GuideChapter> prepared, PreparableReloadListener.SharedState state) {
        this.chapters = prepared;
    }
}
