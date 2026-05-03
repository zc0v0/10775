package com.furnituregame.ui;

import com.furnituregame.game.GameLogic;
import com.furnituregame.model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.List;

public class GamePanel extends JPanel {
    private GameLogic gameLogic;
    private static final int WOOD_X = 100;
    private static final int WOOD_Y = 100;
    private static final int WOOD_WIDTH = 400;
    private static final int WOOD_HEIGHT = 200;

    public GamePanel(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        setPreferredSize(new Dimension(800, 600));
        setBackground(new Color(240, 230, 210));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawWood(g2d);
        drawDefects(g2d);
        drawStatusBars(g2d);
        drawTools(g2d);
        drawGameInfo(g2d);
    }

    private void drawWood(Graphics2D g2d) {
        Wood wood = gameLogic.getCurrentWood();
        if (wood == null) return;

        double curvature = wood.getComfortCurvature() / wood.getTargetCurvature();
        int curveOffset = (int) (curvature * 30);

        GeneralPath woodShape = new GeneralPath();
        woodShape.moveTo(WOOD_X, WOOD_Y);
        
        int controlX1 = WOOD_X + WOOD_WIDTH / 2;
        int controlY1 = WOOD_Y - curveOffset;
        woodShape.quadTo(controlX1, controlY1, WOOD_X + WOOD_WIDTH, WOOD_Y);
        
        woodShape.lineTo(WOOD_X + WOOD_WIDTH, WOOD_Y + WOOD_HEIGHT);
        
        int controlX2 = WOOD_X + WOOD_WIDTH / 2;
        int controlY2 = WOOD_Y + WOOD_HEIGHT + curveOffset;
        woodShape.quadTo(controlX2, controlY2, WOOD_X, WOOD_Y + WOOD_HEIGHT);
        
        woodShape.closePath();

        if (wood.isBroken()) {
            g2d.setColor(new Color(139, 90, 43));
        } else if (wood.isCompleted()) {
            g2d.setColor(new Color(205, 133, 63));
        } else {
            g2d.setColor(new Color(222, 184, 135));
        }
        g2d.fill(woodShape);

        g2d.setColor(new Color(160, 120, 80));
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(woodShape);

        drawWoodGrain(g2d, curvature);
    }

    private void drawWoodGrain(Graphics2D g2d, double curvature) {
        g2d.setColor(new Color(180, 140, 100, 100));
        g2d.setStroke(new BasicStroke(1));

        for (int i = 0; i < 8; i++) {
            int y = WOOD_Y + 20 + i * 22;
            int curveAmount = (int) (curvature * 15 * (i % 2 == 0 ? 1 : -1));
            
            GeneralPath grain = new GeneralPath();
            grain.moveTo(WOOD_X + 10, y);
            grain.quadTo(WOOD_X + WOOD_WIDTH / 2, y + curveAmount, WOOD_X + WOOD_WIDTH - 10, y);
            g2d.draw(grain);
        }
    }

    private void drawDefects(Graphics2D g2d) {
        Wood wood = gameLogic.getCurrentWood();
        if (wood == null) return;

        List<WoodDefect> defects = wood.getDefects();
        for (WoodDefect defect : defects) {
            if (defect.isRepaired()) {
                drawRepairedDefect(g2d, defect);
            } else {
                drawActiveDefect(g2d, defect);
            }
        }
    }

    private void drawActiveDefect(Graphics2D g2d, WoodDefect defect) {
        int x = WOOD_X + (int) (defect.getPositionX() / 60.0 * WOOD_WIDTH);
        int y = WOOD_Y + (int) (defect.getPositionY() / 40.0 * WOOD_HEIGHT);
        int size = (int) defect.getSize();

        if (defect.getType() == DefectType.KNOT) {
            g2d.setColor(new Color(101, 67, 33));
            g2d.fill(new Ellipse2D.Double(x - size/2, y - size/2, size, size));
            
            g2d.setColor(new Color(139, 69, 19));
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(new Ellipse2D.Double(x - size/2, y - size/2, size, size));
            
            g2d.setColor(new Color(70, 40, 20));
            g2d.fill(new Ellipse2D.Double(x - size/4, y - size/4, size/2, size/2));
        } else if (defect.getType() == DefectType.CRACK) {
            g2d.setColor(new Color(70, 40, 20));
            g2d.setStroke(new BasicStroke(3));
            
            GeneralPath crack = new GeneralPath();
            crack.moveTo(x - size, y - size/2);
            crack.lineTo(x, y);
            crack.lineTo(x + size/2, y + size/3);
            crack.lineTo(x + size, y + size/2);
            g2d.draw(crack);
            
            g2d.setStroke(new BasicStroke(1));
            g2d.setColor(new Color(50, 30, 10));
            GeneralPath subCrack1 = new GeneralPath();
            subCrack1.moveTo(x, y);
            subCrack1.lineTo(x + size/3, y - size/3);
            g2d.draw(subCrack1);
        }

        drawDefectProgressBar(g2d, defect, x, y - size - 10);
    }

