package io.github.alexf6.guiacriolla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.alexf6.guiacriolla.logic.GuideChapter;
import io.github.alexf6.guiacriolla.logic.GuideFilter;
import io.github.alexf6.guiacriolla.logic.GuideParser;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Revisa los capítulos y los textos que van en el jar. */
class GuideContentTest {

    private static final Path ASSETS = Path.of("src/main/resources/assets/guiacriolla");
    /** Lo que cabe en la tira de íconos de una página, más el que va junto al título. */
    private static final int MAX_ICONS = 8;

    private static List<Path> json(String folder) throws IOException {
        try (Stream<Path> files = Files.list(ASSETS.resolve(folder))) {
            return files.sorted().toList();
        }
    }

    private static List<GuideChapter> chapters() throws IOException {
        return json("guia").stream().map(path -> {
            try (Reader reader = Files.newBufferedReader(path)) {
                return GuideParser.parse(path.getFileName().toString(), reader);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }).toList();
    }

    @Test
    void lightingChapterOnlyNeedsIrisOnTheClient() throws IOException {
        GuideChapter lighting = chapters().stream()
                .filter(chapter -> chapter.id().equals("luzcriolla.json")).findFirst().orElseThrow();
        assertTrue(GuideFilter.visible(List.of(lighting), mod -> false).isEmpty());
        assertEquals(List.of(lighting), GuideFilter.visible(List.of(lighting), "iris"::equals));
    }

    @Test
    void everyLanguageHasExactlyTheTextsInUse() throws IOException {
        Set<String> used = new HashSet<>(Set.of("item.guiacriolla.guia", "guia.guiacriolla.intro", "guia.guiacriolla.index"));
        for (GuideChapter chapter : chapters()) {
            used.add(chapter.title());
            chapter.entries().forEach(entry -> assertTrue(used.add(entry.title()) && used.add(entry.text()), entry.title()));
        }
        assertEquals(5, json("lang").size());
        for (Path path : json("lang")) {
            JsonObject texts = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            assertEquals(used, texts.keySet(), path.toString());
            texts.entrySet().forEach(text -> {
                assertFalse(text.getValue().getAsString().isBlank(), text.getKey());
                // Un % suelto haría que el juego muestre el texto sin interpretar
                assertFalse(text.getValue().getAsString().replace("%%", "").contains("%"), path + " " + text.getKey());
            });
        }
    }

    @Test
    void chaptersAreOrderedAndOnlyShowItemsOfTheModsTheyRequire() throws IOException {
        Set<Integer> orders = new HashSet<>();
        for (GuideChapter chapter : chapters()) {
            assertTrue(orders.add(chapter.order()), chapter.id());
            String iconMod = chapter.icon().split(":")[0];
            assertTrue(iconMod.equals("minecraft") || chapter.requires().contains(iconMod), chapter.id());
            for (GuideChapter.Entry entry : chapter.entries()) {
                assertTrue(entry.icons().size() <= MAX_ICONS, entry.title());
                Set<String> known = new HashSet<>(Set.of("minecraft", "guiacriolla"));
                known.addAll(chapter.requires());
                known.addAll(entry.requires());
                Stream.concat(entry.icons().stream(), entry.entity().isEmpty() ? Stream.empty() : Stream.of(entry.entity()))
                        .forEach(id -> assertTrue(known.contains(id.split(":")[0]), entry.title() + ": " + id));
            }
        }
    }
}
