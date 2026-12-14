package space.ajcool.westerospaths.books;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import space.ajcool.westerospaths.screens.widgets.DropdownWidget;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * Builds the book menu and the start point button, so the Pathfinder and both editors look and work the same.
 */
@Environment(EnvType.CLIENT)
public final class ChapterFilterWidgets {

    /**
     * Prevents construction of this utility class.
     */
    private ChapterFilterWidgets() {
    }

    /**
     * Builds the menu that filters by book.
     *
     * @param filter     filter to change
     * @param x          left edge
     * @param y          top edge
     * @param width      menu width
     * @param height     menu height
     * @param shortNames whether to show "AGOT" instead of the full title
     * @param onChange   called after the filter changed
     * @return the menu
     */
    public static DropdownWidget<BookData> bookFilter(ChapterFilter filter, int x, int y, int width, int height, boolean shortNames, Runnable onChange) {
        return bookMenu(x, y, width, height, Component.translatable("westerospaths.client.books.book"),
                Component.translatable(shortNames ? "westerospaths.client.books.all_short" : "westerospaths.client.books.all"),
                shortNames, filter.book(), book -> {
                    filter.setBook(book == null ? null : book.id());
                    onChange.run();
                });
    }

    /**
     * Builds a menu that picks one book or none.
     *
     * @param x          left edge
     * @param y          top edge
     * @param width      menu width
     * @param height     menu height
     * @param title      text above the menu
     * @param none       text for no book
     * @param shortNames whether to show "AGOT" instead of the full title
     * @param selectedId id of the selected book
     * @param onSelect   called with the chosen book, or null
     * @return the menu
     */
    public static DropdownWidget<BookData> bookMenu(int x, int y, int width, int height, Component title, Component none,
                                                    boolean shortNames, String selectedId, Consumer<BookData> onSelect) {
        return DropdownWidget.<BookData>create()
                .setPosition(x, y)
                .setSize(width, height)
                .setTitle(title)
                .setOptions(Books.forClient())
                .setOptionDisplay(book -> Component.literal(shortNames ? book.shortName() : book.name()))
                .setNullDisplay(none)
                .setAllowNull(true)
                .setSelected(byId(selectedId))
                .setOnSelect(onSelect)
                .build();
    }

    /**
     * Builds the button that switches between all chapters, ready ones, and ones without a start point.
     *
     * @param filter       filter to change
     * @param x            left edge
     * @param y            top edge
     * @param width        button width
     * @param height       button height
     * @param withNotReady whether "no start yet" can be chosen
     * @param onChange     called after the filter changed
     * @return the button
     */
    public static Button showButton(ChapterFilter filter, int x, int y, int width, int height, boolean withNotReady, Runnable onChange) {
        boolean narrow = width < 50;
        Button button = Button.builder(showLabel(filter.show(), narrow), pressed -> {
            ChapterFilter.Show next = switch (filter.show()) {
                case ALL -> ChapterFilter.Show.READY;
                case READY -> withNotReady ? ChapterFilter.Show.NOT_READY : ChapterFilter.Show.ALL;
                case NOT_READY -> ChapterFilter.Show.ALL;
            };
            filter.setShow(next);
            pressed.setMessage(showLabel(next, narrow));
            pressed.setTooltip(showTooltip(next));
            onChange.run();
        }).bounds(x, y, width, height).build();
        button.setTooltip(showTooltip(filter.show()));
        return button;
    }

    /**
     * Finds a book this client knows.
     *
     * @param id book id
     * @return the book, or null
     */
    public static BookData byId(String id) {
        return Books.forClient().stream().filter(book -> book.id().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    /**
     * Returns the button text for a rule.
     *
     * @param show   rule
     * @param narrow whether only a symbol fits
     * @return button text
     */
    private static Component showLabel(ChapterFilter.Show show, boolean narrow) {
        if (!narrow) return Component.translatable(key(show));
        return Component.literal(switch (show) {
            case ALL -> "All";
            case READY -> "✔";
            case NOT_READY -> "✘";
        });
    }

    /**
     * Returns the button tooltip for a rule.
     *
     * @param show rule
     * @return tooltip
     */
    private static Tooltip showTooltip(ChapterFilter.Show show) {
        return Tooltip.create(Component.translatable(key(show) + "_tooltip"));
    }

    /**
     * Returns the translation key for a rule.
     *
     * @param show rule
     * @return translation key
     */
    private static String key(ChapterFilter.Show show) {
        return "westerospaths.client.books.show." + show.name().toLowerCase(Locale.ROOT);
    }
}
