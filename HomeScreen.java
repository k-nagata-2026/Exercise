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

    // प्रोग्राम सुरु हुँदा फाइलबाट पुरानो गोल्ड र बम लोड गर्ने
    static {
        loadBankData();
    }

    public HomeScreen() {
        this(new Player("BHOLA", 150, 20, 20, 10, 30, "BHOLA.png"));
    }

    public HomeScreen(Player player) {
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

        JLabel heroBadge = new JLabel(
            "HERO: " + selectedPlayer.getName().toUpperCase() + "  |  BOMBS READY: " + purchasedBombs.size(),
            SwingConstants.CENTER
        );
        heroBadge.setFont(new Font("Arial", Font.BOLD, 18));
        heroBadge.setForeground(Color.CYAN);
        heroBadge.setOpaque(true);
        heroBadge.setBackground(new Color(20, 20, 20, 210));
        heroBadge.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
        heroBadge.setBounds(485, 210, 450, 40);
        background.add(heroBadge);

        goldDisplayLabel = new JLabel("💰 TOTAL GOLD: " + bankGold + " G", SwingConstants.CENTER);
        goldDisplayLabel.setFont(new Font("Arial", Font.BOLD, 22));
        goldDisplayLabel.setForeground(new Color(255, 215, 0));
        goldDisplayLabel.setOpaque(true);
        goldDisplayLabel.setBackground(new Color(25, 25, 25, 220));
        goldDisplayLabel.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 2));
        goldDisplayLabel.setBounds(485, 258, 450, 42);
        background.add(goldDisplayLabel);

        JButton newGameButton = new JButton("⚔ NEW GAME (STORY)");
        JButton infinityButton = new JButton("♾ INFINITY WAR (500 HP)");
        JButton bombShopButton = new JButton("💣 BOMB SHOP (300 G)");
        JButton loadGameButton = new JButton("📂 LOAD GAME");
        JButton changeHeroButton = new JButton("🔄 CHANGE CHARACTER");
        JButton exitButton = new JButton("❌ EXIT");

        JButton[] buttons = {
            newGameButton, infinityButton, bombShopButton, loadGameButton, changeHeroButton, exitButton
        };

        int y = 312;
        for (JButton button : buttons) {
            button.setBounds(510, y, 400, 48);
            button.setFont(new Font("SansSerif", Font.BOLD, 19));
            button.setForeground(new Color(255, 215, 0));
            button.setBackground(new Color(25, 25, 25));
            button.setFocusPainted(false);
            background.add(button);
            y += 58;
        }

        // १. STORY MODE (NEW GAME)
        newGameButton.addActionListener(e -> {
            showGameRules();
            BattleGame game = new BattleGame(selectedPlayer, false);
            game.setVisible(true);
            dispose();
        });

        // २. INFINITY WAR MODE
        infinityButton.addActionListener(e -> {
            showGameRules();
            BattleGame game = new BattleGame(selectedPlayer, true);
            game.setVisible(true);
            dispose();
        });

        // ३. BOMB SHOP
        bombShopButton.addActionListener(e -> openLobbyBombShop(heroBadge));

        // ४. LOAD GAME
        loadGameButton.addActionListener(e -> openLoadGameDialog());

        // ५. CHANGE CHARACTER
        changeHeroButton.addActionListener(e -> {
            new CharacterSelect().setVisible(true);
            dispose();
        });

        // ६. EXIT
        exitButton.addActionListener(e -> {
            saveBankData();
            System.exit(0);
        });
    }

    // गोल्ड र बमलाई स्थायी रूपमा फाइलमा सेभ गर्ने मेथड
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

    // फाइलबाट पुरानो गोल्ड र बम लोड गर्ने मेथड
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

    private void openLobbyBombShop(JLabel heroBadge) {
        String[] bombOptions = {
            "💣 Mega Bomb (100 DMG) - 300 G",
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

            saveBankData(); // किन्ने बित्तिकै फाइलमा सेभ गर्ने
            goldDisplayLabel.setText("💰 TOTAL GOLD: " + bankGold + " G");
            heroBadge.setText("HERO: " + selectedPlayer.getName().toUpperCase() + "  |  BOMBS READY: " + purchasedBombs.size());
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