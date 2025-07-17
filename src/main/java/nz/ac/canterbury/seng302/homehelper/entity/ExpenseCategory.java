package nz.ac.canterbury.seng302.homehelper.entity;

public enum ExpenseCategory {

    MISCELLANEOUS("miscellaneous"),

    MATERIAL("material"),

    LABOUR("labour"),

    EQUIPMENT("equipment"),

    PROFESSIONAL_SERVICES("professional services"),

    PERMIT("permit"),

    CLEANUP("cleanup"),

    DELIVERY("delivery");

    private final String displayName;

    ExpenseCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    public static ExpenseCategory fromDisplayName(String displayName) {
        for (ExpenseCategory category : ExpenseCategory.values()) {
            if (category.getDisplayName().equals(displayName)) {
                return category;
            }
        }
        return MISCELLANEOUS;
    }
}
