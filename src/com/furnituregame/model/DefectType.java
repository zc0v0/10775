package com.furnituregame.model;

public enum DefectType {
    KNOT("树结", 2.5, 1.8),
    CRACK("开裂木纹", 1.8, 2.5);

    private final String name;
    private final double stressMultiplier;
    private final double curvaturePenalty;

    DefectType(String name, double stressMultiplier, double curvaturePenalty) {
        this.name = name;
        this.stressMultiplier = stressMultiplier;
        this.curvaturePenalty = curvaturePenalty;
    }

    public String getName() {
        return name;
    }

    public double getStressMultiplier() {
        return stressMultiplier;
    }

    public double getCurvaturePenalty() {
        return curvaturePenalty;
    }
}
