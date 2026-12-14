package space.ajcool.westerospaths.core.data.config.shared;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a chapter within a path, including its display metadata and optional warp destination.
 * This is a configuration object that is serialized to JSON.
 */
public class ChapterData {

    /**
     * The unique identifier for this chapter within its path.
     */
    @Setter
    @SerializedName("id")
    private String id;

    /**
     * The display name of this chapter.
     */
    @Setter
    @SerializedName("name")
    private String name;

    /**
     * The order index of this chapter relative to others in the path.
     */
    @Getter
    @Setter
    @SerializedName("index")
    private int index;

    /**
     * Optional warp destination (e.g., a home name) for the "Return to Chapter Start" feature.
     */
    @SerializedName("warp")
    private String warp;

    /**
     * Optional coordinate fallback used when no warp service destination is available.
     */
    @Getter
    @Setter
    @SerializedName("coordinates")
    private PositionData coordinates;

    /**
     * Dimension identifier that owns the coordinate fallback.
     */
    @Setter
    @SerializedName("dimension")
    private String dimension;

    /**
     * Id of the book this chapter belongs to, an empty string for none, or null when it was never set.
     */
    @Setter
    @SerializedName("book")
    private String book;

    /**
     * Constructs a ChapterData without a warp destination.
     *
     * @param id    the unique identifier for this chapter
     * @param name  the display name
     * @param index the order index
     */
    public ChapterData(String id, String name, int index) {
        this.id = id;
        this.name = name;
        this.index = index;
    }

    /**
     * Constructs a ChapterData with a warp destination.
     *
     * @param id    the unique identifier for this chapter
     * @param name  the display name
     * @param index the order index
     * @param warp  the optional warp destination
     */
    public ChapterData(String id, String name, int index, String warp) {
        this.id = id;
        this.name = name;
        this.index = index;
        this.warp = warp;
    }

    /**
     * @return The ID of this chapter
     */
    public String getId() {
        return id == null ? "" : id;
    }

    /**
     * @return The name of this chapter
     */
    public String getName() {
        return name == null ? "" : name;
    }

    /**
     * @return returns the warp point for the beginning of this chapter
     */
    public String getWarp() {
        return warp == null ? "" : warp;
    }

    /**
     * @return the dimension identifier used for coordinate chapter starts
     */
    public String getDimension() {
        return dimension == null || dimension.isBlank() ? "minecraft:overworld" : dimension;
    }

    /**
     * Returns the id of the book this chapter belongs to.
     *
     * @return book id, or an empty string for none
     */
    public String getBook() {
        return book == null ? "" : book;
    }

    /**
     * Checks whether a book, or "no book", was ever saved for this chapter.
     *
     * @return false for chapters from lists made before books existed
     */
    public boolean hasBookField() {
        return book != null;
    }

    /**
     * Checks whether players can be taken to the start of this chapter.
     *
     * @return true when it has start coordinates or a warp
     */
    public boolean hasStart() {
        return coordinates != null || (warp != null && !warp.isBlank());
    }
}
