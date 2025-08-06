package nz.ac.canterbury.seng302.homehelper.model;

public record BudgetDto(
        String miscellaneousBudget,
        String materialBudget,
        String labourBudget,
        String equipmentBudget,
        String professionalServiceBudget,
        String permitBudget,
        String cleanupBudget,
        String deliveryBudget
) {
}
