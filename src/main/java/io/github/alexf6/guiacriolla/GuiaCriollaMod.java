package io.github.alexf6.guiacriolla;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Punto de entrada: el libro que explica los mods del pack. */
public class GuiaCriollaMod implements ModInitializer {

    public static final String MOD_ID = "guiacriolla";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        GuiaCriollaConfig config = GuiaCriollaConfig.load();
        ModItems.init();
        Welcome welcome = new Welcome(config);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> welcome.greet(handler.getPlayer(), server));
        LOGGER.info("Guía Criolla inicializado correctamente.");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
