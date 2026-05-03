package com.furnituregame.model;

public enum ToolType {
    SMALL_ANGLE_CHISEL("小角度凿子", 15.0, 1.8, 0.6),
    MEDIUM_ANGLE_CHISEL("中角度凿子", 45.0, 1.5, 0.7),
    LARGE_ANGLE_CHISEL("大角度凿子", 75.0, 1.2, 0.85),
    FINE_SANDPAPER("细砂纸", 0.0, 2.0, 0.4),
    ROUGH_SANDPAPER("粗砂纸", 0.0, 1.0, 1.0);

    private final String name;
    private final double angle;
    private final double precisionMultiplier;
    private final double stressMultiplier;

    ToolType(String name, double angle, double precisionMultiplier, double stressMultiplier) {
        this.name = name;
        this.angle = angle;
        this.precisionMultiplier = precisionMultiplier;
        this.stressMultiplier = stressMultiplier;
    }

    public String getName() {
        return name;
    }

    public double getAngle() {
        return angle;
    }

    public double getPrecisionMultiplier() {
        return precisionMultiplier;
    }

    public double getStressMultiplier() {
        return stressMultiplier;
    }
}
