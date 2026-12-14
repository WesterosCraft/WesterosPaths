package space.ajcool.westerospaths.paths.rendering;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import space.ajcool.westerospaths.core.data.WeatherTypes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests when trail weather starts and ends.
 */
class TrailWeatherTest {

    /** A spot on the trail. */
    private static final Vec3 HERE = new Vec3(0, 64, 0);
    /** A spot away from the trail. */
    private static final Vec3 FAR = new Vec3(500, 64, 0);

    /** Weather changes in the order they happened. */
    private final List<String> calls = new ArrayList<>();
    /** Memory under test. */
    private final TrailWeather weather = new TrailWeather(type -> calls.add(type.name()), () -> calls.add("OFF"));

    /**
     * Verifies weather stays on the trail and ends once when the player leaves it.
     */
    @Test
    void endsWhenLeavingTrail() {
        weather.update(false, HERE);
        weather.set(WeatherTypes.RAIN);
        weather.update(true, HERE);
        weather.update(false, FAR);
        weather.update(false, FAR);
        assertEquals(List.of("RAIN", "OFF"), calls);
    }

    /**
     * Verifies putting the Pathfinder away stops the weather and taking it out again brings it back.
     */
    @Test
    void pausesAndResumes() {
        weather.set(WeatherTypes.THUNDER);
        weather.pause(HERE);
        weather.pause(HERE);
        weather.update(true, HERE);
        assertEquals(List.of("THUNDER", "OFF", "THUNDER"), calls);
    }

    /**
     * Verifies paused weather does not follow the player to another place.
     */
    @Test
    void forgetsPausedWeatherElsewhere() {
        weather.set(WeatherTypes.RAIN);
        weather.pause(HERE);
        weather.update(true, FAR);
        weather.update(true, HERE);
        assertEquals(List.of("RAIN", "OFF"), calls);
    }
}
