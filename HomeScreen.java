import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javax.swing.*;

public class HomeScreen extends JFrame {

    public static int bankGold = 0;
    public static List<Item> purchasedBombs = new ArrayList<>();
    private static final String BANK_FILE = "bank_data.txt";

    private Player selectedPlayer;
    private JLabel goldDisplayLabel;
    private JLabel heroBadge;

    private JPanel mainMenuPanel;
    private JPanel gameModePanel;
    private JPanel settingsPanel;

    static {
        loadBankData();
    }

    public HomeScreen() {
        this(new Player("BHOLA", 150, 20, 20, 10, 30, "BHOLA.png"));
    }

    public HomeScreen(Player player) {
        // लबी म्युजिक बजिरहन र गेमबाट फर्किँदा फेरि बज्न यहाँ राखिएको
        BGMPlayer.playLobbyMusic("characterselectbgm.wav");

        this.selectedPlayer = (player != null)
            ? player
            : new Player("BHOLA", 150, 20, 20, 10, 30, "BHOLA.png");

        setTitle("RPG GAME - MAIN MENU");
        setSize(1420, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon icon = new ImageIcon("Homescreen.png");
        Image img = icon.getImage();
        Image resizedImg = img.getScaledInstance(1420, 750, Image.SCALE_SMOOTH);

        JLabel background = new JLabel(new ImageIcon(resizedImg));
        background.setLayout(null);
        setContentPane(background);

        // दायाँपट्टिको माथि कुना (Top-Right) मा पूरा देखिने गरी मिलाइएको पोजिसन
        goldDisplayLabel = new JLabel("GOLD: " + bankGold + " G", SwingConstants.CENTER);
        goldDisplayLabel.setFont(new Font("Arial", Font.BOLD, 20));
        goldDisplayLabel.setForeground(new Color(255, 215, 0));
        goldDisplayLabel.setOpaque(true);
        goldDisplayLabel.setBackground(new Color(20, 20, 20, 225));
        goldDisplayLabel.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 2));
        goldDisplayLabel.setBounds(900, 25, 320, 42);
        background.add(goldDisplayLabel);

        heroBadge = new JLabel(
            "HERO: " + selectedPlayer.getName().toUpperCase() + "  |  BOMBS: " + purchasedBombs.size(),
            SwingConstants.CENTER
        );
        heroBadge.setFont(new Font("Arial", Font.BOLD, 16));
        heroBadge.setForeground(Color.CYAN);
        heroBadge.setOpaque(true);
        heroBadge.setBackground(new Color(20, 20, 20, 215));
        heroBadge.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
        heroBadge.setBounds(900, 74, 320, 36);
        background.add(heroBadge);

        // ==========================================
        // १. MAIN MENU PANEL (सुरुमा देखिने २ बटन मात्र)
        // ==========================================
        mainMenuPanel = new JPanel(null);
        mainMenuPanel.setOpaque(false);
        mainMenuPanel.setBounds(510, 410, 400, 200);

        JButton gameModeBtn = createStyledButton("🎮 GAME MODE", 0, 10);
        JButton settingsBtn = createStyledButton("⚙ SETTINGS", 0, 85);

        mainMenuPanel.add(gameModeBtn);
        mainMenuPanel.add(settingsBtn);
        background.add(mainMenuPanel);

        // ==========================================
        // २. GAME MODE PANEL (Stage Mode र Infinity War मात्र)
        // ==========================================
        gameModePanel = new JPanel(null);
        gameModePanel.setOpaque(false);
        gameModePanel.setBounds(510, 385, 400, 250);
        gameModePanel.setVisible(false);

        JButton stageModeBtn = createStyledButton("⚔ STAGE MODE (STORY)", 0, 5);
        JButton infinityWarBtn = createStyledButton("♾ INFINITY WAR (500 HP)", 0, 72);
        JButton backFromModeBtn = createBackButton("⬅ BACK", 0, 145);

        gameModePanel.add(stageModeBtn);
        gameModePanel.add(infinityWarBtn);
        gameModePanel.add(backFromModeBtn);
        background.add(gameModePanel);

        // ==========================================
        // ३. SETTINGS PANEL (Shop, Load, Change Hero, Exit)
        // ==========================================
        settingsPanel = new JPanel(null);
        settingsPanel.setOpaque(false);
        settingsPanel.setBounds(510, 360, 400, 330);
        settingsPanel.setVisible(false);

