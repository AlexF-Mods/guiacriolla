package io.github.alexf6.guiacriolla.client;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.alexf6.guiacriolla.GuiaCriollaMod;
import io.github.alexf6.guiacriolla.logic.GuideChapter;
import io.github.alexf6.guiacriolla.logic.PageLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * El libro abierto: un índice y, por cada capítulo, sus temas repartidos en pliegos de dos páginas. El reparto se calcula
 * al abrir un capítulo o cambiar el tamaño de la ventana, no en cada cuadro.
 */
final class GuideScreen extends Screen {

    static final int TEXT_COLOR = 0xFF3B2A1A;
    static final int TITLE_COLOR = 0xFF8C2318;
    static final int HIGHLIGHT = 0x30B07A2A;
    private static final int FAINT_COLOR = 0xFF9A8262;

    private static final Identifier TEXTURE = GuiaCriollaMod.id("textures/gui/guia.png");
    private static final int TEXTURE_SIZE = 512;
    private static final int BOOK_WIDTH = 304;
    private static final int BOOK_HEIGHT = 190;

    private static final int PAGE_WIDTH = 122;
    private static final int PAGE_HEIGHT = 150;
    private static final int PAGE_TOP = 14;
    private static final int LEFT_PAGE = 18;
    private static final int RIGHT_PAGE = 164;
    private static final int FOOTER = 166;

    private static final int LINE = 9;
    /** Alto de la separación entre párrafos. */
    private static final int GAP = 5;
    private static final int PORTRAIT_HEIGHT = 60;
    private static final int ICON_STRIP = 19;

    /** Una página ya repartida; sin tema, queda en blanco. */
    private record Side(GuideChapter.@Nullable Entry entry, List<FormattedCharSequence> title, List<ItemStack> icons,
                        @Nullable EntityPortrait portrait, List<FormattedCharSequence> lines) {
    }

    private static final Side BLANK = new Side(null, List.of(), List.of(), null, List.of());

    private final List<GuideChapter> chapters;
    private final GuideBookmark bookmark;
    /** Renglones del índice, agrupados por el pliego en el que van. */
    private final List<List<ChapterButton>> index = new ArrayList<>();
    private List<Side> sides = List.of();
    private List<FormattedCharSequence> intro = List.of();
    private @Nullable GuideChapter current;
    private @Nullable PageButton back;
    private @Nullable PageButton forward;
    private int spread;
    private int spreads = 1;

    GuideScreen(List<GuideChapter> chapters, GuideBookmark bookmark) {
        super(Component.translatable("item.guiacriolla.guia"));
        this.chapters = chapters;
        this.bookmark = bookmark;
        this.current = chapters.stream().filter(chapter -> chapter.id().equals(bookmark.chapter)).findFirst().orElse(null);
        this.spread = bookmark.spread;
    }

    private int left() {
        return (this.width - BOOK_WIDTH) / 2;
    }

    private int top() {
        return Math.max(2, (this.height - BOOK_HEIGHT - 24) / 2);
    }

