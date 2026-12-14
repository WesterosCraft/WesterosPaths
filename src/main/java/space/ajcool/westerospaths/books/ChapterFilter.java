package space.ajcool.westerospaths.books;

import space.ajcool.westerospaths.core.data.config.shared.ChapterData;
import space.ajcool.westerospaths.core.data.config.shared.PathData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Narrows a path's chapters by book and by whether they have a start point, and searches all paths.
 * The Pathfinder and the editors use the same rules. The book always follows the selected chapter:
 * it is either "all books" or the book of that chapter.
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
        return (book.isEmpty() || book.equalsIgnoreCase(chapter.getBook())) && matchesShow(chapter);
    }

    /**
     * Checks one chapter against the start point rule only.
     *
     * @param chapter chapter to check
     * @return true when the rule allows it
     */
    private boolean matchesShow(ChapterData chapter) {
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
     * Keeps the chapters of every book that match the start point rule, in their existing order.
     *
     * @param chapters chapters to filter
     * @return matching chapters
     */
    public List<ChapterData> chaptersInAllBooks(List<ChapterData> chapters) {
        return chapters.stream().filter(this::matchesShow).toList();
    }

    /**
     * Lists the books a path can be narrowed to.
     *
     * @param chapters chapters of the path
     * @param books    known books in reading order
     * @return books with at least one matching chapter, in reading order, then any that are missing from the known ones
     */
    public List<BookData> booksIn(List<ChapterData> chapters, List<BookData> books) {
        List<ChapterData> shown = chaptersInAllBooks(chapters);
        List<BookData> found = new ArrayList<>(books.stream()
                .filter(candidate -> shown.stream().anyMatch(chapter -> candidate.id().equalsIgnoreCase(chapter.getBook())))
                .toList());
        shown.stream().map(ChapterData::getBook)
                .filter(id -> !id.isEmpty() && books.stream().noneMatch(known -> known.id().equalsIgnoreCase(id)))
                .distinct().forEach(id -> found.add(new BookData(id, id.toUpperCase(Locale.ROOT))));
        return found;
    }

    /**
     * Keeps the book in step with the selected chapter. "All books" stays as it is.
     *
     * @param chapter selected chapter, or null when there is none
     */
    public void follow(ChapterData chapter) {
        if (!book.isEmpty() && chapter != null) setBook(chapter.getBook());
    }

    /**
     * Selects a book and finds the chapter to show for it.
     *
     * @param book     book id, or null for all books
     * @param current  selected chapter, or null
     * @param chapters chapters of the path
     * @return the current chapter when it is in the book, otherwise the first chapter that is
     */
    public ChapterData pickBook(String book, ChapterData current, List<ChapterData> chapters) {
        setBook(book);
        if (current != null && (this.book.isEmpty() || this.book.equalsIgnoreCase(current.getBook()))) return current;
        return chapters(chapters).stream().findFirst().orElse(current);
    }

    /**
     * Keeps the paths that have at least one chapter the start point rule allows.
     *
     * @param paths      paths to filter
     * @param chaptersOf gives the chapters a menu shows for a path
     * @return all paths when nothing is filtered, otherwise the matching ones
     */
    public List<PathData> paths(List<PathData> paths, Function<PathData, List<ChapterData>> chaptersOf) {
        if (show == Show.ALL) return paths;
        return paths.stream().filter(path -> chaptersOf.apply(path).stream().anyMatch(this::matchesShow)).toList();
    }

    /**
     * Searches every path for chapters whose name, id, book id or path name contains all the typed words.
     * It looks in every book. The start point rule still applies.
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
                if (!matchesShow(chapter)) continue;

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
