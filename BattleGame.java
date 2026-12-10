import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;

public class BattleGame extends JFrame {
    final private JLabel statusLabel;
    private JTextArea logTextArea;
    final private JButton attackButton;
    final private JButton speedButton;
    final private JButton skillButton;
    final private JButton potionButton;
    final private JButton itemButton;
    private JButton backButton;
    private JButton saveButton;
    private int playerX = 40;
    private int playerY = 50;
    final private JLabel backgroundLabel;
    final private JLabel playerImageLabel;
    final private JLabel enemyImageLabel;
    final private JProgressBar playerHpBar;
    final private JProgressBar enemyHpBar;

    private Player player;
    private Enemy enemy;
    private int currentLevel = 1;
    private int enemyCount = 0;
    private int potionUseCount = 0;
    private final int MAX_POTION_USE = 3;
    private boolean isInfinityWar = false;
    private int totalInfinityKills = 0;
    private int skillUseCount = 0;
    private int totalPotionsUsedOverall = 0;
    private int totalSkillsUsedOverall = 0;
    private int totalShieldsUsedOverall = 0;

    private int getMaxPotionUse() {
        return Math.min(7, Math.max(3, currentLevel + 2));
    }

    private int getMaxSkillUse() {
        if (isInfinityWar) return 4;
        if (currentLevel <= 2) {
            return 0;
        } else if (currentLevel == 3 || currentLevel == 4) {
            return 2;
        } else {
            return 4;
        }
    }

    private Clip bgmClip;
    private Clip sfxClip;
    private Item[] itemBox = new Item[10];
    // MONSTAR AI SYSTEM
    private Timer enemyAiTimer;
    private long lastEnemyAttackTime = 0;
    private boolean battleEnded = false;
    private boolean enemyAggro = false;
    private boolean isBreakTime = false;
    // SAFE SHIELD SYSTEM
    private JButton safeZoneButton;
    private JLabel shieldLabel;

    private int safeZoneUseCount = 0;
    private final int MAX_SAFE_ZONE_USE = 3;

    private boolean safeZoneActive = false;
    private Timer safeZoneTimer;
    private int safeZoneSeconds = 3;
    private boolean isSaving = false;
    private int gold = 100;
    private JButton shopButton;
    private JLabel goldLabel;
    // एनिमेसन र ड्यामेज पप-अपका लागि भेरिएबलहरू
    private String floatingText = "";
    private int floatingTextX = 0;
    private int floatingTextY = 0;
    private int floatingTextAlpha = 0;
    private Color floatingTextColor = Color.YELLOW;

    private int shakeOffsetX = 0;
    private int shakeFrames = 0;
    private Timer effectTimer;

