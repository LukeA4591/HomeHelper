package nz.ac.canterbury.seng302.homehelper.entity;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Generic pagination help class that wraps a Page object from Spring Data and provides pagination utilities for
 * rendering the page navigation.
 *
 * @param <T> The type of items in the paginated page.
 */
public class Pagination<T> {
    /**
     * The number of pages to show before and after the current page in pagination.
     */
    public static final int DEFAULT_PAGES_AROUND_CURRENT = 2;

    /**
     * The minimum number of total pages required to display jump controls in the pagination UI.
     */
    public static final int MIN_TOTAL_PAGES_FOR_JUMP_CONTROLS = 11;


    private final int currentPage;
    private final int numberOfPages;
    private final boolean nextPage;
    private final boolean previousPage;
    private final List<T> items;
    private final String baseUrl;
    private final Function<Integer, String> urlSupplier;
    private final int pagesAroundCurrent;

    /**
     * Constructs a Pagination object based on the provided Spring Data Page, the URL supplier function, and the pages
     * around current page value.
     *
     * @param page               the Page object containing pagination information and content.
     * @param baseUrl            the base URL which will have the page param appended.
     * @param pagesAroundCurrent the amount of pages to show around the current page number.
     */
    public Pagination(Page<T> page, String baseUrl, int pagesAroundCurrent) {
        this.currentPage = page.getNumber();
        this.numberOfPages = page.getTotalPages();
        this.nextPage = page.hasNext();
        this.previousPage = page.hasPrevious();
        this.items = page.getContent();
        this.baseUrl = baseUrl;
        // may need to change this depending on if we need extra params to be considered
        this.urlSupplier = pageNum -> baseUrl + "?page=" + pageNum;
        this.pagesAroundCurrent = pagesAroundCurrent;
    }

    /**
     * Constructs a Pagination object based on the provided Spring Data Page and the URL supplier function.
     *
     * @param page        the Page object containing pagination information and content.
     * @param baseUrl the base URL which will have the page param appended.
     */
    public Pagination(Page<T> page, String baseUrl) {
        //
        this(page, baseUrl, DEFAULT_PAGES_AROUND_CURRENT);
    }

    /**
     * Returns the current page number (1-based indexing).
     *
     * @return the current page number.
     */
    public int getCurrentPage() {
        return currentPage + 1;
    }

    /**
     * Returns the total number of pages.
     *
     * @return the number of pages.
     */
    public int getNumberOfPages() {
        return numberOfPages;
    }

    /**
     * Returns whether there are multiple pages.
     *
     * @return true if there are pages, false otherwise.
     */
    public boolean hasPages() {
        return numberOfPages > 0;
    }

    /**
     * Indicates whether there is a next page.
     *
     * @return true if there is a next page, false otherwise.
     */
    public boolean hasNextPage() {
        return nextPage;
    }

    /**
     * Indicates whether there is a previous page.
     *
     * @return true if there is a previous page, false otherwise.
     */
    public boolean hasPreviousPage() {
        return previousPage;
    }

    /**
     * Returns the list of items on the current page.
     *
     * @return a list of items on the current page.
     */
    public List<T> getItems() {
        return items;
    }

    /**
     * Returns the page URL of the page.
     *
     * @return the base URL.
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Indicates whether the pagination UI should show jump controls.
     *
     * @return true if jump buttons should be displayed, false otherwise.
     */
    public boolean showJumpPageButtons() {
        return numberOfPages >= MIN_TOTAL_PAGES_FOR_JUMP_CONTROLS;
    }

    /**
     * Returns the URL for the first page.
     *
     * @return a URL string pointing to the first page.
     */
    public String getFirstPageUrl() {
        return urlSupplier.apply(1);
    }

    /**
     * Returns the URL for the last page.
     *
     * @return a URL string pointing to the last page.
     */
    public String getLastPageUrl() {
        return urlSupplier.apply(numberOfPages);
    }

    /**
     * Returns the URL for the next page relative to the current page.
     *
     * @return a URL string pointing to the next page.
     */
    public String getNextPageUrl() {
        return urlSupplier.apply(getCurrentPage() + 1);
    }

    /**
     * Returns the URL for the previous page relative to the current page.
     *
     * @return a URL string pointing to the previous page.
     */
    public String getPreviousPageUrl() {
        return urlSupplier.apply(getCurrentPage() - 1);
    }

    /**
     * Returns a list of PageLink objects representing visible page numbers (1-based indexing) and their URLs.
     * Shows up to 5 pages: the current page, previous two, and next two, clamped to the valid page range.
     *
     * @return a list of PageLink objects where each contains the page number and the corresponding URL
     */
    public List<PageLink> getVisiblePageLinks() {
        int minPage = Math.max(0, currentPage - pagesAroundCurrent);
        int maxPage = Math.min(numberOfPages, currentPage + pagesAroundCurrent + 1);

        return IntStream.range(minPage, maxPage)
                .mapToObj(i -> new PageLink(i + 1, urlSupplier.apply(i + 1))) // create PageLink with 1-based index and URL
                .collect(Collectors.toList());
    }

    /**
     * A record that represents a page in a paginated list, containing the page number and the corresponding URL for
     * that page.
     *
     * @param pageNumber The 1-based index of the page.
     * @param url        The URL that corresponds to the page.
     */
    public record PageLink(int pageNumber, String url) {
    }
}
