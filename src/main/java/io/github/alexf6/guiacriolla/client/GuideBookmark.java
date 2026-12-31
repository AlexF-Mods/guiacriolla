package io.github.alexf6.guiacriolla.client;

/** Dónde quedó abierto el libro, para volver ahí mientras no se cierre el juego. */
final class GuideBookmark {
    /** Id del capítulo, o vacío si estaba en el índice. */
    String chapter = "";
    /** Pliego dentro del capítulo o del índice, desde 0. */
    int spread;
}
