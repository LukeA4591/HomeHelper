package nz.ac.canterbury.seng302.homehelper.entity;

public enum ExpenseCategory {

    MISCELLANEOUS("Miscellaneous"),

    MATERIAL("Material"),

    LABOUR("Labour"),

    EQUIPMENT("Equipment"),

    PROFESSIONAL_SERVICES("Professional Services"),

    PERMIT("Permit"),

    CLEANUP("Cleanup"),

    DELIVERY("Delivery");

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
