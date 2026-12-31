package io.github.alexf6.guiacriolla.logic;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/** Lee un capítulo desde su JSON. */
public final class GuideParser {

    private GuideParser() {
    }

    /** @throws JsonParseException si no es JSON válido, falta una clave obligatoria o una tiene el tipo equivocado */
    public static GuideChapter parse(String id, Reader reader) {
        JsonObject root = object(JsonParser.parseReader(reader), "el capítulo");
        List<GuideChapter.Entry> entries = new ArrayList<>();
        for (JsonElement element : array(root, "entries")) {
            JsonObject entry = object(element, "un tema");
            entries.add(new GuideChapter.Entry(
                    string(entry, "title"),
                    string(entry, "text"),
                    strings(entry, "icons"),
                    entry.has("entity") ? string(entry, "entity") : "",
                    entry.has("zoom") ? number(entry, "zoom").floatValue() : 1.0F,
                    strings(entry, "requires")));
        }
        return new GuideChapter(id, number(root, "order").intValue(), string(root, "icon"), string(root, "title"),
                strings(root, "requires"), entries);
    }

    private static JsonObject object(JsonElement element, String what) {
        if (!element.isJsonObject()) {
            throw new JsonParseException("Se esperaba un objeto en " + what);
        }
        return element.getAsJsonObject();
    }

    private static JsonArray array(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        if (value == null || !value.isJsonArray()) {
            throw new JsonParseException("Falta la lista \"" + key + "\"");
        }
        return value.getAsJsonArray();
    }

    private static String string(JsonObject parent, String key) {
        return string(parent.get(key), key);
    }

    private static String string(JsonElement value, String key) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
            throw new JsonParseException("Falta el texto \"" + key + "\"");
        }
        return value.getAsString();
    }

    private static Number number(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new JsonParseException("Falta el número \"" + key + "\"");
        }
        return value.getAsNumber();
    }

    private static List<String> strings(JsonObject parent, String key) {
        if (!parent.has(key)) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        for (JsonElement element : array(parent, key)) {
            values.add(string(element, key));
        }
        return values;
    }
}
