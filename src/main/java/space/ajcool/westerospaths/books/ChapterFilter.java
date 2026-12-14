package space.ajcool.westerospaths.books;

import space.ajcool.westerospaths.core.data.config.shared.ChapterData;
import space.ajcool.westerospaths.core.data.config.shared.PathData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Narrows paths and chapters by book, by whether a chapter has a start point, and by search text.
 * The Pathfinder and the editors use the same rules.
 */
public final class ChapterFilter {

    /**
     * Filter used by the Pathfinder menu. Kept until the game closes.
     */
    public static final ChapterFilter PLAYER = new ChapterFilter();

    /**
     * Filter shared by the marker and chapter editors. Kept until the game closes.
     */
    public static final ChapterFilter EDITOR = new ChapterFilter();

    /**
     * Id of the book to show, or an empty string for all books.
     */
    private String book = "";

    /**
     * Which chapters to show by start point.
     */
    private Show show = Show.ALL;

    /**
     * Returns the selected book.
     *
     * @return book id, or an empty string for all books
     */
    public String book() {
        return book;
    }

    /**
     * Selects a book.
     *
     * @param book book id, or null for all books
     */
    public void setBook(String book) {
        this.book = book == null ? "" : book;
    }

    /**
     * Returns the start point rule.
     *
     * @return current rule
     */
    public Show show() {
        return show;
    }

    /**
     * Sets the start point rule.
     *
     * @param show new rule
     */
    public void setShow(Show show) {
        this.show = show;
    }

    /**
     * Checks one chapter against the book and start point rules.
     *
     * @param chapter chapter to check
     * @return true when it should be listed
     */
    public boolean matches(ChapterData chapter) {
        if (!book.isEmpty() && !book.equalsIgnoreCase(chapter.getBook())) return false;

        return switch (show) {
            case ALL -> true;
            case READY -> chapter.hasStart();
            case NOT_READY -> !chapter.hasStart() && !"default".equalsIgnoreCase(chapter.getId());
        };
    }

    /**
     * Keeps the chapters that match, in their existing order.
     *
     * @param chapters chapters to filter
     * @return matching chapters
     */
    public List<ChapterData> chapters(List<ChapterData> chapters) {
        return chapters.stream().filter(this::matches).toList();
    }

    /**
     * Keeps the paths that have at least one matching chapter.
     *
     * @param paths      paths to filter
     * @param chaptersOf gives the chapters a menu shows for a path
     * @return all paths when nothing is filtered, otherwise the matching ones
     */
    public List<PathData> paths(List<PathData> paths, Function<PathData, List<ChapterData>> chaptersOf) {
        if (book.isEmpty() && show == Show.ALL) return paths;
        return paths.stream().filter(path -> chaptersOf.apply(path).stream().anyMatch(this::matches)).toList();
    }

    /**
     * Searches every path for chapters whose name, id, book id or path name contains all the typed words.
     * The book and start point rules still apply.
     *
     * @param paths      paths to search
     * @param chaptersOf gives the chapters a menu shows for a path
     * @param query      typed text
     * @return matches in list order, or nothing for an empty query
     */
    public List<Match> search(List<PathData> paths, Function<PathData, List<ChapterData>> chaptersOf, String query) {
        if (query == null || query.isBlank()) return List.of();

        String[] words = query.trim().toLowerCase(Locale.ROOT).split("\\s+");
        List<Match> matches = new ArrayList<>();
        for (PathData path : paths) {
            for (ChapterData chapter : chaptersOf.apply(path)) {
                if (!matches(chapter)) continue;

                String text = (chapter.getName() + ' ' + chapter.getId() + ' ' + chapter.getBook() + ' ' + path.getName()).toLowerCase(Locale.ROOT);
                boolean all = true;
                for (String word : words) {
                    all &= text.contains(word);
                }
                if (all) matches.add(new Match(path, chapter));
            }
        }
        return matches;
    }

    /**
     * Start point rule.
     */
    public enum Show {
        /** Every chapter. */
        ALL,
        /** Chapters with a start point, ready to walk. */
        READY,
        /** Chapters that still need a start point. */
        NOT_READY
    }

    /**
     * One search result.
     *
     * @param path    path that owns the chapter
     * @param chapter chapter that matched
     */
    public record Match(PathData path, ChapterData chapter) {
    }
}
