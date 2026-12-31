package io.github.alexf6.guiacriolla.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParseException;
import io.github.alexf6.guiacriolla.logic.PageLayout.Range;
import java.io.StringReader;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GuideLogicTest {

    private static GuideChapter parse(String json) {
        return GuideParser.parse("x:y", new StringReader(json));
    }

    private static GuideChapter chapter(String id, int order, List<String> requires, String... entryRequires) {
        return new GuideChapter(id, order, "a:b", id, requires, java.util.Arrays.stream(entryRequires)
                .map(mod -> new GuideChapter.Entry("t", "x", List.of(), "", 1.0F, mod.isEmpty() ? List.of() : List.of(mod))).toList());
    }

    @Test
    void readsAChapterWithItsOptionalKeys() {
        GuideChapter chapter = parse("""
                {"order": 3, "icon": "a:b", "title": "t", "requires": ["m"], "entries": [
                  {"title": "u", "text": "v"},
                  {"title": "u", "text": "v", "icons": ["c:d", "e:f"], "entity": "g:h", "zoom": 0.5, "requires": ["n"]}]}""");
        assertEquals(new GuideChapter("x:y", 3, "a:b", "t", List.of("m"), List.of(
                new GuideChapter.Entry("u", "v", List.of(), "", 1.0F, List.of()),
                new GuideChapter.Entry("u", "v", List.of("c:d", "e:f"), "g:h", 0.5F, List.of("n")))), chapter);
    }

    @Test
    void rejectsBrokenChapters() {
        for (String json : new String[] {"", "[]", "{", "{}", "{\"order\": 1, \"icon\": \"a\", \"title\": \"t\"}",
                "{\"order\": \"1\", \"icon\": \"a\", \"title\": \"t\", \"entries\": []}",
                "{\"order\": 1, \"icon\": 5, \"title\": \"t\", \"entries\": []}",
                "{\"order\": 1, \"icon\": \"a\", \"title\": \"t\", \"entries\": [5]}",
                "{\"order\": 1, \"icon\": \"a\", \"title\": \"t\", \"entries\": [{\"title\": \"u\"}]}",
                "{\"order\": 1, \"icon\": \"a\", \"title\": \"t\", \"requires\": \"m\", \"entries\": []}"}) {
            assertThrows(JsonParseException.class, () -> parse(json), json);
        }
    }

    @Test
    void zoomStaysInRange() {
        for (float[] pair : new float[][] {{0.0F, 0.1F}, {-3.0F, 0.1F}, {99.0F, 4.0F}, {Float.NaN, 1.0F}, {0.7F, 0.7F}}) {
            assertEquals(pair[1], new GuideChapter.Entry("t", "x", List.of(), "", pair[0], List.of()).zoom());
        }
    }

    @Test
    void hidesWhatNeedsAMissingMod() {
        List<GuideChapter> all = List.of(
                chapter("late", 9, List.of(), "", "gone"),
                chapter("b", 1, List.of(), ""),
                chapter("a", 1, List.of("here"), ""),
                chapter("hidden", 0, List.of("here", "gone"), ""),
                chapter("emptied", 0, List.of(), "gone"));
        List<GuideChapter> shown = GuideFilter.visible(all, Set.of("here")::contains);
        assertEquals(List.of("a", "b", "late"), shown.stream().map(GuideChapter::id).toList());
        assertEquals(1, shown.getLast().entries().size());
        assertTrue(GuideFilter.visible(List.of(), mod -> true).isEmpty());
    }

    @Test
    void splitsRowsIntoPages() {
        assertEquals(List.of(new Range(0, 0)), PageLayout.split(List.of(), 5, 50, 100));
        assertEquals(List.of(new Range(0, 5)), PageLayout.split(Collections.nCopies(5, 10), 5, 50, 100));
        assertEquals(List.of(new Range(0, 5), new Range(5, 15), new Range(15, 16)),
                PageLayout.split(Collections.nCopies(16, 10), 5, 50, 100));
    }

    @Test
    void noPageStartsWithAGap() {
        assertEquals(List.of(new Range(0, 3), new Range(4, 5)), PageLayout.split(List.of(10, 5, 10, 5, 10), 5, 25, 25));
        assertEquals(List.of(new Range(0, 2), new Range(3, 4)), PageLayout.split(List.of(10, 10, 5, 10), 5, 20, 20));
        // Una separación al final no crea una página vacía
        assertEquals(List.of(new Range(0, 2)), PageLayout.split(List.of(10, 10, 5), 5, 20, 20));
    }

    @Test
    void splittingAlwaysEnds() {
        assertEquals(List.of(new Range(0, 0), new Range(0, 1), new Range(1, 2)), PageLayout.split(List.of(10, 10), 5, -3, 0));
    }

    @Test
    void countsSpreads() {
        assertEquals(1, PageLayout.spreads(0));
        assertEquals(1, PageLayout.spreads(2));
        assertEquals(2, PageLayout.spreads(3));
    }

    @Test
    void portraitsFitTheirBox() {
        assertEquals(20.0F, PageLayout.fit(1.0F, 3.0F, 120, 60, 40.0F));
        assertEquals(30.0F, PageLayout.fit(4.0F, 1.0F, 120, 60, 40.0F));
        assertEquals(40.0F, PageLayout.fit(0.5F, 0.5F, 120, 60, 40.0F));
        assertEquals(40.0F, PageLayout.fit(0.0F, 0.0F, 120, 60, 40.0F));
    }
}
