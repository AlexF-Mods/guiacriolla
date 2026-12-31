package io.github.alexf6.guiacriolla.logic;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** Deja solo lo que el jugador puede encontrar en su juego. */
public final class GuideFilter {

    private GuideFilter() {
    }

    /**
     * Capítulos y temas cuyos mods están todos instalados, en el orden del índice. Un capítulo que se queda sin temas
     * desaparece. O(n log n) en el número de capítulos.
     */
    public static List<GuideChapter> visible(Collection<GuideChapter> chapters, Predicate<String> installed) {
        return chapters.stream()
                .filter(chapter -> chapter.requires().stream().allMatch(installed))
                .map(chapter -> new GuideChapter(chapter.id(), chapter.order(), chapter.icon(), chapter.title(),
                        chapter.requires(), chapter.entries().stream()
                                .filter(entry -> entry.requires().stream().allMatch(installed))
                                .toList()))
                .filter(chapter -> !chapter.entries().isEmpty())
                .sorted(Comparator.comparingInt(GuideChapter::order).thenComparing(GuideChapter::id))
                .toList();
    }
}
