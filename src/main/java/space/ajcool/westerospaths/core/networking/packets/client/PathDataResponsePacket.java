package space.ajcool.westerospaths.core.networking.packets.client;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

public record PathDataResponsePacket(UUID requestId, String json) implements CustomPayload {

    /**
     * Maximum length of the path data JSON.
     * <p>
     * {@link PacketCodecs#STRING} caps strings at 32767 characters, which the full path data
     * exceeds once a server has enough chapters, so the cap is raised here. The connection itself
     * only refuses packets above 8 MB, and everything over the server's compression threshold is
     * already deflated on the wire.
     */
    public static final int MAX_JSON_LENGTH = 1_000_000;

    public static final CustomPayload.Id<PathDataResponsePacket> ID =
            new CustomPayload.Id<>(Identifier.of("westerospaths", "path_data_response"));

    public static final PacketCodec<? super RegistryByteBuf, PathDataResponsePacket> CODEC =
            PacketCodec.tuple(
                    Uuids.PACKET_CODEC, PathDataResponsePacket::requestId,
                    PacketCodecs.string(MAX_JSON_LENGTH), PathDataResponsePacket::json,
                    PathDataResponsePacket::new
            );

    @Override
    public CustomPayload.Id<PathDataResponsePacket> getId() {
        return ID;
    }
}
