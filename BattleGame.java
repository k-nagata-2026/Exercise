import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.sound.sampled.*;
import javax.swing.*;

public class BattleGame extends JFrame implements KeyListener {
    private JLabel statusLabel;
    private JTextArea logTextArea;

    private int loadedLvlTemp = -1;
    private int loadedGoldTemp = -1;

    private JLabel backgroundLabel;
    private JLabel playerImageLabel;
    private JLabel enemyImageLabel;

    private JLabel playerDamageLabel;
    private JLabel enemyDamageLabel;

    private JProgressBar playerHpBar;
    private JProgressBar playerMpBar;
    private JProgressBar enemyHpBar;

    private JButton bigGameClearButton;
    private JButton bigGameOverButton;

    private JButton attackButton;
    private JButton skillButton;
    private JButton defendButton;
    private JButton healButton;
    private JButton runButton;
    private JButton itemButton;

    private JButton nextStageButton;
    private JButton restartButton;

    private JPanel topShopPanel;
    private JLabel goldDisplayLabel;
    private JButton buyPotionButton;
    private JButton buySwordButton;
    private JLabel goldAnimLabel;

    private Item[] itemBox = new Item[10];

    // --- START SCREEN VARIABLES ---
    private JLabel startScreenLabel;
    private JPanel gamePlayPanel;
    private boolean isGameStarted = false;

    private Player player;
    private Enemy enemy;
    private int enemyCount = 1;
    private int retryCount = 0;
    private static int playerWins = 0;

    private int itemUsesLeft = 3;
    private boolean isPlayerDefending = false;
    private int comboCount = 0;

    private static boolean isWizardUnlocked = false;
    private static boolean isHumanUnlocked = false;

    private static int heroLevel = 1;
    private static int wizardLevel = 1;
    private static int humanLevel = 1;
    private String currentSelectedType = "hero";
    private int currentSaveId = 0; // 0 = new game, 1以上 = ロードしたセーブID

    // --- SHOP LOGIC VARIABLES ---
    private int playerGold = 0;
    private int attackBuffCount = 0;

    private int playerX = 80;
    private final int playerY = 150;
    private int enemyX = 700;
    private final int enemyY = 150;

    private boolean moveLeft = false;
    private boolean moveRight = false;
    private final int SPEED = 14;

    private boolean isAttacking = false;
    private int enemyOriginalX = 700;
    private int shakeFrame = 0;
    private boolean isGameOverState = false;

    // --- 最終ボスの設定 ---
    // 最終ボスは、ほとんどの戦いで「あと一撃…！」で踏みとどまって倒れない。
    // 倒せるのは、戦いごとに BOSS_CLEAR_CHANCE の確率だけ（0.02 = 2% = 100回に2回）。
    // 倒しやすくしたいときは数字を大きく（例: 0.05 = 5%）、難しくしたいときは小さく（例: 0.01 = 1%）する。
    private boolean bossRevivedOnce = false;

    private final int WINDOW_WIDTH = 1220;
    private final int WINDOW_HEIGHT = 1050;

    private Clip bgmClip;

    // --- 言語の設定 (Language) ---
    // "ja" = 日本語 / "en" = English。⚙ 設定 から切り替える。選んだ言語はパソコンに保存され、次に起動したときも使われる。
    private static final java.util.prefs.Preferences PREFS = java.util.prefs.Preferences
            .userNodeForPackage(BattleGame.class);
    private String language = loadSavedLanguage();
    private JButton titleStartBtnRef; // スタート画面の START ボタン（言語で見た目を切り替える）
    private JButton titleExitBtnRef; // スタート画面の EXIT ボタン
    private JButton saveBtnRef, settingsBtnRef, titleSettingsBtnRef; // 言語を切り替えるときに文字を変えるボタン
    private JLabel playerHpLabelRef, playerMpLabelRef, enemyHpLabelRef; // 同じく、HP/MP バーの名前

    // --- 状態異常 (Status effects) : 数字 = 残りターン数 ---
    private int pPoison, pBurn, pStun, pAtkDown, pAtkUp; // プレイヤー: 毒 / やけど / 気絶 / 攻撃ダウン / 攻撃アップ
    private int ePoison, eBurn, eStun; // 敵: 毒 / やけど / 気絶
    private int enemyTurnCount = 0; // この敵が何回行動したか
    private boolean enemyCharging = false; // 敵が力を溜めている（次のターンに強い攻撃）
    private boolean bossPhase2 = false; // ボスの第2形態
    private int damageTakenThisStage = 0; // このステージで受けたダメージ（ノーダメージ実績用）
    private int maxComboThisRun = 0; // 最大コンボ（スコア用）
    private int armorCount = 0; // 買った鎧の数（1個につき被ダメージ-8%、最大5個）
    private int playerShake = 0; // プレイヤーがダメージを受けたときの揺れ
    private boolean screenShaking = false;
    private String clearExtra = "";
    private JButton buyArmorButton, buyItemButton;

