package nz.ac.canterbury.seng302.homehelper.model;

import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import org.springframework.data.domain.Page;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

public class NewPagination<T> {
    public static final int DEFAULT_PAGES_AROUND_CURRENT = 2;
    public static final int MIN_TOTAL_PAGES_FOR_JUMP_CONTROLS = 11;
    public static final int DEFAULT_PAGE_SIZE = 3;
    private final Page<T> page;
    private final IntFunction<String> pageUrlSupplier;

    public NewPagination(Page<T> page, IntFunction<String> pageUrlSupplier) {
        this.page = page;
        this.pageUrlSupplier = pageUrlSupplier;
    }

    public int getCurrentPage() {
        return page.getNumber() + 1;
    }

    public int getTotalPages() {
        return page.getTotalPages();
    }

    public boolean hasPages() {
        return getTotalPages() > 1;
    }

    public boolean hasNextPage() {
        return page.hasNext();
    }

    public boolean hasPreviousPage() {
        return page.hasPrevious();
    }

    public boolean showJumpPageButtons() {
        return getTotalPages() >= MIN_TOTAL_PAGES_FOR_JUMP_CONTROLS;
    }

    public List<T> getItems() {
        return page.getContent();
    }

    public String getFirstPageUrl() {
        return pageUrlSupplier.apply(1);
    }

    public String getLastPageUrl() {
        return pageUrlSupplier.apply(getTotalPages());
    }

    public String getNextPageUrl() {
        return pageUrlSupplier.apply(getCurrentPage() + 1);
    }

    public String getPreviousPageUrl() {
        return pageUrlSupplier.apply(getCurrentPage() - 1);
    }

    public List<Pagination.PageLink> getVisiblePageLinks() {
        int minPage = Math.max(0, getCurrentPage() - DEFAULT_PAGES_AROUND_CURRENT);
        int maxPage = Math.min(getTotalPages(), getCurrentPage() + DEFAULT_PAGES_AROUND_CURRENT + 1);

        return IntStream.range(minPage, maxPage)
                .mapToObj(i -> new Pagination.PageLink(i + 1, ServletUriComponentsBuilder.fromCurrentRequest()
                        .replaceQueryParam("page", i + 1)
                        .toUriString())) // create PageLink with 1-based index and URL
                .toList();
    }

    public record PageLink(int pageNumber, String url) {
    }
}
