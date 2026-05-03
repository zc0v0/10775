package com.furnituregame.game;

import com.furnituregame.model.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameLogic {
    private GameState gameState;
    private Wood currentWood;
    private List<Tool> availableTools;
    private Tool selectedTool;
    private int moveCount;
    private double precisionBonus;
    
    private Map<ItemType, Item> inventory;
    private int curvatureBoostRemaining;
    private double curvatureBoostMultiplier;
    private int stressBufferRemaining;
    private double stressBufferReduction;

    public GameLogic() {
        this.gameState = GameState.STARTED;
        this.precisionBonus = 1.0;
        this.moveCount = 0;
        this.curvatureBoostRemaining = 0;
        this.curvatureBoostMultiplier = 1.0;
        this.stressBufferRemaining = 0;
        this.stressBufferReduction = 0.0;
        
        initializeInventory();
        initializeTools();
        initializeWood();
        this.gameState = GameState.IN_PROGRESS;
    }

    private void initializeInventory() {
        inventory = new HashMap<>();
        inventory.put(ItemType.WOOD_SOFTENER, new Item(ItemType.WOOD_SOFTENER, 3));
        inventory.put(ItemType.PRECISION_BOOST, new Item(ItemType.PRECISION_BOOST, 2));
        inventory.put(ItemType.STRESS_BUFFER, new Item(ItemType.STRESS_BUFFER, 2));
        inventory.put(ItemType.TOOL_REPAIR_KIT, new Item(ItemType.TOOL_REPAIR_KIT, 2));
        inventory.put(ItemType.CURVATURE_BOOST, new Item(ItemType.CURVATURE_BOOST, 2));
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
        double originalStressIncrease = selectedTool.calculateStressIncrease(currentWood);
        double originalCurvatureGain = selectedTool.calculateCurvatureGain(currentWood);
        
        double actualStressIncrease = originalStressIncrease;
        if (stressBufferRemaining > 0) {
            actualStressIncrease *= (1.0 - stressBufferReduction);
            stressBufferRemaining--;
            if (stressBufferRemaining == 0) {
                stressBufferReduction = 0.0;
            }
        }
        
        double actualCurvatureGain = originalCurvatureGain;
        if (curvatureBoostRemaining > 0) {
            actualCurvatureGain *= curvatureBoostMultiplier;
            curvatureBoostRemaining--;
            if (curvatureBoostRemaining == 0) {
                curvatureBoostMultiplier = 1.0;
            }
        }
        
        currentWood.applyStress(actualStressIncrease);
        currentWood.setComfortCurvature(currentWood.getComfortCurvature() + actualCurvatureGain * precision);
        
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

        currentWood.applyStress(1.0);
        checkGameState();
    }

    public boolean useItem(ItemType itemType) {
        Item item = inventory.get(itemType);
        if (item == null || !item.isAvailable()) {
            return false;
        }

        boolean success = false;
        
        switch (itemType) {
            case WOOD_SOFTENER:
                if (currentWood.getCurrentStress() > 0) {
                    double reduction = item.getStressReduction();
                    double newStress = Math.max(0, currentWood.getCurrentStress() - reduction);
                    currentWood.setCurrentStress(newStress);
                    success = true;
                }
                break;
                
            case PRECISION_BOOST:
                curvatureBoostMultiplier = item.getCurvatureMultiplier();
                curvatureBoostRemaining = item.getCurvatureBoostDuration();
                success = true;
                break;
                
            case STRESS_BUFFER:
                stressBufferReduction = item.getStressReductionRatio();
                stressBufferRemaining = item.getStressBufferDuration();
                success = true;
                break;
                
            case TOOL_REPAIR_KIT:
                if (selectedTool != null && selectedTool.getDurability() < selectedTool.getMaxDurability()) {
                    selectedTool.repairTool();
                    success = true;
                }
                break;
                
            case CURVATURE_BOOST:
                double gain = item.getInstantCurvatureGain();
                currentWood.setComfortCurvature(currentWood.getComfortCurvature() + gain);
                checkGameState();
                success = true;
                break;
        }

        if (success) {
            item.useItem();
        }
        
        return success;
    }

    private double calculatePrecision() {
        double basePrecision = 0.7 + Math.random() * 0.3;
        double toolBonus = selectedTool.getType().getPrecisionMultiplier();
        return basePrecision * toolBonus * precisionBonus;
    }

    private void applyDefectEffects() {
        for (WoodDefect defect : currentWood.getDefects()) {
            if (!defect.isRepaired()) {
                currentWood.applyStress(defect.getStressImpact() * 0.3);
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

    public void addItem(ItemType itemType, int quantity) {
        Item item = inventory.get(itemType);
        if (item != null) {
            item.addQuantity(quantity);
        } else {
            inventory.put(itemType, new Item(itemType, quantity));
        }
    }

    public int getItemQuantity(ItemType itemType) {
        Item item = inventory.get(itemType);
        return item != null ? item.getQuantity() : 0;
    }

    public Item getItem(ItemType itemType) {
        return inventory.get(itemType);
    }

    public List<Item> getAvailableItems() {
        List<Item> items = new ArrayList<>();
        for (Item item : inventory.values()) {
            if (item.isAvailable()) {
                items.add(item);
            }
        }
        return items;
    }

    public int getCurvatureBoostRemaining() {
        return curvatureBoostRemaining;
    }

    public int getStressBufferRemaining() {
        return stressBufferRemaining;
    }

    public void restartGame() {
        initializeWood();
        initializeTools();
        initializeInventory();
        moveCount = 0;
        precisionBonus = 1.0;
        curvatureBoostRemaining = 0;
        curvatureBoostMultiplier = 1.0;
        stressBufferRemaining = 0;
        stressBufferReduction = 0.0;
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
