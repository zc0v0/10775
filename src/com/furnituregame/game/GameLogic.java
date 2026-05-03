package com.furnituregame.game;

import com.furnituregame.model.*;
import java.util.ArrayList;
import java.util.List;

public class GameLogic {
    private GameState gameState;
    private Wood currentWood;
    private List<Tool> availableTools;
    private Tool selectedTool;
    private int moveCount;
    private double precisionBonus;

    public GameLogic() {
        this.gameState = GameState.STARTED;
        this.precisionBonus = 1.0;
        this.moveCount = 0;
        initializeTools();
        initializeWood();
        this.gameState = GameState.IN_PROGRESS;
    }

    private void initializeTools() {
        availableTools = new ArrayList<>();
        availableTools.add(new Tool(ToolType.SMALL_ANGLE_CHISEL));
        availableTools.add(new Tool(ToolType.MEDIUM_ANGLE_CHISEL));
        availableTools.add(new Tool(ToolType.LARGE_ANGLE_CHISEL));
        availableTools.add(new Tool(ToolType.FINE_SANDPAPER));
        availableTools.add(new Tool(ToolType.ROUGH_SANDPAPER));
        selectedTool = availableTools.get(0);
    }

    private void initializeWood() {
        currentWood = new Wood(60.0, 40.0, 120.0);
        
        currentWood.addDefect(new WoodDefect(DefectType.KNOT, 15.0, 10.0));
        currentWood.addDefect(new WoodDefect(DefectType.KNOT, 45.0, 25.0));
        currentWood.addDefect(new WoodDefect(DefectType.CRACK, 25.0, 15.0));
        currentWood.addDefect(new WoodDefect(DefectType.CRACK, 50.0, 30.0));
    }

    public void performSanding() {
        if (gameState != GameState.IN_PROGRESS || selectedTool == null) {
            return;
        }

        if (!selectedTool.isUsable()) {
            return;
        }

        double precision = calculatePrecision();
        currentWood.sandWood(precision, selectedTool);
        selectedTool.useTool();
        moveCount++;

        applyDefectEffects();
        checkGameState();
    }

    public void repairDefect(WoodDefect defect) {
        if (gameState != GameState.IN_PROGRESS || selectedTool == null) {
            return;
        }

        if (!selectedTool.isUsable()) {
            return;
        }

        defect.repair(selectedTool);
        selectedTool.useTool();
        moveCount++;

        currentWood.applyStress(2.0);
        checkGameState();
    }

    private double calculatePrecision() {
        double basePrecision = 0.5 + Math.random() * 0.5;
        double toolBonus = selectedTool.getType().getPrecisionMultiplier();
        return basePrecision * toolBonus * precisionBonus;
    }

    private void applyDefectEffects() {
        for (WoodDefect defect : currentWood.getDefects()) {
            if (!defect.isRepaired()) {
                currentWood.applyStress(defect.getStressImpact() * 0.5);
            }
        }
    }

    private void checkGameState() {
        if (currentWood.isBroken()) {
            gameState = GameState.LOST;
        } else if (currentWood.isCompleted()) {
            gameState = GameState.WON;
        }
    }

    public void restartGame() {
        initializeWood();
        initializeTools();
        moveCount = 0;
        precisionBonus = 1.0;
        gameState = GameState.IN_PROGRESS;
    }

    public void pauseGame() {
        if (gameState == GameState.IN_PROGRESS) {
            gameState = GameState.PAUSED;
        }
    }

    public void resumeGame() {
        if (gameState == GameState.PAUSED) {
            gameState = GameState.IN_PROGRESS;
        }
    }

    public GameState getGameState() {
        return gameState;
    }

    public Wood getCurrentWood() {
        return currentWood;
    }

    public List<Tool> getAvailableTools() {
        return new ArrayList<>(availableTools);
    }

    public Tool getSelectedTool() {
        return selectedTool;
    }

    public void setSelectedTool(Tool selectedTool) {
        this.selectedTool = selectedTool;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public double getPrecisionBonus() {
        return precisionBonus;
    }

    public void setPrecisionBonus(double precisionBonus) {
        this.precisionBonus = precisionBonus;
    }
}
