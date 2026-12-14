package space.ajcool.westerospaths;

import lombok.extern.slf4j.Slf4j;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import space.ajcool.westerospaths.api.WesterosPathsApi;
import space.ajcool.westerospaths.api.WesterosPathsApiEntrypoint;
import space.ajcool.westerospaths.books.Books;
import space.ajcool.westerospaths.commands.WesterosPathsCommand;
import space.ajcool.westerospaths.core.Client;
import space.ajcool.westerospaths.core.PermissionHelper;
import space.ajcool.westerospaths.core.api.WesterosPathsApiImpl;
import space.ajcool.westerospaths.core.data.config.ServerConfigManager;
import space.ajcool.westerospaths.core.data.config.ServerConfigMigrator;
import space.ajcool.westerospaths.core.data.config.server.ServerConfig;
import space.ajcool.westerospaths.core.networking.PacketRegistry;
import space.ajcool.westerospaths.mc.blocks.ModBlocks;
import space.ajcool.westerospaths.mc.blocks.entities.ModBlockEntities;
import space.ajcool.westerospaths.mc.blocks.entities.PathMarkerBlockEntity;
import space.ajcool.westerospaths.mc.items.ModItemGroups;
import space.ajcool.westerospaths.mc.items.ModItems;
import space.ajcool.westerospaths.mc.particles.ModParticles;
import space.ajcool.westerospaths.mc.sounds.ModSounds;

/**
 * Main entry point for the WesterosPaths Fabric mod.
 * Initializes all mod features including blocks, items, particles, sounds, and networking.
 */
@Slf4j(topic = "westerospaths")
public class WesterosPaths implements ModInitializer {

    /**
     * The unique identifier for the WesterosPaths mod.
     */
    public static final String MOD_ID = "westerospaths";

    /**
     * The Fabric Permissions API permission string for editing paths and markers.
     */
    public static final String MOD_EDIT_PERMISSION = String.format("%s.edit", MOD_ID);

    /**
     * Manager for server-side configuration, handles loading and saving server.json.
     */
    public static ServerConfigManager CONFIG_MANAGER;

    /**
     * The current server-side path configuration, loaded from server.json.
     */
    public static ServerConfig CONFIG;

    /**
     * @return true if this code is running on the server
     */
    public static boolean amITheServer() {

        var serverEnv = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;

        if (!serverEnv) return Client.isInSinglePlayer();

        return true;
    }

    /**
     * Fabric mod initialization entry point.
     * Initializes all mod components including configs, registries, networking, and permission handlers.
     */
    @Override
    public void onInitialize() {
        ServerConfigMigrator.migrate("./config/westeros-paths/server.json");
        CONFIG_MANAGER = new ServerConfigManager("./config/westeros-paths/server.json");
        CONFIG = CONFIG_MANAGER.getConfig();

        ModBlocks.init();
        ModBlockEntities.init();
        ModItems.init();
        ModItemGroups.init();
        ModParticles.init();
        ModSounds.init();
        PacketRegistry.init();
        Books.init();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> WesterosPathsCommand.register(dispatcher));

        WesterosPathsApiImpl.initialize();

        invokeApiEntrypoints();

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) ->
        {
            var blockEntity = world.getBlockEntity(hitResult.getBlockPos());

            if ((blockEntity instanceof PathMarkerBlockEntity || player.getItemInHand(hand).is(ModBlocks.PATH_MARKER.asItem())) && !PermissionHelper.hasEditPermission(player))
                return InteractionResult.FAIL;

            return InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, world, hand) ->
        {
            var itemsStack = player.getItemInHand(hand);

            if (!canUsePathMarkerItem(player, itemsStack))
                return InteractionResultHolder.fail(itemsStack);

            return InteractionResultHolder.pass(itemsStack);
        });

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) ->
                !(blockEntity instanceof PathMarkerBlockEntity) || PermissionHelper.hasEditPermission(player));
    }

    /**
     * Queries Fabric for all mods that registered an {@code westerospaths:api} entrypoint and
     * calls {@link WesterosPathsApiEntrypoint#onApiReady(WesterosPathsApi)} on each of them.
     */
    private void invokeApiEntrypoints() {

        WesterosPathsApi api = WesterosPathsApiImpl.getInstance();

        for (EntrypointContainer<WesterosPathsApiEntrypoint> container :
                FabricLoader.getInstance().getEntrypointContainers(MOD_ID + ":api", WesterosPathsApiEntrypoint.class)) {

            String modId = container.getProvider().getMetadata().getId();
            try {

                log.info("[WesterosPaths] Invoking westerospaths:api entrypoint for mod '{}'", modId);
                container.getEntrypoint().onApiReady(api);

            } catch (Throwable throwable) {

                log.error("[WesterosPaths] Exception in westerospaths:api entrypoint of mod '{}': {}", modId, throwable.getMessage(), throwable);
            }
        }
    }

    /**
     * Checks whether a path marker item use should be allowed.
     *
     * @param player    player using the item
     * @param itemStack item stack being used
     * @return true when the interaction may continue
     */
    private static boolean canUsePathMarkerItem(Player player, ItemStack itemStack) {
        return !itemStack.is(ModBlocks.PATH_MARKER.asItem()) || PermissionHelper.hasEditPermission(player);
    }
}
