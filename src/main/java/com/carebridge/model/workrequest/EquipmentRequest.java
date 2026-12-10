package com.carebridge.model.workrequest;

import com.carebridge.model.RequestType;

/** Lab Technician -> Lab Admin (inside the lab): asks for supplies or equipment. */
public class EquipmentRequest extends WorkRequest {

    public static final String[] COMMON_ITEMS = {
            "Reagent Kit", "Blood Collection Tubes", "Microscope Slides", "Centrifuge Tubes",
            "Nitrile Gloves (box)", "Syringes (box)", "Specimen Containers"
    };

    private String itemName;
    private int quantity;

    @Override
    public RequestType getRequestType() {
        return RequestType.EQUIPMENT;
    }

    @Override
    public String getSummary() {
        return quantity + " x " + itemName;
    }

    @Override
    protected void appendSpecificDetails(StringBuilder details) {
        details.append("\nItem: ").append(itemName).append("\n");
        details.append("Quantity: ").append(quantity).append("\n");
    }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
