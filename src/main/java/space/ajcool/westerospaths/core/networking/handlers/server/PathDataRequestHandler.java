package space.ajcool.westerospaths.core.networking.handlers.server;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import space.ajcool.westerospaths.WesterosPaths;
import space.ajcool.westerospaths.core.consumers.networking.RespondablePacketHandler;
import space.ajcool.westerospaths.core.data.Json;
import space.ajcool.westerospaths.core.networking.packets.EmptyPacket;
import space.ajcool.westerospaths.core.networking.packets.client.PathDataResponsePacket;

/**
 * A packet sent from the client to the server to request path data.
 */
public class PathDataRequestHandler extends RespondablePacketHandler<EmptyPacket, PathDataResponsePacket> {

    /**
     * Creates the path data request handler.
     */
    public PathDataRequestHandler() {
        super(EmptyPacket.PATH_DATA_REQUEST_TYPE, EmptyPacket.reader(EmptyPacket.PATH_DATA_REQUEST_TYPE), PathDataResponsePacket.TYPE, PathDataResponsePacket::read);
    }

    @Override
    public PathDataResponsePacket handle(MinecraftServer server, ServerPlayer player, ServerGamePacketListenerImpl handler, EmptyPacket packet, PacketSender sender) {
        String json = Json.toJson(WesterosPaths.CONFIG.getPaths());
        return new PathDataResponsePacket(json);
    }
}
