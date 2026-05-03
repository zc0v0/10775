package com.furnituregame.ui;

import com.furnituregame.game.GameLogic;
import com.furnituregame.game.GameState;
import com.furnituregame.model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel {
    private GameLogic gameLogic;
    private static final int WOOD_X = 100;
    private static final int WOOD_Y = 80;
    private static final int WOOD_WIDTH = 400;
    private static final int WOOD_HEIGHT = 200;
    
    private static final int ITEM_START_X = 50;
    private static final int ITEM_START_Y = 560;
    private static final int ITEM_WIDTH = 100;
    private static final int ITEM_HEIGHT = 60;
    private static final int ITEM_SPACING = 12;
    
    private List<Particle> particles;
    private Random random;
    private boolean showSandAnimation;
    private int sandAnimationFrame;
    private boolean stressWarning;
    private int stressWarningFrame;
    private BufferedImage woodTexture;
    private BufferedImage chairImage;

    private static final Color COLOR_BG_LIGHT = new Color(248, 244, 235);
    private static final Color COLOR_BG_DARK = new Color(235, 225, 210);
    private static final Color COLOR_WOOD_LIGHT = new Color(222, 184, 135);
    private static final Color COLOR_WOOD_DARK = new Color(180, 140, 100);
    private static final Color COLOR_WOOD_HIGHLIGHT = new Color(240, 210, 170);
    private static final Color COLOR_STRESS_GOOD = new Color(46, 204, 113);
    private static final Color COLOR_STRESS_MEDIUM = new Color(243, 156, 18);
    private static final Color COLOR_STRESS_DANGER = new Color(231, 76, 60);
    private static final Color COLOR_CURVATURE = new Color(52, 152, 219);
    private static final Color COLOR_TOOL_CHISEL = new Color(139, 90, 43);
    private static final Color COLOR_TOOL_SANDPAPER = new Color(189, 189, 189);
    private static final Color COLOR_KNOT = new Color(101, 67, 33);
    private static final Color COLOR_CRACK = new Color(50, 30, 15);

    public GamePanel(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        this.particles = new ArrayList<>();
        this.random = new Random();
        this.showSandAnimation = false;
        this.sandAnimationFrame = 0;
        this.stressWarning = false;
        this.stressWarningFrame = 0;
        
        setPreferredSize(new Dimension(900, 680));
        setBackground(COLOR_BG_LIGHT);
        
        generateWoodTexture();
        generateChairImage();
        
        Timer animationTimer = new Timer(30, e -> updateAnimations());
        animationTimer.start();
    }

    private void generateWoodTexture() {
        woodTexture = new BufferedImage(WOOD_WIDTH, WOOD_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = woodTexture.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(COLOR_WOOD_LIGHT);
        g2d.fillRect(0, 0, WOOD_WIDTH, WOOD_HEIGHT);
        
        for (int i = 0; i < 12; i++) {
            int y = i * 17 + 5;
            float alpha = 0.15f + random.nextFloat() * 0.2f;
            g2d.setColor(new Color(COLOR_WOOD_DARK.getRed()/255f, 
                                     COLOR_WOOD_DARK.getGreen()/255f, 
                                     COLOR_WOOD_DARK.getBlue()/255f, 
                                     alpha));
            g2d.setStroke(new BasicStroke(2 + random.nextInt(3)));
            GeneralPath grain = new GeneralPath();
            grain.moveTo(0, y);
            for (int x = 0; x < WOOD_WIDTH; x += 20) {
                int offset = (int) (Math.sin(x * 0.05 + i) * 5);
                grain.lineTo(x, y + offset);
            }
            g2d.draw(grain);
        }
        
        g2d.dispose();
    }

    private void generateChairImage() {
        chairImage = new BufferedImage(300, 250, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = chairImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(new Color(205, 133, 63));
        GeneralPath chairBack = new GeneralPath();
        chairBack.moveTo(50, 200);
        chairBack.curveTo(50, 100, 80, 50, 150, 30);
        chairBack.curveTo(220, 50, 250, 100, 250, 200);
        chairBack.closePath();
        g2d.fill(chairBack);
        
        g2d.setColor(new Color(180, 120, 60));
        GeneralPath chairSeat = new GeneralPath();
        chairSeat.moveTo(40, 200);
        chairSeat.curveTo(100, 180, 200, 180, 260, 200);
        chairSeat.lineTo(280, 230);
        chairSeat.curveTo(200, 240, 100, 240, 20, 230);
        chairSeat.closePath();
        g2d.fill(chairSeat);
        
        g2d.setColor(new Color(139, 69, 19));
        g2d.fillRect(50, 220, 15, 30);
        g2d.fillRect(235, 220, 15, 30);
        g2d.fillRect(80, 225, 12, 25);
        g2d.fillRect(208, 225, 12, 25);
        
        g2d.setColor(new Color(160, 100, 50, 100));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i < 5; i++) {
            int y = 60 + i * 35;
            GeneralPath decoration = new GeneralPath();
            decoration.moveTo(70, y);
            decoration.curveTo(150, y - 10, 230, y, 230, y);
            g2d.draw(decoration);
        }
        
        g2d.setColor(new Color(255, 215, 0, 50));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(10, 10, 280, 230, 20, 20);
        
        g2d.dispose();
    }

    private void updateAnimations() {
        if (showSandAnimation) {
            sandAnimationFrame++;
            if (sandAnimationFrame > 20) {
                showSandAnimation = false;
                sandAnimationFrame = 0;
            }
            
            for (int i = 0; i < 3; i++) {
                int x = WOOD_X + random.nextInt(WOOD_WIDTH);
                int y = WOOD_Y + WOOD_HEIGHT / 2 + random.nextInt(30) - 15;
                particles.add(new Particle(x, y, random));
            }
        }
        
        List<Particle> toRemove = new ArrayList<>();
        for (Particle p : particles) {
            p.update();
            if (p.life <= 0) {
                toRemove.add(p);
            }
        }
        particles.removeAll(toRemove);
        
        Wood wood = gameLogic.getCurrentWood();
        if (wood != null && wood.getCurrentStress() > 70) {
            stressWarning = true;
            stressWarningFrame++;
        } else {
            stressWarning = false;
            stressWarningFrame = 0;
        }
        
        repaint();
    }

    public void triggerSandAnimation() {
        showSandAnimation = true;
        sandAnimationFrame = 0;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        drawBackground(g2d);
        
        if (gameLogic.getGameState() == GameState.WON) {
            drawVictoryScreen(g2d);
        } else {
            drawWood(g2d);
            drawDefects(g2d);
            drawParticles(g2d);
            drawStatusBars(g2d);
            drawTools(g2d);
            drawItems(g2d);
            drawGameInfo(g2d);
            drawActiveBuffs(g2d);
        }
    }

    private void drawBackground(Graphics2D g2d) {
        GradientPaint bgGradient = new GradientPaint(
            0, 0, COLOR_BG_LIGHT,
            0, getHeight(), COLOR_BG_DARK
        );
        g2d.setPaint(bgGradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        g2d.setColor(new Color(200, 190, 170, 50));
        for (int i = 0; i < 20; i++) {
            int x = (i * 47) % getWidth();
            int y = (i * 31) % getHeight();
            g2d.fillOval(x, y, 3, 3);
        }
    }

    private void drawWood(Graphics2D g2d) {
        Wood wood = gameLogic.getCurrentWood();
        if (wood == null) return;

        double curvature = wood.getComfortCurvature() / wood.getTargetCurvature();
        int curveOffset = (int) (curvature * 40);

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

        drawShadow(g2d, woodShape, 10);

        Color woodColor;
        if (wood.isBroken()) {
            woodColor = new Color(100, 70, 40);
        } else if (wood.isCompleted()) {
            woodColor = new Color(205, 133, 63);
        } else {
            float progress = (float) curvature;
            woodColor = interpolateColor(COLOR_WOOD_LIGHT, new Color(210, 150, 90), progress);
        }
        
        GradientPaint woodGradient = new GradientPaint(
            WOOD_X, WOOD_Y, woodColor,
            WOOD_X + WOOD_WIDTH, WOOD_Y + WOOD_HEIGHT, 
            darkerColor(woodColor, 0.85f)
        );
        g2d.setPaint(woodGradient);
        g2d.fill(woodShape);

        drawWoodGrain(g2d, woodShape, curvature);

        g2d.setColor(new Color(120, 80, 40));
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(woodShape);

        drawWoodHighlight(g2d, woodShape);

        if (wood.isBroken()) {
            drawBrokenEffect(g2d);
        }
    }

    private void drawWoodGrain(Graphics2D g2d, Shape clip, double curvature) {
        Shape oldClip = g2d.getClip();
        g2d.clip(clip);
        
        for (int i = 0; i < 10; i++) {
            int y = WOOD_Y + 15 + i * 20;
            float alpha = 0.1f + (i % 2) * 0.08f;
            g2d.setColor(new Color(COLOR_WOOD_DARK.getRed()/255f, 
                                     COLOR_WOOD_DARK.getGreen()/255f, 
                                     COLOR_WOOD_DARK.getBlue()/255f, 
                                     alpha));
            g2d.setStroke(new BasicStroke(1.5f));
            
            GeneralPath grain = new GeneralPath();
            grain.moveTo(WOOD_X + 10, y);
            
            for (int x = WOOD_X + 10; x < WOOD_X + WOOD_WIDTH - 10; x += 30) {
                int curveAmount = (int) (curvature * 8 * (i % 2 == 0 ? 1 : -1));
                int waveOffset = (int) (Math.sin(x * 0.03) * 3);
                grain.quadTo(x + 15, y + curveAmount + waveOffset, x + 30, y);
            }
            g2d.draw(grain);
        }
        
        g2d.setClip(oldClip);
    }

    private void drawWoodHighlight(Graphics2D g2d, Shape woodShape) {
        Shape oldClip = g2d.getClip();
        g2d.clip(woodShape);
        
        GradientPaint highlight = new GradientPaint(
            WOOD_X, WOOD_Y, new Color(255, 255, 255, 40),
            WOOD_X + WOOD_WIDTH / 2, WOOD_Y + WOOD_HEIGHT / 3,
            new Color(255, 255, 255, 0)
        );
        g2d.setPaint(highlight);
        g2d.fillRect(WOOD_X, WOOD_Y, WOOD_WIDTH, WOOD_HEIGHT);
        
        g2d.setClip(oldClip);
    }

    private void drawShadow(Graphics2D g2d, Shape shape, int offset) {
        AffineTransform oldTransform = g2d.getTransform();
        g2d.translate(offset, offset);
        
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fill(shape);
        
        g2d.setTransform(oldTransform);
    }

    private void drawBrokenEffect(Graphics2D g2d) {
        g2d.setColor(new Color(70, 40, 20));
        g2d.setStroke(new BasicStroke(4));
        
        Random rand = new Random(12345);
        for (int i = 0; i < 5; i++) {
            int startX = WOOD_X + rand.nextInt(WOOD_WIDTH);
            int startY = WOOD_Y + rand.nextInt(WOOD_HEIGHT);
            
            GeneralPath crack = new GeneralPath();
            crack.moveTo(startX, startY);
            
            int x = startX;
            int y = startY;
            for (int j = 0; j < 5; j++) {
                x += rand.nextInt(40) - 20;
                y += rand.nextInt(30) - 15;
                x = Math.max(WOOD_X, Math.min(WOOD_X + WOOD_WIDTH, x));
                y = Math.max(WOOD_Y, Math.min(WOOD_Y + WOOD_HEIGHT, y));
                crack.lineTo(x, y);
            }
            
            g2d.draw(crack);
        }
        
        if (stressWarningFrame % 10 < 5) {
            g2d.setColor(new Color(255, 0, 0, 50));
            g2d.fillRect(WOOD_X, WOOD_Y, WOOD_WIDTH, WOOD_HEIGHT);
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
            drawKnot(g2d, x, y, size);
        } else if (defect.getType() == DefectType.CRACK) {
            drawCrack(g2d, x, y, size);
        }

        drawDefectProgressBar(g2d, defect, x, y - size - 15);
    }

    private void drawKnot(Graphics2D g2d, int x, int y, int size) {
        GradientPaint knotGradient = new GradientPaint(
            x - size/2, y - size/2, COLOR_KNOT,
            x + size/2, y + size/2, new Color(70, 40, 20)
        );
        g2d.setPaint(knotGradient);
        g2d.fill(new Ellipse2D.Double(x - size/2, y - size/2, size, size));
        
        g2d.setColor(new Color(139, 69, 19));
        g2d.setStroke(new BasicStroke(2));
        g2d.draw(new Ellipse2D.Double(x - size/2, y - size/2, size, size));
        
        GradientPaint innerGradient = new GradientPaint(
            x - size/4, y - size/4, new Color(80, 50, 25),
            x + size/4, y + size/4, new Color(50, 30, 15)
        );
        g2d.setPaint(innerGradient);
        g2d.fill(new Ellipse2D.Double(x - size/4, y - size/4, size/2, size/2));
        
        g2d.setColor(new Color(255, 255, 255, 30));
        g2d.fill(new Ellipse2D.Double(x - size/3, y - size/3, size/4, size/4));
    }

    private void drawCrack(Graphics2D g2d, int x, int y, int size) {
        g2d.setColor(COLOR_CRACK);
        g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        GeneralPath crack = new GeneralPath();
        crack.moveTo(x - size, y - size/2);
        crack.lineTo(x - size/2, y - size/4);
        crack.lineTo(x, y);
        crack.lineTo(x + size/3, y + size/4);
        crack.lineTo(x + size/2, y + size/3);
        crack.lineTo(x + size, y + size/2);
        g2d.draw(crack);
        
        g2d.setStroke(new BasicStroke(2));
        g2d.setColor(new Color(80, 50, 30, 150));
        
        GeneralPath subCrack1 = new GeneralPath();
        subCrack1.moveTo(x, y);
        subCrack1.lineTo(x + size/3, y - size/3);
        subCrack1.lineTo(x + size/2, y - size/2);
        g2d.draw(subCrack1);
        
        GeneralPath subCrack2 = new GeneralPath();
        subCrack2.moveTo(x - size/2, y - size/4);
        subCrack2.lineTo(x - size/3, y + size/4);
        g2d.draw(subCrack2);
    }

    private void drawRepairedDefect(Graphics2D g2d, WoodDefect defect) {
        int x = WOOD_X + (int) (defect.getPositionX() / 60.0 * WOOD_WIDTH);
        int y = WOOD_Y + (int) (defect.getPositionY() / 40.0 * WOOD_HEIGHT);
        int size = (int) defect.getSize();

        g2d.setColor(new Color(200, 170, 130, 120));
        if (defect.getType() == DefectType.KNOT) {
            g2d.fill(new Ellipse2D.Double(x - size/2, y - size/2, size, size));
            g2d.setColor(new Color(180, 150, 110, 150));
            g2d.setStroke(new BasicStroke(1));
            g2d.draw(new Ellipse2D.Double(x - size/2, y - size/2, size, size));
        } else {
            g2d.fill(new Rectangle2D.Double(x - size, y - size/4, size*2, size/2));
            g2d.setColor(new Color(180, 150, 110, 150));
            g2d.setStroke(new BasicStroke(1));
            g2d.draw(new Rectangle2D.Double(x - size, y - size/4, size*2, size/2));
        }

        g2d.setColor(new Color(0, 180, 0));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.drawString("✓", x - 7, y + 6);
    }

    private void drawDefectProgressBar(Graphics2D g2d, WoodDefect defect, int x, int y) {
        int barWidth = 50;
        int barHeight = 8;
        
        g2d.setColor(new Color(80, 80, 80));
        g2d.fillRoundRect(x - barWidth/2, y, barWidth, barHeight, 4, 4);
        
        double progress = defect.getRepairPercentage() / 100.0;
        
        Color barColor;
        if (defect.getType() == DefectType.KNOT) {
            barColor = COLOR_STRESS_MEDIUM;
        } else {
            barColor = COLOR_CURVATURE;
        }
        
        GradientPaint progressGradient = new GradientPaint(
            x - barWidth/2, y, barColor,
            x - barWidth/2, y + barHeight, darkerColor(barColor, 0.8f)
        );
        g2d.setPaint(progressGradient);
        g2d.fillRoundRect(x - barWidth/2, y, (int) (barWidth * progress), barHeight, 4, 4);
        
        g2d.setColor(new Color(50, 50, 50));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRoundRect(x - barWidth/2, y, barWidth, barHeight, 4, 4);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 10));
        String progressText = (int)defect.getRepairPercentage() + "%";
        FontMetrics fm = g2d.getFontMetrics();
        int textX = x - fm.stringWidth(progressText)/2;
        g2d.drawString(progressText, textX, y + barHeight - 1);
    }

    private void drawStatusBars(Graphics2D g2d) {
        Wood wood = gameLogic.getCurrentWood();
        if (wood == null) return;

        int barX = 50;
        int barY = 320;
        int barWidth = 380;
        int barHeight = 35;
        int spacing = 55;

        drawStressBar(g2d, wood, barX, barY, barWidth, barHeight);
        drawCurvatureBar(g2d, wood, barX, barY + spacing, barWidth, barHeight);
    }

    private void drawStressBar(Graphics2D g2d, Wood wood, int x, int y, int width, int height) {
        double stressRatio = wood.getCurrentStress() / wood.getStressLimit();
        
        g2d.setColor(new Color(220, 220, 220));
        g2d.fillRoundRect(x, y, width, height, 10, 10);
        
        Color stressColor;
        if (stressRatio < 0.5) {
            stressColor = COLOR_STRESS_GOOD;
        } else if (stressRatio < 0.8) {
            stressColor = COLOR_STRESS_MEDIUM;
        } else {
            stressColor = COLOR_STRESS_DANGER;
        }
        
        if (stressRatio > 0.7 && stressWarningFrame % 10 < 5) {
            stressColor = brighterColor(stressColor, 1.2f);
        }
        
        int fillWidth = (int) (width * Math.min(stressRatio, 1.0));
        if (fillWidth > 0) {
            GradientPaint stressGradient = new GradientPaint(
                x, y, stressColor,
                x, y + height, darkerColor(stressColor, 0.85f)
            );
            g2d.setPaint(stressGradient);
            g2d.fillRoundRect(x, y, fillWidth, height, 10, 10);
        }
        
        g2d.setColor(new Color(100, 100, 100));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 10, 10);
        
        g2d.setColor(new Color(180, 180, 180, 100));
        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));
        g2d.drawLine(x + width * 8 / 10, y + 2, x + width * 8 / 10, y + height - 2);
        g2d.setStroke(new BasicStroke());
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        String stressLabel = "木材应力极限";
        String stressValue = String.format("%.1f / %.1f", wood.getCurrentStress(), wood.getStressLimit());
        
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(stressLabel, x, y - 8);
        g2d.setColor(stressColor);
        g2d.drawString(stressValue, x + width - fm.stringWidth(stressValue), y - 8);
        
        if (stressRatio > 0.7) {
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2d.drawString("⚠ 警告: 应力过高!", x + width/2 - 60, y - 20);
        }
    }

    private void drawCurvatureBar(Graphics2D g2d, Wood wood, int x, int y, int width, int height) {
        double curvatureRatio = wood.getComfortCurvature() / wood.getTargetCurvature();
        
        g2d.setColor(new Color(220, 220, 220));
        g2d.fillRoundRect(x, y, width, height, 10, 10);
        
        int fillWidth = (int) (width * Math.min(curvatureRatio, 1.0));
        if (fillWidth > 0) {
            GradientPaint curvatureGradient = new GradientPaint(
                x, y, COLOR_CURVATURE,
                x, y + height, darkerColor(COLOR_CURVATURE, 0.85f)
            );
            g2d.setPaint(curvatureGradient);
            g2d.fillRoundRect(x, y, fillWidth, height, 10, 10);
        }
        
        g2d.setColor(new Color(100, 100, 100));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 10, 10);
        
        g2d.setColor(new Color(180, 180, 180, 100));
        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));
        g2d.drawLine(x + width * 95 / 100, y + 2, x + width * 95 / 100, y + height - 2);
        g2d.setStroke(new BasicStroke());
        
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        String curvatureLabel = "舒适曲率 (目标: " + (int)wood.getTargetCurvature() + ")";
        String curvatureValue = String.format("%.1f / %.1f", wood.getComfortCurvature(), wood.getTargetCurvature());
        
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(curvatureLabel, x, y - 8);
        g2d.setColor(COLOR_CURVATURE);
        g2d.drawString(curvatureValue, x + width - fm.stringWidth(curvatureValue), y - 8);
        
        int percentage = (int) (curvatureRatio * 100);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        String percentText = percentage + "%";
        int textX = x + fillWidth/2 - fm.stringWidth(percentText)/2;
        if (fillWidth > fm.stringWidth(percentText) + 20) {
            g2d.drawString(percentText, textX, y + height/2 + 5);
        }
    }

    private void drawTools(Graphics2D g2d) {
        List<Tool> tools = gameLogic.getAvailableTools();
        Tool selectedTool = gameLogic.getSelectedTool();
        
        int startX = 50;
        int startY = 450;
        int toolWidth = 150;
        int toolHeight = 90;
        int spacing = 15;

        g2d.setColor(new Color(139, 69, 19));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("工具箱 (点击选择，或按数字键1-5)", startX, startY - 10);

        for (int i = 0; i < tools.size(); i++) {
            Tool tool = tools.get(i);
            int x = startX + i * (toolWidth + spacing);
            int y = startY;

            boolean isSelected = selectedTool != null && selectedTool.getType() == tool.getType();
            
            if (isSelected) {
                g2d.setColor(new Color(255, 215, 0));
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRoundRect(x - 3, y - 3, toolWidth + 6, toolHeight + 6, 12, 12);
            }

            if (!tool.isUsable()) {
                g2d.setColor(new Color(180, 180, 180));
            } else if (tool.getType().getAngle() > 0) {
                GradientPaint chiselGradient = new GradientPaint(
                    x, y, COLOR_TOOL_CHISEL,
                    x, y + toolHeight, darkerColor(COLOR_TOOL_CHISEL, 0.8f)
                );
                g2d.setPaint(chiselGradient);
            } else {
                GradientPaint sandpaperGradient = new GradientPaint(
                    x, y, COLOR_TOOL_SANDPAPER,
                    x, y + toolHeight, darkerColor(COLOR_TOOL_SANDPAPER, 0.85f)
                );
                g2d.setPaint(sandpaperGradient);
            }
            g2d.fillRoundRect(x, y, toolWidth, toolHeight, 10, 10);

            g2d.setColor(new Color(80, 80, 80));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(x, y, toolWidth, toolHeight, 10, 10);

            drawToolIcon(g2d, tool, x + 15, y + 15);

            g2d.setColor(tool.isUsable() ? Color.WHITE : Color.GRAY);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
            String toolName = tool.getName();
            g2d.drawString(toolName, x + 55, y + 28);

            g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));
            if (tool.getAngle() > 0) {
                g2d.drawString("角度: " + (int)tool.getAngle() + "°", x + 55, y + 42);
            } else {
                g2d.drawString("砂纸类型", x + 55, y + 42);
            }

            g2d.setColor(new Color(70, 70, 70));
            g2d.drawString("[" + (i+1) + "]", x + 10, y + toolHeight - 10);

            int durabilityWidth = toolWidth - 20;
            int durabilityHeight = 8;
            int durabilityX = x + 10;
            int durabilityY = y + 55;

            g2d.setColor(new Color(100, 100, 100));
            g2d.fillRoundRect(durabilityX, durabilityY, durabilityWidth, durabilityHeight, 4, 4);

            double durabilityRatio = tool.getDurability() / tool.getMaxDurability();
            Color durabilityColor;
            if (durabilityRatio > 0.5) {
                durabilityColor = COLOR_STRESS_GOOD;
            } else if (durabilityRatio > 0.2) {
                durabilityColor = COLOR_STRESS_MEDIUM;
            } else {
                durabilityColor = COLOR_STRESS_DANGER;
            }
            
            if (durabilityRatio > 0) {
                GradientPaint durabilityGradient = new GradientPaint(
                    durabilityX, durabilityY, durabilityColor,
                    durabilityX, durabilityY + durabilityHeight, darkerColor(durabilityColor, 0.8f)
                );
                g2d.setPaint(durabilityGradient);
                g2d.fillRoundRect(durabilityX, durabilityY, 
                    (int) (durabilityWidth * durabilityRatio), durabilityHeight, 4, 4);
            }

            g2d.setColor(new Color(60, 60, 60));
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRoundRect(durabilityX, durabilityY, durabilityWidth, durabilityHeight, 4, 4);

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 9));
            String durabilityText = (int)(durabilityRatio * 100) + "%";
            FontMetrics fm = g2d.getFontMetrics();
            g2d.drawString(durabilityText, 
                durabilityX + durabilityWidth/2 - fm.stringWidth(durabilityText)/2, 
                durabilityY + durabilityHeight - 1);
        }
    }

    private void drawToolIcon(Graphics2D g2d, Tool tool, int x, int y) {
        if (tool.getType().getAngle() > 0) {
            g2d.setColor(new Color(200, 180, 160));
            g2d.fillRect(x, y + 15, 8, 30);
            
            g2d.setColor(new Color(100, 100, 100));
            Polygon chiselTip = new Polygon();
            chiselTip.addPoint(x + 4, y);
            chiselTip.addPoint(x + 12, y + 18);
            chiselTip.addPoint(x - 4, y + 18);
            g2d.fill(chiselTip);
            
            g2d.setColor(new Color(150, 150, 150));
            g2d.drawLine(x + 4, y + 2, x + 4, y + 15);
        } else {
            g2d.setColor(new Color(220, 200, 180));
            g2d.fillRect(x, y, 30, 40);
            
            g2d.setColor(new Color(150, 130, 110));
            for (int i = 0; i < 4; i++) {
                g2d.drawLine(x + 5 + i * 7, y + 5, x + 5 + i * 7, y + 35);
            }
            for (int i = 0; i < 3; i++) {
                g2d.drawLine(x + 2, y + 10 + i * 10, x + 28, y + 10 + i * 10);
            }
        }
    }

    private void drawGameInfo(Graphics2D g2d) {
        int x = 580;
        int y = 80;
        int width = 270;
        int height = 220;

        GradientPaint infoGradient = new GradientPaint(
            x, y, new Color(250, 245, 235),
            x, y + height, new Color(235, 225, 210)
        );
        g2d.setPaint(infoGradient);
        g2d.fillRoundRect(x, y, width, height, 15, 15);

        g2d.setColor(new Color(139, 69, 19));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 15, 15);

        g2d.setColor(new Color(255, 215, 0));
        g2d.fillRoundRect(x + 10, y + 10, width - 20, 30, 8, 8);
        g2d.setColor(new Color(139, 69, 19));
        g2d.drawRoundRect(x + 10, y + 10, width - 20, 30, 8, 8);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.setColor(new Color(139, 69, 19));
        g2d.drawString("游戏信息", x + 30, y + 30);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2d.setColor(new Color(60, 60, 60));
        
        int lineY = y + 65;
        int lineSpacing = 28;
        
        g2d.drawString("操作次数: ", x + 20, lineY);
        g2d.setColor(new Color(52, 152, 219));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString(String.valueOf(gameLogic.getMoveCount()), x + 110, lineY);
        
        lineY += lineSpacing;
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2d.setColor(new Color(60, 60, 60));
        
        Tool selectedTool = gameLogic.getSelectedTool();
        String toolName = selectedTool != null ? selectedTool.getName() : "无";
        g2d.drawString("当前工具: ", x + 20, lineY);
        g2d.setColor(new Color(139, 69, 19));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString(toolName, x + 110, lineY);

        lineY += lineSpacing;
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2d.setColor(new Color(60, 60, 60));

        Wood wood = gameLogic.getCurrentWood();
        if (wood != null) {
            int defectCount = (int) wood.getDefects().stream().filter(d -> !d.isRepaired()).count();
            g2d.drawString("剩余缺陷: ", x + 20, lineY);
            g2d.setColor(defectCount > 0 ? new Color(231, 76, 60) : new Color(46, 204, 113));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2d.drawString(String.valueOf(defectCount), x + 110, lineY);

            lineY += lineSpacing;
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g2d.setColor(new Color(60, 60, 60));

            String precisionText = String.format("打磨精度: ");
            g2d.drawString(precisionText, x + 20, lineY);
            g2d.setColor(new Color(155, 89, 182));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2d.drawString(String.format("%.2f", wood.getSandingPrecision()), x + 110, lineY);
        }

        lineY += lineSpacing + 10;
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        switch (gameLogic.getGameState()) {
            case IN_PROGRESS:
                g2d.setColor(COLOR_STRESS_GOOD);
                g2d.drawString("● 状态: 进行中", x + 20, lineY);
                break;
            case WON:
                g2d.setColor(new Color(0, 150, 0));
                g2d.drawString("★ 状态: 恭喜完成!", x + 20, lineY);
                break;
            case LOST:
                g2d.setColor(COLOR_STRESS_DANGER);
                g2d.drawString("✗ 状态: 木材崩断!", x + 20, lineY);
                break;
            default:
                g2d.setColor(Color.GRAY);
                g2d.drawString("状态: " + gameLogic.getGameState(), x + 20, lineY);
        }

        drawLegend(g2d, x, y + height + 15);
    }

    private void drawLegend(Graphics2D g2d, int x, int y) {
        int width = 270;
        int height = 110;

        GradientPaint legendGradient = new GradientPaint(
            x, y, new Color(250, 245, 235),
            x, y + height, new Color(235, 225, 210)
        );
        g2d.setPaint(legendGradient);
        g2d.fillRoundRect(x, y, width, height, 15, 15);

        g2d.setColor(new Color(139, 69, 19));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 15, 15);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.setColor(new Color(139, 69, 19));
        g2d.drawString("图例", x + 20, y + 25);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.setColor(new Color(60, 60, 60));
        int lineY = y + 48;
        int spacing = 20;

        g2d.setColor(COLOR_KNOT);
        g2d.fillOval(x + 20, lineY - 10, 14, 14);
        g2d.setColor(new Color(60, 60, 60));
        g2d.drawString("- 树结 (中/大角度凿子有效)", x + 42, lineY);

        lineY += spacing;
        g2d.setColor(COLOR_CRACK);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawLine(x + 20, lineY - 5, x + 34, lineY - 5);
        g2d.setColor(new Color(60, 60, 60));
        g2d.drawString("- 开裂木纹 (小角度/细砂纸有效)", x + 42, lineY);

        lineY += spacing;
        g2d.setColor(new Color(255, 215, 0));
        g2d.fillRect(x + 20, lineY - 10, 14, 14);
        g2d.setColor(new Color(60, 60, 60));
        g2d.drawString("- 已选中工具", x + 42, lineY);
    }

    private void drawItems(Graphics2D g2d) {
        g2d.setColor(new Color(139, 69, 19));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("道具栏 (点击使用，或按Q/W/E/R/T键)", ITEM_START_X, ITEM_START_Y - 10);

        ItemType[] itemTypes = {
            ItemType.WOOD_SOFTENER,
            ItemType.PRECISION_BOOST,
            ItemType.STRESS_BUFFER,
            ItemType.TOOL_REPAIR_KIT,
            ItemType.CURVATURE_BOOST
        };

        for (int i = 0; i < itemTypes.length; i++) {
            ItemType type = itemTypes[i];
            int quantity = gameLogic.getItemQuantity(type);
            int x = ITEM_START_X + i * (ITEM_WIDTH + ITEM_SPACING);
            int y = ITEM_START_Y;

            Color bgColor;
            if (quantity > 0) {
                bgColor = getItemColor(type);
            } else {
                bgColor = new Color(180, 180, 180);
            }

            GradientPaint itemGradient = new GradientPaint(
                x, y, bgColor,
                x, y + ITEM_HEIGHT, darkerColor(bgColor, 0.85f)
            );
            g2d.setPaint(itemGradient);
            g2d.fillRoundRect(x, y, ITEM_WIDTH, ITEM_HEIGHT, 10, 10);

            g2d.setColor(new Color(80, 80, 80));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(x, y, ITEM_WIDTH, ITEM_HEIGHT, 10, 10);

            g2d.setFont(new Font("SansSerif", Font.BOLD, 24));
            FontMetrics fm = g2d.getFontMetrics();
            String icon = type.getIcon();
            g2d.setColor(quantity > 0 ? Color.WHITE : Color.GRAY);
            g2d.drawString(icon, x + ITEM_WIDTH/2 - fm.stringWidth(icon)/2, y + 35);

            g2d.setFont(new Font("SansSerif", Font.BOLD, 10));
            fm = g2d.getFontMetrics();
            String name = type.getName();
            if (name.length() > 6) {
                name = name.substring(0, 6);
            }
            g2d.setColor(quantity > 0 ? new Color(240, 240, 240) : Color.GRAY);
            g2d.drawString(name, x + ITEM_WIDTH/2 - fm.stringWidth(name)/2, y + 50);

            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            fm = g2d.getFontMetrics();
            String qtyText = "x" + quantity;
            g2d.setColor(quantity > 0 ? new Color(255, 255, 200) : Color.GRAY);
            g2d.drawString(qtyText, x + ITEM_WIDTH - fm.stringWidth(qtyText) - 5, y + ITEM_HEIGHT - 5);

            g2d.setColor(new Color(70, 70, 70));
            g2d.setFont(new Font("SansSerif", Font.PLAIN, 9));
            String keyText = "[" + (char)('Q' + i) + "]";
            g2d.drawString(keyText, x + 3, y + ITEM_HEIGHT - 3);
        }
    }

    private Color getItemColor(ItemType type) {
        switch (type) {
            case WOOD_SOFTENER:
                return new Color(76, 175, 80);
            case PRECISION_BOOST:
                return new Color(156, 39, 176);
            case STRESS_BUFFER:
                return new Color(33, 150, 243);
            case TOOL_REPAIR_KIT:
                return new Color(255, 152, 0);
            case CURVATURE_BOOST:
                return new Color(244, 67, 54);
            default:
                return new Color(150, 150, 150);
        }
    }

    private void drawActiveBuffs(Graphics2D g2d) {
        int curvatureBuff = gameLogic.getCurvatureBoostRemaining();
        int stressBuff = gameLogic.getStressBufferRemaining();

        if (curvatureBuff <= 0 && stressBuff <= 0) {
            return;
        }

        int x = 50;
        int y = 300;
        int buffWidth = 150;
        int buffHeight = 28;
        int spacing = 5;

        g2d.setColor(new Color(139, 69, 19));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("当前增益:", x, y - 5);

        int buffIndex = 0;
        if (curvatureBuff > 0) {
            int bx = x + buffIndex * (buffWidth + spacing);
            drawBuffItem(g2d, bx, y, buffWidth, buffHeight, 
                "✨ 精准润饰", "剩余 " + curvatureBuff + " 次", 
                new Color(156, 39, 176));
            buffIndex++;
        }

        if (stressBuff > 0) {
            int bx = x + buffIndex * (buffWidth + spacing);
            drawBuffItem(g2d, bx, y, buffWidth, buffHeight, 
                "🛡️ 减压缓冲", "剩余 " + stressBuff + " 次", 
                new Color(33, 150, 243));
        }
    }

    private void drawBuffItem(Graphics2D g2d, int x, int y, int width, int height, 
                                String name, String info, Color color) {
        GradientPaint buffGradient = new GradientPaint(
            x, y, brighterColor(color, 1.2f),
            x, y + height, color
        );
        g2d.setPaint(buffGradient);
        g2d.fillRoundRect(x, y, width, height, 8, 8);

        g2d.setColor(darkerColor(color, 0.7f));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(x, y, width, height, 8, 8);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString(name, x + 8, y + 18);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2d.setColor(new Color(230, 230, 255));
        g2d.drawString(info, x + width - 65, y + 18);
    }

    private void drawParticles(Graphics2D g2d) {
        for (Particle p : particles) {
            float alpha = (float) p.life / p.maxLife;
            g2d.setColor(new Color(180, 150, 100, (int)(alpha * 255)));
            g2d.fillOval((int)p.x, (int)p.y, p.size, p.size);
        }
    }

    private void drawVictoryScreen(Graphics2D g2d) {
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        GradientPaint victoryGradient = new GradientPaint(
            0, 0, new Color(255, 248, 220),
            getWidth(), getHeight(), new Color(255, 235, 180)
        );
        g2d.setPaint(victoryGradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setFont(new Font("SansSerif", Font.BOLD, 36));
        FontMetrics fm = g2d.getFontMetrics();
        String title = "🎉 恭喜完成！极致自然躺椅打造成功！";
        int titleX = centerX - fm.stringWidth(title) / 2;
        
        GradientPaint textGradient = new GradientPaint(
            titleX, centerY - 180, new Color(139, 69, 19),
            titleX + fm.stringWidth(title), centerY - 180, new Color(205, 133, 63)
        );
        g2d.setPaint(textGradient);
        g2d.drawString(title, titleX, centerY - 180);

        int chairX = centerX - 150;
        int chairY = centerY - 120;
        g2d.drawImage(chairImage, chairX, chairY, null);

        g2d.setColor(new Color(255, 215, 0, 100));
        g2d.setStroke(new BasicStroke(4));
        g2d.drawRoundRect(chairX - 10, chairY - 10, 320, 270, 20, 20);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2d.setColor(new Color(139, 69, 19));
        fm = g2d.getFontMetrics();
        
        Wood wood = gameLogic.getCurrentWood();
        String stats1 = String.format("总操作次数: %d次", gameLogic.getMoveCount());
        String stats2 = String.format("最终应力: %.1f/100.0", 
            wood != null ? wood.getCurrentStress() : 0);
        String stats3 = "品质评级: ★★★★★ (完美)";

        int statsY = centerY + 160;
        g2d.drawString(stats1, centerX - fm.stringWidth(stats1)/2, statsY);
        g2d.drawString(stats2, centerX - fm.stringWidth(stats2)/2, statsY + 30);
        g2d.setColor(new Color(255, 165, 0));
        g2d.drawString(stats3, centerX - fm.stringWidth(stats3)/2, statsY + 60);

        g2d.setFont(new Font("SansSerif", Font.ITALIC, 14));
        g2d.setColor(new Color(100, 100, 100));
        String hint = "按 Ctrl+R 或点击'重新开始'开始新一局游戏";
        g2d.drawString(hint, centerX - g2d.getFontMetrics().stringWidth(hint)/2, statsY + 100);
    }

    private Color interpolateColor(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() + (c2.getRed() - c1.getRed()) * ratio);
        int g = (int) (c1.getGreen() + (c2.getGreen() - c1.getGreen()) * ratio);
        int b = (int) (c1.getBlue() + (c2.getBlue() - c1.getBlue()) * ratio);
        return new Color(r, g, b);
    }

    private Color darkerColor(Color c, float factor) {
        return new Color(
            Math.max((int)(c.getRed() * factor), 0),
            Math.max((int)(c.getGreen() * factor), 0),
            Math.max((int)(c.getBlue() * factor), 0)
        );
    }

    private Color brighterColor(Color c, float factor) {
        return new Color(
            Math.min((int)(c.getRed() * factor), 255),
            Math.min((int)(c.getGreen() * factor), 255),
            Math.min((int)(c.getBlue() * factor), 255)
        );
    }

    public void updateGameLogic(GameLogic gameLogic) {
        this.gameLogic = gameLogic;
        repaint();
    }

    private class Particle {
        double x, y;
        double vx, vy;
        int size;
        int life;
        int maxLife;

        Particle(int x, int y, Random random) {
            this.x = x;
            this.y = y;
            this.vx = (random.nextDouble() - 0.5) * 6;
            this.vy = -random.nextDouble() * 4 - 1;
            this.size = random.nextInt(4) + 2;
            this.maxLife = random.nextInt(20) + 15;
            this.life = maxLife;
        }

        void update() {
            x += vx;
            y += vy;
            vy += 0.15;
            life--;
        }
    }
}
