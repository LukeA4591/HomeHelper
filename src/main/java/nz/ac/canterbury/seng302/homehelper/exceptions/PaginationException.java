package nz.ac.canterbury.seng302.homehelper.exceptions;

public class PaginationException extends RuntimeException {
    private final boolean gotoPage;

    public PaginationException(String message, boolean gotoPage) {
        super(message);
        this.gotoPage = gotoPage;
    }

    public boolean isGotoPage() {
        return gotoPage;
    }
}
