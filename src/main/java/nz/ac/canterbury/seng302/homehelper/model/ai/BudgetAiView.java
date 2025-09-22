package nz.ac.canterbury.seng302.homehelper.model.ai;

import nz.ac.canterbury.seng302.homehelper.entity.renovation.Budget;

public record BudgetAiView(
        String miscellaneous,
        String material,
        String labour,
        String equipment,
        String professionalService,
        String permit,
        String cleanup,
        String delivery
) {
    public BudgetAiView(Budget budget) {
        this(
                budget.getMiscellaneousBudget().toString(),
                budget.getMaterialBudget().toString(),
                budget.getLabourBudget().toString(),
                budget.getEquipmentBudget().toString(),
                budget.getProfessionalServiceBudget().toString(),
                budget.getPermitBudget().toString(),
                budget.getCleanupBudget().toString(),
                budget.getDeliveryBudget().toString()
        );
    }
}
