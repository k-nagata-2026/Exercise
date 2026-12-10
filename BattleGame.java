import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class BattleGame extends JFrame {
    private JTextArea logTextArea;    // バトルのりれきをひょうじするテキストエリア（Text Area）
    private JButton skillButton;      // スキルコマンドボタン（Command Button）
    private JButton defenseButton;    // ぼうぎょコマンドボタン
    private JButton itemButton;       // アイテムコマンドボタン
    private JButton dictionaryButton; // 技辞典コマンドボタン
    private JProgressBar[] playerHpBars = new JProgressBar[4]; // プレイヤーのHPをひょうじするプログレスバー（Progress Bar）
    private JProgressBar[] enemyHpBars = new JProgressBar[5];  // 敵のHPをひょうじするプログレスバー（Progress Bar）
    private JLabel[] enemyNameLabels = new JLabel[5]; // 敵の名前を表示するラベル
    private JPanel statusPanel; // ステータスをひょうじするパネル（Panel）
    private ImageIcon currentBackgroundImage; // 現在の背景画像を保持するフィールド
    private String currentField = "FOREST"; // 現在のフィールドを保持するフィールド（例: "FOREST", "DUNGEON", "BOSS"）
    private int bossStage = 1; // ボスステージを保持するフィールド（1: ドラゴン, 2: 魔王）
    private int currentround = 1; // 現在のラウンドを保持するフィールド
    private int maxRounds = 5; // 最大ラウンド数を保持するフィールド
    public static int gold = 1000;//所持コインのフィールド
    private static Item[] itembox = new Item[50]; // アイテムリストを保持するフィールド
    private JLabel coinLabel; // 所持コインを表示するラベル
    private JPanel saveSelectPanel; // セーブ選択画面のパネルを保持するフィールド
    private JPanel saveSelectContainer; // セーブ選択画面のコンテナパネルを保持するフィールド
    private static int currentSaveSlot = 1;//セーブスロット番号を保持する変数
    private int battleExpPool = 0;//戦闘中に倒した敵の経験値をためておく変数
    private Player lastAttacker = null;//とどめを刺したキャラクターを記録する変数
    private int fireFieldTurns = 0;//炎のフィールドの残りターンを数える変数
    private java.util.Set<Enemy> focusedEnemies = new java.util.HashSet<>();//敵の中で「狙う」攻撃をしている敵を保持するためのセット（複数体選択可能）

    // ★ がぞうをひょうじするためのラベル
    private JLabel backgroundLabel;   // 背景画像のラベル
    private JLabel[] playerImageLabels = new JLabel[4];  // プレイヤー画像用のラベル
    private JLabel[] enemyImageLabels = new JLabel[5];//敵の画像用ラベル
    private JLabel[] playerStatusLabels = new JLabel[4];//プレイヤーの画像の下にステータスを貼るためのラベル
    private JLabel[] enemyStatusLabels = new JLabel[5];//敵の画像の下にステータスを貼るためのラベル

    // ★ キャラクターのインスタンスをよういする
    private Player player;
    public static java.util.List<Player> party = new java.util.ArrayList<>();//チームにするためのコード（ArrayListは可変式の配列）
    private Enemy enemy;
    private java.util.List<Enemy> enemyParty = new java.util.ArrayList<>();//敵をチーム（複数体）にするためのコード
    private int enemyCount = 1; // 対峙する敵の数を数えるためのフィールド
    private int guardFlg = 0; // ガードフラグ（0: ガードしていない、1: ガードしている）
    private int currentPlayerIndex = 0; // 今何人目のプレイヤーのターンかを数えるためのフィールド（０から３）
    private CardLayout cardLayout;//画面の切り替えに必要な部品
    private JPanel mainPanel;//画面の切り替えに必要な部品
    private int retryCount = 1; // リトライ回数を数えるためのフィールド
    private Player coveringPlayer; // かばうを使ったプレイヤーを保持するフィールド
    private boolean tailwindActive = false;// 追い風状態か追い風状態じゃないかを判定するフラグ
    private int bonusActionPlayerIndex = -1;//即行動で引っ張られたキャラクターの番号(-1は誰でもないという意味)
    private int bonusActionCount = 0;//即行動で引っ張られたキャラクターの行動回数を数える変数(大幣無しは1回、大幣ありは2回)
    private int resumeAfterBonusIndex = -1;//即行動で引っ張られたキャラクターの行動が終わった後に、元のターンに戻すためのキャラクター番号

    //コンストラクタ(一番最初に実行されるメソッド)
    public BattleGame() {
        setTitle("Four Adventures Quest");
        setSize(1220,750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //カードレイアウトを準備する
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        //各画面のパネルを作る
        JPanel titlePanel = createTitlePanel();        //タイトル画面
        JPanel battlePanel = createBattlePanel();      //バトル画面
        JPanel gameOverPanel = createGameOverPanel();  //ゲームオーバーの画面
        JPanel gameClearPanel = createGameClearPanel();//ゲームクリアの画面
        saveSelectPanel = createSaveSelectPanel(); //セーブ選択画面

        //メインパネルに名前を付けて重ねる
        mainPanel.add(titlePanel,"TITLE");
        mainPanel.add(battlePanel,"BATTLE");
        mainPanel.add(gameOverPanel,"GAMEOVER");
        mainPanel.add(gameClearPanel,"GAMECLEAR");
        mainPanel.add(new MapPanel(this),"MAP"); // マップ画面を追加
        mainPanel.add(saveSelectPanel,"SAVE_SELECT"); // セーブ選択画面を追加

        //全体をウィンドウに追加
        add(mainPanel);

        //最初はタイトル画面を表示する
        cardLayout.show(mainPanel,"TITLE");

    }

    public static void main(String[] args) {
        // わくぐみのみ（つぎのステップでなかみをかきます）
        BattleGame game = new BattleGame();
        game.setVisible(true); // がめんをひょうじ（Display）する
    }

    // がめんこうしんしょり（Screen Update Process）
    private void updateDisplay() {
        //4人のHPバーを表示する
        for (int i = 0; i < 4; i++){
            Player member = party.get(i);
            playerStatusLabels[i].setText(member.getName());
            JProgressBar bar = playerHpBars[i];
            bar.setMaximum(member.getMaxHp());
            bar.setValue(member.getHp());
            bar.setString("Lv." + member.getLevel() + " HP: " + member.getHp() + "/" + member.getMaxHp());
        }
    
       //5体の敵のHPバーと名前を表示する
        for (int i = 0; i < 5; i++){
            JProgressBar bar = enemyHpBars[i];

            if (i < enemyParty.size()){
                Enemy currentEnemy = enemyParty.get(i);
                bar.setVisible(true);
                enemyNameLabels[i].setVisible(true);

                if (currentEnemy.isAlive()){
                    enemyNameLabels[i].setText(currentEnemy.getName());
                    bar.setForeground(new Color(139,0,0));//生きている敵のHPバーを赤にする
                    bar.setMaximum(currentEnemy.getMaxHp());
                    bar.setValue(currentEnemy.getHp());
                    bar.setString(" HP: " + currentEnemy.getHp() + "/" + currentEnemy.getMaxHp());
                } else {
                    enemyNameLabels[i].setText("");
                    bar.setForeground(new Color(255,255,255));//倒れた敵のHPバーを白にする
                }
            } else {
                //そもそも出現してない枠のHPバーと名前は非表示にする
                bar.setVisible(false);
                enemyNameLabels[i].setVisible(false);
            }
        }

       //生きている敵を探す
       Enemy showEnemy = null;
       for (Enemy enemyInside : enemyParty){
            if (enemyInside.isAlive()){
                showEnemy = enemyInside;
                break;
            }
        }

    }

    // ゲームしゅうりょうじにボタンをおせなくするしょり
    private void endGame() {
        skillButton.setEnabled(false); // ボタンをむこうか（Disable）
        defenseButton.setEnabled(false);//守るボタンを無効化
        itemButton.setEnabled(false);//アイテムボタンを無効化
        logTextArea.append("【ゲームしゅうりょう（Game End）】ウィンドウをとじてください。\n");
    }
    
    // 次のプレイヤーにきりかえるしょり
    private boolean switchNextPlayer() {
        // ★単即行動の残り回数がある場合は、指定された味方に割り込み行動させる
        if (bonusActionCount > 0 && bonusActionPlayerIndex >= 0 && bonusActionPlayerIndex < party.size()) {
            Player bonusPlayer = party.get(bonusActionPlayerIndex);
            if (bonusPlayer.isAlive() && bonusPlayer.getHp() > 0) {
                bonusActionCount--;
                currentPlayerIndex = bonusActionPlayerIndex;
                player = bonusPlayer;
                updatePlayerVisuals();
                logTextArea.append("単即行動で " + player.getName() + " のターン！\n");
                return false;
            } else {
                bonusActionCount = 0;
            }
        }

        // ★単即行動が終わったら、祈祷師の位置から通常の順番（次は騎士など）に戻す
        if (resumeAfterBonusIndex != -1) {
            currentPlayerIndex = resumeAfterBonusIndex;
            resumeAfterBonusIndex = -1;
            bonusActionPlayerIndex = -1;
        }

        //現在のプレイヤーが倒れているか覚えておく
        boolean currentPlayerDefeated = !player.isAlive();
        //1周したかどうかの判定のフラグ
        boolean turnedOver = false;

        //生きているプレイヤーを探す（最大4回ループする）
        for (int i = 0; i < party.size(); i++) {
            int oldIndex = currentPlayerIndex;
            currentPlayerIndex = (currentPlayerIndex + 1) % party.size(); 

            //インデックスが前の値より小さくなった、または0になったら一周したとみなす
            if (currentPlayerIndex <= oldIndex) {
                turnedOver = true;
            }
            
            Player p = party.get(currentPlayerIndex);
            if (p.getHp() > 0) {
                // ★ 行動不能（STUN）チェック
                if (p.isStunned()) {
                    p.setStunned(false); // 1回休みで解除
                    logTextArea.append(p.getName() + " は行動不能で動けない！\n");
                    showPopupText("行動不能!", Color.MAGENTA, playerImageLabels[currentPlayerIndex]);
                    continue; // ループの中なので次の味方にスキップできる
                }

                player = p; // 次のプレイヤーに切り替える
                updatePlayerVisuals();
                if (currentPlayerDefeated) {
                    logTextArea.append("次のプレイヤーは" + player.getName() + "だ！\n");
                }
                return turnedOver;
            }
        }
        return turnedOver;
    }
    
    // キャラクターせんたく（Select）メソッド
    private void choicePlayer() {
        party.clear(); // 選択前にパーティーをクリアする

        //DBから選択候補を取得
        java.util.List<Player> availableList = GameMasterManager.loadAllPlayers();

        //ウィンドウを作成
        JDialog dialog = new JDialog(this, "キャラクター選択", true);
        dialog.setSize(1220, 750);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10,10));
        dialog.getContentPane().setBackground(new Color(230, 230, 230)); // 背景色を設定

        //表示パーツの準備
        final int[] currentIndex = {0}; //現在表示中のキャラ番号

        JLabel imageLabel = new JLabel("", JLabel.CENTER);
        imageLabel.setPreferredSize(new Dimension(250, 250));

        JTextArea statusArea = new JTextArea();
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setFont(new Font("MS ゴシック", Font.BOLD, 18));
        statusArea.setBackground(new Color(255, 255, 255));
        statusArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane statusScroll = new JScrollPane(statusArea);
        statusScroll.setBorder(null);

        JButton prevButton = new TriangleButton(true);
        JButton nextButton = new TriangleButton(false);
        prevButton.setPreferredSize(new Dimension(40, 120));
        nextButton.setPreferredSize(new Dimension(40, 120));

        //選択するボタン
        JButton selectButton = new JButton("選択する(SELECT)");
        selectButton.setEnabled(true);
        selectButton.setBackground(new Color(46,204,113));//緑色
        selectButton.setForeground(Color.WHITE);
        selectButton.setFont(new Font("MS ゴシック",Font.BOLD,16));
        selectButton.setFocusPainted(false);

        //出発ボタン
        JButton startButton = new JButton("出発!!(START)");
        startButton.setEnabled(false); // 最初は無効化しておく
        startButton.setBackground(new Color(255, 215, 0)); // ゴールド色に設定
        startButton.setForeground(Color.WHITE); // 文字色を白に設定
        startButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        selectButton.setFocusPainted(false);

        //チーム4人のアイコン枠
        JLabel[] teamSlots = new JLabel[4];
        JPanel teamPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        teamPanel.add(new JLabel("チーム: "));
        for (int i = 0; i < 4; i++) {
            teamSlots[i] = new JLabel("", JLabel.CENTER);
            teamSlots[i].setPreferredSize(new Dimension(50, 50));
            teamSlots[i].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            teamPanel.add(teamSlots[i]);
        }

        //画面表示を更新する処理
        Runnable updateView = new Runnable() {
            @Override
            public void run() {
                Player currentPlayer = availableList.get(currentIndex[0]);
                //画面の更新
                ImageIcon rawIcon = currentPlayer.getIcon();
                if (rawIcon != null) {
                    Image img = rawIcon.getImage();
                    Image scaledImg = img.getScaledInstance(400, 400, Image.SCALE_SMOOTH);
                    imageLabel.setIcon(new ImageIcon(scaledImg));        
                } else {
                    imageLabel.setIcon(null);
                }

                //ステータスの表示
                statusArea.setText("名前: " + currentPlayer.getName() + "\n" +
                                   "体力(HP): " + currentPlayer.getHp() + "\n" +
                                   "攻撃力(ATK): " + currentPlayer.getAtk() + "\n" +
                                   "魔法力(MGC): " + currentPlayer.getMgc() + "\n\n" +
                                   "使える技(SKILLS):\n" + formatCharacterSkills(currentPlayer));
                statusArea.setCaretPosition(0);
            }
        };

        //初期表示
        updateView.run();

        //ボタン処理
        //◀ボタン
        prevButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!availableList.isEmpty()) {
                    currentIndex[0] = (currentIndex[0] - 1 + availableList.size()) % availableList.size();
                    updateView.run();
                }
            }
        });

        //▶ボタン
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!availableList.isEmpty()) {
                    currentIndex[0] = (currentIndex[0] + 1) % availableList.size();
                    updateView.run();
                }
            }
        });

        //選択するボタン
        selectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (party.size() < 4 && !availableList.isEmpty()) {
                    //選んだキャラクターをパーティに追加
                    Player selectedPlayer = availableList.get(currentIndex[0]);
                    party.add(selectedPlayer);

                    //チーム枠にアイコンを表示
                    teamSlots[party.size() - 1].setIcon(selectedPlayer.getIcon());

                    //選んだら削除
                    availableList.remove(currentIndex[0]);

                    //末尾のキャラクターを削除した場合
                    if (!availableList.isEmpty() && currentIndex[0] >= availableList.size()) {
                        currentIndex[0] = availableList.size() - 1;
                    }

                    //選択後の処理
                    if (party.size() == 4) {
                        selectButton.setEnabled(false); // 選択ボタンを無効化
                        startButton.setEnabled(true);    // 出発ボタンを有効化
                        statusArea.setText("4人パーティが結成されました。\n出発ボタンを押して冒険を始めましょう！");
                        imageLabel.setIcon(null); // キャラクター画像を非表示にする
                    } else {
                        updateView.run();
                    }
                }
            }
        });

        //出発ボタン
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                //ボタンを無効化して、二十押し防止
                startButton.setEnabled(false);

                //１．DBにパーティをINSERTする
                boolean success = GameSaveManager.savePartyData(currentSaveSlot,party);
                
                //２．保存に成功したら進む
                if (success) {
                    dialog.dispose(); // ダイアログを閉じる

                    player = party.get(0); // 最初のキャラクターをプレイヤーとしてセットする
                    for (int i = 0; i < 4; i++){
                        playerImageLabels[i].setIcon(party.get(i).getIcon());
                    }

                    //画面を更新してマップ画面へ
                    updateDisplay();
                    gameScreen(4);
                } else {
                    //保存できなかった時
                    startButton.setEnabled(true);
                    JOptionPane.showMessageDialog(dialog,"保存に失敗しました","エラー",JOptionPane.ERROR_MESSAGE);
                }
                
            }
        });

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false); // 背景を透明にする

        //左ボタン
        JPanel leftButtonPanel = new JPanel(new GridBagLayout());
        leftButtonPanel.setOpaque(false); // 背景を透明にする
        leftButtonPanel.add(prevButton);
        centerPanel.add(leftButtonPanel, BorderLayout.WEST);

        //中央キャラエリア
        JPanel charInfoPanel = new JPanel(new GridLayout(1,2,10, 0));
        charInfoPanel.setOpaque(false);
        charInfoPanel.add(imageLabel);
        charInfoPanel.add(statusScroll); 
        centerPanel.add(charInfoPanel, BorderLayout.CENTER);

        //右ボタン
        JPanel rightButtonPanel = new JPanel(new GridBagLayout());
        rightButtonPanel.setOpaque(false); // 背景を透明にする
        rightButtonPanel.add(nextButton);
        centerPanel.add(rightButtonPanel, BorderLayout.EAST);

        //下部分
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false); // 背景を透明にする
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // パディングを追加
        bottomPanel.add(teamPanel, BorderLayout.WEST);

        JPanel actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtonPanel.setOpaque(false); // 背景を透明にする
        actionButtonPanel.add(selectButton);
        actionButtonPanel.add(startButton);
        bottomPanel.add(actionButtonPanel, BorderLayout.EAST);

        dialog.add(centerPanel, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);//ダイアログを表示する

    }

    //キャラクターの特徴を返すメソッド
    private String getCharacterFeatures(String characterName) {
        switch (characterName) {
            case "勇者(HERO)":
                return "・バランスの取れたステータス\n・単体攻撃とかばうが可能";
            case "魔法使い(WIZARD)":
                return "・魔法攻撃に特化\n・全体攻撃が得意";
            case "騎士(KNIGHT)":
                return "・高い防御力\n・単体攻撃とかばうが可能";
            case "盗賊(THIEF)":
                return "・素早さが高い\n・単体攻撃が得意";
            case "召喚士(SUMMONER)":
                return "・強力な全体攻撃を持つ\n・耐久力は低め";
            case "祈祷師(SHAMAN)":
                return "・味方の強化が得意\n・バフスキルを持つ";
            case "回復術師(HEALER)":
                return "・味方の回復に特化\n・全体回復も可能";
            default:
                return "";
        }
    }

    //三角形の形をしたボタンを作るメソッド
    class TriangleButton extends JButton {
        private boolean isLeft;
        
        public TriangleButton(boolean isLeft) {
            this.isLeft = isLeft;
            setContentAreaFilled(false); // 背景を塗りつぶさない
            setFocusPainted(false); // フォーカスの描画を無効化
            setBorderPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            //滑らかに描画するためのアンチエイリアスを有効化
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            //ボタンの色を設定
            if (getModel().isArmed()) {
                g2d.setColor(new Color(218, 165, 32));
            } else {
                g2d.setColor(new Color(255, 215, 0));
            }
            int w = getWidth();
            int h = getHeight();

            //三角形の頂点座標を計算
            Polygon triangle = new Polygon();
            if (isLeft) {
                //左向きの三角形
                triangle.addPoint(w, 0);
                triangle.addPoint(0, h / 2);
                triangle.addPoint(w, h);
            } else {
                //右向きの三角形
                triangle.addPoint(0, 0);
                triangle.addPoint(w, h / 2);
                triangle.addPoint(0, h);
            }
            g2d.fill(triangle);
            g2d.dispose();
        }

        //三角形の中だけをクリック可能にするための判定
        @Override
        public boolean contains(int x, int y) {
            Polygon triangle = new Polygon();
            if (isLeft) {
                triangle.addPoint(getWidth(), 0);
                triangle.addPoint(0, getHeight() / 2);
                triangle.addPoint(getWidth(), getHeight());
            } else {
                triangle.addPoint(0, 0);
                triangle.addPoint(getWidth(), getHeight() / 2);
                triangle.addPoint(0, getHeight());
            }
            return triangle.contains(x, y);
        }
    }

    //敵のスポーンメソッド(敵のステータスもここで決める)
    private void spawnEnemy() {
        //戦いの前に敵パーティをクリア
        enemyParty.clear();
        for (int i = 0; i < 5; i++){
            enemyImageLabels[i].setIcon(null);
            if (enemyHpBars != null){
                enemyHpBars[i].setVisible(false);
            }
        }

        int numberOfEnemies = 1; // 出現する敵の数

        // 深い森の処理（スライム:1, ゴブリン:2, オーク:3）
        if (currentField.equals("FOREST")) {
            if (backgroundLabel != null) {
                backgroundLabel.setIcon(new ImageIcon("ターン制コマンドバトルの森.jpg"));
            }
            numberOfEnemies = (int)(Math.random() * 5) + 1;
            int[] forestEnnos = {1, 2, 3}; // スライム、ゴブリン、オーク
            spawnRandomEnemies(forestEnnos, numberOfEnemies);
            logTextArea.append("魔物の群れが" + numberOfEnemies + "体あらわれた！\n");

        // ダンジョンの処理（スライム:1, ゾンビ:4, ゴーレム:5）
        } else if (currentField.equals("DUNGEON")) {
            if (backgroundLabel != null) {
                backgroundLabel.setIcon(new ImageIcon("ターン制コマンドバトルのダンジョン.jpg"));
            }
            numberOfEnemies = (int)(Math.random() * 5) + 1;
            int[] dungeonEnnos = {1, 4, 5}; // スライム、ゾンビ、ゴーレム
            spawnRandomEnemies(dungeonEnnos, numberOfEnemies);
            logTextArea.append("魔物の群れが" + numberOfEnemies + "体あらわれた！\n");

        // ボスエリアの処理
        } else if (currentField.equals("BOSS")) {
            if (backgroundLabel != null) {
                backgroundLabel.setIcon(new ImageIcon("ターン制コマンドバトルのボス.jpg"));
            }
            
            if (bossStage == 1) {
                logTextArea.append("伝説の ドラゴン があらわれた！\n");
                Enemy e = GameMasterManager.createEnemyFromDB(6, ""); // ENNO=6 (DRAGON)
                if (e != null) enemyParty.add(e);
            } else if (bossStage == 2) {
                logTextArea.append("伝説の 魔王 があらわれた！\n");
                Enemy e = GameMasterManager.createEnemyFromDB(7, ""); // ENNO=7 (DEMON)
                if (e != null) enemyParty.add(e);
            }
        } else if (currentField.equals("PHOENIX")) {
            if (backgroundLabel != null) {
                backgroundLabel.setIcon(new ImageIcon("ターン制コマンドバトルの不死鳥.jpg"));
            }
            logTextArea.append("伝説の不死鳥 フェニックス があらわれた！\n");
            Enemy e = GameMasterManager.createEnemyFromDB(8, ""); // ENNO=8 (PHOENIX)
            if (e != null) enemyParty.add(e);
        } else if (currentField.equals("SHOPMANAGER")) {
            if (backgroundLabel != null) {
                backgroundLabel.setIcon(new ImageIcon("ターン制コマンドバトルの街.jpg"));
            }
            logTextArea.append("怒っている店長 があらわれた！ (The Angry Shop Manager appeared!)\n");
            Enemy e = GameMasterManager.createEnemyFromDB(9, ""); // ENNO=9 (SHOPMANAGER)
            if (e != null) enemyParty.add(e);
        }

        // これがないと画像が出てこない
        for (int i = 0; i < enemyParty.size(); i++) {
            enemyImageLabels[i].setIcon(enemyParty.get(i).getIcon());
            enemyImageLabels[i].setEnabled(true);

            if (enemyHpBars != null) {
                enemyHpBars[i].setVisible(true);
            }
        }
        enemyIcon();

        logTextArea.append("--------------------------------------------\n");
        updateDisplay();
    }

    //候補のENNO配列から指定数だけランダムに敵を生成するヘルパーメソッド
    private void spawnRandomEnemies(int[] candidateEnnos, int count) {
        int[] chosenEnnos = new int[count];
        java.util.Map<Integer, Integer> totalCounts = new java.util.HashMap<>();

        // 1. 先にどの敵が何体出るかを抽選
        for (int i = 0; i < count; i++) {
            int picked = candidateEnnos[(int)(Math.random() * candidateEnnos.length)];
            chosenEnnos[i] = picked;
            totalCounts.put(picked, totalCounts.getOrDefault(picked, 0) + 1);
        }

        // 2. 同じ種類の敵が2体以上いる場合のみ A, B, C... のサフィックスを付けて生成
        java.util.Map<Integer, Integer> currentCounts = new java.util.HashMap<>();
        for (int i = 0; i < count; i++) {
            int enno = chosenEnnos[i];
            int total = totalCounts.get(enno);
            String suffix = "";
            if (total > 1) {
                int idx = currentCounts.getOrDefault(enno, 0);
                suffix = String.valueOf((char)('A' + idx));
                currentCounts.put(enno, idx + 1);
            }
            Enemy e = GameMasterManager.createEnemyFromDB(enno, suffix);
            if (e != null) {
                enemyParty.add(e);
            }
        }
    }
    
    //せいぞんはんてい（Alive Check）メソッド（HPが0よりおおきければ true）
    public boolean isAlive() {
        return player.hp > 0;
    }
    
    //プレイヤーの状態をイラストで確認できるようにするメソッド
    public void updatePlayerVisuals(){
        for (int i = 0; i < 4; i++){
            Player p = party.get(i);

            //足元のテキストを「名前」にする
            playerStatusLabels[i].setText(p.getName());

            if (!p.isAlive() || p.getHp() <= 0) {
                //死んでるキャラクターはグレーアウトして通常の位置に
                playerImageLabels[i].setEnabled(false);
                playerImageLabels[i].setBounds(20 + (i * 140), 100, 130, 400);
                //死んでいるキャラクターのステータスもグレーアウト
                playerStatusLabels[i].setEnabled(false);
                playerStatusLabels[i].setForeground(Color.GRAY);
                playerStatusLabels[i].setBounds(20 + (i * 140), 510, 130, 30);
            } else if (i == currentPlayerIndex){
                //現在ターンが回ってきたキャラは少し上がる
                playerImageLabels[i].setEnabled(true);
                playerImageLabels[i].setBounds(20 + (i * 140), 40, 130, 400);
                //テキストも少し上げ、黄色く光らせる
                playerStatusLabels[i].setEnabled(true);
                playerStatusLabels[i].setBounds(20 + (i * 140), 510, 130, 30);
                playerStatusLabels[i].setForeground(Color.YELLOW);
            } else {
                //待機中の生存キャラは通常位置
                playerImageLabels[i].setEnabled(true);
                playerImageLabels[i].setBounds(20 + (i * 140), 100, 130, 400);
                //待機中の生存キャラは白色
                playerStatusLabels[i].setEnabled(true);
                playerStatusLabels[i].setBounds(20 + (i * 140), 510, 130, 30);
                playerStatusLabels[i].setForeground(Color.WHITE);
            }
        }
        backgroundLabel.repaint();//画面をリフレッシュする
    }

    // 敵の画像の配置・表示切り替えを行うメソッド（戦闘開始時やスライム分裂時に呼ばれる）
    public void enemyIcon() {
        // 最大5体分の敵表示枠（enemyImageLabels[0]〜[4]）を順番にチェックする
        for (int i = 0; i < 5; i++) {
            
            // i番目の敵が存在し、かつ生きている場合のみ画像を表示する
            if (i < enemyParty.size() && enemyParty.get(i).isAlive()) {
                Enemy en = enemyParty.get(i); // 表示する敵のデータを取得

                // 店長戦の場合：縦長イラストの比率（約 250 : 430）を保って中央寄りに大きく表示
                if ("SHOPMANAGER".equals(currentField)) {
                    enemyImageLabels[i].setBounds(745, 40, 260, 450); // 600〜1150の中央に縦長比率のまま配置
                    ImageIcon icon = new ImageIcon(en.getImagePath());
                    Image img = icon.getImage().getScaledInstance(260, 450, Image.SCALE_SMOOTH); // 縦長比率でリサイズ
                    enemyImageLabels[i].setIcon(new ImageIcon(img));

                // ボス戦（ドラゴン・魔王）またはフェニックス戦の場合：大きく1体だけ表示
                } else if ("BOSS".equals(currentField) || "PHOENIX".equals(currentField)) {
                    enemyImageLabels[i].setBounds(600, 40, 550, 450); // 画面中央右寄りに大きく配置
                    ImageIcon icon = new ImageIcon(en.getImagePath());
                    Image img = icon.getImage().getScaledInstance(550, 450, Image.SCALE_SMOOTH); // 550×450にリサイズ
                    enemyImageLabels[i].setIcon(new ImageIcon(img));
                
                // 通常の雑魚戦（森・ダンジョンなど）の場合：横に並べて表示
                } else {
                    enemyImageLabels[i].setBounds(580 + (i * 125), 120, 120, 350); // 1体ごとに125px右へずらして配置
                    ImageIcon icon = new ImageIcon(en.getImagePath());
                    Image img = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH); // 120×120にリサイズ
                    enemyImageLabels[i].setIcon(new ImageIcon(img));
                }

                // 画像枠を表示状態にし、グレーアウト（戦闘不能表示）を解除する
                enemyImageLabels[i].setVisible(true);
                enemyImageLabels[i].setEnabled(true);

            // 敵が存在しない空き枠、またはすでに倒れた敵の枠の場合：画像を消して非表示にする
            } else {
                enemyImageLabels[i].setIcon(null);
                enemyImageLabels[i].setVisible(false);
            }
        }

        // 画面のレイアウトと描画を最新状態に更新する（分裂直後などに即座に反映させるため）
        if (backgroundLabel != null) {
            backgroundLabel.revalidate();
            backgroundLabel.repaint();
        }
    }
    
    //ゲームの画面切り替えメソッド
    public void gameScreen (int state) {
        switch (state) {
            case 1 :
                //ゲームのスタート画面
                cardLayout.show(mainPanel, "TITLE");
                break;
            case 2 :
                //ゲームクリアの画面
                cardLayout.show(mainPanel, "GAMECLEAR");
                break;
            case 3 :
                //ゲームオーバーの画面
                cardLayout.show(mainPanel,"GAMEOVER");
                break;
            case 4 :
                //マップ画面
                cardLayout.show(mainPanel,"MAP");
                break;    
            case 5 :
                //セーブセレクト画面
                cardLayout.show(mainPanel,"SAVE_SELECT");
                break;
            default:
                break;
        }
    }

    //★★バトル画面の設定(敵を倒したときの処理もここ)
    private JPanel createBattlePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // ウィンドウ（Window）のきほんせってい（Basic Setting）
        setTitle("ターンせいコマンドバトル");
        setSize(1520, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // がめんのまんなかにひょうじ
        setLayout(new BorderLayout()); // ぜんたいのレイアウト（Layout）をせってい

        // 【うえはんぶん：キャラクターたいじエリア（はいけいのなかにキャラをいれる）】
        // ※はいけいがぞうファイル（bg.png）をよみこみます
        backgroundLabel = new JLabel(new ImageIcon("Background1.png"));
        backgroundLabel.setLayout(null); // ★重要：自由配置にするためにnullにする

        //for文で横にずらしながらプレイヤーの画像をセットする
        for (int i = 0; i < 4; i++ ){
            playerImageLabels[i] = new JLabel("",JLabel.CENTER);
            playerImageLabels[i].setBounds(15 + (i * 140), 100, 160, 400);//（i * 140）は140マス間をあけるという意味
            backgroundLabel.add(playerImageLabels[i]);

            //プレイヤーの足元にステータスのラベルを追加する
            playerStatusLabels[i] = new JLabel("",JLabel.CENTER);
            playerStatusLabels[i].setBounds(15 + (i * 140), 510, 160, 30);
            playerStatusLabels[i].setFont(new Font("MS ゴシック", Font.BOLD, 14));
            playerStatusLabels[i].setForeground(Color.WHITE);
            backgroundLabel.add(playerStatusLabels[i]);
        }
        
        //for文で横にずらしながら敵の画像をセットする
        for (int i = 0; i < 5; i++ ){
            enemyImageLabels[i] = new JLabel("",JLabel.CENTER);
            backgroundLabel.add(enemyImageLabels[i]);
            enemyNameLabels[i] = new JLabel("", JLabel.CENTER);
            enemyNameLabels[i].setBounds(600 + (i * 110), 510, 110, 30);
            enemyNameLabels[i].setFont(new Font("MS ゴシック", Font.BOLD, 14));
            enemyNameLabels[i].setForeground(Color.WHITE);
            backgroundLabel.add(enemyNameLabels[i]);
        }
        enemyIcon();

        // 【したはんぶん：そうさ・ログエリア】
        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0)); // ボタンをならべるためのパネル（Panel）
        
        statusPanel = new JPanel(new GridLayout(1, 9, 10, 0)); // ステータスをひょうじするパネル（Panel）

        //プレイヤー４人のHPバーを表示する
        for (int i = 0; i < 4; i++) {
            playerHpBars[i] = new JProgressBar(0, 100); // 初期値は100に設定
            playerHpBars[i].setStringPainted(true);
            playerHpBars[i].setForeground(new Color(34,139,34)); // HPバーの色を設定
            playerHpBars[i].setString("Player " + (i + 1)); // 初期の文字列を設定
            statusPanel.add(playerHpBars[i]);
        }

        //敵５体のHPバーを表示する
        for (int i = 0; i < 5; i++) {
            enemyHpBars[i] = new JProgressBar(0, 100); // 初期値は100に設定
            enemyHpBars[i].setValue(100); // 初期値は100に設定
            enemyHpBars[i].setStringPainted(true);
            enemyHpBars[i].setForeground(new Color(139,0,0)); // HPバーの色を設定
            enemyHpBars[i].setString("Enemy " + (i + 1)); // 初期の文字列を設定
            statusPanel.add(enemyHpBars[i]);
        }

        logTextArea = new JTextArea(8, 30);
        logTextArea.setEditable(false); // プレイヤーがちょくせつもじにゅうりょくできないようにする
        JScrollPane scrollPane = new JScrollPane(logTextArea); // スクロール（Scroll）できるようにする
        
        skillButton = new JButton("技(SKILL)");
        defenseButton = new JButton("防御(DEFENSE)");
        itemButton = new JButton("アイテム(ITEM)");
        dictionaryButton = new JButton("技辞典(SKILL DICTIONARY)");

        bottomPanel.add(scrollPane, BorderLayout.CENTER); // ログテキストエリアをしたがわのしたにはいち 
        bottomPanel.add(statusPanel, BorderLayout.NORTH); // ステータスパネルをしたがわのうえにはいち
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // ぶひん（Parts）をメインウィンドウに追加
        panel.add(backgroundLabel, BorderLayout.CENTER); // 背景を真ん中に配置
        panel.add(bottomPanel, BorderLayout.SOUTH);       // 操作エリアを下側に配置
        buttonPanel.add(skillButton); // スキルボタンを下の左側に配置
        buttonPanel.add(defenseButton); // 防御ボタンを下の左側に配置
        buttonPanel.add(itemButton); // アイテムボタンを下の左側に配置
        buttonPanel.add(dictionaryButton);//技辞典ボタンをアイテムボタンの右に配置する

        // ★ スキルボタンをおしたときのしょりをついか
        skillButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                player.guardFlg = 0; // ガードフラグをリセット

                // ★ 3列グリッド（召喚士は「召喚」ボタンのみ）のダイアログで技を選ぶ
                Skill selectedSkill = showSkillSelectDialog(player);

                // ×ボタンを押したらウィンドウごと閉じる
                if (selectedSkill == null) return;

                String sName = selectedSkill.getName();
                String sType = selectedSkill.getType();

                // 召喚とお金を投げる以外はここで技名ログを出す
                if (!sType.equals("召喚") && !sName.contains("お金を投げる")) {
                    logTextArea.append(player.getName() + " は " + sName + " を使った！ (" + player.getName() + " used " + sName + "!)\n");
                }

                // 1. お金を投げる（盗賊）
                if (sName.contains("お金を投げる")) {
                    int throwAmount = 0;
                    while (true) {
                        String input = JOptionPane.showInputDialog(
                            BattleGame.this,
                            "いくら投げますか？（現在の所持金: " + gold + "コイン）\nHow many coins to throw? (Current Gold: " + gold + ")",
                            "お金を投げる (Coin Toss)",
                            JOptionPane.QUESTION_MESSAGE
                        );
                        if (input == null) return; // キャンセル時はターンを進めない
                        try {
                            throwAmount = Integer.parseInt(input.trim());
                            if (throwAmount <= 0) {
                                JOptionPane.showMessageDialog(BattleGame.this, "1以上の半角数字を入力してください！ (Enter a number of 1 or more!)");
                                continue;
                            }
                            break;
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(BattleGame.this, "半角数字を入力してください！ (Please enter a valid number!)");
                        }
                    }

                    logTextArea.append(player.getName() + " は " + sName + " を使った！ (" + player.getName() + " used " + sName + "!)\n");

                    if (throwAmount > gold) {
                        // 所持金オーバー：見栄がバレて敵が回復する！
                        logTextArea.append(throwAmount + "コイン投げようとしたが、お金が足りず見栄がバレた！ (Not enough coins! The bluff failed!)\n");
                        for (Enemy enemyInside : enemyParty) {
                            if (enemyInside.isAlive()) {
                                int heal = Math.min(throwAmount, Math.max(15, (int)(enemyInside.getMaxHp() * 0.3)));
                                enemyInside.hp = Math.min(enemyInside.getMaxHp(), enemyInside.hp + heal);
                                showPopupText("+" + heal, Color.GREEN, enemyImageLabels[enemyParty.indexOf(enemyInside)]);
                                logTextArea.append(enemyInside.getName() + " は大笑いしてHPが " + heal + " 回復した！ (" + enemyInside.getName() + " laughed and recovered " + heal + " HP!)\n");
                            }
                        }
                    } else {
                        // 所持金以内：お金を消費して先頭の敵に大ダメージ
                        gold -= throwAmount;
                        Enemy aliveEnemy = null;
                        for (Enemy enemyInside : enemyParty) {
                            if (enemyInside.isAlive()) {
                                aliveEnemy = enemyInside;
                                break;
                            }
                        }
                        if (aliveEnemy != null) {
                            int damage = Math.max(1, (int)(throwAmount * 1.5));
                            aliveEnemy.hp = Math.max(0, aliveEnemy.hp - damage);
                            showPopupText("-" + damage, Color.ORANGE, enemyImageLabels[enemyParty.indexOf(aliveEnemy)]);
                            logTextArea.append(throwAmount + "コインを投げつけ、" + aliveEnemy.getName() + " に " + damage + " のダメージ！ (Threw " + throwAmount + " coins for " + damage + " DMG to " + aliveEnemy.getName() + "!)\n");
                            if (!aliveEnemy.isAlive()) {
                                logTextArea.append(aliveEnemy.getName() + " をたおした！ (Defeated " + aliveEnemy.getName() + "!)\n");
                                enemyImageLabels[enemyParty.indexOf(aliveEnemy)].setEnabled(false);
                                int getCoin = calculateBonusCoin(aliveEnemy.getDropCoin());
                                gold += getCoin;
                                logTextArea.append(getCoin + "コインを手に入れた！ (Got " + getCoin + " Coins!)\n");
                                player.setExp(player.getExp() + aliveEnemy.getRewardExp());
                                battleExpPool += aliveEnemy.getRewardExp();
                                lastAttacker = player;
                            }
                        }
                    }

                // 2. カウンター（勇者・騎士）
                } else if (sType.equals("カウンター") || sName.contains("カウンター")) {
                    double mult = (selectedSkill.getMultiplier() > 0) ? selectedSkill.getMultiplier() : 0.8;
                    player.setCounterMultiplier(mult);
                    logTextArea.append(player.getName() + " は反撃の構えをとった！ (" + player.getName() + " took a counter stance!)\n");
                    showPopupText("COUNTER!", Color.CYAN, playerImageLabels[currentPlayerIndex]);

                // 3. 魔法攻撃（単体魔法・全体魔法・精霊の魔法すべて対応）
                } else if (sType.equals("魔法") || sName.contains("魔法")) {
                    boolean isAllTarget = (selectedSkill.getMultiplier() <= 0.5 && !sName.contains("岩"))
                                       || (sName.contains("岩") && selectedSkill.getMultiplier() <= 0.5);
                    double rockBonus = sName.contains("岩") ? 1.3 : 1.0;

                    if (isAllTarget) {
                        for (Enemy enemyInside : enemyParty) {
                            if (enemyInside.isAlive()) {
                                int damage = Math.max(1, (int)(player.getMgc() * selectedSkill.getMultiplier() * rockBonus));
                                enemyInside.hp = Math.max(0, enemyInside.hp - damage);
                                showPopupText("-" + damage, Color.RED, enemyImageLabels[enemyParty.indexOf(enemyInside)]);
                                logTextArea.append(player.getName() + " の魔法！ " + enemyInside.getName() + " に " + damage + " のダメージ！ (Magic! " + damage + " DMG to " + enemyInside.getName() + "!)\n");
                                if (enemyInside.isAlive()) {
                                    applyMagicEffect(sName, player, enemyInside);
                                } else {
                                    logTextArea.append(enemyInside.getName() + " をたおした！ (Defeated " + enemyInside.getName() + "!)\n");
                                    enemyImageLabels[enemyParty.indexOf(enemyInside)].setEnabled(false);
                                    int getCoin = calculateBonusCoin(enemyInside.getDropCoin());
                                    gold += getCoin;
                                    logTextArea.append(getCoin + "コインを手に入れた！ (Got " + getCoin + " Coins!)\n");
                                    battleExpPool += enemyInside.getRewardExp();
                                    lastAttacker = player;
                                }
                            }
                        }
                    } else {
                        Enemy aliveEnemy = null;
                        for (Enemy enemyInside : enemyParty) {
                            if (enemyInside.isAlive()) {
                                aliveEnemy = enemyInside;
                                break;
                            }
                        }
                        if (aliveEnemy != null) {
                            int damage = Math.max(1, (int)(player.getMgc() * selectedSkill.getMultiplier() * rockBonus));
                            aliveEnemy.hp = Math.max(0, aliveEnemy.hp - damage);
                            showPopupText("-" + damage, Color.RED, enemyImageLabels[enemyParty.indexOf(aliveEnemy)]);
                            logTextArea.append(player.getName() + " の魔法！ " + aliveEnemy.getName() + " に " + damage + " のダメージ！ (Magic! " + damage + " DMG to " + aliveEnemy.getName() + "!)\n");
                            if (aliveEnemy.isAlive()) {
                                applyMagicEffect(sName, player, aliveEnemy);
                            } else {
                                logTextArea.append(aliveEnemy.getName() + " をたおした！ (Defeated " + aliveEnemy.getName() + "!)\n");
                                enemyImageLabels[enemyParty.indexOf(aliveEnemy)].setEnabled(false);
                                int getCoin = calculateBonusCoin(aliveEnemy.getDropCoin());
                                gold += getCoin;
                                logTextArea.append(getCoin + "コインを手に入れた！ (Got " + getCoin + " Coins!)\n");
                                player.setExp(player.getExp() + aliveEnemy.getRewardExp());
                                battleExpPool += aliveEnemy.getRewardExp();
                                lastAttacker = player;
                            }
                        }
                    }

                // 4. 単体物理攻撃（斬る・体当たり・精霊の物理技など）
                } else if (sType.equals("単体攻撃") || sType.equals("斬る") || sType.equals("物理")) {
                    Enemy aliveEnemy = null;
                    for (Enemy enemyInside : enemyParty) {
                        if (enemyInside.isAlive()) {
                            aliveEnemy = enemyInside;
                            break;
                        }
                    }
                    if (aliveEnemy != null) {
                        int damage = Math.max(1, (int)(player.getAtk() * selectedSkill.getMultiplier()));
                        aliveEnemy.hp = Math.max(0, aliveEnemy.hp - damage);
                        showPopupText("-" + damage, Color.RED, enemyImageLabels[enemyParty.indexOf(aliveEnemy)]);
                        logTextArea.append(player.getName() + " の攻撃！ " + aliveEnemy.getName() + " に " + damage + " のダメージ！ (Attack! " + damage + " DMG to " + aliveEnemy.getName() + "!)\n");
                        if (!aliveEnemy.isAlive()) {
                            logTextArea.append(aliveEnemy.getName() + " をたおした！ (Defeated " + aliveEnemy.getName() + "!)\n");
                            enemyImageLabels[enemyParty.indexOf(aliveEnemy)].setEnabled(false);
                            int getCoin = calculateBonusCoin(aliveEnemy.getDropCoin());
                            gold += getCoin;
                            logTextArea.append(getCoin + "コインを手に入れた！ (Got " + getCoin + " Coins!)\n");
                            player.setExp(player.getExp() + aliveEnemy.getRewardExp());
                            battleExpPool += aliveEnemy.getRewardExp();
                            lastAttacker = player;
                        }
                    }

                // 5. 全体攻撃
                } else if (sType.equals("全体攻撃")) {
                    for (Enemy enemyInside : enemyParty) {
                        if (enemyInside.isAlive()) {
                            int damage = Math.max(1, (int)(player.getMgc() * selectedSkill.getMultiplier()));
                            enemyInside.hp = Math.max(0, enemyInside.hp - damage);
                            showPopupText("-" + damage, Color.RED, enemyImageLabels[enemyParty.indexOf(enemyInside)]);
                            logTextArea.append(player.getName() + " の攻撃！ " + enemyInside.getName() + " に " + damage + " のダメージ！ (Area Attack! " + damage + " DMG to " + enemyInside.getName() + "!)\n");
                            if (!enemyInside.isAlive()) {
                                logTextArea.append(enemyInside.getName() + " をたおした！ (Defeated " + enemyInside.getName() + "!)\n");
                                enemyImageLabels[enemyParty.indexOf(enemyInside)].setEnabled(false);
                                int getCoin = calculateBonusCoin(enemyInside.getDropCoin());
                                gold += getCoin;
                                logTextArea.append(getCoin + "コインを手に入れた！ (Got " + getCoin + " Coins!)\n");
                                battleExpPool += enemyInside.getRewardExp();
                                lastAttacker = player;
                            }
                        }
                    }

                // 6. 単体回復（HPとMGCの両方を参照）
                } else if (sType.equals("単体回復") || sName.equals("単回復")) {
                    String[] partyNames = new String[party.size()];
                    for (int i = 0; i < party.size(); i++) {
                        partyNames[i] = party.get(i).getName() + " (HP: " + party.get(i).getHp() + "/" + party.get(i).getMaxHp() + ")";
                    }

                    int targetChoice = JOptionPane.showOptionDialog(
                        BattleGame.this,
                        "誰を回復する？ (Who do you want to heal?)",
                        "回復対象の選択 (Select Heal Target)",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        partyNames,
                        partyNames[currentPlayerIndex]
                    );

                    if (targetChoice == JOptionPane.CLOSED_OPTION) return;

                    Player targetPlayer = party.get(targetChoice);
                    if (targetPlayer.isAlive()) {
                        int healAmount = Math.max(1, (int)((player.getMaxHp() * 0.25 + player.getMgc() * 0.8) * selectedSkill.getMultiplier()));
                        targetPlayer.hp = Math.min(targetPlayer.getMaxHp(), targetPlayer.hp + healAmount);
                        showPopupText("+" + healAmount, Color.GREEN, playerImageLabels[targetChoice]);
                        logTextArea.append(player.getName() + " は " + targetPlayer.getName() + " を " + healAmount + " 回復した！ (Healed " + targetPlayer.getName() + " for " + healAmount + " HP!)\n");
                    } else {
                        logTextArea.append(targetPlayer.getName() + " はたおれているため回復できない！ (" + targetPlayer.getName() + " is fallen and cannot be healed!)\n");
                    }

                // 7. 全体回復（HPとMGCの両方を参照）
                } else if (sType.equals("全体回復") || sName.equals("全回復")) {
                    for (Player member : party) {
                        if (member.isAlive()) {
                            int healAmount = Math.max(1, (int)((player.getMaxHp() * 0.25 + player.getMgc() * 0.8) * selectedSkill.getMultiplier()));
                            member.hp = Math.min(member.getMaxHp(), member.hp + healAmount);
                            showPopupText("+" + healAmount, Color.GREEN, playerImageLabels[party.indexOf(member)]);
                            logTextArea.append(member.getName() + " のHPを " + healAmount + " 回復した！ (" + member.getName() + " recovered " + healAmount + " HP!)\n");
                        }
                    }

                // 8. お祓い（回復術師：デバフ・状態異常解除のみ）
                } else if (sName.contains("お祓い")) {
                    String[] partyNames = new String[party.size()];
                    for (int i = 0; i < party.size(); i++) {
                        partyNames[i] = party.get(i).getName();
                    }

                    int targetChoice = JOptionPane.showOptionDialog(
                        BattleGame.this,
                        "誰をお祓いする？ (Who do you want to purify?)",
                        "お祓い対象の選択 (Select Purify Target)",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        partyNames,
                        partyNames[currentPlayerIndex]
                    );

                    if (targetChoice == JOptionPane.CLOSED_OPTION) return;

                    Player targetPlayer = party.get(targetChoice);
                    if (targetPlayer.isAlive()) {
                        boolean cured = targetPlayer.cleanseDebuffs();
                        showPopupText("PURIFY!", Color.WHITE, playerImageLabels[targetChoice]);
                        if (cured) {
                            logTextArea.append(targetPlayer.getName() + " の悪い状態がすべて祓われた！ (" + targetPlayer.getName() + "'s debuffs were purified!)\n");
                        } else {
                            logTextArea.append(targetPlayer.getName() + " を清めた！（悪い状態はなかった） (Purified " + targetPlayer.getName() + ", no debuffs found.)\n");
                        }
                    } else {
                        logTextArea.append(targetPlayer.getName() + " はたおれている！ (" + targetPlayer.getName() + " is fallen!)\n");
                    }

                // 9. 単即行動（祈祷師：選択した味方を次に行動させる）
                } else if (sName.contains("単即行動")) {
                    String[] partyNames = new String[party.size()];
                    for (int i = 0; i < party.size(); i++) {
                        partyNames[i] = party.get(i).getName() + " (HP: " + party.get(i).getHp() + "/" + party.get(i).getMaxHp() + ")";
                    }

                    int targetChoice = JOptionPane.showOptionDialog(
                        BattleGame.this,
                        "誰をすぐに行動させる？ (Who should act immediately?)",
                        "単即行動の対象選択 (Select Quick Act Target)",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        partyNames,
                        partyNames[0]
                    );

                    if (targetChoice == JOptionPane.CLOSED_OPTION) return;

                    Player targetPlayer = party.get(targetChoice);
                    if (targetPlayer.isAlive() && targetPlayer.getHp() > 0) {
                        int repeatCount = hasOhnusa(player) ? 2 : 1;
                        if (repeatCount == 2) {
                            logTextArea.append("大幣の力で " + sName + " が2回発動！ " + targetPlayer.getName() + " は2回連続で行動できる！ (Ohnusa triggered twice! " + targetPlayer.getName() + " acts twice!)\n");
                        } else {
                            logTextArea.append(targetPlayer.getName() + " の行動順が早まった！ (" + targetPlayer.getName() + "'s turn was hastened!)\n");
                        }
                        showPopupText("QUICK ACT!", Color.YELLOW, playerImageLabels[targetChoice]);
                        resumeAfterBonusIndex = currentPlayerIndex;
                        bonusActionPlayerIndex = targetChoice;
                        bonusActionCount = repeatCount;
                    } else {
                        logTextArea.append(targetPlayer.getName() + " はたおれているため行動できない！ (" + targetPlayer.getName() + " is fallen and cannot act!)\n");
                    }

                // 10. 受下バフ（単受下・全受下）
                } else if (sName.contains("受下")) {
                    int repeatCount = hasOhnusa(player) ? 2 : 1;
                    double cutRate = 0.25;

                    if (sName.startsWith("全")) {
                        if (repeatCount == 2) {
                            logTextArea.append("大幣の力で " + sName + " が2回発動した！ (Ohnusa triggered " + sName + " twice!)\n");
                        }
                        for (int i = 0; i < party.size(); i++) {
                            Player member = party.get(i);
                            if (member.isAlive()) {
                                for (int r = 0; r < repeatCount; r++) {
                                    member.applyDamageCut(cutRate, 3);
                                }
                                showPopupText("DMG CUT!", Color.CYAN, playerImageLabels[i]);
                            }
                        }
                        logTextArea.append("味方全体の受けるダメージが軽減された！ (Party's incoming damage was reduced!)\n");
                    } else {
                        String[] partyNames = new String[party.size()];
                        for (int i = 0; i < party.size(); i++) {
                            partyNames[i] = party.get(i).getName();
                        }
                        int targetChoice = JOptionPane.showOptionDialog(
                            BattleGame.this,
                            "誰の受けるダメージを下げる？ (Reduce incoming damage for whom?)",
                            "ダメージ軽減の対象選択 (Select Defense Buff Target)",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            partyNames,
                            partyNames[currentPlayerIndex]
                        );
                        if (targetChoice == JOptionPane.CLOSED_OPTION) return;

                        Player targetPlayer = party.get(targetChoice);
                        if (targetPlayer.isAlive()) {
                            if (repeatCount == 2) {
                                logTextArea.append("大幣の力で " + sName + " が2回発動した！ (Ohnusa triggered " + sName + " twice!)\n");
                            }
                            for (int r = 0; r < repeatCount; r++) {
                                targetPlayer.applyDamageCut(cutRate, 3);
                            }
                            showPopupText("DMG CUT!", Color.CYAN, playerImageLabels[targetChoice]);
                            logTextArea.append(targetPlayer.getName() + " の受けるダメージが軽減された！ (" + targetPlayer.getName() + "'s incoming damage was reduced!)\n");
                        }
                    }

                // 11. 攻撃力・魔力バフ（単攻上・全攻上・単魔上・全魔上）
                } else if (sType.equals("単体バフ") || sType.equals("補助") || sName.contains("攻上") || sName.contains("魔上")) {
                    boolean isMagicBuff = sName.contains("魔");
                    boolean isAllTarget = sName.startsWith("全");
                    int repeatCount = hasOhnusa(player) ? 2 : 1;
                    double rate = Math.max(0.3, selectedSkill.getMultiplier() - 1.0);
                    int baseBuff = (int)(player.getMgc() * rate);

                    if (isAllTarget) {
                        if (repeatCount == 2) {
                            logTextArea.append("大幣の力で " + sName + " が2回発動した！ (Ohnusa triggered " + sName + " twice!)\n");
                        }
                        for (int i = 0; i < party.size(); i++) {
                            Player member = party.get(i);
                            if (member.isAlive()) {
                                for (int r = 0; r < repeatCount; r++) {
                                    if (isMagicBuff) {
                                        if (member.getMgcBuffCount() >= Player.MAX_BUFF_STACK) break;
                                        int added = member.addMgcBuff(baseBuff);
                                        showPopupText("MGC+" + added, Color.BLUE, playerImageLabels[i], r * 25);
                                    } else {
                                        if (member.getAtkBuffCount() >= Player.MAX_BUFF_STACK) break;
                                        int added = member.addAtkBuff(baseBuff);
                                        showPopupText("ATK+" + added, Color.BLUE, playerImageLabels[i], r * 25);
                                    }
                                }
                            }
                        }
                        logTextArea.append("味方全体の" + (isMagicBuff ? "魔力" : "攻撃力") + "が上がった！ (Party's " + (isMagicBuff ? "MGC" : "ATK") + " increased!)\n");
                    } else {
                        String[] partyNames = new String[party.size()];
                        for (int i = 0; i < party.size(); i++) {
                            if (isMagicBuff) {
                                partyNames[i] = party.get(i).getName() + " (MGC: " + party.get(i).getMgc() + ")";
                            } else {
                                partyNames[i] = party.get(i).getName() + " (ATK: " + party.get(i).getAtk() + ")";
                            }
                        }

                        int targetChoice = JOptionPane.showOptionDialog(
                            BattleGame.this,
                            "誰にバフをかける？ (Who do you want to buff?)",
                            "バフ対象の選択 (Select Buff Target)",
                            JOptionPane.DEFAULT_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            partyNames,
                            partyNames[currentPlayerIndex]
                        );

                        if (targetChoice == JOptionPane.CLOSED_OPTION) return;

                        Player targetPlayer = party.get(targetChoice);
                        if (targetPlayer.isAlive()) {
                            if (repeatCount == 2) {
                                logTextArea.append("大幣の力で " + sName + " が2回発動した！ (Ohnusa triggered " + sName + " twice!)\n");
                            }
                            for (int r = 0; r < repeatCount; r++) {
                                if (isMagicBuff) {
                                    if (targetPlayer.getMgcBuffCount() >= Player.MAX_BUFF_STACK) {
                                        logTextArea.append(targetPlayer.getName() + " の魔力バフはこれ以上上がらない！（上限10回） (Max MGC buff stacks reached: 10/10!)\n");
                                        break;
                                    }
                                    int added = targetPlayer.addMgcBuff(baseBuff);
                                    logTextArea.append(targetPlayer.getName() + " の魔力が " + targetPlayer.getMgc()
                                            + " に上がった！（" + targetPlayer.getMgcBuffCount() + "/10） (" + targetPlayer.getName() + "'s MGC rose to " + targetPlayer.getMgc() + "!)\n");
                                    showPopupText("MGC+" + added, Color.BLUE, playerImageLabels[targetChoice], r * 25);
                                } else {
                                    if (targetPlayer.getAtkBuffCount() >= Player.MAX_BUFF_STACK) {
                                        logTextArea.append(targetPlayer.getName() + " の攻撃力バフはこれ以上上がらない！（上限10回） (Max ATK buff stacks reached: 10/10!)\n");
                                        break;
                                    }
                                    int added = targetPlayer.addAtkBuff(baseBuff);
                                    logTextArea.append(targetPlayer.getName() + " の攻撃力が " + targetPlayer.getAtk()
                                            + " に上がった！（" + targetPlayer.getAtkBuffCount() + "/10） (" + targetPlayer.getName() + "'s ATK rose to " + targetPlayer.getAtk() + "!)\n");
                                    showPopupText("ATK+" + added, Color.BLUE, playerImageLabels[targetChoice], r * 25);
                                }
                            }
                        } else {
                            logTextArea.append(targetPlayer.getName() + " はたおれているためバフをかけられない！ (" + targetPlayer.getName() + " is fallen and cannot be buffed!)\n");
                        }
                    }

                // 11.5 デバフ技（単攻下・全攻下・単魔下・全魔下・単受上・全受上・行動不能）
                } else if (sType.equals("単体デバフ") || sType.equals("全体デバフ")
                        || sName.contains("攻下") || sName.contains("魔下") || sName.contains("受上") || sName.contains("行動不能")) {
                    boolean isAllTarget = sType.equals("全体デバフ") || sName.startsWith("全");
                    int repeatCount = hasOhnusa(player) ? 2 : 1;

                    if (repeatCount == 2) {
                        logTextArea.append("大幣の力で " + sName + " が2回発動した！ (Ohnusa triggered " + sName + " twice!)\n");
                    }

                    java.util.List<Enemy> targets = new java.util.ArrayList<>();
                    for (Enemy enemyInside : enemyParty) {
                        if (enemyInside.isAlive()) {
                            targets.add(enemyInside);
                            if (!isAllTarget) break;
                        }
                    }

                    for (Enemy targetEnemy : targets) {
                        int eIdx = enemyParty.indexOf(targetEnemy);
                        for (int r = 0; r < repeatCount; r++) {
                            if (sName.contains("攻下")) {
                                targetEnemy.applyAtkDown(3);
                                showPopupText("ATK↓", Color.MAGENTA, enemyImageLabels[eIdx], r * 25);
                                logTextArea.append(targetEnemy.getName() + " の攻撃力が下がった！ (" + targetEnemy.getName() + "'s ATK decreased!)\n");
                            } else if (sName.contains("魔下")) {
                                targetEnemy.applyMgcDown(3);
                                showPopupText("MGC↓", Color.MAGENTA, enemyImageLabels[eIdx], r * 25);
                                logTextArea.append(targetEnemy.getName() + " の魔力が下がった！ (" + targetEnemy.getName() + "'s MGC decreased!)\n");
                            } else if (sName.contains("受上")) {
                                targetEnemy.applyDamageUp(3);
                                showPopupText("DMG TAKEN↑", Color.MAGENTA, enemyImageLabels[eIdx], r * 25);
                                logTextArea.append(targetEnemy.getName() + " の受けるダメージが増えた！ (" + targetEnemy.getName() + " takes increased damage!)\n");
                            } else if (sName.contains("行動不能")) {
                                targetEnemy.setFrozen(true);
                                showPopupText("STUN!", Color.MAGENTA, enemyImageLabels[eIdx], r * 25);
                                logTextArea.append(targetEnemy.getName() + " は行動不能になった！ (" + targetEnemy.getName() + " was stunned!)\n");
                            }
                        }
                    }

                // 12. かばう
                } else if (sType.equals("かばう")) {
                    coveringPlayer = player;
                    logTextArea.append(player.getName() + " は仲間をかばった！ (" + player.getName() + " is covering allies!)\n");
                    showPopupText("COVER!", Color.BLUE, playerImageLabels[currentPlayerIndex]);

                // 13. 召喚
                } else if (sType.equals("召喚")) {
                    List<Skill> summonSkills = new ArrayList<>();
                    for (Skill s : player.getSkills()) {
                        if (s.getType().equals("召喚")) {
                            summonSkills.add(s);
                        }
                    }

                    Skill chosenSummon = showSpiritSelectDialog(player, summonSkills);
                    if (chosenSummon == null) return;

                    player.hp -= chosenSummon.getHpCost();
                    player.toransformToSpirit(chosenSummon);
                    showPopupText("-" + chosenSummon.getHpCost(), Color.MAGENTA, playerImageLabels[currentPlayerIndex]);
                    logTextArea.append(player.getOriginalName() + " は " + chosenSummon.getName() + " を召喚した！ (" + player.getOriginalName() + " summoned " + chosenSummon.getName() + "!)\n");

                    if (chosenSummon.getImagePath() != null) {
                        java.io.File imgFile = new java.io.File(chosenSummon.getImagePath());
                        if (imgFile.exists()) {
                            ImageIcon spiritIcon = new ImageIcon(chosenSummon.getImagePath());
                            Image img = spiritIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                            playerImageLabels[currentPlayerIndex].setIcon(new ImageIcon(img));
                        } else {
                            System.out.println("画像ファイルが見つかりません: " + chosenSummon.getImagePath());
                        }
                    }
                }

                updateDisplay();
                updatePlayerVisuals();

                // 2. エネミーがたおれたかチェック
                java.util.List<Enemy> aliveEnemies = new java.util.ArrayList<>();
                for (Enemy enemyInside : enemyParty) {
                    if (enemyInside.isAlive()) {
                        aliveEnemies.add(enemyInside);
                    }
                }

                // 敵が全滅したときの処理
                if (aliveEnemies.isEmpty()) {
                    if (currentField.equals("PHOENIX")) {
                        logTextArea.append("伝説のフェニックスを討伐した！ (Defeated the Legendary Phoenix!)\n");

                        Item feather = new ReviveItem(5, "フェニックスの羽", 0, "蘇生", 50, "hane.png");
                        if (addItemToBox(feather)) {
                            logTextArea.append("【ドロップ】フェニックスの羽 を手に入れた！ ([DROP] Got Phoenix Feather!)\n");
                            JOptionPane.showMessageDialog(BattleGame.this, "フェニックスが「フェニックスの羽」をドロップした！\n(Phoenix dropped a Phoenix Feather!)");
                        } else {
                            logTextArea.append("フェニックスの羽 をドロップしたが、アイテムボックスがいっぱいで持てなかった！ (Phoenix Feather dropped, but inventory is full!)\n");
                        }

                        distributeBattleExpAndLevelUp();
                        resetAllPartyBuffs();
                        GameSaveManager.savePartyData(currentSaveSlot, party);
                        GameSaveManager.updateGameData(currentSaveSlot, gold, new java.sql.Timestamp(System.currentTimeMillis()));
                        enemyCount = 1;
                        gameScreen(4);
                        return;
                    } else if (currentField.equals("SHOPMANAGER")) {
                        logTextArea.append("怒っている店長を倒した！ (Defeated the Angry Shop Manager!)\n");

                        // 装備テーブル EQNO=9 (APRON) を生成してドロップ！
                        Item apron = GameMasterManager.createEquipmentInstance(9, "Apron", 0);
                        if (addItemToBox(apron)) {
                            logTextArea.append("【ドロップ】店長のエプロン を手に入れた！ ([DROP] Got Shop Manager's Apron!)\n");
                            JOptionPane.showMessageDialog(BattleGame.this, "怒っている店長が「エプロン (APRON)」をドロップした！\n(The Shop Manager dropped an Apron!)");
                        } else {
                            logTextArea.append("エプロンをドロップしたが、アイテムボックスがいっぱいで持てなかった！ (Apron dropped, but inventory is full!)\n");
                        }

                        distributeBattleExpAndLevelUp();
                        resetAllPartyBuffs();
                        GameSaveManager.savePartyData(currentSaveSlot, party);
                        GameSaveManager.updateGameData(currentSaveSlot, gold, new java.sql.Timestamp(System.currentTimeMillis()));
                        enemyCount = 1;
                        gameScreen(4); // マップへ戻る
                        return;
                    } else if (currentField.equals("BOSS")) {
                        if (bossStage == 1) {
                            bossStage = 2;
                            logTextArea.append("ドラゴンを倒した！ (Defeated the Dragon!)\n魔王が現れた！ (The Demon King appeared!)\n");
                            spawnEnemy();
                            enemyIcon();
                            updateDisplay();
                            return;
                        } else {
                            logTextArea.append("魔王を倒した！ (Defeated the Demon King!)\n");
                            distributeBattleExpAndLevelUp();
                            resetAllPartyBuffs();
                            GameSaveManager.savePartyData(currentSaveSlot, party);
                            GameSaveManager.updateGameData(currentSaveSlot, gold, new java.sql.Timestamp(System.currentTimeMillis()));
                            bossStage = 1;
                            gameScreen(2);
                            return;
                        }
                    } else {
                        logTextArea.append("敵の群れを倒した！ (Defeated the enemy group!)\n");
                        if (enemyCount < 5) {
                            enemyCount++;
                            spawnEnemy();
                            enemyIcon();
                            updateDisplay();
                            return;
                        } else {
                            logTextArea.append("すべての魔物を倒した！ (Defeated all monsters!)\n");
                            distributeBattleExpAndLevelUp();
                            resetAllPartyBuffs();
                            GameSaveManager.savePartyData(currentSaveSlot, party);
                            GameSaveManager.updateGameData(currentSaveSlot, gold, new java.sql.Timestamp(System.currentTimeMillis()));
                            enemyCount = 1;
                            gameScreen(4);
                            return;
                        }
                    }
                }

                // 3. 次のプレイヤーにチェンジ
                boolean isEnemyTrun = switchNextPlayer();

                // 4. 敵のターン
                if (isEnemyTrun) {
                    startEnemyTurn();
                }
            }
        });

        //ガードボタンの追加
        defenseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                player.guardFlg = 0; // ガードフラグをリセット
                logTextArea.append(player.getName() + " はガードした！ (" + player.getName() + " is guarding!)\n");

                //ガードしたら、ダメージを受けないようにするためのフラグをたてる
                player.guard(); // プレイヤーのガードフラグをたてる
                guardFlg = 1; // ガードフラグをたてる
                updateDisplay();

                //チェンジする前に今のプレイヤーのインデックスを覚えておく
                int oldIndex = currentPlayerIndex;

                //３．次のプレイヤーにチェンジ
                switchNextPlayer();

                //４．敵のターン
                if (currentPlayerIndex <= oldIndex) {
                    startEnemyTurn();
                }
            }
        });

        //アイテムボタンの追加
        itemButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (enemyParty == null || enemyParty.isEmpty()) {
                    logTextArea.append("敵がいないためアイテムは使えません！ (Cannot use items outside of battle!)\n");
                    return;
                }
                player.guardFlg = 0;
                showItemBox(true); // 実際に使った時だけ useItemDuringBattle 内でターンが進む
            }
        });

        //技辞典ボタンの追加
        dictionaryButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                StringBuilder text = new StringBuilder();
                text.append("技辞典 (SKILL DICTIONARY)\n");
                text.append("=========================================\n\n");

                text.append("【斬る / 物理攻撃 (SLASH / PHYSICAL ATTACK)】\n");
                text.append("・敵一体に物理ダメージを与える（攻撃力(ATK) × 倍率）\n");
                text.append("・Deals physical damage to a single enemy (ATK × Multiplier).\n\n");

                text.append("【かばう (COVER)】\n");
                text.append("・敵の単体攻撃をすべて代わりに受け、被ダメージを0.25倍に軽減する\n");
                text.append("・Intercepts all single-target attacks and reduces damage to 0.25x.\n\n");

                text.append("【カウンター (COUNTER)】\n");
                text.append("・敵の単体攻撃を受けた直後に、攻撃力(ATK)×0.8で反撃する\n");
                text.append("・Counterattacks for 0.8x ATK after taking a single-target hit.\n\n");

                text.append("【魔法6種 - 単体 / 全体 (ELEMENTAL MAGIC)】\n");
                text.append("・魔力(MGC)依存の魔法攻撃（単体：×1.0 / 全体：×0.5）\n");
                text.append("・炎(Fire)：3ターン火傷 / 氷(Ice)：1ターン凍結 / 雷(Lightning)：攻下\n");
                text.append("・水(Water)：魔下 / 風(Wind)：全体回避UP / 岩(Rock)：威力1.3倍\n");
                text.append("・6 elemental spells with unique status effects (MGC-based).\n\n");

                text.append("【お金を投げる (COIN TOSS)】\n");
                text.append("・所持金を消費して敵一体に 金額×1.5 ダメージ\n");
                text.append("・Throws coins for 1.5x damage.\n\n");

                text.append("【召喚 (SUMMON)】\n");
                text.append("・HPを消費して精霊に変身し、精霊専用の強力な技を使う（戦闘後元に戻る）\n");
                text.append("・Consumes HP to transform into a spirit with unique skills.\n\n");

                text.append("【単体回復 / 全体回復 (HEAL / MASS HEAL)】\n");
                text.append("・味方一人、または全体のHPを回復する（最大HP×0.25 ＋ 魔力×0.8）×倍率\n");
                text.append("・Restores HP of one or all allies based on Max HP and MGC.\n\n");

                text.append("【お祓い (PURIFY / CLEANSE)】\n");
                text.append("・味方一人にかかっているデバフ・状態異常をすべて解除する\n");
                text.append("・Removes all debuffs and status ailments from one ally.\n\n");

                text.append("【単攻上 / 全攻上 (ATK BUFF)】\n");
                text.append("・味方一人、または全体の攻撃力(ATK)を上げる（上限10回まで累積）\n");
                text.append("・Increases ATK of one or all allies (Stacks up to 10 times).\n\n");

                text.append("【単魔上 / 全魔上 (MGC BUFF)】\n");
                text.append("・味方一人、または全体の魔力(MGC)を上げる（上限10回まで累積）\n");
                text.append("・Increases MGC of one or all allies (Stacks up to 10 times).\n\n");

                text.append("【単受下 / 全受下 (DEFENSE BUFF)】\n");
                text.append("・3ターンの間、受けるダメージを25%軽減する\n");
                text.append("・Reduces incoming damage by 25% for 3 turns.\n\n");

                text.append("【単攻下 / 全攻下 (ATK DEBUFF)】\n");
                text.append("・3ターンの間、敵の攻撃力(ATK)を下げる\n");
                text.append("・Lowers enemy ATK for 3 turns.\n\n");

                text.append("【単魔下 / 全魔下 (MGC DEBUFF)】\n");
                text.append("・3ターンの間、敵の魔力(MGC)を下げる\n");
                text.append("・Lowers enemy MGC for 3 turns.\n\n");

                text.append("【単受上 / 全受上 (VULNERABILITY DEBUFF)】\n");
                text.append("・3ターンの間、敵の受けるダメージを1.3倍に増やす\n");
                text.append("・Increases damage taken by enemies to 1.3x for 3 turns.\n\n");

                text.append("【行動不能 (STUN)】\n");
                text.append("・対象を1ターン行動不能にしてターンをスキップさせる\n");
                text.append("・Stuns the target for 1 turn, skipping their action.\n\n");

                text.append("【単即行動 (QUICK ACT)】\n");
                text.append("・選択した味方一人をすぐに行動させる（大幣装備時は2回連続！）\n");
                text.append("・Allows one selected ally to act immediately (Twice with Ohnusa!).\n\n");

                JTextArea dictionaryArea = new JTextArea(text.toString());
                dictionaryArea.setEditable(false);
                dictionaryArea.setFont(new Font("MS ゴシック", Font.PLAIN, 14));
                dictionaryArea.setCaretPosition(0);

                JScrollPane dictionaryScroll = new JScrollPane(dictionaryArea);
                dictionaryScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                dictionaryScroll.setPreferredSize(new Dimension(540, 380));

                JOptionPane.showMessageDialog(
                    BattleGame.this,
                    dictionaryScroll,
                    "技辞典 (SKILL DICTIONARY)",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        // ★ インスタンスをしょきか（Initialize）
        gameScreen(1);

        return panel;
    }

    //★全員のバフをリセットするメソッド
    private void resetAllPartyBuffs() {
        for (int i = 0; i < party.size(); i++) {
            Player member = party.get(i);
            member.resetBattleBuffs();
            // 精霊の姿になっていた場合に元の立ち絵アイコン（Character.icon）に戻す
            if (member.getIcon() != null && playerImageLabels != null && i < playerImageLabels.length && playerImageLabels[i] != null) {
                Image img = member.getIcon().getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                playerImageLabels[i].setIcon(new ImageIcon(img));
            }
        }
    }

    //技選択ダイアログ（3列グリッド表示 ＋ 召喚士は「召喚」ボタンのみ表示）全員に適用
    private Skill showSkillSelectDialog(Player currentActor) {
        final Skill[] selectedResult = {null};

        // 召喚士（まだ変身していない状態）なら「召喚」ボタン1つだけ表示
        if (currentActor.getName().contains("召喚士(SUMMONER)") && !currentActor.isSummoned()) {
            JDialog dialog = new JDialog(this, "技の選択", true);
            dialog.setSize(400, 170);
            dialog.setLocationRelativeTo(this);
            dialog.setLayout(new BorderLayout(10, 10));

            JLabel msgLabel = new JLabel("  " + currentActor.getName() + " はどうする？", JLabel.LEFT);
            msgLabel.setFont(new Font("MS ゴシック", Font.BOLD, 16));
            msgLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
            dialog.add(msgLabel, BorderLayout.NORTH);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
            JButton summonBtn = new JButton("召喚");
            summonBtn.setPreferredSize(new Dimension(180, 50));
            summonBtn.setFont(new Font("MS ゴシック", Font.BOLD, 18));
            summonBtn.setBackground(new Color(142, 68, 173));
            summonBtn.setForeground(Color.WHITE);
            summonBtn.setFocusPainted(false);

            summonBtn.addActionListener(e -> {
                // ダミーの「召喚」トリガー用Skillを返して、次の精霊選択へ進む
                selectedResult[0] = new Skill("召喚", 0.0, "召喚");
                dialog.dispose();
            });

            btnPanel.add(summonBtn);
            dialog.add(btnPanel, BorderLayout.CENTER);
            dialog.setVisible(true);
            return selectedResult[0];
        }

        // それ以外のキャラ（勇者・祈祷師・変身後の精霊など）：3列グリッドで並べる
        List<Skill> skills = currentActor.getSkills();
        JDialog dialog = new JDialog(this, "技の選択", true);
        int rows = (int) Math.ceil(skills.size() / 3.0);
        dialog.setSize(820, Math.max(230, 110 + rows * 70));
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel msgLabel = new JLabel("  " + currentActor.getName() + " はどうする？", JLabel.LEFT);
        msgLabel.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        msgLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        dialog.add(msgLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        for (Skill sk : skills) {
            JButton btn = new JButton(sk.getName());
            btn.setFont(new Font("MS ゴシック", Font.BOLD, 14));
            btn.setFocusPainted(false);
            btn.addActionListener(e -> {
                selectedResult[0] = sk;
                dialog.dispose();
            });
            gridPanel.add(btn);
        }

        dialog.add(gridPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
        return selectedResult[0];
    }

    //召喚士の「誰を召喚する？」ダイアログ（出せる／出せないを表示＆判定）
    private Skill showSpiritSelectDialog(Player summoner, List<Skill> summonSkills) {
        final Skill[] selectedSpirit = {null};

        JDialog dialog = new JDialog(this, "精霊召喚", true);
        dialog.setSize(700, 320);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel msgLabel = new JLabel(
            "  誰を召喚する？（現在 Lv." + summoner.getLevel() + " / HP: " + summoner.getHp() + "）",
            JLabel.LEFT
        );
        msgLabel.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        msgLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        dialog.add(msgLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 12, 12));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        for (Skill s : summonSkills) {
            int reqLv = s.getRequiredLevel();
            int hpCost = s.getHpCost();

            // 出せる条件：必要レベルに達していて、かつHPが消費量より多いこと
            boolean isLevelOk = summoner.getLevel() >= reqLv;
            boolean isHpOk = summoner.getHp() > hpCost;
            boolean canSummon = isLevelOk && isHpOk;

            String statusLabel;
            if (!isLevelOk) {
                statusLabel = "【出せない：Lv." + reqLv + "必要】";
            } else if (!isHpOk) {
                statusLabel = "【出せない：HP不足】";
            } else {
                statusLabel = "【出せる（召喚可能）】";
            }

            //ここの<html>はJava Swingの機能でレイアウトをきれいにしてくれる
            JButton btn = new JButton("<html><center>" + s.getName() + "<br>" +
                                      "消費HP:" + hpCost + " / 必要Lv." + reqLv + "<br>" +
                                      statusLabel + "</center></html>");
            btn.setFont(new Font("MS ゴシック", Font.BOLD, 13));
            btn.setFocusPainted(false);

            if (canSummon) {
                btn.setBackground(new Color(46, 204, 113)); // 緑色
                btn.setForeground(Color.WHITE);
                btn.addActionListener(e -> {
                    selectedSpirit[0] = s;
                    dialog.dispose();
                });
            } else {
                btn.setEnabled(false); // 出せない精霊はグレーアウトして押せないようにする
            }

            gridPanel.add(btn);
        }

        dialog.add(gridPanel, BorderLayout.CENTER);
        dialog.setVisible(true);
        return selectedSpirit[0];
    }

    //精霊が一回攻撃したら召喚士に戻るメソッド
    public void revertToSummoner(Player player, int index) {
        //名前やステータスを戻す
        player.setName(player.getOriginalName());
        player.setAtk(player.getOriginalAtk());
        player.setMaxHp(player.getOriginalMaxHp());
        player.setSkills(player.getOriginalSkills());
        player.setLevel(player.getOriginalLevel());

        //アイコンを戻す
        if (player.getOriginalImagePath() != null) {
            ImageIcon summonerIcon = new ImageIcon(player.getOriginalImagePath());
            Image img = summonerIcon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            playerImageLabels[index].setIcon(new ImageIcon(img));
        }

        //更新
        updateDisplay();
    }

    //戦闘終了時に経験値を均等分配し、まとめてレベルアップ判定を行うメソッド
    private void distributeBattleExpAndLevelUp() {
        if (battleExpPool <= 0) return;

        // 生きているパーティメンバーを集める
        List<Player> aliveMembers = new ArrayList<>();
        for (Player member : party) {
            if (member.isAlive()) {
                aliveMembers.add(member);
            }
        }

        if (!aliveMembers.isEmpty()) {
            int shareExp = battleExpPool / aliveMembers.size();     // 1人あたりの均等経験値
            int remainderExp = battleExpPool % aliveMembers.size(); // 割り切れなかった余り

            logTextArea.append("合計 " + battleExpPool + " EXPを獲得！（1人あたり " + shareExp + " EXP）\n");

            StringBuilder levelUpMessages = new StringBuilder();

            for (Player member : aliveMembers) {
                int gain = shareExp;
                // 余りがあり、かつトドメを刺した本人なら余りを加算
                if (remainderExp > 0 && member == lastAttacker) {
                    gain += remainderExp;
                    logTextArea.append(member.getName() + " はトドメボーナスでさらに +" + remainderExp + " EXP獲得！\n");
                }

                member.setExp(member.getExp() + gain);

                // レベルアップ判定（複数レベル一気に上がる場合も考慮して while にする）
                while (member.checkLevelUp()) {
                    levelUpMessages.append(member.getName())
                                   .append(" は Lv.")
                                   .append(member.getLevel())
                                   .append(" に上がった！\n");
                }
            }

            // レベルアップしたキャラがいればまとめて1回ダイアログで表示
            if (levelUpMessages.length() > 0) {
                JOptionPane.showMessageDialog(
                    BattleGame.this,
                    levelUpMessages.toString(),
                    "レベルアップ！",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        }

        // 次の戦闘に向けてリセット
        battleExpPool = 0;
        lastAttacker = null;
        updatePlayerVisuals();
        updateDisplay();
    }

    //セーブ選択画面のメソッド
    private JPanel createSaveSelectPanel() {
        saveSelectPanel = new JPanel(new BorderLayout());
        saveSelectPanel.setBackground(new Color(20, 20, 20)); // 背景色を黒に設定

        //上部にラベルを追加
        JLabel label = new JLabel("プレイするデータを選んでください(PLESE SELECT DATA)", JLabel.CENTER);
        label.setFont(new Font("MS ゴシック", Font.BOLD, 28));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0)); // 上下に余白を追加
        saveSelectPanel.add(label, BorderLayout.NORTH);

        //ボタンを一列に並べるコンテナ(10行1列、間隔10)
        saveSelectContainer = new JPanel(new GridLayout(10, 1, 0, 10));
        saveSelectContainer.setBackground(new Color(20, 20, 20)); // 背景色を黒に設定

        //スクロール可能にする
        JScrollPane scrollPane = new JScrollPane(saveSelectContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); // スクロールペインの境界線を削除
        scrollPane.getViewport().setBackground(new Color(20, 20, 20)); // スクロールペインの背景色を黒に設定
        
        saveSelectPanel.add(scrollPane, BorderLayout.CENTER);

        return saveSelectPanel;
    }

    // セーブ選択画面を開くたびにセーブデータを更新するメソッド
    private void updateSaveSelectPanel() {
        saveSelectContainer.removeAll(); // 既存のボタンを削除

        // ★ 1. データ件数に関わらず、最初から2列（横の隙間20px、縦の隙間12px）で表示する
        saveSelectContainer.setLayout(new GridLayout(6, 2, 20, 12));

        // データベースからデータをすべて取得
        List<SaveSlotInfo> slots = GameSaveManager.loadGameData();

        // データの数だけ行を作成する
        for (SaveSlotInfo slot : slots) {
            // ★ 2. セーブデータと削除ボタンの隙間を「0」にしてピッタリくっつける
            JPanel rowPanel = new JPanel(new BorderLayout(0, 0));
            rowPanel.setOpaque(false);
            rowPanel.setPreferredSize(new Dimension(560, 60));

            JButton slotButton = new JButton();
            slotButton.setFont(new Font("MS ゴシック", Font.PLAIN, 16));
            slotButton.setHorizontalAlignment(SwingConstants.LEFT);
            slotButton.setMargin(new Insets(10, 10, 10, 10));

            if (slot.isEmpty()) {
                // 空スロット(新規ゲーム)
                slotButton.setText("ファイル" + slot.getSvNo() + "：ーーNO DATAーー");
                slotButton.setForeground(Color.GRAY);
                slotButton.addActionListener(e -> {
                    createAndStartNewGame();
                });
                rowPanel.add(slotButton, BorderLayout.CENTER);
            } else {
                // データがあるスロット(ロードボタン ＋ 削除ボタン)
                String dateStr = slot.getSvDate().toString().substring(0, 19);
                String buttonText = String.format("ファイル%-2d 所持金 %-6dコイン %s", slot.getSvNo(), slot.getSvCoin(), dateStr);
                slotButton.setText(buttonText);
                slotButton.setForeground(Color.BLACK);
                slotButton.addActionListener(e -> {
                    loadGame(slot.getSvNo());
                });

                // 右側にピッタリくっつけて配置する赤い削除ボタン
                JButton deleteButton = new JButton("削除");
                deleteButton.setPreferredSize(new Dimension(70, 60));
                deleteButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
                deleteButton.setBackground(new Color(231, 76, 60)); // 赤色
                deleteButton.setForeground(Color.WHITE);
                deleteButton.setFocusPainted(false);

                deleteButton.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                            this,
                            "「ファイル" + slot.getSvNo() + "」を本当に削除しますか？\n（この操作は取り消せません）",
                            "セーブデータの削除確認",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

                    if (confirm == JOptionPane.YES_OPTION) {
                        boolean deleted = GameSaveManager.deleteSaveData(slot.getSvNo());
                        if (deleted) {
                            JOptionPane.showMessageDialog(this, "ファイル" + slot.getSvNo() + " を削除しました。");
                            updateSaveSelectPanel(); // 画面のリストを即座に再描画
                        } else {
                            JOptionPane.showMessageDialog(this, "削除に失敗しました。", "エラー", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });

                rowPanel.add(slotButton, BorderLayout.CENTER);
                rowPanel.add(deleteButton, BorderLayout.EAST);
            }

            saveSelectContainer.add(rowPanel);
        }

        // 新規作成ボタン（10個あるかどうかで表示を変える）
        String newBtnText = (slots.size() >= 10)
                            ? "＋新しく冒険を始める(既存データ上書き)"
                            : "＋新しく冒険を始める(新規データ作成)";
        JButton newGameButton = new JButton(newBtnText);
        newGameButton.setPreferredSize(new Dimension(560, 60));
        newGameButton.setFont(new Font("MS ゴシック", Font.BOLD, 18));
        newGameButton.setBackground(new Color(46, 204, 113)); // 緑色
        newGameButton.setForeground(Color.WHITE);
        newGameButton.setFocusPainted(false);

        newGameButton.addActionListener(e -> {
            createAndStartNewGame();
        });

        saveSelectContainer.add(newGameButton);

        //残りの枠(12枠-セーブデータ)を透明パネルで埋めて、大きさを均等にする
        int totalItems = slots.size() + 1;//セーブデータ+新規ボタン
        for (int i = totalItems; i < 12; i++) {
            JPanel emptySpace = new JPanel();
            emptySpace.setOpaque(false);//透明にする
            saveSelectContainer.add(emptySpace);
        }

        saveSelectContainer.revalidate();
        saveSelectContainer.repaint();
    }

    // ★★新規セーブデータを作成してゲームを始めるメソッド（最大10個制限付き）所持金デバッグはここ
    private void createAndStartNewGame() {
        int initialGold = 0; // 初期所持金
        List<SaveSlotInfo> slots = GameSaveManager.loadGameData();

        // 【パターンA】セーブデータが10個未満の場合：通常通り新規スロットを作成
        if (slots.size() < 10) {
            int newSvNo = GameSaveManager.createNewSaveData(initialGold);
            if (newSvNo != -1) {
                currentSaveSlot = newSvNo;
                gold = initialGold;
                System.out.println("新規データ（スロット " + newSvNo + "）で開始します。");
                choicePlayer();
            } else {
                JOptionPane.showMessageDialog(this, "新規データの作成に失敗しました。", "エラー", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        // 【パターンB】セーブデータが10個以上ある場合：上書きするスロットを選択させる
        String[] options = new String[slots.size()];
        for (int i = 0; i < slots.size(); i++) {
            SaveSlotInfo s = slots.get(i);
            String dateStr = s.getSvDate().toString().substring(0, 19);
            options[i] = String.format("ファイル%d （所持金: %d / %s）", s.getSvNo(), s.getSvCoin(), dateStr);
        }

        String selected = (String) JOptionPane.showInputDialog(
                this,
                "セーブデータが上限（10個）に達しています。\n上書きして新しく始めるファイルを選んでください：",
                "上書きするセーブデータの選択",
                JOptionPane.WARNING_MESSAGE,
                null,
                options,
                options[0]
        );

        // キャンセル（×ボタン含む）された場合は何もしない
        if (selected == null) {
            return;
        }

        // 選ばれた項目に対応するスロット番号を特定
        int targetSvNo = -1;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(selected)) {
                targetSvNo = slots.get(i).getSvNo();
                break;
            }
        }

        if (targetSvNo != -1) {
            // 最終確認ダイアログ
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "「ファイル" + targetSvNo + "」のデータを消去して、新しく始めますか？",
                    "上書き確認",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = GameSaveManager.overwriteSaveDataForNewGame(targetSvNo, initialGold);
                if (success) {
                    currentSaveSlot = targetSvNo;
                    gold = initialGold;
                    System.out.println("スロット " + targetSvNo + " を上書きして新規開始します。");
                    choicePlayer();
                } else {
                    JOptionPane.showMessageDialog(this, "データの上書き初期化に失敗しました。", "エラー", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    //ロードする処理
    private void loadGame(int svNo) {
        //選択されたスロット番号を保持する
        currentSaveSlot = svNo;

        //ロードの初期化処理
        System.out.println("ゲームをロードします。スロット番号: " + svNo);

        System.out.println("BattleGame側の現在の所持金: " + gold);

        //データベースからデータを取得する
        GameSaveManager.loadGameDataById(svNo); // ゲームデータをロードする

        //ロード時パーティが空もしくは４人そろっていない場合、初期パーティを作る
        if (party == null || party.size() < 4) {
            System.out.println("新しいデータのためキャラクター選択画面を開きます");
            choicePlayer();//パーティ選択画面に移動
            return;//選択が終わるまでマップ移動を中断するため
        }

        //4人分の画像を画面ラベルにセットする
        player = party.get(0);
        currentPlayerIndex = 0;
        for (int i = 0; i < party.size(); i++) {
            playerImageLabels[i].setIcon(party.get(i).getIcon());
        }

        //エネミーやマップの更新
        spawnEnemy();
        enemyIcon();
        updatePlayerVisuals();
        updateDisplay();

        gameScreen(4);//ロードしたらマップ画面に移動
    }

    //ロードずるときパーティを再構築するメソッド
    public static void setPartyMembers(List<SavePartyMember> dbPartyList) {
        party.clear(); // 既存のパーティをクリア

        //セーブデータにメンバーがいるかチェック
        if (dbPartyList == null || dbPartyList.isEmpty()) {
            System.out.println("セーブデータにパーティが存在しません");
            return;
        }
        
        

        for (SavePartyMember m : dbPartyList) {
            //PLNOからキャラクター名や画像を特定してPlayerオブジェクトを生成
            Player p = createPlayerByPlNo(m.getPlNo());
            if (p != null) {
                p.setLevel(m.getPlLevel());
                p.setHp(m.getPlHp());
                p.setMaxHp(m.getMaxHp());
                p.setAtk(m.getAtk());
                p.setMgc(m.getMgc());
                GameMasterManager.applyMasterDataToPlayer(p);

                //装備1・装備2の復元（DBには上昇後のステータスが保存されているためWithoutEffectを使用）
                if (m.getPlEq1() > 0) {
                    Item eq1 = GameMasterManager.createEquipmentByNo(m.getPlEq1());
                    p.setEquip1WithoutEffect((EquipmentItem) eq1);
                }

                if (m.getPlEq2() > 0) {
                    Item eq2 = GameMasterManager.createEquipmentByNo(m.getPlEq2());
                    p.setEquip2WithoutEffect((EquipmentItem) eq2);
                }

                party.add(p);
            }
        }

        System.out.println("パーティを読み込みました");
    }

    //PLNO(1~7)から対応するキャラクターを生成して返すメソッド
    public static Player createPlayerByPlNo(int plNo) {
        Player p = null;

        switch(plNo) {
            case 1:
                p = new Player("勇者(HERO)",60,20,20,"yuusya_game.png",0,1,0,10);
                break;
            case 2:
                p = new Player("魔法使い(WIZARD)",45,5,50,"mahoutsukai_man.png",0,1,0,10);
                break;
            case 3:
                p = new Player("騎士(KNIGHT)",65,30,5,"knight.png",0,1,0,10);
                break;
            case 4:
                p = new Player("盗賊(THIEF)",70,10,20,"dorobou_hokkamuri.png",0,1,0,10);
                break;
            case 5:
                p = new Player("召喚士(SUMMONER)",90,5,5,"mahoutsukai_necromancer.png",0,1,0,10);
                break;
            case 6:
                p = new Player("祈祷師(SHAMAN)",50,5,45,"oharai_kannushi.png",0,1,0,10);
                break;
            case 7:
                p = new Player("回復術師(HEALER)",45,5,50,"job_doctor_man.png",0,1,0,10);
                break;
            default:
                return null;
        }

        //スキルメソッドを呼んでセット
        setupSkillsForPlayer(p, p.getName());
        return p;
    }

    //キャラクターごとのスキルを再設定するメソッド
    public static void setupSkillsForPlayer(Player p,String name) {
        if (name.equals("勇者(HERO)")) {
            p.learnSkill("斬る(SLASH)",1.0,"単体攻撃");
            p.learnSkill("かばう(COVER)",0.25,"かばう");
        } else if (name.equals("魔法使い(WIZARD)")) {
            p.learnSkill("炎魔法(FIRE)",1.0,"全体攻撃");
        } else if (name.equals("騎士(KNIGHT)")) {
            p.learnSkill("斬る(SLASH)",1.0,"単体攻撃");
            p.learnSkill("かばう(COVER)",0.25,"かばう");
        } else if (name.equals("盗賊(THIEF)")) {
            p.learnSkill("斬る",1.0,"単体攻撃");
        } else if (name.equals("召喚士(SUMMONER)")) {
            Skill nurikabe = new Skill("弱い精霊",0.0,"召喚",15,1,"youkai_nurikabe.png",120,5,5);
            nurikabe.addSpiritSkill(new Skill("斬る(SLASH)",1.0,"単体攻撃"));
            nurikabe.addSpiritSkill(new Skill("かばう(COVER)",0.25,"かばう"));
            p.learnSkill(nurikabe);
        } else if (name.equals("祈祷師(SHAMAN)")) {
            p.learnSkill("攻撃力UP(ATK BUFF)",1.5,"単体バフ");
            p.learnSkill("魔力UP(MGC BUFF)",1.5,"単体バフ");
        } else if (name.equals("回復術師(HEALER)")) {
            p.learnSkill("回復(HEAL)",1.0,"単体回復");
            p.learnSkill("全体回復(MASS HEAL)",0.5,"全体回復");
        }
    }

    //タイトル画面のメソッド
    private JPanel createTitlePanel(){
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(20, 20, 20)); // 背景色を黒に設定

        JLabel titleLabel = new JLabel("Four Adventures Quest", JLabel.CENTER);
        titleLabel.setFont(new Font("MS　ゴシック",Font.BOLD,36));
        titleLabel.setForeground(Color.WHITE); // 白文字

        JButton startButton = new JButton("START");
        startButton.setFont(new Font("Arial",Font.PLAIN,24));

        //スタートボタンを押したらセーブデータ画面に移動する
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSaveSelectPanel(); // セーブ選択画面を更新
                cardLayout.show(mainPanel, "SAVE_SELECT");
            }
        });

        JPanel menu = new JPanel(new GridLayout(2,1,0,30));
        menu.setBackground(new Color(20, 20, 20));
        menu.add(titleLabel);
        menu.add(startButton);
        panel.add(menu);
        return panel;
    }

    //ゲームオーバーの画面のメソッド
    private JPanel createGameOverPanel(){
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(true);//画面が透けないようにする
        panel.setBackground(new Color(20, 20, 20)); // 背景色を黒に設定

        JLabel label = new JLabel("あなたのチームは力尽きた",JLabel.CENTER);
        label.setFont(new Font("MS　ゴシック",Font.BOLD,32));
        label.setForeground(Color.WHITE);

        JButton retryButton = new JButton("不屈の闘志で立ち上がる(RETRY)");
        JButton restartButton = new JButton("新しい旅を始める(RESTART)");
        JButton quitButton = new JButton("諦める(GIVE UP)");

        //不屈の闘志で立ち上がるボタンを押したら、負けたバトル画面に戻る
        retryButton.addActionListener(e -> {
            retryCount--;//リトライ回数を減らす
            if (retryCount <= 0) {
                retryButton.setEnabled(false);
                retryButton.setText("不屈の闘志も尽きた(CAN'T RETRY)");
            }
            //味方全員のHPを全回復する(alive状態に戻す)
            for (Player member : party) {
                member.hp = member.getMaxHp();
            }

            //味方全員のグレーアウトを解除する
            for (int i = 0; i < 4; i++) {
                playerImageLabels[i].setEnabled(true);
            }

            //メンバーのインデックスを最初のプレイヤーに戻す
            currentPlayerIndex = 0;
            player = party.get(0);

            //敵のスポーンをやり直す
            spawnEnemy();
            enemyIcon();
            //バトル画面に再度移動
            cardLayout.show(mainPanel, "BATTLE");
        });

        //新しい旅を始めるボタンを押したら、タイトル画面に戻る
        restartButton.addActionListener(e -> {
            //味方全員のHPを全回復する(alive状態に戻す)
            for (Player member : party) {
                member.hp = member.getMaxHp();
            }
            //メンバーのインデックスを最初のプレイヤーに戻す
            currentPlayerIndex = 0;
            player = party.get(0);

            //敵のスポーンをやり直す
            enemyCount = 1; //敵のカウントをリセット
            spawnEnemy();
            enemyIcon();
            //タイトル画面に戻る
            cardLayout.show(mainPanel, "TITLE");
        });

        //諦めるボタンを押したら、ウィンドウごと閉じる
        quitButton.addActionListener(e -> System.exit(0));

        //縦に並べる
        JPanel menu = new JPanel(new GridLayout(4,1,0,20));
        menu.setBackground(new Color(20, 20, 20));
        menu.add(label);
        menu.add(retryButton);
        menu.add(restartButton);
        menu.add(quitButton);
        panel.add(menu);

        return panel;
    }

    //ゲームクリアの画面のメソッド
    private JPanel createGameClearPanel(){
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);

        JLabel label1 = new JLabel("あなたのおかげで世界は平和になった",JLabel.CENTER);
        JLabel label2 = new JLabel("感謝",JLabel.CENTER);
        label1.setFont(new Font("MS ゴシック",Font.BOLD,28));
        label2.setFont(new Font("MS ゴシック",Font.BOLD,48));

        JButton continueButton = new JButton("まだ冒険を続ける？(CONTINUE)");
        JButton replayButton = new JButton("もう一回世界を救う？(PLAY AGAIN)");
        JButton endButton = new JButton("終わる(FINISH)");

        //まだ冒険を続けるボタンを押したら、マップ画面に戻る
        continueButton.addActionListener(e -> {     
            //味方全員のHPを全回復する(alive状態に戻す)
            for (Player member : party) {
                member.hp = member.getMaxHp();
            }
            //メンバーのインデックスを最初のプレイヤーに戻す
            currentPlayerIndex = 0;
            player = party.get(0);

            //敵のスポーンをやり直す
            enemyCount = 1; //敵のカウントをリセット
            bossStage = 1; //ボスステージをリセット

            //セーブする
            saveGame();
            spawnEnemy();
            enemyIcon();
            //タイトル画面に戻る
            cardLayout.show(mainPanel, "MAP");
            updateDisplay();
        });

        //もう一回世界を救うボタンを押したら、タイトル画面に戻る
        replayButton.addActionListener(e -> {
            //味方全員のHPを全回復する(alive状態に戻す)
            for (Player member : party) {
                member.hp = member.getMaxHp();
            }
            //メンバーのインデックスを最初のプレイヤーに戻す
            currentPlayerIndex = 0;
            player = party.get(0);

            //敵のスポーンをやり直す
            enemyCount = 1; //敵のカウントをリセット
            retryCount = 1; //リトライ回数をリセット
            spawnEnemy();
            enemyIcon();
            //バトル画面に再度移動
            cardLayout.show(mainPanel, "TITLE");
        });

        //終わるボタンを押したら、ウィンドウごと閉じる
        endButton.addActionListener(e -> System.exit(0));

        JPanel menu = new JPanel(new GridLayout(5,1,0,15));
        menu.setBackground(Color.WHITE);
        menu.add(label1);
        menu.add(label2);
        menu.add(continueButton);
        menu.add(replayButton);
        menu.add(endButton);
        panel.add(menu);

        return panel;
    }

    //ポップアップのメソッド(引数四つ)
    private void showPopupText (String text ,Color color ,JLabel targetLabel ,int offsetY) {
        if (targetLabel == null) return;

        String popupName;
        if (color.equals(Color.RED)) {
            popupName = "damage_popup";
        } else {
            popupName = "other_popup";
        }

        JLabel extingPopup = null;
        for (java.awt.Component comp : targetLabel.getComponents()) {
            if (comp instanceof JLabel && popupName.equals(comp.getName())) {
                extingPopup = (JLabel) comp;
                break;
            }
        }

        if (extingPopup != null && color.equals(Color.RED)) {
            String oldText = extingPopup.getText().replace("-","");
            String newText = text.replace("-","");

            int oldDamage = convertStringToInteger(oldText);
            int newDamage = convertStringToInteger(newText);

            extingPopup.setText("-" + (oldDamage + newDamage));
            
            targetLabel.revalidate();
            targetLabel.repaint();
            return;
        }

        //キャラクターのラベルの上に重ねる用のラベルを作る
        JLabel popupLabel = new JLabel(text, JLabel.CENTER);
        popupLabel.setName(popupName);
        popupLabel.setFont(new Font("MS　ゴシック", Font.BOLD, 28));//文字の大きさと太さ
        popupLabel.setForeground(color);

        //ポップアップの種類で表示する位置を変える
        int yPosition;
        if (color.equals(Color.RED)) {
            yPosition = 50;
        } else {
            yPosition = 15;
        }

        //表示する位置
        popupLabel.setBounds(0,yPosition, targetLabel.getWidth(), 40);
        targetLabel.add(popupLabel);

        //画面の再描写
        targetLabel.revalidate();
        targetLabel.repaint();

        //1.5秒(1500ミリ秒)後に自動で消去するタイマー
        javax.swing.Timer timer = new javax.swing.Timer(1500, e -> {
            targetLabel.remove(popupLabel);
            targetLabel.revalidate();
            targetLabel.repaint();
            
        });
        timer.setRepeats(false);
        timer.start();
    }

    //二個目のポップアップのメソッド(引数三つ)
    private void showPopupText (String text ,Color color ,JLabel targetLabel) {
        showPopupText(text, color, targetLabel, 0);
    }

    //敵のターンのメソッド
    private void startEnemyTurn() {
        logTextArea.append("敵のターンだ！ (Enemy Turn!)\n");

        //各プレイヤーが「このターンに何回ポップアップを出したか」を数えるカウンター
        int[] playerPopupCounts = new int[party.size()];

        // ★ 分裂などで新しく増えた敵を一時的に溜めるリスト（ループ中のエラー防止）
        java.util.List<Enemy> spawnedEnemies = new java.util.ArrayList<>();

        //敵パーティをループで回す
        for (Enemy enemyInside : enemyParty) {
            if (!enemyInside.isAlive()) continue;

            // ★氷魔法と行動不能の判定
            if (enemyInside.isFrozen()) {
                enemyInside.setFrozen(false);
                logTextArea.append(enemyInside.getName() + " は動けない！ (" + enemyInside.getName() + " cannot move!)\n");
                continue;
            }

            // 生きている味方だけをリストに集める
            java.util.List<Player> aliveMembers = new java.util.ArrayList<>();
            for (Player member : party) {
                if (member.isAlive() && member.getHp() > 0) {
                    aliveMembers.add(member);
                }
            }

            if (aliveMembers.isEmpty()) break;

            // ★ 隠れ布（camouflageTurns > 0）を使っている味方を除外したターゲットリスト
            java.util.List<Player> targetableMembers = new java.util.ArrayList<>();
            for (Player member : aliveMembers) {
                if (member.getCamouflageTurns() <= 0) {
                    targetableMembers.add(member);
                }
            }

            // ★ DBから読み込んだ敵スキルからランダムに1つ選択
            Skill chosenSkill = null;
            List<Skill> eSkills = enemyInside.getSkills();
            if (eSkills != null && !eSkills.isEmpty()) {
                int skIdx = (int)(Math.random() * eSkills.size());
                chosenSkill = eSkills.get(skIdx);
            }

            String skillName = (chosenSkill != null) ? chosenSkill.getName() : "通常攻撃 (Attack)";
            String skillType = (chosenSkill != null) ? chosenSkill.getType() : "単体攻撃";
            double multiplier = (chosenSkill != null) ? chosenSkill.getMultiplier() : 1.0;

            // ★ 狙う（FOCUS）状態なら今回ダメージ2倍
            double focusMult = focusedEnemies.contains(enemyInside) ? 2.0 : 1.0;
            if (focusMult > 1.0) {
                focusedEnemies.remove(enemyInside);
            }

            // 1. 炎フィールド（FIRE_FIELD）
            if (skillName.contains("炎フィールド")) {
                fireFieldTurns = 3;
                logTextArea.append(enemyInside.getName() + " の " + skillName + "！ 辺り一面が炎の海になった！（3ターン） (" + enemyInside.getName() + " used " + skillName + "! The field is ablaze for 3 turns!)\n");

            // 2. 分裂（SPLIT）
            } else if (skillName.contains("分裂")) {
                int totalCount = enemyParty.size() + spawnedEnemies.size();
                if (totalCount < 4) {
                    String suffix = String.valueOf((char)('A' + totalCount)); // 3体目ならC、4体目ならD
                    Enemy clone = GameMasterManager.createEnemyFromDB(1, suffix);
                    if (clone != null) {
                        spawnedEnemies.add(clone);
                        logTextArea.append(enemyInside.getName() + " が分裂して " + clone.getName() + " が現れた！ (" + enemyInside.getName() + " split into " + clone.getName() + "!)\n");
                    }
                } else {
                    logTextArea.append(enemyInside.getName() + " は分裂しようとしたが、これ以上増えられなかった！ (" + enemyInside.getName() + " tried to split, but failed!)\n");
                }

            // 3. 狙う（FOCUS）
            } else if (skillName.contains("狙う")) {
                focusedEnemies.add(enemyInside);
                int eIdx = enemyParty.indexOf(enemyInside);
                showPopupText("FOCUS!", Color.ORANGE, enemyImageLabels[eIdx]);
                logTextArea.append(enemyInside.getName() + " は次の攻撃に狙いを定めた！（次回ダメージ2倍） (" + enemyInside.getName() + " is focusing! Next attack deals 2x damage!)\n");

            // 4. お金を減らす（COIN_DRAIN）
            } else if (skillName.contains("お金を減らす")) {
                int stolen = Math.min(gold, Math.max(10, (int)(gold * 0.1)));
                gold -= stolen;
                logTextArea.append(enemyInside.getName() + " の " + skillName + "！ 所持金から " + stolen + " コイン奪われた！ (" + enemyInside.getName() + " stole " + stolen + " Coins!)\n");

            // 5. 再生（REGEN）・回復スキル
            } else if (skillType.contains("回復") || skillName.contains("再生")) {
                int healAmount = Math.max(30, (int)(enemyInside.getMaxHp() * 0.15 * multiplier));
                enemyInside.hp = Math.min(enemyInside.getMaxHp(), enemyInside.hp + healAmount);
                int eIndex = enemyParty.indexOf(enemyInside);
                showPopupText("+" + healAmount, Color.GREEN, enemyImageLabels[eIndex]);
                logTextArea.append(enemyInside.getName() + " の " + skillName + "！ HPが " + healAmount + " 回復した！ (" + enemyInside.getName() + " recovered " + healAmount + " HP!)\n");

            // 6. 敵のデバフ技（単攻下・全攻下・単魔下・全魔下・単受上・全受上・行動不能・バフ解除）
            } else if (skillType.contains("デバフ") || skillName.contains("攻下") || skillName.contains("魔下")
                    || skillName.contains("受上") || skillName.contains("行動不能") || skillName.contains("バフ解除")) {
                if (targetableMembers.isEmpty()) {
                    logTextArea.append(enemyInside.getName() + " は相手を見失った！ (" + enemyInside.getName() + " lost sight of the party!)\n");
                    continue;
                }
                boolean isAll = skillType.equals("全体デバフ") || skillName.startsWith("全");
                java.util.List<Player> targets = new java.util.ArrayList<>();
                if (isAll) {
                    targets.addAll(targetableMembers);
                } else {
                    targets.add(targetableMembers.get((int)(Math.random() * targetableMembers.size())));
                }

                logTextArea.append(enemyInside.getName() + " の " + skillName + "！ (" + enemyInside.getName() + " used " + skillName + "!)\n");
                for (Player t : targets) {
                    int pIdx = party.indexOf(t);
                    int offsetY = playerPopupCounts[pIdx] * 25;
                    if (skillName.contains("攻下")) {
                        int downVal = Math.max(5, (int)(t.getAtk() * 0.25));
                        t.addAtkDebuff(downVal);
                        showPopupText("ATK-" + downVal, Color.MAGENTA, playerImageLabels[pIdx], offsetY);
                        logTextArea.append(t.getName() + " の攻撃力が " + downVal + " 下がった！ (" + t.getName() + "'s ATK fell by " + downVal + "!)\n");
                    } else if (skillName.contains("魔下")) {
                        int downVal = Math.max(5, (int)(t.getMgc() * 0.25));
                        t.addMgcDebuff(downVal);
                        showPopupText("MGC-" + downVal, Color.MAGENTA, playerImageLabels[pIdx], offsetY);
                        logTextArea.append(t.getName() + " の魔力が " + downVal + " 下がった！ (" + t.getName() + "'s MGC fell by " + downVal + "!)\n");
                    } else if (skillName.contains("受上")) {
                        t.applyDmgUp(3);
                        showPopupText("DMG TAKEN↑", Color.MAGENTA, playerImageLabels[pIdx], offsetY);
                        logTextArea.append(t.getName() + " の受けるダメージが増えた！ (" + t.getName() + " takes more damage!)\n");
                    } else if (skillName.contains("行動不能")) {
                        t.setStunned(true);
                        showPopupText("STUN!", Color.MAGENTA, playerImageLabels[pIdx], offsetY);
                        logTextArea.append(t.getName() + " は体がしびれて動けなくなった！ (" + t.getName() + " is stunned!)\n");
                    } else if (skillName.contains("バフ解除")) {
                        t.clearPositiveBuffs();
                        showPopupText("DISPEL!", Color.MAGENTA, playerImageLabels[pIdx], offsetY);
                        logTextArea.append(t.getName() + " の強化バフがすべて打ち消された！ (" + t.getName() + "'s buffs were dispelled!)\n");
                    }
                    playerPopupCounts[pIdx]++;
                }

            // 7. 全体攻撃スキル（突進・炎・竜の爪・竜の尻尾・竜の翼・全体魔法）
            } else if (skillType.equals("全体攻撃")) {
                logTextArea.append(enemyInside.getName() + " の " + skillName + "！ (" + enemyInside.getName() + " used " + skillName + "!)\n");
                for (Player member : aliveMembers) {
                    if (member.getCamouflageTurns() > 0) continue; // ★ 隠れ布中は全体攻撃も当たらない
                    int pIndex = party.indexOf(member);
                    double evasion = getEvasionRate(member) + (tailwindActive ? 0.25 : 0.0);

                    if (Math.random() < evasion) {
                        logTextArea.append(member.getName() + " は素早く攻撃を回避した！ (" + member.getName() + " dodged the attack!)\n");
                        int offsetY = playerPopupCounts[pIndex] * 25;
                        showPopupText("MISS!", Color.CYAN, playerImageLabels[pIndex], offsetY);
                        playerPopupCounts[pIndex]++;
                        continue;
                    }

                    int basePower = Math.max(enemyInside.getAtk(), enemyInside.getMgc());
                    int damage = (int)(basePower * multiplier * focusMult);
                    damage = (int)(damage * (1.0 - member.getDamageCutRate()) * member.getEnemyDebuffDamageMultiplier());
                    if (member.guardFlg == 1) damage /= 2;
                    if (damage < 1) damage = 1;

                    member.hp = Math.max(0, member.hp - damage);
                    logTextArea.append(member.getName() + " に " + damage + " のダメージ！ (" + damage + " DMG to " + member.getName() + "!)\n");
                    int offsetY = playerPopupCounts[pIndex] * 25;
                    showPopupText("-" + damage, Color.RED, playerImageLabels[pIndex], offsetY);
                    playerPopupCounts[pIndex]++;
                }

            // 単体攻撃（またはその他）の場合
            } else {
                if (targetableMembers.isEmpty()) {
                    logTextArea.append(enemyInside.getName() + " は相手を見失った！ (" + enemyInside.getName() + " lost sight of the party!)\n");
                    continue;
                }

                Player targetPlayer = null;
                boolean isCovered = false;

                if (coveringPlayer != null && aliveMembers.contains(coveringPlayer)) {
                    targetPlayer = coveringPlayer;
                    isCovered = true;
                    logTextArea.append(targetPlayer.getName() + " がかばった！ (" + targetPlayer.getName() + " covered the ally!)\n");
                } else {
                    int randomIndex = (int)(Math.random() * targetableMembers.size());
                    targetPlayer = targetableMembers.get(randomIndex);
                }

                int pIndex = party.indexOf(targetPlayer);
                double evasion = getEvasionRate(targetPlayer) + (tailwindActive ? 0.25 : 0.0);

                // 回避判定（かばっていないとき）
                if (!isCovered && Math.random() < evasion) {
                    logTextArea.append(enemyInside.getName() + " の " + skillName + "！ しかし " + targetPlayer.getName() + " は攻撃を回避した！ (" + targetPlayer.getName() + " dodged " + skillName + "!)\n");
                    int offsetY = playerPopupCounts[pIndex] * 25;
                    showPopupText("MISS!", Color.CYAN, playerImageLabels[pIndex], offsetY);
                    playerPopupCounts[pIndex]++;
                } else {
                    int damage = (int)(enemyInside.getAtk() * multiplier * focusMult);
                    damage = (int)(damage * (1.0 - targetPlayer.getDamageCutRate()) * targetPlayer.getEnemyDebuffDamageMultiplier());

                    // 吸収スキルの処理
                    if (skillName.contains("吸収")) {
                        int absorbHp = Math.max(1, damage / 2);
                        enemyInside.hp = Math.min(enemyInside.getMaxHp(), enemyInside.hp + absorbHp);
                        int eIdx = enemyParty.indexOf(enemyInside);
                        showPopupText("+" + absorbHp, Color.GREEN, enemyImageLabels[eIdx]);
                        logTextArea.append(enemyInside.getName() + " は HP を " + absorbHp + " 吸収した！ (" + enemyInside.getName() + " absorbed " + absorbHp + " HP!)\n");
                    }

                    if (isCovered) {
                        damage = Math.max(1, (int)(damage * 0.25));
                        targetPlayer.hp = Math.max(0, targetPlayer.hp - damage);
                        logTextArea.append(enemyInside.getName() + " の " + skillName + "！ " + targetPlayer.getName() + " がかばって " + damage + " ダメージを受けた！ (" + targetPlayer.getName() + " took " + damage + " covered DMG!)\n");
                    } else {
                        if (targetPlayer.guardFlg == 1) damage /= 2;
                        damage = Math.max(1, damage);
                        targetPlayer.hp = Math.max(0, targetPlayer.hp - damage);
                        logTextArea.append(enemyInside.getName() + " の " + skillName + "！ " + targetPlayer.getName() + " に " + damage + " のダメージ！ (" + damage + " DMG to " + targetPlayer.getName() + "!)\n");
                    }

                    int offsetY = playerPopupCounts[pIndex] * 25;
                    showPopupText("-" + damage, Color.RED, playerImageLabels[pIndex], offsetY);
                    playerPopupCounts[pIndex]++;

                    // ★カウンター発動判定（勇者・騎士）
                    if (targetPlayer.isAlive() && targetPlayer.isCountering() && enemyInside.isAlive()) {
                        int counterDmg = Math.max(1, (int)(targetPlayer.getAtk() * targetPlayer.getCounterMultiplier()));
                        enemyInside.hp = Math.max(0, enemyInside.hp - counterDmg);
                        int eIdx = enemyParty.indexOf(enemyInside);
                        showPopupText("-" + counterDmg, Color.ORANGE, enemyImageLabels[eIdx]);
                        logTextArea.append(targetPlayer.getName() + " のカウンター！ " + enemyInside.getName() + " に " + counterDmg + " の反撃ダメージ！ (Counter! " + counterDmg + " DMG to " + enemyInside.getName() + "!)\n");

                        if (!enemyInside.isAlive()) {
                            logTextArea.append(enemyInside.getName() + " をたおした！ (Defeated " + enemyInside.getName() + "!)\n");
                            enemyImageLabels[eIdx].setEnabled(false);
                            int getCoin = calculateBonusCoin(enemyInside.getDropCoin());
                            gold += getCoin;
                            logTextArea.append(getCoin + "コインを手に入れた！ (Got " + getCoin + " Coins!)\n");
                            battleExpPool += enemyInside.getRewardExp();
                            lastAttacker = targetPlayer;
                        }
                    }
                }
            }

            // ★炎魔法の「火傷」スリップダメージ＆デバフターン経過
            if (enemyInside.isAlive()) {
                if (enemyInside.getBurnTurns() > 0) {
                    int burnDmg = enemyInside.getBurnDamage();
                    enemyInside.hp = Math.max(0, enemyInside.hp - burnDmg);
                    enemyInside.decrementBurnTurns();
                    int eIdx = enemyParty.indexOf(enemyInside);
                    showPopupText("-" + burnDmg, Color.MAGENTA, enemyImageLabels[eIdx]);
                    logTextArea.append(enemyInside.getName() + " は火傷で " + burnDmg + " のダメージを受けた！ (" + enemyInside.getName() + " took " + burnDmg + " burn DMG!)\n");
                    if (!enemyInside.isAlive()) {
                        logTextArea.append(enemyInside.getName() + " は火傷でたおれた！ (" + enemyInside.getName() + " fell to burn!)\n");
                        enemyImageLabels[eIdx].setEnabled(false);
                        int getCoin = calculateBonusCoin(enemyInside.getDropCoin());
                        gold += getCoin;
                        logTextArea.append(getCoin + "コインを手に入れた！ (Got " + getCoin + " Coins!)\n");
                        battleExpPool += enemyInside.getRewardExp();
                    }
                }
                enemyInside.decrementAtkDownTurns();
                enemyInside.decrementMgcDownTurns();
                enemyInside.decrementDamageUpTurns();
            }

            updateDisplay();
            updatePlayerVisuals();
        } 

        // ★ 分裂した敵をパーティに合流させてアイコンを更新
        if (!spawnedEnemies.isEmpty()) {
            enemyParty.addAll(spawnedEnemies);
            enemyIcon();
            updateDisplay();
        }

        // ★フェニックスのパッシブ特性「再生」（生きている間、毎ターン終了時に2000回復）
        for (Enemy e : enemyParty) {
            if (e.isAlive() && e.getName().contains("フェニックス")) {
                int heal = 2000;
                e.hp = Math.min(e.getMaxHp(), e.hp + heal);
                int eIdx = enemyParty.indexOf(e);
                showPopupText("+" + heal, Color.GREEN, enemyImageLabels[eIdx]);
                logTextArea.append(e.getName() + " は炎の力で HP が " + heal + " 再生した！ (" + e.getName() + " regenerated " + heal + " HP!)\n");
            }
        }

        // ★ 炎フィールドの継続ダメージ
        if (fireFieldTurns > 0) {
            fireFieldTurns--;
            logTextArea.append("燃え盛る炎フィールドがパーティーを襲う！（残り" + fireFieldTurns + "ターン） (The Fire Field scorches the party! " + fireFieldTurns + " turns left)\n");
            for (int i = 0; i < party.size(); i++) {
                Player member = party.get(i);
                if (member.isAlive()) {
                    int fieldDmg = Math.max(10, (int)(member.getMaxHp() * 0.1));
                    member.hp = Math.max(0, member.hp - fieldDmg);
                    showPopupText("-" + fieldDmg, Color.ORANGE, playerImageLabels[i]);
                    logTextArea.append(member.getName() + " に " + fieldDmg + " の炎ダメージ！ (" + fieldDmg + " fire DMG to " + member.getName() + "!)\n");
                }
            }
        }
        for (Player member : party) {
            member.decrementEnemyDebuffs();
        }

        // 敵ターン終了時の状態リセット・ターン経過
        coveringPlayer = null;
        tailwindActive = false;
        for (Player member : party) {
            member.setCounterMultiplier(0.0);
            member.decrementDamageCutTurns();
            member.decrementCamouflageTurns(); // ★ 隠れ布の残りターンを1減らす
        }

        // カウンターや火傷で敵が全滅していた場合の勝利チェック
        boolean anyEnemyAlive = false;
        for (Enemy e : enemyParty) {
            if (e.isAlive()) {
                anyEnemyAlive = true;
                break;
            }
        }

        if (!anyEnemyAlive) {
            if (currentField.equals("PHOENIX")) {
                logTextArea.append("伝説のフェニックスを討伐した！ (Defeated the Legendary Phoenix!)\n");

                Item feather = new ReviveItem(5, "フェニックスの羽", 0, "蘇生", 50, "feather_red.png");
                if (addItemToBox(feather)) {
                    logTextArea.append("【ドロップ】フェニックスの羽 を手に入れた！ ([DROP] Got Phoenix Feather!)\n");
                    JOptionPane.showMessageDialog(BattleGame.this, "フェニックスが「フェニックスの羽」をドロップした！\n(Phoenix dropped a Phoenix Feather!)");
                } else {
                    logTextArea.append("フェニックスの羽 をドロップしたが、アイテムボックスがいっぱいで持てなかった！ (Phoenix Feather dropped, but inventory is full!)\n");
                }

                distributeBattleExpAndLevelUp();
                resetAllPartyBuffs();
                GameSaveManager.savePartyData(currentSaveSlot, party);
                GameSaveManager.updateGameData(currentSaveSlot, gold, new java.sql.Timestamp(System.currentTimeMillis()));
                enemyCount = 1;
                gameScreen(4);
                return;
            } else if (currentField.equals("SHOPMANAGER")) {
                logTextArea.append("怒っている店長を倒した！ (Defeated the Angry Shop Manager!)\n");

                // 装備テーブル EQNO=9 (APRON) を生成してドロップ！
                Item apron = GameMasterManager.createEquipmentInstance(9, "Apron", 0);
                if (addItemToBox(apron)) {
                    logTextArea.append("【ドロップ】店長のエプロン を手に入れた！ ([DROP] Got Shop Manager's Apron!)\n");
                    JOptionPane.showMessageDialog(BattleGame.this, "怒っている店長が「エプロン (APRON)」をドロップした！\n(The Shop Manager dropped an Apron!)");
                } else {
                    logTextArea.append("エプロンをドロップしたが、アイテムボックスがいっぱいで持てなかった！ (Apron dropped, but inventory is full!)\n");
                }

                distributeBattleExpAndLevelUp();
                resetAllPartyBuffs();
                GameSaveManager.savePartyData(currentSaveSlot, party);
                GameSaveManager.updateGameData(currentSaveSlot, gold, new java.sql.Timestamp(System.currentTimeMillis()));
                enemyCount = 1;
                gameScreen(4); // マップへ戻る
                return;
            } else if (currentField.equals("BOSS")) {
                if (bossStage == 1) {
                    bossStage = 2;
                    logTextArea.append("ドラゴンを倒した！ (Defeated the Dragon!)\n魔王が現れた！ (The Demon King appeared!)\n");
                    spawnEnemy();
                    enemyIcon();
                    updateDisplay();
                    return;
                } else {
                    logTextArea.append("魔王を倒した！ (Defeated the Demon King!)\n");
                    distributeBattleExpAndLevelUp();
                    resetAllPartyBuffs();
                    GameSaveManager.savePartyData(currentSaveSlot, party);
                    GameSaveManager.updateGameData(currentSaveSlot, gold, new java.sql.Timestamp(System.currentTimeMillis()));
                    bossStage = 1;
                    gameScreen(2);
                    return;
                }
            } else {
                logTextArea.append("敵の群れを倒した！ (Defeated the enemy group!)\n");
                if (enemyCount < 5) {
                    enemyCount++;
                    spawnEnemy();
                    enemyIcon();
                    updateDisplay();
                    return;
                } else {
                    logTextArea.append("すべての魔物を倒した！ (Defeated all monsters!)\n");
                    distributeBattleExpAndLevelUp();
                    resetAllPartyBuffs();
                    GameSaveManager.savePartyData(currentSaveSlot, party);
                    GameSaveManager.updateGameData(currentSaveSlot, gold, new java.sql.Timestamp(System.currentTimeMillis()));
                    enemyCount = 1;
                    gameScreen(4);
                    return;
                }
            }
        }

        // ５. プレイヤーがたおれたかチェック
        if (!player.isAlive()) {
            logTextArea.append(player.getName() + " はたおれた… (" + player.getName() + " has fallen...)\n");
        
            java.util.List<Player> aliveMembers = new java.util.ArrayList<>();
            for (Player member : party) {
                if (member.isAlive() && member.getHp() > 0) {
                    aliveMembers.add(member);
                }
            }

            if (aliveMembers.isEmpty()) {
                logTextArea.append("パーティーは全滅した… ゲームオーバー (The party was wiped out... Game Over)\n");
                gameScreen(3);
                return;
            } else {
                switchNextPlayer(); 
                updatePlayerVisuals();
            }

            logTextArea.append("--------------------------------------------\n");
        }
    }

    //文字を数字に変換するメソッド
    private int convertStringToInteger(String str) {
        int result = 0;
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c >= '0' && c <= '9') {
                result = result * 10 + (c - '0');
            }
        }   
        return result;
    }

    //マップ画面のクラス
    class MapPanel extends JPanel {
        private JButton itemButton;
        private JButton partyButton;
        private JButton saveButton;

        // ★フェニックス（動く赤いマス）用の変数
        private boolean phoenixSpawned = false;
        private int phoenixX = 0;
        private int phoenixY = 0;
        private int phoenixDir = 1; // 1:右移動, -1:左移動
        private javax.swing.Timer phoenixTimer;

        public MapPanel(BattleGame game) {
            setBackground(new Color(34, 139, 34)); // 背景色を緑に設定
            setLayout(null);

            // 1.アイテムボタン
            itemButton = new JButton();
            ImageIcon origItemIcon = new ImageIcon("持ち物アイコン.png");
            Image scaledItemIcon = origItemIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            itemButton.setIcon(new ImageIcon(scaledItemIcon));
            add(itemButton);
            itemButton.setContentAreaFilled(false);
            itemButton.setBorderPainted(false);
            itemButton.setFocusPainted(false);
            itemButton.addActionListener(e -> game.showItemBox());

            // 2.パーティー情報ボタン
            partyButton = new JButton();
            ImageIcon origPartyIcon = new ImageIcon("チームアイコン.png");
            Image scaledPartyIcon = origPartyIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            partyButton.setIcon(new ImageIcon(scaledPartyIcon));
            add(partyButton);
            partyButton.setContentAreaFilled(false);
            partyButton.setBorderPainted(false);
            partyButton.setFocusPainted(false);
            partyButton.addActionListener(e -> game.showMapPartyInfo());

            // 3.セーブボタン
            saveButton = new JButton();
            ImageIcon origSaveIcon = new ImageIcon("セーブボタン.png");
            Image scaledSaveIcon = origSaveIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            saveButton.setIcon(new ImageIcon(scaledSaveIcon));
            add(saveButton);
            saveButton.setContentAreaFilled(false);
            saveButton.setBorderPainted(false);
            saveButton.setFocusPainted(false);
            saveButton.addActionListener(e -> game.saveGame());

            // ★フェニックスを左右に動かすタイマー（50ミリ秒(0.05秒)ごとに4px移動）
            phoenixTimer = new javax.swing.Timer(50, e -> {
                if (phoenixSpawned && isShowing()) {
                    int w = getWidth();
                    int h = getHeight();
                    if (w > 0 && h > 0) {
                        phoenixY = h / 2 - 18; // 横道の中央高さ
                        phoenixX += phoenixDir * 4;
                        // 森とダンジョンの間の道を往復する
                        int minX = w / 10 + 60;
                        int maxX = w * 9 / 10 - 95;
                        if (phoenixX <= minX) {
                            phoenixX = minX;
                            phoenixDir = 1;
                        } else if (phoenixX >= maxX) {
                            phoenixX = maxX;
                            phoenixDir = -1;
                        }
                        repaint();
                    }
                }
            });
            phoenixTimer.start();

            // 初回抽選
            rollPhoenixSpawn();

            // マップでクリックできるようにする
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int x = e.getX();
                    int y = e.getY();
                    int w = getWidth();
                    int h = getHeight();

                    //先に動いている赤いマス（フェニックス）のクリック判定を行う
                    if (phoenixSpawned && x >= phoenixX - 5 && x <= phoenixX + 40 && y >= phoenixY - 5 && y <= phoenixY + 40) {
                        phoenixSpawned = false; // 戦ったら消す
                        repaint();
                        game.startFieldBattle("PHOENIX");
                        return;
                    }

                    if (x >= w / 2 - 50 && x <= w / 2 + 50 && y >= h * 9/10 - 50 && y <= h * 9/10) {
                        // 街エリア
                        game.openShopScreen();
                        rollPhoenixSpawn(); // マップに戻った時用に再抽選
                    } else if (x >= w / 10 && x <= w / 10 + 50 && y >= h / 2 - 60 && y <= h / 2 + 60) {
                        // 深い森エリア
                        game.startFieldBattle("FOREST");
                        rollPhoenixSpawn();
                    } else if (x >= w * 9/10 - 50 && x <= w * 9/10 && y >= h / 2 - 60 && y <= h / 2 + 60) {
                        // ダンジョンエリア
                        game.startFieldBattle("DUNGEON");
                        rollPhoenixSpawn();
                    } else if (x >= w / 2 - 50 && x <= w / 2 + 50 && y >= h / 10 && y <= h / 10 + 50) {
                        // ボスエリア
                        game.startFieldBattle("BOSS");
                        rollPhoenixSpawn();
                    }
                }   
            });
        }

        //10%の確率でフェニックス出現を抽選するメソッド
        public void rollPhoenixSpawn() {
            if (Math.random() < 0.10) { 
                phoenixSpawned = true;
                int w = getWidth() > 0 ? getWidth() : 1280;
                phoenixX = w / 2 - 18;
            } else {
                phoenixSpawned = false;
            }
            repaint();
        }

        // マップ画面のレイアウトを調整するメソッド
        @Override
        public void doLayout() {
            super.doLayout();
            int h = getHeight();
            if (itemButton != null) itemButton.setBounds(40, h - 80, 60, 60);
            if (partyButton != null) partyButton.setBounds(120, h - 80, 60, 60);
            if (saveButton != null) saveButton.setBounds(200, h - 80, 60, 60);
        }

        // マップ画面の描画メソッド
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // 道の描画
            g2.setColor(new Color(245, 222, 179));
            g2.fillRect(w / 10, h / 2 - 20, w * 8/10, 40);
            g2.fillRect(w / 2 - 20, h / 10, 40, h * 8/10);

            Font font = new Font("MS ゴシック", Font.BOLD, 22);
            g2.setFont(font);

            // ボスエリア
            g2.setColor(Color.BLACK);
            g2.fillRect(w / 2 - 50, h / 10, 100, 50);
            g2.setColor(Color.RED);
            g2.drawString("ボス", w / 2 - 22, h / 10 + 35);

            // 街エリア
            g2.setColor(Color.LIGHT_GRAY);
            g2.fillRect(w / 2 - 50, h * 9/10 - 50, 100, 50);
            g2.setColor(Color.BLUE);
            g2.drawString("街", w / 2 - 11, h * 9/10 - 15);

            // 深い森エリア
            g2.setColor(Color.DARK_GRAY);
            g2.fillRect(w / 10, h / 2 - 60, 50, 120);
            g2.setColor(Color.WHITE);
            g2.drawString("深", w / 10 + 14, h / 2 - 20);
            g2.drawString("い", w / 10 + 14, h / 2 + 10);
            g2.drawString("森", w / 10 + 14, h / 2 + 40);

            // ダンジョンエリア
            g2.setColor(new Color(139, 69, 19));
            g2.fillRect(w * 9/10 - 50, h / 2 - 60, 50, 120);
            g2.setColor(new Color(144, 238, 144));
            g2.drawString("ダ", w * 9/10 - 38, h / 2 - 30);
            g2.drawString("ン", w * 9/10 - 38, h / 2);
            g2.drawString("ジ", w * 9/10 - 38, h / 2 + 30);
            g2.drawString("ョ", w * 9/10 - 38, h / 2 + 60);
            g2.drawString("ン", w * 9/10 - 38, h / 2 + 90);

            // ★フェニックス（動く赤いマス）の描画
            if (phoenixSpawned) {
                g2.setColor(new Color(255, 69, 0)); // 鮮やかな朱赤
                g2.fillRect(phoenixX, phoenixY, 36, 36);
                g2.setColor(Color.YELLOW);
                g2.setStroke(new BasicStroke(2));
                g2.drawRect(phoenixX, phoenixY, 36, 36); // 黄色い枠線でレア感を出す
            }

            // 現在地(プレイヤーの位置)の描画
            g2.setColor(Color.BLUE);
            g2.fillRect(w / 2 - 15, h * 9/10 - 90, 30, 30);
        }
    }

    // マップ画面でアイテムボックスのアイテムをクリックしたときの詳細ダイアログ
    private void showMapItemDetailDialog(Item item, int itemIndex, JDialog parentDialog) {
        JDialog dialog = new JDialog((Frame) null, "アイテム確認", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(Color.WHITE);

        // 1. アイテム画像
        JLabel imageLabel = new JLabel();
        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            ImageIcon originalIcon = new ImageIcon(item.getImagePath());
            Image scaledImage = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaledImage));
        }
        imageLabel.setBounds(20, 20, 100, 100);
        dialog.add(imageLabel);

        // 2. アイテム名
        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("MS ゴシック", Font.BOLD, 20));
        nameLabel.setBounds(140, 20, 230, 30);
        dialog.add(nameLabel);

        // 3. 「効果」見出し
        JLabel effectLabel = new JLabel("効果");
        effectLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 16));
        effectLabel.setBounds(140, 60, 200, 30);
        dialog.add(effectLabel);

        // 4. 効果の説明文
        String effectText = getItemDescriptionText(item);
        JLabel descriptionLabel = new JLabel(effectText);
        descriptionLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 14));
        descriptionLabel.setVerticalAlignment(JLabel.TOP);
        descriptionLabel.setBounds(140, 90, 230, 100);
        dialog.add(descriptionLabel);

        // 5. ボタン配置（装備品なら「装備する」＋「閉じる」、通常アイテムなら「閉じる」のみ）
        if (item instanceof EquipmentItem) {
            JButton equipButton = new JButton("装備する");
            equipButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
            equipButton.setBackground(Color.GREEN);
            equipButton.setForeground(Color.WHITE);
            equipButton.setBounds(140, 200, 105, 30);
            equipButton.addActionListener(e -> {
                showSelectEquipTargetDialog((EquipmentItem) item, itemIndex, dialog, parentDialog);
            });
            dialog.add(equipButton);

            JButton closeButton = new JButton("閉じる");
            closeButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
            closeButton.setBackground(Color.BLUE);
            closeButton.setForeground(Color.WHITE);
            closeButton.setBounds(255, 200, 105, 30);
            closeButton.addActionListener(e -> dialog.dispose());
            dialog.add(closeButton);
        } else {
            // 通常アイテムは「使う」ボタンを出さず「閉じる」のみ表示
            JButton closeButton = new JButton("閉じる");
            closeButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
            closeButton.setBackground(Color.BLUE);
            closeButton.setForeground(Color.WHITE);
            closeButton.setBounds(250, 200, 110, 30);
            closeButton.addActionListener(e -> dialog.dispose());
            dialog.add(closeButton);
        }

        dialog.setVisible(true);
    }

    // アイテム・装備の説明文を作る補助メソッド（日英併記）
    private String getItemDescriptionText(Item item) {
        if (item.getName().contains("Panacea") || "デバフ回復".equals(item.getType())) {
            return "<html>味方の悪い状態（デバフ）をすべて解除する<br>Cures all debuffs and status ailments.</html>";
        } else if (item instanceof HealItem) {
            int val = ((HealItem) item).getValue();
            return "<html>HPを " + val + " 回復する<br>Restores " + val + " HP.</html>";
        } else if (item instanceof ReviveItem) {
            return "<html>倒れた味方を一人復活させる<br>Revives one fallen ally.</html>";
        } else if (item instanceof EscapeItem) {
            if (item.getName().contains("Camouflage")) {
                return "<html>3ターンの間、敵から攻撃を受けなくなる<br>Avoids enemy attacks for 3 turns.</html>";
            }
            return "<html>戦闘から逃げる<br>Escapes from battle.</html>";
        } else if (item instanceof EquipmentItem) {
            EquipmentItem eq = (EquipmentItem) item;
            if (eq.isStrongBoots()) {
                return "<html>攻撃を20%の確率で回避できるようになる<br>Grants a 20% chance to evade attacks.</html>";
            }
            if (eq.isGreedPouch()) {
                return "<html>1つ装備するごとに敵が落とすコイン+5<br>Increases dropped coins by +5 per pouch.</html>";
            }
            if (eq.isWisdomPouch()) {
                return "<html>1つ装備するごとにアイテム枠+5<br>Expands inventory slots by +5 per pouch.</html>";
            }
            if (eq.isOhnusa()) {
                return "<html>バフ・デバフを1ターンに2回まで使える<br>Allows using buffs/debuffs twice per turn.</html>";
            }
            if (eq.isApron()) {
                return "<html>Atk+15 / Mgc+15 / HP+20・敵のドロップコイン2倍<br>Atk+15 / Mgc+15 / HP+20 & Doubles coin drops.</html>";
            }

            StringBuilder sb = new StringBuilder("<html>");
            if (eq.getBonusAtk() > 0) sb.append("攻撃力(ATK) +").append(eq.getBonusAtk()).append(" ");
            if (eq.getBonusMgc() > 0) sb.append("魔力(MGC) +").append(eq.getBonusMgc()).append(" ");
            if (eq.getBonusHp() > 0)  sb.append("最大HP +").append(eq.getBonusHp());
            if (sb.length() > 6) {
                sb.append("<br>Equips to boost stats.</html>");
                return sb.toString();
            }
            return "<html>装備すると効果を発揮する<br>Grants special effects when equipped.</html>";
        }
        return "";
    }

    // 誰の・どちらの装備枠に装着するかを選ぶダイアログ
    private void showSelectEquipTargetDialog(EquipmentItem newEquip, int itemIndex, JDialog detailDialog, JDialog boxDialog) {
        JDialog selectDialog = new JDialog((Frame) null, "誰に装備しますか？", true);
        selectDialog.setSize(480, 340);
        selectDialog.setLocationRelativeTo(this);
        selectDialog.setLayout(null);
        selectDialog.getContentPane().setBackground(Color.WHITE);

        JLabel title = new JLabel(newEquip.getName() + " を装備するキャラと枠を選択", JLabel.CENTER);
        title.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        title.setBounds(10, 15, 445, 25);
        selectDialog.add(title);

        int y = 55;
        for (Player p : party) {
            JLabel nameLabel = new JLabel(p.getName());
            nameLabel.setFont(new Font("MS ゴシック", Font.BOLD, 14));
            nameLabel.setBounds(20, y, 130, 35);
            selectDialog.add(nameLabel);

            String eq1Name = (p.getEquip1() != null) ? p.getEquip1().getName() : "なし";
            JButton slot1Btn = new JButton("枠1: " + eq1Name);
            slot1Btn.setFont(new Font("MS ゴシック", Font.PLAIN, 12));
            slot1Btn.setBounds(155, y, 145, 35);
            slot1Btn.addActionListener(e -> {
                executeEquip(p, 1, newEquip, itemIndex, selectDialog, detailDialog, boxDialog);
            });
            selectDialog.add(slot1Btn);

            String eq2Name = (p.getEquip2() != null) ? p.getEquip2().getName() : "なし";
            JButton slot2Btn = new JButton("枠2: " + eq2Name);
            slot2Btn.setFont(new Font("MS ゴシック", Font.PLAIN, 12));
            slot2Btn.setBounds(305, y, 145, 35);
            slot2Btn.addActionListener(e -> {
                executeEquip(p, 2, newEquip, itemIndex, selectDialog, detailDialog, boxDialog);
            });
            selectDialog.add(slot2Btn);

            y += 48;
        }

        JButton cancelBtn = new JButton("キャンセル");
        cancelBtn.setFont(new Font("MS ゴシック", Font.BOLD, 14));
        cancelBtn.setBounds(180, 260, 110, 30);
        cancelBtn.addActionListener(e -> selectDialog.dispose());
        selectDialog.add(cancelBtn);

        selectDialog.setVisible(true);
    }

    // 実際の装備装着・交換＆ウィズダムポーチ枠更新＆DB保存を実行するメソッド
    private void executeEquip(Player targetPlayer, int slotNo, EquipmentItem newEquip, int itemIndex,
                              JDialog selectDialog, JDialog detailDialog, JDialog boxDialog) {
        int oldMax = getMaxBoxSize();

        // 装備を装着（すでに装備があれば oldEquip に返ってくる）
        EquipmentItem oldEquip = (slotNo == 1)
                ? targetPlayer.equipSlot1(newEquip)
                : targetPlayer.equipSlot2(newEquip);

        int newMax = getMaxBoxSize();

        // ウィズダムポーチを外して枠が減る場合、減る枠にアイテムが残っていないかチェック
        if (newMax < oldMax) {
            for (int i = newMax; i < oldMax; i++) {
                if (itembox[i] != null) {
                    // 元の装備に戻して中断
                    if (slotNo == 1) targetPlayer.equipSlot1(oldEquip);
                    else targetPlayer.equipSlot2(oldEquip);

                    JOptionPane.showMessageDialog(selectDialog,
                            "アイテムボックスの拡張枠（" + (newMax + 1) + "枠目以降）にアイテムが入っているため外せません！",
                            "装備変更不可", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
        }

        // アイテムボックスの元の位置に、外れた装備（なければnull）を入れる
        itembox[itemIndex] = oldEquip;

        // DBにも即時反映（currentSvNo は現在のセーブスロット番号の変数名に合わせてください）
        if (currentSaveSlot > 0) {
            if (newMax > oldMax) {
                GameSaveManager.expandInventorySlots(currentSaveSlot, oldMax, newMax);
            } else if (newMax < oldMax) {
                GameSaveManager.shrinkInventorySlots(currentSaveSlot, newMax, oldMax);
            }
            GameSaveManager.updateInventorySlot(currentSaveSlot, itemIndex + 1, oldEquip);
            GameSaveManager.savePartyData(currentSaveSlot, party);
        }

        JOptionPane.showMessageDialog(selectDialog,
                targetPlayer.getName() + " に " + newEquip.getName() + " を装備しました！");

        selectDialog.dispose();
        detailDialog.dispose();
        boxDialog.dispose();

        // 枠数の変化やボックスの中身を最新状態で再表示
        showItemBox();
    }

    //マップ用のパーティー情報確認画面
    public void showMapPartyInfo() {
        if (party == null || party.isEmpty()) {
            JOptionPane.showMessageDialog(this, "パーティーが存在しません。");
            return;
        }

        //パーティー情報のダイアログを作成
        JDialog partyDialog = new JDialog(this, "パーティー情報(PARTY INFO)", true);
        partyDialog.setSize(1220, 750);
        partyDialog.setLocationRelativeTo(this);
        partyDialog.setLayout(new BorderLayout(10, 10));
        partyDialog.getContentPane().setBackground(new Color(230, 230, 230));

        final int[] currentIndex = {0}; // 現在表示しているメンバーのインデックス

        //キャラクターの画像のラベル
        JLabel imageLabel = new JLabel("", JLabel.CENTER);
        imageLabel.setPreferredSize(new Dimension(250, 250));

        //ステータス表示エリア
        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setFont(new Font("MS ゴシック", Font.PLAIN, 18));
        infoArea.setBackground(Color.WHITE);
        infoArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane infoScroll = new JScrollPane(infoArea);
        infoScroll.setBorder(null);

        //右側の白い枠の下部に置く装備枠パネル
        JPanel equipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        equipPanel.setBackground(Color.WHITE);
        equipPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 15, 10));

        JLabel equipTitleLabel = new JLabel("装備：");
        equipTitleLabel.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        equipPanel.add(equipTitleLabel);

        JLabel[] equipSlots = new JLabel[2];
        for (int s = 0; s < 2; s++) {
            equipSlots[s] = new JLabel("", JLabel.CENTER);
            equipSlots[s].setPreferredSize(new Dimension(60, 60));
            equipSlots[s].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            equipPanel.add(equipSlots[s]);
        }

        // 右側の白い枠全体（上にステータス、下に装備枠2つ）
        JPanel rightWhitePanel = new JPanel(new BorderLayout());
        rightWhitePanel.setBackground(Color.WHITE);
        rightWhitePanel.add(infoScroll, BorderLayout.CENTER);
        rightWhitePanel.add(equipPanel, BorderLayout.SOUTH);

        //情報を更新するメソッド
        final Runnable[] updateInfo = new Runnable[1];
        updateInfo[0] = () -> {
            Player currentMember = party.get(currentIndex[0]);

            // キャラ画像の更新
            ImageIcon rawIcon = currentMember.getIcon();
            if (rawIcon != null) {
                Image img = rawIcon.getImage();
                Image scaledImg = img.getScaledInstance(400, 400, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImg));
            } else {
                imageLabel.setIcon(null);
            }

            // ステータス更新
            StringBuilder infoText = new StringBuilder();
            infoText.append("名前(Name): ").append(currentMember.getName()).append("\n");
            infoText.append("レベル(LV): ").append(currentMember.level()).append("\n");
            infoText.append("HP: ").append(currentMember.getHp()).append("/").append(currentMember.getMaxHp()).append("\n");
            infoText.append("攻撃力(ATK): ").append(currentMember.getAtk()).append("\n");
            infoText.append("魔力(MGC): ").append(currentMember.getMgc()).append("\n\n");
            infoText.append("使える技(SKILLS):\n").append(formatCharacterSkills(currentMember));
            infoArea.setText(infoText.toString());
            infoArea.setCaretPosition(0);

            //装備枠1・装備枠2のアイコン更新
            EquipmentItem[] eqs = { currentMember.getEquip1(), currentMember.getEquip2() };
            for (int s = 0; s < 2; s++) {
                // 古いクリックイベントを削除
                for (MouseListener ml : equipSlots[s].getMouseListeners()) {
                    equipSlots[s].removeMouseListener(ml);
                }

                EquipmentItem eq = eqs[s];
                if (eq != null && eq.getImagePath() != null && !eq.getImagePath().isEmpty()) {
                    ImageIcon eqIcon = new ImageIcon(eq.getImagePath());
                    Image scaledEq = eqIcon.getImage().getScaledInstance(54, 54, Image.SCALE_SMOOTH);
                    equipSlots[s].setIcon(new ImageIcon(scaledEq));
                    equipSlots[s].setCursor(new Cursor(Cursor.HAND_CURSOR));

                    final int slotNo = s + 1; // 1 または 2
                    equipSlots[s].addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            showUnequipDialog(currentMember, slotNo, eq, updateInfo[0]);
                        }
                    });
                } else {
                    equipSlots[s].setIcon(null);
                    equipSlots[s].setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                }
            }
        };

        //アイコンをクリックできるようにする処理
        JLabel[] teamSlots = new JLabel[4];
        JPanel teamPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        teamPanel.setOpaque(false);
        teamPanel.add(new JLabel("チーム："));

        for (int i = 0; i < 4; i++) {
            final int memberIndex = i;
            teamSlots[i] = new JLabel("", JLabel.CENTER);
            teamSlots[i].setPreferredSize(new Dimension(60, 60));
            teamSlots[i].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));

            if (i < party.size()) {
                teamSlots[i].setIcon(party.get(i).getIcon());
                teamSlots[i].setCursor(new Cursor(Cursor.HAND_CURSOR));

                teamSlots[i].addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        currentIndex[0] = memberIndex;
                        updateInfo[0].run();
                    }
                });
            }

            teamPanel.add(teamSlots[i]);
        }

        updateInfo[0].run(); // 初期表示

        //閉じるボタン
        JButton closeButton = new JButton("閉じる");
        closeButton.setFont(new Font("MSゴシック", Font.BOLD, 14));
        closeButton.setBackground(new Color(60, 130, 220));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(e -> partyDialog.dispose());

        //中央レイアウト
        JPanel charInfoPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        charInfoPanel.setOpaque(false);
        charInfoPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        charInfoPanel.add(imageLabel);
        charInfoPanel.add(rightWhitePanel); // ★ infoArea の代わりに rightWhitePanel を配置

        //下部のレイアウト
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.add(teamPanel, BorderLayout.WEST);

        JPanel actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtonPanel.setOpaque(false);
        actionButtonPanel.add(closeButton);
        bottomPanel.add(actionButtonPanel, BorderLayout.EAST);

        //ダイアログへ配置
        partyDialog.add(charInfoPanel, BorderLayout.CENTER);
        partyDialog.add(bottomPanel, BorderLayout.SOUTH);

        partyDialog.setVisible(true);
    }

    // 装備アイコンをクリックしたときの「説明表示 ＋ 外す ＋ 閉じる」ダイアログ
    private void showUnequipDialog(Player member, int slotNo, EquipmentItem eq, Runnable onUpdated) {
        JDialog dialog = new JDialog((Frame) null, "装備確認", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(Color.WHITE);

        // 1. 装備画像
        JLabel imageLabel = new JLabel();
        if (eq.getImagePath() != null && !eq.getImagePath().isEmpty()) {
            ImageIcon originalIcon = new ImageIcon(eq.getImagePath());
            Image scaledImage = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaledImage));
        }
        imageLabel.setBounds(20, 20, 100, 100);
        dialog.add(imageLabel);

        // 2. 装備名
        JLabel nameLabel = new JLabel(eq.getName());
        nameLabel.setFont(new Font("MS ゴシック", Font.BOLD, 20));
        nameLabel.setBounds(140, 20, 230, 30);
        dialog.add(nameLabel);

        // 3. 「効果」見出し
        JLabel effectLabel = new JLabel("効果");
        effectLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 16));
        effectLabel.setBounds(140, 60, 200, 30);
        dialog.add(effectLabel);

        // 4. 効果の説明文（マップのアイテムボックスと同じ説明メソッドを再利用）
        JLabel descriptionLabel = new JLabel("<html>" + getItemDescriptionText(eq) + "</html>");
        descriptionLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 14));
        descriptionLabel.setBounds(140, 90, 230, 95);
        dialog.add(descriptionLabel);

        // 5. 「外す」ボタン
        JButton unequipButton = new JButton("外す");
        unequipButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        unequipButton.setBackground(Color.RED);
        unequipButton.setForeground(Color.WHITE);
        unequipButton.setBounds(140, 200, 105, 30);
        unequipButton.addActionListener(e -> {
            executeUnequip(member, slotNo, dialog, onUpdated);
        });
        dialog.add(unequipButton);

        // 6. 「閉じる」ボタン
        JButton closeButton = new JButton("閉じる");
        closeButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        closeButton.setBackground(Color.BLUE);
        closeButton.setForeground(Color.WHITE);
        closeButton.setBounds(255, 200, 105, 30);
        closeButton.addActionListener(e -> dialog.dispose());
        dialog.add(closeButton);

        dialog.setVisible(true);
    }

    // 実際に装備を外してアイテムボックスに戻す処理
    private void executeUnequip(Player member, int slotNo, JDialog dialog, Runnable onUpdated) {
        int oldMax = getMaxBoxSize();
        EquipmentItem targetEq = (slotNo == 1) ? member.getEquip1() : member.getEquip2();
        if (targetEq == null) return;

        // ウィズダムポーチを外す場合は枠が5つ減るため、縮小後の枠サイズを計算
        int newMax = targetEq.isWisdomPouch() ? Math.max(10, oldMax - 5) : oldMax;

        // 1. 縮小後に消えてしまう枠（newMax 〜 oldMax-1）にアイテムが残っていないかチェック
        if (newMax < oldMax) {
            for (int i = newMax; i < oldMax; i++) {
                if (itembox[i] != null) {
                    JOptionPane.showMessageDialog(dialog,
                            "アイテムボックスの拡張枠（" + (newMax + 1) + "枠目以降）にアイテムが入っているため外せません！",
                            "装備解除不可", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
        }

        // 2. 縮小後の有効枠内（0 〜 newMax-1）に、外した装備を入れる空きがあるかチェック
        int emptyIndex = -1;
        for (int i = 0; i < newMax; i++) {
            if (itembox[i] == null) {
                emptyIndex = i;
                break;
            }
        }
        if (emptyIndex == -1) {
            JOptionPane.showMessageDialog(dialog,
                    "アイテムボックスがいっぱいのため外せません！",
                    "装備解除不可", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 3. 装備を外す(クリックされたのが一枠目か二枠目か)
        EquipmentItem removed = (slotNo == 1)
                ? member.equipSlot1(null)
                : member.equipSlot2(null);

        // 4. アイテムボックスの空き枠に入れる
        itembox[emptyIndex] = removed;

        // 5. DBにも即時反映
        if (currentSaveSlot > 0) {
            if (newMax < oldMax) {
                GameSaveManager.shrinkInventorySlots(currentSaveSlot, newMax, oldMax);
            }
            GameSaveManager.updateInventorySlot(currentSaveSlot, emptyIndex + 1, removed);
            GameSaveManager.savePartyData(currentSaveSlot, party);
        }

        JOptionPane.showMessageDialog(dialog,
                member.getName() + " の " + removed.getName() + " を外しました！");

        dialog.dispose();
        onUpdated.run(); // パーティー情報画面のステータスと装備アイコンを即座に更新
    }

    //マップ用のセーブボタン
    public void saveGame() {
        //1.現在の「年、月、日、時、分、秒」のデータを作る
        java.sql.Timestamp currentDate = new java.sql.Timestamp(System.currentTimeMillis());

        //2.選択中のスロットの所持金、日時、パーティを上書き保存する
        boolean partySaved = GameSaveManager.savePartyData(currentSaveSlot, party);
        boolean gameSaved = GameSaveManager.updateGameData(currentSaveSlot, gold, currentDate);

        //3.保存完了のメッセージを表示する
        if (partySaved && gameSaved) {
            JOptionPane.showMessageDialog(this,"ファイル" + currentSaveSlot + "にゲームを上書き保存しました。");
        } else {
            JOptionPane.showMessageDialog(this,"保存に失敗しました","エラー",JOptionPane.ERROR_MESSAGE);
        }
        
    }

    //ショップ画面のメソッド
    private void openShopScreen() {
        // ★街（ショップ）に来たので味方全員のHPを全回復する
        if (party != null) {
            boolean healed = false;
            for (Player member : party) {
                if (member != null && member.getHp() < member.getMaxHp()) {
                    member.hp = member.getMaxHp();
                    healed = true;
                }
            }
            if (healed && logTextArea != null) {
                logTextArea.append("街で休息し、パーティ全員のHPが全回復した！\n");
            }
        }
        
        //１．ショップパネルの作成
        JPanel shopPanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                //背景画像の描画
                ImageIcon backgroundIcon = new ImageIcon("ターン制コマンドバトルの街.jpg");
                Image backgroundImage = backgroundIcon.getImage();
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);

                //背景の上に半透明の黒いオーバーレイを描画
                Graphics2D g2d = (Graphics2D) g;
                g2d.setColor(new Color(0, 0, 0, 100)); // 半透明の黒
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        //２．タイトル
        JLabel titleLabel = new JLabel("ショップ(SHOP)");
        titleLabel.setFont(new Font("MS ゴシック", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(30,30,220,40);
        shopPanel.add(titleLabel);

        //３．所持金
        coinLabel = new JLabel("所持コイン：" + gold + "コイン");
        coinLabel.setFont(new Font("MSゴシック", Font.BOLD,24));
        coinLabel.setForeground(Color.YELLOW);
        coinLabel.setBounds(260,30,300,40);
        shopPanel.add(coinLabel);

        //４．マップに戻るボタン
        JButton backButton = new JButton("マップに戻る");
        backButton.setFont(new Font("MSゴシック",Font.BOLD,18));
        backButton.setBackground(Color.BLUE);
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setBounds(1080,30,160,40);
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(mainPanel,"MAP");
                updateDisplay();
            }
        });
        shopPanel.add(backButton);

        // 商品棚の棚板（3段分）
        int[] shelfY = {260, 450, 640};
        for (int y : shelfY) {
            JPanel shelf = new JPanel();
            shelf.setBackground(new Color(120, 60, 20));
            shelf.setBounds(50, y, 880, 12);
            shopPanel.add(shelf);
        }

        //アイテムの生成
        // ★ DBからショップの商品一覧を読み込む
        List<Item> shopItems = GameMasterManager.loadShopItems();

        // 3段×5列（最大15個）で商品ボタンを自動配置する
        int[] itemY = {150, 340, 530}; // 各棚板の少し上に配置
        for (int i = 0; i < shopItems.size() && i < 15; i++) {
            Item currentItem = shopItems.get(i);
            int col = i % 5; // 0〜4列目
            int row = i / 5; // 0〜2段目

            int x = 60 + (col * 170);
            int y = itemY[row];

            JButton itemBtn = createItemButton(currentItem.getImagePath(), String.valueOf(currentItem.getPrice()));
            itemBtn.setBounds(x, y, 140, 100);
            itemBtn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    showItemDetailDialog(currentItem);
                }
            });
            shopPanel.add(itemBtn);
        }

        //店員
        JLabel teninLabel = new JLabel(new ImageIcon("job_tenin_man.png"));
        teninLabel.setBounds(970,100,250,430);
        shopPanel.add(teninLabel);

        //店員のセリフ
        JLabel dialogLabel = new JLabel("いらっしゃいませ！",JLabel.CENTER);
        dialogLabel.setFont(new Font("MSゴシック",Font.BOLD,16));
        dialogLabel.setOpaque(true);
        dialogLabel.setBackground(Color.WHITE);
        dialogLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        dialogLabel.setBounds(1040,550,180,40);
        shopPanel.add(dialogLabel);

        //売るボタン
        JButton sellButton = new JButton("売る(SELL)");
        sellButton.setFont(new Font("MSゴシック",Font.BOLD,18));
        sellButton.setBackground(Color.WHITE);
        sellButton.setBounds(1080,600,140,45);
        sellButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openSellDialog();
            }
        });
        shopPanel.add(sellButton);

        mainPanel.add(shopPanel, "SHOP");
        cardLayout.show(mainPanel, "SHOP");
    }

    // ★ パーティに盗賊（THIEF）がいるか判定するメソッド
    private boolean hasThiefInParty() {
        if (party == null) return false;
        for (Player member : party) {
            if (member != null) {
                String n = member.isSummoned() ? member.getOriginalName() : member.getName();
                if (n != null && (n.contains("盗賊") || n.contains("THIEF"))) {
                    return true;
                }
            }
        }
        return false;
    }

    //ショップ画面でクリックしたときにアイテムの説明を表示するメソッド
    private void showItemDetailDialog(Item item) {
        //1.ダイアログの設定
        JDialog dialog = new JDialog((Frame) null, "アイテム確認", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this); // 画面中央に表示
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(Color.WHITE);//背景色を白にする
        
        //2.アイテムの画像
        JLabel imageLabel = new JLabel();
        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            ImageIcon originalIcon = new ImageIcon(item.getImagePath());
            Image scaledImage = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaledImage));
        }
        imageLabel.setBounds(20, 20, 100, 100);
        dialog.add(imageLabel);

        //3.アイテムの名前
        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("MS ゴシック", Font.BOLD, 20));
        nameLabel.setBounds(140, 20, 200, 30);
        dialog.add(nameLabel);

        //4.「効果」見出し
        JLabel effectLabel = new JLabel("効果");
        effectLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 16));
        effectLabel.setBounds(140, 60, 200, 30);
        dialog.add(effectLabel);

        //5.アイテムの効果の説明
        String effectText = "";
        if (item.getName().contains("Panacea") || "デバフ回復".equals(item.getType())) {
            effectText = "味方の悪い状態（デバフ）をすべて解除する";
        } else if (item instanceof HealItem) {
            effectText = "HPを" + ((HealItem) item).getValue() + "回復する";
        } else if (item instanceof EscapeItem) {
            if (item.getName().contains("Camouflage")) {
                effectText = "3ターンの間、敵から攻撃を受けなくなる<br>Avoids enemy attacks for 3 turns.";
            } else {
                effectText = "戦闘から逃げる<br>Escapes from battle.";
            }
        } else if (item instanceof EquipmentItem) {
            EquipmentItem eq = (EquipmentItem) item;
            java.util.List<String> effects = new java.util.ArrayList<>();

            // ステータス上昇の表示
            if (eq.getBonusAtk() > 0) effects.add("攻撃力(ATK) +" + eq.getBonusAtk());
            if (eq.getBonusMgc() > 0) effects.add("魔力(MGC) +" + eq.getBonusMgc());
            if (eq.getBonusHp() > 0) effects.add("最大HP +" + eq.getBonusHp());

            // 特殊能力の表示
            if (eq.isOhnusa()) {
                effects.add("バフ・単即行動が2回連続で発動する");
            }
            if (eq.isStrongBoots()) {
                effects.add("回避率が20%アップする（重複可）");
            }
            if (eq.isApron()) {
                effects.add("戦闘後の獲得コインが2倍になる");
            }
            if (eq.isGreedPouch()) {
                effects.add("戦闘後の獲得コインが+5される");
            }
            if (eq.isWisdomPouch()) {
                effects.add("アイテム所持枠が5枠増える");
            }

            if (effects.isEmpty()) {
                effectText = "ステータスが上昇する装備";
            } else {
                effectText = String.join("<br>", effects);
            }
        }
        JLabel descriptionLabel = new JLabel("<html>" + effectText + "</html>");
        descriptionLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 14));
        descriptionLabel.setVerticalAlignment(JLabel.TOP);
        descriptionLabel.setBounds(140, 90, 230, 100);
        dialog.add(descriptionLabel);
        
        // ★ 盗賊がパーティにいるかどうかを判定
        boolean hasThief = hasThiefInParty();

        // 6. 赤色の買うボタン
        JButton buyButton = new JButton("買う");
        buyButton.setFont(new Font("MS ゴシック", Font.BOLD, 15));
        buyButton.setBackground(Color.RED);
        buyButton.setForeground(Color.WHITE);
        buyButton.setBounds(hasThief ? 50 : 140, 200, 85, 32);
        buyButton.addActionListener(e -> {
            buyItem(item);
            dialog.dispose();
        });
        dialog.add(buyButton);

        // ★ 盗賊がパーティにいる場合のみ「盗む(STEAL)」ボタンを表示！
        if (hasThief) {
            JButton stealButton = new JButton("盗む");
            stealButton.setFont(new Font("MS ゴシック", Font.BOLD, 15));
            stealButton.setBackground(new Color(128, 0, 128));
            stealButton.setForeground(Color.WHITE);
            stealButton.setBounds(145, 200, 85, 32);
            stealButton.addActionListener(e -> {
                dialog.dispose();
                attemptStealItem(item);
            });
            dialog.add(stealButton);
        }

        // 7. 青色の買わないボタン
        JButton closeButton = new JButton("買わない");
        closeButton.setFont(new Font("MS ゴシック", Font.BOLD, 15));
        closeButton.setBackground(Color.BLUE);
        closeButton.setForeground(Color.WHITE);
        closeButton.setBounds(240, 200, 105, 32);
        closeButton.addActionListener(e -> dialog.dispose());
        dialog.add(closeButton);

        //8.ダイアログを表示
        dialog.setVisible(true);
    }

    // ★ 盗賊によるショップ盗み処理（成功50% / 失敗50%で怒っている店長と強制バトル！）
    private void attemptStealItem(Item item) {
        // 50%の確率で成功
        if (Math.random() < 0.5) {
            if (addItemToBox(item)) {
                logTextArea.append("【盗み成功】盗賊が店員の目を盗んで " + item.getName() + " を手に入れた！ ([STEAL SUCCESS] Stole " + item.getName() + "!)\n");
                JOptionPane.showMessageDialog(
                    this,
                    "盗み成功！店員に気づかれずに「" + item.getName() + "」を手に入れた！\n(Steal Success! Got " + item.getName() + " unnoticed!)",
                    "盗み成功 (STEAL SUCCESS)",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "盗みに成功したが、アイテムボックスがいっぱいで持てなかった！\n(Stole it, but your inventory is full!)",
                    "所持枠いっぱい (Inventory Full)",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        } else {
            // 盗み失敗！店長が激怒して強制バトル突入！
            logTextArea.append("【盗み失敗】店員に見つかった！「泥棒だー！！許さん！！」 ([STEAL FAILED] Caught by the Shop Manager!)\n");
            JOptionPane.showMessageDialog(
                this,
                "「おい！そこで何をしている！！泥棒だー！！」\n店員が激怒して襲いかかってきた！！\n\n(\"Hey! What are you doing?! THIEF!!\"\nThe Angry Shop Manager attacks!)",
                "盗み失敗！店長激怒！(CAUGHT!)",
                JOptionPane.ERROR_MESSAGE
            );

            // 店長戦へ強制移行
            currentField = "SHOPMANAGER";
            enemyCount = 1;
            currentPlayerIndex = 0;
            player = party.get(0);
            spawnEnemy();
            enemyIcon();
            updatePlayerVisuals();
            updateDisplay();
            cardLayout.show(mainPanel, "BATTLE");
        }
    }

    //アイテムボタンを作るメソッド
    private JButton createItemButton(String imagePath, String price) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout());

        //アイテム画像の設定
        ImageIcon rawIcon = new ImageIcon(imagePath);
        Image scaledImage = rawIcon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);//画像を80x80に縮小
        JLabel imageLabel = new JLabel(new ImageIcon(scaledImage), JLabel.CENTER);
        button.add(imageLabel, BorderLayout.CENTER);

        //価格ラベルの設定
        JLabel priceLabel = new JLabel(price + "コイン", JLabel.CENTER);
        priceLabel.setFont(new Font("MSゴシック", Font.BOLD, 14));
        priceLabel.setOpaque(true);
        priceLabel.setBackground(Color.WHITE);
        button.add(priceLabel, BorderLayout.SOUTH);
        
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    //クリックしたマップごとの処理
    public void startFieldBattle(String fieldType) {
        resetAllPartyBuffs();
        updatePlayerVisuals();
        tailwindActive = false;
        bonusActionPlayerIndex = -1;
        bonusActionCount = 0;
        resumeAfterBonusIndex = -1;
        this.currentField = fieldType;

        if (fieldType.equals("BOSS")) {
            //ボス戦の処理
            this.currentround = 1; // ラウンド数をリセット
            backgroundLabel.setIcon(new ImageIcon("ターン制コマンドバトルのボス.jpg"));
        } else if (fieldType.equals("FOREST")) {
            //通常戦の処理
            this.currentround = 1; // ラウンド数をリセット
            backgroundLabel.setIcon(new ImageIcon("ターン制コマンドバトルの森.jpg"));
        } else if (fieldType.equals("DUNGEON")) {
            //ダンジョン戦の処理
            this.currentround = 1; // ラウンド数をリセット
            backgroundLabel.setIcon(new ImageIcon("ターン制コマンドバトルのダンジョン.jpg"));
        }

        spawnEnemy();
        enemyIcon();

        //戦闘開始時に生きている先頭キャラを操作キャラにして見た目を更新する
        for (int i = 0; i < party.size(); i++) {
            if (party.get(i).isAlive()) {
                currentPlayerIndex = i;
                player = party.get(i);
                break;
            }
        }

        updateDisplay();
        updatePlayerVisuals();
        cardLayout.show(mainPanel, "BATTLE");
    } 

    //ショップでアイテムを買うメソッド
    private void buyItem(Item item) {
        //所持金が足りるかチェック
        if (gold < item.getPrice()) {
            logTextArea.append("所持金が足りません！\n");
            return;
        }

        //アイテムボックスに空きがあるかチェック
        if (addItemToBox(item)) {
            gold -= item.getPrice();
            coinLabel.setText("所持コイン：" + gold + "コイン");
            logTextArea.append(item.getName() + " を購入しました！\n");
            updateDisplay();
        } else {
            logTextArea.append("アイテムボックスがいっぱいです！ " + item.getName() + " は購入できませんでした。\n");
        }

    }

    // マップ画面から呼ばれるメソッド
    private void showItemBox() {
        showItemBox(false, false);
    }

    // 戦闘中から呼ばれるメソッド
    private void showItemBox(boolean isBattle) {
        showItemBox(isBattle, false);
    }

    // ショップの「売る(SELL)」ボタンから呼ばれるメソッド
    private void openSellDialog() {
        showItemBox(false, true);
    }

    // isBattle: 戦闘中か / isSellMode: ショップの売却モードか
    private void showItemBox(boolean isBattle, boolean isSellMode) {
        int maxSlots = getMaxBoxSize();
        int rows = maxSlots / 5;

        String title = isSellMode ? "売却するアイテムを選択 (SELL ITEM)" : "アイテムボックス(ITEM BOX)";
        JDialog dialog = new JDialog((Frame) null, title, true);
        dialog.setSize(620, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("MS ゴシック", Font.BOLD, 22));
        titleLabel.setBounds(20, 15, 430, 30);
        dialog.add(titleLabel);

        JPanel itemBoxPanel = new JPanel();
        itemBoxPanel.setLayout(new GridLayout(rows, 5, 10, 10));
        itemBoxPanel.setBackground(Color.WHITE);
        itemBoxPanel.setPreferredSize(new Dimension(540, rows * 105));

        for (int i = 0; i < maxSlots; i++) {
            Item item = itembox[i];
            JButton itemButton;
            if (item != null) {
                // ★ 値段ではなくアイテム名を表示！（createItemButtonが"コイン"を自動付与する場合は別メソッド化）
                itemButton = createInventoryItemButton(item.getImagePath(), item.getName());
                int index = i;
                itemButton.addActionListener(e -> {
                    if (isSellMode) {
                        showSellItemDetailDialog(item, index, dialog);
                    } else if (isBattle) {
                        if (item instanceof EquipmentItem) {
                            showBattleEquipDetailDialog(item);
                        } else {
                            showUseItemDialog(item, index, dialog);
                        }
                    } else {
                        showMapItemDetailDialog(item, index, dialog);
                    }
                });
            } else {
                itemButton = new JButton("");
                itemButton.setFont(new Font("MS ゴシック", Font.PLAIN, 14));
                itemButton.setBackground(Color.LIGHT_GRAY);
            }
            itemBoxPanel.add(itemButton);
        }

        JScrollPane scrollPane = new JScrollPane(itemBoxPanel);
        scrollPane.setBounds(25, 60, 560, 230);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scrollPane);

        JButton closeButton = new JButton("閉じる");
        closeButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        closeButton.setBackground(Color.BLUE);
        closeButton.setForeground(Color.WHITE);
        closeButton.setBounds(475, 15, 110, 30);
        closeButton.addActionListener(e -> dialog.dispose());
        dialog.add(closeButton);

        JLabel boxCoinLabel = new JLabel("所持コイン：" + gold + "コイン");
        boxCoinLabel.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        boxCoinLabel.setBounds(300, 315, 260, 30);
        dialog.add(boxCoinLabel);

        dialog.setVisible(true);
    }

    // ★ アイテムボックス用のアイコン＋名前ボタン作成ヘルパー（「コイン」が付かない版）
    private JButton createInventoryItemButton(String imagePath, String itemName) {
        JButton btn = new JButton(itemName);
        btn.setFont(new Font("MS ゴシック", Font.BOLD, 11));
        btn.setBackground(Color.WHITE);
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        if (imagePath != null && !imagePath.isEmpty()) {
            ImageIcon icon = new ImageIcon(imagePath);
            Image img = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            btn.setIcon(new ImageIcon(img));
        }
        return btn;
    }

    // ★ 売却確認ダイアログ（「売る」と「やめる」ボタン）
    private void showSellItemDetailDialog(Item item, int slotIndex, JDialog parentBoxDialog) {
        int sellPrice = Math.max(1, item.getPrice() / 2);

        JDialog dialog = new JDialog((Frame) null, "売却確認 (SELL)", true);
        dialog.setSize(400, 280);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(Color.WHITE);

        JLabel imageLabel = new JLabel();
        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            ImageIcon originalIcon = new ImageIcon(item.getImagePath());
            Image scaledImage = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaledImage));
        }
        imageLabel.setBounds(20, 20, 100, 100);
        dialog.add(imageLabel);

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("MS ゴシック", Font.BOLD, 20));
        nameLabel.setBounds(140, 20, 230, 30);
        dialog.add(nameLabel);

        JLabel priceLabel = new JLabel("<html>売却価格: <b>" + sellPrice + " コイン</b><br>(Sell Price: " + sellPrice + " Coins)</html>");
        priceLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 15));
        priceLabel.setBounds(140, 65, 230, 60);
        dialog.add(priceLabel);

        JButton sellBtn = new JButton("売る");
        sellBtn.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        sellBtn.setBackground(Color.RED);
        sellBtn.setForeground(Color.WHITE);
        sellBtn.setBounds(140, 180, 100, 32);
        sellBtn.addActionListener(e -> {
            itembox[slotIndex] = null;
            gold += sellPrice;
            if (coinLabel != null) {
                coinLabel.setText("所持コイン：" + gold + "コイン");
            }
            GameSaveManager.updateInventorySlot(currentSaveSlot, slotIndex + 1, null);
            GameSaveManager.updateGameData(currentSaveSlot, gold, new java.sql.Timestamp(System.currentTimeMillis()));
            logTextArea.append(item.getName() + " を " + sellPrice + " コインで売却した！ (Sold " + item.getName() + " for " + sellPrice + " Coins!)\n");
            dialog.dispose();
            parentBoxDialog.dispose();
            openSellDialog(); // 続けて売れるようにボックスを再描画
        });
        dialog.add(sellBtn);

        JButton cancelBtn = new JButton("やめる");
        cancelBtn.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        cancelBtn.setBackground(Color.BLUE);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setBounds(250, 180, 100, 32);
        cancelBtn.addActionListener(e -> dialog.dispose());
        dialog.add(cancelBtn);

        dialog.setVisible(true);
    }

    // 戦闘中に装備品をクリックしたときの確認ダイアログ（「閉じる」のみ）
    private void showBattleEquipDetailDialog(Item item) {
        JDialog dialog = new JDialog((Frame) null, "装備確認", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(Color.WHITE);

        JLabel imageLabel = new JLabel();
        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            ImageIcon originalIcon = new ImageIcon(item.getImagePath());
            Image scaledImage = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaledImage));
        }
        imageLabel.setBounds(20, 20, 100, 100);
        dialog.add(imageLabel);

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("MS ゴシック", Font.BOLD, 20));
        nameLabel.setBounds(140, 20, 230, 30);
        dialog.add(nameLabel);

        JLabel effectLabel = new JLabel("効果（戦闘中は装備変更不可）");
        effectLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 14));
        effectLabel.setBounds(140, 60, 230, 30);
        dialog.add(effectLabel);

        JLabel descriptionLabel = new JLabel("<html>" + getItemDescriptionText(item) + "</html>");
        descriptionLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 14));
        descriptionLabel.setBounds(140, 90, 230, 95);
        dialog.add(descriptionLabel);

        JButton closeButton = new JButton("閉じる");
        closeButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        closeButton.setBackground(Color.BLUE);
        closeButton.setForeground(Color.WHITE);
        closeButton.setBounds(250, 200, 110, 30);
        closeButton.addActionListener(e -> dialog.dispose());
        dialog.add(closeButton);

        dialog.setVisible(true);
    }

    //戦闘中にアイテムを使用するか確認するダイアログを表示するメソッド
    private void showUseItemDialog(Item item, int itemIndex, JDialog parentDialog) {
        //1.ダイアログの設定
        JDialog dialog = new JDialog((Frame) null, "アイテム使用確認", true);
        dialog.setSize(400, 210);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        dialog.getContentPane().setBackground(Color.WHITE);

        // 2. アイテムの名前と効果を表示するラベル（getItemDescriptionTextで日英共通化）
        JLabel itemNameLabel = new JLabel(item.getName(), JLabel.CENTER);
        itemNameLabel.setFont(new Font("MS ゴシック", Font.BOLD, 20));
        itemNameLabel.setBounds(0, 15, 400, 30);
        dialog.add(itemNameLabel);

        String effectText = getItemDescriptionText(item);
        JLabel effectLabel = new JLabel(effectText, JLabel.CENTER);
        effectLabel.setFont(new Font("MS ゴシック", Font.PLAIN, 14));
        effectLabel.setBounds(10, 50, 380, 55);
        dialog.add(effectLabel);

        //3.使用ボタン
        JButton useButton = new JButton("使う");
        useButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        useButton.setBackground(Color.RED);
        useButton.setForeground(Color.WHITE);
        useButton.setBounds(80, 125, 100, 30);
        useButton.addActionListener(e -> {
            dialog.dispose();
            parentDialog.dispose();
            useItemDuringBattle(item, itemIndex);
        });
        dialog.add(useButton);

        //4.キャンセルボタン
        JButton cancelButton = new JButton("使わない");
        cancelButton.setFont(new Font("MS ゴシック", Font.BOLD, 16));
        cancelButton.setBackground(Color.BLUE);
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setBounds(220, 125, 100, 30);
        cancelButton.addActionListener(e -> {
            dialog.dispose();
        });
        dialog.add(cancelButton);

        //5.ダイアログを表示
        dialog.setVisible(true);
    }

    //戦闘中にアイテムの処理のメソッド（日英併記）
    private void useItemDuringBattle(Item item, int itemIndex) {
        Player targetPlayer = party.get(currentPlayerIndex);

        // 0. 蘇生アイテム（フェニックスの羽）
        if (item instanceof ReviveItem) {
            java.util.List<Integer> deadIndices = new java.util.ArrayList<>();
            for (int i = 0; i < party.size(); i++) {
                if (party.get(i).getHp() <= 0) {
                    deadIndices.add(i);
                }
            }
            if (deadIndices.isEmpty()) {
                logTextArea.append("倒れている味方がいないため、" + item.getName() + " は使えなかった！ (No fallen allies to revive!)\n");
                return;
            }

            String[] deadNames = new String[deadIndices.size()];
            for (int i = 0; i < deadIndices.size(); i++) {
                deadNames[i] = party.get(deadIndices.get(i)).getName();
            }
            int choice = JOptionPane.showOptionDialog(
                BattleGame.this,
                "誰を復活させますか？ (Who do you want to revive?)",
                item.getName(),
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                deadNames,
                deadNames[0]
            );
            if (choice == JOptionPane.CLOSED_OPTION) return;

            int reviveIndex = deadIndices.get(choice);
            Player reviveTarget = party.get(reviveIndex);
            String msg = item.use(reviveTarget);
            playerImageLabels[reviveIndex].setEnabled(true);
            showPopupText("+" + reviveTarget.getHp(), Color.GREEN, playerImageLabels[reviveIndex]);
            logTextArea.append(msg + " (" + reviveTarget.getName() + " was revived!)\n");

        // 1. 回復アイテム
        } else if (item instanceof HealItem) {
            if ("デバフ回復".equals(item.getType()) || item.getName().contains("Panacea")) {
                targetPlayer.cleanseDebuffs();
                showPopupText("CLEANSE!", Color.CYAN, playerImageLabels[currentPlayerIndex]);
                logTextArea.append(targetPlayer.getName() + " の悪い状態がすべて解除された！ (" + targetPlayer.getName() + "'s debuffs were cured!)\n");
            } else {
                HealItem healItem = (HealItem) item;
                int healAmount = healItem.getValue();
                targetPlayer.hp = Math.min(targetPlayer.getMaxHp(), targetPlayer.hp + healAmount);
                showPopupText("+" + healAmount, Color.GREEN, playerImageLabels[currentPlayerIndex]);
                logTextArea.append(targetPlayer.getName() + " は " + healAmount + " 回復した！ (" + targetPlayer.getName() + " recovered " + healAmount + " HP!)\n");
            }

        // 2. 逃げるアイテム
        } else if (item instanceof EscapeItem) {
            if (item.getName().contains("Camouflage")) {
                targetPlayer.setCamouflageTurns(3);
                showPopupText("HIDE!", Color.CYAN, playerImageLabels[currentPlayerIndex]);
                logTextArea.append(targetPlayer.getName() + " は隠れ布で身を隠した！（3ターン攻撃を受けない） (" + targetPlayer.getName() + " hid under the Camouflage Cloth for 3 turns!)\n");
            } else {
                EscapeItem escapeItem = (EscapeItem) item;
                int escapeChance = escapeItem.getEscapeChance();
                int randomValue = (int)(Math.random() * 100);
                if (randomValue < escapeChance) {
                    logTextArea.append(targetPlayer.getName() + " は戦闘から逃げることに成功した！ (Escaped from battle!)\n");
                    itembox[itemIndex] = null;
                    GameSaveManager.updateInventorySlot(currentSaveSlot, itemIndex + 1, null);
                    cardLayout.show(mainPanel, "MAP");
                    return;
                } else {
                    logTextArea.append(targetPlayer.getName() + " は戦闘から逃げることに失敗した… (Failed to escape...)\n");
                }
            }
        // 3. 装備アイテム
        } else if (item instanceof EquipmentItem) {
            EquipmentItem equipmentItem = (EquipmentItem) item;
            logTextArea.append(targetPlayer.getName() + " は " + equipmentItem.getName() + " を装備した！ (Equipped " + equipmentItem.getName() + "!)\n");
        }

        // 使用したアイテムをアイテムボックスから削除
        itembox[itemIndex] = null;
        GameSaveManager.updateInventorySlot(currentSaveSlot, itemIndex + 1, null);
        updateDisplay();
        updatePlayerVisuals();

        boolean isEnemyTurn = switchNextPlayer();
        if (!enemyParty.isEmpty() && isEnemyTurn) {
            startEnemyTurn();
        }
    }

    //goldのsetterメソッド
    public static void setGold(int gold) {
        BattleGame.gold = gold;
    }

    //アイテムボックスのセッターメソッド
    public static void setItemBox(Item[] loadedBox) {
        itembox = loadedBox;
    }

    //アイテムボックスの最大枠(知恵の袋)
    private int getMaxBoxSize() {
        int pouchCount = 0;
        if (party != null) {
            for (Player p : party) {
                pouchCount += p.getWisdomPouchCount();
            }
        }
        return Math.min(50, 10 + pouchCount * 5);
    }

    //アイテムボックスにアイテムを入れれるかの判定(空きがあれば入れる、空きがなければログを表示する)
    private boolean addItemToBox(Item item) {
        int maxSlots = getMaxBoxSize();
        for (int i = 0; i < maxSlots; i++) {
            if (itembox[i] == null) {
                itembox[i] = item;
                // DBの INVENTORY テーブルの該当枠 (i + 1) を即座に UPDATE
                GameSaveManager.updateInventorySlot(currentSaveSlot, i + 1, item);
                return true;
            }
        }
        logTextArea.append("アイテムボックスがいっぱいです！ " + item.getName() + " は拾えませんでした。\n");
        return false;
    }

    //強い靴の回避率を計算（1つで20%、2つ装備なら40%）
    private double getEvasionRate(Player member) {
        double rate = 0.0;
        if (member.getEquip1() != null && member.getEquip1().isStrongBoots()) rate += 0.20;
        if (member.getEquip2() != null && member.getEquip2().isStrongBoots()) rate += 0.20;
        return rate;
    }

    //大幣を装備しているか判定
    private boolean hasOhnusa(Player member) {
        return (member.getEquip1() != null && member.getEquip1().isOhnusa())
            || (member.getEquip2() != null && member.getEquip2().isOhnusa());
    }

    //コイン獲得時の計算（強欲の袋：1つにつき+5コイン、エプロン：2倍）
    private int calculateBonusCoin(int baseCoin) {
        int addCoin = 0;
        int multiplier = 1;

        for (Player member : party) {
            EquipmentItem[] eqs = { member.getEquip1(), member.getEquip2() };
            for (EquipmentItem eq : eqs) {
                if (eq != null) {
                    if (eq.isGreedPouch()) {
                        addCoin += 5; // 強欲の袋1つにつき +5コイン
                    }
                    if (eq.isApron()) {
                        multiplier = 2; // エプロン 2倍
                    }
                }
            }
        }
        return (baseCoin + addCoin) * multiplier;
    }

    // 魔法6種（炎・氷・雷・水・風・岩）の追加効果のメソッド
    private void applyMagicEffect(String skillName, Player caster, Enemy target) {
        if (skillName.contains("炎")) {
            int burnDmg = Math.max(5, (int)(caster.getMgc() * 0.35));
            target.applyBurn(3, burnDmg);
            logTextArea.append(target.getName() + " は火傷を負った！（3ターン継続ダメージ）\n");
        } else if (skillName.contains("氷")) {
            if (Math.random() < 0.35) {
                target.setFrozen(true);
                logTextArea.append(target.getName() + " は凍りついた！（1ターン行動不能）\n");
            }
        } else if (skillName.contains("雷")) {
            target.applyAtkDown(3);
            logTextArea.append(target.getName() + " は攻撃力が下がった！\n");
        } else if (skillName.contains("水")) {
            target.applyMgcDown(3);
            logTextArea.append(target.getName() + " は魔力が下がった！\n");
        } else if (skillName.contains("風")) {
            if (!tailwindActive) {
                tailwindActive = true;
                logTextArea.append("味方全体の回避率が上がった！\n");
            }
        }
    }

    // キャラクターが現在使える技一覧を文字列にまとめるメソッド
    private String formatCharacterSkills(Player p) {
        if (p == null || p.getSkills() == null || p.getSkills().isEmpty()) {
            return "なし";
        }
        java.util.List<String> skillNames = new java.util.ArrayList<>();
        for (Skill s : p.getSkills()) {
            if (s.getType() != null && s.getType().equals("召喚")) {
                skillNames.add("召喚：" + s.getName() + "(HP-" + s.getHpCost() + ")");
            } else {
                skillNames.add(s.getName());
            }
        }
        return String.join(" / ", skillNames);
    }

}