    private void playBGM(String fileName) {
        try {
            if (bgmClip != null && bgmClip.isRunning()) {
                bgmClip.stop();
                bgmClip.close();
            }

            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(new File(fileName));

            bgmClip = AudioSystem.getClip();
            bgmClip.open(audio);

            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgmClip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopBGM() {
        if (bgmClip != null) {
            bgmClip.stop();
            bgmClip.flush();
            bgmClip.close();
            bgmClip = null;
        }
    }

   
    private void playSound(String fileName) {
        try {
            stopSound(); // पुरानो साउन्ड छ भने रोक्ने
            File soundFile = new File(fileName);
            AudioInputStream audio = AudioSystem.getAudioInputStream(soundFile);
            sfxClip = AudioSystem.getClip();
            sfxClip.open(audio);
            sfxClip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopSound() {
        if (sfxClip != null) {
            sfxClip.stop();
            sfxClip.close();
            sfxClip = null;
        }
    }

    private void showVictoryScreen() {
        // गेम क्लियर हुँदा कमाएको जति गोल्ड छ, अगाडिको HomeScreen मा जम्मा गर्ने
    if (gold > 0) {
        HomeScreen.bankGold += gold;
        JOptionPane.showMessageDialog(
            this,
            "🏆 GAME CLEAR! 🏆\n" +
            "तपाईंले कमाउनुभएको " + gold + " G अगाडिको स्क्रिनमा जम्मा भयो!\n" +
            "Total Lobby Gold: " + HomeScreen.bankGold + " G"
        );
    }
        playSound("gameclearsound.wav");

        JFrame victoryFrame = new JFrame("GAME CLEAR!");
        victoryFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        victoryFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel bg = new JLabel(new ImageIcon("gameclear.png"));
        bg.setBounds(0, 0, 1920, 1080);
        bg.setLayout(null);

        JButton homeButton = new JButton();
        homeButton.setBounds(800, 540, 460, 90);
        homeButton.setOpaque(false);
        homeButton.setContentAreaFilled(false);
        homeButton.setBorderPainted(false);
        homeButton.setFocusPainted(false);

        homeButton.addActionListener(e -> {
            victoryFrame.dispose();
            dispose();
           HomeScreen home = new HomeScreen(player);
            home.setVisible(true);
        });

        bg.add(homeButton);
        victoryFrame.add(bg);
        victoryFrame.setVisible(true);
        this.setVisible(false);
    }

   private void showGameOverScreen() {
        // खेलाडी मरे पनि त्यो खेलमा कमाएको जति गोल्ड छ, अगाडिको HomeScreen मा जम्मा गर्ने
        if (gold > 0) {
            HomeScreen.bankGold += gold;
            JOptionPane.showMessageDialog(
                this,
                "💀 GAME OVER! 💀\n" +
                "तपाईंले यो खेलमा कमाउनुभएको " + gold + " G सुरक्षित भयो!\n" +
                "Total Lobby Gold: " + HomeScreen.bankGold + " G"
            );
        }
        playSound("gameoversound.wav");

        JFrame gameOverFrame = new JFrame("GAME OVER");
        gameOverFrame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        gameOverFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ImageIcon icon = new ImageIcon("GAME OVER.png");
        Image img = icon.getImage();

        Image resizedImg = img.getScaledInstance(
                1420,
                700,
                Image.SCALE_SMOOTH
        );

        JLabel label = new JLabel(new ImageIcon(resizedImg));
        label.setLayout(null);

        // BACK TO HOME BUTTON
        JButton homeButton = new JButton();
        homeButton.setBounds(780, 520, 350, 55);
        homeButton.setOpaque(false);
        homeButton.setContentAreaFilled(false);
        homeButton.setBorderPainted(false);
        homeButton.setFocusPainted(false);

        homeButton.addActionListener(e -> {
            stopSound();
            gameOverFrame.dispose();
            dispose();
            stopBGM();

            HomeScreen home = new HomeScreen(player);
            home.setVisible(true);
        });

        // RETRY BUTTON
        JButton retryButton = new JButton();
        retryButton.setBounds(780, 420, 350, 55);
        retryButton.setOpaque(false);
        retryButton.setContentAreaFilled(false);
        retryButton.setBorderPainted(false);
        retryButton.setFocusPainted(false);

        retryButton.addActionListener(e -> {
            stopSound();
            gameOverFrame.dispose();
            dispose();

            player.setHp(player.getMaxHp());

            BattleGame game = new BattleGame(player, isInfinityWar);
            game.setVisible(true);
        });

        label.add(homeButton);
        label.add(retryButton);

        gameOverFrame.add(label);
        gameOverFrame.setVisible(true);
        this.setVisible(false);
    }

    
    private void shakePlayer() {
        int x = playerImageLabel.getX();
        int y = playerImageLabel.getY();

        javax.swing.Timer timer = new javax.swing.Timer(40, null);
        final int[] count = {0};

        timer.addActionListener(e -> {
            if (count[0] % 2 == 0) {
                playerImageLabel.setLocation(x + 10, y);
            } else {
                playerImageLabel.setLocation(x - 10, y);
            }

            count[0]++;

            if (count[0] >= 8) {
                playerImageLabel.setLocation(x, y);
                timer.stop();
            }
        });

        timer.start();
    }

    private void showThunderEffect() {
        int enemyX = enemyImageLabel.getX();
        int enemyY = enemyImageLabel.getY();

        JLabel lightning = new JLabel("⚡");
        lightning.setFont(new Font("Serif", Font.BOLD, 180));
        lightning.setForeground(Color.WHITE);
        lightning.setHorizontalAlignment(SwingConstants.CENTER);
        lightning.setBounds(enemyX + 100, enemyY - 120, 300, 300);

        JPanel flash = new JPanel();
        flash.setBackground(new Color(255, 255, 255, 170));
        flash.setOpaque(true);
        flash.setBounds(0, 0, getWidth(), getHeight());

        getLayeredPane().add(flash, JLayeredPane.POPUP_LAYER);
        getLayeredPane().add(lightning, JLayeredPane.POPUP_LAYER);
        getLayeredPane().repaint();

        Timer timer = new Timer(200, e -> {
            getLayeredPane().remove(flash);
            getLayeredPane().remove(lightning);
            getLayeredPane().repaint();
        });

        timer.setRepeats(false);
        timer.start();
    }

    private void showFireEffect() {
        JPanel fireFlash = new JPanel();
        fireFlash.setBackground(new Color(255, 80, 0, 150));
        fireFlash.setOpaque(true);
        fireFlash.setBounds(0, 0, getWidth(), getHeight());

        JLabel fire = new JLabel("🔥");
        fire.setFont(new Font("Serif", Font.BOLD, 180));
        fire.setForeground(Color.ORANGE);
        fire.setHorizontalAlignment(SwingConstants.CENTER);

        int enemyX = enemyImageLabel.getX();
        int enemyY = enemyImageLabel.getY();
        fire.setBounds(enemyX + 100, enemyY + 80, 300, 300);

        getLayeredPane().add(fireFlash, JLayeredPane.POPUP_LAYER);
        getLayeredPane().add(fire, JLayeredPane.POPUP_LAYER);
        getLayeredPane().repaint();

        Timer timer = new Timer(500, e -> {
            getLayeredPane().remove(fireFlash);
            getLayeredPane().remove(fire);
            getLayeredPane().repaint();
        });

        timer.setRepeats(false);
        timer.start();
    }

    // NORMAL ATTACK EFFECT
    private void showAttackEffect(int damage) {
        int x = enemyImageLabel.getX() + 150;
        int y = enemyImageLabel.getY() + 120;

        JLabel slash = new JLabel("⚔");
        slash.setFont(new Font("Serif", Font.BOLD, 110));
        slash.setForeground(Color.CYAN);
        slash.setBounds(x, y, 180, 150);

        JLabel damageLabel = new JLabel("-" + damage + " HP");
        damageLabel.setFont(new Font("Arial", Font.BOLD, 36));
        damageLabel.setForeground(Color.RED);
        damageLabel.setBounds(x + 30, y + 100, 200, 60);

        backgroundLabel.add(slash, 0);
        backgroundLabel.add(damageLabel, 0);
        backgroundLabel.repaint();

        final int[] count = {0};

        Timer timer = new Timer(30, e -> {
            count[0]++;
            slash.setLocation(x + (count[0] % 2 == 0 ? 15 : -15), y - count[0] * 2);
            damageLabel.setLocation(x + 30, y + 100 - count[0] * 3);

            if (count[0] >= 12) {
                backgroundLabel.remove(slash);
                backgroundLabel.remove(damageLabel);
                backgroundLabel.repaint();
                ((Timer) e.getSource()).stop();
            }
        });

        timer.start();
    }

    // ENEMY HIT EFFECT
    private void showPlayerHitEffect(int damage) {
        JLabel hit = new JLabel("💥");
        hit.setFont(new Font("Serif", Font.BOLD, 100));

        int x = playerImageLabel.getX() + 150;
        int y = playerImageLabel.getY() + 100;
        hit.setBounds(x, y, 180, 150);

        JLabel damageLabel = new JLabel("-" + damage + " HP");
        damageLabel.setFont(new Font("Arial", Font.BOLD, 32));
        damageLabel.setForeground(Color.RED);
        damageLabel.setBounds(x + 20, y + 100, 200, 50);

        backgroundLabel.add(hit, 0);
        backgroundLabel.add(damageLabel, 0);
        backgroundLabel.repaint();

        Timer timer = new Timer(450, e -> {
            backgroundLabel.remove(hit);
            backgroundLabel.remove(damageLabel);
            backgroundLabel.repaint();
            ((Timer) e.getSource()).stop();
        });

        timer.setRepeats(false);
        timer.start();
    }

    private void handleEnemyDefeat() {
        if (isBreakTime) return;
        isBreakTime = true;
        enemyAggro = false;

        playSound("sounds/enemy_dead.wav");
        logTextArea.append("★ " + enemy.getName() + " をたおした！\n");

        enemyImageLabel.setVisible(false);
        showEnemyDeathBox(enemy.getName());

        enemyCount++;
        totalInfinityKills++;
        player.gainExp(50);
        logTextArea.append("EXP +50!\n");

        if (isInfinityWar) {
            gold += 30;
            goldLabel.setText("Gold: " + gold + " G");
            logTextArea.append("♾ Infinity Kills: " + totalInfinityKills + " (+30 G)\n");

            // प्रत्येक ३० दुश्मन मारेपछि +10,000 Gold बोनस
            if (totalInfinityKills % 30 == 0) {
                gold += 10000;
                goldLabel.setText("Gold: " + gold + " G");
                playSound("sounds/victory.wav");
                showGoldPopup("+10,000 GOLD!");
                JOptionPane.showMessageDialog(
                    this,
                    "🎉 MILESTONE REACHED! 🎉\n" +
                    totalInfinityKills + " ENEMIES DEFEATED IN INFINITY WAR!\n" +
                    "Reward: +10,000 GOLD!\n" +
                    "Current Gold: " + gold + " G",
                    "INFINITY WAR BONUS",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

            // प्रत्येक १० किलमा Potion, Skill र Shield रिचार्ज
            if (totalInfinityKills % 10 == 0) {
                potionUseCount = 0;
                skillUseCount = 0;
                safeZoneUseCount = 0;
                safeZoneButton.setText("SAFE SHIELD (3)");
                safeZoneButton.setEnabled(true);
                skillButton.setEnabled(true);
                logTextArea.append("🔄 10 Kills Bonus: Potion, Skill & Shield Recharged!\n");
            }
        }

        Timer breakTimer = new Timer(2500, e -> {
            isBreakTime = false;

            // Story Mode मा मात्र ७ दुश्मनपछि Level र Background बदलिन्छ
            if (!isInfinityWar && enemyCount >= 7) {
                if (currentLevel >= 5) {
                    stopBGM();
                    playSound("sounds/victory.wav");
                    endGame();
                    showVictoryScreen();
                    return;
                }

                currentLevel++;
                enemyCount = 0;
                updateBackground();

                potionUseCount = 0;
                skillUseCount = 0;
                safeZoneUseCount = 0;

                gold += 50;
                goldLabel.setText("Gold: " + gold + " G");

                player.setMaxHp(player.getMaxHp() + 50);
                player.setHp(player.getMaxHp());
                player.setAtk(player.getAtk() + 10);

                safeZoneButton.setText("SAFE SHIELD (3)");
                safeZoneButton.setEnabled(true);
                skillButton.setEnabled(getMaxSkillUse() > 0);

                JOptionPane.showMessageDialog(
                    this,
                    "LEVEL " + currentLevel + " START!\n"
                    + "Max HP +50\n"
                    + "Attack +10\n"
                    + "HP fully recovered!"
                );
            }

            enemyImageLabel.setLocation(750, 50);
            enemyImageLabel.setVisible(true);
            spawnEnemy();
            updateDisplay();
        });
        breakTimer.setRepeats(false);
        breakTimer.start();
    }

    private void showEnemyDeathBox(String enemyName) {
        JLabel deathBox = new JLabel(
            "<html><center>💀 <b>" + enemyName + " DEFEATED!</b> 💀<br>"
            + "<span style='font-size:14px; color:#f1c40f;'>Recover HP now! Next enemy in 2.5s...</span></center></html>",
            SwingConstants.CENTER
        );
        deathBox.setFont(new Font("Arial", Font.BOLD, 22));
        deathBox.setForeground(Color.WHITE);
        deathBox.setOpaque(true);
        deathBox.setBackground(new Color(20, 20, 20, 210));
        deathBox.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
        deathBox.setBounds(370, 200, 460, 100);

        backgroundLabel.add(deathBox, 0);
        backgroundLabel.repaint();

        Timer removeTimer = new Timer(2400, e -> {
            backgroundLabel.remove(deathBox);
            backgroundLabel.repaint();
        });
        removeTimer.setRepeats(false);
        removeTimer.start();
    }

    private void startEnemyAI() {
        if (enemyAiTimer != null) {
            enemyAiTimer.stop();
        }

        enemyAiTimer = new Timer(40, e -> {
            if (isSaving || isBreakTime || !enemyAggro || battleEnded) {
                return;
            }

            int pX = playerImageLabel.getX();
            int eX = enemyImageLabel.getX();
            int distance = Math.abs(pX - eX);

            if (distance > 390) {
                int speed = isInfinityWar ? Math.min(14, 5 + (totalInfinityKills / 5)) : 5;
                if (eX > pX) {
                    enemyImageLabel.setLocation(eX - speed, enemyImageLabel.getY());
                } else {
                    enemyImageLabel.setLocation(eX + speed, enemyImageLabel.getY());
                }
            } else {
                if (safeZoneActive) {
                    return;
                }

                long attackCooldown = isInfinityWar
                    ? Math.max(500, 1200 - (totalInfinityKills * 20L))
                    : 1200;

                long now = System.currentTimeMillis();
                if (now - lastEnemyAttackTime >= attackCooldown) {
                    lastEnemyAttackTime = now;

                    int oldPlayerHp = player.getHp();
                    String result = enemy.attack(player);
                    int playerDamage = Math.max(0, oldPlayerHp - player.getHp());

                    if (playerDamage > 0) {
                        showPlayerHitEffect(playerDamage);
                        showDamageEffect("-" + playerDamage + "!", playerImageLabel.getX() + 180, playerImageLabel.getY() + 80, Color.RED, true);
                    }

                    logTextArea.append("MONSTAR ATTACK! " + result + "\n");
                    updateDisplay();

                    if (!player.isAlive()) {
                        battleEnded = true;
                        enemyAiTimer.stop();
                        stopBGM();
                        showGameOverScreen();
                    }
                }
            }
        });

        enemyAiTimer.start();
    }

    private void updateBackground() {
        String bgFile = "sky.png";

        if (isInfinityWar) {
            bgFile = "finalbattle.jpg";
        } else if (currentLevel == 1) {
            bgFile = "sky.png";
        } else if (currentLevel == 2) {
            bgFile = "marubhumi.jpg";
        } else if (currentLevel == 3) {
            bgFile = "fier.jpg";
        } else if (currentLevel == 4) {
            bgFile = "dark.jpg";
        } else if (currentLevel >= 5) {
            bgFile = "finalbattle.jpg";
        }

        File file = new File(bgFile);
        if (file.exists()) {
            ImageIcon icon = new ImageIcon(bgFile);
            Image scaled = icon.getImage().getScaledInstance(1200, 600, Image.SCALE_SMOOTH);
            backgroundLabel.setIcon(new ImageIcon(scaled));
        } else {
            backgroundLabel.setIcon(new ImageIcon("sky.png"));
        }
        backgroundLabel.repaint();
    }

    private void showDamageEffect(String text, int x, int y, Color color, boolean shakeScreen) {
        this.floatingText = text;
        this.floatingTextX = x;
        this.floatingTextY = y;
        this.floatingTextAlpha = 255;
        this.floatingTextColor = color;
        if (shakeScreen) {
            this.shakeFrames = 8;
        }
    }

    private void showGoldPopup(String text) {
        JWindow popup = new JWindow(this);
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 20));
        label.setForeground(new Color(255, 215, 0));
        label.setOpaque(true);
        label.setBackground(new Color(30, 30, 30, 220));
        label.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 2));

        popup.add(label);
        popup.setSize(180, 45);
        popup.setLocationRelativeTo(this);
        popup.setVisible(true);

        Timer t = new Timer(1500, e -> popup.dispose());
        t.setRepeats(false);
        t.start();
    }

    public BattleGame(Player player) {
        this(player, null, false);
    }

    public BattleGame(Player player, boolean isInfinityWar) {
        this(player, null, isInfinityWar);
    }

   public BattleGame(GameSaveManager.SaveData data) {
    this(createPlayerFromSave(data), data,
         data != null && ((data.slotName != null && data.slotName.toUpperCase().contains("INFINITY")) || data.playerMaxHp >= 500));
}

    private BattleGame(Player player, GameSaveManager.SaveData data, boolean isInfinityWar) {
        this.player = player;
        this.isInfinityWar = isInfinityWar;

        // Infinity War मा मात्र सुरुवाती HP 500 बनाउने
        if (isInfinityWar && data == null) {
            player.setMaxHp(500);
            player.setHp(500);
        }

        if (data != null) {
            currentLevel = data.currentStage;
            enemyCount = data.enemyDefeated;
            totalInfinityKills = data.enemyDefeated;
            potionUseCount = data.usedPotion;
            totalPotionsUsedOverall = data.usedPotion;
            skillUseCount = data.usedSkill;
            totalSkillsUsedOverall = data.usedSkill;
            safeZoneUseCount = data.usedsafeZone;
            totalShieldsUsedOverall = data.usedsafeZone;
            gold = data.Gold;
        }

        setTitle(isInfinityWar ? "RPG BATTLE GAME - INFINITY WAR" : "RPG BATTLE GAME");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        playBGM("sounds/bgm.wav");
        BGMPlayer.stopMusic();

        backgroundLabel = new JLabel(new ImageIcon("sky.png")) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.translate(shakeOffsetX, 0);
                super.paintComponent(g);

                if (floatingTextAlpha > 0 && !floatingText.isEmpty()) {
                    g2d.setFont(new Font("Arial", Font.BOLD, 34));
                    g2d.setColor(new Color(0, 0, 0, floatingTextAlpha));
                    g2d.drawString(floatingText, floatingTextX + 2, floatingTextY + 2);

                    g2d.setColor(new Color(
                        floatingTextColor.getRed(),
                        floatingTextColor.getGreen(),
                        floatingTextColor.getBlue(),
                        floatingTextAlpha
                    ));
                    g2d.drawString(floatingText, floatingTextX, floatingTextY);
                }
            }
        };
        backgroundLabel.setLayout(null);

        playerImageLabel = new JLabel("", JLabel.CENTER);
        enemyImageLabel = new JLabel("", JLabel.CENTER);
        playerImageLabel.setBounds(40, 50, 500, 500);
        enemyImageLabel.setBounds(550, 50, 500, 500);
        backgroundLabel.add(playerImageLabel);
        backgroundLabel.add(enemyImageLabel);
        setupKeyboardControls();

        statusLabel = new JLabel("ステータス表示", JLabel.CENTER);
        statusLabel.setFont(new Font("MS ゴシック", Font.BOLD, 14));

        logTextArea = new JTextArea(8, 30);
        logTextArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logTextArea);

