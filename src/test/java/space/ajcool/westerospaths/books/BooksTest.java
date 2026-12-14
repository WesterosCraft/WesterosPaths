package space.ajcool.westerospaths.books;

import org.junit.jupiter.api.Test;
import space.ajcool.westerospaths.core.data.config.server.ServerConfig;
import space.ajcool.westerospaths.core.data.config.shared.ChapterData;
import space.ajcool.westerospaths.core.data.config.shared.PathData;
import space.ajcool.westerospaths.core.data.config.shared.PositionData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the book field and the chapter filter.
 */
class BooksTest {

    /**
     * Verifies chapters made before books existed get the right one, and an explicit "no book" is kept.
     */
    @Test
    void fillsMissingBooks() {
        ServerConfig config = config();
        PathData bran = config.getPath("bran");
        ChapterData cleared = new ChapterData("acok_bran_9", "ACOK: Bran IX", 9);
        cleared.setBook("");
        bran.setChapter(cleared);

        assertTrue(Books.fillMissing(config));

        assertEquals("agot", bran.getChapter("got_bran_1").getBook());
        assertEquals("acok", bran.getChapter("acok_bran_1").getBook());
        assertEquals("", bran.getChapter("default").getBook());
        assertEquals("", cleared.getBook());
        assertEquals(5, config.getBooks().size());
        assertFalse(Books.fillMissing(config));
    }

    /**
     * Verifies the id alone is enough, including the shortened "got_" start.
     */
    @Test
    void guessesFromId() {
        assertEquals("agot", Books.guess(new ChapterData("got_jon_1", "Jon I", 1), BookData.DEFAULTS));
        assertEquals("adwd", Books.guess(new ChapterData("adwd_jon_1", "Jon I", 1), BookData.DEFAULTS));
        assertEquals("", Books.guess(new ChapterData("spawn", "Spawn", 1), BookData.DEFAULTS));
    }

    /**
     * Verifies the book and start point rules.
     */
    @Test
    void filtersPathsAndChapters() {
        ServerConfig config = config();
        Books.fillMissing(config);
        ChapterFilter filter = new ChapterFilter();
        List<PathData> paths = config.getPaths();

        assertEquals(2, filter.paths(paths, PathData::getSortedChapters).size());

        filter.setBook("agot");
        assertEquals(List.of("bran"), filter.paths(paths, PathData::getSortedChapters).stream().map(PathData::getId).toList());
        assertEquals(List.of("got_bran_1"), ids(filter.chapters(paths.getFirst().getSortedChapters())));

        filter.setBook(null);
        filter.setShow(ChapterFilter.Show.READY);
        assertEquals(List.of("acok_bran_1"), ids(filter.chapters(paths.getFirst().getSortedChapters())));

        filter.setShow(ChapterFilter.Show.NOT_READY);
        assertEquals(List.of("got_bran_1"), ids(filter.chapters(paths.getFirst().getSortedChapters())));
    }

    /**
     * Verifies search covers all paths and needs every word.
     */
    @Test
    void searchesAllPaths() {
        ServerConfig config = config();
        Books.fillMissing(config);
        ChapterFilter filter = new ChapterFilter();

        assertEquals(2, filter.search(config.getPaths(), PathData::getSortedChapters, "ACOK").size());
        assertEquals("theon", filter.search(config.getPaths(), PathData::getSortedChapters, "acok theon").getFirst().path().getId());
        assertTrue(filter.search(config.getPaths(), PathData::getSortedChapters, " ").isEmpty());

        ChapterData plain = config.getPaths().getFirst().getChapter("got_bran_1");
        plain.setName("Bran I");
        assertEquals(List.of(plain), filter.search(config.getPaths(), PathData::getSortedChapters, "agot bran").stream()
                .map(ChapterFilter.Match::chapter).toList());

        filter.setBook("agot");
        assertTrue(filter.search(config.getPaths(), PathData::getSortedChapters, "acok").isEmpty());
    }

    /**
     * Builds two paths without book fields.
     *
     * @return config as it looked before books existed
     */
    private static ServerConfig config() {
        ChapterData ready = new ChapterData("acok_bran_1", "ACOK: Bran I", 2);
        ready.setCoordinates(new PositionData(1, 2, 3));

        ServerConfig config = new ServerConfig();
        config.addPath(new PathData().setId("bran").setName("Bran Stark's Path")
                .setChapter(new ChapterData("default", "Default", 0))
                .setChapter(new ChapterData("got_bran_1", "AGOT: Bran I", 1))
                .setChapter(ready));
        config.addPath(new PathData().setId("theon").setName("Theon Greyjoy's Path")
                .setChapter(new ChapterData("acok_theon_1", "ACOK: Theon I", 1)));
        return config;
    }

    /**
     * Returns chapter ids for comparison.
     *
     * @param chapters chapters to list
     * @return ids in order
     */
    private static List<String> ids(List<ChapterData> chapters) {
        return chapters.stream().map(ChapterData::getId).toList();
    }
}
