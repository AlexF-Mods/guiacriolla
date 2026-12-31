package io.github.alexf6.guiacriolla.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

/** Renglón del índice: ícono y nombre del capítulo. */
final class ChapterButton extends Button {

    static final int HEIGHT = 17;

    private final ItemStack icon;

    ChapterButton(int x, int y, int width, ItemStack icon, Component title, OnPress onPress) {
        super(x, y, width, HEIGHT, title, onPress, DEFAULT_NARRATION);
        this.icon = icon;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean active = this.isHoveredOrFocused();
        if (active) {
            graphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, GuideScreen.HIGHLIGHT);
        }
        graphics.fakeItem(this.icon, this.getX() + 1, this.getY());
        graphics.text(Minecraft.getInstance().font, this.getMessage(), this.getX() + 21, this.getY() + 5,
                active ? GuideScreen.TITLE_COLOR : GuideScreen.TEXT_COLOR, false);
    }

    @Override
    public void playDownSound(SoundManager sounds) {
        sounds.play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }
}
