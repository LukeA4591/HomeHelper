package nz.ac.canterbury.seng302.homehelper.unit.entity;

import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PaginationTest {
    @Mock
    private Page<String> mockPage;

    private final Function<Integer, String> urlSupplier = page -> "/items?page=" + page;

    @Test
    void testGetVisiblePageLinks_WhenOnFirstPage_ThenPagesClampedToStart() {
        when(mockPage.getNumber()).thenReturn(0); // first page (0-based)
        when(mockPage.getTotalPages()).thenReturn(5); // 5 pages total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier, 2);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        assertEquals(3, visiblePageLinks.size());
        assertEquals(List.of(1, 2, 3), pageNumbers); // (1-based)
    }

    @Test
    void testGetVisiblePageLinks_WhenOnLastPage_ThenPagesClampedToEnd() {
        when(mockPage.getNumber()).thenReturn(4); // last page (0-based)
        when(mockPage.getTotalPages()).thenReturn(5); // 5 pages total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        assertEquals(3, visiblePageLinks.size());
        assertEquals(List.of(3, 4, 5), pageNumbers); // (1-based)
    }

    @Test
    void testGetVisiblePageLinks_WhenOnMiddle_ThenPagesClampedToAroundCurrent() {
        when(mockPage.getNumber()).thenReturn(2); // middle page (0-based)
        when(mockPage.getTotalPages()).thenReturn(5); // 5 pages total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        assertEquals(5, visiblePageLinks.size());
        assertEquals(List.of(1, 2, 3, 4, 5), pageNumbers); // (1-based)
    }

    @Test
    void testGetVisiblePageLinks_WhenOnMiddlePageWithLargeAmountOfPages_ThenPagesClampedToAroundCurrent() {
        when(mockPage.getNumber()).thenReturn(24); // middle page (0-based)
        when(mockPage.getTotalPages()).thenReturn(50); // 50 pages total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        assertEquals(5, visiblePageLinks.size());
        assertEquals(List.of(23, 24, 25, 26, 27), pageNumbers); // (1-based)
    }

    @Test
    void testGetVisiblePageLinks_WhenSinglePage_ThenOnlyOnePageVisible() {
        when(mockPage.getNumber()).thenReturn(0); // first page (0-based)
        when(mockPage.getTotalPages()).thenReturn(1); // 1 total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        assertEquals(1, visiblePageLinks.size());
        assertEquals(List.of(1), pageNumbers); // (1-based)
    }

    @Test
    void testGetVisiblePageLinks_WhenTotalPagesLessThanPagesAroundCurrent_ThenShowAllPages() {
        when(mockPage.getNumber()).thenReturn(1); // page 2 (0-based)
        when(mockPage.getTotalPages()).thenReturn(3); // total 3 pages

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier, 5);
        List<Integer> pageNumbers = extractPageNumbers(pagination.getVisiblePageLinks());
        assertEquals(List.of(1, 2, 3), pageNumbers);
    }

    @Test
    void testGetVisiblePageLinks_WhenTotalPagesIsZero_ThenReturnEmptyList() {
        when(mockPage.getNumber()).thenReturn(0);
        when(mockPage.getTotalPages()).thenReturn(0);

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        assertEquals(0, visiblePageLinks.size());
    }

    private List<Integer> extractPageNumbers(List<Pagination.PageLink> pageLinks) {
        return pageLinks.stream()
                .map(Pagination.PageLink::pageNumber)
                .toList();
    }
}