        JButton bombShopBtn = createStyledButton("💣 BOMB SHOP ", 0, 0);
        JButton loadGameBtn = createStyledButton("📂 LOAD GAME", 0, 62);
        JButton changeHeroBtn = createStyledButton("🔄 CHANGE CHARACTER", 0, 124);
        JButton exitBtn = createStyledButton("❌ EXIT", 0, 186);
        JButton backFromSettingsBtn = createBackButton("⬅ BACK", 0, 252);

        settingsPanel.add(bombShopBtn);
        settingsPanel.add(loadGameBtn);
        settingsPanel.add(changeHeroBtn);
        settingsPanel.add(exitBtn);
        settingsPanel.add(backFromSettingsBtn);
        background.add(settingsPanel);

        // ==========================================
        // मेनु नेभिगेसन एक्सनहरू
        // ==========================================
        gameModeBtn.addActionListener(e -> {
            mainMenuPanel.setVisible(false);
            settingsPanel.setVisible(false);
            gameModePanel.setVisible(true);
        });

        settingsBtn.addActionListener(e -> {
            mainMenuPanel.setVisible(false);
            gameModePanel.setVisible(false);
            settingsPanel.setVisible(true);
        });

        backFromModeBtn.addActionListener(e -> {
            gameModePanel.setVisible(false);
            mainMenuPanel.setVisible(true);
        });

        backFromSettingsBtn.addActionListener(e -> {
            settingsPanel.setVisible(false);
            mainMenuPanel.setVisible(true);
        });

        // GAME MODE भित्रका एक्सनहरू (लबी म्युजिक रोकेर BattleGame खोल्ने)
        stageModeBtn.addActionListener(e -> {
            BGMPlayer.stopMusic();
            showGameRules();
            BattleGame game = new BattleGame(selectedPlayer, false);
            game.setVisible(true);
            dispose();
        });

        infinityWarBtn.addActionListener(e -> {
            BGMPlayer.stopMusic();
            showGameRules();
            BattleGame game = new BattleGame(selectedPlayer, true);
            game.setVisible(true);
            dispose();
        });

        // SETTINGS भित्रका एक्सनहरू
        bombShopBtn.addActionListener(e -> openLobbyBombShop());

        loadGameBtn.addActionListener(e -> openLoadGameDialog());

        changeHeroBtn.addActionListener(e -> {
            new CharacterSelect().setVisible(true);
            dispose();
        });

