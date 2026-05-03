package com.furnituregame.ui;

import com.furnituregame.game.GameLogic;
import com.furnituregame.game.GameState;
import com.furnituregame.model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameFrame extends JFrame {
    private GameLogic gameLogic;
    private GamePanel gamePanel;
    private JButton sandButton;
    private JButton restartButton;
    private JLabel statusLabel;
    private JTextArea messageArea;

    private static final int TOOL_START_X = 50;
    private static final int TOOL_START_Y = 450;
    private static final int TOOL_WIDTH = 150;
    private static final int TOOL_HEIGHT = 90;
    private static final int TOOL_SPACING = 15;

    private static final int ITEM_START_X = 50;
    private static final int ITEM_START_Y = 560;
    private static final int ITEM_WIDTH = 100;
    private static final int ITEM_HEIGHT = 60;
    private static final int ITEM_SPACING = 12;

    private static final int WOOD_X = 100;
    private static final int WOOD_Y = 80;
    private static final int WOOD_WIDTH = 400;
    private static final int WOOD_HEIGHT = 200;

    public GameFrame() {
        gameLogic = new GameLogic();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("侘寂风家具 - 榫卯拼装游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        setLayout(new BorderLayout());

        gamePanel = new GamePanel(gameLogic);
        add(gamePanel, BorderLayout.CENTER);

        JPanel controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.SOUTH);

        createMenuBar();

        pack();
        setLocationRelativeTo(null);

        addEventListeners();
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(new Color(248, 244, 235));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        sandButton = new JButton("打磨木材 (Space)");
        sandButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        sandButton.setPreferredSize(new Dimension(200, 45));
        sandButton.setToolTipText("使用当前选中的工具打磨木材");
        sandButton.setFocusPainted(false);
        sandButton.setBorderPainted(false);
        sandButton.setOpaque(true);
        sandButton.setBackground(new Color(139, 90, 43));
        sandButton.setForeground(Color.WHITE);
        sandButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        restartButton = new JButton("重新开始");
        restartButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        restartButton.setPreferredSize(new Dimension(130, 45));
        restartButton.setFocusPainted(false);
        restartButton.setBorderPainted(false);
        restartButton.setOpaque(true);
        restartButton.setBackground(new Color(70, 130, 180));
        restartButton.setForeground(Color.WHITE);
        restartButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        statusLabel = new JLabel("● 游戏状态: 进行中");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setForeground(new Color(46, 204, 113));

        messageArea = new JTextArea(3, 50);
        messageArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        messageArea.setEditable(false);
        messageArea.setBackground(new Color(250, 248, 242));
        messageArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 160, 130)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setText("🎮 欢迎来到侘寂风家具游戏！\n操作指南：点击下方工具箱选择工具（或按数字键1-5），点击道具栏使用道具（或按Q/W/E/R/T键），然后点击「打磨木材」按钮或按空格键进行打磨。点击木材上的缺陷可以直接修复。\n💡 提示：先修复缺陷可以减少应力，合理使用道具可以帮助你完成任务！");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        buttonPanel.setOpaque(false);
        buttonPanel.add(sandButton);
        buttonPanel.add(restartButton);
        buttonPanel.add(Box.createHorizontalStrut(30));
        buttonPanel.add(statusLabel);

        panel.setLayout(new BorderLayout());
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(messageArea, 
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, 
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.CENTER);

        return panel;
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(245, 240, 230));

        JMenu gameMenu = new JMenu("游戏");
        gameMenu.setFont(new Font("SansSerif", Font.PLAIN, 14));
        gameMenu.setForeground(new Color(100, 70, 40));

        JMenuItem restartMenuItem = new JMenuItem("重新开始", 'R');
        restartMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_MASK));
        restartMenuItem.addActionListener(e -> restartGame());

        JMenuItem exitMenuItem = new JMenuItem("退出", 'X');
        exitMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.ALT_MASK));
        exitMenuItem.addActionListener(e -> System.exit(0));

        gameMenu.add(restartMenuItem);
        gameMenu.addSeparator();
        gameMenu.add(exitMenuItem);

        JMenu helpMenu = new JMenu("帮助");
        helpMenu.setFont(new Font("SansSerif", Font.PLAIN, 14));
        helpMenu.setForeground(new Color(100, 70, 40));

        JMenuItem helpMenuItem = new JMenuItem("游戏说明", 'H');
        helpMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0));
        helpMenuItem.addActionListener(e -> showHelp());

        JMenuItem aboutMenuItem = new JMenuItem("关于", 'A');
        aboutMenuItem.addActionListener(e -> showAbout());

        helpMenu.add(helpMenuItem);
        helpMenu.addSeparator();
        helpMenu.add(aboutMenuItem);

        menuBar.add(gameMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void addEventListeners() {
        sandButton.addActionListener(e -> performSanding());
        sandButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sandButton.setBackground(new Color(160, 110, 60));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                sandButton.setBackground(new Color(139, 90, 43));
            }
        });

        restartButton.addActionListener(e -> restartGame());
        restartButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                restartButton.setBackground(new Color(90, 150, 200));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                restartButton.setBackground(new Color(70, 130, 180));
            }
        });

        gamePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });

        KeyListener keyListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    performSanding();
                } else if (e.getKeyCode() == KeyEvent.VK_1) {
                    selectTool(0);
                } else if (e.getKeyCode() == KeyEvent.VK_2) {
                    selectTool(1);
                } else if (e.getKeyCode() == KeyEvent.VK_3) {
                    selectTool(2);
                } else if (e.getKeyCode() == KeyEvent.VK_4) {
                    selectTool(3);
                } else if (e.getKeyCode() == KeyEvent.VK_5) {
                    selectTool(4);
                } else if (e.getKeyCode() == KeyEvent.VK_Q) {
                    useItem(0);
                } else if (e.getKeyCode() == KeyEvent.VK_W) {
                    useItem(1);
                } else if (e.getKeyCode() == KeyEvent.VK_E) {
                    useItem(2);
                } else if (e.getKeyCode() == KeyEvent.VK_R) {
                    useItem(3);
                } else if (e.getKeyCode() == KeyEvent.VK_T) {
                    useItem(4);
                }
            }
        };

        gamePanel.addKeyListener(keyListener);
        gamePanel.setFocusable(true);
        gamePanel.requestFocusInWindow();

        sandButton.addKeyListener(keyListener);
        restartButton.addKeyListener(keyListener);
    }

    private void handleMouseClick(int x, int y) {
        int itemIndex = getClickedItemIndex(x, y);
        if (itemIndex >= 0) {
            useItem(itemIndex);
            return;
        }

        int toolIndex = getClickedToolIndex(x, y);
        if (toolIndex >= 0) {
            selectTool(toolIndex);
            return;
        }

        WoodDefect defect = getClickedDefect(x, y);
        if (defect != null && !defect.isRepaired()) {
            repairDefect(defect);
        }
    }

    private int getClickedItemIndex(int x, int y) {
        ItemType[] itemTypes = {
            ItemType.WOOD_SOFTENER,
            ItemType.PRECISION_BOOST,
            ItemType.STRESS_BUFFER,
            ItemType.TOOL_REPAIR_KIT,
            ItemType.CURVATURE_BOOST
        };
        
        for (int i = 0; i < itemTypes.length; i++) {
            int itemX = ITEM_START_X + i * (ITEM_WIDTH + ITEM_SPACING);
            int itemY = ITEM_START_Y;
            
            if (x >= itemX && x <= itemX + ITEM_WIDTH &&
                y >= itemY && y <= itemY + ITEM_HEIGHT) {
                return i;
            }
        }
        return -1;
    }

    private int getClickedToolIndex(int x, int y) {
        java.util.List<Tool> tools = gameLogic.getAvailableTools();
        for (int i = 0; i < tools.size(); i++) {
            int toolX = TOOL_START_X + i * (TOOL_WIDTH + TOOL_SPACING);
            int toolY = TOOL_START_Y;
            
            if (x >= toolX && x <= toolX + TOOL_WIDTH &&
                y >= toolY && y <= toolY + TOOL_HEIGHT) {
                return i;
            }
        }
        return -1;
    }

    private WoodDefect getClickedDefect(int x, int y) {
        Wood wood = gameLogic.getCurrentWood();
        if (wood == null) return null;

        for (WoodDefect defect : wood.getDefects()) {
            if (defect.isRepaired()) continue;

            int defectX = WOOD_X + (int) (defect.getPositionX() / 60.0 * WOOD_WIDTH);
            int defectY = WOOD_Y + (int) (defect.getPositionY() / 40.0 * WOOD_HEIGHT);
            int size = (int) defect.getSize();

            int distance = (int) Math.sqrt(
                Math.pow(x - defectX, 2) + Math.pow(y - defectY, 2)
            );

            if (distance <= size + 15) {
                return defect;
            }
        }
        return null;
    }

    private void selectTool(int index) {
        java.util.List<Tool> tools = gameLogic.getAvailableTools();
        if (index >= 0 && index < tools.size()) {
            Tool tool = tools.get(index);
            gameLogic.setSelectedTool(tool);
            
            if (tool.isUsable()) {
                String angleInfo = tool.getAngle() > 0 ? " (角度: " + (int)tool.getAngle() + "°)" : "";
                appendMessage("🔧 已选择工具: " + tool.getName() + angleInfo);
            } else {
                appendMessage("⚠ 警告: " + tool.getName() + " 已损坏，无法使用！请选择其他工具。");
            }
            
            updateUI();
            gamePanel.requestFocusInWindow();
        }
    }

    private void performSanding() {
        if (gameLogic.getGameState() != GameState.IN_PROGRESS) {
            appendMessage("⏹ 游戏已结束，请点击「重新开始」继续游戏。");
            return;
        }

        Tool selectedTool = gameLogic.getSelectedTool();
        if (selectedTool == null) {
            appendMessage("❓ 请先选择一个工具！点击下方工具箱或按数字键1-5选择。");
            return;
        }

        if (!selectedTool.isUsable()) {
            appendMessage("⚠ " + selectedTool.getName() + " 已损坏！请选择其他工具。");
            return;
        }

        gamePanel.triggerSandAnimation();
        gameLogic.performSanding();
        
        Wood wood = gameLogic.getCurrentWood();
        double stressIncrease = selectedTool.calculateStressIncrease(wood);
        String precisionText = String.format("打磨精度: %.2f", wood.getSandingPrecision());
        
        String stressColor;
        if (wood.getCurrentStress() < 50) {
            stressColor = "🟢";
        } else if (wood.getCurrentStress() < 80) {
            stressColor = "🟡";
        } else {
            stressColor = "🔴";
        }
        
        appendMessage(stressColor + " 使用「" + selectedTool.getName() + "」打磨木材 | " +
            "应力 +" + String.format("%.1f", stressIncrease) + " | " + precisionText);

        checkGameEnd();
        updateUI();
        gamePanel.requestFocusInWindow();
    }

    private void repairDefect(WoodDefect defect) {
        if (gameLogic.getGameState() != GameState.IN_PROGRESS) {
            appendMessage("⏹ 游戏已结束，请点击「重新开始」继续游戏。");
            return;
        }

        Tool selectedTool = gameLogic.getSelectedTool();
        if (selectedTool == null) {
            appendMessage("❓ 请先选择一个工具！点击下方工具箱或按数字键1-5选择。");
            return;
        }

        if (!selectedTool.isUsable()) {
            appendMessage("⚠ " + selectedTool.getName() + " 已损坏！请选择其他工具。");
            return;
        }

        gamePanel.triggerSandAnimation();
        boolean isEffective = selectedTool.isEffectiveAgainst(defect);
        gameLogic.repairDefect(defect);

        if (isEffective) {
            appendMessage("✅ 使用「" + selectedTool.getName() + 
                "」有效修复 " + defect.getName() + 
                " (进度: " + (int)defect.getRepairPercentage() + "%)");
        } else {
            appendMessage("❌ 使用「" + selectedTool.getName() + 
                "」修复 " + defect.getName() + 
                " 效果不佳，建议更换工具 (进度: " + (int)defect.getRepairPercentage() + "%)");
        }

        if (defect.isRepaired()) {
            appendMessage("🎉 " + defect.getName() + " 已完全修复！");
        }

        checkGameEnd();
        updateUI();
        gamePanel.requestFocusInWindow();
    }

    private void checkGameEnd() {
        GameState state = gameLogic.getGameState();
        
        if (state == GameState.WON) {
            appendMessage("\n════════════════════════════════════════════");
            appendMessage("🎉🎉🎉 恭喜！你成功打造了极致的自然躺椅！🎉🎉🎉");
            appendMessage("   📊 总操作次数: " + gameLogic.getMoveCount() + " 次");
            appendMessage("   📐 木材最终应力: " + String.format("%.1f", 
                gameLogic.getCurrentWood().getCurrentStress()) + "/100.0");
            appendMessage("   🏆 品质评级: ★★★★★ (完美)");
            appendMessage("════════════════════════════════════════════");
            
            statusLabel.setText("★ 游戏状态: 恭喜完成!");
            statusLabel.setForeground(new Color(0, 150, 0));
            
        } else if (state == GameState.LOST) {
            appendMessage("\n════════════════════════════════════════════");
            appendMessage("💥💥💥 木材应力过大，发生了崩断！💥💥💥");
            appendMessage("   📊 操作次数: " + gameLogic.getMoveCount() + " 次");
            appendMessage("   💡 提示：注意控制加工顺序，合理使用工具！");
            appendMessage("      建议：先修复缺陷可以减少打磨时的应力增加。");
            appendMessage("════════════════════════════════════════════");
            
            statusLabel.setText("✗ 游戏状态: 木材崩断!");
            statusLabel.setForeground(new Color(200, 0, 0));
        }
    }

    private void restartGame() {
        gameLogic.restartGame();
        messageArea.setText("🎮 游戏已重新开始！\n操作指南：点击下方工具箱选择工具（或按数字键1-5），点击道具栏使用道具（或按Q/W/E/R/T键），然后点击「打磨木材」按钮或按空格键进行打磨。点击木材上的缺陷可以直接修复。\n💡 提示：先修复缺陷可以减少应力，合理使用道具可以帮助你完成任务！");
        statusLabel.setText("● 游戏状态: 进行中");
        statusLabel.setForeground(new Color(46, 204, 113));
        updateUI();
        gamePanel.requestFocusInWindow();
    }

    private void useItem(int index) {
        if (gameLogic.getGameState() != GameState.IN_PROGRESS) {
            appendMessage("⏹ 游戏已结束，请点击「重新开始」继续游戏。");
            return;
        }

        ItemType[] itemTypes = {
            ItemType.WOOD_SOFTENER,
            ItemType.PRECISION_BOOST,
            ItemType.STRESS_BUFFER,
            ItemType.TOOL_REPAIR_KIT,
            ItemType.CURVATURE_BOOST
        };

        if (index < 0 || index >= itemTypes.length) {
            return;
        }

        ItemType type = itemTypes[index];
        int quantity = gameLogic.getItemQuantity(type);
        
        if (quantity <= 0) {
            appendMessage("⚠ 「" + type.getName() + "」已用完！");
            return;
        }

        boolean success = gameLogic.useItem(type);
        
        if (success) {
            switch (type) {
                case WOOD_SOFTENER:
                    appendMessage("🌿 使用「木材软化剂」- 应力减少15点！");
                    break;
                case PRECISION_BOOST:
                    appendMessage("✨ 使用「精准润饰」- 接下来3次打磨曲率增益翻倍！");
                    break;
                case STRESS_BUFFER:
                    appendMessage("🛡️ 使用「减压缓冲」- 接下来5次打磨应力减少50%！");
                    break;
                case TOOL_REPAIR_KIT:
                    Tool selectedTool = gameLogic.getSelectedTool();
                    if (selectedTool != null) {
                        appendMessage("🔧 使用「工具修复剂」- 「" + selectedTool.getName() + "」已修复！");
                    }
                    break;
                case CURVATURE_BOOST:
                    appendMessage("🎯 使用「曲率增幅」- 舒适度曲率立即增加10点！");
                    checkGameEnd();
                    break;
            }
            updateUI();
        } else {
            appendMessage("❌ 无法使用「" + type.getName() + "」！");
        }
        
        gamePanel.requestFocusInWindow();
    }

    private void showHelp() {
        String helpMessage = 
            "=== 侘寂风家具 - 榫卯拼装游戏 帮助 ===\n\n" +
            "【游戏目标】\n" +
            "在木材应力崩断之前，将原木加工至完美的舒适曲率（95.0），\n" +
            "同时修复所有缺陷（树结和开裂木纹），打造极致的自然躺椅。\n\n" +
            "【操作说明】\n" +
            "• 点击工具栏选择工具（或按数字键1-5）\n" +
            "• 点击「打磨木材」按钮或按空格键进行打磨\n" +
            "• 直接点击木材上的缺陷进行修复\n" +
            "• 点击道具栏使用道具（或按Q/W/E/R/T键）\n" +
            "• 按 Ctrl+R 重新开始游戏\n\n" +
            "【工具说明】\n" +
            "1. 小角度凿子 (15°): 对开裂木纹效果好 🟦\n" +
            "2. 中角度凿子 (45°): 对树结效果好 🟧\n" +
            "3. 大角度凿子 (75°): 对树结效果好 🟧\n" +
            "4. 细砂纸: 高精度，对开裂木纹有效 🟦\n" +
            "5. 粗砂纸: 低精度，但效率高 ⚪\n\n" +
            "【道具说明】\n" +
            "Q. 🌿 木材软化剂: 立即减少应力15点\n" +
            "W. ✨ 精准润饰: 接下来3次打磨曲率增益翻倍\n" +
            "E. 🛡️ 减压缓冲: 接下来5次打磨应力减少50%\n" +
            "R. 🔧 工具修复剂: 恢复当前选中工具的耐用度\n" +
            "T. 🎯 曲率增幅: 立即增加舒适度曲率10点\n\n" +
            "【缺陷说明】\n" +
            "• 树结 (深褐色圆形 🟤): 中/大角度凿子更有效\n" +
            "• 开裂木纹 (黑色裂纹 ⚫): 小角度凿子/细砂纸更有效\n\n" +
            "【策略提示】\n" +
            "1. 先修复缺陷可以减少打磨时的应力增加\n" +
            "2. 合理安排加工顺序，避免应力快速累积\n" +
            "3. 注意工具的耐用度，及时使用工具修复剂\n" +
            "4. 合理使用道具可以大幅提高成功率\n" +
            "5. 应力极限达到100时游戏失败 ❌\n" +
            "6. 应力超过70时会闪烁警告 ⚠️";

        JOptionPane.showMessageDialog(this, helpMessage, 
            "游戏帮助", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAbout() {
        String aboutMessage = 
            "侘寂风家具 - 榫卯拼装游戏\n\n" +
            "版本: 2.0 (视觉优化版)\n\n" +
            "一款融合侘寂美学与木工工艺的策略游戏。\n" +
            "玩家需要通过精确的加工顺序推演，\n" +
            "在应力崩断木材前，将原木打造为完美的自然躺椅。\n\n" +
            "游戏特色:\n" +
            "✨ 精美的侘寂风格视觉设计\n" +
            "🎨 流畅的打磨粒子动画效果\n" +
            "⚠️ 应力警告闪烁提示\n" +
            "🏆 完成时展示精美的躺椅成品\n" +
            "📊 真实的木材应力系统\n" +
            "🔧 多种工具与缺陷的克制关系\n" +
            "🧠 策略性的加工顺序规划";

        JOptionPane.showMessageDialog(this, aboutMessage, 
            "关于游戏", JOptionPane.INFORMATION_MESSAGE);
    }

    private void appendMessage(String message) {
        String currentText = messageArea.getText();
        if (!currentText.isEmpty() && !currentText.endsWith("\n")) {
            currentText += "\n";
        }
        messageArea.setText(currentText + message);
        messageArea.setCaretPosition(messageArea.getDocument().getLength());
    }

    private void updateUI() {
        gamePanel.updateGameLogic(gameLogic);
    }
}
