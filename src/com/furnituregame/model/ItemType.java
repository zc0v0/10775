package com.furnituregame.model;

public enum ItemType {
    WOOD_SOFTENER(
        "木材软化剂",
        "🌿",
        "立即减少当前应力值",
        15.0,
        0.0,
        0.0,
        0,
        0
    ),
    PRECISION_BOOST(
        "精准润饰",
        "✨",
        "接下来3次打磨曲率增益翻倍",
        0.0,
        2.0,
        0.0,
        3,
        0
    ),
    STRESS_BUFFER(
        "减压缓冲",
        "🛡️",
        "接下来5次打磨应力减少50%",
        0.0,
        0.0,
        0.5,
        0,
        5
    ),
    TOOL_REPAIR_KIT(
        "工具修复剂",
        "🔧",
        "恢复当前选中工具的耐用度",
        0.0,
        0.0,
        0.0,
        0,
        0
    ),
    CURVATURE_BOOST(
        "曲率增幅",
        "🎯",
        "立即增加舒适度曲率",
        0.0,
        0.0,
        0.0,
        0,
        0
    );

    private final String name;
    private final String icon;
    private final String description;
    private final double stressReduction;
    private final double curvatureMultiplier;
    private final double stressReductionRatio;
    private final int curvatureBoostDuration;
    private final int stressBufferDuration;
    private final double instantCurvatureGain;

    ItemType(String name, String icon, String description, 
             double stressReduction, double curvatureMultiplier, 
             double stressReductionRatio, int curvatureBoostDuration, 
             int stressBufferDuration) {
        this.name = name;
        this.icon = icon;
        this.description = description;
        this.stressReduction = stressReduction;
        this.curvatureMultiplier = curvatureMultiplier;
        this.stressReductionRatio = stressReductionRatio;
        this.curvatureBoostDuration = curvatureBoostDuration;
        this.stressBufferDuration = stressBufferDuration;
        this.instantCurvatureGain = 10.0;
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

    public double getStressReduction() {
        return stressReduction;
    }

    public double getCurvatureMultiplier() {
        return curvatureMultiplier;
    }

    public double getStressReductionRatio() {
        return stressReductionRatio;
    }

    public int getCurvatureBoostDuration() {
        return curvatureBoostDuration;
    }

    public int getStressBufferDuration() {
        return stressBufferDuration;
    }

    public double getInstantCurvatureGain() {
        return instantCurvatureGain;
    }
}
