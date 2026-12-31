package io.github.alexf6.guiacriolla;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

/** Registro de la guía. Abrirla es cosa del cliente: el ítem no hace nada en el servidor. */
public final class ModItems {

    private static final ResourceKey<Item> GUIDE_KEY = ResourceKey.create(Registries.ITEM, GuiaCriollaMod.id("guia"));
    public static final Item GUIDE = Registry.register(BuiltInRegistries.ITEM, GUIDE_KEY,
            new Item(new Item.Properties().setId(GUIDE_KEY).stacksTo(1)));

    private ModItems() {
    }

    /** Carga la clase, y con ella el registro. Se llama una vez desde {@code onInitialize}. */
    public static void init() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(output -> output.accept(GUIDE));
    }
}