    private void drawRepairedDefect(Graphics2D g2d, WoodDefect defect) {
        int x = WOOD_X + (int) (defect.getPositionX() / 60.0 * WOOD_WIDTH);
        int y = WOOD_Y + (int) (defect.getPositionY() / 40.0 * WOOD_HEIGHT);
        int size = (int) defect.getSize();

        g2d.setColor(new Color(200, 170, 130, 180));
        if (defect.getType() == DefectType.KNOT) {
            g2d.fill(new Ellipse2D.Double(x - size/2, y - size/2, size, size));
        } else {
            g2d.fill(new Rectangle2D.Double(x - size, y - size/4, size*2, size/2));
        }

        g2d.setColor(new Color(0, 150, 0));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("✓", x - 5, y + 5);
    }

    private void drawDefectProgressBar(Graphics2D g2d, WoodDefect defect, int x, int y) {
        int barWidth = 40;
        int barHeight = 6;
        
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillRect(x - barWidth/2, y, barWidth, barHeight);
        
        double progress = defect.getRepairPercentage() / 100.0;
        if (defect.getType() == DefectType.KNOT) {
            g2d.setColor(new Color(255, 140, 0));
        } else {
            g2d.setColor(new Color(70, 130, 180));
        }
        g2d.fillRect(x - barWidth/2, y, (int) (barWidth * progress), barHeight);
        
        g2d.setColor(Color.BLACK);
        g2d.drawRect(x - barWidth/2, y, barWidth, barHeight);
    }

    private void drawStatusBars(Graphics2D g2d) {
        Wood wood = gameLogic.getCurrentWood();
        if (wood == null) return;

        int barX = 50;
        int barY = 350;
        int barWidth = 300;
        int barHeight = 30;
        int spacing = 50;

        drawStressBar(g2d, wood, barX, barY, barWidth, barHeight);
        drawCurvatureBar(g2d, wood, barX, barY + spacing, barWidth, barHeight);
    }