    @Override
    protected void init() {
        this.index.clear();
        if (this.current == null) {
            layOutIndex();
        } else {
            layOutChapter(this.current);
        }
        this.back = this.addRenderableWidget(new PageButton(left() + LEFT_PAGE, top() + FOOTER, false, b -> turn(-1), true));
        this.forward = this.addRenderableWidget(new PageButton(left() + RIGHT_PAGE + PAGE_WIDTH - 23, top() + FOOTER, true, b -> turn(1), true));
        int buttonsTop = top() + BOOK_HEIGHT + 3;
        int center = this.width / 2;
        if (this.current == null) {
            this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                    .pos(center - 75, buttonsTop).width(150).build());
        } else {
            this.addRenderableWidget(Button.builder(Component.translatable("guia.guiacriolla.index"), b -> open(null))
                    .pos(center - 152, buttonsTop).width(150).build());
            this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                    .pos(center + 2, buttonsTop).width(150).build());
        }
        show(this.spread);
    }

    private void layOutIndex() {
        this.sides = List.of();
        this.intro = this.font.split(Component.translatable("guia.guiacriolla.intro"), PAGE_WIDTH);
        int introHeight = 24 + this.intro.size() * LINE + 6;
        List<Integer> rows = Collections.nCopies(this.chapters.size(), ChapterButton.HEIGHT);
        List<PageLayout.Range> pages = PageLayout.split(rows, GAP, PAGE_HEIGHT - introHeight, PAGE_HEIGHT);
        for (int page = 0; page < pages.size(); page++) {
            int x = left() + (page % 2 == 0 ? LEFT_PAGE : RIGHT_PAGE);
            int y = top() + PAGE_TOP + (page == 0 ? introHeight : 0);
            if (page % 2 == 0) {
                this.index.add(new ArrayList<>());
            }
            for (int i = pages.get(page).from(); i < pages.get(page).to(); i++) {
                GuideChapter chapter = this.chapters.get(i);
                this.index.getLast().add(this.addRenderableWidget(new ChapterButton(x, y, PAGE_WIDTH, stack(chapter.icon()),
                        Component.translatable(chapter.title()), b -> open(chapter))));
                y += ChapterButton.HEIGHT;
            }
        }
        this.spreads = PageLayout.spreads(pages.size());
    }

    private void layOutChapter(GuideChapter chapter) {
        List<Side> pages = new ArrayList<>();
        for (GuideChapter.Entry entry : chapter.entries()) {
            List<ItemStack> icons = entry.icons().stream().map(GuideScreen::stack).filter(stack -> !stack.isEmpty()).toList();
            List<FormattedCharSequence> title = this.font.split(Component.translatable(entry.title()), PAGE_WIDTH - (icons.isEmpty() ? 0 : 20));
            EntityPortrait portrait = entry.entity().isEmpty() ? null : new EntityPortrait(entry.entity(), entry.zoom());
            int used = headingHeight(title.size()) + (portrait == null ? 0 : PORTRAIT_HEIGHT) + (icons.size() > 1 ? ICON_STRIP : 0);
            List<List<FormattedCharSequence>> texts = paginate(Component.translatable(entry.text()).getString(), PAGE_HEIGHT - used);
            if (texts.size() == 2 && pages.size() % 2 == 1) {
                pages.add(BLANK); // un tema de dos páginas se lee entero, sin pasar la hoja
            }
            for (int i = 0; i < texts.size(); i++) {
                pages.add(i == 0 ? new Side(entry, title, icons, portrait, texts.get(i))
                        : new Side(entry, List.of(), List.of(), null, texts.get(i)));
            }
        }
        this.sides = pages;
        this.spreads = PageLayout.spreads(pages.size());
    }

    /** Líneas de cada página del texto; {@code first} es el alto libre en la primera, en píxeles. */
    private List<List<FormattedCharSequence>> paginate(String text, int first) {
        List<List<FormattedCharSequence>> pages = new ArrayList<>();
        for (String part : text.split(GuideChapter.PAGE_BREAK)) {
            List<FormattedCharSequence> lines = this.font.split(FormattedText.of(part), PAGE_WIDTH);
            for (PageLayout.Range range : PageLayout.split(heights(lines), GAP, pages.isEmpty() ? first : PAGE_HEIGHT, PAGE_HEIGHT)) {
                pages.add(lines.subList(range.from(), range.to()));
            }
        }
        return pages;
    }

    private static List<Integer> heights(List<FormattedCharSequence> lines) {
        return lines.stream().map(line -> isBlank(line) ? GAP : LINE).toList();
    }

    private static boolean isBlank(FormattedCharSequence line) {
        return line.accept((position, style, character) -> false);
    }

    private static int headingHeight(int titleLines) {
        return Math.max(18, titleLines * LINE) + 5;
    }

    /** Ítem de un id, o vacío si no existe (el mod cambió o no está). */
    private static ItemStack stack(String id) {
        Identifier key = Identifier.tryParse(id);
        return key == null ? ItemStack.EMPTY
                : BuiltInRegistries.ITEM.getOptional(key).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    /** Abre un capítulo desde el principio, o el índice con {@code null}. */
    private void open(@Nullable GuideChapter chapter) {
        this.current = chapter;
        this.spread = 0;
        this.rebuildWidgets();
    }

    private void turn(int by) {
        show(this.spread + by);
    }

    private void show(int target) {
        this.spread = Math.clamp(target, 0, this.spreads - 1);
        this.bookmark.chapter = this.current == null ? "" : this.current.id();
        this.bookmark.spread = this.spread;
        if (this.back != null && this.forward != null) {
            this.back.visible = this.spread > 0;
            this.forward.visible = this.spread < this.spreads - 1;
        }
        for (int i = 0; i < this.index.size(); i++) {
            for (ChapterButton row : this.index.get(i)) {
                row.visible = i == this.spread;
            }
        }
    }

    /** Pasa página con sonido, si hay a dónde ir. */
    private boolean flip(int by) {
        int target = this.spread + by;
        if (target < 0 || target >= this.spreads) {
            return false;
        }
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        show(target);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        switch (event.key()) {
            case InputConstants.KEY_LEFT, InputConstants.KEY_PAGEUP -> {
                flip(-1);
                return true;
            }
            case InputConstants.KEY_RIGHT, InputConstants.KEY_PAGEDOWN -> {
                flip(1);
                return true;
            }
            case InputConstants.KEY_BACKSPACE -> {
                if (this.current != null) {
                    open(null);
                }
                return true;
            }
            default -> {
                return super.keyPressed(event);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return scrollY != 0.0 && flip(scrollY > 0.0 ? -1 : 1);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left(), top(), 0.0F, 0.0F, BOOK_WIDTH, BOOK_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        if (this.current == null) {
            drawIntro(graphics);
        } else {
            for (int page = 0; page < 2; page++) {
                int side = this.spread * 2 + page;
                if (side < this.sides.size()) {
                    drawSide(graphics, this.sides.get(side), left() + (page == 0 ? LEFT_PAGE : RIGHT_PAGE), top() + PAGE_TOP, mouseX, mouseY, partialTick);
                }
            }
        }
        if (this.spreads > 1) {
            Component number = Component.translatable("book.pageIndicator", this.spread + 1, this.spreads);
            graphics.text(this.font, number, left() + RIGHT_PAGE + (PAGE_WIDTH - this.font.width(number)) / 2, top() + FOOTER + 3, FAINT_COLOR, false);
        }
    }

    private void drawIntro(GuiGraphicsExtractor graphics) {
        if (this.spread > 0) {
            return;
        }
        int x = left() + LEFT_PAGE;
        int y = top() + PAGE_TOP;
        graphics.text(this.font, this.title, x + (PAGE_WIDTH - this.font.width(this.title)) / 2, y + 4, TITLE_COLOR, false);
        graphics.horizontalLine(x, x + PAGE_WIDTH - 1, y + 17, FAINT_COLOR);
        drawLines(graphics, this.intro, x, y + 24, TEXT_COLOR);
    }

    private void drawSide(GuiGraphicsExtractor graphics, Side side, int x, int y, int mouseX, int mouseY, float partialTick) {
        if (!side.title().isEmpty()) {
            int titleX = x;
            if (!side.icons().isEmpty()) {
                drawIcon(graphics, side.icons().getFirst(), x, y, mouseX, mouseY);
                titleX += 20;
            }
            int height = headingHeight(side.title().size());
            drawLines(graphics, side.title(), titleX, y + (height - 5 - side.title().size() * LINE) / 2 + 1, TITLE_COLOR);
            graphics.horizontalLine(x, x + PAGE_WIDTH - 1, y + height - 4, FAINT_COLOR);
            y += height;
        }
        if (side.portrait() != null) {
            side.portrait().draw(graphics, x, y, PAGE_WIDTH, PORTRAIT_HEIGHT - 4, mouseX, mouseY, partialTick);
            y += PORTRAIT_HEIGHT;
        }
        if (side.icons().size() > 1) {
            for (int i = 1; i < side.icons().size(); i++) {
                drawIcon(graphics, side.icons().get(i), x + (i - 1) * 17, y, mouseX, mouseY);
            }
            y += ICON_STRIP;
        }
        drawLines(graphics, side.lines(), x, y, TEXT_COLOR);
    }

    private void drawIcon(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int mouseX, int mouseY) {
        graphics.fakeItem(stack, x, y);
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
            graphics.setTooltipForNextFrame(this.font, stack, mouseX, mouseY);
        }
    }

    private void drawLines(GuiGraphicsExtractor graphics, List<FormattedCharSequence> lines, int x, int y, int color) {
        for (FormattedCharSequence line : lines) {
            graphics.text(this.font, line, x, y, color, false);
            y += isBlank(line) ? GAP : LINE;
        }
    }

    @Override
    public Component getNarrationMessage() {
        if (this.current == null) {
            return CommonComponents.joinForNarration(super.getNarrationMessage(), Component.translatable("guia.guiacriolla.intro"));
        }
        List<Component> parts = new ArrayList<>(List.of(Component.translatable(this.current.title())));
        this.sides.stream().skip(this.spread * 2L).limit(2).map(Side::entry).filter(Objects::nonNull).distinct().forEach(entry -> {
            parts.add(Component.translatable(entry.title()));
            parts.add(Component.literal(Component.translatable(entry.text()).getString().replace(GuideChapter.PAGE_BREAK, "\n")));
        });
        return CommonComponents.joinForNarration(parts.toArray(Component[]::new));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isInGameUi() {
        return true;
    }
}
