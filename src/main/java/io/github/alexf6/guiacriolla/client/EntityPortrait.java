package io.github.alexf6.guiacriolla.client;

import io.github.alexf6.guiacriolla.GuiaCriollaMod;
import io.github.alexf6.guiacriolla.logic.PageLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

/**
 * Dibuja una entidad dentro de una página. La entidad solo existe para el dibujo: nunca entra al mundo ni hace tick. Las
 * criaturas miran al cursor; los vehículos giran despacio. Si algo falla, se avisa una vez y el recuadro queda vacío.
 */
final class EntityPortrait {

    private static final float MAX_SCALE = 44.0F;
    /** Radianes por tick que gira un vehículo: una vuelta cada 14 segundos. */
    private static final float SPIN = (float) (Math.PI * 2.0 / 280.0);

    private static final int PORTRAIT_ID = -77;

    private @Nullable Entity entity;

    private final float zoom;

    EntityPortrait(String id, float zoom) {
        this.zoom = zoom;
        Minecraft minecraft = Minecraft.getInstance();
        Identifier key = Identifier.tryParse(id);
        if (key != null && minecraft.level != null) {
            this.entity = BuiltInRegistries.ENTITY_TYPE.getOptional(key)
                    .map(type -> type.create(minecraft.level, EntitySpawnReason.LOAD))
                    .orElse(null);
        }
        if (this.entity != null) {
            // Varios renderers la usan para desfasar animaciones y fallan sin ella; las del servidor son positivas
            this.entity.setId(PORTRAIT_ID);
        } else {
            GuiaCriollaMod.LOGGER.warn("La guía no puede mostrar la entidad {}", id);
        }
    }

    void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (this.entity == null || minecraft.player == null) {
            return;
        }
        // Con la edad del jugador las animaciones de reposo corren sin hacer tick a la entidad
        this.entity.tickCount = minecraft.player.tickCount;
        try {
            if (this.entity instanceof LivingEntity living) {
                float scale = PageLayout.fit(living.getBbWidth() * 1.5F, living.getBbHeight() * 1.2F, width, height, MAX_SCALE) * this.zoom;
                InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, x, y, x + width, y + height, Math.round(scale),
                        0.0625F, mouseX, mouseY, living);
            } else {
                drawSpinning(graphics, this.entity, x, y, width, height, this.zoom, partialTick);
            }
        } catch (RuntimeException e) {
            GuiaCriollaMod.LOGGER.warn("La guía no pudo dibujar {}", this.entity.getType(), e);
            this.entity = null;
        }
    }

    private static void drawSpinning(GuiGraphicsExtractor graphics, Entity entity, int x, int y, int width, int height, float zoom, float partialTick) {
        EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(entity, partialTick);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        float scale = PageLayout.fit(entity.getBbWidth() * 2.2F, entity.getBbHeight() * 1.3F, width, height, MAX_SCALE) * zoom;
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).rotateX(-0.35F)
                .rotateY((entity.tickCount + partialTick) * SPIN);
        graphics.entity(state, scale, new Vector3f(0.0F, entity.getBbHeight() / 2.0F, 0.0F), rotation, null,
                x, y, x + width, y + height);
    }
}