    private void drawStressBar(Graphics2D g2d, Wood wood, int x, int y, int width, int height) {
        double stressRatio = wood.getCurrentStress() / wood.getStressLimit();
        
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.fillRect(x, y, width, height);
        
        Color stressColor;
        if (stressRatio < 0.5) {
            stressColor = new Color(34, 139, 34);
        } else if (stressRatio < 0.8) {
            stressColor = new Color(255, 165, 0);
        } else {
            stressColor = new Color(220, 20, 60);
        }
        g2d.setColor(stressColor);
        g2d.fillRect(x, y, (int) (width * Math.min(stressRatio, 1.0)), height);
        
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, y, width, height);
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        String stressText = String.format("木材应力极限: %.1f/%.1f", 
            wood.getCurrentStress(), wood.getStressLimit());
        g2d.drawString(stressText, x, y - 10);
    }

    private void drawCurvatureBar(Graphics2D g2d, Wood wood, int x, int y, int width, int height) {
        double curvatureRatio = wood.getComfortCurvature() / wood.getTargetCurvature();
        
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.fillRect(x, y, width, height);
        
        g2d.setColor(new Color(100, 149, 237));
        g2d.fillRect(x, y, (int) (width * Math.min(curvatureRatio, 1.0)), height);
        
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, y, width, height);
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        String curvatureText = String.format("舒适曲率: %.1f/%.1f (目标)", 
            wood.getComfortCurvature(), wood.getTargetCurvature());
        g2d.drawString(curvatureText, x, y - 10);
    }

    private void drawTools(Graphics2D g2d) {
        List<Tool> tools = gameLogic.getAvailableTools();
        Tool selectedTool = gameLogic.getSelectedTool();
        
        int startX = 50;
        int startY = 450;
        int toolWidth = 120;
        int toolHeight = 80;
        int spacing = 20;

        for (int i = 0; i < tools.size(); i++) {
            Tool tool = tools.get(i);
            int x = startX + i * (toolWidth + spacing);
            int y = startY;

            boolean isSelected = selectedTool != null && selectedTool.getType() == tool.getType();
            
            if (isSelected) {
                g2d.setColor(new Color(255, 215, 0));
                g2d.fillRect(x - 2, y - 2, toolWidth + 4, toolHeight + 4);
            }

            if (!tool.isUsable()) {
                g2d.setColor(new Color(200, 200, 200));
            } else if (tool.getType().getAngle() > 0) {
                g2d.setColor(new Color(160, 82, 45));
            } else {
                g2d.setColor(new Color(192, 192, 192));
            }
            g2d.fillRect(x, y, toolWidth, toolHeight);

            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRect(x, y, toolWidth, toolHeight);

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            String toolName = tool.getName();
            if (toolName.length() > 8) {
                toolName = toolName.substring(0, 8) + "...";
            }
            g2d.drawString(toolName, x + 10, y + 25);

            if (tool.getAngle() > 0) {
                g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
                g2d.drawString("角度: " + (int)tool.getAngle() + "°", x + 10, y + 45);
            }

            int durabilityWidth = toolWidth - 20;
            int durabilityHeight = 8;
            int durabilityX = x + 10;
            int durabilityY = y + 60;

            g2d.setColor(Color.DARK_GRAY);
            g2d.fillRect(durabilityX, durabilityY, durabilityWidth, durabilityHeight);

            double durabilityRatio = tool.getDurability() / tool.getMaxDurability();
            if (durabilityRatio > 0.5) {
                g2d.setColor(new Color(34, 139, 34));
            } else if (durabilityRatio > 0.2) {
                g2d.setColor(new Color(255, 165, 0));
            } else {
                g2d.setColor(new Color(220, 20, 60));
            }
            g2d.fillRect(durabilityX, durabilityY, (int) (durabilityWidth * durabilityRatio), durabilityHeight);

            g2d.setColor(Color.BLACK);
            g2d.drawRect(durabilityX, durabilityY, durabilityWidth, durabilityHeight);
        }
    }

    private void drawGameInfo(Graphics2D g2d) {
        int x = 550;
        int y = 100;

        g2d.setColor(new Color(245, 235, 220));
        g2d.fillRect(x, y, 220, 200);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, y, 220, 200);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.setColor(new Color(139, 69, 19));
        g2d.drawString("游戏信息", x + 20, y + 30);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2d.setColor(Color.BLACK);
        g2d.drawString("操作次数: " + gameLogic.getMoveCount(), x + 20, y + 60);
        
        Tool selectedTool = gameLogic.getSelectedTool();
        String toolName = selectedTool != null ? selectedTool.getName() : "无";
        g2d.drawString("当前工具: " + toolName, x + 20, y + 85);

        Wood wood = gameLogic.getCurrentWood();
        if (wood != null) {
            int defectCount = (int) wood.getDefects().stream().filter(d -> !d.isRepaired()).count();
            g2d.drawString("剩余缺陷: " + defectCount, x + 20, y + 110);

            String precisionText = String.format("打磨精度: %.1f", wood.getSandingPrecision());
            g2d.drawString(precisionText, x + 20, y + 135);
        }

        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        switch (gameLogic.getGameState()) {
            case IN_PROGRESS:
                g2d.setColor(new Color(0, 100, 0));
                g2d.drawString("状态: 进行中", x + 20, y + 170);
                break;
            case WON:
                g2d.setColor(new Color(0, 150, 0));
                g2d.drawString("状态: 恭喜完成!", x + 20, y + 170);
                break;
            case LOST:
                g2d.setColor(new Color(200, 0, 0));
                g2d.drawString("状态: 木材崩断!", x + 20, y + 170);
                break;
            default:
                g2d.setColor(Color.GRAY);
                g2d.drawString("状态: " + gameLogic.getGameState(), x + 20, y + 170);
        }

        drawLegend(g2d, x, y + 220);
    }

    private void drawLegend(Graphics2D g2d, int x, int y) {
        g2d.setColor(new Color(245, 235, 220));
        g2d.fillRect(x, y, 220, 100);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, y, 220, 100);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.setColor(new Color(139, 69, 19));
        g2d.drawString("图例", x + 20, y + 25);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.setColor(Color.BLACK);

        g2d.setColor(new Color(101, 67, 33));
        g2d.fillOval(x + 20, y + 38, 12, 12);
        g2d.setColor(Color.BLACK);
        g2d.drawString("- 树结 (中/大角度凿子有效)", x + 40, y + 48);

        g2d.setColor(new Color(70, 40, 20));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(x + 20, y + 65, x + 32, y + 65);
        g2d.setColor(Color.BLACK);
        g2d.drawString("- 开裂木纹 (小角度/细砂纸有效)", x + 40, y + 72);

        g2d.setColor(new Color(255, 215, 0));
        g2d.fillRect(x + 20, y + 80, 12, 12);
        g2d.setColor(Color.BLACK);
        g2d.drawString("- 已选中工具", x + 40, y + 90);
    }

    public void updateGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        repaint();
    }
}
