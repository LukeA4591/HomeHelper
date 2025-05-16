package nz.ac.canterbury.seng302.homehelper.exceptions;

public class PaginationException extends RuntimeException {
    private final boolean gotoPageInvalid;
    private final boolean pageOutOfBounds;

    public PaginationException(boolean gotoPageInvalid, boolean pageOutOfBounds) {
        this.gotoPageInvalid = gotoPageInvalid;
        this.pageOutOfBounds = pageOutOfBounds;
    }

    public boolean isGotoPageInvalid() {
        return gotoPageInvalid;
    }

    public boolean isPageOutOfBounds() {
        return pageOutOfBounds;
    }

    public static class PageOutOfBoundsException extends RuntimeException {
        public PageOutOfBoundsException(String message) {
            super(message);
        }
    }

    public static class GotoPageOutOfBoundsException extends RuntimeException {
        public GotoPageOutOfBoundsException(String message) {
            super(message);
        }

    }
}
