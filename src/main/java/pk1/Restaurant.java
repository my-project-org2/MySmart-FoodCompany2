package pk1;

import java.util.List;
import java.util.stream.Collectors;

public class Restaurant {
    private int id;
    private String name;
    private boolean isOpen; // يحدد ما إذا كان المطعم مفتوحاً (US1.2)
    private List<MenuItem> menu;

    public Restaurant(int id, String name, boolean isOpen, List<MenuItem> menu) {
        this.id = id;
        this.name = name;
        this.isOpen = isOpen;
        this.menu = menu;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public boolean isOpen() { return isOpen; }
    public void setOpen(boolean open) { isOpen = open; }

    // US1.3: إرجاع الأصناف المتوفرة فقط وإخفاء غير المتوفرة
    public List<MenuItem> getAvailableMenu() {
        return menu.stream()
                .filter(MenuItem::isAvailable)
                .collect(Collectors.toList());
    }

    public List<MenuItem> getFullMenu() {
        return menu;
    }
}