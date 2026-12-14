package space.ajcool.westerospaths.core.api;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import space.ajcool.westerospaths.api.WesterosPathsApi;
import space.ajcool.westerospaths.core.networking.PacketRegistry;
import space.ajcool.westerospaths.core.networking.packets.EmptyPacket;
import space.ajcool.westerospaths.paths.Paths;

/**
 * Internal implementation of the WesterosPaths public API.
 */
@Slf4j(topic = "westerospaths")
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WesterosPathsApiImpl implements WesterosPathsApi {

    /**
     * The singleton instance of the WesterosPaths API implementation.
     */
    @Getter
    private static WesterosPathsApiImpl instance;

    /**
     * Initializes the API.
     */
    public static void initialize() {

        if (instance == null)
            instance = new WesterosPathsApiImpl();
    }

    /**
     * Selects the specified path and chapter for the player, optionally teleporting them to the chapter's location.
     *
     * @param pathId               the path ID to select
     * @param chapterId            the chapter ID to select
     * @param putPathfinderInHands whether to make the player wield the pathfinder or not
     * @param teleport             whether to teleport the player to the location or not
     */
    @Override
    public void selectPathAndChapter(String pathId, String chapterId, boolean putPathfinderInHands, boolean teleport) {

        if (pathId == null) {
            log.error("[WesterosPathsApi] pathId must not be null");
            return;
        }

        if (chapterId == null) {

            log.error("[WesterosPathsApi] chapterId must not be null");
            return;
        }

        if (putPathfinderInHands) {

            PacketRegistry.WIELD_PATHFINDER_REQUEST.send(new EmptyPacket(EmptyPacket.WIELD_PATHFINDER_TYPE), response -> selectPathAndChapter(pathId, chapterId, teleport));
        } else {

            selectPathAndChapter(pathId, chapterId, teleport);
        }
    }

    /**
     * Selects the specified path and chapter for the player.
     *
     * @param pathId    the path ID to select
     * @param chapterId the chapter ID to select
     * @param teleport  whether to teleport the player to the location or not
     */
    private void selectPathAndChapter(String pathId, String chapterId, boolean teleport) {

        Paths.setSelectedPath(pathId);
        Paths.gotoChapter(chapterId, teleport);
    }
}
