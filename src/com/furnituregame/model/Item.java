package com.furnituregame.model;

public class Item {
    private ItemType type;
    private String name;
    private String icon;
    private String description;
    private int quantity;

    public Item(ItemType type) {
        this(type, 1);
    }

    public Item(ItemType type, int quantity) {
        this.type = type;
        this.name = type.getName();
        this.icon = type.getIcon();
        this.description = type.getDescription();
        this.quantity = quantity;
    }

    public ItemType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void addQuantity(int amount) {
        this.quantity += amount;
    }

    public boolean useItem() {
        if (quantity > 0) {
            quantity--;
            return true;
        }
        return false;
    }

    public boolean isAvailable() {
        return quantity > 0;
    }

    public double getStressReduction() {
        return type.getStressReduction();
    }

    public double getCurvatureMultiplier() {
        return type.getCurvatureMultiplier();
    }

    public double getStressReductionRatio() {
        return type.getStressReductionRatio();
    }

    public int getCurvatureBoostDuration() {
        return type.getCurvatureBoostDuration();
    }

    public int getStressBufferDuration() {
        return type.getStressBufferDuration();
    }

    public double getInstantCurvatureGain() {
        return type.getInstantCurvatureGain();
    }
}
