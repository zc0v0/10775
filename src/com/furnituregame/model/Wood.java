package com.furnituregame.model;

import java.util.ArrayList;
import java.util.List;

public class Wood {
    private double stressLimit;
    private double currentStress;
    private double sandingPrecision;
    private double comfortCurvature;
    private double targetCurvature;
    private List<WoodDefect> defects;
    private boolean isBroken;
    private boolean isCompleted;
    private double width;
    private double height;
    private double length;

    public Wood(double width, double height, double length) {
        this.width = width;
        this.height = height;
        this.length = length;
        this.stressLimit = 100.0;
        this.currentStress = 0.0;
        this.sandingPrecision = 1.0;
        this.comfortCurvature = 0.0;
        this.targetCurvature = 95.0;
        this.defects = new ArrayList<>();
        this.isBroken = false;
        this.isCompleted = false;
    }

    public void addDefect(WoodDefect defect) {
        defects.add(defect);
    }

    public void removeDefect(WoodDefect defect) {
        defects.remove(defect);
    }

    public boolean hasDefects() {
        return !defects.isEmpty();
    }

    public void applyStress(double stressAmount) {
        currentStress += stressAmount;
        if (currentStress >= stressLimit) {
            isBroken = true;
        }
    }

    public void sandWood(double precision, Tool tool) {
        if (isBroken || isCompleted) return;

        double stressIncrease = tool.calculateStressIncrease(this);
        applyStress(stressIncrease);

        if (!isBroken) {
            sandingPrecision = Math.max(sandingPrecision, precision);
            comfortCurvature += tool.calculateCurvatureGain(this) * precision;
            comfortCurvature = Math.min(comfortCurvature, targetCurvature);

            checkCompletion();
        }
    }

    private void checkCompletion() {
        if (comfortCurvature >= targetCurvature && !hasDefects()) {
            isCompleted = true;
        }
    }

    public double getStressLimit() {
        return stressLimit;
    }

    public double getCurrentStress() {
        return currentStress;
    }

    public double getSandingPrecision() {
        return sandingPrecision;
    }

    public double getComfortCurvature() {
        return comfortCurvature;
    }

    public double getTargetCurvature() {
        return targetCurvature;
    }

    public List<WoodDefect> getDefects() {
        return new ArrayList<>(defects);
    }

    public boolean isBroken() {
        return isBroken;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getLength() {
        return length;
    }

    public void setCurrentStress(double currentStress) {
        this.currentStress = currentStress;
    }

    public void setComfortCurvature(double comfortCurvature) {
        this.comfortCurvature = comfortCurvature;
        checkCompletion();
    }
}
