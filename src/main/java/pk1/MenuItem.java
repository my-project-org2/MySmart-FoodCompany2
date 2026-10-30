package pk1;

public class MenuItem {
    private int id;
    private String name;
    private double price;
    private boolean available; // يحدد ما إذا كان الصنف متوفراً (US1.3)

    public MenuItem(int id, String name, double price, boolean available) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }

    public void setAvailable(boolean available) { this.available = available; }
}