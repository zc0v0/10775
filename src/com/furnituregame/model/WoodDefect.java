package com.furnituregame.model;

public class WoodDefect {
    private DefectType type;
    private String name;
    private double positionX;
    private double positionY;
    private double size;
    private boolean isRepaired;
    private int repairProgress;
    private int maxRepairProgress;

    public WoodDefect(DefectType type, double positionX, double positionY) {
        this.type = type;
        this.name = type.getName();
        this.positionX = positionX;
        this.positionY = positionY;
        this.size = 15.0 + Math.random() * 10.0;
        this.isRepaired = false;
        this.repairProgress = 0;
        this.maxRepairProgress = 100;
    }

    public void repair(Tool tool) {
        if (isRepaired) return;

        int repairAmount = 0;
        if (tool.isEffectiveAgainst(this)) {
            repairAmount = 25;
        } else {
            repairAmount = 10;
        }

        repairProgress += repairAmount;
        if (repairProgress >= maxRepairProgress) {
            repairProgress = maxRepairProgress;
            isRepaired = true;
        }
    }

    public double getStressImpact() {
        if (isRepaired) return 0;
        return type.getStressMultiplier() * (1.0 - (double) repairProgress / maxRepairProgress);
    }

    public double getCurvaturePenalty() {
        if (isRepaired) return 0;
        return type.getCurvaturePenalty() * (1.0 - (double) repairProgress / maxRepairProgress);
    }

    public DefectType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public double getPositionX() {
        return positionX;
    }

    public double getPositionY() {
        return positionY;
    }

    public double getSize() {
        return size;
    }

    public boolean isRepaired() {
        return isRepaired;
    }

    public int getRepairProgress() {
        return repairProgress;
    }

    public int getMaxRepairProgress() {
        return maxRepairProgress;
    }

    public double getRepairPercentage() {
        return (double) repairProgress / maxRepairProgress * 100.0;
    }
}
