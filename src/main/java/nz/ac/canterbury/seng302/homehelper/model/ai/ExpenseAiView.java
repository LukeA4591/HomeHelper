package nz.ac.canterbury.seng302.homehelper.model.ai;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.Expense;

public record ExpenseAiView(
        String name,
        String category,
        String cost,
        String date
) {
    public ExpenseAiView(Expense expense) {
        this(
                expense.getExpenseName(),
                expense.getExpenseCategory(),
                expense.getExpenseCost().toString(),
                expense.getExpenseDate().toString()
        );
    }
}
