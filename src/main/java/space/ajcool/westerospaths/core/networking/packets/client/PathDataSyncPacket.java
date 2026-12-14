package space.ajcool.westerospaths.core.networking.packets.client;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import space.ajcool.westerospaths.core.ModConstants;
import space.ajcool.westerospaths.core.consumers.networking.IPacket;

/**
 * Packet sent from server to client when authoritative path data changes outside a request.
 *
 * @param json the complete path configuration serialized as JSON
 */
public record PathDataSyncPacket(String json) implements IPacket {

    /**
     * Longest path list that can be sent, in characters. Minecraft's default of 32,767 is too short for
     * hundreds of chapters, and players could not join once the list passed it.
     */
    public static final int MAX_JSON_LENGTH = 1_000_000;

    /**
     * Network channel used for server-pushed path data synchronization.
     */
    public static final ResourceLocation CHANNEL = ModConstants.modId("path_data_sync");

    /**
     * Custom payload type used for typed Fabric networking.
     */
    public static final CustomPacketPayload.Type<PathDataSyncPacket> TYPE = new CustomPacketPayload.Type<>(CHANNEL);

    /**
     * Deserializes path data sync from a packet byte buffer.
     *
     * @param buf buffer containing serialized path data
     * @return decoded path data sync packet
     */
    public static PathDataSyncPacket read(FriendlyByteBuf buf) {
        return new PathDataSyncPacket(buf.readUtf(MAX_JSON_LENGTH));
    }

    /**
     * Gets the custom payload type for this packet.
     *
     * @return this packet's payload type
     */
    @Override
    public CustomPacketPayload.@NotNull Type<PathDataSyncPacket> type() {
        return TYPE;
    }

    /**
     * Builds the packet into a fresh PacketByteBuf.
     *
     * @return packet data buffer
     */
    @Override
    public FriendlyByteBuf build() {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeUtf(json, MAX_JSON_LENGTH);
        return buf;
    }
}