        attackButton = new JButton("こうげき");
        speedButton = new JButton("speed");
        skillButton = new JButton("skill");
        skillButton.setEnabled(getMaxSkillUse() > 0);
        potionButton = new JButton("potion");
        itemButton = new JButton("item");
        saveButton = new JButton("SAVE");
        shopButton = new JButton("SHOP");
        backButton = new JButton("BACK / QUIT");
backButton.setFocusable(false);
backButton.setBackground(new Color(180, 40, 40));
backButton.setForeground(Color.WHITE);

backButton.addActionListener(e -> {
    isSaving = true; // पपअप खुल्दा दुश्मनलाई रोक्न
    int confirm = JOptionPane.showConfirmDialog(
        this,
        "के तपाईं गेम छोडेर Character Select स्क्रिनमा फर्किन चाहनुहुन्छ?\n(सेभ नगरेको प्रगति हराउनेछ!)",
        "Quit to Character Select",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE
    );

    if (confirm == JOptionPane.YES_OPTION) {
        battleEnded = true;
        if (enemyAiTimer != null) enemyAiTimer.stop();
        if (safeZoneTimer != null) safeZoneTimer.stop();
        if (effectTimer != null) effectTimer.stop();
        stopBGM();
        dispose();
     if (gold > 0) {
        HomeScreen.bankGold += gold;
       }
        // सिधै Character Select स्क्रिनमा फर्किने
        new CharacterSelect().setVisible(true);
    } else {
        isSaving = false;
        this.requestFocusInWindow();
    }
});
        safeZoneButton = new JButton("SAFE SHIELD (3)");

