package nz.ac.canterbury.seng302.homehelper.utility;

import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.function.Function;

/**
 * Utility class for handling pagination operations in controllers. Provides methods to simplify pagination
 * logic and reduce boilerplate.
 */
public class PaginationUtil {
    /**
     * Default number of items to display per page.
     */
    public static final int DEFAULT_PAGE_SIZE = 3;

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
                                              RedirectAttributes redirectAttributes) {
        // handle go to page request
        if (gotoPage != null) {
            try {
                Page<T> tempPage = pageSupplier.apply(PageRequest.of(0, DEFAULT_PAGE_SIZE));
                int goToPageInt = Integer.parseInt(gotoPage);
                if (goToPageInt > 0 && goToPageInt <= tempPage.getTotalPages()) {
                    return "redirect:" + baseUrl + "?page=" + goToPageInt;
                }
                redirectAttributes.addFlashAttribute("pageError",
                        "The page number is outside the range of available pages.");
                redirectAttributes.addFlashAttribute("gotoPage", gotoPage);
            } catch (NumberFormatException ignored) {
                redirectAttributes.addFlashAttribute("pageError",
                        "The page number is invalid.");
                redirectAttributes.addFlashAttribute("gotoPage", gotoPage);
            }
            return "redirect:" + baseUrl + "?page=" + page;
        }

        int pageIndex = Math.max(0, page - 1); // 1-based to 0-based indexing
        Pageable pageable = PageRequest.of(pageIndex, DEFAULT_PAGE_SIZE);
        Page<T> resultPage = pageSupplier.apply(pageable);

        if (resultPage.isEmpty() && page != 1) {
            int clampedPage = Math.max(1, Math.min(page, resultPage.getTotalPages()));
            return "redirect:" + baseUrl + "?page=" + clampedPage;
        }

        model.addAttribute("pagination", new Pagination<>(resultPage, baseUrl));
        return null; // No redirect needed
    }
}
