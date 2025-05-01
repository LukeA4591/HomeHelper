package nz.ac.canterbury.seng302.homehelper.unit.entity;

import nz.ac.canterbury.seng302.homehelper.entity.Pagination;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PaginationTest {
    @Mock
    private Page<String> mockPage;

    private final String urlPrefix = "/items?page=";
    private final Function<Integer, String> urlSupplier = page -> urlPrefix + page;

    @Test
    void testGetVisiblePageLinks_WhenOnFirstPage_ThenPagesClampedToStart() {
        when(mockPage.getNumber()).thenReturn(0); // first page (0-based)
        when(mockPage.getTotalPages()).thenReturn(5); // 5 pages total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier, 2);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        List<String> pageUrls = extractPageUrls(visiblePageLinks);
        assertEquals(3, visiblePageLinks.size());
        assertEquals(List.of(1, 2, 3), pageNumbers); // (1-based)
        assertEquals(List.of(urlPrefix + 1, urlPrefix + 2, urlPrefix + 3), pageUrls);
    }

    @Test
    void testGetVisiblePageLinks_WhenOnLastPage_ThenPagesClampedToEnd() {
        when(mockPage.getNumber()).thenReturn(4); // last page (0-based)
        when(mockPage.getTotalPages()).thenReturn(5); // 5 pages total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        List<String> pageUrls = extractPageUrls(visiblePageLinks);
        assertEquals(3, visiblePageLinks.size());
        assertEquals(List.of(3, 4, 5), pageNumbers); // (1-based)
        assertEquals(List.of(urlPrefix + 3, urlPrefix + 4, urlPrefix + 5), pageUrls);
    }

    @Test
    void testGetVisiblePageLinks_WhenOnMiddle_ThenPagesClampedToAroundCurrent() {
        when(mockPage.getNumber()).thenReturn(2); // middle page (0-based)
        when(mockPage.getTotalPages()).thenReturn(5); // 5 pages total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        List<String> pageUrls = extractPageUrls(visiblePageLinks);
        assertEquals(5, visiblePageLinks.size());
        assertEquals(List.of(1, 2, 3, 4, 5), pageNumbers); // (1-based)
        assertEquals(List.of(urlPrefix + 1, urlPrefix + 2, urlPrefix + 3, urlPrefix + 4, urlPrefix + 5), pageUrls);
    }

    @Test
    void testGetVisiblePageLinks_WhenOnMiddlePageWithLargeAmountOfPages_ThenPagesClampedToAroundCurrent() {
        when(mockPage.getNumber()).thenReturn(24); // middle page (0-based)
        when(mockPage.getTotalPages()).thenReturn(50); // 50 pages total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        List<String> pageUrls = extractPageUrls(visiblePageLinks);
        assertEquals(5, visiblePageLinks.size());
        assertEquals(List.of(23, 24, 25, 26, 27), pageNumbers); // (1-based)
        assertEquals(List.of(urlPrefix + 23, urlPrefix + 24, urlPrefix + 25, urlPrefix + 26, urlPrefix + 27), pageUrls);
    }

    @Test
    void testGetVisiblePageLinks_WhenSinglePage_ThenOnlyOnePageVisible() {
        when(mockPage.getNumber()).thenReturn(0); // first page (0-based)
        when(mockPage.getTotalPages()).thenReturn(1); // 1 total

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        List<String> pageUrls = extractPageUrls(visiblePageLinks);
        assertEquals(1, visiblePageLinks.size());
        assertEquals(List.of(1), pageNumbers); // (1-based)
        assertEquals(List.of(urlPrefix + 1), pageUrls);
    }

    @Test
    void testGetVisiblePageLinks_WhenTotalPagesLessThanPagesAroundCurrent_ThenShowAllPages() {
        when(mockPage.getNumber()).thenReturn(1); // page 2 (0-based)
        when(mockPage.getTotalPages()).thenReturn(3); // total 3 pages

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier, 5);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        List<Integer> pageNumbers = extractPageNumbers(visiblePageLinks);
        List<String> pageUrls = extractPageUrls(visiblePageLinks);
        assertEquals(List.of(1, 2, 3), pageNumbers);
        assertEquals(List.of(urlPrefix + 1, urlPrefix + 2, urlPrefix + 3), pageUrls);
    }

    @Test
    void testGetVisiblePageLinks_WhenTotalPagesIsZero_ThenReturnEmptyList() {
        when(mockPage.getNumber()).thenReturn(0);
        when(mockPage.getTotalPages()).thenReturn(0);

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        List<Pagination.PageLink> visiblePageLinks = pagination.getVisiblePageLinks();
        assertEquals(0, visiblePageLinks.size());
    }

    @Test
    void testGetFirstPageUrl_WhenOnAnyPage_ThenReturnsCorrectUrlWithFirstPage() {
        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        assertEquals(urlPrefix + "1", pagination.getFirstPageUrl());
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 5, 10, 20})
    void testGetLastPageUrl_WhenOnAnyPage_ThenReturnsCorrectUrlWithLastPage(int numberOfPages) {
        when(mockPage.getTotalPages()).thenReturn(numberOfPages);

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        assertEquals(urlPrefix + numberOfPages, pagination.getLastPageUrl());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10, 20})
    void testGetNextPageUrl_WhenOnAnyPage_ThenReturnsCorrectNextUrl(int currentPage) {
        when(mockPage.getTotalPages()).thenReturn(50);
        when(mockPage.getNumber()).thenReturn(currentPage - 1); // 1-based to 0-based

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        assertEquals(urlPrefix + (currentPage + 1), pagination.getNextPageUrl());
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 5, 10, 20})
    void testGetPreviousPageUrl_WhenOnAnyPage_ThenReturnsCorrectNextUrl(int currentPage) {
        when(mockPage.getTotalPages()).thenReturn(50);
        when(mockPage.getNumber()).thenReturn(currentPage - 1); // 1-based to 0-based

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier);
        assertEquals(urlPrefix + (currentPage - 1), pagination.getPreviousPageUrl());
    }

    @Test
    void testShowJumpPageControls_WhenLessThanRequiredPages_ReturnFalse() {
        when(mockPage.getTotalPages()).thenReturn(Pagination.MIN_TOTAL_PAGES_FOR_JUMP_CONTROLS - 1);

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier, 2);
        assertFalse(pagination.showJumpPageButtons());
    }

    @Test
    void testShowJumpPageControls_WhenEqualToRequiredPages_ReturnTrue() {
        when(mockPage.getTotalPages()).thenReturn(Pagination.MIN_TOTAL_PAGES_FOR_JUMP_CONTROLS);

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier, 2);
        assertTrue(pagination.showJumpPageButtons());
    }

    @Test
    void testShowJumpPageControls_WhenMoreThanRequiredPages_ReturnTrue() {
        when(mockPage.getTotalPages()).thenReturn(Pagination.MIN_TOTAL_PAGES_FOR_JUMP_CONTROLS + 1);

        Pagination<String> pagination = new Pagination<>(mockPage, urlSupplier, 2);
        assertTrue(pagination.showJumpPageButtons());
    }

    private List<Integer> extractPageNumbers(List<Pagination.PageLink> pageLinks) {
        return pageLinks.stream()
                .map(Pagination.PageLink::pageNumber)
                .toList();
    }

    private List<String> extractPageUrls(List<Pagination.PageLink> pageLinks) {
        return pageLinks.stream()
                .map(Pagination.PageLink::url)
                .toList();
    }
}
