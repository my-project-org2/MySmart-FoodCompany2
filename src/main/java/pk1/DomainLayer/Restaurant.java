package pk1.DomainLayer;

import java.util.List;
import java.util.stream.Collectors;

public class Restaurant {
    private int id;
    private String name;
    private boolean isOpen; // يحدد ما إذا كان المطعم مفتوحاً (US1.2)
    private List<MenuItem> menu;
    private String deliveryZone; // منطقة التوصيل (مثلاً "All" أو اسم منطقة/حي)

    public Restaurant(int id, String name, boolean isOpen, List<MenuItem> menu) {
        this(id, name, isOpen, menu, "All");
    }

    public Restaurant(
            int id,
            String name,
            boolean isOpen,
            List<MenuItem> menu,
            String deliveryZone) {
        this.id = id;
        this.name = name;
        this.isOpen = isOpen;
        this.menu = menu;
        setDeliveryZone(deliveryZone);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public boolean isOpen() { return isOpen; }
    public void setOpen(boolean open) { isOpen = open; }

    public String getDeliveryZone() {
        return deliveryZone;
    }

    public void setDeliveryZone(String deliveryZone) {
        if (deliveryZone == null || deliveryZone.trim().isEmpty()) {
            this.deliveryZone = "All";
        } else {
            this.deliveryZone = deliveryZone.trim();
        }
    }

    // US2.3: التحقق من أن عنوان التوصيل يقع ضمن منطقة تغطية المطعم
    public boolean isInDeliveryZone(String deliveryAddress) {
        if (deliveryAddress == null || deliveryAddress.trim().isEmpty()) {
            return false;
        }
        if ("All".equalsIgnoreCase(deliveryZone)) {
            return true;
        }
        return deliveryAddress
                .toLowerCase()
                .contains(deliveryZone.toLowerCase());
    }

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