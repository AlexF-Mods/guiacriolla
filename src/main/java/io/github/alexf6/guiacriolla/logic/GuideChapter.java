package io.github.alexf6.guiacriolla.logic;

import java.util.List;

/**
 * Un capítulo de la guía, tal como lo describe su JSON. No usa tipos de Minecraft: los textos son claves de traducción
 * y los íconos y entidades, ids en texto.
 *
 * @param id       identificador único ({@code espacio:nombre})
 * @param order    posición en el índice, de menor a mayor
 * @param icon     ítem que lo representa
 * @param title    clave de traducción del título
 * @param requires mods sin los que el capítulo no se muestra
 * @param entries  temas, en orden
 */
public record GuideChapter(String id, int order, String icon, String title, List<String> requires, List<Entry> entries) {

    /** Salto de página dentro de un texto. */
    public static final String PAGE_BREAK = "\f";

    public GuideChapter {
        requires = List.copyOf(requires);
        entries = List.copyOf(entries);
    }

    /**
     * Un tema del capítulo; empieza siempre en una página nueva.
     *
     * @param title    clave del título
     * @param text     clave del texto; {@link #PAGE_BREAK} dentro del texto pasa a la página siguiente
     * @param icons    ítems que lo ilustran; el primero va junto al título
     * @param entity   entidad que se dibuja en la página, o vacío
     * @param zoom     cuánto se agranda o achica ese dibujo; 1 lo ajusta a la caja de colisión, que a veces es menor que
     *                 el modelo
     * @param requires mods sin los que el tema no se muestra
     */
    public record Entry(String title, String text, List<String> icons, String entity, float zoom, List<String> requires) {
        public Entry {
            zoom = Float.isFinite(zoom) ? Math.clamp(zoom, 0.1F, 4.0F) : 1.0F;
            icons = List.copyOf(icons);
            requires = List.copyOf(requires);
        }
    }
}