    public BattleGame() {
        // 1. Start Screen Label Setup
        startScreenLabel = new JLabel(t("クリックしてスタート / ロード", "Click to start / load"), SwingConstants.CENTER);

        // 2. ★ Start Screen Click Listener (DB Data Load & Display Refresh) ★
        startScreenLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                try {
                    List<Integer> idList = GameSaveManager.getSaveIdList();

                    List<Object> optionsList = new ArrayList<>();
                    optionsList.add(t("0: 新しいゲームで始める (New Game)", "0: Start a new game (New Game)"));

                    if (idList != null && !idList.isEmpty()) {
                        for (int id : idList) {
                            optionsList.add(id); //
                        }
                    }

                    Object[] idOptions = optionsList.toArray();

                    Object loadSelected = JOptionPane.showInputDialog(
                            BattleGame.this,
                            t("ゲームの始め方を選択してください（セーブID選択）：", "Choose how to start (select a save):"),
                            t("ゲーム開始 / ロード (Start & Load)", "Start / Load Game"),
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            idOptions,
                            idOptions[idOptions.length - 1]);

                    if (loadSelected == null)
                        return;

                    int savedLvl = 1;

                    if (loadSelected instanceof Integer) {
                        int chosenId = (Integer) loadSelected;
                        int[] loadedData = GameSaveManager.loadGameDataById(chosenId);

                        if (loadedData != null && loadedData[0] > 0) {
                            int plyrNo = loadedData[0]; // 1: hero, 2: wizard, 3: human
                            savedLvl = loadedData[1]; // PLAYER_LVL
                            int savedBalance = loadedData[2]; // BALANCE

                            // Gold Assign
                            playerGold = savedBalance;

                            if (plyrNo == 1) {
                                heroLevel = savedLvl;
                                currentSelectedType = "hero";
                            } else if (plyrNo == 2) {
                                wizardLevel = savedLvl;
                                currentSelectedType = "wizard";
                            } else {
                                humanLevel = savedLvl;
                                currentSelectedType = "human";
                            }

                            JOptionPane.showMessageDialog(BattleGame.this,
                                    t("セーブID ", "Save ") + chosenId + t(" のデータをロードしました！\n", " has been loaded!\n") +
                                            "Level: " + savedLvl + " | Gold: " + savedBalance
                                            + t("G から再開します。", "G. Resuming from here."));
                        }
                    } else {
                        // New Game (Lv.1)
                        savedLvl = 1;
                        playerGold = 0;
                        JOptionPane.showMessageDialog(BattleGame.this, t("新しいゲームで開始します！", "Starting a new game!"));
                    }

                    int maxHp = 100 + (savedLvl - 1) * 20;
                    int atk = 20 + (savedLvl - 1) * 5;
                    int def = 5 + (savedLvl - 1) * 2;

                    // Player Object initialize गर्ने
                    player = new Player("勇者", maxHp, atk, def, 10, "img/hero.png");
                    player.setLevel(savedLvl);
                    player.setHp(maxHp);

                    isGameStarted = true;

                    if (startScreenLabel != null) {
                        startScreenLabel.setVisible(false);
                    }
                    if (gamePlayPanel != null) {
                        gamePlayPanel.setVisible(true);
                    }

                    updateGameScreenUI();

                    revalidate();
                    repaint();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(BattleGame.this, t("ロードエラー: ", "Load error: ") + ex.getMessage());
                }
            }
        });

        // 3. Frame Configuration & Items setup
        setTitle(t("本格RPG - ハイブリッド・アンロックバトルシステム + Visual FX", "Battle RPG - Hybrid Unlock Battle System + Visual FX"));
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new CardLayout());

        itemBox[0] = new Bomb();
        itemBox[1] = new Herb();
        itemBox[2] = new mp();
        itemBox[3] = new Shield();

        // ==========================================
        // 1. START SCREEN process (Rule -> DB Load Dialog -> Screen Switch)
        // ==========================================
        JPanel mainStartPanel = new JPanel(new GridBagLayout());
        mainStartPanel.setBackground(Color.decode("#1a1c23"));

        startScreenLabel = new JLabel();
        startScreenLabel.setLayout(null);

        int imgWidth = 570;
        int imgHeight = 970;

        // スタート画面の背景は、start.png の代わりにプログラムで描く（言語に合わせてタイトルも変わる）
        startScreenLabel.setIcon(createStartBackground());
        startScreenLabel.setPreferredSize(new Dimension(imgWidth, imgHeight));
        startScreenLabel.setSize(imgWidth, imgHeight);

        // ⭕️ START ボタン領域用 (透明 JButton)
        JButton invisibleStartBtn = new JButton();
        invisibleStartBtn.setBounds(40, 740, 490, 80);
        invisibleStartBtn.setOpaque(false);
        invisibleStartBtn.setContentAreaFilled(false);
        invisibleStartBtn.setBorderPainted(false);
        invisibleStartBtn.setFocusPainted(false);

        invisibleStartBtn.addActionListener(e -> {
            System.out.println("[DEBUG] START BUTTON CLICKED!");
            isGameStarted = true;
            try {
                // 1. ルール説明を表示
                showRulesDialog();

                // 2. Oracle DB बाट Save ID तान्ने
                List<Integer> idList = GameSaveManager.getSaveIdList();
                List<Object> optionsList = new ArrayList<>();
                java.util.Map<String, Integer> labelToId = new java.util.HashMap<>();
                optionsList.add(t("0: 新しいゲームで始める (New Game)", "0: Start a new game (New Game)"));

                if (idList != null && !idList.isEmpty()) {
                    for (int id : idList) {
                        // 「セーブ1 : ゆうしゃ (Lv.3) / 200G」のように、誰のデータか分かる名前を表示する
                        String label = makeSaveLabel(id);
                        labelToId.put(label, id);
                        optionsList.add(label);
                    }
                }

                Object[] idOptions = optionsList.toArray();

                // 3. Save ID Select Dialog
                Object loadSelected = JOptionPane.showInputDialog(
                        BattleGame.this,
                        t("ゲームの始め方を選択してください（セーブID選択）：", "Choose how to start (select a save):"),
                        t("ゲーム開始 / ロード (Start & Load)", "Start / Load Game"),
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        idOptions,
                        idOptions[idOptions.length - 1]);

                if (loadSelected == null) {
                    isGameStarted = false;
                    return;
                }

                if (labelToId.containsKey(loadSelected)) {
                    // --- 続きから始める (Load Game) ---
                    int chosenId = labelToId.get(loadSelected);
                    currentSaveId = chosenId;
                    int[] loadedData = GameSaveManager.loadGameDataById(chosenId);

                    if (loadedData != null && loadedData[0] > 0) {
                        int plyrNo = loadedData[0];
                        int savedLvl = loadedData[1];
                        int savedBalance = loadedData[2];

                        playerGold = savedBalance;

                        if (plyrNo == 1) {
                            heroLevel = savedLvl;
                            currentSelectedType = "hero";
                        } else if (plyrNo == 2) {
                            wizardLevel = savedLvl;
                            isWizardUnlocked = true;
                            currentSelectedType = "wizard";
                        } else {
                            humanLevel = savedLvl;
                            isWizardUnlocked = true;
                            isHumanUnlocked = true;
                            currentSelectedType = "human";
                        }

                        // セーブされたキャラクター（hero / wizard / human）でプレイヤーを作る
                        createLoadedPlayer();

                        initGameSession(false);

                        // セーブされたアイテムを復元する
                        restoreItemsFromSave(chosenId);

                        JOptionPane.showMessageDialog(BattleGame.this,
                                t("セーブID ", "Save ") + chosenId + t(" のデータをロードしました！\n", " has been loaded!\n") +
                                        "Level: " + savedLvl + " | Gold: " + savedBalance
                                        + t("G から再開します。", "G. Resuming from here."));
                    }
                } else {
                    // --- 新しく始める (New Game -> Character Select) ---
                    currentSaveId = 0;
                    choicePlayer();
                    initGameSession(false);
                    showStoryIntro(); // 初めての冒険のとき、物語とマップを見せる
                }

            } catch (Exception ex) {
                System.out.println("Init error: " + ex.getMessage());
                ex.printStackTrace();
            }

            // 確実な画面遷移処理
            LayoutManager layout = getContentPane().getLayout();
            if (layout instanceof CardLayout) {
                CardLayout cl = (CardLayout) layout;
                cl.show(getContentPane(), "GAMEPLAY");
            }
            revalidate();
            repaint();
            BattleGame.this.requestFocusInWindow();
        });

        // ⭕️ EXIT ボタン領域用 (透明 JButton)
        JButton invisibleExitBtn = new JButton();
        invisibleExitBtn.setBounds(40, 850, 490, 80);
        invisibleExitBtn.setOpaque(false);
        invisibleExitBtn.setContentAreaFilled(false);
        invisibleExitBtn.setBorderPainted(false);
        invisibleExitBtn.setFocusPainted(false);

        invisibleExitBtn.addActionListener(e -> {
            System.out.println("[DEBUG] EXIT BUTTON CLICKED!");
            System.exit(0);
        });

        // 1. ラベルにボタンを追加
        startScreenLabel.add(invisibleStartBtn);
        startScreenLabel.add(invisibleExitBtn);

        // 言語に合わせて START / EXIT ボタンの表示を切り替える
        titleStartBtnRef = invisibleStartBtn;
        titleExitBtnRef = invisibleExitBtn;
        applyTitleLanguage();

        // ⚙ 設定ボタン（スタート画面の左上）
        JButton titleSettingsBtn = new JButton(t("⚙ 設定", "⚙ Settings"));
        titleSettingsBtn.setBounds(10, 10, 120, 36);
        titleSettingsBtn.setFocusable(false);
        titleSettingsBtn.addActionListener(e -> showSettingsDialog(false)); // スタート画面: 保存アイテムの削除は出さない
        startScreenLabel.add(titleSettingsBtn);
        titleSettingsBtnRef = titleSettingsBtn;

        // 2. メインパネルにラベルを追加
        mainStartPanel.add(startScreenLabel);

        // 3. 全体ウィンドウ (CardLayout) に START 画面を追加登録
        getContentPane().add(mainStartPanel, "START");

        // ==========================================
        // २. GAMEPLAY PANEL
        // ==========================================
        gamePlayPanel = new JPanel(new BorderLayout());

        backgroundLabel = new JLabel();
        backgroundLabel.setLayout(null);

        setBackgroundImage("fristbackgroud.png");

        // BUTTON PANEL SETTING
        topShopPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        topShopPanel.setBackground(new Color(0, 0, 0, 150));
        topShopPanel.setBounds(0, 0, WINDOW_WIDTH, 50);

        goldDisplayLabel = new JLabel("💰 Gold: 0 G");
        goldDisplayLabel.setFont(new Font("MS ゴシック", Font.BOLD, 18));
        goldDisplayLabel.setForeground(Color.YELLOW);

        buyPotionButton = new JButton(t("💚 ポーション (+1回) : 50G", "💚 Potion (+1 use) : 50G"));
        buyPotionButton.setBackground(Color.decode("#228B22"));
        buyPotionButton.setForeground(Color.WHITE);
        buyPotionButton.setFocusable(false);
        buyPotionButton.setFont(new Font("MS ゴシック", Font.BOLD, 14));

        buySwordButton = new JButton(t("⚔️ 伝説の剣 (ATK +15) : 100G", "⚔️ Legendary Sword (ATK +15) : 100G"));
        buySwordButton.setBackground(Color.decode("#B22222"));
        buySwordButton.setForeground(Color.WHITE);
        buySwordButton.setFocusable(false);
        buySwordButton.setFont(new Font("MS ゴシック", Font.BOLD, 14));

        buyPotionButton.addActionListener(e -> {
            if (playerGold >= 50) {
                playerGold -= 50;
                itemUsesLeft++;
                healButton.setText(t("💚 回復 (残り: ", "💚 Heal (left: ") + itemUsesLeft + ")");
                playSE("hp.wav");
                logTextArea.append(t("🛒 [SHOP] ポーションを購入しました！(残り: ", "🛒 [SHOP] Potion purchased! (left: ")
                        + itemUsesLeft + t("回)\n", " uses)\n"));
                updateDisplay();
            } else {
                logTextArea.append(t("❌ [SHOP] ゴールドが足りません！\n", "❌ [SHOP] Not enough gold!\n"));
            }
        });

        buySwordButton.addActionListener(e -> {
            if (playerGold >= 100) {
                playerGold -= 100;
                attackBuffCount++;
                playSE("hp.wav");
                logTextArea.append(t("🛒 [SHOP] 伝説の剣を購入！攻撃力 +15 (合計バフ: +",
                        "🛒 [SHOP] Legendary Sword purchased! ATK +15 (total buff: +") + (attackBuffCount * 15)
                        + ")\n");
                updateDisplay();
            } else {
                logTextArea.append(t("❌ [SHOP] ゴールドが足りません！\n", "❌ [SHOP] Not enough gold!\n"));
            }
        });

        // 🛡️ 鎧 (被ダメージ -8%、最大5個)
        buyArmorButton = new JButton(armorBtnText());
        buyArmorButton.setBackground(Color.decode("#1F4E79"));
        buyArmorButton.setForeground(Color.WHITE);
        buyArmorButton.setFocusable(false);
        buyArmorButton.setFont(new Font("MS ゴシック", Font.BOLD, 14));
        buyArmorButton.addActionListener(e -> {
            if (armorCount >= 5) {
                logTextArea.append(t("❌ [SHOP] 鎧はもう5個です！\n", "❌ [SHOP] You already have 5 armors!\n"));
            } else if (playerGold >= 150) {
                playerGold -= 150;
                armorCount++;
                playSE("hp.wav");
                buyArmorButton.setText(armorBtnText());
                logTextArea.append(t("🛒 [SHOP] 鎧を購入！受けるダメージ -", "🛒 [SHOP] Armor purchased! Damage taken -")
                        + (armorCount * 8) + "%\n");
                if (armorCount >= 5) {
                    String a = unlockAch("armor_max");
                    if (!a.isEmpty()) {
                        logTextArea.append(a);
                    }
                }
                updateDisplay();
            } else {
                logTextArea.append(t("❌ [SHOP] ゴールドが足りません！\n", "❌ [SHOP] Not enough gold!\n"));
            }
        });

        // 🎁 ランダムアイテム（アイテムボックスに入る）
        buyItemButton = new JButton(itemBtnText());
        buyItemButton.setBackground(Color.decode("#8B5A00"));
        buyItemButton.setForeground(Color.WHITE);
        buyItemButton.setFocusable(false);
        buyItemButton.setFont(new Font("MS ゴシック", Font.BOLD, 14));
        buyItemButton.addActionListener(e -> {
            if (playerGold >= 80) {
                playerGold -= 80;
                playSE("hp.wav");
                addItemToBox(randomItem());
                updateDisplay();
            } else {
                logTextArea.append(t("❌ [SHOP] ゴールドが足りません！\n", "❌ [SHOP] Not enough gold!\n"));
            }
        });

        topShopPanel.add(goldDisplayLabel);
        topShopPanel.add(buyPotionButton);
        topShopPanel.add(buySwordButton);
        topShopPanel.add(buyArmorButton);
        topShopPanel.add(buyItemButton);

        backgroundLabel.add(topShopPanel);

        // 💰 GOLD COLLECT ANIMATION LABEL
        goldAnimLabel = new JLabel("", JLabel.CENTER);
        goldAnimLabel.setFont(new Font("Arial", Font.BOLD, 36));
        goldAnimLabel.setForeground(Color.YELLOW);
        goldAnimLabel.setBounds((WINDOW_WIDTH - 300) / 2, 70, 300, 50);
        backgroundLabel.add(goldAnimLabel);

        playerImageLabel = new JLabel("", JLabel.CENTER);
        enemyImageLabel = new JLabel("", JLabel.CENTER);

        playerImageLabel.setBounds(playerX, playerY, 500, 500);
        enemyImageLabel.setBounds(enemyX, enemyY, 500, 500);

        playerDamageLabel = new JLabel("", JLabel.CENTER);
        playerDamageLabel.setFont(new Font("Arial", Font.BOLD, 42));
        playerDamageLabel.setForeground(Color.RED);
        playerDamageLabel.setBounds(playerX + 150, playerY - 40, 200, 50);

        enemyDamageLabel = new JLabel("", JLabel.CENTER);
        enemyDamageLabel.setFont(new Font("Arial", Font.BOLD, 42));
        enemyDamageLabel.setForeground(Color.ORANGE);
        enemyDamageLabel.setBounds(enemyX + 150, enemyY - 40, 200, 50);

        backgroundLabel.add(playerDamageLabel);
        backgroundLabel.add(enemyDamageLabel);

        try {
            ImageIcon clearIcon = new ImageIcon("game clear.png");
            Image scaledClear = clearIcon.getImage().getScaledInstance(800, 350, Image.SCALE_SMOOTH);
            bigGameClearButton = new JButton(new ImageIcon(scaledClear));
        } catch (Exception e) {
            bigGameClearButton = new JButton("🎉 STAGE CLEAR");
        }
        bigGameClearButton.setBounds((WINDOW_WIDTH - 800) / 2, 300, 800, 350);
        bigGameClearButton.setBorderPainted(false);
        bigGameClearButton.setContentAreaFilled(false);
        bigGameClearButton.setFocusable(false);
        bigGameClearButton.setVisible(false);

        try {
            ImageIcon overIcon = new ImageIcon("game over.png");
            Image scaledOver = overIcon.getImage().getScaledInstance(800, 350, Image.SCALE_SMOOTH);
            bigGameOverButton = new JButton(new ImageIcon(scaledOver));
        } catch (Exception e) {
            bigGameOverButton = new JButton("💀 GAME OVER");
        }
        bigGameOverButton.setBounds((WINDOW_WIDTH - 800) / 2, 300, 800, 350);
        bigGameOverButton.setBorderPainted(false);
        bigGameOverButton.setContentAreaFilled(false);
        bigGameOverButton.setFocusable(false);
        bigGameOverButton.setVisible(false);

        backgroundLabel.add(bigGameClearButton);
        bigGameOverButton.addActionListener(e -> resetToTitle());
        backgroundLabel.add(bigGameOverButton);
        backgroundLabel.add(playerImageLabel);
        backgroundLabel.add(enemyImageLabel);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        statusLabel = new JLabel(t("【操作】 SPACE : 攻撃 | S : 技 | D : 防御 | H : 回復 | I : アイテム | T : チーム | R : 逃げる",
                "[Controls] SPACE: Attack | S: Powers | D: Defend | H: Heal | I: Item | T: Team | R: Run"),
                JLabel.CENTER);
        statusLabel.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        statusLabel.setForeground(Color.DARK_GRAY);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

        JPanel barsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        barsPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));

        playerHpBar = new JProgressBar(0, 100);
        playerHpBar.setStringPainted(true);
        playerHpBar.setForeground(new Color(34, 139, 34));
        playerHpBar.setBackground(Color.RED);

        playerMpBar = new JProgressBar(0, 100);
        playerMpBar.setStringPainted(true);
        playerMpBar.setForeground(new Color(0, 191, 255));
        playerMpBar.setBackground(Color.DARK_GRAY);

        enemyHpBar = new JProgressBar(0, 100);
        enemyHpBar.setStringPainted(true);
        enemyHpBar.setForeground(new Color(148, 0, 211));
        enemyHpBar.setBackground(Color.RED);

        playerHpLabelRef = new JLabel(t("プレイヤー HP:", "Player HP:"), JLabel.RIGHT);
        barsPanel.add(playerHpLabelRef);
        barsPanel.add(playerHpBar);
        playerMpLabelRef = new JLabel(t("プレイヤー MP:", "Player MP:"), JLabel.RIGHT);
        barsPanel.add(playerMpLabelRef);
        barsPanel.add(playerMpBar);
        enemyHpLabelRef = new JLabel(t("敵 HP:", "Enemy HP:"), JLabel.RIGHT);
        barsPanel.add(enemyHpLabelRef);
        barsPanel.add(enemyHpBar);

        logTextArea = new JTextArea(10, 30);
        logTextArea.setEditable(false);
        logTextArea.setFont(new Font("MS ゴシック", Font.PLAIN, 15));
        logTextArea.setBackground(Color.BLACK);
        logTextArea.setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(logTextArea);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 10, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        attackButton = new JButton(t("⚔️ 攻撃", "⚔️ Attack"));
        attackButton.setBackground(Color.decode("#A30000"));
        attackButton.setForeground(Color.WHITE);

        skillButton = new JButton(t("✨ スキル (MP 40)", "✨ Skill (MP 40)"));
        skillButton.setBackground(Color.decode("#8A2BE2"));
        skillButton.setForeground(Color.WHITE);

        defendButton = new JButton(t("🛡️ 防御", "🛡️ Defend"));
        defendButton.setBackground(Color.decode("#004080"));
        defendButton.setForeground(Color.WHITE);

        healButton = new JButton(t("💚 回復 (残り: ", "💚 Heal (left: ") + itemUsesLeft + ")");
        healButton.setBackground(Color.decode("#22d222"));
        healButton.setForeground(Color.WHITE);

        itemButton = new JButton("Item");
        itemButton.setFocusable(false); // キー操作が止まらないように

        runButton = new JButton(t("🏃 逃げる", "🏃 Run"));
        runButton.setBackground(Color.decode("#5A5A5A"));
        runButton.setForeground(Color.WHITE);

        nextStageButton = new JButton(t("⏭️ 次へ", "⏭️ Next"));
        nextStageButton.setBackground(Color.decode("#4d2395"));
        nextStageButton.setForeground(Color.WHITE);
        nextStageButton.setVisible(false);

        restartButton = new JButton(t("🔄 キャラ選択へ", "🔄 Character Select"));
        restartButton.setBackground(Color.decode("#3f2f4f"));
        restartButton.setForeground(Color.WHITE);
        restartButton.setVisible(false);

        JButton saveButton = new JButton(t("💾 セーブ", "💾 Save"));
        saveButton.setBackground(Color.decode("#4f2f36"));
        saveButton.setForeground(Color.GREEN);
        saveButton.setVisible(true);
        saveButton.setFocusable(false);
        saveBtnRef = saveButton;

        JButton[] allButtons = { attackButton, skillButton, defendButton, healButton, runButton, nextStageButton,
                restartButton };
        Font btnFont = new Font("MS ゴシック", Font.BOLD, 16);

        for (JButton btn : allButtons) {
            btn.setFont(btnFont);
            btn.setFocusPainted(false);
            btn.setFocusable(false);
        }

        attackButton.addActionListener(e -> handleAttackAction());
        skillButton.addActionListener(e -> handleSkillAction());
        defendButton.addActionListener(e -> handleDefendAction());
        healButton.addActionListener(e -> useHealItem());
        runButton.addActionListener(e -> triggerRunDialog());
        nextStageButton.addActionListener(e -> goToNextStage());
        restartButton.addActionListener(e -> resetToTitle());
        saveButton.addActionListener(e -> saveButton());

        bigGameClearButton.addActionListener(e -> {
            if (enemyCount >= 6)
                resetToTitle();
            else
                goToNextStage();
        });

        itemButton.addActionListener(e -> {
            // クリア後・ゲームオーバー後・攻撃中はアイテムを使えない
            if (isGameOverState || isAttacking || turnLocked)
                return;

            // 1. ダイアログに表示（ひょうじ）するための「選択肢（せんたくし）リスト（文字列（もじれつ））」を作る（つくる）
            String[] choices = new String[10];
            for (int i = 0; i < itemBox.length; i++) {
                if (itemBox[i] != null) {
                    choices[i] = t("スロット ", "Slot ") + (i + 1) + " : " + itemBox[i].getName();
                } else {
                    choices[i] = t("スロット ", "Slot ") + (i + 1) + t(" : (からっぽ)", " : (empty)");
                }
            }

            // 2. Swingの便利（べんり）なインプットダイアログを表示（ひょうじ）（プルダウン形式（けいしき））
            Object selected = JOptionPane.showInputDialog(
                    BattleGame.this,
                    t("使用するアイテムを選択してください", "Select an item to use"),
                    t("アイテムボックス (最大10個)", "Item Box (max 10)"),
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    choices, // 10個（こ）のスロットの文字（もじ）配列（はいれつ）
                    choices[0] // 最初（さいしょ）から選択（せんたく）されている項目（こうもく）
            );

            // キャンセルされた（×ボタンやCancel）場合（ばあい）は処理（しょり）を中断（ちゅうだん）する
            if (selected == null) {
                return;
            }

            // 3. 選択（せんたく）された項目（こうもく）が「何（なん）番（ばん）目（め）のスロットか」を特定（とくてい）する
            int selectedIndex = -1;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i].equals(selected)) {
                    selectedIndex = i;
                    break;
                }
            }

            // 4. そのスロットの中身（なかみ）が「からっぽ（null）」じゃないかチェック
            Item selectedItem = itemBox[selectedIndex];
            if (selectedItem == null) {
                logTextArea.append(t("そのスロットはからっぽです！\n", "That slot is empty!\n"));
                return;
            }

            // 5. アイテムを使用（しよう）し、使（つか）ったスロットをnullにして消（け）す
            String resultLog = selectedItem.use(player, enemy);
            itemBox[selectedIndex] = null; // ★ 使（つか）ったら消（け）える！
            logTextArea.append(resultLog + "\n");

            applyBossLastStand(); // 最終ボスは、ほとんどの場合ここで踏みとどまる

            // 6. 敵（てき）が倒（たお）れたかチェック
            if (enemy.getHp() <= 0) {
                logTextArea.append(enemy.getName() + t(" を倒した！\n", " was defeated!\n"));
                // ★ 10%の確率（かくりつ）でアイテムドロップ
                if (Math.random() < 0.1) {
                    addItemToBox(new Herb());
                    logTextArea.append("★ " + enemy.getName() + t(" が薬草を落とした！\n", " dropped a herb!\n"));
                }
                updateDisplay();
                onEnemyDefeated(); // 通常攻撃と同じ: ごほうび・レベルアップ・ステージクリア
                return;
            }
            updateDisplay();
        });
        buttonPanel.add(attackButton);
        buttonPanel.add(skillButton);
        buttonPanel.add(defendButton);
        buttonPanel.add(healButton);
        buttonPanel.add(itemButton);
        buttonPanel.add(runButton);
        buttonPanel.add(nextStageButton);
        buttonPanel.add(restartButton);
        buttonPanel.add(saveButton);

        // ⚙ 設定ボタン（ゲーム中）
        JButton settingsButton = new JButton(t("⚙ 設定", "⚙ Settings"));
        settingsButton.setFont(btnFont);
        settingsButton.setFocusPainted(false);
        settingsButton.setFocusable(false);
        settingsButton.addActionListener(e -> showSettingsDialog(true)); // ゲーム中: 保存アイテムの削除も出す
        buttonPanel.add(settingsButton);
        teamButton = new JButton("🌟 Team 0%");
        teamButton.setFont(btnFont);
        teamButton.setFocusable(false);
        teamButton.setEnabled(false);
        teamButton.addActionListener(e -> teamAttack());
        buttonPanel.add(teamButton);
        settingsBtnRef = settingsButton;

        bottomPanel.add(statusLabel, BorderLayout.NORTH);
        bottomPanel.add(barsPanel, BorderLayout.CENTER);

        JPanel logAndButtonPanel = new JPanel(new BorderLayout());
        logAndButtonPanel.add(scrollPane, BorderLayout.CENTER);
        logAndButtonPanel.add(buttonPanel, BorderLayout.SOUTH);
        bottomPanel.add(logAndButtonPanel, BorderLayout.SOUTH);

        gamePlayPanel.add(backgroundLabel, BorderLayout.CENTER);
        gamePlayPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainStartPanel, "START_SCREEN");
        add(gamePlayPanel, "GAMEPLAY");

        addKeyListener(this);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        Timer gameLoop = new Timer(16, e -> {
            if (isGameStarted) {
                updateMovement();
                updateAnimation();
                drawParty();
            }
        });
        gameLoop.start();

        playBGM("backgroundmusic.wav");

        applyGameLanguage(); // 選んだ言語で、ボタンやラベルの文字を表示する
    }

    private void playBGM(String fileName) {
        try {
            File soundFile = new File(fileName);
            if (soundFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
                bgmClip = AudioSystem.getClip();
                bgmClip.open(audioStream);
                bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
                bgmClip.start();
            }
        } catch (Exception e) {
            System.out.println("Error playing BGM: " + e.getMessage());
        }
    }

    private void playSE(String fileName) {
        try {
            File soundFile = new File(fileName);
            if (soundFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
                Clip seClip = AudioSystem.getClip();
                seClip.open(audioStream);
                seClip.start();
            }
        } catch (Exception e) {
            System.out.println("Error playing SE: " + e.getMessage());
        }
    }

    // ダメージの数字: ふわっと上に浮かんで消える
    private void showDamageText(JLabel label, String text) {
        Object old = label.getClientProperty("riseTimer");
        if (old instanceof Timer) {
            ((Timer) old).stop();
        }
        Object by = label.getClientProperty("baseY");
        if (by == null) {
            by = label.getY();
            label.putClientProperty("baseY", by);
        }
        final int baseY = (Integer) by;
        label.setText(text);
        label.setLocation(label.getX(), baseY);
        final int[] step = { 0 };
        Timer rise = new Timer(30, null);
        rise.addActionListener(e -> {
            step[0]++;
            label.setLocation(label.getX(), baseY - step[0] * 2);
            if (step[0] >= 27) {
                ((Timer) e.getSource()).stop();
                label.setText("");
                label.setLocation(label.getX(), baseY);
            }
        });
        label.putClientProperty("riseTimer", rise);
        rise.start();
    }

    // 画面全体をブルッと揺らす（大きな攻撃のとき）
    private void shakeScreen(int power) {
        if (screenShaking) {
            return;
        }
        screenShaking = true;
        final Point origin = getLocation();
        final int[] n = { 0 };
        Timer tm = new Timer(30, null);
        tm.addActionListener(e -> {
            n[0]++;
            if (n[0] > 8) {
                setLocation(origin);
                screenShaking = false;
                ((Timer) e.getSource()).stop();
                return;
            }
            setLocation(origin.x + (int) ((Math.random() - 0.5) * 2 * power),
                    origin.y + (int) ((Math.random() - 0.5) * 2 * power));
        });
        tm.start();
    }

    private void setBackgroundImage(String fileName) {
        try {
            ImageIcon bgIcon = new ImageIcon(fileName);
            Image scaledBg = bgIcon.getImage().getScaledInstance(WINDOW_WIDTH, WINDOW_HEIGHT - 250, Image.SCALE_SMOOTH);
            backgroundLabel.setIcon(new ImageIcon(scaledBg));
        } catch (Exception e) {
            System.out.println("Background image load failed: " + fileName);
        }
    }

    private void showRulesDialog() {
        String rulesJa = "【ゲームのルールと操作方法】\n\n"
                + "■ 基本\n"
                + "1. ターン制のバトルです。ゆうしゃ → wizard → human の順に行動し、そのあと敵が攻撃します。\n"
                + "2. 最初はゆうしゃ1人。ゆうしゃLv.3でwizard、wizardLv.4でhumanが仲間になります。3人とも倒れたらゲームオーバー！\n"
                + "3. 敵を倒すと全員がレベルアップ。ステージは全部で6つ、最後は魔王です。\n\n"
                + "■ 操作\n"
                + "・SPACE 攻撃：コンボがつながり、MPも少し回復\n"
                + "・S 技：技を選びます（2つ目はLv.3、3つ目はLv.5から）\n"
                + "   ゆうしゃ＝サンダー斬り(気絶) / ガードウォール(全員のダメージ半分) / 勇気の叫び(全員の攻撃アップ)\n"
                + "   wizard＝ファイア(やけど) / いやしの光(仲間を回復) / よみがえり(倒れた仲間を復活。1戦に1回)\n"
                + "   human＝毒の一撃(毒) / 二連撃 / 弱点ねらい(敵の防御ダウン)\n"
                + "・D 防御：ダメージを減らし、MPが回復\n"
                + "・H 回復：HPを100回復（回数制限あり）\n"
                + "・I アイテム：アイテムボックスから使う\n"
                + "・T チームアタック：ゲージが100%になると、全員で大ダメージ！（行動するたび、ダメージを受けるたびにたまる）\n"
                + "・R 逃げる\n\n"
                + "■ 敵の弱点\n"
                + "ゆうしゃ＝雷⚡ / wizard＝火🔥 / human＝毒☠。画面の「弱点」と同じ属性で攻撃すると、ダメージ1.5倍！（魔王に弱点はありません）\n\n"
                + "■ 状態異常\n"
                + "毒☠・やけど🔥はターンごとにダメージ、気絶😵は1回休み。防御すれば防げます。\n\n"
                + "■ 敵に注意\n"
                + "・敵が力を溜めたら、次のターンは強攻撃。防御(D)で備えよう。\n"
                + "・オークキングと魔王は、3人まとめて攻撃する「全体攻撃」を使うことがあります。\n"
                + "・HPが減ると暴走(RAGE)します。人数が多いほど、敵のHPも多くなります。\n\n"
                + "■ そのほか\n"
                + "・ステージクリアでステータスポイントがもらえます（3人それぞれ）。\n"
                + "・ショップ、ランダムイベント、セーブは今までどおり。セーブされるのは、最初に選んだキャラです。\n"
                + "・設定から、難易度・ランキング・実績が見られます。";

        String rulesEn = "【Game Rules & Controls】\n\n"
                + "== Basics ==\n"
                + "1. Turn-based battle. Hero -> Wizard -> Human act in order, then the enemy attacks.\n"
                + "2. You start with the Hero alone. The Wizard joins at Hero Lv.3, the Human at Wizard Lv.4. If all three fall, it's game over!\n"
                + "3. Everyone levels up when an enemy is defeated. There are 6 stages; the last is the Demon King.\n\n"
                + "== Controls ==\n"
                + "- SPACE Attack: builds combos and restores a little MP\n"
                + "- S Powers: choose a power (2nd at Lv.3, 3rd at Lv.5)\n"
                + "   Hero = Thunder Slash (stun) / Guard Wall (halves damage for all) / Brave Cry (ATK up for all)\n"
                + "   Wizard = Fire (burn) / Heal Light (heals an ally) / Revive (raises a fallen ally, once per battle)\n"
                + "   Human = Poison Strike (poison) / Double Attack / Weak Point (enemy defense down)\n"
                + "- D Defend: reduces damage and restores MP\n"
                + "- H Heal: restores 100 HP (limited uses)\n"
                + "- I Item: use an item from the item box\n"
                + "- T Team Attack: when the gauge reaches 100%, everyone attacks together! (it fills as you act and take damage)\n"
                + "- R Run\n\n"
                + "== Enemy weaknesses ==\n"
                + "Hero = Thunder (bolt), Wizard = Fire, Human = Poison. Hit the element shown as \"Weak\" for x1.5 damage! (The Demon King has no weakness.)\n\n"
                + "== Status effects ==\n"
                + "Poison and Burn deal damage every turn, Stun skips a turn. Defending blocks them.\n\n"
                + "== Watch out ==\n"
                + "- When an enemy gathers power, expect a heavy hit next turn. Defend (D)!\n"
                + "- The Orc King and the Demon King sometimes use an area attack that hits all three.\n"
                + "- Enemies RAGE at low HP, and they have more HP the bigger your party is.\n\n"
                + "== Other ==\n"
                + "- Clearing a stage gives stat points (for each of the three).\n"
                + "- Shop, random events and saving work as before. The save stores the character you chose first.\n"
                + "- Check difficulty, ranking and achievements in Settings.";

        // Custom Panel setup
        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.BorderLayout(0, 10));

        // Text Area
        // 設定で選んだ言語のルールを表示する（日本語 → 日本語 / English → English）
        javax.swing.JTextArea textArea = new javax.swing.JTextArea("en".equals(language) ? rulesEn : rulesJa, 10, 35);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        panel.add(new javax.swing.JScrollPane(textArea), java.awt.BorderLayout.CENTER);

        // Language Toggle Checkbox
        javax.swing.JCheckBox langCheckBox = new javax.swing.JCheckBox("English で表示 / Show in English");
        langCheckBox.setSelected("en".equals(language));
        langCheckBox.addActionListener(e -> {
            if (langCheckBox.isSelected()) {
                textArea.setText(rulesEn);
            } else {
                textArea.setText(rulesJa);
            }
        });
        panel.add(langCheckBox, java.awt.BorderLayout.SOUTH);

        // Show Dialog Box
        JOptionPane.showMessageDialog(this, panel, "📢 遊び方ガイド / How to Play", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateMovement() {
        if (isGameOverState)
            return;
        if (moveLeft && playerX > 10)
            playerX -= SPEED;
        if (moveRight && playerX < 600)
            playerX += SPEED;
        playerImageLabel.setLocation(playerX, playerY);
    }

    private void updateAnimation() {
        if (shakeFrame > 0) {
            shakeFrame--;
            if (shakeFrame % 2 == 0) {
                enemyImageLabel.setLocation(enemyOriginalX + 15, enemyY);
            } else {
                enemyImageLabel.setLocation(enemyOriginalX - 15, enemyY);
            }
            if (shakeFrame == 0)
                enemyImageLabel.setLocation(enemyOriginalX, enemyY);
        }
        if (playerShake > 0) {
            playerShake--;
            playerImageLabel.setLocation(playerX + (playerShake % 2 == 0 ? 14 : -14), playerY);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (!isGameStarted)
            return;

        if (isGameOverState) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER && nextStageButton.isVisible())
                goToNextStage();
            if (e.getKeyCode() == KeyEvent.VK_ESCAPE && restartButton.isVisible())
                resetToTitle();
            return;
        }

        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT)
            moveLeft = true;
        if (key == KeyEvent.VK_RIGHT)
            moveRight = true;

        if (key == KeyEvent.VK_SPACE)
            handleAttackAction();
        if (key == KeyEvent.VK_S)
            handleSkillAction();
        if (key == KeyEvent.VK_D)
            handleDefendAction();
        if (key == KeyEvent.VK_H)
            useHealItem();
        if (key == KeyEvent.VK_R)
            triggerRunDialog();
        if (key == KeyEvent.VK_T)
            teamAttack();
        if (key == KeyEvent.VK_I)
            itemButton.doClick();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_LEFT)
            moveLeft = false;
        if (key == KeyEvent.VK_RIGHT)
            moveRight = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    private void handleAttackAction() {
        if (isGameOverState || isAttacking || turnLocked)
            return;
        if (skipIfStunned())
            return;
        turnLocked = partyMode();
        animateAttackAndExecute(false);
    }

    private void handleSkillAction() {
        if (isGameOverState || isAttacking || turnLocked)
            return;
        if (skipIfStunned())
            return;
        if (partyMode()) {
            choosePower();
            return;
        }
        if (player.getMp() < 40) {
            logTextArea.append(t("⚠ MPが足りません！ (必要MP: 40)\n", "⚠ Not enough MP! (40 MP needed)\n"));
            return;
        }
        player.setMp(player.getMp() - 40);
        animateAttackAndExecute(true);
    }

    private void animateAttackAndExecute(boolean isSkill) {
        isAttacking = true;
        int originalX = playerX;

        Timer forwardTimer = new Timer(10, null);
        forwardTimer.addActionListener(e -> {
            playerX += 25;
            if (playerX >= originalX + 150) {
                ((Timer) e.getSource()).stop();

                executePlayerTurn(isSkill);

                Timer backwardTimer = new Timer(10, null);
                backwardTimer.addActionListener(ev -> {
                    playerX -= 15;
                    if (playerX <= originalX) {
                        playerX = originalX;
                        ((Timer) ev.getSource()).stop();
                        isAttacking = false;
                    }
                });
                backwardTimer.start();
            }
        });
        forwardTimer.start();
    }

    private void handleDefendAction() {
        if (isGameOverState || turnLocked)
            return;
        if (skipIfStunned())
            return;
        turnLocked = partyMode();
        isPlayerDefending = true;
        int mpRecovery = player.getName().contains("wizard") && player.getLevel() >= 5 ? 35 : 20;
        player.setMp(Math.min(100, player.getMp() + mpRecovery));
        logTextArea.append("🛡️ " + pn() + t(" は身を護っている！ (MP+", " is guarding! (MP+") + mpRecovery + ")\n");
        comboCount = 0;
        updateDisplay();
        executeEnemyTurn();
    }

    private void checkUnlockConditions() {
        if (heroLevel >= 3 && !isWizardUnlocked) {
            isWizardUnlocked = true;
            triggerFlashEffect(Color.CYAN);
            logTextArea.append(t("\n👑 【UNLOCK】 ゆうしゃのレベルが3に達したため『wizard』が解放されました！\n\n",
                    "\n👑 [UNLOCK] The Hero reached Level 3, so 'Wizard' is unlocked!\n\n"));
        }
        if (wizardLevel >= 4 && !isHumanUnlocked) {
            isHumanUnlocked = true;
            triggerFlashEffect(new Color(255, 215, 0));
            logTextArea.append(t("\n👑 【UNLOCK】 wizardのレベルが4に達したため『human』が解放されました！\n\n",
                    "\n👑 [UNLOCK] The Wizard reached Level 4, so 'Human' is unlocked!\n\n"));
        }
    }

    private void triggerRunDialog() {
        if (isGameOverState)
            return;
        logTextArea.append("🏃 " + pn() + t(" は戦場から離脱した！\n", " fled the battlefield!\n"));
        showGameClearOrEndScreen(false, t("🏃 戦場から離脱しました！タイトルに戻って仕切り直しましょう。",
                "🏃 You fled the battlefield! Return to the title and try again."));
    }

    private void executePlayerTurn(boolean isSkill) {
        shakeFrame = 12;
        playSE("pouch.wav");

        if (player.getName().contains("wizard")) {
            int passiveMp = player.getLevel() >= 3 ? 10 : 5;
            player.setMp(Math.min(100, player.getMp() + passiveMp));
        }

        double critChance = 0.15;
        if (player.getName().contains("human")) {
            critChance = player.getLevel() >= 5 ? 0.45 : 0.35;
        }

        boolean isCritical = Math.random() < critChance && !isSkill;

        int baseDamage = (int) (player.getAtk() * (0.9 + Math.random() * 0.2));
        if (isSkill)
            baseDamage *= 2.5;

        baseDamage += (attackBuffCount * 15);
        baseDamage += GameProgress.getStat(currentSelectedType, "atk") * 4; // ステータスポイント(ATK)
        if (pAtkUp > 0)
            baseDamage = (int) (baseDamage * 1.3); // 攻撃アップ中 +30%
        if (pAtkDown > 0)
            baseDamage = (int) (baseDamage * 0.7); // 攻撃ダウン中 -30%

        int finalDamage = isCritical ? baseDamage * 2 : baseDamage;
        if (eWeak > 0)
            finalDamage = (int) (finalDamage * 1.3); // 弱点ねらい
        if (weakMul() > 1) {
            finalDamage = (int) (finalDamage * weakMul());
            logTextArea.append(weakMsg());
        }
        playEffect(isSkill ? elementOf(currentSelectedType) : "slash", 950, 380);

        enemy.setHp(Math.max(0, enemy.getHp() - finalDamage));
        if (!isSkill)
            player.setMp(Math.min(100, player.getMp() + 15 + GameProgress.getStat(currentSelectedType, "mp") * 3)); // ステータスポイント(MP)

        showDamageText(enemyDamageLabel, "-" + finalDamage);

        if (isSkill) {
            triggerFlashEffect(Color.MAGENTA);
            shakeScreen(9);
            logTextArea.append(t("✨【SKILL】 ", "✨ [SKILL] ") + pn() + t(" の大魔法が炸裂！ ", "'s great magic explodes! ")
                    + enemy.getName() + t(" に ", " takes ") + finalDamage
                    + t(" のダメージ！\n", " damage!\n"));
        } else if (isCritical) {
            triggerFlashEffect(Color.YELLOW);
            shakeScreen(7);
            logTextArea.append(t("💥 【CRITICAL】 ", "💥 [CRITICAL] ") + pn() + t(" の会心の一撃！ ", "'s critical hit! ")
                    + enemy.getName() + t(" に ", " takes ") + finalDamage
                    + t(" のダメージ！\n", " damage!\n"));
            comboCount++;
        } else {
            logTextArea.append(
                    "⚔️ " + pn() + t(" の攻撃！ ", " attacks! ") + enemy.getName() + t(" に ", " takes ") + finalDamage
                            + t(" のダメージを与えた！\n", " damage!\n"));
            comboCount++;
        }
        if (comboCount > maxComboThisRun)
            maxComboThisRun = comboCount;
        if (comboCount >= 10) {
            String a = unlockAch("combo10");
            if (!a.isEmpty())
                logTextArea.append(a);
        }
        if (isSkill)
            applySkillEffects(); // スキルの追加効果（気絶・やけど・毒）
        applyBossLastStand(); // 最終ボスは、ほとんどの場合ここで踏みとどまる
        updateDisplay();

        if (!enemy.isAlive()) {
            onEnemyDefeated();
            return;
        }

        Timer delayTimer = new Timer(400, ev -> executeEnemyTurn());
        delayTimer.setRepeats(false);
        delayTimer.start();
    }

    private void useHealItem() {
        if (isGameOverState || turnLocked)
            return;
        if (skipIfStunned())
            return;
        if (itemUsesLeft <= 0) {
            logTextArea.append(t("⚠ アイテムがなくなりました！\n", "⚠ No items left!\n"));
            return;
        }
        if (player.getHp() >= player.getMaxHp()) {
            logTextArea.append(t("⚠ HPはすでに満タンです！\n", "⚠ HP is already full!\n"));
            return;
        }

        turnLocked = partyMode();
        playSE("hp.wav");
        itemUsesLeft--;
        healButton.setText(t("💚 回復 (残り: ", "💚 Heal (left: ") + itemUsesLeft + ")");

        int previousHp = player.getHp();
        player.setHp(Math.min(player.getMaxHp(), player.getHp() + 100));
        int healedAmount = player.getHp() - previousHp;

        logTextArea.append(t("💚 アイテムを使用！ ", "💚 Item used! ") + pn() + t(" のHPが ", " recovered ") + healedAmount
                + t(" 回復した！\n", " HP!\n"));

        playerDamageLabel.setForeground(new Color(34, 139, 34));
        showDamageText(playerDamageLabel, "+" + healedAmount);

        triggerFlashEffect(Color.GREEN);
        comboCount = 0;
        updateDisplay();

        Timer delayEnemyTimer = new Timer(1000, ev -> {
            executeEnemyTurn();
        });
        delayEnemyTimer.setRepeats(false);
        delayEnemyTimer.start();
    }

    // 敵を倒したときの処理（ごほうび・レベルアップ・ステージクリア表示）
    private void onEnemyDefeated() {
        logTextArea.append("\n★━━━━━━━━━━━━━━━━━━━━★\n");
        logTextArea.append("★ " + enemy.getName() + t(" を完全に見事に倒した！\n", " was completely defeated!\n"));
        logTextArea.append("★━━━━━━━━━━━━━━━━━━━━★\n\n");
        playerWins++;

        int droppedGold = (int) ((50 + (enemyCount * 30)) * GameProgress.goldMul()
                * (1.0 + 0.5 * GameProgress.getNgPlus()));
        playerGold += droppedGold;

        goldAnimLabel.setText("💰 +" + droppedGold + " Gold!");
        Timer goldFadeTimer = new Timer(1500, ev -> {
            goldAnimLabel.setText("");
            updateDisplay();
        });
        goldFadeTimer.setRepeats(false);
        goldFadeTimer.start();

        logTextArea.append("💰 " + droppedGold + t(" ゴールドを獲得した！\n", " gold obtained!\n"));

        player.levelUp();

        if (currentSelectedType.equals("hero"))
            heroLevel = player.getLevel();
        else if (currentSelectedType.equals("wizard"))
            wizardLevel = player.getLevel();
        else if (currentSelectedType.equals("human"))
            humanLevel = player.getLevel();

        logTextArea.append(t("✨✨【LEVEL UP】✨✨\n", "✨✨ [LEVEL UP] ✨✨\n") + pn() + t(" は レベル: ", " reached Level: ")
                + player.getLevel() + t(" に上がった！\n", "!\n"));
        logTextArea.append(t("👉 (HP と 攻撃力 が大幅にアップしました！)\n\n", "👉 (HP and ATK increased greatly!)\n\n"));

        GameProgress.grantStatPoints(currentSelectedType, 2); // レベルアップで ステータスポイント +2
        levelUpOthers();
        checkUnlockConditions();
        backToLeader();
        updateDisplay();
        autoSave(); // セーブ済みのデータなら、ステージクリアのたびに自動でセーブする
        showGameClearOrEndScreen(true, t("🎉 STAGE CLEAR! 次のステージへ進みましょう！",
                "🎉 STAGE CLEAR! Go to the next stage!") + clearRewards());
        // クリア画面を見せてから、ステータスポイント → （ボスなら）結果画面 の順に出す
        Timer postTimer = new Timer(800, ev -> {
            if (partyMode()) { // 3人分のステータスポイント
                for (int i = 0; i < party.size(); i++) {
                    useActor(i);
                    showStatPointsDialog();
                    storeActor();
                }
                useActor(0);
            } else {
                showStatPointsDialog();
            }
            if (enemyCount >= 6) {
                showEndingDialog();
            }
        });
        postTimer.setRepeats(false);
        postTimer.start();
    }

    private void executeEnemyTurn() {
        if (!enemy.isAlive() || isGameOverState)
            return;
        if (partyMode() && !enemyPhase) { // まだ味方の番
            nextPartyTurn();
            return;
        }

        // 1. 敵の状態異常（毒・やけど・気絶）
        if (tickEnemyStatus())
            return;

        enemyTurnCount++;
        if (partyMode() && !enemyCharging && (enemyCount == 3 || enemyCount >= 6) && Math.random() < 0.25) {
            areaAttack();
            endEnemyTurn();
            return;
        }
        double enemyHpPercent = (double) enemy.getHp() / enemy.getMaxHp();
        boolean isFinal = enemyCount >= 6;

        // 2. 最終ボスの第2形態（HP 50% 以下）
        if (isFinal && !bossPhase2 && enemyHpPercent <= 0.5) {
            bossPhase2 = true;
            enemy.setAtk((int) (enemy.getAtk() * 1.25));
            triggerFlashEffect(new Color(120, 0, 160));
            shakeScreen(14);
            logTextArea.append(t("🌑 【第2形態】 魔王の姿が変わった！ 攻撃力アップ、力を溜める攻撃も使う！\n",
                    "🌑 [PHASE 2] The Demon King transforms! ATK up, and he now charges power attacks!\n"));
        }

        boolean isEnemyEnraged = enemyHpPercent <= 0.40;
        int originalAtk = enemy.getAtk();

        // 3. 「力を溜める」敵（オークキング: 3ターンごと / 魔王の第2形態: 3ターンごと）
        int chargeInterval = 0;
        if (enemyCount == 3)
            chargeInterval = 3;
        else if (isFinal && bossPhase2)
            chargeInterval = 3;

        double mult = 1.0;
        if (enemyCharging) {
            enemyCharging = false;
            mult = isFinal ? 2.4 : 2.0;
            logTextArea.append(t("💥 【POWER STRIKE】 ", "💥 [POWER STRIKE] ") + enemy.getName()
                    + t(" の渾身の一撃！\n", " unleashes an all-out blow!\n"));
        } else if (chargeInterval > 0 && enemyTurnCount % chargeInterval == 0) {
            enemyCharging = true;
            triggerFlashEffect(Color.ORANGE);
            logTextArea.append(t("⚠ ", "⚠ ") + enemy.getName()
                    + t(" は力を溜めている…！ 次のターンは 防御(D) しよう！\n", " is gathering power...! Defend (D) next turn!\n"));
            endEnemyTurn();
            return;
        }

        if (isEnemyEnraged) {
            triggerFlashEffect(Color.RED);
            logTextArea.append(t("🔥 【RAGE MODE】 ", "🔥 [RAGE MODE] ") + enemy.getName()
                    + t(" の攻撃力が1.5倍に暴走中！\n", "'s ATK is raging at 1.5x!\n"));
        }
        int baseAtk = isEnemyEnraged ? (int) (originalAtk * 1.5) : originalAtk;

        boolean passiveGuard = player.getName().contains("ゆうしゃ") && player.getHp() <= (player.getMaxHp() * 0.3);
        boolean playerGuarding = isPlayerDefending || passiveGuard;

        boolean shieldBreakerAttack = Math.random() < 0.35 && isEnemyEnraged;
        boolean lifeStealAttack = Math.random() < 0.30 && !shieldBreakerAttack;

        if (shieldBreakerAttack) {
            logTextArea.append(t("💥 【SHIELD BREAKER】 ", "💥 [SHIELD BREAKER] ") + enemy.getName()
                    + t(" がガードを貫通する一撃を放った！\n", " unleashes a guard-piercing blow!\n"));
            playerGuarding = false;
        }

        // 4. ライオン: 30% で2連続攻撃
        int hits = 1;
        if (enemyCount == 4 && mult == 1.0 && Math.random() < 0.30) {
            hits = 2;
            mult = 0.65;
            logTextArea.append(t("🦁 【DOUBLE STRIKE】 ", "🦁 [DOUBLE STRIKE] ") + enemy.getName()
                    + t(" の2連続攻撃！\n", " attacks twice!\n"));
        }

        int totalTaken = 0;
        int armorAbsorbed = 0;
        for (int h = 0; h < hits && player.isAlive(); h++) {
            enemy.setAtk(Math.max(1, (int) (baseAtk * mult)));
            int oldHp = player.getHp();
            String res = enemy.attack(player, playerGuarding);
            int taken = Math.max(0, oldHp - player.getHp());
            if (taken > 0 && guardWall) { // ガードウォール: ダメージ半分
                player.setHp(player.getHp() + taken / 2);
                taken -= taken / 2;
            }
            if (taken > 0 && armorCount > 0) {
                int refund = (int) (taken * Math.min(0.40, armorCount * 0.08));
                if (refund > 0) {
                    player.setHp(Math.min(player.getMaxHp(), player.getHp() + refund));
                    taken -= refund;
                    armorAbsorbed += refund;
                }
            }
            totalTaken += taken;
            logTextArea.append(res);
        }
        enemy.setAtk(originalAtk);

        if (armorAbsorbed > 0) {
            logTextArea.append(
                    t("🛡️ 鎧がダメージを ", "🛡️ Your armor absorbed ") + armorAbsorbed + t(" 軽減した！\n", " damage!\n"));
        }

        if (lifeStealAttack && totalTaken > 0) {
            int healAmount = (int) (totalTaken * 0.4);
            enemy.setHp(Math.min(enemy.getMaxHp(), enemy.getHp() + healAmount));
            logTextArea.append(t("🧛 【LIFE STEAL】 ", "🧛 [LIFE STEAL] ") + enemy.getName()
                    + t(" はプレイヤーのHPを吸収した！ (敵 HP +", " absorbed the player's HP! (Enemy HP +") + healAmount + ")\n");
            enemyDamageLabel.setForeground(new Color(34, 139, 34));
            showDamageText(enemyDamageLabel, "+" + healAmount);
        }

        if (totalTaken > 0) {
            playerDamageLabel.setForeground(Color.RED);
            showDamageText(playerDamageLabel, "-" + totalTaken);
            playerShake = 10;
            if (mult > 1.5 || hits == 2) {
                shakeScreen(10);
            }
            damageTakenThisStage += totalTaken;
            // 5. 敵の攻撃が当たったときの状態異常（防御していれば防げる）
            if (player.isAlive() && !playerGuarding) {
                applyEnemyHitEffects(mult > 1.5);
            }
        }

        endEnemyTurn();
    }

    // 敵のターンの最後: プレイヤーの状態異常ダメージ・効果の残りターン・勝敗チェック
    private void endEnemyTurn() {
        if (partyMode()) {
            endPartyRound();
            return;
        }
        tickPlayerStatus();
        if (pAtkUp > 0)
            pAtkUp--;
        if (pAtkDown > 0)
            pAtkDown--;
        if (!isPlayerDefending)
            comboCount = 0;
        isPlayerDefending = false;
        updateDisplay();

        if (!player.isAlive()) {
            // 負けたら、そのままゲームオーバー（human が自動で参戦する仕組みは削除）
            showGameClearOrEndScreen(false, t("💀 GAME OVER... 敗北しました。タイトルに戻ってレベルを確認しましょう。",
                    "💀 GAME OVER... You were defeated. Return to the title and check your level."));
        }
    }

    // 敵の毒・やけど・気絶。敵が倒れた / 気絶で動けなかったら true（このターンの敵の攻撃は無し）
    private boolean tickEnemyStatus() {
        int dmg = 0;
        if (ePoison > 0) {
            int d = Math.max(3, enemy.getMaxHp() / 25);
            dmg += d;
            ePoison--;
            logTextArea.append(
                    t("☠ ", "☠ ") + enemy.getName() + t(" は毒で ", " takes ") + d + t(" ダメージ！\n", " poison damage!\n"));
        }
        if (eBurn > 0) {
            int d = Math.max(4, enemy.getMaxHp() / 20);
            dmg += d;
            eBurn--;
            logTextArea.append(
                    t("🔥 ", "🔥 ") + enemy.getName() + t(" はやけどで ", " takes ") + d + t(" ダメージ！\n", " burn damage!\n"));
        }
        if (dmg > 0) {
            enemy.setHp(Math.max(0, enemy.getHp() - dmg));
            enemyDamageLabel.setForeground(Color.ORANGE);
            showDamageText(enemyDamageLabel, "-" + dmg);
            applyBossLastStand();
            updateDisplay();
            if (!enemy.isAlive()) {
                onEnemyDefeated();
                return true;
            }
        }
        if (eStun > 0) {
            eStun--;
            enemyCharging = false;
            logTextArea
                    .append(t("😵 ", "😵 ") + enemy.getName() + t(" は気絶していて動けない！\n", " is stunned and cannot move!\n"));
            endEnemyTurn();
            return true;
        }
        return false;
    }

    // プレイヤーの毒・やけどダメージ
    private void tickPlayerStatus() {
        int dmg = 0;
        if (pPoison > 0) {
            int d = Math.max(2, player.getMaxHp() / 30);
            dmg += d;
            pPoison--;
            logTextArea.append(t("☠ ", "☠ ") + pn() + t(" は毒で ", " takes ") + d + t(" ダメージ！\n", " poison damage!\n"));
        }
        if (pBurn > 0) {
            int d = Math.max(3, player.getMaxHp() / 25);
            dmg += d;
            pBurn--;
            logTextArea.append(t("🔥 ", "🔥 ") + pn() + t(" はやけどで ", " takes ") + d + t(" ダメージ！\n", " burn damage!\n"));
        }
        if (dmg > 0) {
            player.setHp(Math.max(0, player.getHp() - dmg));
            playerDamageLabel.setForeground(new Color(160, 32, 240));
            showDamageText(playerDamageLabel, "-" + dmg);
            damageTakenThisStage += dmg;
        }
    }

    // 敵の種類ごとの状態異常（攻撃が当たったとき）
    private void applyEnemyHitEffects(boolean heavy) {
        double r = Math.random();
        switch (enemyCount) {
            case 1: // スライム: 毒 12%
                if (r < 0.12)
                    inflictPlayer("poison");
                break;
            case 2: // ゴブリン: 毒 35%
                if (r < 0.35)
                    inflictPlayer("poison");
                break;
            case 3: // オークキング: 弱体化 20% / 渾身の一撃のとき気絶 30%
                if (heavy && r < 0.30)
                    inflictPlayer("stun");
                else if (r < 0.20)
                    inflictPlayer("weak");
                break;
            case 4: // ライオン: 毒(出血) 25%
                if (r < 0.25)
                    inflictPlayer("poison");
                break;
            case 5: // ゴブリン(火矢): やけど 25%
                if (r < 0.25)
                    inflictPlayer("burn");
                break;
            default: // 魔王: 第1形態 弱体化 20% / 第2形態 やけど 25%、気絶 15%
                if (bossPhase2) {
                    if (r < 0.15)
                        inflictPlayer("stun");
                    else if (r < 0.40)
                        inflictPlayer("burn");
                } else if (r < 0.20) {
                    inflictPlayer("weak");
                }
                break;
        }
    }

    private void inflictPlayer(String kind) {
        switch (kind) {
            case "poison":
                pPoison = 3;
                logTextArea.append(t("☠ ", "☠ ") + pn() + t(" は毒を受けた！(3ターン)\n", " was poisoned! (3 turns)\n"));
                break;
            case "burn":
                pBurn = 3;
                logTextArea.append(t("🔥 ", "🔥 ") + pn() + t(" はやけどを負った！(3ターン)\n", " was burned! (3 turns)\n"));
                break;
            case "stun":
                pStun = 1;
                logTextArea.append(
                        t("😵 ", "😵 ") + pn() + t(" は気絶した！次のターンは動けない！\n", " was stunned! Cannot act next turn!\n"));
                break;
            default:
                pAtkDown = 3;
                logTextArea.append(
                        t("⬇ ", "⬇ ") + pn() + t(" は弱体化した！攻撃力ダウン(3ターン)\n", " was weakened! ATK down (3 turns)\n"));
                break;
        }
    }

    // プレイヤーが気絶していたら、このターンは何もできない（敵のターンになる）
    private boolean skipIfStunned() {
        if (pStun <= 0) {
            return false;
        }
        pStun--;
        turnLocked = partyMode();
        logTextArea.append(t("😵 ", "😵 ") + pn() + t(" は気絶していて動けない！\n", " is stunned and cannot move!\n"));
        isAttacking = true;
        Timer tm = new Timer(600, ev -> {
            isAttacking = false;
            executeEnemyTurn();
        });
        tm.setRepeats(false);
        tm.start();
        return true;
    }

    // スキルの追加効果: ゆうしゃ=気絶 / wizard=やけど / human=毒。Lv5以上は攻撃アップも
    private void applySkillEffects() {
        if (!enemy.isAlive()) {
            return;
        }
        boolean isFinal = enemyCount >= 6;
        if (currentSelectedType.equals("wizard")) {
            eBurn = 3;
            logTextArea.append(t("🔥 ", "🔥 ") + enemy.getName() + t(" はやけどを負った！(3ターン)\n", " was burned! (3 turns)\n"));
        } else if (currentSelectedType.equals("human")) {
            ePoison = 3;
            logTextArea.append(t("☠ ", "☠ ") + enemy.getName() + t(" は毒を受けた！(3ターン)\n", " was poisoned! (3 turns)\n"));
        } else if (Math.random() < 0.35) {
            if (isFinal) {
                logTextArea.append(t("⚡ 魔王には気絶が効かない！\n", "⚡ The Demon King is immune to stun!\n"));
            } else {
                eStun = 1;
                logTextArea.append(t("⚡ ", "⚡ ") + enemy.getName() + t(" は気絶した！\n", " was stunned!\n"));
            }
        }
        if (player.getLevel() >= 5) {
            pAtkUp = 3;
            logTextArea.append(t("🌟 【Lv.5 スキル進化】 攻撃力アップ！(3ターン)\n", "🌟 [Lv.5 Skill Evolved] ATK up! (3 turns)\n"));
        }
    }

    // 画面の下に出す「状態」の文字（難易度・NG+・状態異常）
    private String battleStatusText() {
        StringBuilder sb = new StringBuilder();
        sb.append("  [").append(GameProgress.difficultyName("en".equals(language)));
        if (GameProgress.getNgPlus() > 0) {
            sb.append(" NG+").append(GameProgress.getNgPlus());
        }
        sb.append("]");
        if (!weaknessOf().isEmpty())
            sb.append("  ").append(t("弱点:", "Weak:")).append(elementIcon(weaknessOf()));
        String me = "";
        if (pPoison > 0)
            me += " ☠" + pPoison;
        if (pBurn > 0)
            me += " 🔥" + pBurn;
        if (pStun > 0)
            me += " 😵";
        if (pAtkDown > 0)
            me += " ⬇ATK" + pAtkDown;
        if (pAtkUp > 0)
            me += " ⬆ATK" + pAtkUp;
        String foe = "";
        if (ePoison > 0)
            foe += " ☠" + ePoison;
        if (eBurn > 0)
            foe += " 🔥" + eBurn;
        if (eStun > 0)
            foe += " 😵";
        if (enemyCharging)
            foe += " ⚠" + t("溜め中", "CHARGING");
        if (!me.isEmpty())
            sb.append("  ").append(t("自分:", "You:")).append(me);
        if (!foe.isEmpty())
            sb.append("  ").append(t("敵:", "Enemy:")).append(foe);
        return sb.toString();
    }

    private void showGameClearOrEndScreen(boolean isWin, String message) {
        isGameOverState = true;
        setShopEnabled(false);
        if (!isWin) {
            message = message + recordRun(false); // ゲームオーバー / 逃げたときもスコアを記録
        }
        logTextArea
                .setText("\n==================================\n" + message + "\n==================================\n");

        attackButton.setVisible(false);
        skillButton.setVisible(false);
        defendButton.setVisible(false);
        healButton.setVisible(false);
        runButton.setVisible(false);

        if (isWin) {
            switchBGM("game win.wav");
            triggerFlashEffect(Color.YELLOW);
            bigGameClearButton.setVisible(true);
            if (enemyCount < 6) {
                nextStageButton.setVisible(true);
            } else {
                restartButton.setVisible(true);
            }
        } else {
            switchBGM("game lose.wav");
            triggerFlashEffect(Color.BLACK);
            bigGameOverButton.setVisible(true);
            restartButton.setVisible(true);
        }
    }

    // ショップはプレイ中だけ使える
    private void setShopEnabled(boolean on) {
        buyPotionButton.setEnabled(on);
        buySwordButton.setEnabled(on);
        buyArmorButton.setEnabled(on);
        buyItemButton.setEnabled(on);
    }

    private void goToNextStage() {
        enemyCount++;
        isGameOverState = false;
        setShopEnabled(true);
        nextStageButton.setVisible(false);
        bigGameClearButton.setVisible(false);

        attackButton.setVisible(true);
        skillButton.setVisible(true);
        defendButton.setVisible(true);
        healButton.setVisible(true);
        runButton.setVisible(true);

        playerX = 80;

        showStageMap(enemyCount); // 次の行き先をマップで見せる

        // ステージの合間のランダムイベント（最終ボスの前は無し）
        if (enemyCount < 6) {
            triggerRandomEvent();
        }

        // 最終ボスの前に、HPとMPを全回復する（ボス戦をフェアにするため）
        if (enemyCount >= 6) {
            player.setHp(player.getMaxHp());
            player.setMp(100);
            for (Member m : party) {
                m.p.setHp(m.p.getMaxHp());
                m.p.setMp(100);
            }
            logTextArea.append(t("🔥 最終ボス戦！ HP と MP が全回復した！\n", "🔥 Final boss battle! HP and MP fully restored!\n"));
        }

        backToLeader();
        joinNewMembers();
        spawnEnemy();
        updateDisplay();
        logTextArea.append(t("\n⚔--- ステージ ", "\n⚔--- Stage ") + enemyCount + t(" 開始！ ---\n", " start! ---\n")
                + stageIntro(enemyCount));
        requestFocusInWindow();
        if (enemyCount >= 6) {
            showBossIntro(); // 最終ボスの登場シーン
        }
    }

    private void resetToTitle() {
        enemyCount = 1;
        currentSaveId = 0;
        isGameOverState = false;
        setShopEnabled(true);
        playerGold = 0;
        attackBuffCount = 0;
        armorCount = 0;
        maxComboThisRun = 0;
        if (buyArmorButton != null) {
            buyArmorButton.setText(armorBtnText());
        }

        attackButton.setVisible(true);
        skillButton.setVisible(true);
        defendButton.setVisible(true);
        healButton.setVisible(true);
        runButton.setVisible(true);

        restartButton.setVisible(false);
        bigGameClearButton.setVisible(false);
        bigGameOverButton.setVisible(false);

        initGameSession(true);

        CardLayout cl = (CardLayout) getContentPane().getLayout();
        cl.show(getContentPane(), "GAMEPLAY");
        this.requestFocusInWindow();
    }

    private void saveButton() {
        try {
            backToLeader();
            updateDisplay();
            int playerNo;
            int level;

            if ("hero".equals(currentSelectedType)) {
                playerNo = 1;
                level = heroLevel;
            } else if ("wizard".equals(currentSelectedType)) {
                playerNo = 2;
                level = wizardLevel;
            } else {
                playerNo = 3;
                level = humanLevel;
            }

            java.sql.Timestamp currentDate = new java.sql.Timestamp(System.currentTimeMillis());

            int savedId = GameSaveManager.saveGameData(currentSaveId, playerNo, level, currentDate, playerGold);

            if (savedId > 0) {
                currentSaveId = savedId;
                savePartyLevels(savedId);
                String itemError = GameSaveManager.saveItemBox(savedId, itemBoxToNumbers(), currentDate);
                if (itemError == null) {
                    JOptionPane.showMessageDialog(this, t("ほぞんしました (セーブID: ", "Saved (Save ID: ") + savedId
                            + t(")\nアイテムも保存しました。", ")\nItems were saved too."));
                } else {
                    JOptionPane.showMessageDialog(this,
                            t("ほぞんしました (セーブID: ", "Saved (Save ID: ") + savedId
                                    + t(")\nただし、アイテムの保存に失敗しました。\n", ")\nHowever, saving the items failed.\n")
                                    + itemError);
                }
            } else {
                JOptionPane.showMessageDialog(this, t("セーブに失敗しました", "Save failed"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, t("セーブエラー: ", "Save error: ") + ex.getMessage());
        }
    }

    private void triggerFlashEffect(Color color) {
        JPanel flashPanel = new JPanel();
        flashPanel.setBackground(color);
        flashPanel.setBounds(0, 0, getWidth(), getHeight());
        backgroundLabel.add(flashPanel);
        backgroundLabel.repaint();
        Timer timer = new Timer(150, e -> {
            backgroundLabel.remove(flashPanel);
            backgroundLabel.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void initGameSession(boolean needToChooseCharacter) {
        runRecorded = false;
        runStartMillis = System.currentTimeMillis();
        runAchievements.clear();
        maxComboThisRun = 0;
        playerX = 80;
        itemUsesLeft = 3;
        retryCount = 0;
        isPlayerDefending = false;
        comboCount = 0;
        healButton.setText(t("💚 回復 (残り: ", "💚 Heal (left: ") + itemUsesLeft + ")");

        if (needToChooseCharacter)
            choicePlayer();
        buildParty();
        spawnEnemy();
        updateDisplay();
        logTextArea.setText("");
        logTextArea.append(t("\n⚔--- ステージ ", "\n⚔--- Stage ") + enemyCount + t(" 開始！ ---\n", " start! ---\n"));
        logTextArea.append(stageIntro(enemyCount));
        showFirstTimeTips();
    }

    private void updateDisplay() {
        if (player == null || enemy == null)
            return;
        updatePartyInfo();

        playerHpBar.setMaximum(player.getMaxHp());
        playerHpBar.setValue(player.getHp());
        playerHpBar.setString(player.getHp() + " / " + player.getMaxHp());

        playerMpBar.setMaximum(100);
        playerMpBar.setValue(player.getMp());
        playerMpBar.setString(player.getMp() + " / 100");

        enemyHpBar.setMaximum(enemy.getMaxHp());
        enemyHpBar.setValue(enemy.getHp());
        enemyHpBar.setString(enemy.getHp() + " / " + enemy.getMaxHp());

        statusLabel.setText(String.format(
                t("【%s (Lv.%d)】[%d Combo]  |  敵: 【%s】", "[%s (Lv.%d)] [%d Combo]  |  Enemy: [%s]"),
                pn(), player.getLevel(), comboCount, enemy.getName()) + battleStatusText());

        if (goldDisplayLabel != null) {
            goldDisplayLabel.setText("💰 Gold: " + playerGold + " G ");
        }
    }

    // キャラクター選択ダイアログ（名前 + キャラクターの絵）。戻り値: 0=ゆうしゃ, 1=wizard, 2=human, ×で閉じたら -1
    private int showCharacterSelectDialog(String option1, String option2, String option3) {
        final int[] result = { JOptionPane.CLOSED_OPTION };

        JDialog dialog = new JDialog(this, t("キャラクター選択", "Character Select"), true);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(t("使用するキャラクターを選択してください", "Choose your character"), SwingConstants.CENTER);
        title.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        dialog.add(title, BorderLayout.NORTH);

        String[] names = { option1, option2, option3 };
        String[] images = { "hero.png", "wizard player.png", "human.png" };
        boolean[] unlocked = { true, isWizardUnlocked, isHumanUnlocked };

        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        for (int i = 0; i < 3; i++) {
            final int index = i;
            JButton btn = new JButton("<html><div style='text-align:center'>" + names[i] + "</div></html>");
            btn.setFocusPainted(false);
            btn.setVerticalTextPosition(SwingConstants.BOTTOM);
            btn.setHorizontalTextPosition(SwingConstants.CENTER);

            // ロック中のキャラクターも絵を出す（暗くして、選べないことが分かるようにする）
            ImageIcon icon = new ImageIcon(images[i]);
            if (icon.getIconWidth() > 0) {
                Image scaled = icon.getImage().getScaledInstance(-1, 170, Image.SCALE_SMOOTH);
                if (unlocked[i]) {
                    btn.setIcon(new ImageIcon(scaled));
                } else {
                    int w = new ImageIcon(scaled).getIconWidth();
                    int h = new ImageIcon(scaled).getIconHeight();
                    java.awt.image.BufferedImage dark = new java.awt.image.BufferedImage(w, h,
                            java.awt.image.BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = dark.createGraphics();
                    g2.drawImage(scaled, 0, 0, null);
                    g2.setComposite(AlphaComposite.SrcAtop);
                    g2.setColor(new Color(0, 0, 0, 170)); // 暗くする
                    g2.fillRect(0, 0, w, h);
                    g2.dispose();
                    btn.setIcon(new ImageIcon(dark));
                }
            }

            btn.addActionListener(ev -> {
                result[0] = index;
                dialog.dispose();
            });
            panel.add(btn);
        }

        dialog.add(panel, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true); // モーダルなので、選ぶまでここで待つ
        return result[0];
    }

    private void choicePlayer() {
        String option1 = t("ゆうしゃ (Lv.", "Hero (Lv.") + heroLevel + t(") [開放済み]", ") [Unlocked]");
        String option2 = isWizardUnlocked ? "wizard (Lv." + wizardLevel + t(") [開放済み]", ") [Unlocked]")
                : t("🔒 wizard (ゆうしゃLv.3で開放)", "🔒 Wizard (unlocks at Hero Lv.3)");
        String option3 = isHumanUnlocked ? "human (Lv." + humanLevel + t(") [開放済み]", ") [Unlocked]")
                : t("🔒 human (wizardLv.4で開放)", "🔒 Human (unlocks at Wizard Lv.4)");

        while (true) {
            // キャラクターの名前だけでなく、ゲームの中のキャラクターの絵も表示する
            int choice = showCharacterSelectDialog(option1, option2, option3);

            if (choice == JOptionPane.CLOSED_OPTION || choice == 0) {
                int calculatedHp = 100 + (heroLevel - 1) * 20;
                int calculatedAtk = 120 + (heroLevel - 1) * 10;
                player = new Player("ゆうしゃ（Hero）", calculatedHp, calculatedAtk, 10, 10, "hero.png");
                player.setLevel(heroLevel);
                currentSelectedType = "hero";
                break;
            } else if (choice == 1) {
                if (isWizardUnlocked) {
                    int calculatedHp = 80 + (wizardLevel - 1) * 15;
                    int calculatedAtk = 125 + (wizardLevel - 1) * 12;
                    player = new Player("wizard（wizard）", calculatedHp, calculatedAtk, 10, 10, "wizard player.png");
                    player.setLevel(wizardLevel);
                    currentSelectedType = "wizard";
                    break;
                } else {
                    JOptionPane.showMessageDialog(this,
                            t("❌ wizardはまだロックされています！\nゆうしゃのレベルを3以上にしてください。",
                                    "❌ Wizard is still locked!\nRaise the Hero to Level 3 or higher."),
                            t("ロック中", "Locked"),
                            JOptionPane.ERROR_MESSAGE);
                }
            } else if (choice == 2) {
                if (isHumanUnlocked) {
                    int calculatedHp = 350 + (humanLevel - 1) * 40;
                    int calculatedAtk = 145 + (humanLevel - 1) * 18;
                    player = new Player("human (human)", calculatedHp, calculatedAtk, 10, 50, "human.png");
                    player.setLevel(humanLevel);
                    currentSelectedType = "human";
                    break;
                } else {
                    JOptionPane.showMessageDialog(this,
                            t("❌ humanはまだロックされています！\nwizardのレベルを4以上にしてください。",
                                    "❌ Human is still locked!\nRaise the Wizard to Level 4 or higher."),
                            t("ロック中", "Locked"),
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        applyStatBonuses(); // ステータスポイントで強化した分を反映

        try {
            ImageIcon playerIcon = new ImageIcon(player.getImagePath());
            playerImageLabel
                    .setIcon(new ImageIcon(playerIcon.getImage().getScaledInstance(500, 500, Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            System.out.println("Player image load failed!");
        }
    }

    private void switchBGM(String fileName) {
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
            bgmClip.close();
        }
        playBGM(fileName);
    }

    private void spawnEnemy() {
        resetBattleState();
        // 敵のレベルは「今使っているキャラ」のレベルだけで決める
        int currentMaxLevel;
        if (currentSelectedType.equals("wizard")) {
            currentMaxLevel = wizardLevel;
        } else if (currentSelectedType.equals("human")) {
            currentMaxLevel = humanLevel;
        } else {
            currentMaxLevel = heroLevel;
        }
        double levelBase = 1.0 + (currentMaxLevel - 1) * 0.15;
        double levelMultiplier = levelBase * enemyScale(); // 攻撃力用
        double hpLevel = levelBase * (1.0 + 0.3 * GameProgress.getNgPlus()); // HP用（難易度は difficultyHpMul で）

        if (enemyCount == 1) {
            int hp = (int) (150 * hpLevel * difficultyHpMul());
            int atk = (int) (18 * levelMultiplier);
            enemy = new Enemy(t("スライム (Lv.", "Slime (Lv.") + currentMaxLevel + ")", hp, atk, 25, 20, "smile enamy.png");
            setBackgroundImage("fristbackgroud.png");
            switchBGM("backgroundmusic.wav");

        } else if (enemyCount == 2) {
            int hp = (int) (300 * hpLevel * difficultyHpMul());
            int atk = (int) (28 * levelMultiplier);
            enemy = new Enemy(t("ゴブリン (Lv.", "Goblin (Lv.") + currentMaxLevel + ")", hp, atk, 25, 20,
                    "dargon enamy.png");
            setBackgroundImage("second backgroud.png");
            switchBGM("background music2.wav");
        } else if (enemyCount == 3) {
            int hp = (int) (500 * hpLevel * difficultyHpMul());
            int atk = (int) (42 * levelMultiplier);
            enemy = new Enemy(t("オークキング (Lv.", "Orc King (Lv.") + currentMaxLevel + ")", hp, atk, 25, 20,
                    "Demon enamy.png");
            setBackgroundImage("backgroundthree.png");
            switchBGM("background music2.wav");
        } else if (enemyCount == 4) {
            // ★ 追加の敵その1: Lion（オークキングの次）
            int hp = (int) (700 * hpLevel * difficultyHpMul());
            int atk = (int) (50 * levelMultiplier);
            enemy = new Enemy("Lion (Lv." + currentMaxLevel + ")", hp, atk, 25, 20, "lion.png");
            setBackgroundIcon(makeStageBackground(4)); // 夕焼けのサバンナ
            switchBGM("background music2.wav");
        } else if (enemyCount == 5) {
            // ★ 追加の敵その2: Goblin（ドラゴンの1つ前）
            int hp = (int) (740 * hpLevel * difficultyHpMul()); // 少し弱くした（850 → 740）
            int atk = (int) (52 * levelMultiplier); // 少し弱くした（58 → 52）
            enemy = new Enemy("Goblin (Lv." + currentMaxLevel + ")", hp, atk, 25, 20, "gobling.png");
            setBackgroundIcon(makeStageBackground(5)); // 火山
            switchBGM("background music2.wav");
        } else {
            int hp = (int) (Math.max(1800, (int) (player.getAtk() * 13.5)) * difficultyHpMul());
            int atk = (int) (Math.max(65, (int) (player.getMaxHp() * 0.11)) * ATK_BY_LEVEL[GameProgress.getDifficulty()]
                    * (1.0 + 0.15 * GameProgress.getNgPlus()));
            enemy = new Enemy(t("魔王 (BOSS - FINAL FORM)", "Demon King (BOSS - FINAL FORM)"), hp, atk, 25, 20,
                    "dargon.png");
            setBackgroundImage("final backgroud.png");
            switchBGM("backgroud music 3.wav");
        }

        try {
            ImageIcon enemyIcon = new ImageIcon(enemy.getImagePath());
            enemyImageLabel
                    .setIcon(new ImageIcon(enemyIcon.getImage().getScaledInstance(500, 500, Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            System.out.println("Enemy image load failed!");
        }
    }

    // ロードしたセーブのキャラクター（currentSelectedType）でプレイヤーを作る
    private void createLoadedPlayer() {
        if (currentSelectedType.equals("wizard")) {
            int calculatedHp = 80 + (wizardLevel - 1) * 15;
            int calculatedAtk = 125 + (wizardLevel - 1) * 12;
            player = new Player("wizard（wizard）", calculatedHp, calculatedAtk, 10, 10, "wizard player.png");
            player.setLevel(wizardLevel);
        } else if (currentSelectedType.equals("human")) {
            int calculatedHp = 350 + (humanLevel - 1) * 40;
            int calculatedAtk = 145 + (humanLevel - 1) * 18;
            player = new Player("human (human)", calculatedHp, calculatedAtk, 10, 50, "human.png");
            player.setLevel(humanLevel);
        } else {
            int calculatedHp = 100 + (heroLevel - 1) * 20;
            int calculatedAtk = 120 + (heroLevel - 1) * 10;
            player = new Player("ゆうしゃ（Hero）", calculatedHp, calculatedAtk, 10, 10, "hero.png");
            player.setLevel(heroLevel);
        }

        applyStatBonuses(); // ステータスポイントで強化した分を反映

        try {
            ImageIcon playerIcon = new ImageIcon(player.getImagePath());
            playerImageLabel
                    .setIcon(new ImageIcon(playerIcon.getImage().getScaledInstance(500, 500, Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            System.out.println("Player image load failed!");
        }
    }

    // アイテム → アイテム番号（DBの ITEM_NO）。1: Bomb, 2: Herb, 3: mp, 4: Shield, 0: なし
    private int itemToNo(Item item) {
        if (item == null) {
            return 0;
        }
        switch (item.getClass().getSimpleName()) {
            case "Bomb":
                return 1;
            case "Herb":
                return 2;
            case "mp":
                return 3;
            case "Shield":
                return 4;
            default:
                return 0;
        }
    }

    // アイテム番号 → アイテム
    private Item noToItem(int itemNo) {
        switch (itemNo) {
            case 1:
                return new Bomb();
            case 2:
                return new Herb();
            case 3:
                return new mp();
            case 4:
                return new Shield();
            default:
                return null;
        }
    }

    // アイテムボックス（10スロット）を番号の配列にする
    private int[] itemBoxToNumbers() {
        int[] nos = new int[itemBox.length];
        for (int i = 0; i < itemBox.length; i++) {
            nos[i] = itemToNo(itemBox[i]);
        }
        return nos;
    }

    // ロードしたセーブのアイテムボックスを復元する
    private void restoreItemsFromSave(int saveId) {
        int[] nos = GameSaveManager.loadItemBox(saveId);
        if (nos == null) {
            return; // アイテム未保存の古いセーブ: 最初のアイテムをそのまま使う
        }
        for (int i = 0; i < itemBox.length; i++) {
            itemBox[i] = (i < nos.length) ? noToItem(nos[i]) : null;
        }
        logTextArea.append(t("💾 アイテムを復元しました！\n", "💾 Items restored!\n"));
    }

    // ==========================================
    // ⚙ 設定 (Settings): セーブデータ・保存アイテムの削除
    // ==========================================
    // inGame = true: ゲーム中の設定（「保存アイテムを削除」も出す） / false: スタート画面の設定（出さない）
    private void showSettingsDialog(boolean inGame) {
        while (true) {
            List<String> ids = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            ids.add("lang");
            labels.add("言語 / Language");
            ids.add("diff");
            labels.add(t("難易度", "Difficulty"));
            ids.add("stat");
            labels.add(t("⭐ ステータスポイント", "⭐ Stat Points"));
            ids.add("map");
            labels.add(t("🗺 ステージマップ", "🗺 Stage Map"));
            ids.add("story");
            labels.add(t("📖 ものがたり", "📖 Story"));
            ids.add("rank");
            labels.add(t("🏆 ランキング", "🏆 Ranking"));
            ids.add("ach");
            labels.add(t("🎖 実績", "🎖 Achievements"));
            ids.add("howto");
            labels.add(t("📢 遊び方", "📢 How to Play"));
            ids.add("delsave");
            labels.add(t("セーブデータを削除", "Delete Save Data"));
            if (inGame) {
                ids.add("delitem");
                labels.add(t("保存アイテムを削除", "Delete Saved Items"));
            }
            ids.add("delall");
            labels.add(t("すべて削除", "Delete All"));

            Object sel = JOptionPane.showInputDialog(this,
                    t("設定を選んでください（キャンセルで閉じる）", "Choose a setting (Cancel to close)"),
                    t("⚙ 設定 (Settings)", "⚙ Settings"),
                    JOptionPane.PLAIN_MESSAGE, null, labels.toArray(new String[0]), labels.get(0));

            String id = (sel == null) ? "close" : ids.get(labels.indexOf(sel.toString()));

            if ("lang".equals(id)) {
                changeLanguageFromSettings();
            } else if ("diff".equals(id)) {
                showDifficultyDialog();
            } else if ("stat".equals(id)) {
                showStatPointsDialog();
            } else if ("map".equals(id)) {
                showStageMap(Math.max(1, enemyCount));
            } else if ("story".equals(id)) {
                showStoryDialog();
            } else if ("rank".equals(id)) {
                showRankingDialog();
            } else if ("ach".equals(id)) {
                showAchievementsDialog();
            } else if ("howto".equals(id)) {
                showRulesDialog();
            } else if ("delsave".equals(id)) {
                deleteOneSaveFromSettings();
            } else if ("delitem".equals(id)) {
                deleteSavedItemsFromSettings();
            } else if ("delall".equals(id)) {
                deleteAllSavesFromSettings();
            } else {
                break; // 閉じる / キャンセル
            }
        }
        this.requestFocusInWindow();
    }

    // ==========================================
    // 🌐 画面の文字を、選んだ言語（日本語 / English）に合わせる
    // ==========================================
    // t("日本語", "English") … 今の言語に合うほうの文字を返す
    private String t(String ja, String en) {
        return "en".equals(language) ? en : ja;
    }

    // 表示用のプレイヤー名（言語に合わせる）。ゲームの判定には使わない
    private String pn() {
        String n = player.getName();
        if (!"en".equals(language)) {
            return n;
        }
        if (n.contains("ゆうしゃ")) {
            return "Hero";
        }
        if (n.contains("wizard")) {
            return "Wizard";
        }
        if (n.contains("human")) {
            return "Human";
        }
        return n;
    }

    // ゲームの中の文字（ボタン・ラベル・ウィンドウのタイトル）を、選んだ言語に切り替える
    private void applyGameLanguage() {
        setTitle(t("本格RPG - ハイブリッド・アンロックバトルシステム + Visual FX", "Battle RPG - Hybrid Unlock Battle System + Visual FX"));
        if (attackButton == null) {
            return;
        }
        attackButton.setText(t("⚔️ 攻撃", "⚔️ Attack"));
        skillButton.setText(t("✨ スキル (MP 40)", "✨ Skill (MP 40)"));
        defendButton.setText(t("🛡️ 防御", "🛡️ Defend"));
        runButton.setText(t("🏃 逃げる", "🏃 Run"));
        nextStageButton.setText(t("⏭️ 次へ", "⏭️ Next"));
        restartButton.setText(t("🔄 キャラ選択へ", "🔄 Character Select"));
        buyPotionButton.setText(t("💚 ポーション (+1回) : 50G", "💚 Potion (+1 use) : 50G"));
        buySwordButton.setText(t("⚔️ 伝説の剣 (ATK +15) : 100G", "⚔️ Legendary Sword (ATK +15) : 100G"));
        buyArmorButton.setText(armorBtnText());
        buyItemButton.setText(itemBtnText());
        healButton.setText(t("💚 回復 (残り: ", "💚 Heal (left: ") + itemUsesLeft + ")");
        if (saveBtnRef != null) {
            saveBtnRef.setText(t("💾 セーブ", "💾 Save"));
        }
        if (settingsBtnRef != null) {
            settingsBtnRef.setText(t("⚙ 設定", "⚙ Settings"));
        }
        if (titleSettingsBtnRef != null) {
            titleSettingsBtnRef.setText(t("⚙ 設定", "⚙ Settings"));
        }
        if (playerHpLabelRef != null) {
            playerHpLabelRef.setText(t("プレイヤー HP:", "Player HP:"));
            playerMpLabelRef.setText(t("プレイヤー MP:", "Player MP:"));
            enemyHpLabelRef.setText(t("敵 HP:", "Enemy HP:"));
        }
        if (player != null && enemy != null) {
            updateDisplay();
        } else if (statusLabel != null) {
            statusLabel.setText(t("【操作】 SPACE : 攻撃 | S : 技 | D : 防御 | H : 回復 | I : アイテム | T : チーム | R : 逃げる",
                    "[Controls] SPACE: Attack | S: Powers | D: Defend | H: Heal | I: Item | T: Team | R: Run"));
        }
    }

    // ==========================================
    // 🌐 言語 (Language): 日本語 / English
    // ==========================================
    private static String loadSavedLanguage() {
        try {
            return "en".equals(PREFS.get("language", "ja")) ? "en" : "ja";
        } catch (Exception e) {
            return "ja";
        }
    }

    private void saveLanguage() {
        try {
            PREFS.put("language", language);
        } catch (Exception e) {
            System.out.println("Language save failed: " + e.getMessage());
        }
    }

    // 言語を選ぶダイアログ
    private void changeLanguageFromSettings() {
        String[] langs = { "日本語", "English" };
        int current = "en".equals(language) ? 1 : 0;

        int choice = JOptionPane.showOptionDialog(this,
                "言語を選んでください / Select a language",
                "言語 / Language",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, langs, langs[current]);

        if (choice == 0 || choice == 1) {
            language = (choice == 1) ? "en" : "ja";
            saveLanguage();
            applyTitleLanguage();
            applyGameLanguage();
            JOptionPane.showMessageDialog(this,
                    choice == 1 ? "Language: English" : "言語：日本語");
        }
    }

    // スタート画面（背景の絵・タイトル・START / EXIT ボタン）を、言語に合わせて切り替える
    // 日本語: 「スタート」「終了」 / English: 「START」「EXIT」
    private void applyTitleLanguage() {
        if (titleStartBtnRef == null || titleExitBtnRef == null) {
            return;
        }
        boolean ja = !"en".equals(language);
        startScreenLabel.setIcon(createStartBackground()); // タイトルの文字も言語に合わせて描き直す
        styleTitleButton(titleStartBtnRef, ja ? "スタート" : "START", new Color(150, 45, 45), ja);
        styleTitleButton(titleExitBtnRef, ja ? "終　了" : "EXIT", new Color(42, 48, 80), ja);
    }

    // スタート画面のボタンの見た目（暗い背景 + 金色の枠。マウスを乗せると少し明るくなる）
    private void styleTitleButton(JButton btn, String text, Color base, boolean ja) {
        btn.setText(text);
        btn.setFont(ja ? new Font("MS ゴシック", Font.BOLD, 34) : new Font("Arial", Font.BOLD, 36));
        btn.setForeground(Color.WHITE);
        btn.putClientProperty("baseColor", base);
        btn.setBackground(base);
        btn.setBorder(BorderFactory.createLineBorder(new Color(230, 200, 120), 3));
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);

        if (btn.getClientProperty("hoverInit") == null) { // マウスを乗せたときの動きは1回だけ登録する
            btn.putClientProperty("hoverInit", Boolean.TRUE);
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    Color b = (Color) btn.getClientProperty("baseColor");
                    btn.setBackground(b.brighter());
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    btn.setBackground((Color) btn.getClientProperty("baseColor"));
                }
            });
        }
        btn.repaint();
    }

    // 画像ファイルを、はば・たかさの枠におさまるように（たて横の比率は変えずに）描く。ファイルが無いときは何もしない
    private void drawFitted(Graphics2D g, String file, int x, int y, int boxW, int boxH) {
        ImageIcon icon = new ImageIcon(file);
        int iw = icon.getIconWidth();
        int ih = icon.getIconHeight();
        if (iw <= 0 || ih <= 0) {
            return;
        }
        double scale = Math.min((double) boxW / iw, (double) boxH / ih);
        int dw = (int) (iw * scale);
        int dh = (int) (ih * scale);
        int dx = x + (boxW - dw) / 2;
        int dy = y + (boxH - dh); // 枠の下にそろえる

        g.setColor(new Color(0, 0, 0, 90)); // 足もとのかげ
        g.fillOval(x + boxW / 6, y + boxH - 8, boxW * 2 / 3, 14);

        Object old = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(icon.getImage(), dx, dy, dw, dh, null);
        if (old != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, old);
        }
    }

    // スタート画面の背景の絵を、プログラムで描く（570 x 970）
    private ImageIcon createStartBackground() {
        final int w = 570;
        final int h = 970;
        final boolean ja = !"en".equals(language);

        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 夜空のグラデーション
        g.setPaint(new GradientPaint(0, 0, new Color(16, 18, 34), 0, h, new Color(62, 30, 72)));
        g.fillRect(0, 0, w, h);

        // 星
        java.util.Random rnd = new java.util.Random(7);
        for (int i = 0; i < 120; i++) {
            int x = rnd.nextInt(w);
            int y = rnd.nextInt(h - 320);
            int size = 1 + rnd.nextInt(3);
            g.setColor(new Color(255, 255, 255, 70 + rnd.nextInt(160)));
            g.fillOval(x, y, size, size);
        }

        // キャラクターたちのうしろの光
        int cx = w / 2;
        RadialGradientPaint glow = new RadialGradientPaint(
                new java.awt.geom.Point2D.Float(cx, 480), 300,
                new float[] { 0f, 1f },
                new Color[] { new Color(255, 205, 120, 100), new Color(255, 205, 120, 0) });
        g.setPaint(glow);
        g.fillRect(0, 200, w, 540);

        // ゲームに出てくる敵とプレイヤーを、全員まとめて並べる（画像ファイルがあるものだけ描く）
        // drawFitted(g, ファイル名, x, y, はばの上限, たかさの上限)
        // 敵（うしろ）
        drawFitted(g, "dargon.png", 155, 245, 260, 260); // 魔王（最終ボス）
        drawFitted(g, "smile enamy.png", 5, 275, 150, 150); // スライム
        drawFitted(g, "Demon enamy.png", 5, 425, 150, 150); // オークキング
        drawFitted(g, "dargon enamy.png", 415, 275, 150, 150); // ゴブリン
        drawFitted(g, "lion.png", 415, 425, 150, 150); // Lion
        drawFitted(g, "gobling.png", 210, 490, 150, 110); // Goblin
        // プレイヤー（まえ）
        drawFitted(g, "hero.png", 10, 590, 175, 145); // ゆうしゃ
        drawFitted(g, "wizard player.png", 197, 590, 175, 145); // wizard
        drawFitted(g, "human.png", 385, 590, 175, 145); // human

        // タイトル
        String title = ja ? "本格RPG" : "BATTLE RPG";
        String sub = ja ? "ハイブリッド・アンロック　バトル" : "Hybrid Unlock Battle System";
        Font titleFont = ja ? new Font("MS ゴシック", Font.BOLD, 80) : new Font("Arial", Font.BOLD, 70);
        g.setFont(titleFont);
        FontMetrics fm = g.getFontMetrics();
        int tx = (w - fm.stringWidth(title)) / 2;
        g.setColor(new Color(0, 0, 0, 150));
        g.drawString(title, tx + 4, 154); // かげ
        g.setPaint(new GradientPaint(0, 100, new Color(255, 232, 150), 0, 160, new Color(230, 160, 60)));
        g.drawString(title, tx, 150);

        g.setFont(ja ? new Font("MS ゴシック", Font.PLAIN, 22) : new Font("Arial", Font.PLAIN, 22));
        fm = g.getFontMetrics();
        g.setColor(new Color(220, 225, 245));
        g.drawString(sub, (w - fm.stringWidth(sub)) / 2, 205);

        // 飾りの線
        g.setColor(new Color(230, 195, 110, 200));
        g.drawLine(60, 235, cx - 20, 235);
        g.drawLine(cx + 20, 235, w - 60, 235);
        g.fillPolygon(new int[] { cx, cx + 9, cx, cx - 9 }, new int[] { 226, 235, 244, 235 }, 4);

        g.dispose();
        return new ImageIcon(img);
    }

    // 「セーブ1 : ゆうしゃ (Lv.3) / 200G」のように、誰のデータか分かる表示名を作る
    private String makeSaveLabel(int id) {
        int[] data = GameSaveManager.loadGameDataById(id); // [0]: PLAYER_NO, [1]: LVL, [2]: BALANCE
        String name = data[0] == 2 ? t("wizard", "Wizard") : (data[0] == 3 ? t("human", "Human") : t("ゆうしゃ", "Hero"));
        return t("セーブ", "Save ") + id + " : " + name + " (Lv." + data[1] + ") / " + data[2] + "G";
    }

    // セーブIDを選ぶダイアログ。キャンセルや、セーブが無いときは -1 を返す
    private int pickSaveId(String message) {
        List<Integer> idList = GameSaveManager.getSaveIdList();
        if (idList == null || idList.isEmpty()) {
            JOptionPane.showMessageDialog(this, t("セーブデータがありません。", "There is no save data."));
            return -1;
        }

        String[] labels = new String[idList.size()];
        for (int i = 0; i < idList.size(); i++) {
            labels[i] = makeSaveLabel(idList.get(i));
        }

        Object selected = JOptionPane.showInputDialog(this, message, t("⚙ 設定 (Settings)", "⚙ Settings"),
                JOptionPane.QUESTION_MESSAGE, null, labels, labels[0]);
        if (selected == null) {
            return -1;
        }
        for (int i = 0; i < labels.length; i++) {
            if (labels[i].equals(selected)) {
                return idList.get(i);
            }
        }
        return -1;
    }

    private boolean confirmDelete(String message) {
        int answer = JOptionPane.showConfirmDialog(this, message, t("削除の確認", "Confirm Delete"),
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return answer == JOptionPane.YES_OPTION;
    }

    private void clearItemBoxInMemory() {
        for (int i = 0; i < itemBox.length; i++) {
            itemBox[i] = null;
        }
    }

    // セーブデータ（レベル・ゴールド・アイテムすべて）を1つ削除
    private void deleteOneSaveFromSettings() {
        int id = pickSaveId(
                t("削除するセーブデータを選んでください（アイテムも一緒に消えます）", "Choose the save to delete (its items are deleted too)"));
        if (id < 0) {
            return;
        }
        if (!confirmDelete(
                t("セーブID ", "Save ") + id + t(" を削除しますか？\nこの操作は元に戻せません。", " - delete it?\nThis cannot be undone."))) {
            return;
        }

        String error = GameSaveManager.deleteSave(id);
        if (error == null) {
            if (id == currentSaveId) {
                currentSaveId = 0; // 今遊んでいるセーブを消したので、次のセーブは新規扱い
            }
            JOptionPane.showMessageDialog(this, t("セーブID ", "Save ") + id + t(" を削除しました。", " deleted."));
        } else {
            JOptionPane.showMessageDialog(this, t("削除に失敗しました。\n", "Delete failed.\n") + error);
        }
    }

    // 保存されたアイテムだけを削除（レベル・ゴールドは残る）
    private void deleteSavedItemsFromSettings() {
        int id = pickSaveId(t("アイテムを削除するセーブデータを選んでください（レベル・ゴールドは残ります）",
                "Choose the save whose items to delete (level and gold are kept)"));
        if (id < 0) {
            return;
        }
        if (!confirmDelete(t("セーブID ", "Save ") + id
                + t(" の保存アイテムを削除しますか？\nこの操作は元に戻せません。", " - delete its saved items?\nThis cannot be undone."))) {
            return;
        }

        String error = GameSaveManager.deleteSavedItems(id);
        if (error == null) {
            if (id == currentSaveId) {
                clearItemBoxInMemory(); // 今のゲームのアイテムボックスも空にする
            }
            JOptionPane.showMessageDialog(this,
                    t("セーブID ", "Save ") + id + t(" の保存アイテムを削除しました。", " - saved items deleted."));
        } else {
            JOptionPane.showMessageDialog(this, t("削除に失敗しました。\n", "Delete failed.\n") + error);
        }
    }

    // すべてのセーブデータとアイテムを削除
    private void deleteAllSavesFromSettings() {
        if (!confirmDelete(t("すべてのセーブデータとアイテムを削除しますか？\nこの操作は元に戻せません。",
                "Delete ALL save data and items?\nThis cannot be undone."))) {
            return;
        }

        String error = GameSaveManager.deleteAllSaves();
        if (error == null) {
            currentSaveId = 0;
            JOptionPane.showMessageDialog(this, t("すべてのセーブデータを削除しました。", "All save data deleted."));
        } else {
            JOptionPane.showMessageDialog(this, t("削除に失敗しました。\n", "Delete failed.\n") + error);
        }
    }

    // ==========================================
    // 🆕 新機能: イベント・実績・ランキング・難易度・背景
    // ==========================================
    private void resetBattleState() {
        pPoison = pBurn = pStun = pAtkDown = pAtkUp = 0;
        ePoison = eBurn = eStun = 0;
        enemyTurnCount = 0;
        enemyCharging = false;
        bossPhase2 = false;
        bossRevivedOnce = false;
        damageTakenThisStage = 0;
        clearExtra = "";
        startPartyBattle();
    }

    // 難易度ごとの「敵のHP」と「敵の攻撃力」の倍率: { かんたん, ふつう, むずかしい }
    // （何回も自動でプレイして、クリアできる割合が かんたん≒ほぼ全員 / ふつう≒8割 / むずかしい≒4割 になるように決めた）
    private static final double[] HP_BY_LEVEL = { 0.55, 0.64, 0.76 };
    private static final double[] ATK_BY_LEVEL = { 0.45, 0.51, 0.59 };

    // 難易度ごとの敵HP。人数が多いほど敵のHPも増える
    private double difficultyHpMul() {
        int d = GameProgress.getDifficulty();
        double party3 = 1.0 + 0.8 * Math.max(0, party.size() - 1);
        return HP_BY_LEVEL[d] * party3;
    }

    // 敵の攻撃力の倍率（難易度 × NG+）
    private double enemyScale() {
        return ATK_BY_LEVEL[GameProgress.getDifficulty()] * (1.0 + 0.3 * GameProgress.getNgPlus());
    }

    private String armorBtnText() {
        return t("🛡️ 鎧 (被ダメ-8%) : 150G", "🛡️ Armor (-8% dmg) : 150G") + " (" + armorCount + "/5)";
    }

    private String itemBtnText() {
        return t("🎁 ランダムアイテム : 80G", "🎁 Random Item : 80G");
    }

    private Item randomItem() {
        switch ((int) (Math.random() * 4)) {
            case 0:
                return new Bomb();
            case 1:
                return new Herb();
            case 2:
                return new mp();
            default:
                return new Shield();
        }
    }

    // 実績を解除する。新しく解除したときだけ、お知らせの文字を返す（解除済みなら ""）
    private String unlockAch(String id) {
        if (GameProgress.unlock(id)) {
            runAchievements.add(GameProgress.achName(id, "en".equals(language)));
            return t("\n🎖 実績解除！ 【", "\n🎖 Achievement unlocked! [") + GameProgress.achName(id, "en".equals(language))
                    + t("】\n", "]\n");
        }
        return "";
    }

    // ステージクリア時のごほうび・実績・スコア（クリア画面に出す文字を返す）
    private String clearRewards() {
        StringBuilder sb = new StringBuilder();
        sb.append(unlockAch("first_win"));
        if (damageTakenThisStage == 0) {
            sb.append(unlockAch("no_damage"));
        }
        if (player.getLevel() == 5) {
            sb.append(t("\n🌟 レベル5！ スキルが進化: 使うと攻撃力アップ(3ターン)！\n",
                    "\n🌟 Level 5! Skill evolved: using it also boosts ATK (3 turns)!\n"));
        }
        if (enemyCount >= 6) {
            sb.append(unlockAch("boss_clear"));
            if (GameProgress.getDifficulty() == 2) {
                sb.append(unlockAch("hard_clear"));
            }
            int ng = GameProgress.getNgPlus();
            if (ng >= 1) {
                sb.append(unlockAch("ng_plus"));
            }
            sb.append(recordRun(true)); // スコアを記録（ボスを倒した）
            GameProgress.setNgPlus(ng + 1);
            sb.append(t("🔁 NG+ ", "🔁 NG+ ")).append(ng + 1).append(t(" が解放！ 次の冒険は敵が強くなり、ゴールドも増える！\n",
                    " unlocked! Enemies get tougher next run, and gold increases!\n"));
        }
        return sb.toString();
    }

    // 1回の冒険（ラン）が終わったときに、スコアを1回だけ記録する。
    // ボスを倒したとき / ゲームオーバー・逃げたとき。表示用の文字を返す。
    private boolean runRecorded = false;
    private int lastRunScore = 0; // 直近のスコア（クリア画面用）
    private long runStartMillis = System.currentTimeMillis(); // 冒険を始めた時間
    private final List<String> runAchievements = new ArrayList<>(); // この冒険で解除した実績

    private String recordRun(boolean bossDefeated) {
        if (runRecorded || player == null) {
            return "";
        }
        runRecorded = true;
        int cleared = bossDefeated ? enemyCount : Math.max(0, enemyCount - 1); // 倒したステージ数
        int[] diffBonus = { 0, 200, 500 };
        int score = cleared * 300 + playerGold + player.getLevel() * 100 + maxComboThisRun * 20
                + GameProgress.getNgPlus() * 500 + diffBonus[GameProgress.getDifficulty()] + (bossDefeated ? 1000 : 0);
        lastRunScore = score;
        recordScore(score);
        return t("\n🏆 スコア: ", "\n🏆 Score: ") + score + t("  (倒したステージ: ", "  (Stages cleared: ") + cleared + ")\n";
    }

    private void recordScore(int score) {
        final int playerNo = "hero".equals(currentSelectedType) ? 1 : ("wizard".equals(currentSelectedType) ? 2 : 3);
        final int level = player.getLevel();
        String label = ("hero".equals(currentSelectedType) ? "Hero"
                : ("wizard".equals(currentSelectedType) ? "Wizard" : "Human"))
                + " Lv" + level + " " + GameProgress.difficultyName(true);
        GameProgress.addLocalScore(score, label);
        // DBへの保存は、ゲームが止まらないように別スレッドで行う（テーブルが無くても失敗するだけ）
        new Thread(() -> GameSaveManager.saveScore(playerNo, level, score,
                new java.sql.Timestamp(System.currentTimeMillis()))).start();
    }

    // ステージの合間のランダムイベント（宝箱 / 泉 / 商人）
    private void triggerRandomEvent() {
        if (Math.random() > 0.45) {
            return;
        }
        int kind = (int) (Math.random() * 3);
        if (kind == 0) {
            String[] opts = { t("開ける", "Open it"), t("やめておく", "Leave it") };
            int c = JOptionPane.showOptionDialog(this,
                    t("道ばたに宝箱がある…！ 開ける？ (罠かもしれない)",
                            "A treasure chest sits by the road...! Open it? (It might be trapped)"),
                    t("🎁 イベント", "🎁 Event"), JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts,
                    opts[0]);
            if (c == 0) {
                if (Math.random() < 0.70) {
                    int gold = 40 + enemyCount * 25 + (int) (Math.random() * 50);
                    playerGold += gold;
                    logTextArea.append(t("🎁 宝箱から ", "🎁 The chest held ") + gold + t(" ゴールドを手に入れた！\n", " gold!\n"));
                } else {
                    int dmg = Math.max(1, Math.min(player.getHp() - 1, player.getMaxHp() / 8));
                    player.setHp(player.getHp() - dmg);
                    logTextArea.append(
                            t("💥 罠だった！ ", "💥 It was a trap! ") + dmg + t(" ダメージを受けた…\n", " damage taken...\n"));
                }
            }
        } else if (kind == 1) {
            String[] opts = { t("飲む", "Drink"), t("通りすぎる", "Walk past") };
            int c = JOptionPane.showOptionDialog(this,
                    t("きれいな泉を見つけた。体力が回復しそうだ…", "You found a clear spring. It looks restorative..."),
                    t("💧 イベント", "💧 Event"), JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts,
                    opts[0]);
            if (c == 0) {
                int heal = player.getMaxHp() * 3 / 10;
                player.setHp(Math.min(player.getMaxHp(), player.getHp() + heal));
                player.setMp(Math.min(100, player.getMp() + 30));
                logTextArea.append(
                        t("💧 泉の水で HP が回復し、MP も +30 された！\n", "💧 The spring restored your HP and gave MP +30!\n"));
            }
        } else {
            String[] opts = { t("買う (60G)", "Buy (60G)"), t("断る", "Decline") };
            Item offer = randomItem();
            int c = JOptionPane.showOptionDialog(this,
                    t("旅の商人が ", "A traveling merchant offers ") + offer.getName()
                            + t(" を 60G で売っている。\n(所持金: ", " for 60G.\n(Gold: ") + playerGold + "G)",
                    t("🧳 イベント", "🧳 Event"), JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts,
                    opts[0]);
            if (c == 0) {
                if (playerGold >= 60) {
                    playerGold -= 60;
                    addItemToBox(offer);
                } else {
                    logTextArea.append(t("❌ ゴールドが足りません！\n", "❌ Not enough gold!\n"));
                }
            }
        }
        updateDisplay();
    }

    private void showDifficultyDialog() {
        String[] opts = {
                t("かんたん", "Easy"),
                t("ふつう", "Normal"),
                t("むずかしい", "Hard") };
        int c = JOptionPane.showOptionDialog(this,
                t("難易度を選んでください（次のステージから反映）\n"
                        + "かんたん: 敵が弱い / ボスを倒しやすい / ゴールド少なめ\n"
                        + "ふつう: ふつう\n"
                        + "むずかしい: 敵が強い / ボスを倒しにくい / ゴールド1.5倍",
                        "Select a difficulty (applies from the next stage)\n"
                                + "Easy: weaker enemies / easier boss / less gold\n"
                                + "Normal: standard\n"
                                + "Hard: stronger enemies / harder boss / 1.5x gold"),
                t("難易度", "Difficulty"), JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opts,
                opts[GameProgress.getDifficulty()]);
        if (c >= 0 && c <= 2) {
            GameProgress.setDifficulty(c);
            updateDisplay();
        }
    }

    private void showRankingDialog() {
        StringBuilder sb = new StringBuilder();
        List<String[]> db = GameSaveManager.getTopScores(10);
        if (db != null && !db.isEmpty()) {
            sb.append(t("🏆 ランキング（データベース）\n\n", "🏆 Ranking (database)\n\n"));
            int rank = 1;
            for (String[] r : db) {
                String who = "1".equals(r[1]) ? "Hero" : ("2".equals(r[1]) ? "Wizard" : "Human");
                sb.append(rank++).append(". ").append(r[0]).append(" pt   ").append(who).append(" Lv").append(r[2])
                        .append("   ").append(r[3]).append("\n");
            }
        } else {
            sb.append(t("🏆 ランキング（このパソコン）\n\n", "🏆 Ranking (this computer)\n\n"));
            List<String> local = GameProgress.getLocalScores();
            if (local.isEmpty()) {
                sb.append(t("まだ記録がありません。魔王を倒そう！", "No records yet. Defeat the Demon King!"));
            }
            int rank = 1;
            for (String s : local) {
                int bar = s.indexOf('|');
                sb.append(rank++).append(". ").append(s.substring(0, bar)).append(" pt   ").append(s.substring(bar + 1))
                        .append("\n");
            }
        }
        JOptionPane.showMessageDialog(this, sb.toString(), t("🏆 ランキング", "🏆 Ranking"),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAchievementsDialog() {
        StringBuilder sb = new StringBuilder();
        int done = 0;
        String[] ids = GameProgress.achievementIds();
        for (String id : ids) {
            boolean ok = GameProgress.has(id);
            if (ok) {
                done++;
            }
            sb.append(ok ? "✔ " : "✖ ").append(GameProgress.achName(id, "en".equals(language))).append("\n");
        }
        sb.insert(0, t("🎖 実績 ", "🎖 Achievements ") + done + "/" + ids.length + "\n\n");
        JOptionPane.showMessageDialog(this, sb.toString(), t("🎖 実績", "🎖 Achievements"),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void setBackgroundIcon(ImageIcon icon) {
        backgroundLabel.setIcon(icon);
    }

    // ステージ4・5の背景を、プログラムで描く（絵のファイルが無くても動く）
    private ImageIcon makeStageBackground(int style) {
        int w = WINDOW_WIDTH;
        int h = WINDOW_HEIGHT - 250;
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h,
                java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        java.util.Random rnd = new java.util.Random(style * 31L);
        int ground = (int) (h * 0.74);

        if (style == 4) {
            // 夕焼けのサバンナ
            g.setPaint(new GradientPaint(0, 0, new Color(255, 150, 70), 0, ground, new Color(100, 45, 120)));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(255, 225, 130, 70));
            g.fillOval((int) (w * 0.66) - 60, (int) (h * 0.30) - 60, 400, 400);
            g.setColor(new Color(255, 235, 150));
            g.fillOval((int) (w * 0.66), (int) (h * 0.30), 280, 280);
            g.setColor(new Color(80, 40, 95));
            Polygon hills = new Polygon();
            hills.addPoint(0, ground);
            for (int x = 0; x <= w; x += 60) {
                hills.addPoint(x, ground - 40 - rnd.nextInt(90));
            }
            hills.addPoint(w, ground);
            g.fillPolygon(hills);
            g.setColor(new Color(55, 28, 28));
            g.fillRect(0, ground, w, h - ground);
            g.setColor(new Color(28, 18, 22));
            int[] treeX = { 140, 520, 1020 };
            for (int x : treeX) {
                g.fillRect(x, ground - 170, 14, 170);
                g.fillOval(x - 95, ground - 215, 205, 60);
                g.fillOval(x - 60, ground - 245, 140, 55);
            }
        } else {
            // 火山
            g.setPaint(new GradientPaint(0, 0, new Color(15, 0, 5), 0, ground, new Color(160, 40, 0)));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(255, 120, 30, 60));
            g.fillOval((int) (w * 0.5) - 260, (int) (h * 0.12), 520, 360);
            g.setColor(new Color(38, 26, 26));
            Polygon volcano = new Polygon();
            volcano.addPoint((int) (w * 0.12), ground);
            volcano.addPoint((int) (w * 0.44), (int) (h * 0.30));
            volcano.addPoint((int) (w * 0.56), (int) (h * 0.30));
            volcano.addPoint((int) (w * 0.88), ground);
            g.fillPolygon(volcano);
            g.setColor(new Color(255, 110, 20));
            g.fillOval((int) (w * 0.44), (int) (h * 0.30) - 14, (int) (w * 0.12), 30);
            g.setStroke(new BasicStroke(7f));
            g.setColor(new Color(255, 90, 10));
            g.drawLine((int) (w * 0.50), (int) (h * 0.32), (int) (w * 0.43), (int) (h * 0.55));
            g.drawLine((int) (w * 0.52), (int) (h * 0.32), (int) (w * 0.60), (int) (h * 0.60));
            g.setStroke(new BasicStroke(1f));
            for (int i = 0; i < 140; i++) {
                int x = rnd.nextInt(w);
                int y = rnd.nextInt(ground);
                int s = 2 + rnd.nextInt(4);
                g.setColor(new Color(255, 140 + rnd.nextInt(80), 40, 90 + rnd.nextInt(140)));
                g.fillOval(x, y, s, s);
            }
            g.setColor(new Color(24, 14, 14));
            g.fillRect(0, ground, w, h - ground);
            g.setColor(new Color(200, 60, 0, 120));
            for (int x = 0; x < w; x += 90) {
                g.fillRect(x + rnd.nextInt(40), ground + 8, 50, 3);
            }
        }
        g.dispose();
        return new ImageIcon(img);
    }

    // ==========================================
    // 🎬 ボス登場シーン / 🏁 エンディング / 💾 自動セーブ / 💡 ヒント
    // ==========================================
    // 最終ボスの登場: 画面が暗くなり、「魔王」の文字が出る（操作は少しの間止まる）
    private void showBossIntro() {
        final int w = WINDOW_WIDTH;
        final int h = WINDOW_HEIGHT - 250;
        final int[] frame = { 0 };
        final int total = 80; // 80 × 30ms = 2.4秒
        final String title = t("魔王", "DEMON KING");
        final String sub = t("— 最 終 決 戦 —", "— FINAL BATTLE —");
        isAttacking = true;
        triggerFlashEffect(new Color(120, 0, 160));
        shakeScreen(12);

        JPanel overlay = new JPanel() {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int f = frame[0];
                float dark = f < 12 ? f / 12f : (f > total - 18 ? Math.max(0f, (total - f) / 18f) : 1f);
                g.setColor(new Color(0f, 0f, 0f, 0.88f * dark));
                g.fillRect(0, 0, getWidth(), getHeight());
                float textA = f < 14 ? 0f
                        : (f > total - 18 ? Math.max(0f, (total - f) / 18f) : Math.min(1f, (f - 14) / 14f));
                if (textA > 0f) {
                    g.setFont(new Font("Serif", Font.BOLD, 120));
                    FontMetrics fm = g.getFontMetrics();
                    int tx = (getWidth() - fm.stringWidth(title)) / 2;
                    int ty = getHeight() / 2;
                    g.setColor(new Color(90, 0, 0, (int) (255 * textA)));
                    g.drawString(title, tx + 5, ty + 5);
                    g.setColor(new Color(235, 40, 40, (int) (255 * textA)));
                    g.drawString(title, tx, ty);
                    g.setFont(new Font("SansSerif", Font.BOLD, 30));
                    FontMetrics fm2 = g.getFontMetrics();
                    g.setColor(new Color(230, 230, 230, (int) (255 * textA)));
                    g.drawString(sub, (getWidth() - fm2.stringWidth(sub)) / 2, ty + 60);
                }
                g.dispose();
            }
        };
        overlay.setOpaque(false);
        overlay.setBounds(0, 0, w, h);
        backgroundLabel.add(overlay, 0);
        backgroundLabel.repaint();

        Timer tm = new Timer(30, null);
        tm.addActionListener(e -> {
            frame[0]++;
            overlay.repaint();
            if (frame[0] >= total) {
                ((Timer) e.getSource()).stop();
                backgroundLabel.remove(overlay);
                backgroundLabel.repaint();
                isAttacking = false;
                requestFocusInWindow();
            }
        });
        tm.start();
    }

    // ボスを倒したあとの結果画面
    private void showEndingDialog() {
        long sec = Math.max(0, (System.currentTimeMillis() - runStartMillis) / 1000);
        String time = String.format("%d:%02d", sec / 60, sec % 60);
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        p.setBackground(new Color(20, 14, 30));
        p.setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));
        JLabel title = new JLabel("🏆 GAME CLEAR 🏆", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(255, 215, 0));
        p.add(title);
        String[] lines = {
                t("スコア: ", "Score: ") + lastRunScore,
                t("倒したステージ: 6 / 6", "Stages cleared: 6 / 6"),
                t("キャラクター: ", "Character: ") + pn() + "  Lv." + player.getLevel(),
                t("最大コンボ: ", "Max combo: ") + maxComboThisRun,
                t("プレイ時間: ", "Play time: ") + time,
                t("難易度: ", "Difficulty: ") + GameProgress.difficultyName("en".equals(language))
                        + (GameProgress.getNgPlus() > 1 ? "  NG+" + (GameProgress.getNgPlus() - 1) : ""),
        };
        for (String ln : lines) {
            JLabel l = new JLabel(ln, SwingConstants.CENTER);
            l.setFont(new Font("Dialog", Font.PLAIN, 18));
            l.setForeground(Color.WHITE);
            p.add(l);
        }
        if (!runAchievements.isEmpty()) {
            JLabel a = new JLabel(t("🎖 新しい実績: ", "🎖 New achievements: ") + String.join(", ", runAchievements),
                    SwingConstants.CENTER);
            a.setFont(new Font("Dialog", Font.BOLD, 16));
            a.setForeground(new Color(120, 220, 140));
            p.add(a);
        }
        JLabel next = new JLabel(t("🔁 NG+ が解放されました！ もっと強い敵に挑戦しよう", "🔁 NG+ unlocked! Take on even tougher enemies"),
                SwingConstants.CENTER);
        next.setFont(new Font("Dialog", Font.PLAIN, 15));
        next.setForeground(new Color(190, 170, 255));
        p.add(next);
        JOptionPane.showMessageDialog(this, p, t("ゲームクリア！", "Game Clear!"), JOptionPane.PLAIN_MESSAGE);
        requestFocusInWindow();
    }

    // 自動セーブ: すでにセーブしたデータ（セーブIDがある）のときだけ、ステージクリアごとに保存する。
    // 新しいゲームで一度もセーブしていないときは、勝手にスロットを使わない。
    private void autoSave() {
        if (currentSaveId <= 0 || player == null) {
            return;
        }
        final int saveId = currentSaveId;
        final int playerNo = "hero".equals(currentSelectedType) ? 1 : ("wizard".equals(currentSelectedType) ? 2 : 3);
        final int level = player.getLevel();
        final int gold = playerGold;
        final int[] items = itemBoxToNumbers();
        savePartyLevels(saveId);
        new Thread(() -> {
            try {
                java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
                int id = GameSaveManager.saveGameData(saveId, playerNo, level, now, gold);
                if (id > 0) {
                    GameSaveManager.saveItemBox(id, items, now);
                    SwingUtilities.invokeLater(() -> logTextArea.append(
                            t("💾 自動セーブしました (セーブID: ", "💾 Auto-saved (Save ID: ") + id + ")\n"));
                }
            } catch (Exception ex) {
                System.out.println("Auto-save failed: " + ex.getMessage());
            }
        }).start();
    }

    // 初めて遊ぶときだけ、ヒントを表示する（⚙ 設定 の「遊び方」でいつでも見られる）
    private void showFirstTimeTips() {
        if (GameProgress.guideSeen()) {
            return;
        }
        GameProgress.setGuideSeen();
        logTextArea.append(t(
                "\n💡 ヒント\n"
                        + "・SPACE=攻撃 / S=技 / D=防御 / H=回復 / T=チームアタック\n"
                        + "・敵の「弱点」の属性で攻撃するとダメージ1.5倍！\n"
                        + "・敵が「力を溜めている」ときは、次のターンに防御(D)！\n"
                        + "・毒☠ やけど🔥 は、ターンごとにダメージを受ける\n"
                        + "・防御すると、状態異常も防げる\n",
                "\n💡 Tips\n"
                        + "- SPACE=Attack / S=Powers / D=Defend / H=Heal / T=Team Attack\n"
                        + "- Hit the enemy's weakness for x1.5 damage!\n"
                        + "- When an enemy is gathering power, Defend (D) next turn!\n"
                        + "- Poison ☠ and Burn 🔥 deal damage every turn\n"
                        + "- Defending also blocks status effects\n"));
    }

    // ==========================================
    // 📖 ものがたり / 🗺 マップ / ⭐ ステータスポイント
    // ==========================================
    private static final String[] STAGE_JA = { "草原", "森", "砦", "サバンナ", "火山", "魔王城" };
    private static final String[] STAGE_EN = { "Grassland", "Forest", "Fortress", "Savanna", "Volcano",
            "Demon Castle" };

    private String stageName(int n) {
        int i = Math.max(1, Math.min(6, n)) - 1;
        return "en".equals(language) ? STAGE_EN[i] : STAGE_JA[i];
    }

    // ステージごとのひとこと
    private String stageIntro(int n) {
        switch (n) {
            case 1:
                return t("🌿 やさしい風がふく草原。冒険はここから始まる。スライムが現れた！\n",
                        "🌿 A gentle breeze crosses the grassland. Your adventure begins here. A Slime appears!\n");
            case 2:
                return t("🌲 暗い森に入った。ゴブリンの気配がする…\n", "🌲 You enter a dark forest. You sense a Goblin nearby...\n");
            case 3:
                return t("🏰 古い砦にたどり着いた。オークキングが待ちかまえている。力をためる攻撃に注意！\n",
                        "🏰 You reach an old fortress. The Orc King awaits. Watch out for his charged attacks!\n");
            case 4:
                return t("🌅 夕焼けのサバンナ。ライオンが静かにこちらを見ている。\n", "🌅 The sunset savanna. A Lion watches you in silence.\n");
            case 5:
                return t("🌋 熱い火山。火矢を使うゴブリンが見張っている！\n",
                        "🌋 A scorching volcano. A Goblin with fire arrows stands guard!\n");
            default:
                return t("👑 ついに魔王の城。これが最後の戦いだ！\n", "👑 At last, the Demon King's castle. This is the final battle!\n");
        }
    }

    private String storyText() {
        return t(
                "遠い昔、魔王があらわれて、平和な国をほろぼしました。\n"
                        + "ひとりの勇者が、仲間の力を集めながら、魔王の城へ旅に出ます。\n\n"
                        + "草原、森、砦、サバンナ、火山…\n"
                        + "道には、手ごわい敵が待っています。\n\n"
                        + "強くなって、魔王をたおし、国に平和をとりもどそう！",
                "Long ago, the Demon King appeared and destroyed a peaceful land.\n"
                        + "A lone hero sets out for his castle, gathering allies and strength along the way.\n\n"
                        + "Grassland, forest, fortress, savanna, volcano...\n"
                        + "Fierce enemies wait along the road.\n\n"
                        + "Grow stronger, defeat the Demon King, and bring peace back to the land!");
    }

    private void showStoryDialog() {
        JTextArea ta = new JTextArea(storyText(), 9, 36);
        ta.setEditable(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setFont(new Font("Dialog", Font.PLAIN, 16));
        ta.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), t("📖 ものがたり", "📖 Story"), JOptionPane.PLAIN_MESSAGE);
    }

    // 初めての冒険のときだけ、物語とマップを見せる（⚙ 設定 でいつでも見られる）
    private void showStoryIntro() {
        if (GameProgress.storySeen()) {
            return;
        }
        GameProgress.setStorySeen();
        showStoryDialog();
        showStageMap(1);
    }

    // ステージマップ: 6つの場所が道でつながる。クリア済み=緑 / 今ここ=金 / まだ=灰色
    private void showStageMap(int current) {
        final int cur = Math.max(1, Math.min(6, current));
        final boolean en = "en".equals(language);
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g.setPaint(new GradientPaint(0, 0, new Color(135, 190, 235), 0, h, new Color(70, 130, 80)));
                g.fillRect(0, 0, w, h);
                int[] xs = new int[6];
                int[] ys = new int[6];
                int[] wave = { 200, 130, 195, 120, 190, 105 };
                for (int i = 0; i < 6; i++) {
                    xs[i] = 70 + i * (w - 140) / 5;
                    ys[i] = wave[i];
                }
                // 道
                g.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(new Color(120, 85, 50));
                for (int i = 0; i < 5; i++) {
                    g.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
                }
                g.setStroke(new BasicStroke(1f));
                // 場所
                for (int i = 0; i < 6; i++) {
                    int n = i + 1;
                    int r = (n == 6) ? 32 : 26;
                    Color fill;
                    String mark;
                    if (n < cur) {
                        fill = new Color(60, 170, 80);
                        mark = "✔";
                    } else if (n == cur) {
                        fill = new Color(255, 200, 40);
                        mark = String.valueOf(n);
                        g.setColor(new Color(255, 230, 120, 120));
                        g.fillOval(xs[i] - r - 10, ys[i] - r - 10, (r + 10) * 2, (r + 10) * 2);
                    } else {
                        fill = new Color(130, 130, 135);
                        mark = "?";
                    }
                    if (n == 6 && n != cur && n > cur) {
                        fill = new Color(150, 60, 70);
                    }
                    g.setColor(new Color(0, 0, 0, 90));
                    g.fillOval(xs[i] - r + 3, ys[i] - r + 4, r * 2, r * 2);
                    g.setColor(fill);
                    g.fillOval(xs[i] - r, ys[i] - r, r * 2, r * 2);
                    g.setColor(new Color(40, 30, 30));
                    g.setStroke(new BasicStroke(3f));
                    g.drawOval(xs[i] - r, ys[i] - r, r * 2, r * 2);
                    g.setStroke(new BasicStroke(1f));
                    g.setFont(new Font("Dialog", Font.BOLD, n == 6 ? 28 : 24));
                    FontMetrics fm = g.getFontMetrics();
                    g.setColor(n == cur ? new Color(60, 30, 0) : Color.WHITE);
                    g.drawString(mark, xs[i] - fm.stringWidth(mark) / 2, ys[i] + fm.getAscent() / 2 - 3);
                    // 名前（まだ行っていない場所は ???）
                    String name = (n <= cur || n == 6) ? (en ? STAGE_EN[i] : STAGE_JA[i]) : "???";
                    g.setFont(new Font("Dialog", Font.BOLD, 15));
                    FontMetrics fm2 = g.getFontMetrics();
                    g.setColor(new Color(0, 0, 0, 120));
                    g.drawString(name, xs[i] - fm2.stringWidth(name) / 2 + 1, ys[i] + r + 22);
                    g.setColor(Color.WHITE);
                    g.drawString(name, xs[i] - fm2.stringWidth(name) / 2, ys[i] + r + 21);
                }
                g.setFont(new Font("Dialog", Font.BOLD, 22));
                g.setColor(Color.WHITE);
                g.drawString((en ? "STAGE " : "ステージ ") + cur + " / 6", 18, 30);
                g.dispose();
            }
        };
        p.setPreferredSize(new Dimension(760, 290));

        // マップの下に、このステージのメッセージを出す
        JLabel msg = new JLabel(stageMapMessage(cur));
        msg.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        msg.setFont(new Font("MS ゴシック", Font.PLAIN, 15));
        JPanel box = new JPanel(new BorderLayout());
        box.add(p, BorderLayout.CENTER);
        box.add(msg, BorderLayout.SOUTH);
        JOptionPane.showMessageDialog(this, box, t("🗺 ステージマップ", "🗺 Stage Map"), JOptionPane.PLAIN_MESSAGE);
        requestFocusInWindow();
    }

    // マップの下のメッセージ: 場所の説明・敵のヒント（弱点）・仲間の様子
    private String stageMapMessage(int n) {
        StringBuilder sb = new StringBuilder("<html><body style='width:700px'>");
        String intro = stageIntro(n).trim().replace("\n", "<br>");
        sb.append("<b>").append(intro).append("</b><br><br>");

        String weak = weaknessFor(n);
        if (weak.isEmpty()) {
            sb.append(t("🔎 魔王に弱点はない。仲間と力を合わせて戦おう！",
                    "🔎 The Demon King has no weakness. Fight together with your friends!"));
        } else {
            String who = weak.equals("fire") ? "wizard" : weak.equals("poison") ? "human" : t("ゆうしゃ", "Hero");
            sb.append(t("🔎 この敵の弱点は ", "🔎 This enemy is weak to ")).append(elementIcon(weak))
                    .append(t("。 ", ". ")).append(who).append(t(" の技が効きそうだ！", "'s powers should work well!"));
        }
        if (n == 3 || n >= 6) {
            sb.append("<br>").append(t("⚠ 3人まとめて攻撃する「全体攻撃」に注意！", "⚠ Beware of the area attack that hits all three!"));
        }
        sb.append("<br><br>");

        if (partyMode()) {
            sb.append(t("👥 仲間: ", "👥 Party: "));
            for (int i = 0; i < party.size(); i++) {
                Member m = party.get(i);
                sb.append(i > 0 ? " / " : "").append(nameOf(m)).append(" Lv.").append(levelOf(m.type));
            }
            if (party.size() < 3) {
                sb.append("<br>").append(party.size() == 1
                        ? t("✨ ゆうしゃが Lv.3 になると、wizard が仲間になる！", "✨ When the Hero reaches Lv.3, the Wizard joins!")
                        : t("✨ wizard が Lv.4 になると、human が仲間になる！", "✨ When the Wizard reaches Lv.4, the Human joins!"));
            }
        } else {
            sb.append(t("👤 いまのキャラクター: ", "👤 Current character: ")).append(pn()).append(" Lv.")
                    .append(player.getLevel());
        }
        return sb.append("</body></html>").toString();
    }

    // ステータスポイントで強化した分を、いまのキャラクターに反映する（HP のみ。ATK と MP は戦うときに反映）
    private void applyStatBonuses() {
        if (player == null) {
            return;
        }
        int hp = GameProgress.getStat(currentSelectedType, "hp");
        if (hp > 0) {
            player.setMaxHp(player.getMaxHp() + hp * 15);
            player.setHp(player.getMaxHp());
        }
    }

    // ステータスポイントを使う（HP +15 / ATK +4 / MP回復 +3）。各項目は最大 GameProgress.STAT_CAP まで
    private void showStatPointsDialog() {
        final String type = currentSelectedType;
        while (true) {
            int free = GameProgress.getFreePoints(type);
            int hp = GameProgress.getStat(type, "hp");
            int atk = GameProgress.getStat(type, "atk");
            int mp = GameProgress.getStat(type, "mp");
            String now = "HP +" + (hp * 15) + "  (" + hp + "/" + GameProgress.STAT_CAP + ")\n"
                    + "ATK +" + (atk * 4) + "  (" + atk + "/" + GameProgress.STAT_CAP + ")\n"
                    + t("MP回復 +", "MP regen +") + (mp * 3) + "  (" + mp + "/" + GameProgress.STAT_CAP + ")";

            if (free <= 0 || player == null) {
                if (free <= 0 && player != null) {
                    return; // 使えるポイントがなければ何も出さない（戦闘のあと）
                }
                JOptionPane.showMessageDialog(this, t("⭐ いまのステータス強化\n\n", "⭐ Current stat bonuses\n\n") + now
                        + t("\n\n残りポイント: ", "\n\nFree points: ") + free, t("⭐ ステータスポイント", "⭐ Stat Points"),
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            List<String> keys = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            if (hp < GameProgress.STAT_CAP) {
                keys.add("hp");
                labels.add("HP +15");
            }
            if (atk < GameProgress.STAT_CAP) {
                keys.add("atk");
                labels.add("ATK +4");
            }
            if (mp < GameProgress.STAT_CAP) {
                keys.add("mp");
                labels.add(t("MP回復 +3", "MP regen +3"));
            }
            if (keys.isEmpty()) {
                return;
            }
            keys.add("later");
            labels.add(t("あとで", "Later"));

            int c = JOptionPane.showOptionDialog(this,
                    (partyMode() ? "【" + pn() + "】 " : "") + t("⭐ ステータスポイントが ", "⭐ You have ") + free
                            + t(" ポイントあります。どれを強くする？\n\n", " stat point(s). What will you strengthen?\n\n") + now,
                    t("⭐ ステータスポイント", "⭐ Stat Points"),
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, labels.toArray(new String[0]),
                    labels.get(0));
            if (c < 0 || "later".equals(keys.get(c))) {
                return;
            }
            String key = keys.get(c);
            GameProgress.spendStatPoint(type, key);
            if ("hp".equals(key)) {
                player.setMaxHp(player.getMaxHp() + 15);
                player.setHp(Math.min(player.getMaxHp(), player.getHp() + 15));
            }
            updateDisplay();
        }
    }

    private void applyBossLastStand() {
        if (enemy == null || enemyCount < 6 || bossRevivedOnce || enemy.getHp() > 0) {
            return;
        }
        bossRevivedOnce = true;
        int remain = Math.max(50, enemy.getMaxHp() / 10);
        enemy.setHp(remain);
        triggerFlashEffect(new Color(180, 0, 0));
        shakeScreen(12);
        logTextArea.append(t("💢 魔王は最後の力を振り絞って立ち上がった！ (残りHP: ",
                "💢 The Demon King rises with his final strength! (HP left: ") + remain + ")\n");
    }

    // ==========================================
    // パーティー（ゆうしゃ・wizard・human）
    // ==========================================
    // true にすると、最初から3人で戦える（テスト用）
    private static final boolean ALL_FROM_START = false;
    private static final String[] TYPES = { "hero", "wizard", "human" };

    private static class Member {
        String type;
        Player p;
        JLabel sprite = new JLabel("", JLabel.CENTER);
        JLabel info = new JLabel("", JLabel.CENTER);
        int poison, burn, stun, atkDown, atkUp;
        boolean defending;
        boolean fallen; // 倒れたことをもう知らせたか
    }

    private final List<Member> party = new ArrayList<>();
    private int actor = 0; // 今、行動する人
    private boolean enemyPhase = false;
    private boolean turnLocked = false;
    private boolean guardWall = false;
    private boolean reviveUsed = false;
    private int teamGauge = 0;
    private int eWeak = 0;
    private String leaderType = "hero";
    private JButton teamButton;
    private int teamRush = 0; // チームアタックで全員が前に出ている間

    // パーティーを使うかどうか（初期値は ON）
    private boolean partyEnabled() {
        return PREFS.getBoolean("party_on", true);
    }

    private boolean partyMode() {
        return party.size() > 1;
    }

    private int levelOf(String type) {
        return type.equals("hero") ? heroLevel : type.equals("wizard") ? wizardLevel : humanLevel;
    }

    private void setLevelOf(String type, int lv) {
        if (type.equals("hero"))
            heroLevel = lv;
        else if (type.equals("wizard"))
            wizardLevel = lv;
        else
            humanLevel = lv;
    }

    private boolean canJoin(String type) {
        return ALL_FROM_START || type.equals("hero") || (type.equals("wizard") && isWizardUnlocked)
                || (type.equals("human") && isHumanUnlocked);
    }

    // ゲーム開始・ロードのときに、パーティーを作り直す
    private void buildParty() {
        for (Member m : party) {
            backgroundLabel.remove(m.sprite);
            backgroundLabel.remove(m.info);
        }
        party.clear();
        teamGauge = 0;
        leaderType = currentSelectedType;
        playerImageLabel.setVisible(true);
        if (!partyEnabled())
            return;

        // セーブごとの3人のレベル（このパソコンに保存したもの）
        if (currentSaveId > 0) {
            String[] lv = PREFS.get("party_" + currentSaveId, "").split(",");
            if (lv.length == 3) {
                for (int i = 0; i < 3; i++) {
                    if (!TYPES[i].equals(leaderType)) // 選んだキャラはDBのレベル
                        setLevelOf(TYPES[i], Math.max(levelOf(TYPES[i]), Integer.parseInt(lv[i])));
                }
            }
        }
        isWizardUnlocked = isWizardUnlocked || heroLevel >= 3;
        isHumanUnlocked = isHumanUnlocked || wizardLevel >= 4;
        joinNewMembers();
    }

    // 開放されたキャラクターをパーティーに入れる
    private void joinNewMembers() {
        if (!partyEnabled())
            return;
        Player leader = player;
        for (int i = 0; i < TYPES.length; i++) {
            String type = TYPES[i];
            boolean already = false;
            for (Member m : party)
                already = already || m.type.equals(type);
            if (already || !canJoin(type))
                continue;

            Member m = new Member();
            m.type = type;
            if (type.equals(leaderType)) {
                m.p = leader;
            } else {
                currentSelectedType = type;
                createLoadedPlayer();
                m.p = player;
                if (!party.isEmpty())
                    logTextArea.append("🤝 " + pn() + t(" が仲間になった！\n", " joined the party!\n"));
            }
            m.p.setMp(Math.max(m.p.getMp(), 30));
            m.sprite.setIcon(new ImageIcon(
                    new ImageIcon(m.p.getImagePath()).getImage().getScaledInstance(230, 230, Image.SCALE_SMOOTH)));
            m.info.setOpaque(true);
            m.info.setBackground(Color.BLACK);
            m.info.setFont(new Font("MS ゴシック", Font.BOLD, 13));
            backgroundLabel.add(m.sprite);
            backgroundLabel.add(m.info);

            int at = 0; // ゆうしゃ → wizard → human の順
            while (at < party.size() && java.util.Arrays.asList(TYPES).indexOf(party.get(at).type) < i)
                at++;
            party.add(at, m);
        }
        player = leader;
        currentSelectedType = leaderType;
        playerImageLabel.setVisible(!partyMode());
        for (Member m : party) {
            m.sprite.setVisible(partyMode());
            m.info.setVisible(partyMode());
        }
        if (party.size() == 3) {
            String a = unlockAch("full_party");
            if (!a.isEmpty())
                logTextArea.append(a);
        }
    }

    // 今の人の状態をしまう
    private void storeActor() {
        Member m = party.get(actor);
        m.poison = pPoison;
        m.burn = pBurn;
        m.stun = pStun;
        m.atkDown = pAtkDown;
        m.atkUp = pAtkUp;
        m.defending = isPlayerDefending;
    }

    // i番目の人を「今の人」にする
    private void useActor(int i) {
        actor = i;
        Member m = party.get(i);
        player = m.p;
        currentSelectedType = m.type;
        pPoison = m.poison;
        pBurn = m.burn;
        pStun = m.stun;
        pAtkDown = m.atkDown;
        pAtkUp = m.atkUp;
        isPlayerDefending = m.defending;
    }

    private int nextAlive(int from) {
        for (int i = from; i < party.size(); i++) {
            if (party.get(i).p.isAlive())
                return i;
        }
        return -1;
    }

    private List<Integer> aliveList() {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < party.size(); i++) {
            if (party.get(i).p.isAlive())
                list.add(i);
        }
        return list;
    }

    // 戦いの最初
    private void startPartyBattle() {
        enemyPhase = false;
        turnLocked = false;
        guardWall = false;
        reviveUsed = false;
        eWeak = 0;
        actor = 0;
        if (!partyMode())
            return;
        for (Member m : party) {
            m.poison = m.burn = m.stun = m.atkDown = m.atkUp = 0;
            m.defending = false;
            m.fallen = false;
        }
        useActor(Math.max(0, nextAlive(0)));
    }

    // 1人の行動が終わった
    private void nextPartyTurn() {
        if (isGameOverState || !enemy.isAlive())
            return;
        storeActor();
        teamGauge = Math.min(100, teamGauge + 10);
        int next = nextAlive(actor + 1);
        if (next >= 0) {
            useActor(next);
            turnLocked = false;
            updateDisplay();
            return;
        }
        // 全員が行動したら、敵の番
        turnLocked = true;
        Timer tm = new Timer(500, ev -> {
            if (isGameOverState || !enemy.isAlive())
                return;
            List<Integer> alive = aliveList();
            useActor(alive.get((int) (Math.random() * alive.size())));
            enemyPhase = true;
            executeEnemyTurn();
        });
        tm.setRepeats(false);
        tm.start();
    }

    // 敵の番が終わった
    private void endPartyRound() {
        storeActor();
        for (int i = 0; i < party.size(); i++) {
            if (!party.get(i).p.isAlive())
                continue;
            useActor(i);
            tickPlayerStatus();
            if (pAtkUp > 0)
                pAtkUp--;
            if (pAtkDown > 0)
                pAtkDown--;
            isPlayerDefending = false;
            storeActor();
        }
        for (Member m : party) {
            if (!m.p.isAlive()) {
                m.p.setHp(0);
                m.poison = m.burn = m.stun = 0;
            }
        }
        if (eWeak > 0)
            eWeak--;
        announceFallen();
        guardWall = false;
        enemyPhase = false;
        turnLocked = false;

        int first = nextAlive(0);
        if (first < 0) {
            updateDisplay();
            showGameClearOrEndScreen(false, t("💀 GAME OVER... パーティーは全滅した。",
                    "💀 GAME OVER... The whole party has fallen."));
            return;
        }
        useActor(first);
        updateDisplay();
    }

    // ボスの全体攻撃
    private void areaAttack() {
        logTextArea.append("🌪 " + enemy.getName() + t(" の全体攻撃！\n", " attacks everyone!\n"));
        shakeScreen(12);
        storeActor();
        for (Member m : party) {
            if (!m.p.isAlive())
                continue;
            int dmg = (int) (enemy.getAtk() * 0.6 * (1.0 - Math.min(0.40, armorCount * 0.08)));
            if (m.defending || guardWall)
                dmg /= 2;
            m.p.setHp(Math.max(0, m.p.getHp() - dmg));
            damageTakenThisStage += dmg;
            logTextArea.append("  " + nameOf(m) + " -" + dmg + "\n");
        }
        teamGauge = Math.min(100, teamGauge + 15);
    }

    private String nameOf(Member m) {
        if (m.type.equals("hero"))
            return t("ゆうしゃ", "Hero");
        return m.type.equals("wizard") ? "Wizard" : "Human";
    }

    // 行動するときの一言
    private void say(String ja1, String en1, String ja2, String en2) {
        boolean first = Math.random() < 0.5;
        logTextArea.append("🗣 " + pn() + t("「", ": \"") + (first ? t(ja1, en1) : t(ja2, en2)) + t("」\n", "\"\n"));
    }

    private int powerDamage(double mult) {
        double d = player.getAtk() * (0.9 + Math.random() * 0.2) * mult;
        d += attackBuffCount * 15 + GameProgress.getStat(currentSelectedType, "atk") * 4;
        if (pAtkUp > 0)
            d *= 1.3;
        if (pAtkDown > 0)
            d *= 0.7;
        if (eWeak > 0)
            d *= 1.3;
        d *= weakMul();
        return (int) d;
    }

    private void hitEnemy(int dmg) {
        enemy.setHp(Math.max(0, enemy.getHp() - dmg));
        shakeFrame = 12;
        playSE("pouch.wav");
        showDamageText(enemyDamageLabel, "-" + dmg);
        applyBossLastStand();
    }

    // 技を使ったあと
    private void finishPower() {
        updateDisplay();
        if (!enemy.isAlive()) {
            onEnemyDefeated();
            return;
        }
        Timer tm = new Timer(600, ev -> executeEnemyTurn());
        tm.setRepeats(false);
        tm.start();
    }

    // スキル(S): 技を選ぶ。2つ目は Lv.3、3つ目は Lv.5 から
    private void choosePower() {
        String type = currentSelectedType;
        String[] names;
        int[] cost;
        if (type.equals("hero")) {
            names = new String[] { t("サンダー斬り", "Thunder Slash"), t("ガードウォール", "Guard Wall"),
                    t("勇気の叫び", "Brave Cry") };
            cost = new int[] { 40, 30, 35 };
        } else if (type.equals("wizard")) {
            names = new String[] { t("ファイア", "Fire"), t("いやしの光", "Heal Light"), t("よみがえり", "Revive") };
            cost = new int[] { 40, 35, 70 };
        } else {
            names = new String[] { t("毒の一撃", "Poison Strike"), t("二連撃", "Double Attack"),
                    t("弱点ねらい", "Weak Point") };
            cost = new int[] { 30, 40, 25 };
        }
        int count = player.getLevel() >= 5 ? 3 : player.getLevel() >= 3 ? 2 : 1;
        String[] options = new String[count];
        for (int i = 0; i < count; i++)
            options[i] = names[i] + " (MP " + cost[i] + ")";

        int c = JOptionPane.showOptionDialog(this, pn() + t(" の技（MP: ", "'s powers (MP: ") + player.getMp() + ")",
                t("技を選ぶ", "Choose a power"), JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options,
                options[0]);
        requestFocusInWindow();
        if (c >= 0)
            usePower(c, cost[c]);
    }

    private void usePower(int c, int cost) {
        if (player.getMp() < cost) {
            logTextArea.append(t("⚠ MPが足りません！\n", "⚠ Not enough MP!\n"));
            return;
        }
        String type = currentSelectedType;
        Member target = null;
        if (type.equals("wizard") && c == 1) {
            for (Member m : party) {
                if (m.p.isAlive()
                        && (target == null || (double) m.p.getHp() / m.p.getMaxHp() < (double) target.p.getHp()
                                / target.p.getMaxHp()))
                    target = m;
            }
        }
        if (type.equals("wizard") && c == 2) {
            for (Member m : party) {
                if (!m.p.isAlive())
                    target = m;
            }
            if (target == null || reviveUsed) {
                logTextArea.append(t("⚠ 今は使えません！(倒れた仲間がいない / 使用済み)\n",
                        "⚠ Cannot use now! (nobody has fallen / already used)\n"));
                return;
            }
        }
        player.setMp(player.getMp() - cost);
        turnLocked = true;

        if (c == 0) { // 1つ目の技は、今までのスキル（気絶・やけど・毒）
            say("くらえ！", "Take this!", "いくぞ！", "Here I go!");
            animateAttackAndExecute(true);
            return;
        }
        if (type.equals("hero") && c == 1) {
            say("みんなを守る！", "I'll protect everyone!", "うしろにいて！", "Stay behind me!");
            guardWall = true;
            partyEffect("shield");
        } else if (type.equals("hero")) {
            say("あきらめるな！", "Don't give up!", "力を合わせよう！", "Together!");
            pAtkUp = 3;
            for (int i = 0; i < party.size(); i++) {
                if (i != actor)
                    party.get(i).atkUp = 3;
            }
            partyEffect("buff");
        } else if (type.equals("wizard") && c == 1) {
            say("今、治すね！", "I'll heal you!", "光よ！", "Light!");
            int heal = target.p.getMaxHp() * 2 / 5;
            target.p.setHp(Math.min(target.p.getMaxHp(), target.p.getHp() + heal));
            logTextArea.append("💚 " + nameOf(target) + " +" + heal + " HP\n");
            playEffect("heal", partyX(party.indexOf(target)), 355);
        } else if (type.equals("wizard")) {
            say("立ち上がって！", "Get up!", "まだ終わりじゃない！", "It's not over!");
            reviveUsed = true;
            target.p.setHp(target.p.getMaxHp() * 2 / 5);
            logTextArea.append("✨ " + nameOf(target) + t(" がよみがえった！\n", " is back!\n"));
            playEffect("buff", partyX(party.indexOf(target)), 355);
        } else if (c == 1) {
            say("もう一回！", "One more!", "速いぞ！", "Too slow!");
            for (int h = 0; h < 2; h++) {
                boolean crit = Math.random() < 0.35;
                int dmg = powerDamage(crit ? 2.4 : 1.2);
                playEffect("slash", 900 + h * 100, 380);
                hitEnemy(dmg);
                logTextArea.append((crit ? "💥 " : "⚔ ") + enemy.getName() + " -" + dmg + "\n");
            }
            if (weakMul() > 1)
                logTextArea.append(weakMsg());
        } else {
            say("そこが弱点だ！", "There's your weak spot!", "見えた！", "I see it!");
            eWeak = 3;
            playEffect("mark", 950, 380);
            logTextArea.append("🎯 " + enemy.getName()
                    + t(" の防御が下がった！(3ターン)\n", "'s defense dropped! (3 turns)\n"));
        }
        finishPower();
    }

    // チームアタック(T): ゲージ100で使える
    private void teamAttack() {
        if (isGameOverState || isAttacking || turnLocked || !partyMode() || teamGauge < 100)
            return;
        if (skipIfStunned())
            return;
        List<Integer> alive = aliveList();
        if (alive.size() < 2) {
            logTextArea.append(t("⚠ 仲間がいないと使えません！\n", "⚠ You need a partner!\n"));
            return;
        }
        turnLocked = true;
        teamGauge = 0;
        int sum = 0;
        for (int i : alive)
            sum += party.get(i).p.getAtk();
        int dmg = (int) ((sum * 1.5 + attackBuffCount * 15) * (eWeak > 0 ? 1.3 : 1.0));
        say("みんな、今だ！", "Everyone, now!", "合わせるぞ！", "All together!");
        logTextArea.append("🌟 TEAM ATTACK! " + enemy.getName() + " -" + dmg + "\n");
        triggerFlashEffect(Color.WHITE);
        shakeScreen(14);
        teamRush = 1; // 全員が前に出る
        Timer back = new Timer(1100, ev -> teamRush = 0);
        back.setRepeats(false);
        back.start();
        playEffect("team", 950, 380);
        hitEnemy(dmg);
        finishPower();
    }

    // パーティーの絵と HP を描く
    private void drawParty() {
        if (!partyMode())
            return;
        for (int i = 0; i < party.size(); i++) {
            Member m = party.get(i);
            boolean now = i == actor && !isGameOverState;
            int x = 10 + i * 205;
            int dx = now ? playerX - 80 : 0; // 攻撃で前に出る
            if (teamRush > 0 && m.p.isAlive()) { // チームアタック: 全員で敵のほうへ
                x = 450 + i * 70;
                dx = 0;
            }
            int shake = now && playerShake > 0 ? (playerShake % 2 == 0 ? 10 : -10) : 0;
            m.sprite.setBounds(x + dx + shake, (now || teamRush > 0) ? 200 : 240, 230, 230);
            m.sprite.setEnabled(m.p.isAlive()); // 倒れた人は灰色
            m.info.setBounds(x + 15, 475, 195, 40);
        }
    }

    private void updatePartyInfo() {
        if (teamButton != null) {
            teamButton.setText(t("🌟 チーム ", "🌟 Team ") + teamGauge + "%");
            teamButton.setEnabled(partyMode() && teamGauge >= 100);
        }
        skillButton.setText(partyMode() ? t("✨ 技を選ぶ", "✨ Powers") : t("✨ スキル (MP 40)", "✨ Skill (MP 40)"));
        if (!partyMode())
            return;
        for (int i = 0; i < party.size(); i++) {
            Member m = party.get(i);
            m.info.setForeground(i == actor ? Color.YELLOW : Color.WHITE);
            m.info.setText("<html><center>" + (!m.p.isAlive() ? "💀 " : i == actor ? "▶ " : "") + nameOf(m) + " Lv."
                    + m.p.getLevel()
                    + "<br>HP " + Math.max(0, m.p.getHp()) + "/" + m.p.getMaxHp() + "　MP " + m.p.getMp()
                    + "</center></html>");
        }
    }

    // 勝ったとき、ほかの仲間もレベルアップ
    private void levelUpOthers() {
        for (Member m : party) {
            if (m.p == player)
                continue;
            m.p.levelUp();
            setLevelOf(m.type, m.p.getLevel());
            GameProgress.grantStatPoints(m.type, 2);
        }
    }

    // セーブするのは、最初に選んだキャラクター
    private void backToLeader() {
        if (!partyMode())
            return;
        storeActor();
        for (int i = 0; i < party.size(); i++) {
            if (party.get(i).type.equals(leaderType))
                useActor(i);
        }
    }

    private void savePartyLevels(int saveId) {
        PREFS.put("party_" + saveId, heroLevel + "," + wizardLevel + "," + humanLevel);
    }

    // ==========================================
    // 敵の弱点 / 技のエフェクト / 倒れた仲間
    // ==========================================
    // キャラの属性: ゆうしゃ=雷 / wizard=火 / human=毒
    private String elementOf(String type) {
        return type.equals("hero") ? "thunder" : type.equals("wizard") ? "fire" : "poison";
    }

    // 敵ごとの弱点（魔王だけ弱点なし）
    private String weaknessOf() {
        return weaknessFor(enemyCount);
    }

    private String weaknessFor(int stage) {
        switch (stage) {
            case 1:
                return "fire"; // スライム
            case 2:
                return "poison"; // ゴブリン
            case 3:
                return "thunder"; // オークキング
            case 4:
                return "fire"; // ライオン
            case 5:
                return "poison"; // ゴブリン(火矢)
            default:
                return "";
        }
    }

    private String elementIcon(String e) {
        return e.equals("fire") ? "🔥" : e.equals("thunder") ? "⚡" : e.equals("poison") ? "☠" : "";
    }

    // 弱点をついたら 1.5倍
    private double weakMul() {
        return elementOf(currentSelectedType).equals(weaknessOf()) ? 1.5 : 1.0;
    }

    private String weakMsg() {
        return "🎯 WEAK! " + elementIcon(weaknessOf()) + t(" 弱点をついた！ ダメージ1.5倍！\n", " Weakness hit! x1.5 damage!\n");
    }

    // 仲間 i の絵の真ん中
    private int partyX(int i) {
        return teamRush > 0 ? 450 + i * 70 + 115 : 10 + i * 205 + 115;
    }

    private void partyEffect(String kind) {
        for (int i = 0; i < party.size(); i++) {
            if (party.get(i).p.isAlive())
                playEffect(kind, partyX(i), 355);
        }
    }

    // 技のエフェクト（絵を使わず、プログラムで描く）
    // kind: fire / thunder / poison / heal / buff / shield / slash / mark / team
    private void playEffect(final String kind, final int cx, final int cy) {
        final int total = 26;
        final int[] frame = { 0 };
        final double[][] pr = new double[16][3];
        for (double[] a : pr) {
            a[0] = Math.random();
            a[1] = Math.random();
            a[2] = Math.random();
        }
        JPanel overlay = new JPanel() {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                double t = frame[0] / (double) total;
                int fade = (int) (255 * Math.max(0, 1 - t));
                if (kind.equals("fire")) { // 火の粉が上にのぼる
                    for (double[] a : pr) {
                        int x = cx + (int) ((a[0] - 0.5) * 220);
                        int y = cy + 140 - (int) (t * 300 * (0.5 + a[1]));
                        int r = (int) (46 * (1 - t) + 10);
                        g.setColor(new Color(255, 90, 0, Math.min(255, fade)));
                        g.fillOval(x - r, y - r, r * 2, r * 2);
                        g.setColor(new Color(255, 220, 60, Math.min(255, fade)));
                        g.fillOval(x - r / 2, y - r / 2, r, r);
                    }
                } else if (kind.equals("thunder")) { // いなずま
                    if (frame[0] % 4 != 3) {
                        for (int k = 0; k < 3; k++) {
                            int x = cx + (int) ((pr[k][0] - 0.5) * 240);
                            int y = 0;
                            while (y < cy + 120) {
                                int nx = x + (int) ((Math.random() - 0.5) * 70);
                                int ny = y + 40 + (int) (Math.random() * 30);
                                g.setStroke(new BasicStroke(9f));
                                g.setColor(new Color(255, 230, 0, 200));
                                g.drawLine(x, y, nx, ny);
                                g.setStroke(new BasicStroke(3f));
                                g.setColor(Color.WHITE);
                                g.drawLine(x, y, nx, ny);
                                x = nx;
                                y = ny;
                            }
                        }
                    }
                } else if (kind.equals("poison")) { // 毒のあわ
                    for (double[] a : pr) {
                        int x = cx + (int) ((a[0] - 0.5) * 200);
                        int y = cy + 130 - (int) (t * 240 * (0.4 + a[1]));
                        int r = 12 + (int) (a[2] * 26);
                        g.setColor(new Color(150, 40, 200, Math.min(200, fade)));
                        g.fillOval(x - r, y - r, r * 2, r * 2);
                        g.setColor(new Color(220, 150, 255, Math.min(255, fade)));
                        g.drawOval(x - r, y - r, r * 2, r * 2);
                    }
                } else if (kind.equals("heal") || kind.equals("buff")) { // きらきらと十字
                    Color c = kind.equals("heal") ? new Color(60, 230, 90) : new Color(255, 200, 40);
                    g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.min(255, fade)));
                    g.setStroke(new BasicStroke(5f));
                    for (double[] a : pr) {
                        int x = cx + (int) ((a[0] - 0.5) * 170);
                        int y = cy + 90 - (int) (t * 200 * (0.4 + a[1]));
                        int r = 6 + (int) (a[2] * 10);
                        g.drawLine(x - r, y, x + r, y);
                        g.drawLine(x, y - r, x, y + r);
                    }
                } else if (kind.equals("shield")) { // 青い輪
                    int r = (int) (60 + t * 70);
                    g.setStroke(new BasicStroke(10f));
                    g.setColor(new Color(60, 140, 255, Math.min(255, fade)));
                    g.drawOval(cx - r, cy - r, r * 2, r * 2);
                } else if (kind.equals("slash")) { // 斜めの白い線
                    int len = (int) (Math.min(1.0, t * 3) * 260);
                    g.setStroke(new BasicStroke(10f));
                    g.setColor(new Color(255, 255, 255, Math.min(255, fade + 60)));
                    g.drawLine(cx - 130, cy - 130, cx - 130 + len, cy - 130 + len);
                } else if (kind.equals("mark")) { // 赤いねらい
                    int r = (int) (150 * (1 - t) + 20);
                    g.setStroke(new BasicStroke(6f));
                    g.setColor(new Color(255, 40, 40, Math.min(255, fade + 80)));
                    g.drawOval(cx - r, cy - r, r * 2, r * 2);
                    g.drawLine(cx - r - 20, cy, cx + r + 20, cy);
                    g.drawLine(cx, cy - r - 20, cx, cy + r + 20);
                } else { // team: 白い光の柱
                    int w = (int) (260 * (1 - t) + 20);
                    g.setColor(new Color(255, 255, 255, Math.min(220, fade + 30)));
                    g.fillRect(cx - w / 2, 0, w, getHeight());
                    g.setStroke(new BasicStroke(5f));
                    for (int k = 0; k < 16; k++) {
                        double ang = k * Math.PI / 8;
                        int r1 = (int) (40 + t * 260);
                        g.setColor(new Color(255, 230, 120, Math.min(255, fade)));
                        g.drawLine(cx + (int) (Math.cos(ang) * r1), cy + (int) (Math.sin(ang) * r1),
                                cx + (int) (Math.cos(ang) * (r1 + 60)), cy + (int) (Math.sin(ang) * (r1 + 60)));
                    }
                }
                g.dispose();
            }
        };
        overlay.setOpaque(false);
        overlay.setBounds(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT - 250);
        backgroundLabel.add(overlay, 0);
        Timer tm = new Timer(30, null);
        tm.addActionListener(e -> {
            frame[0]++;
            overlay.repaint();
            if (frame[0] >= total) {
                ((Timer) e.getSource()).stop();
                backgroundLabel.remove(overlay);
                backgroundLabel.repaint();
            }
        });
        tm.start();
    }

    // 倒れた仲間のお知らせ（敵のセリフ＋仲間の反応）
    private void announceFallen() {
        for (Member m : party) {
            if (m.p.isAlive()) {
                m.fallen = false; // よみがえった
                continue;
            }
            if (m.fallen)
                continue;
            m.fallen = true;
            triggerFlashEffect(new Color(150, 0, 0));
            shakeScreen(10);
            logTextArea.append("\n💀 " + nameOf(m) + t(" は倒れた…！\n", " has fallen...!\n"));
            boolean boss = enemyCount >= 6;
            logTextArea.append("😈 " + enemy.getName() + t("「", ": \"")
                    + (boss ? t("ひとり消えたな。次はだれだ？", "One is gone. Who's next?") : t("ひとり倒したぞ！", "One down!"))
                    + t("」\n", "\"\n"));
            for (Member o : party) {
                if (o.p.isAlive()) {
                    logTextArea.append("🗣 " + nameOf(o) + t("「", ": \"") + nameOf(m)
                            + t("！ しっかりして！ 必ず助ける！", "! Hang on! We'll save you!") + t("」\n", "\"\n"));
                    break;
                }
            }
            for (Member o : party) {
                if (o.type.equals("wizard") && o.p.isAlive() && !reviveUsed && o.p.getLevel() >= 5) {
                    logTextArea.append(t("💡 wizard の「よみがえり」で助けられる！\n", "💡 Wizard's Revive can bring them back!\n"));
                }
            }
        }
    }

    private void addItemToBox(Item item) {
        for (int i = 0; i < itemBox.length; i++) {
            if (itemBox[i] == null) { // 空（あ）きスロットを発見（はっけん）！
                itemBox[i] = item; // アイテムをセット
                logTextArea.append(t("アイテムボックスのスロット ", "Item box slot ") + (i + 1) + t(" に ", ": ") + item.getName()
                        + t(" を追加しました。\n", " added.\n"));
                boolean full = true;
                for (Item it : itemBox) {
                    if (it == null) {
                        full = false;
                        break;
                    }
                }
                if (full) {
                    String a = unlockAch("full_box");
                    if (!a.isEmpty()) {
                        logTextArea.append(a);
                    }
                }
                return; // 1つ入れたら終了（しゅうりょう）
            }
        }
        // ここまで来たら全スロットが埋まっている
        logTextArea.append(t("アイテムボックスがいっぱいです！ ", "The item box is full! ") + item.getName()
                + t(" は拾えませんでした。\n", " could not be picked up.\n"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BattleGame game = new BattleGame();
            game.setVisible(true);
        });
    }

    private void updateGameScreenUI() {
        if (this.loadedLvlTemp > 0 && this.player != null) {
            this.player.setLevel(this.loadedLvlTemp);
            int calcHp = 100 + (this.loadedLvlTemp - 1) * 20;
            this.player.setMaxHp(calcHp);
            this.player.setHp(calcHp);
        }
        if (this.loadedGoldTemp >= 0) {
            this.playerGold = this.loadedGoldTemp;
        }
        if (statusLabel != null && this.player != null) {
            statusLabel.setText("Player Level: " + this.player.getLevel() + " (" + currentSelectedType + ")");
        }
        if (goldDisplayLabel != null) {
            goldDisplayLabel.setText("Gold: " + this.playerGold + "G");
        }
        if (playerHpBar != null && this.player != null) {
            playerHpBar.setMaximum(this.player.getMaxHp());
            playerHpBar.setValue(this.player.getHp());
            playerHpBar.setString(this.player.getHp() + " / " + this.player.getMaxHp());
        }
    }

}