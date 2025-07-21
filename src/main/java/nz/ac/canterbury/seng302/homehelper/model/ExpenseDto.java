package nz.ac.canterbury.seng302.homehelper.model;

public class ExpenseDto {
    public String name;
    public String category;
    public String date;
    public double price;

    public ExpenseDto() {

    }

    public ExpenseDto(String name, String category, String date, double price) {
        this.name = name;
        this.category = category;
        this.date = date;
        this.price = price;
    }
}
