package nz.ac.canterbury.seng302.homehelper.entity;

public enum OwnershipFilter {
    CREATED_BY_ANYONE(0),
    CREATED_BY_ME(1),
    CREATED_BY_OTHERS(2);

    private final int code;

    OwnershipFilter(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
