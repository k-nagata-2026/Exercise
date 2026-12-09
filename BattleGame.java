import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class BattleGame extends JFrame {
    public static int currentSaveSlot = 1;
    public static String currentName;
    public static int currentLevel = 1;
    public static int currentHp = 0;
    public static int loadedEnemyHp = -1;
    public static boolean isLoaded = false;

    public static String loadedItem1 = null;
    public static String loadedItem2 = null;
    public static String loadedItem3 = null;

    private JLabel statusLabel;
    private JProgressBar playerHpBar;
    private JProgressBar playerMpBar;
    private JProgressBar enemyHpBar;
    private JTextArea logTextArea;
    private JButton attackButton;
    private JButton specialButton;
    private JButton guardButton;
    private JButton healButton;
    private JButton runButton;
    private JButton itemButton;
    private JButton restartButton;
    private JButton saveButton;

    private JPanel battleArenaPanel;
    private Image bgImage;
    private JLabel playerImageLabel;
    private JLabel enemyImageLabel;
    private JLabel floatingPopupLabel;
    private Timer popupTimer;

    private Player player;
    private Enemy enemy;
    private static int currentplayerlevel = 1;
    private static int playerChoice = 1;

    private int playerMp = 50;
    private int playerMaxMp = 50;
    private int playerGold = 100;
    private boolean dragonCharging = false;
    private boolean demonRageTriggered = false;
    private boolean isGuarding = false;

    private Item[] itemBox = new Item[10];

    private static final Color BG_DARK = new Color(15, 23, 42);
    private static final Color PANEL_DARK = new Color(30, 41, 59);
    private static final Color TEXT_LIGHT = new Color(248, 250, 252);
    private static final Color ACCENT_GOLD = new Color(250, 204, 21);

    private void appendLog(String message) {
        logTextArea.append(message);
        logTextArea.setCaretPosition(logTextArea.getDocument().getLength());
    }

    private void showFloatingPopup(String text, Color color, int x, int y) {
        if (floatingPopupLabel == null || battleArenaPanel == null) return;
        floatingPopupLabel.setText(text);
        floatingPopupLabel.setForeground(color);
        floatingPopupLabel.setBounds(x, y, 280, 42);
        floatingPopupLabel.setVisible(true);
        battleArenaPanel.repaint();

        if (popupTimer != null && popupTimer.isRunning()) {
            popupTimer.stop();
        }
        popupTimer = new Timer(900, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                floatingPopupLabel.setVisible(false);
                battleArenaPanel.repaint();
            }
        });
        popupTimer.setRepeats(false);
        popupTimer.start();
    }

    private ImageIcon scaleIcon(Icon originalIcon, int width, int height) {
        if (originalIcon == null) return null;
        if (originalIcon instanceof ImageIcon) {
            Image img = ((ImageIcon) originalIcon).getImage();
            if (img != null && img.getWidth(null) > 0 && img.getHeight(null) > 0) {
                Image scaled = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        }
        return new ImageIcon(originalIcon.toString());
    }

    private void updateCharacterSprites() {
        if (player != null) {
            playerImageLabel.setIcon(scaleIcon(player.getIcon(), 380, 380));
        }
        if (enemy != null) {
            enemyImageLabel.setIcon(scaleIcon(enemy.getIcon(), 380, 380));
        }
        if (battleArenaPanel != null) {
            battleArenaPanel.revalidate();
            battleArenaPanel.repaint();
        }
    }

    private void styleActionButton(JButton button, Color bgColor, Color fgColor) {
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("MS ゴシック", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor.darker(), 1),
            new EmptyBorder(10, 6, 10, 6)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void styleProgressBar(JProgressBar bar, Color fillColor) {
        bar.setStringPainted(true);
        bar.setForeground(fillColor);
        bar.setBackground(new Color(51, 65, 85));
        bar.setFont(new Font("MS ゴシック", Font.BOLD, 12));
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(400, 20));
    }

    private void playSound(String soundFileName) {
        try {
            java.io.File soundFile = new java.io.File(soundFileName);
            if (soundFile.exists()) {
                javax.sound.sampled.AudioInputStream audioIn = javax.sound.sampled.AudioSystem.getAudioInputStream(soundFile);
                javax.sound.sampled.Clip clip = javax.sound.sampled.AudioSystem.getClip();
                clip.open(audioIn);
                clip.start();
            } else {
                System.out.println("サウンドファイルが見つかりません: " + soundFileName);
            }
        } catch (Exception e) {
            System.out.println("サウンド再生エラー: " + e.getMessage());
        }
    }

    private void selectAndLoadSlot() {
        List<Integer> existingSlots = GameSaveManager.getExistingSaveSlots();

        if (existingSlots.isEmpty()) {
            existingSlots.add(1);
        } else {
            int maxSlot = java.util.Collections.max(existingSlots);
            int nextSlot = maxSlot + 1;
            if (!existingSlots.contains(nextSlot)) {
                existingSlots.add(nextSlot);
            }
        }

        Integer[] slots = existingSlots.toArray(new Integer[0]);

        Integer selectedSlot = (Integer) JOptionPane.showInputDialog(
            null,
            "使用するセーブスロット番号を選んでください：",
            "スロット選択（自動拡張）",
            JOptionPane.QUESTION_MESSAGE,
            null,
            slots,
            slots[0]
        );

        if (selectedSlot != null) {
            currentSaveSlot = selectedSlot;
        } else {
            currentSaveSlot = 1;
        }

        String[] modeOptions = {"ニューゲーム（最初から始める）", "このスロットのデータをロード（続きから）"};
        int modeChoice = JOptionPane.showOptionDialog(
            null,
            "スロット " + currentSaveSlot + " の開始方法を選んでください：",
            "モード選択 - スロット " + currentSaveSlot,
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            modeOptions,
            modeOptions[0]
        );

        if (modeChoice == 1) {
            boolean success = GameSaveManager.loadGameDataById(currentSaveSlot);
            if (success) {
                JOptionPane.showMessageDialog(null, "スロット " + currentSaveSlot + " のデータをロードしました！");
            } else {
                JOptionPane.showMessageDialog(null, "⚠️ スロット " + currentSaveSlot + " にはセーブデータがありません。ニューゲームとして開始します。");
                isLoaded = false;
            }
        } else {
            isLoaded = false;
        }
    }

    private Item createItemByName(String name) {
        if (name == null) return null;
        if (name.contains("Herb") || name.contains("薬草")) {
            return new Herb();
        } else if (name.contains("Bomb") || name.contains("爆弾")) {
            return new Bomb();
        }
        return new Herb();
    }

    private void setupMpForPlayer(int choiceNum, int level, boolean fullRestore) {
        int baseMp = (choiceNum == 2) ? 80 : (choiceNum == 3) ? 60 : 50;
        playerMaxMp = baseMp + (level - 1) * 15;
        if (fullRestore || playerMp > playerMaxMp) {
            playerMp = playerMaxMp;
        }
    }

    // ★ 4ステージ構成（1: スライム / 2: ダークナイト / 3: インフェルノドラゴン / 4: 魔王）
    private void spawnEnemyForStage(int stage) {
        dragonCharging = false;
        demonRageTriggered = false;
        isGuarding = false;

        if (stage == 2) {
            enemy = new Enemy("ダークナイト", 260, 48, 22, "dark_knight.png");
        } else if (stage == 3) {
            enemy = new Enemy("インフェルノドラゴン", 360, 58, 28, "dragon1.png");
        } else if (stage == 4) {
            enemy = new Enemy("魔王 (Demon King)", 550, 72, 38, "Demon king1.png");
        } else {
            enemy = new Enemy("スライム", 180, 35, 15, "Picture5.png");
        }
    }

    private boolean handleEnemyDefeated() {
        if (enemy.isAlive()) {
            return false;
        }

        int rewardGold = (currentplayerlevel == 4) ? 300
                : (currentplayerlevel == 3) ? 180
                : (currentplayerlevel == 2) ? 100 : 60;
        playerGold += rewardGold;

        appendLog("★ " + enemy.getName() + " を倒した！ " + player.getName() + "の勝利！（+" + rewardGold + " G）\n");
        showFloatingPopup("VICTORY! +" + rewardGold + "G", ACCENT_GOLD, 780, 35);

        if (Math.random() < 0.35) {
            Item drop = (Math.random() < 0.6) ? new Herb() : new Bomb();
            addItemToBox(drop);
            appendLog("🎁 " + enemy.getName() + " が 「" + drop.getName() + "」 を落とした！\n");
        }

        player.levelUp();
        setupMpForPlayer(playerChoice, player.getLevel(), true);
        appendLog("⬆️ レベルアップ！ レベル " + player.getLevel() + " になり、HP・MPが全回復した！\n");

        if (currentplayerlevel == 1) {
            openStageShop(1);
            currentplayerlevel = 2;
            player.setHp(player.getMaxHp());
            spawnEnemyForStage(2);
            updateCharacterSprites();
            updateDisplay();
            appendLog("⚔️ ステージ2！ 闇の剣士 「" + enemy.getName() + "」 が立ちはだかった！\n");
            appendLog("--------------------------------------------\n");
            return true;
        } else if (currentplayerlevel == 2) {
            openStageShop(2);
            currentplayerlevel = 3;
            player.setHp(player.getMaxHp());
            spawnEnemyForStage(3);
            updateCharacterSprites();
            updateDisplay();
            appendLog("🔥 ステージ3！ 中ボス 「" + enemy.getName() + "」 が現れた！\n");
            appendLog("--------------------------------------------\n");
            return true;
        } else if (currentplayerlevel == 3) {
            openStageShop(3);
            currentplayerlevel = 4;
            player.setHp(player.getMaxHp());
            spawnEnemyForStage(4);
            updateCharacterSprites();
            updateDisplay();
            appendLog("👿 👑 最終ステージ！ 魔王 「" + enemy.getName() + "」 との決戦だ！\n");
            appendLog("--------------------------------------------\n");
            return true;
        } else {
            enemyImageLabel.setEnabled(false);
            updateDisplay();
            appendLog("🎉 🎉 おめでとう！ 全4ステージを制覇し、伝説の魔王を倒した！（獲得ゴールド: " + playerGold + " G）\n");
            endGame();
            return true;
        }
    }

    private void openStageShop(int clearedStage) {
        while (true) {
            String[] options = {
                "薬草 (Herb) を買う [40G]",
                "爆弾 (Bomb) を買う [70G]",
                "次のステージへ進む"
            };
            int choice = JOptionPane.showOptionDialog(
                this,
                "ステージ " + clearedStage + " クリア！ショップで準備を整えますか？\n現在の所持ゴールド: " + playerGold + " G",
                "冒険者ショップ（所持金: " + playerGold + " G）",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[2]
            );

            if (choice == 0) {
                if (playerGold >= 40) {
                    playerGold -= 40;
                    addItemToBox(new Herb());
                    appendLog("🛒 ショップで 「薬草」 を購入した！（残り " + playerGold + " G）\n");
                } else {
                    JOptionPane.showMessageDialog(this, "ゴールドが足りません！");
                }
            } else if (choice == 1) {
                if (playerGold >= 70) {
                    playerGold -= 70;
                    addItemToBox(new Bomb());
                    appendLog("🛒 ショップで 「爆弾」 を購入した！（残り " + playerGold + " G）\n");
                } else {
                    JOptionPane.showMessageDialog(this, "ゴールドが足りません！");
                }
            } else {
                break;
            }
        }
    }

    private void performClassSpecialSkill() {
        int mpCost = (playerChoice == 2) ? 30 : 20;
        if (playerMp < mpCost) {
            appendLog("⚠️ MPが足りません！（必要MP: " + mpCost + " / 現在MP: " + playerMp + "）通常攻撃か防御・回復を選んでください。\n");
            appendLog("--------------------------------------------\n");
            return;
        }

        playerMp -= mpCost;
        playSound("attack.wav");

        if (playerChoice == 2) {
            appendLog("🔥 まほうつかい の必殺技 「メテオフレア」！ (MP -" + mpCost + ")\n");
            showFloatingPopup("🔥 METEOR FLARE!", new Color(251, 146, 60), 780, 35);
            appendLog(player.attack(enemy));
            if (enemy.isAlive()) {
                appendLog(player.attack(enemy));
            }
        } else if (playerChoice == 3) {
            appendLog("⚡ ニンジャ の必殺技 「影分身連撃」！ (MP -" + mpCost + ")\n");
            showFloatingPopup("⚡ SHADOW STRIKE!", new Color(56, 189, 248), 780, 35);
            appendLog(player.attack(enemy));
            if (enemy.isAlive() && Math.random() < 0.5) {
                appendLog("🗡️ 影の追撃ヒット！\n");
                appendLog(player.attack(enemy));
            }
        } else {
            appendLog("⚔️ ゆうしゃ の必殺技 「ブレイブスラッシュ」！ (MP -" + mpCost + ")\n");
            showFloatingPopup("⚔️ BRAVE SLASH!", ACCENT_GOLD, 780, 35);
            appendLog(player.attack(enemy));
            if (enemy.isAlive() && Math.random() < 0.35) {
                appendLog("💥 会心の一撃！（追加ダメージ）\n");
                appendLog(player.attack(enemy));
            }
        }

        updateDisplay();
        if (handleEnemyDefeated()) {
            return;
        }

        executeEnemyTurn();
    }

    private void applyEnemyAttackWithGuard() {
        int hpBefore = player.getHp();
        String result = enemy.attack(player);

        if (isGuarding) {
            int rawDamage = Math.max(0, hpBefore - player.getHp());
            int reducedDamage = (int) Math.round(rawDamage * 0.6);
            int finalHp = Math.min(player.getMaxHp(), player.getHp() + reducedDamage);
            player.setHp(finalHp);
            int actualDamage = Math.max(0, hpBefore - finalHp);
            appendLog("🛡️ 防御成功！ダメージを軽減した！（被ダメージ: " + actualDamage + "）\n");
            showFloatingPopup("🛡️ GUARD! -" + actualDamage, new Color(74, 222, 128), 160, 35);
        } else {
            appendLog(result);
            int taken = Math.max(0, hpBefore - player.getHp());
            if (taken > 0) {
                showFloatingPopup("-" + taken + " HP", new Color(248, 113, 113), 160, 35);
            }
        }
    }

    private void executeEnemyTurn() {
        if (currentplayerlevel == 2) {
            applyEnemyAttackWithGuard();
            if (player.isAlive() && Math.random() < 0.30) {
                appendLog("🗡️💜 ダークナイト の 「暗黒斬り」！紫の魔力が刃を包む！\n");
                showFloatingPopup("💜 DARK SLASH!", new Color(192, 132, 252), 160, 75);
                applyEnemyAttackWithGuard();
            }
        } else if (currentplayerlevel == 3 && "インフェルノドラゴン".equals(enemy.getName())) {
            if (dragonCharging) {
                dragonCharging = false;
                appendLog("🔥🌋 インフェルノドラゴン の 「マグマブレス」！強烈な炎が襲いかかる！\n");
                applyEnemyAttackWithGuard();
                if (player.isAlive()) {
                    applyEnemyAttackWithGuard();
                }
            } else if (Math.random() < 0.4) {
                dragonCharging = true;
                appendLog("⚠️ インフェルノドラゴン は深く息を吸い込み、炎を溜めている…（「防御」で備えよう！）\n");
                showFloatingPopup("⚠️ CHARGING...", new Color(251, 146, 60), 780, 35);
            } else {
                applyEnemyAttackWithGuard();
            }
        } else if (currentplayerlevel == 4) {
            if (!demonRageTriggered && enemy.getHp() <= enemy.getMaxHp() / 2) {
                demonRageTriggered = true;
                appendLog("👿⚡ 魔王のHPが半分以下に！『怒りのレイジモード』が発動した！\n");
                showFloatingPopup("👿 RAGE MODE!", new Color(244, 63, 94), 780, 35);
            }
            applyEnemyAttackWithGuard();
            if (demonRageTriggered && player.isAlive() && Math.random() < 0.35) {
                appendLog("🌑 魔王の追撃 「闇の波動」！\n");
                applyEnemyAttackWithGuard();
            }
        } else {
            applyEnemyAttackWithGuard();
        }

        isGuarding = false;
        updateDisplay();

        if (!player.isAlive()) {
            appendLog(player.getName() + " はたおれた… ゲームオーバー（Game Over）\n");
            playerImageLabel.setEnabled(false);
            endGame();
            return;
        }

        appendLog("--------------------------------------------\n");
    }

    public BattleGame() {
        isLoaded = false;
        loadedItem1 = null;
        loadedItem2 = null;
        loadedItem3 = null;
        selectAndLoadSlot();

        playBGM("BGM.wav");
        setTitle("ターンせいコマンドバトル - スロット " + currentSaveSlot);
        setSize(1300, 820);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);

        ImageIcon bgIcon = new ImageIcon("background.png");
        bgImage = (bgIcon.getIconWidth() > 0) ? bgIcon.getImage() : null;

        battleArenaPanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(BG_DARK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        playerImageLabel = new JLabel("", JLabel.CENTER);
        enemyImageLabel = new JLabel("", JLabel.CENTER);

        playerImageLabel.setBounds(140, 60, 380, 380);
        enemyImageLabel.setBounds(760, 60, 380, 380);

        floatingPopupLabel = new JLabel("", JLabel.CENTER);
        floatingPopupLabel.setFont(new Font("MS ゴシック", Font.BOLD, 22));
        floatingPopupLabel.setVisible(false);

        battleArenaPanel.add(floatingPopupLabel);
        battleArenaPanel.add(playerImageLabel);
        battleArenaPanel.add(enemyImageLabel);

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setBackground(BG_DARK);
        bottomPanel.setBorder(new EmptyBorder(8, 14, 12, 14));

        JPanel buttonPanel = new JPanel(new GridLayout(1, 8, 6, 0));
        buttonPanel.setBackground(BG_DARK);

        attackButton = new JButton("こうげきする");
        specialButton = new JButton("必殺技");
        guardButton = new JButton("防御する");
        healButton = new JButton("回復する");
        runButton = new JButton("にげる");
        itemButton = new JButton("アイテム");
        saveButton = new JButton("save");
        restartButton = new JButton("リスタート");
        restartButton.setEnabled(false);

        styleActionButton(attackButton, new Color(220, 38, 38), Color.WHITE);
        styleActionButton(specialButton, new Color(234, 88, 12), Color.WHITE);
        styleActionButton(guardButton, new Color(14, 116, 144), Color.WHITE);
        styleActionButton(healButton, new Color(22, 163, 74), Color.WHITE);
        styleActionButton(runButton, new Color(100, 116, 139), Color.WHITE);
        styleActionButton(itemButton, new Color(37, 99, 235), Color.WHITE);
        styleActionButton(saveButton, new Color(79, 70, 229), Color.WHITE);
        styleActionButton(restartButton, new Color(161, 98, 7), Color.WHITE);

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                GameSaveManager.saveGameDataToSlot(currentSaveSlot, playerChoice, currentplayerlevel, player.getHp(), player.getLevel(), enemy.getHp(), itemBox);
                appendLog("💾 ゲームデータをデータベースに正常に保存しました！（MP: " + playerMp + "/" + playerMaxMp + ", Gold: " + playerGold + "G）\n");
                appendLog("--------------------------------------------\n");
            }
        });

        buttonPanel.add(attackButton);
        buttonPanel.add(specialButton);
        buttonPanel.add(guardButton);
        buttonPanel.add(healButton);
        buttonPanel.add(runButton);
        buttonPanel.add(itemButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(restartButton);

        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                isLoaded = false;
                loadedEnemyHp = -1;
                loadedItem1 = null;
                loadedItem2 = null;
                loadedItem3 = null;
                selectAndLoadSlot();

                if (isLoaded) {
                    initPlayerByChoice(playerChoice);
                    for (int i = 1; i < currentLevel; i++) {
                        player.levelUp();
                    }
                    player.setHp(currentHp);
                    setupMpForPlayer(playerChoice, player.getLevel(), true);
                    itemBox[0] = createItemByName(loadedItem1);
                    itemBox[1] = createItemByName(loadedItem2);
                    itemBox[2] = createItemByName(loadedItem3);
                } else {
                    currentplayerlevel = 1;
                    playerGold = 100;
                    choicePlayer();
                    setupMpForPlayer(playerChoice, player.getLevel(), true);
                    itemBox[0] = new Herb();
                    itemBox[1] = new Bomb();
                    itemBox[2] = new Herb();
                }

                spawnEnemyForStage(currentplayerlevel);

                if (isLoaded && loadedEnemyHp >= 0) {
                    enemy.setHp(loadedEnemyHp);
                }

                updateCharacterSprites();
                playerImageLabel.setEnabled(true);
                enemyImageLabel.setEnabled(true);

                setBattleButtonsEnabled(true);
                restartButton.setEnabled(false);

                logTextArea.setText("=== ゲームをリスタートしました！ ===\n");
                if (isLoaded) {
                    appendLog("📂 セーブスロット " + currentSaveSlot + " をロードしました！ (Stage: " + currentplayerlevel + ")\n");
                }
                appendLog("野生の " + enemy.getName() + " が現れた！\n");
                updateDisplay();
            }
        });

        statusLabel = new JLabel("ここにステータスがひょうじされます", JLabel.CENTER);
        statusLabel.setFont(new Font("MS ゴシック", Font.BOLD, 15));
        statusLabel.setForeground(ACCENT_GOLD);
        statusLabel.setBorder(new EmptyBorder(4, 8, 6, 8));

        playerHpBar = new JProgressBar();
        playerMpBar = new JProgressBar();
        enemyHpBar = new JProgressBar();

        styleProgressBar(playerHpBar, new Color(34, 197, 94));
        styleProgressBar(playerMpBar, new Color(56, 189, 248));
        styleProgressBar(enemyHpBar, new Color(239, 68, 68));

        JPanel hpPanel = new JPanel(new GridLayout(3, 1, 0, 4));
        hpPanel.setBackground(PANEL_DARK);
        hpPanel.add(playerHpBar);
        hpPanel.add(playerMpBar);
        hpPanel.add(enemyHpBar);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(PANEL_DARK);
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        statusPanel.add(statusLabel, BorderLayout.NORTH);
        statusPanel.add(hpPanel, BorderLayout.SOUTH);

        logTextArea = new JTextArea(7, 30);
        logTextArea.setEditable(false);
        logTextArea.setBackground(PANEL_DARK);
        logTextArea.setForeground(TEXT_LIGHT);
        logTextArea.setFont(new Font("MS ゴシック", Font.PLAIN, 13));
        logTextArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scrollPane = new JScrollPane(logTextArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 1));

        bottomPanel.add(statusPanel, BorderLayout.NORTH);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(battleArenaPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        if (isLoaded) {
            itemBox[0] = createItemByName(loadedItem1);
            itemBox[1] = createItemByName(loadedItem2);
            itemBox[2] = createItemByName(loadedItem3);
        } else {
            itemBox[0] = new Herb();
            itemBox[1] = new Bomb();
            itemBox[2] = new Herb();
        }

        attackButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int enemyBefore = enemy.getHp();
                String playerResult = player.attack(enemy);
                appendLog(playerResult);
                int dealt = Math.max(0, enemyBefore - enemy.getHp());
                if (dealt > 0) {
                    showFloatingPopup("-" + dealt + " HP", new Color(250, 204, 21), 780, 35);
                }
                updateDisplay();

                if (handleEnemyDefeated()) {
                    return;
                }

                executeEnemyTurn();
            }
        });

        specialButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performClassSpecialSkill();
            }
        });

        guardButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                isGuarding = true;
                playerMp = Math.min(playerMaxMp, playerMp + 8);
                appendLog("🛡️ " + player.getName() + " は防御態勢をとった！（被ダメージ60%軽減 / MP +8）\n");
                showFloatingPopup("🛡️ GUARD! (+8 MP)", new Color(56, 189, 248), 160, 35);
                updateDisplay();

                executeEnemyTurn();
            }
        });

        healButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int hpBefore = player.getHp();
                String healResult = player.heal();
                appendLog(healResult);
                playerMp = Math.min(playerMaxMp, playerMp + 5);
                int healed = Math.max(0, player.getHp() - hpBefore);
                showFloatingPopup("+" + healed + " HP", new Color(74, 222, 128), 160, 35);
                updateDisplay();

                executeEnemyTurn();
            }
        });

        runButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentplayerlevel == 4) {
                    appendLog("「" + enemy.getName() + "」 からは逃げられない！ 決戦に集中しろ！\n");
                    appendLog("--------------------------------------------\n");
                    return;
                }

                appendLog(player.getName() + " は逃げ出そうとした！\n");

                if (Math.random() < 0.5) {
                    appendLog("うまくにげきれた！次の敵を探すか、リスタートで選び直せます。\n");
                    spawnEnemyForStage(currentplayerlevel);
                    updateCharacterSprites();
                    appendLog("新しい " + enemy.getName() + " が現れた！\n");
                    appendLog("--------------------------------------------\n");
                    updateDisplay();
                } else {
                    appendLog("しかし にげきれなかった！\n");
                    executeEnemyTurn();
                }
            }
        });

        itemButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String[] choices = new String[10];
                for (int i = 0; i < itemBox.length; i++) {
                    if (itemBox[i] != null) {
                        choices[i] = "スロット " + (i + 1) + " : " + itemBox[i].getName();
                    } else {
                        choices[i] = "スロット " + (i + 1) + " : (からっぽ)";
                    }
                }

                Object selected = JOptionPane.showInputDialog(
                    BattleGame.this,
                    "使用するアイテムを選択してください",
                    "アイテムボックス (最大10個)",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    choices,
                    choices[0]
                );

                if (selected == null) { return; }

                int selectedIndex = -1;
                for (int i = 0; i < choices.length; i++) {
                    if (choices[i].equals(selected)) {
                        selectedIndex = i;
                        break;
                    }
                }

                Item selectedItem = itemBox[selectedIndex];
                if (selectedItem == null) {
                    appendLog("そのスロットはからっぽです！\n");
                    return;
                }

                String resultLog = selectedItem.use(player, enemy);
                itemBox[selectedIndex] = null;
                appendLog(resultLog + "\n");
                updateDisplay();

                if (handleEnemyDefeated()) {
                    return;
                }

                executeEnemyTurn();
            }
        });

        if (!isLoaded) {
            choicePlayer();
            setupMpForPlayer(playerChoice, player.getLevel(), true);
        } else {
            initPlayerByChoice(playerChoice);
            for (int i = 1; i < currentLevel; i++) {
                player.levelUp();
            }
            player.setHp(currentHp);
            setupMpForPlayer(playerChoice, player.getLevel(), true);
        }

        spawnEnemyForStage(currentplayerlevel);

        if (isLoaded && loadedEnemyHp >= 0) {
            enemy.setHp(loadedEnemyHp);
        }

        updateCharacterSprites();
        updateDisplay();

        if (isLoaded) {
            appendLog("📂 セーブスロット " + currentSaveSlot + " のデータをロードしました！ (Stage: " + currentplayerlevel + ")\n");
        }
        appendLog("野生の " + enemy.getName() + " が現れた！\n");
    }

    public static void main(String[] args) {
        int startChoice = JOptionPane.showOptionDialog(
            null,
            "ゲームを開始しますか？",
            "START",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            new String[] { "START" },
            "START"
        );

        if (startChoice != 0) {
            return;
        }

        BattleGame game = new BattleGame();
        game.setVisible(true);
    }

    private void setBattleButtonsEnabled(boolean enabled) {
        attackButton.setEnabled(enabled);
        specialButton.setEnabled(enabled);
        guardButton.setEnabled(enabled);
        healButton.setEnabled(enabled);
        runButton.setEnabled(enabled);
        itemButton.setEnabled(enabled);
        saveButton.setEnabled(enabled);
    }

    private void updateDisplay() {
        statusLabel.setText(String.format(
                "【%s】 LV: %d | Gold: %dG  vs  【%s】 (スロット: %d)",
                player.getName(), player.getLevel(), playerGold, enemy.getName(), currentSaveSlot));

        playerHpBar.setMaximum(player.getMaxHp());
        playerHpBar.setValue(player.getHp());
        playerHpBar.setString(player.getName() + " HP: " + player.getHp() + "/" + player.getMaxHp());

        playerMpBar.setMaximum(playerMaxMp);
        playerMpBar.setValue(playerMp);
        playerMpBar.setString(player.getName() + " MP: " + playerMp + "/" + playerMaxMp);

        enemyHpBar.setMaximum(enemy.getMaxHp());
        enemyHpBar.setValue(enemy.getHp());
        enemyHpBar.setString(enemy.getName() + " HP: " + enemy.getHp() + "/" + enemy.getMaxHp());
    }

    private void endGame() {
        setBattleButtonsEnabled(false);
        restartButton.setEnabled(true);
        appendLog("【ゲームしゅうりょう（Game End）】リスタートボタンを押すと最初から遊べます。\n");
    }

    private void choicePlayer() {
        int choice = JOptionPane.showOptionDialog(
                this,
                "しよう（Use）するキャラクターをせんたく（Select）してください",
                "キャラクターせんたく（Select）",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[] { "ゆうしゃ（Hero）", "まほうつかい（Mage）", "ninja"},
                null);
        playerChoice = choice + 1;
        initPlayerByChoice(playerChoice);
    }

    private void initPlayerByChoice(int choiceNum) {
        if (choiceNum == 2) {
            player = new Player("まほうつかい（Mage）", 120, 130, 15, "Aelina.png");
        } else if (choiceNum == 3) {
            player = new Player("ninja（ninja）", 110, 140, 12, "Picture2.png");
        } else {
            player = new Player("ゆうしゃ（Hero）", 150, 120, 15, "sagar.png");
        }
    }

    public static void loadGameVariables(int playerNo, int stage, int hp, int level, int enemyHp, String item1, String item2, String item3) {
        playerChoice = playerNo;
        currentplayerlevel = stage;
        currentHp = hp;
        currentLevel = level;
        loadedEnemyHp = enemyHp;
        isLoaded = true;
        loadedItem1 = item1;
        loadedItem2 = item2;
        loadedItem3 = item3;
    }

    private void playBGM(String musicFile) {
        try {
            java.io.File file = new java.io.File(musicFile);
            if (file.exists()) {
                javax.sound.sampled.AudioInputStream audioStream = javax.sound.sampled.AudioSystem.getAudioInputStream(file);
                javax.sound.sampled.Clip clip = javax.sound.sampled.AudioSystem.getClip();
                clip.open(audioStream);
                clip.loop(javax.sound.sampled.Clip.LOOP_CONTINUOUSLY);
                clip.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addItemToBox(Item item) {
        for (int i = 0; i < itemBox.length; i++) {
            if (itemBox[i] == null) {
                itemBox[i] = item;
                appendLog("アイテムボックスのスロット " + (i + 1) + " に " + item.getName() + " を追加しました。\n");
                return;
            }
        }
        appendLog("アイテムボックスがいっぱいです！ " + item.getName() + " は拾えませんでした。\n");
    }
}