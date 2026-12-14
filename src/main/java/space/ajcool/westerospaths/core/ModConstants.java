package space.ajcool.westerospaths.core;

import net.minecraft.resources.ResourceLocation;
import space.ajcool.westerospaths.WesterosPaths;

/**
 * Shared constants and identifier helpers for WesterosPaths runtime code.
 */
public final class ModConstants {

    /**
     * Prevents construction of this utility class.
     */
    private ModConstants() {
    }

    /**
     * Creates a WesterosPaths namespaced identifier.
     *
     * @param path resource path within the WesterosPaths namespace
     * @return namespaced resource identifier
     */
    public static ResourceLocation modId(String path) {
        return ResourceLocation.tryBuild(WesterosPaths.MOD_ID, path);
    }
}
