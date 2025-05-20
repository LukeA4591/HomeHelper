package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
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

    /**
     * Default number of items to display per page.
     */
    public static final int DEFAULT_PAGE_SIZE = 3;


    private final int currentPage;
    private final int numberOfPages;
    private final boolean nextPage;
    private final boolean previousPage;
    private final List<T> items;
    private final String baseUrl;
    private final Function<Integer, String> urlSupplier;
    private final int pagesAroundCurrent;

    private final long totalItems;

    /**
     * Constructs a Pagination object based on the provided Spring Data Page, the URL supplier function, and the pages
     * around current page value.
     *
     * @param page               the Page object containing pagination information and content.
     * @param baseUrl            the base URL which will have the page param appended.
     * @param pagesAroundCurrent the amount of pages to show around the current page number.
     */
    public Pagination(Page<T> page, String baseUrl, int pagesAroundCurrent) {
        this(page, baseUrl, pagesAroundCurrent, DEFAULT_PAGE_SIZE);
    }

    public Pagination(Page<T> page, String baseUrl, int pagesAroundCurrent, int pageSize) {
        this.currentPage = page.getNumber();
        this.numberOfPages = page.getTotalPages();
        this.nextPage = page.hasNext();
        this.previousPage = page.hasPrevious();
        this.items = page.getContent();
        this.baseUrl = baseUrl;
        this.totalItems = page.getTotalElements();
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
        // when there are 0 pages, act as if there is 1
        return Math.max(1, numberOfPages);
    }

    /**
     * Returns whether there are multiple pages.
     *
     * @return true if there are pages, false otherwise.
     */
    public boolean hasPages() {
        return numberOfPages > 1;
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
        return ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("page", numberOfPages)
                .toUriString();
    }

    /**
     * Returns the URL for the next page relative to the current page.
     *
     * @return a URL string pointing to the next page.
     */
    public String getNextPageUrl() {
        return ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("page", getCurrentPage() + 1)
                .toUriString();
    }

    /**
     * Returns the URL for the previous page relative to the current page.
     *
     * @return a URL string pointing to the previous page.
     */
    public String getPreviousPageUrl() {
        return ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("page", getCurrentPage() - 1)
                .toUriString();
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
                .mapToObj(i -> new PageLink(i + 1, ServletUriComponentsBuilder.fromCurrentRequest()
                        .replaceQueryParam("page", i + 1)
                        .toUriString())) // create PageLink with 1-based index and URL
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

    /**
     * Handles all common pagination logic including page validation, redirects, and model population. This method
     * processes "go to page" requests with validation, handles page index conversion, validates page boundaries, and
     * adds pagination information to the model.
     *
     * @param <T>                The type of items in the paginated page
     * @param page               The current page number (1-based)
     * @param gotoPage           The requested page number as String (can be null)
     * @param baseUrl            The base URL for pagination links (without query parameters)
     * @param pageSupplier       Function that provides the Page given a Pageable
     * @param model              The Spring Model to add pagination attributes
     * @param redirectAttributes RedirectAttributes for flash messages
     * @return A redirect string if page adjustment is needed, or null if processing can continue
     * @throws IllegalArgumentException if page is less than 1 (after validation)
     */
    public static <T> String handlePagination(int page,
                                              String gotoPage,
                                              String baseUrl,
                                              Function<Pageable, Page<T>> pageSupplier,
                                              Model model,
                                              RedirectAttributes redirectAttributes,
                                              Map<String, String> extraParams) {
        // handle go to page request
        if (gotoPage != null) {
            try {
                Page<T> tempPage = pageSupplier.apply(PageRequest.of(0, DEFAULT_PAGE_SIZE));
                int goToPageInt = Integer.parseInt(gotoPage);
                if (goToPageInt > 0 && goToPageInt <= tempPage.getTotalPages()) {
                    return buildRedirectUrl(baseUrl, goToPageInt, extraParams);
                }
                redirectAttributes.addFlashAttribute("pageError",
                        "The page number is outside the range of available pages.");
                redirectAttributes.addFlashAttribute("gotoPage", gotoPage);
            } catch (NumberFormatException ignored) {
                redirectAttributes.addFlashAttribute("pageError",
                        "The page number is invalid.");
                redirectAttributes.addFlashAttribute("gotoPage", gotoPage);
            }
            return buildRedirectUrl(baseUrl, page, extraParams);
        }

        int pageIndex = Math.max(0, page - 1); // 1-based to 0-based indexing
        Pageable pageable = PageRequest.of(pageIndex, DEFAULT_PAGE_SIZE);
        Page<T> resultPage = pageSupplier.apply(pageable);

        if (resultPage.isEmpty() && page != 1) {
            int clampedPage = Math.max(1, Math.min(page, resultPage.getTotalPages()));
            return buildRedirectUrl(baseUrl, page, extraParams);
        }

        model.addAttribute("pagination", new Pagination<>(resultPage, baseUrl));
        return null; // No redirect needed
    }

    /**
     * Appends URL with any additional parameters. Method provided by ChatGPT.
     * @param baseUrl           Base URL
     * @param page              Page number
     * @param extraParams       Extra query parameters
     * @return                  Constructed URL with additional parameters if provided
     */
    private static String buildRedirectUrl(String baseUrl, int page, Map<String, String> extraParams) {
        StringBuilder redirectUrl = new StringBuilder(baseUrl + "?page=" + page);

        for (Map.Entry<String, String> entry : extraParams.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                redirectUrl.append("&")
                        .append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                        .append("=")
                        .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
            }
        }

        return "redirect:" + redirectUrl.toString();
    }

    /**
     * Returns the total number of items available for pagination.
     *
     * @return the total number of items across all pages.
     */
    public long getTotalItems() {
        return totalItems;
    }
}