        safeZoneButton.setFocusable(false);
        attackButton.setFocusable(false);
        potionButton.setFocusable(false);
        skillButton.setFocusable(false);
        itemButton.setFocusable(false);
        saveButton.setFocusable(false);
        shopButton.setFocusable(false);

        shopButton.addActionListener(e -> {
            isSaving = true;
            openShop();
            isSaving = false;
            this.requestFocusInWindow();
        });

        goldLabel = new JLabel("Gold: " + gold + " G");
        goldLabel.setForeground(new Color(255, 215, 0));
        goldLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        safeZoneButton.addActionListener(e -> activateSafeZone());

        playerHpBar = new JProgressBar();
        enemyHpBar = new JProgressBar();
        playerHpBar.setStringPainted(true);
        enemyHpBar.setStringPainted(true);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(attackButton);
        buttonPanel.add(skillButton);
        buttonPanel.add(potionButton);
        buttonPanel.add(itemButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(safeZoneButton);
        buttonPanel.add(shopButton);
        buttonPanel.add(goldLabel);
        buttonPanel.add(backButton);

        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(backgroundLabel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        itemBox[0] = new Herb();
        itemBox[1] = new Bomb();
        itemBox[2] = new ThunderStick();
        itemBox[3] = new FireOrb();
        // HomeScreen बाट किनेका बमहरू सिधै Item Box मा राख्ने
        if (!HomeScreen.purchasedBombs.isEmpty()) {
            int slot = 4; // स्लट 0, 1, 2, 3 मा पहिलेकै आइटम छन्, त्यसैले 4 बाट राख्ने
            for (Item bomb : HomeScreen.purchasedBombs) {
                if (slot < itemBox.length) {
                    itemBox[slot] = bomb;
                    slot++;
                }
            }
            HomeScreen.purchasedBombs.clear();
            HomeScreen.saveBankData();
        }

        attackButton.addActionListener(e -> {
            if (isBreakTime || battleEnded) {
                return;
            }

            if (!enemyAggro) {
                enemyAggro = true;
            }
            lastEnemyAttackTime = System.currentTimeMillis();

            playSound("sounds/attack.wav");

            int oldEnemyHp = enemy.getHp();
            String playerResult = player.attack(enemy);
            logTextArea.append(playerResult);

            int damage = Math.max(0, oldEnemyHp - enemy.getHp());

            // २५% सम्भावना (0.25) मा CRITICAL HIT लाग्ने लजिक
            boolean isCritical = (damage > 0 && Math.random() < 0.25);
            if (isCritical) {
                int bonusCritDamage = damage; // डबल (2x) ड्यामेज बनाउने
                enemy.setHp(Math.max(0, enemy.getHp() - bonusCritDamage));
                damage += bonusCritDamage;
                logTextArea.append("💥 CRITICAL HIT!! (2x Damage: -" + damage + " HP!)\n");
            }

            if (damage > 0) {
                showAttackEffect(damage);
                if (isCritical) {
                    showDamageEffect("CRITICAL! -" + damage + "!", enemyImageLabel.getX() + 130, enemyImageLabel.getY() + 70, Color.ORANGE, true);
                } else {
                    showDamageEffect("-" + damage + "!", enemyImageLabel.getX() + 180, enemyImageLabel.getY() + 80, Color.YELLOW, false);
                }
            }

            updateDisplay();

            if (!enemy.isAlive()) {
                handleEnemyDefeat();
                return;
            }

            if (safeZoneActive) {
                logTextArea.append("🛡 Safe Shield active! Enemy attack blocked (0 damage)!\n");
                showDamageEffect("BLOCKED!", playerImageLabel.getX() + 160, playerImageLabel.getY() + 80, Color.CYAN, false);
                updateDisplay();
            } else {
                int oldPlayerHp = player.getHp();
                String enemyResult = enemy.attack(player);
                logTextArea.append(enemyResult);

                int playerDamage = Math.max(0, oldPlayerHp - player.getHp());
                if (playerDamage > 0) {
                    showPlayerHitEffect(playerDamage);
                    showDamageEffect("-" + playerDamage + "!", playerImageLabel.getX() + 180, playerImageLabel.getY() + 80, Color.RED, true);
                }

                updateDisplay();

                if (!player.isAlive()) {
                    battleEnded = true;
                    if (enemyAiTimer != null) enemyAiTimer.stop();
                    logTextArea.append(player.getName() + " はたおれた… GAME OVER\n");
                    playerImageLabel.setEnabled(false);
                    stopBGM();
                    showGameOverScreen();
                }
            }
        });

        skillButton.addActionListener(e -> {
            if (safeZoneActive) return;
            if (isBreakTime) return;

            int maxSkill = getMaxSkillUse();

            if (maxSkill == 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Stage " + currentLevel + " मा Skill प्रयोग गर्न मिल्दैन!"
                );
                return;
            }

            if (skillUseCount >= maxSkill) {
                JOptionPane.showMessageDialog(
                    this,
                    "Stage " + currentLevel + " मा जम्मा " + maxSkill + " पटक मात्र Skill प्रयोग गर्न मिल्छ!"
                );
                return;
            }

            enemyAggro = true;
            lastEnemyAttackTime = System.currentTimeMillis();

            skillUseCount++;
            totalSkillsUsedOverall++;

            playSound("sounds/skill.wav");

            String result = player.skillAttack(enemy);

            logTextArea.append(result + "\n");
            logTextArea.append("Skill Used: " + skillUseCount + " / " + maxSkill + "\n");

            updateDisplay();

            if (!enemy.isAlive()) {
                handleEnemyDefeat();
            }
        });

        potionButton.addActionListener(e -> {
            isSaving = true;

            try {
                int maxPotion = getMaxPotionUse();

                if (potionUseCount >= maxPotion) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Stage " + currentLevel + " मा जम्मा " + maxPotion + " वटा Potion मात्र प्रयोग गर्न मिल्छ!"
                    );
                    return;
                }

                String result = player.usePotion();

                if (isInfinityWar) {
                    int bonusHeal = 150;
                    int newHp = Math.min(player.getMaxHp(), player.getHp() + bonusHeal);
                    player.setHp(newHp);
                    result += " (♾ Infinity Boost: +" + bonusHeal + " Extra HP!)";
                }

                potionUseCount++;
                totalPotionsUsedOverall++;

                logTextArea.append(result + "\n");
                logTextArea.append("Potion Used: " + potionUseCount + " / " + maxPotion + "\n");

                updateDisplay();
            } finally {
                isSaving = false;
                this.requestFocusInWindow();
            }
        });

        saveButton.addActionListener(e -> {
            isSaving = true;

            try {
                String slotName = JOptionPane.showInputDialog(
                    this,
                    "Enter Save Slot Name:"
                );

                if (slotName == null || slotName.trim().isEmpty()) {
                    return;
                }

                int playerId = getAutoPlayerId(player.getName());
               String finalSlotName = isInfinityWar
              ? "[INFINITY] " + slotName.trim() + " [INFINITY]"
                 : slotName.trim();

                GameSaveManager.saveFullGameData(
                    playerId,
                    finalSlotName,
                    player,
                    enemy,
                    currentLevel,
                    totalPotionsUsedOverall,
                    totalSkillsUsedOverall,
                    totalInfinityKills,
                    totalShieldsUsedOverall,
                    gold
                );
            } finally {
                isSaving = false;
                this.requestFocusInWindow();
            }
        });

        itemButton.addActionListener(e -> {
            isSaving = true;

            try {
                if (safeZoneActive) {
                    return;
                }
                enemyAggro = true;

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

                if (selected == null) {
                    return;
                }

                int selectedIndex = -1;
                for (int i = 0; i < choices.length; i++) {
                    if (choices[i].equals(selected)) {
                        selectedIndex = i;
                        break;
                    }
                }

                Item selectedItem = itemBox[selectedIndex];
                if (selectedItem == null) {
                    logTextArea.append("そのスロットはからっぽです！\n");
                    return;
                }
                if (selectedItem instanceof ThunderStick) {
                    showThunderEffect();
                }

                if (selectedItem instanceof FireOrb) {
                    showFireEffect();
                }

                String resultLog = selectedItem.use(player, enemy);
                itemBox[selectedIndex] = null;
                logTextArea.append(resultLog + "\n");

                if (enemy.getHp() <= 0) {
                    if (Math.random() < 0.1) {
                        addItemToBox(new Herb());
                        logTextArea.append("★ " + enemy.getName() + " が薬草を落とした！\n");
                    }
                    handleEnemyDefeat();
                }
                updateDisplay();
            } finally {
                isSaving = false;
                this.requestFocusInWindow();
            }
        });

        // 初期化
        spawnEnemy();
        updateBackground();

        if (data != null && data.enemyHp > 0 && data.enemyHp <= enemy.getMaxHp()) {
            enemy.setHp(data.enemyHp);
        }

        playerHpBar.setBounds(40, 40, 250, 25);
        playerHpBar.setMaximum(player.getMaxHp());
        playerHpBar.setValue(player.getHp());
        playerHpBar.setStringPainted(true);
        playerHpBar.setForeground(Color.GREEN);
        backgroundLabel.add(playerHpBar);

        enemyHpBar.setBounds(900, 40, 250, 25);
        enemyHpBar.setMaximum(enemy.getMaxHp());
        enemyHpBar.setValue(enemy.getHp());
        enemyHpBar.setStringPainted(true);
        enemyHpBar.setForeground(Color.RED);
        backgroundLabel.add(enemyHpBar);

        updateDisplay();
        startEnemyAI();

        effectTimer = new Timer(30, e -> {
            boolean needRepaint = false;
            if (floatingTextAlpha > 0) {
                floatingTextY -= 2;
                floatingTextAlpha = Math.max(0, floatingTextAlpha - 10);
                needRepaint = true;
            }
            if (shakeFrames > 0) {
                shakeOffsetX = (shakeFrames % 2 == 0) ? 10 : -10;
                shakeFrames--;
                if (shakeFrames == 0) shakeOffsetX = 0;
                needRepaint = true;
            }
            if (needRepaint) {
                backgroundLabel.repaint();
            }
        });
        effectTimer.start();
    }

    private void activateSafeZone() {
        if (safeZoneActive) {
            return;
        }

        if (safeZoneUseCount >= MAX_SAFE_ZONE_USE) {
            JOptionPane.showMessageDialog(
                this,
                "Safe Shield used 3 times in this stage!"
            );
            return;
        }

        safeZoneUseCount++;
        totalShieldsUsedOverall++;
        safeZoneActive = true;
        safeZoneSeconds = 3;

        safeZoneButton.setEnabled(false);

        attackButton.setEnabled(true);
        potionButton.setEnabled(true);
        skillButton.setEnabled(true);
        itemButton.setEnabled(true);
        shopButton.setEnabled(true);

        shieldLabel = new JLabel(
            "🛡 SAFE SHIELD: 3 SEC",
            SwingConstants.CENTER
        );

        shieldLabel.setFont(new Font("Arial", Font.BOLD, 30));
        shieldLabel.setForeground(Color.CYAN);
        shieldLabel.setBounds(350, 5, 500, 50);

        backgroundLabel.add(shieldLabel);
        backgroundLabel.setComponentZOrder(shieldLabel, 0);
        backgroundLabel.repaint();

        logTextArea.append("🛡 SAFE SHIELD ACTIVATED!\n");

        safeZoneTimer = new Timer(1000, e -> {
            safeZoneSeconds--;

            if (safeZoneSeconds > 0) {
                shieldLabel.setText("🛡 SAFE SHIELD: " + safeZoneSeconds + " SEC");
            } else {
                safeZoneTimer.stop();
                safeZoneActive = false;

                backgroundLabel.remove(shieldLabel);
                backgroundLabel.repaint();

                skillButton.setEnabled(true);
                itemButton.setEnabled(true);

                if (safeZoneUseCount < MAX_SAFE_ZONE_USE) {
                    safeZoneButton.setEnabled(true);
                }

                safeZoneButton.setText(
                    "SAFE SHIELD (" + (MAX_SAFE_ZONE_USE - safeZoneUseCount) + ")"
                );

                logTextArea.append("SAFE SHIELD FINISHED!\n");
            }
        });

        safeZoneTimer.start();
    }

    private static Player createPlayerFromSave(GameSaveManager.SaveData data) {
        String name = data.playerName;

        if (name == null || name.trim().isEmpty()) {
            name = "BHOLA";
        }

        String imagePath;

        switch (name.toUpperCase()) {
            case "BHOLA":
                imagePath = "BHOLA.png";
                break;
            case "BIYON":
                imagePath = "BIYON.png";
                break;
            case "LADYBOSS":
            case "LADY BOSS":
                imagePath = "ladyboss.png";
                break;
            case "BIGBOSS":
            case "BIG BOSS":
                imagePath = "bigboss.png";
                break;
            default:
                imagePath = "BHOLA.png";
                break;
        }

        Player p = new Player(
            name,
            data.playerMaxHp,
            data.playerAtk,
            data.playerDef,
            data.playerSpeed,
            30,
            imagePath
        );

        p.setHp(data.playerHp);
        p.setLevel(data.playerLevel);

        return p;
    }

    private void updateDisplay() {
        String modeInfo = isInfinityWar
            ? String.format("♾ INFINITY | Kills: %d (Next 10k Gold: %d)", totalInfinityKills, 30 - (totalInfinityKills % 30))
            : String.format("Stage %d/5", currentLevel);

        statusLabel.setText(String.format(
            "【%s】 Lv.%d | %s | HP: %d/%d  vs  【%s】 HP: %d/%d",
            player.getName(),
            player.getLevel(),
            modeInfo,
            player.getHp(),
            player.getMaxHp(),
            enemy.getName(),
            enemy.getHp(),
            enemy.getMaxHp()
        ));

        playerHpBar.setMaximum(player.getMaxHp());
        playerHpBar.setValue(player.getHp());

        enemyHpBar.setMaximum(enemy.getMaxHp());
        enemyHpBar.setValue(enemy.getHp());

        if (player.getHp() > player.getMaxHp() * 0.6) {
            playerHpBar.setForeground(Color.GREEN);
        } else if (player.getHp() > player.getMaxHp() * 0.3) {
            playerHpBar.setForeground(Color.ORANGE);
        } else {
            playerHpBar.setForeground(Color.RED);
        }

        if (enemy.getHp() > enemy.getMaxHp() * 0.6) {
            enemyHpBar.setForeground(Color.GREEN);
        } else if (enemy.getHp() > enemy.getMaxHp() * 0.3) {
            enemyHpBar.setForeground(Color.ORANGE);
        } else {
            enemyHpBar.setForeground(Color.RED);
        }
    }

    private void endGame() {
        attackButton.setEnabled(false);
        logTextArea.append("【ゲームしゅうりょう】ウィンドウをとじてください。\n");
    }

    private int getAutoPlayerId(String charName) {
        if (charName == null) return 101;

        String name = charName.trim().toLowerCase();

        if (name.contains("bhola")) {
            return 101;
        } else if (name.contains("biyon")) {
            return 102;
        } else if (name.contains("lady boss") || name.contains("ladyboss")) {
            return 103;
        } else if (name.contains("big boss") || name.contains("bigboss")) {
            return 104;
        }

        return 101;
    }

    private void choicePlayer() {
        int choice = JOptionPane.showOptionDialog(
                this,
                "しよう（Use）するキャラクターをせんたく（Select）してください",
                "キャラクターせんたく（Select）",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[] { "BHOLA（Hero）", "BIYON（Mage）", "ladyboss", "bigboss" },
                null);

        if (choice == 0) {
            player = new Player("BHOLA（Hero）", 200, 20, 30, 10, 30, "BHOLA.png");
        } else if (choice == 1) {
            player = new Player("BIYON（Mage）", 200, 25, 30, 15, 30, "BIYON.png");
        } else if (choice == 2) {
            player = new Player("LedyBoss", 200, 20, 30, 10, 30, "ladyboss.png");
        } else if (choice == 3) {
            player = new Player("boss", 200, 40, 20, 15, 30, "bigboss.png");
        }
    }

    private void spawnEnemy() {
        int extraHp = (currentLevel - 1) * 30;
        int extraAtk = (currentLevel - 1) * 15;

        if (isInfinityWar) {
            String[] baseNames = {"chotu", "boss", "tiger", "lagartha", "IRONBOSS", "MONSTAR", "BULBORIN"};
            String[] baseImages = {"chotuenemy.png", "enemyboss.png", "tiger.png", "lagartha.png", "ironman.png", "MONSTAR.png", "bulborin.png"};
            String[] aiTitles = {
                "SHADOW", "CYBER", "DARK", "INFERNO", "MEGA", "CURSED", "OMEGA", "PHANTOM", "TITAN", "VOID"
            };

            java.util.Random rand = new java.util.Random();
            int idx = rand.nextInt(baseNames.length);
            String title = aiTitles[rand.nextInt(aiTitles.length)];

            int scaleHp = (totalInfinityKills * 25) + rand.nextInt(50);
            int scaleAtk = (totalInfinityKills * 2) + rand.nextInt(8);

            String generatedName = title + " " + baseNames[idx];
            int finalHp = 120 + extraHp + scaleHp;
            int finalAtk = 20 + extraAtk + scaleAtk;
            int finalDef = 5 + totalInfinityKills + rand.nextInt(6);
            int finalSpeed = 10 + (totalInfinityKills / 2);

            enemy = new Enemy(generatedName, finalHp, finalAtk, finalDef, finalSpeed, 15, baseImages[idx]);

            ImageIcon rawIcon = enemy.getIcon();
            if (rawIcon == null || rawIcon.getIconWidth() <= 0) {
                rawIcon = new ImageIcon(baseImages[idx]);
            }

            int randomW = 210 + rand.nextInt(60);
            int randomH = 310 + rand.nextInt(60);
            Image scaledImg = rawIcon.getImage().getScaledInstance(randomW, randomH, Image.SCALE_SMOOTH);
            ImageIcon finalIcon = new ImageIcon(scaledImg);

            try {
                java.awt.image.BufferedImage tinted = new java.awt.image.BufferedImage(
                    randomW, randomH, java.awt.image.BufferedImage.TYPE_INT_ARGB
                );
                Graphics2D g2 = tinted.createGraphics();
                g2.drawImage(finalIcon.getImage(), 0, 0, null);

                Color[] auraColors = {
                    new Color(255, 0, 0, 55),
                    new Color(140, 0, 255, 55),
                    new Color(0, 220, 255, 55),
                    new Color(255, 180, 0, 55)
                };
                g2.setComposite(AlphaComposite.SrcAtop);
                g2.setColor(auraColors[rand.nextInt(auraColors.length)]);
                g2.fillRect(0, 0, randomW, randomH);
                g2.dispose();

                enemyImageLabel.setIcon(new ImageIcon(tinted));
            } catch (Exception ex) {
                enemyImageLabel.setIcon(finalIcon);
            }

            logTextArea.append("♾ [KILL #" + (totalInfinityKills + 1) + "] "
                    + generatedName + " (HP:" + finalHp + " ATK:" + finalAtk + ") प्रकट भयो!\n");

        } else {
            if (enemyCount == 0) {
                enemy = new Enemy("chotu", 100 + extraHp, 20 + extraAtk, 5, 5, 10, "chotuenemy.png");
                logTextArea.append("【だい（No.）1せん（Battle）】スライム があらわれた！\n");
            } else if (enemyCount == 1) {
                enemy = new Enemy("boss", 90 + extraHp, 15 + extraAtk, 5, 5, 10, "enemyboss.png");
                logTextArea.append("【だい（No.）2せん（Battle）】ゴブリン があらわれた！\n");
            } else if (enemyCount == 2) {
                enemy = new Enemy("tiger", 160 + extraHp, 24 + extraAtk, 5, 5, 10, "tiger.png");
                logTextArea.append("⚠ WARNING ⚠\nFINAL BOSS APPEARED!\n");
            } else if (enemyCount == 3) {
                enemy = new Enemy("lagartha", 180 + extraHp, 25 + extraAtk, 10, 10, 10, "lagartha.png");
                logTextArea.append("WARNING\nLAGARTHA IS COMING!\n");
            } else if (enemyCount == 4) {
                enemy = new Enemy("IRONBOSS", 200 + extraHp, 20 + extraAtk, 10, 7, 15, "ironman.png");
                logTextArea.append("WARNING\nIRONMAN AAGAYA!\n");
            } else if (enemyCount == 5) {
                enemy = new Enemy("MONSTAR", 200 + extraHp, 15 + extraAtk, 15, 8, 10, "MONSTAR.png");
                logTextArea.append("I'M THE MONSTAR!\n");
            } else if (enemyCount == 6) {
                enemy = new Enemy("BULBORIN", 200 + extraHp, 20 + extraAtk, 20, 8, 20, "bulborin.png");
                logTextArea.append("BULBORINiscomming!\n");
            }
            enemyImageLabel.setIcon(enemy.getIcon());
        }

        enemyImageLabel.setVisible(true);
        enemyImageLabel.repaint();
        playerImageLabel.setIcon(player.getIcon());
        updateDisplay();

        logTextArea.append("野生の" + enemy.getName() + " が現れた！\n");
        logTextArea.append("--------------------------------------------\n");

        setVisible(true);
    }

    private void addItemToBox(Item item) {
        for (int i = 0; i < itemBox.length; i++) {
            if (itemBox[i] == null) {
                itemBox[i] = item;
                logTextArea.append("アイテムボックスのスロット " + (i + 1) + " に " + item.getName() + " を追加しました。\n");
                return;
            }
        }
        logTextArea.append("アイテムボックスがいっぱいです！ " + item.getName() + " は拾えませんでした。\n");
    }

    private void setupKeyboardControls() {
        JRootPane root = getRootPane();

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("UP"), "up");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("DOWN"), "down");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("LEFT"), "left");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("RIGHT"), "right");
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("SPACE"), "attack");

        root.getActionMap().put("up", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                movePlayer(0, -20);
            }
        });

        root.getActionMap().put("down", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                movePlayer(0, 20);
            }
        });

        root.getActionMap().put("left", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                movePlayer(-20, 0);
            }
        });

        root.getActionMap().put("right", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                movePlayer(20, 0);
            }
        });

        root.getActionMap().put("attack", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                attackButton.doClick();
            }
        });

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke("ENTER"), "activateSafeZone");

        getRootPane().getActionMap().put("activateSafeZone", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (safeZoneButton.isEnabled()) {
                    activateSafeZone();
                }
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("P"), "usePotion");
        root.getActionMap().put("usePotion", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (potionButton.isEnabled()) {
                    potionButton.doClick();
                }
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("I"), "useItem");
        root.getActionMap().put("useItem", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (itemButton.isEnabled()) {
                    itemButton.doClick();
                }
            }
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F"), "useSkill");
        root.getActionMap().put("useSkill", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (skillButton.isEnabled()) {
                    skillButton.doClick();
                }
            }
        });
    }

    private void movePlayer(int dx, int dy) {
        if (safeZoneActive) {
            return;
        }

        int newX = playerImageLabel.getX() + dx;
        int newY = playerImageLabel.getY() + dy;

        int maxX = backgroundLabel.getWidth() - playerImageLabel.getWidth();
        int maxY = backgroundLabel.getHeight() - playerImageLabel.getHeight();

        newX = Math.max(0, Math.min(newX, maxX));
        newY = Math.max(0, Math.min(newY, maxY));

        playerImageLabel.setLocation(newX, newY);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Player player = new Player(
                "BHOLA（Hero）",
                200, 20, 20, 10, 30,
                "BHOLA.png"
            );

            BattleGame game = new BattleGame(player);
            game.setVisible(true);
        });
    }

    private void openShop() {
        String[] options = {
            "1. Potion (+1) - 40 G",
            "2. Safe Shield (+1) - 60 G",
            "3. Upgrade Attack (+10 ATK) - 100 G",
            "Close / बन्द गर्नुहोस्"
        };

        int choice = JOptionPane.showOptionDialog(
            this,
            "🛒 WELCOME TO THE SHOP! / ショップへようこそ\n"
            + "Your Current Gold: " + gold + " G\n\n"
            + "के किन्न चाहनुहुन्छ?",
            "Item Shop",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == 0) {
            if (gold >= 40) {
                gold -= 40;
                if (potionUseCount > 0) {
                    potionUseCount--;
                }
                int remainingPotions = getMaxPotionUse() - potionUseCount;
                potionButton.setText("POTION (" + remainingPotions + ")");
                potionButton.setEnabled(true);
                JOptionPane.showMessageDialog(this, "Potion किनियो!");
            } else {
                JOptionPane.showMessageDialog(this, "गोल्ड पुगेन!");
            }
        } else if (choice == 1) {
            if (gold >= 60) {
                gold -= 60;
                safeZoneUseCount--;
                int remaining = MAX_SAFE_ZONE_USE - safeZoneUseCount;
                safeZoneButton.setText("SAFE SHIELD (" + remaining + ")");
                safeZoneButton.setEnabled(true);
                JOptionPane.showMessageDialog(this, "Safe Shield किनियो! अब " + remaining + " पटक बाँकी छ।");
            } else {
                JOptionPane.showMessageDialog(this, "गोल्ड पुगेन! (Not enough Gold)");
            }
        } else if (choice == 2) {
            if (gold >= 100) {
                gold -= 100;
                player.setAtk(player.getAtk() + 10);
                JOptionPane.showMessageDialog(this, "Attack Power +10 ले बढ्यो!");
            } else {
                JOptionPane.showMessageDialog(this, "गोल्ड पुगेन! (Not enough Gold)");
            }
        }
        goldLabel.setText("Gold: " + gold + " G");
    }
}