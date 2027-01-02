package io.github.alexf6.guiacriolla;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Lo que recibe un jugador al entrar: la guía, una sola vez, y las recetas del pack en su libro de recetas. */
final class Welcome {

    /**
     * Mods del pack. Ninguno desbloquea sus recetas por su cuenta, y sin eso el libro de recetas del juego no las
     * muestra nunca.
     */
    private static final Set<String> PACK = Set.of(GuiaCriollaMod.MOD_ID, "aerocriollo", "areatools", "armeria",
            "arriero", "camposanto", "carriel", "cerrojo", "ciudadcriolla", "comerciocriollo", "faunacriolla",
            "faunamundial", "ferreteria", "fotocriolla", "garage", "gastronomia", "guacas", "homestead",
            "juegoscriollos", "maquinaria", "metro", "mitosyfauna", "mochila", "musicacriolla", "otrosmundos",
            "pueblocriollo", "puebloyparamo", "todoenorden");

    /** Marca guardada con el jugador, también al morir: ya se le dio la guía. */
    private static final AttachmentType<Boolean> RECEIVED = AttachmentRegistry.create(GuiaCriollaMod.id("received"),
            builder -> builder.persistent(Codec.BOOL).copyOnDeath());

    private final GuiaCriollaConfig config;

    Welcome(GuiaCriollaConfig config) {
        this.config = config;
    }

    void greet(ServerPlayer player, MinecraftServer server) {
        if (this.config.giveGuideOnFirstJoin() && !player.hasAttached(RECEIVED)) {
            player.setAttached(RECEIVED, true);
            // Si no cabe en el inventario, cae a los pies del jugador
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.GUIDE), Prediction.SERVER_ONLY);
        }
        if (this.config.unlockRecipes()) {
            // Las que ya conoce se saltan, así que solo cuesta la primera vez o cuando un mod añade recetas
            List<RecipeHolder<?>> recipes = server.getRecipeManager().getRecipes().stream()
                    .<RecipeHolder<?>>map(recipe -> recipe)
                    .filter(recipe -> PACK.contains(recipe.id().identifier().getNamespace()))
                    .toList();
            player.awardRecipes(recipes);
        }
    }
}
