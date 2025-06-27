package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.component.AppConfig;
import nz.ac.canterbury.seng302.homehelper.exceptions.PaginationException;
import nz.ac.canterbury.seng302.homehelper.model.NewPagination;
import nz.ac.canterbury.seng302.homehelper.utility.UriBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.function.Function;
import java.util.function.IntFunction;

import static nz.ac.canterbury.seng302.homehelper.model.NewPagination.DEFAULT_PAGE_SIZE;
import static nz.ac.canterbury.seng302.homehelper.service.PaginationService.INVALID_PAGE_MESSAGE;
import static nz.ac.canterbury.seng302.homehelper.service.PaginationService.PAGE_OUT_OF_BOUNDS_MESSAGE;

@Service
public class NewPaginationService {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private final AppConfig appConfig;

    @Autowired
    public NewPaginationService(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    public <T> NewPagination<T> paginate(
            int pageNumber,
            String gotoPage,
            Function<Pageable, Page<T>> pageSupplier,
            HttpServletRequest request
    ) {
        Page<T> firstPage = pageSupplier.apply(PageRequest.of(0, DEFAULT_PAGE_SIZE));
        int totalPages = Math.max(1, firstPage.getTotalPages()); // when there are 0 pages, default to 1
        logger.info("Found {} total pages with {} total items available for pagination",
                totalPages,
                firstPage.getTotalElements());

        int resolvedPage = resolvePage(pageNumber, gotoPage, totalPages);
        logger.info("Resolved page {} to be used for pagination", resolvedPage);
        Pageable pageable = PageRequest.of(resolvedPage - 1, DEFAULT_PAGE_SIZE);
        Page<T> page = (resolvedPage == 1) ? firstPage : pageSupplier.apply(pageable);
        IntFunction<String> pageUrlSupplier = i -> UriBuilder
                .fromRequest(appConfig, request)
                .replaceQueryParam("page", i)
                .toUriString();
        return new NewPagination<>(page, pageUrlSupplier);
    }

    private int resolvePage(int page, String gotoPage, int totalPages) {
        if (gotoPage != null) {
            try {
                int gotoPageInt = Integer.parseInt(gotoPage);
                if (gotoPageInt < 1 || gotoPageInt > totalPages) {
                    logger.info("The 'goToPage' parameter is out of bounds of available pages");
                    throw new PaginationException(PAGE_OUT_OF_BOUNDS_MESSAGE, true);
                }
                return gotoPageInt;
            } catch (NumberFormatException e) {
                logger.info("The 'goToPage' parameter is not numerical");
                throw new PaginationException(INVALID_PAGE_MESSAGE, true);
            }
        }
        if (page < 1 || page > totalPages) {
            logger.info("The 'page' parameter is out of bounds of available pages");
            throw new PaginationException(PAGE_OUT_OF_BOUNDS_MESSAGE, false);
        }
        return page;
    }

    public String handlePaginationException(
            HttpServletRequest request,
            RedirectAttributes redirectAttributes,
            PaginationException exception,
            int page
    ) {
        UriComponentsBuilder builder = UriBuilder
                .fromRequest(appConfig, request)
                .replaceQueryParam("gotoPage");

        // if the error came from a gotoPage input, redirect back with an error message.
        // otherwise, redirect to the valid resolved page (e.g., page 1).
        if (exception.isGotoPage()) {
            redirectAttributes.addFlashAttribute("pageError", exception.getMessage());
        } else {
            builder.replaceQueryParam("page", page);
        }
        logger.info("Handling pagination exception by redirecting to {}", builder.toUriString());
        return "redirect:" + builder.toUriString();
    }
}
