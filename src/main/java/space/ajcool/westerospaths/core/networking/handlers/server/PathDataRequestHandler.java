package space.ajcool.westerospaths.core.networking.handlers.server;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import space.ajcool.westerospaths.WesterosPaths;
import space.ajcool.westerospaths.core.data.Json;
import space.ajcool.westerospaths.core.networking.packets.client.PathDataResponsePacket;
import space.ajcool.westerospaths.core.networking.packets.server.PathDataRequestPayload;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public class PathDataRequestHandler {

    private final Map<UUID, Consumer<String>> responseConsumers = new HashMap<>();

    public void send(Consumer<String> consumer) {
        UUID requestId = UUID.randomUUID();
        responseConsumers.put(requestId, consumer);
        ClientPlayNetworking.send(new PathDataRequestPayload(requestId));
    }

    public void receiveOnServer(PathDataRequestPayload payload, ServerPlayNetworking.Context context) {
        String json = Json.toJson(WesterosPaths.CONFIG.getPaths());

        // Sending it anyway would fail to encode with an error that says nothing about path data.
        if (json.length() > PathDataResponsePacket.MAX_JSON_LENGTH) {
            WesterosPaths.LOGGER.error("Path data is {} characters, too large to send to {} (max {})",
                    json.length(), context.player().getName().getString(), PathDataResponsePacket.MAX_JSON_LENGTH);
            return;
        }

        context.responseSender().sendPacket(new PathDataResponsePacket(payload.requestId(), json));
    }

    public void receiveOnClient(PathDataResponsePacket payload, ClientPlayNetworking.Context context) {
        Consumer<String> consumer = responseConsumers.remove(payload.requestId());
        if (consumer != null) consumer.accept(payload.json());
    }
}
