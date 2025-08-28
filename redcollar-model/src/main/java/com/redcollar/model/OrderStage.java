package com.redcollar.model;

public enum OrderStage {
    ORDER_MANAGEMENT_INITIALIZATION("Order Management Initialization"),
    VERIFY_ORDER_DETAILS("Verify Order Details"),
    SAMPLING("Sampling"),
    LAYING("Laying"),
    MARKING("Marking"),
    CUTTING("Cutting"),
    STITCHING("Stitching"),
    CHECKING("Checking"),
    PRESSING("Pressing"),
    PACKAGING("Packaging"),
    SHIPPING("Shipping");

    private final String displayName;

    OrderStage(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
