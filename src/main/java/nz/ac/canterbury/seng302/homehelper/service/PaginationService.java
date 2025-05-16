package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.exceptions.PaginationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.function.Function;

/**
 * Service responsible for handling pagination logic.
 */
@Service
public class PaginationService {
    public static final String PAGE_OUT_OF_BOUNDS_MESSAGE = "The page number is outside the range of available pages.";
    public static final String INVALID_PAGE_MESSAGE = "The page number is invalid.";

    /**
     * Paginates a collection of entities using the provided PageRequest and returns a Pagination object.
     *
     * @param <T>          The type of the items being paginated.
     * @param page         The current page number (1-based indexing).
     * @param gotoPage     A user-submitted page number as a string. Can be null if not entered.
     * @param baseUrl      The base URL for generating pagination links.
     * @param pageSupplier A function that takes a Pageable and returns a Page of type T.
     * @param pageSize     The number of items to show on a page.
     * @return A Pagination object wrapping the current page and metadata.
     * @throws PaginationException if the resolved page number is out of bounds.
     */
    public <T> Pagination<T> paginate(
            int page,
            String gotoPage,
            String baseUrl,
            Function<Pageable, Page<T>> pageSupplier,
            int pageSize
    ) throws PaginationException {
        Page<T> firstPage = pageSupplier.apply(PageRequest.of(0, pageSize));
        int totalPages = Math.max(1, firstPage.getTotalPages()); // when there are 0 pages, default to 1
        int resolvedPage = resolvePage(page, gotoPage, totalPages);

        Pageable pageable = PageRequest.of(resolvedPage - 1, pageSize);
        Page<T> resultPage = (resolvedPage == 1) ? firstPage : pageSupplier.apply(pageable);
        return new Pagination<>(resultPage, baseUrl);
    }

    /**
     * Paginates a collection of entities using the provided PageRequest and returns a Pagination object. Uses the
     * default items per page value.
     *
     * @param <T>          The type of the items being paginated.
     * @param page         The current page number (1-based indexing).
     * @param gotoPage     A user-submitted page number as a string. Can be null if not entered.
     * @param baseUrl      The base URL for generating pagination links.
     * @param pageSupplier A function that takes a Pageable and returns a Page of type T.
     * @return A Pagination object wrapping the current page and metadata.
     * @throws PaginationException if the resolved page number is out of bounds.
     */
    public <T> Pagination<T> paginate(
            int page,
            String gotoPage,
            String baseUrl,
            Function<Pageable, Page<T>> pageSupplier
    ) throws PaginationException {
        return paginate(page, gotoPage, baseUrl, pageSupplier, Pagination.DEFAULT_PAGE_SIZE);
    }

    /**
     * Handles pagination-related exceptions and constructs a redirect URL
     * that preserves all current query parameters.
     *
     * @param request            The current HTTP request (to get current URL and params).
     * @param redirectAttributes Redirect attributes for passing error messages.
     * @param exception          The pagination exception that was thrown.
     * @param page               The fallback page to redirect to (e.g. current or first page).
     * @return A redirect string (e.g. "redirect:/myRenovations/1?page=1").
     */
    public String handlePaginationException(
            HttpServletRequest request,
            RedirectAttributes redirectAttributes,
            PaginationException exception,
            int page
    ) {
        UriComponentsBuilder builder = ServletUriComponentsBuilder.fromRequest(request)
                .replaceQueryParam("gotoPage");

        // if it is just the goto page, we need to redirect them back to there with the error message
        // otherwise send them to the first page since they changed the page via the
        if (exception.isGotoPage()) {
            redirectAttributes.addFlashAttribute("pageError", exception.getMessage());
        } else {
            builder.replaceQueryParam("page", page);
        }
        return "redirect:" + builder.toUriString();
    }

    /**
     * Resolves the target page number to use, based on input parameters.
     * Handles validation and throws exceptions for invalid or out-of-bounds pages.
     *
     * @param page       The page number from the request parameter.
     * @param gotoPage   The page number from user input or null.
     * @param totalPages The total number of pages available.
     * @return The resolved valid page number to use (1-based indexing).
     * @throws PaginationException if page is out of range or gotoPage is invalid or out of range
     */
    private int resolvePage(int page, String gotoPage, int totalPages) {
        if (gotoPage != null) {
            try {
                int gotoPageInt = Integer.parseInt(gotoPage);
                if (gotoPageInt < 1 || gotoPageInt > totalPages) {
                    throw new PaginationException(PAGE_OUT_OF_BOUNDS_MESSAGE, true);
                }
                return gotoPageInt;
            } catch (NumberFormatException e) {
                throw new PaginationException(INVALID_PAGE_MESSAGE, true);
            }
        }
        if (page < 1 || page > totalPages) {
            throw new PaginationException(PAGE_OUT_OF_BOUNDS_MESSAGE, false);
        }
        return page;
    }
}
