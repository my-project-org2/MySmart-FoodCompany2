package pk1.DomainLayer;

public class MenuItem {
    private int id;
    private String name;
    private double price;
    private boolean available;
    private String category;

    // 1. الكونستركتور الجديد (الذي يستقبل الفئة أيضاً)
    public MenuItem(int id, String name, double price, boolean available, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
        this.category = category;
    }

    // 2. الكونستركتور القديم (لإصلاح الخطأ في باقي الكلاسات التي تستخدم 4 باراميترات فقط)
    public MenuItem(int id, String name, double price, boolean available) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
        this.category = "General"; // قيمة افتراضية في حال لم تُمرر الفئة
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public String getCategory() { return category; }

    public void setAvailable(boolean available) { this.available = available; }
    public void setCategory(String category) { this.category = category; }
}