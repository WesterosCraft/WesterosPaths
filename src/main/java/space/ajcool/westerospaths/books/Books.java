package space.ajcool.westerospaths.books;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import space.ajcool.westerospaths.WesterosPaths;
import space.ajcool.westerospaths.core.consumers.networking.IPacket;
import space.ajcool.westerospaths.core.data.config.server.ServerConfig;
import space.ajcool.westerospaths.core.data.config.shared.ChapterData;
import space.ajcool.westerospaths.core.data.config.shared.PathData;

import java.util.List;
import java.util.Locale;

/**
 * Keeps the book list and works out which book a chapter belongs to.
 */
public final class Books {

    /**
     * Books of the server this client is connected to.
     */
    private static volatile List<BookData> clientBooks = BookData.DEFAULTS;

    /**
     * Prevents construction of this utility class.
     */
    private Books() {
    }

    /**
     * Fills missing books in the server config and sends the book list to players as they join.
     */
    public static void init() {
        if (fillMissing(WesterosPaths.CONFIG)) {
            WesterosPaths.CONFIG_MANAGER.save();
        }

        PayloadTypeRegistry.playS2C().register(BookListPacket.TYPE, IPacket.codec(BookListPacket::read));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (ServerPlayNetworking.canSend(handler, BookListPacket.TYPE)) {
                sender.sendPacket(new BookListPacket(WesterosPaths.CONFIG.getBooks()));
            }
        });
    }

    /**
     * Starts listening for the server's book list.
     */
    @Environment(EnvType.CLIENT)
    public static void initClient() {
        ClientPlayNetworking.registerGlobalReceiver(BookListPacket.TYPE, (packet, context) -> clientBooks = List.copyOf(packet.books()));
    }

    /**
     * Returns the books known to this client.
     *
     * @return books in reading order
     */
    public static List<BookData> forClient() {
        return clientBooks;
    }

    /**
     * Writes the default book list if there is none, and gives a book to every chapter that has never had one.
     * Chapters saved with "no book" keep it.
     *
     * @param config server config to complete
     * @return true when something changed
     */
    public static boolean fillMissing(ServerConfig config) {
        boolean changed = config.addDefaultBooks();
        for (PathData path : config.getPaths()) {
            for (ChapterData chapter : path.getChapters()) {
                if (chapter.hasBookField()) continue;

                String book = guess(chapter, config.getBooks());
                if (!book.isEmpty()) {
                    chapter.setBook(book);
                    changed = true;
                }
            }
        }
        return changed;
    }

    /**
     * Works out a chapter's book from a name like "AGOT: Bran I" or an id like "acok_bran_1".
     * A shortened id start such as "got_" also counts.
     *
     * @param chapter chapter to look at
     * @param books   known books
     * @return the book id, or an empty string when neither matches
     */
    public static String guess(ChapterData chapter, List<BookData> books) {
        String namePrefix = prefix(chapter.getName(), ':');
        String idPrefix = prefix(chapter.getId(), '_');
        for (BookData book : books) {
            String id = book.id().toLowerCase(Locale.ROOT);
            if (id.equals(namePrefix) || id.equals(idPrefix)) return book.id();
        }
        for (BookData book : books) {
            if (idPrefix.length() >= 3 && book.id().toLowerCase(Locale.ROOT).endsWith(idPrefix)) return book.id();
        }
        return "";
    }

    /**
     * Works out the index that puts a chapter at the end of its book. Books the path does not have yet go after
     * the book before them in reading order.
     *
     * @param path      path that has or gets the chapter
     * @param chapterId id of the chapter when it already exists, or an empty string for a new one
     * @param book      book id, or an empty string for the end of the path
     * @param books     known books in reading order
     * @return index to save the chapter with
     */
    public static int indexAtEndOf(PathData path, String chapterId, String book, List<BookData> books) {
        int order = order(book, books);
        int last = path.getChapters().stream()
                .filter(chapter -> !chapter.getId().equals(chapterId))
                .filter(chapter -> order < 0 || order(chapter.getBook(), books) <= order)
                .mapToInt(ChapterData::getIndex).max().orElse(0);

        // Saving an existing chapter further back first closes the gap it leaves.
        ChapterData existing = path.getChapter(chapterId);
        return existing != null && existing.getIndex() < last ? last : last + 1;
    }

    /**
     * Returns the position of a book in the reading order.
     *
     * @param book  book id
     * @param books known books in reading order
     * @return position, or -1 when the book is empty or unknown
     */
    private static int order(String book, List<BookData> books) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).id().equalsIgnoreCase(book)) return i;
        }
        return -1;
    }

    /**
     * Returns the text before a separator.
     *
     * @param text      text to split, may be null
     * @param separator character that ends the prefix
     * @return lower-case prefix, or an empty string when there is no separator
     */
    private static String prefix(String text, char separator) {
        int end = text == null ? -1 : text.indexOf(separator);
        return end < 0 ? "" : text.substring(0, end).trim().toLowerCase(Locale.ROOT);
    }
}
