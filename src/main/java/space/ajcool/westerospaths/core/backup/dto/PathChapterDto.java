package space.ajcool.westerospaths.core.backup.dto;

import com.google.gson.annotations.SerializedName;
import space.ajcool.westerospaths.core.data.config.shared.PositionData;

import java.util.List;

/**
 * Exported chapter definition plus its marker nodes.
 *
 * @param id          chapter identifier
 * @param name        chapter display name
 * @param index       chapter order index
 * @param warp        chapter warp destination
 * @param coordinates coordinate chapter start fallback, or null when unset
 * @param dimension   dimension for coordinate chapter start fallback, or null when unset
 * @param nodes       marker nodes belonging to this path chapter
 * @param book        id of the book the chapter belongs to, missing in backups made before books existed
 */
public record PathChapterDto(
        @SerializedName("id") String id,
        @SerializedName("name") String name,
        @SerializedName("index") int index,
        @SerializedName("warp") String warp,
        @SerializedName("coordinates") PositionData coordinates,
        @SerializedName("dimension") String dimension,
        @SerializedName("nodes") List<PathNodeDto> nodes,
        @SerializedName("book") String book
) {

}
