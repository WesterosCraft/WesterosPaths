package space.ajcool.westerospaths.books;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;
import space.ajcool.westerospaths.core.ModConstants;
import space.ajcool.westerospaths.core.consumers.networking.IPacket;

import java.util.List;

/**
 * Packet that tells a client which books the server uses.
 *
 * @param books books in reading order
 */
public record BookListPacket(List<BookData> books) implements IPacket {

    /**
     * Typed payload id.
     */
    public static final CustomPacketPayload.Type<BookListPacket> TYPE = new CustomPacketPayload.Type<>(ModConstants.modId("book_list"));

    /**
     * Reads the packet.
     *
     * @param buf buffer to read from
     * @return the decoded packet
     */
    public static BookListPacket read(FriendlyByteBuf buf) {
        return new BookListPacket(buf.readList(entry -> new BookData(entry.readUtf(), entry.readUtf())));
    }

    @Override
    public CustomPacketPayload.@NotNull Type<BookListPacket> type() {
        return TYPE;
    }

    @Override
    public FriendlyByteBuf build() {
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeCollection(books, (entry, book) -> {
            entry.writeUtf(book.id());
            entry.writeUtf(book.name());
        });
        return buf;
    }
}
