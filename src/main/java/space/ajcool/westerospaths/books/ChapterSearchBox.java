package space.ajcool.westerospaths.books;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import space.ajcool.westerospaths.core.Client;
import space.ajcool.westerospaths.screens.GuiTextures;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Text box that lists matching chapters from every path below it while the player types.
 */
@Environment(EnvType.CLIENT)
public class ChapterSearchBox extends EditBox {

    /**
     * Rows shown at once. More can be scrolled to.
     */
    private static final int MAX_ROWS = 8;

    /**
     * Width of the result list, which can be wider than the box.
     */
    private final int listWidth;

    /**
     * Finds chapters for the typed text.
     */
    private final Function<String, List<ChapterFilter.Match>> search;

    /**
     * Called with the chosen chapter.
     */
    private final Consumer<ChapterFilter.Match> onPick;

    /**
     * Current results.
     */
    private List<ChapterFilter.Match> matches = List.of();

    /**
     * First visible result.
     */
    private int scroll;

    /**
     * Highlighted result.
     */
    private int highlighted;

    /**
     * Creates the search box.
     *
     * @param x         left edge
     * @param y         top edge
     * @param width     box width
     * @param height    box and row height
     * @param listWidth width of the result list, lined up with the right edge of the box
     * @param search    finds chapters for the typed text
     * @param onPick    called with the chosen chapter
     */
    @SuppressWarnings("resource")
    public ChapterSearchBox(int x, int y, int width, int height, int listWidth,
                            Function<String, List<ChapterFilter.Match>> search, Consumer<ChapterFilter.Match> onPick) {
        super(Client.mc().font, x, y, width, height, Component.translatable("westerospaths.client.books.search"));
        this.listWidth = listWidth;
        this.search = search;
        this.onPick = onPick;
        this.setMaxLength(64);
        this.setHint(Component.translatable("westerospaths.client.books.search"));
        this.setResponder(this::refresh);
    }

    /**
     * Searches again after the text changed.
     *
     * @param text typed text
     */
    private void refresh(String text) {
        matches = search.apply(text);
        scroll = 0;
        highlighted = 0;
    }

    /**
     * Checks whether results are on screen.
     *
     * @return true while typing with at least one match
     */
    private boolean isListOpen() {
        return isFocused() && !matches.isEmpty();
    }

    /**
     * Returns the number of rows on screen.
     *
     * @return visible row count
     */
    private int rows() {
        return Math.min(MAX_ROWS, matches.size());
    }

    /**
     * Returns the left edge of the result list.
     *
     * @return x position
     */
    private int listLeft() {
        return getX() + getWidth() - listWidth;
    }

    /**
     * Finds the result under the mouse.
     *
     * @param mouseX mouse x
     * @param mouseY mouse y
     * @return index of the result, or -1
     */
    private int indexAt(double mouseX, double mouseY) {
        int top = getY() + getHeight();
        if (!isListOpen() || mouseX < listLeft() || mouseX >= listLeft() + listWidth
                || mouseY < top || mouseY >= top + rows() * getHeight()) {
            return -1;
        }
        return scroll + (int) ((mouseY - top) / getHeight());
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return super.isMouseOver(mouseX, mouseY) || indexAt(mouseX, mouseY) >= 0;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int index = indexAt(mouseX, mouseY);
        if (index >= 0) {
            onPick.accept(matches.get(index));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!isListOpen()) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);

        scroll = Math.max(0, Math.min(scroll - (int) Math.signum(verticalAmount), matches.size() - rows()));
        highlighted = Math.max(scroll, Math.min(highlighted, scroll + rows() - 1));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (isListOpen()) {
            if (keyCode == GLFW.GLFW_KEY_DOWN || keyCode == GLFW.GLFW_KEY_UP) {
                int step = keyCode == GLFW.GLFW_KEY_DOWN ? 1 : -1;
                highlighted = Math.max(0, Math.min(highlighted + step, matches.size() - 1));
                scroll = Math.max(highlighted - rows() + 1, Math.min(scroll, highlighted));
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                onPick.accept(matches.get(highlighted));
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                setValue("");
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    @SuppressWarnings("resource")
    public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.renderWidget(context, mouseX, mouseY, delta);
        if (!isListOpen()) return;

        Font font = Client.mc().font;
        int hovered = indexAt(mouseX, mouseY);
        PoseStack pose = context.pose();
        pose.pushPose();
        pose.translate(0, 0, 200);
        for (int row = 0; row < rows(); row++) {
            int index = scroll + row;
            int y = getY() + (row + 1) * getHeight();
            ChapterFilter.Match match = matches.get(index);
            GuiTextures.PanelState state = index == hovered ? GuiTextures.PanelState.HOVERED
                    : index == highlighted ? GuiTextures.PanelState.SELECTED : GuiTextures.PanelState.IDLE;
            GuiTextures.SliceCap cap = rows() == 1 ? GuiTextures.SliceCap.FULL
                    : row == 0 ? GuiTextures.SliceCap.TOP
                    : row == rows() - 1 ? GuiTextures.SliceCap.BOTTOM : GuiTextures.SliceCap.MIDDLE;
            GuiTextures.drawPanelSegment(context, listLeft(), y, listWidth, getHeight(), state, cap);
            context.drawString(font, Language.getInstance().getVisualOrder(font.substrByWidth(label(match), listWidth - 8)), listLeft() + 4,
                    y + (getHeight() - font.lineHeight) / 2, 0xFF000000 | match.path().getPrimaryColor().asHex());
        }
        pose.popPose();
    }

    /**
     * Builds the text of a result. Chapters without a book often share a name, so they also show their path.
     *
     * @param match result to label
     * @return row text
     */
    private static Component label(ChapterFilter.Match match) {
        return match.chapter().getBook().isEmpty()
                ? Component.literal(match.chapter().getName() + " - " + match.path().getName())
                : ChapterFilterWidgets.chapterLabel(match.chapter(), null);
    }
}