        exitBtn.addActionListener(e -> {
            saveBankData();
            System.exit(0);
        });
    }

    private JButton createStyledButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 400, 52);
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.setForeground(new Color(255, 215, 0));
        button.setBackground(new Color(25, 25, 25));
        button.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 1));
        button.setFocusPainted(false);
        return button;
    }

    private JButton createBackButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 400, 48);
        button.setFont(new Font("SansSerif", Font.BOLD, 19));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(140, 35, 35));
        button.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1));
        button.setFocusPainted(false);
        return button;
    }

    public static void saveBankData() {
        try (PrintWriter out = new PrintWriter(new FileWriter(BANK_FILE))) {
            out.println(bankGold);
            for (Item item : purchasedBombs) {
                if (item.getName().contains("125")) {
                    out.println("ULTRA");
                } else {
                    out.println("MEGA");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void loadBankData() {
        File file = new File(BANK_FILE);
        if (!file.exists()) return;

        try (Scanner sc = new Scanner(file)) {
            if (sc.hasNextLine()) {
                bankGold = Integer.parseInt(sc.nextLine().trim());
            }
            purchasedBombs.clear();
            while (sc.hasNextLine()) {
                String type = sc.nextLine().trim();
                if ("ULTRA".equals(type)) {
                    purchasedBombs.add(new SuperBomb("Ultra Bomb [125 DMG]", 125));
                } else if ("MEGA".equals(type)) {
                    purchasedBombs.add(new SuperBomb("Mega Bomb [100 DMG]", 100));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openLobbyBombShop() {
        String[] bombOptions = {
            "💣 Mega Bomb (100 DMG) - 250 G",
            "💥 Ultra Bomb (125 DMG) - 300 G",
            "Close / बन्द गर्नुहोस्"
        };

        int choice = JOptionPane.showOptionDialog(
            this,
            "💣 SPECIAL BOMB SHOP (Lobby Only!)\n"
            + "Your Total Gold: " + bankGold + " G\n"
            + "Ready Bombs in Bag: " + purchasedBombs.size() + " / 6\n\n"
            + "नोट: यी बमहरू लडाइँमा पसेपछि पसलमा किन्न मिल्दैन!",
            "LOBBY BOMB SHOP",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            bombOptions,
            bombOptions[0]
        );

        if (choice == 0 || choice == 1) {
            if (purchasedBombs.size() >= 6) {
                JOptionPane.showMessageDialog(this, "बम झोला भरियो! (अधिकतम ६ वटा मात्र बोक्न मिल्छ)");
                return;
            }
            if (bankGold < 300) {
                JOptionPane.showMessageDialog(
                    this,
                    "गोल्ड पुगेन! कम्तीमा 300 Gold चाहिन्छ।\n(गेम खेलेर गोल्ड कमाउनुहोस्!)"
                );
                return;
            }

            bankGold -= 300;
            if (choice == 0) {
                purchasedBombs.add(new SuperBomb("Mega Bomb [100 DMG]", 100));
                JOptionPane.showMessageDialog(this, "✅ Mega Bomb (100 Damage) किनियो!");
            } else {
                purchasedBombs.add(new SuperBomb("Ultra Bomb [125 DMG]", 125));
                JOptionPane.showMessageDialog(this, "✅ Ultra Bomb (125 Damage) किनियो!");
            }

            saveBankData();
            goldDisplayLabel.setText("💰 TOTAL GOLD: " + bankGold + " G");
            heroBadge.setText("HERO: " + selectedPlayer.getName().toUpperCase() + "  |  BOMBS: " + purchasedBombs.size());
        }
    }

    private void showGameRules() {
        String rulesHtml = "<html><body style='font-family: Meiryo, SansSerif; width: 340px; font-size: 13px;'>"
                + "<h3 style='color: #2980b9;'>🎮 Controls & Rules / 操作説明</h3>"
                + "<hr>"
                + "<b>[ ↑ ↓ ← → ]</b> : Move / 移動<br>"
                + "<b>[ Space ]</b> : Attack / 攻撃<br>"
                + "<b>[ Enter ]</b> : Safe Shield / セーフシールド<br>"
                + "<b>[ P ]</b> : Use Potion / ポーション使用<br>"
                + "<b>[ I ]</b> : Open Item Box (Bombs यहाँ हुन्छन्!)<br>"
                + "<b>[ F ]</b> : Use Skill / スキル使用<br><br>"
                + "<span style='color: #27ae60;'><b>Note:</b> Save before closing! / 終了前に保存をお忘れなく！</span>"
                + "</body></html>";

        JOptionPane.showMessageDialog(
            this,
            rulesHtml,
            "Game Controls / 操作方法",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void openLoadGameDialog() {
        java.util.List<String> summaryList = GameSaveManager.getSaveSummaryList();

        if (summaryList == null || summaryList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No Save Data Found! / セーブデータがありません。");
            return;
        }

        JComboBox<String> saveComboBox = new JComboBox<>(summaryList.toArray(new String[0]));
        saveComboBox.setSelectedIndex(summaryList.size() - 1);
        saveComboBox.setFont(new Font("Meiryo", Font.BOLD, 14));

        JPanel panel = new JPanel(new java.awt.GridLayout(2, 1, 5, 10));
        panel.add(new JLabel("Select Your Save Data / セーブデータを選択:"));
        panel.add(saveComboBox);

        Object[] options = {"▶ LOAD / ロード", "🗑 DELETE / 削除", "Cancel"};

        int choice = JOptionPane.showOptionDialog(
            this,
            panel,
            "LOAD OR DELETE SAVE DATA",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (saveComboBox.getSelectedItem() == null) return;

        String selectedText = (String) saveComboBox.getSelectedItem();
        int chosenId = Integer.parseInt(selectedText.split("\\|")[0].replace("ID:", "").trim());

        if (choice == 0) {
            GameSaveManager.SaveData data = GameSaveManager.loadGameDataById(chosenId);

            if (data == null) {
                JOptionPane.showMessageDialog(this, "Failed to Load Save Data!");
                return;
            }

            BGMPlayer.stopMusic();
            showGameRules();
            BattleGame game = new BattleGame(data);
            game.setVisible(true);
            dispose();
        } else if (choice == 1) {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to permanently delete:\n" + selectedText + "\n\n" +
                "データベースからこのセーブデータを完全に削除しますか？",
                "Confirm Delete / 削除確認",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                boolean deleted = GameSaveManager.deleteSaveById(chosenId);
                if (deleted) {
                    JOptionPane.showMessageDialog(this, "✅ Save ID " + chosenId + " deleted from database!");
                    openLoadGameDialog();
                } else {
                    JOptionPane.showMessageDialog(this, "❌ Failed to delete Save ID " + chosenId + "!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CharacterSelect().setVisible(true);
        });
    }
}