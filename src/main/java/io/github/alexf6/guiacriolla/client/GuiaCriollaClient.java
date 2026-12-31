package io.github.alexf6.guiacriolla.client;

import io.github.alexf6.guiacriolla.GuiaCriollaMod;
import io.github.alexf6.guiacriolla.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.InteractionResult;

/** Punto de entrada del cliente: carga los capítulos y abre el libro al usar el ítem. */
public class GuiaCriollaClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        GuideLibrary library = new GuideLibrary();
        GuideBookmark bookmark = new GuideBookmark();
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(GuiaCriollaMod.id("chapters"), library);
        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (!level.isClientSide() || !player.getItemInHand(hand).is(ModItems.GUIDE)) {
                return InteractionResult.PASS;
            }
            Minecraft.getInstance().gui.setScreen(new GuideScreen(library.chapters(), bookmark));
            return InteractionResult.SUCCESS;
        });
    }
}
