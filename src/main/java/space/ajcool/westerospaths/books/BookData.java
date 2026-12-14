package space.ajcool.westerospaths.books;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Locale;

/**
 * A book that chapters can belong to. The list lives in server.json under "books".
 *
 * @param id   short id stored on each chapter, such as "agot"
 * @param name full title shown in the Pathfinder
 */
public record BookData(@SerializedName("id") String id, @SerializedName("name") String name) {

    /**
     * Books used when server.json has no list of its own.
     */
    public static final List<BookData> DEFAULTS = List.of(
            new BookData("agot", "A Game of Thrones"),
            new BookData("acok", "A Clash of Kings"),
            new BookData("asos", "A Storm of Swords"),
            new BookData("affc", "A Feast for Crows"),
            new BookData("adwd", "A Dance with Dragons")
    );

    /**
     * Returns the short label for narrow menus.
     *
     * @return the id in capitals, such as "AGOT"
     */
    public String shortName() {
        return id.toUpperCase(Locale.ROOT);
    }
}
