package space.ajcool.westerospaths.core.networking.handlers.server;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import space.ajcool.westerospaths.core.PermissionHelper;
import space.ajcool.westerospaths.core.consumers.networking.RespondablePacketHandler;
import space.ajcool.westerospaths.core.networking.packets.EmptyPacket;
import space.ajcool.westerospaths.core.networking.packets.client.WesterosPathsPermissionCheckResponsePacket;

/**
 * Handles permission check requests from clients and responds with whether the player has edit permissions.
 * Uses {@link PermissionHelper} to determine if the player has the required permissions for editing paths.
 */
public class WesterosPathsPermissionCheckHandler extends RespondablePacketHandler<EmptyPacket, WesterosPathsPermissionCheckResponsePacket> {

    /**
     * Creates the permission check request handler.
     */
    public WesterosPathsPermissionCheckHandler() {
        super(EmptyPacket.PERMISSION_CHECK_TYPE, EmptyPacket.reader(EmptyPacket.PERMISSION_CHECK_TYPE), WesterosPathsPermissionCheckResponsePacket.TYPE, WesterosPathsPermissionCheckResponsePacket::read);
    }

    @Override
    public WesterosPathsPermissionCheckResponsePacket handle(MinecraftServer server, ServerPlayer player, ServerGamePacketListenerImpl handler, EmptyPacket packet, PacketSender sender) {

        if (player == null) return new WesterosPathsPermissionCheckResponsePacket(false);

        return new WesterosPathsPermissionCheckResponsePacket(PermissionHelper.hasEditPermission(player));
    }
}
