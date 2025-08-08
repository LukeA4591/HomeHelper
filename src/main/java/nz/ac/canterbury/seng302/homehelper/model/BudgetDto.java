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

    public static class Builder {
        private String miscellaneousBudget = "0";
        private String materialBudget = "0";
        private String labourBudget = "0";
        private String equipmentBudget = "0";
        private String professionalServiceBudget = "0";
        private String permitBudget = "0";
        private String cleanupBudget = "0";
        private String deliveryBudget = "0";

        public Builder withMiscellaneousBudget(String miscellaneousBudget) {
            this.miscellaneousBudget = miscellaneousBudget;
            return this;
        }

        public Builder withMaterialBudget(String materialBudget) {
            this.materialBudget = materialBudget;
            return this;
        }

        public Builder withLabourBudget(String labourBudget) {
            this.labourBudget = labourBudget;
            return this;
        }

        public Builder withEquipmentBudget(String equipmentBudget) {
            this.equipmentBudget = equipmentBudget;
            return this;
        }

        public Builder withProfessionalServiceBudget(String professionalServiceBudget) {
            this.professionalServiceBudget = professionalServiceBudget;
            return this;
        }

        public Builder withPermitBudget(String permitBudget) {
            this.permitBudget = permitBudget;
            return this;
        }

        public Builder withCleanupBudget(String cleanupBudget) {
            this.cleanupBudget = cleanupBudget;
            return this;
        }

        public Builder withDeliveryBudget(String deliveryBudget) {
            this.deliveryBudget = deliveryBudget;
            return this;
        }

        public BudgetDto build() {
            return new BudgetDto(
                    miscellaneousBudget,
                    materialBudget,
                    labourBudget,
                    equipmentBudget,
                    professionalServiceBudget,
                    permitBudget,
                    cleanupBudget,
                    deliveryBudget
            );
        }
    }
}
