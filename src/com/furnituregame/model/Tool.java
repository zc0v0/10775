package com.furnituregame.model;

public class Tool {
    private ToolType type;
    private String name;
    private double angle;
    private double durability;
    private double maxDurability;

    public Tool(ToolType type) {
        this.type = type;
        this.name = type.getName();
        this.angle = type.getAngle();
        this.maxDurability = 100.0;
        this.durability = maxDurability;
    }

    public double calculateStressIncrease(Wood wood) {
        double baseStress = 1.5;
        double stressFromAngle = angle * 0.02;
        double stressMultiplier = type.getStressMultiplier();
        double defectBonus = 0;

        for (WoodDefect defect : wood.getDefects()) {
            if (isEffectiveAgainst(defect)) {
                defectBonus += 0.5;
            }
        }

        return (baseStress + stressFromAngle) * stressMultiplier + defectBonus;
    }

    public double calculateCurvatureGain(Wood wood) {
        double baseGain = 12.0;
        double precisionMultiplier = type.getPrecisionMultiplier();
        double angleBonus = angle > 0 ? (90 - angle) * 0.05 : 0.5;
        double defectPenalty = 0;

        for (WoodDefect defect : wood.getDefects()) {
            if (!isEffectiveAgainst(defect)) {
                defectPenalty += 0.5;
            }
        }

        double gain = (baseGain + angleBonus) * precisionMultiplier - defectPenalty;
        return Math.max(gain, 2.0);
    }

    public boolean isEffectiveAgainst(WoodDefect defect) {
        DefectType defectType = defect.getType();

        if (defectType == DefectType.KNOT) {
            return type == ToolType.MEDIUM_ANGLE_CHISEL || type == ToolType.LARGE_ANGLE_CHISEL;
        } else if (defectType == DefectType.CRACK) {
            return type == ToolType.SMALL_ANGLE_CHISEL || type == ToolType.FINE_SANDPAPER;
        }

        return false;
    }

    public void useTool() {
        if (durability > 0) {
            durability -= 2.0;
        }
    }

    public void repairTool() {
        durability = maxDurability;
    }

    public boolean isUsable() {
        return durability > 0;
    }

    public ToolType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public double getAngle() {
        return angle;
    }

    public double getDurability() {
        return durability;
    }

    public double getMaxDurability() {
        return maxDurability;
    }
}
