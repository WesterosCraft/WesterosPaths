package space.ajcool.westerospaths.paths.rendering;

import net.minecraft.world.phys.Vec3;
import space.ajcool.westerospaths.core.data.WeatherTypes;

import java.util.function.Consumer;

/**
 * Remembers the weather set by the trail being followed, so it ends with the trail. Putting the Pathfinder away
 * pauses it, and taking the Pathfinder out again near the same spot brings it back.
 */
final class TrailWeather {

    /** How far the player can move with the weather paused and still get it back. */
    private static final double RESUME_RANGE = 32.0D;

    /** Shows a weather type on the client. */
    private final Consumer<WeatherTypes> show;

    /** Gives the weather back to the server. */
    private final Runnable restore;

    /** Weather set by the trail, or null for none. */
    private WeatherTypes weather;

    /** Where the player was when the weather was paused, or null while it is shown. */
    private Vec3 pausedAt;

    /**
     * Creates the memory.
     *
     * @param show    shows a weather type on the client
     * @param restore gives the weather back to the server
     */
    TrailWeather(Consumer<WeatherTypes> show, Runnable restore) {
        this.show = show;
        this.restore = restore;
    }

    /**
     * Shows the weather of a marker.
     *
     * @param type weather type
     */
    void set(WeatherTypes type) {
        weather = type;
        pausedAt = null;
        show.accept(type);
    }

    /**
     * Gives the weather back to the server, but remembers it.
     *
     * @param playerPos player position
     */
    void pause(Vec3 playerPos) {
        if (weather == null || pausedAt != null) return;
        pausedAt = playerPos;
        restore.run();
    }

    /**
     * Ends the weather when the player left the trail, and brings paused weather back on it.
     *
     * @param onTrail   whether the player is near the trail
     * @param playerPos player position
     */
    void update(boolean onTrail, Vec3 playerPos) {
        if (weather == null) return;

        if (pausedAt == null) {
            if (!onTrail) end();
        } else if (onTrail && pausedAt.distanceToSqr(playerPos) <= RESUME_RANGE * RESUME_RANGE) {
            set(weather);
        } else {
            weather = null;
            pausedAt = null;
        }
    }

    /**
     * Gives the weather back to the server and forgets it.
     */
    void end() {
        if (weather != null && pausedAt == null) restore.run();
        weather = null;
        pausedAt = null;
    }
}
