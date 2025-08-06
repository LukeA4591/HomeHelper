package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Budget;
import nz.ac.canterbury.seng302.homehelper.exceptions.BudgetException;
import nz.ac.canterbury.seng302.homehelper.model.BudgetDto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class RenovationBudgetValidation {
    public static final String BUDGET_INVALID_PRICE_MESSAGE = "%s budget must be a positive number in the form 5.99";
    public static final String BUDGET_PRICE_TOO_LARGE_MESSAGE = "%s budget must be less than $10,000,000";
    private static final BigDecimal MAX_VALUE = new BigDecimal("10000000");
    private static final String PRICE_REGEX = "^[0-9]+(\\.[0-9]{1,2})?$";
    private static final Map<String, Function<BudgetDto, String>> budgetValueSuppliers = Map.of(
            "Miscellaneous", BudgetDto::miscellaneousBudget,
            "Material", BudgetDto::materialBudget,
            "Labour", BudgetDto::labourBudget,
            "Equipment", BudgetDto::equipmentBudget,
            "Professional Service", BudgetDto::professionalServiceBudget,
            "Permit", BudgetDto::permitBudget,
            "Cleanup", BudgetDto::cleanupBudget,
            "Delivery", BudgetDto::deliveryBudget
    );

    private static String validateBudgetField(String label, String budget) {
        if (budget == null || !budget.matches(PRICE_REGEX)) {
            return String.format(BUDGET_INVALID_PRICE_MESSAGE, label);
        }

        BigDecimal value = new BigDecimal(budget);
        if (BigDecimal.ZERO.compareTo(value) >= 0) {
            return String.format(BUDGET_INVALID_PRICE_MESSAGE, label);
        }
        if (value.compareTo(MAX_VALUE) >= 0) {
            return String.format(BUDGET_PRICE_TOO_LARGE_MESSAGE, label);
        }
        return "";
    }

    private static Budget validateBudgetField(BudgetDto budgetDto) {
        // get a mapping of all the budget fields to value using the BudgetDto to String function
        Map<String, String> budgetFields = budgetValueSuppliers.entrySet()
                .stream()
                .map(entry -> Map.entry(entry.getKey(), entry.getValue().apply(budgetDto)))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        // validate each field and their label, if any errors throw an exception passing the field to error mapping
        Map<String, String> budgetFieldErrors = budgetFields.entrySet()
                .stream()
                .map(entry -> Map.entry(entry.getKey(), validateBudgetField(entry.getKey(), entry.getValue())))
                .filter(entry -> !entry.getValue().isEmpty())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        if (!budgetFieldErrors.isEmpty()) {
            throw new BudgetException(budgetFieldErrors);
        }

        return new Budget(
                new BigDecimal(budgetDto.miscellaneousBudget()),
                new BigDecimal(budgetDto.materialBudget()),
                new BigDecimal(budgetDto.labourBudget()),
                new BigDecimal(budgetDto.equipmentBudget()),
                new BigDecimal(budgetDto.professionalServiceBudget()),
                new BigDecimal(budgetDto.permitBudget()),
                new BigDecimal(budgetDto.cleanupBudget()),
                new BigDecimal(budgetDto.deliveryBudget())
        );
    }
}
