package io.github.alexf6.guiacriolla.logic;

import java.util.ArrayList;
import java.util.List;

/** Reparte renglones en páginas. */
public final class PageLayout {

    private PageLayout() {
    }

    /** Tramo de renglones que van en una página: de {@code from} (incluida) a {@code to} (excluida). */
    public record Range(int from, int to) {
    }

    /**
     * Reparte renglones en páginas según su alto, en píxeles. Un renglón más alto que la página va solo en la suya, así
     * que siempre termina. Los que son solo separación nunca abren una página. O(renglones).
     *
     * @param heights alto de cada renglón
     * @param gap     alto que identifica a una separación entre párrafos
     * @param first   alto disponible en la primera página
     * @param next    alto disponible en cada una de las demás
     * @return al menos una página, aunque no haya renglones
     */
    public static List<Range> split(List<Integer> heights, int gap, int first, int next) {
        List<Range> pages = new ArrayList<>();
        int from = 0;
        int used = 0;
        int available = first;
        for (int i = 0; i < heights.size(); i++) {
            int height = heights.get(i);
            boolean empty = from == i;
            if (used + height > available && !(empty && !pages.isEmpty())) {
                pages.add(new Range(from, i));
                from = i;
                used = 0;
                available = next;
                empty = true;
            }
            if (empty && !pages.isEmpty() && height == gap) {
                from = i + 1;
            } else {
                used += height;
            }
        }
        if (pages.isEmpty() || from < heights.size()) {
            pages.add(new Range(from, heights.size()));
        }
        return pages;
    }

    /** Pliegos (dos páginas a la vista) que ocupan {@code pages} páginas; como mínimo uno. */
    public static int spreads(int pages) {
        return Math.max(1, (pages + 1) / 2);
    }

    /**
     * Píxeles por bloque para que una entidad de {@code width} × {@code height} bloques quepa en la caja, sin pasar de
     * {@code max}.
     */
    public static float fit(float width, float height, int boxWidth, int boxHeight, float max) {
        float byWidth = boxWidth / Math.max(0.1F, width);
        float byHeight = boxHeight / Math.max(0.1F, height);
        return Math.min(max, Math.min(byWidth, byHeight));
    }
}
