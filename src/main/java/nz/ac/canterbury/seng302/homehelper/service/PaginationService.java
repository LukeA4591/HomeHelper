package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import nz.ac.canterbury.seng302.homehelper.exceptions.PaginationException;
import nz.ac.canterbury.seng302.homehelper.exceptions.PaginationException.GotoPageOutOfBoundsException;
import nz.ac.canterbury.seng302.homehelper.exceptions.PaginationException.PageOutOfBoundsException;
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
     * @return A Pagination object wrapping the current page and metadata.
     * @throws PageOutOfBoundsException     if the resolved page number is out of bounds.
     * @throws GotoPageOutOfBoundsException if the gotoPage value is invalid or out of bounds.
     */
    public <T> Pagination<T> paginate(
            int page,
            String gotoPage,
            String baseUrl,
            Function<Pageable, Page<T>> pageSupplier
    ) throws PageOutOfBoundsException, GotoPageOutOfBoundsException {
        Page<T> firstPage = pageSupplier.apply(PageRequest.of(0, Pagination.DEFAULT_PAGE_SIZE));
        int totalPages = firstPage.getTotalPages();
        int resolvedPage = resolvePage(page, gotoPage, totalPages);

        Pageable pageable = PageRequest.of(resolvedPage - 1, Pagination.DEFAULT_PAGE_SIZE);
        Page<T> resultPage = (resolvedPage == 1) ? firstPage : pageSupplier.apply(pageable);

        if (resultPage.isEmpty() && resolvedPage > 1) {
            throw new PageOutOfBoundsException(PAGE_OUT_OF_BOUNDS_MESSAGE);
        }

        return new Pagination<T>(resultPage, baseUrl);
    }

    /**
     * Handles pagination-related exceptions and constructs a redirect URL
     * that preserves all current query parameters.
     *
     * @param request The current HTTP request (to get current URL and params).
     * @param redirectAttributes Redirect attributes for passing error messages.
     * @param exception The pagination exception that was thrown.
     * @param page The fallback page to redirect to (e.g. current or first page).
     * @return A redirect string (e.g. "redirect:/myRenovations/1?page=1").
     */
    public String handlePaginationException(
            HttpServletRequest request,
            RedirectAttributes redirectAttributes,
            PaginationException exception,
            String gotoPage,
            int page
    ) {
        redirectAttributes.addFlashAttribute("pageError", exception.getMessage());

        UriComponentsBuilder builder = ServletUriComponentsBuilder.fromRequest(request)
                .replaceQueryParam("gotoPage");

        if (exception.isPageOutOfBounds()) {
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
     * @throws PageOutOfBoundsException     if page is out of range.
     * @throws GotoPageOutOfBoundsException if gotoPage is invalid or out of range.
     */
    private int resolvePage(int page, String gotoPage, int totalPages) {
        if (gotoPage != null) {
            try {
                int gotoPageInt = Integer.parseInt(gotoPage);
                if (gotoPageInt < 1 || gotoPageInt > totalPages) {
                    throw new GotoPageOutOfBoundsException(PAGE_OUT_OF_BOUNDS_MESSAGE);
                }
                return gotoPageInt;
            } catch (NumberFormatException e) {
                throw new GotoPageOutOfBoundsException(INVALID_PAGE_MESSAGE);
            }
        }

        if (page < 1 || page > totalPages) {
            throw new PageOutOfBoundsException(PAGE_OUT_OF_BOUNDS_MESSAGE);
        }

        return page;
    }
}
