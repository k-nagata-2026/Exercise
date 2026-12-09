import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * ゲームの「進み具合」を覚えておくクラス（難易度・NG+・実績・ローカルのランキング）。
 * パソコンの設定(Preferences)に保存されるので、ゲームを閉じても残る。
 * BattleGame.java が大きくなりすぎないように、新しい機能の一部をここに分けた。
 */
public class GameProgress {
    private static final Preferences P = Preferences.userNodeForPackage(GameProgress.class);

    // 難易度: 0 = かんたん(Easy) / 1 = ふつう(Normal) / 2 = むずかしい(Hard)
    private static final double[] ENEMY_MUL = { 0.7, 0.85, 1.05 };  // 敵の強さ（かんたん / ふつう / むずかしい）
    private static final double[] GOLD_MUL = { 0.8, 1.0, 1.5 };    // もらえるゴールド
    private static final double[] BOSS_CHANCE_MUL = { 20.0, 2.0, 1.0 }; // ボスを倒せる確率（かんたん = 40% / ふつう = 4% / むずかしい = 2%）

    // 実績: { ID, 日本語, English }
    private static final String[][] ACH = {
            { "first_win", "初勝利", "First Victory" },
            { "combo10", "10コンボ達成", "10 Combo" },
            { "no_damage", "ノーダメージで勝利", "Flawless Stage" },
            { "full_box", "アイテムボックス満タン", "Full Item Box" },
            { "armor_max", "最強の防具を手に入れた", "Obtained the Best Armor" },
            { "full_party", "3人パーティ結成", "Full Party Assembled" },
            { "boss_clear", "魔王を倒した！", "Demon King Slain!" },
            { "hard_clear", "むずかしいでクリア", "Cleared on Hard" },
            { "ng_plus", "NG+でクリア", "Cleared in NG+" },
    };

    public static int getDifficulty() {
        try {
            return Math.max(0, Math.min(2, P.getInt("difficulty", 1)));
        } catch (Exception e) {
            return 1;
        }
    }

    public static void setDifficulty(int d) {
        try {
            P.putInt("difficulty", Math.max(0, Math.min(2, d)));
        } catch (Exception e) {
            System.out.println("difficulty save failed: " + e.getMessage());
        }
    }

    public static double enemyMul() {
        return ENEMY_MUL[getDifficulty()];
    }

    public static double goldMul() {
        return GOLD_MUL[getDifficulty()];
    }

    public static double bossChanceMul() {
        return BOSS_CHANCE_MUL[getDifficulty()];
    }

    public static String difficultyName(boolean en) {
        String[] ja = { "かんたん", "ふつう", "むずかしい" };
        String[] eng = { "Easy", "Normal", "Hard" };
        return en ? eng[getDifficulty()] : ja[getDifficulty()];
    }

    // NG+（魔王を倒すたびに 1 ずつ増える。増えるほど敵が強く、ゴールドも増える）
    public static int getNgPlus() {
        try {
            return Math.max(0, P.getInt("ngplus", 0));
        } catch (Exception e) {
            return 0;
        }
    }

    public static void setNgPlus(int n) {
        try {
            P.putInt("ngplus", Math.max(0, n));
        } catch (Exception e) {
            System.out.println("ng+ save failed: " + e.getMessage());
        }
    }

    // ---- 実績 ----
    public static String[] achievementIds() {
        String[] ids = new String[ACH.length];
        for (int i = 0; i < ACH.length; i++) {
            ids[i] = ACH[i][0];
        }
        return ids;
    }

    public static boolean has(String id) {
        try {
            return P.getBoolean("ach_" + id, false);
        } catch (Exception e) {
            return false;
        }
    }

    public static String achName(String id, boolean en) {
        for (String[] a : ACH) {
            if (a[0].equals(id)) {
                return en ? a[2] : a[1];
            }
        }
        return id;
    }

    // 実績を解除する。初めて解除したときだけ true
    public static boolean unlock(String id) {
        if (has(id)) {
            return false;
        }
        try {
            P.putBoolean("ach_" + id, true);
        } catch (Exception e) {
            System.out.println("achievement save failed: " + e.getMessage());
        }
        return true;
    }

    // ---- ローカルのランキング（DBに繋がらないときの予備） ----
    public static void addLocalScore(int score, String label) {
        List<String> list = new ArrayList<>(getLocalScores());
        list.add(score + "|" + label.replace(";", " ").replace("|", " "));
        list.sort((a, b) -> Integer.compare(parseScore(b), parseScore(a)));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(5, list.size()); i++) {
            if (i > 0) {
                sb.append(";");
            }
            sb.append(list.get(i));
        }
        try {
            P.put("scores", sb.toString());
        } catch (Exception e) {
            System.out.println("score save failed: " + e.getMessage());
        }
    }

    // "スコア|ラベル" の文字列のリスト（スコアの高い順）
    public static List<String> getLocalScores() {
        List<String> list = new ArrayList<>();
        try {
            String raw = P.get("scores", "");
            if (!raw.isEmpty()) {
                for (String s : raw.split(";")) {
                    if (s.contains("|")) {
                        list.add(s);
                    }
                }
            }
        } catch (Exception e) {
            // 何もしない
        }
        return list;
    }

    private static int parseScore(String s) {
        try {
            return Integer.parseInt(s.substring(0, s.indexOf('|')));
        } catch (Exception e) {
            return 0;
        }
    }

    // ---- 初めて遊ぶときのヒントを見たか ----
    public static boolean guideSeen() {
        try {
            return P.getBoolean("guide_seen", false);
        } catch (Exception e) {
            return true;
        }
    }

    public static void setGuideSeen() {
        try {
            P.putBoolean("guide_seen", true);
        } catch (Exception e) {
            System.out.println("guide save failed: " + e.getMessage());
        }
    }

    // ---- ものがたりを見たか ----
    public static boolean storySeen() {
        try {
            return P.getBoolean("story_seen", false);
        } catch (Exception e) {
            return true;
        }
    }

    public static void setStorySeen() {
        try {
            P.putBoolean("story_seen", true);
        } catch (Exception e) {
            System.out.println("story save failed: " + e.getMessage());
        }
    }

    // ---- ステージのステータスポイント（キャラクターごと。hp / atk / mp） ----
    public static final int STAT_CAP = 10; // 1つの項目に振れる最大ポイント

    public static int getStat(String type, String stat) {
        try {
            return P.getInt("stat_" + type + "_" + stat, 0);
        } catch (Exception e) {
            return 0;
        }
    }

    public static int getFreePoints(String type) {
        try {
            return P.getInt("free_" + type, 0);
        } catch (Exception e) {
            return 0;
        }
    }

    // ポイントを増やす。全部で STAT_CAP × 3 を超えないようにする
    public static void grantStatPoints(String type, int n) {
        int used = getStat(type, "hp") + getStat(type, "atk") + getStat(type, "mp");
        int room = STAT_CAP * 3 - used - getFreePoints(type);
        int add = Math.max(0, Math.min(n, room));
        if (add > 0) {
            try {
                P.putInt("free_" + type, getFreePoints(type) + add);
            } catch (Exception e) {
                System.out.println("stat save failed: " + e.getMessage());
            }
        }
    }

    // 1ポイント使う
    public static void spendStatPoint(String type, String stat) {
        if (getFreePoints(type) <= 0 || getStat(type, stat) >= STAT_CAP) {
            return;
        }
        try {
            P.putInt("stat_" + type + "_" + stat, getStat(type, stat) + 1);
            P.putInt("free_" + type, getFreePoints(type) - 1);
        } catch (Exception e) {
            System.out.println("stat save failed: " + e.getMessage());
        }
    }

    // ---- なかま（パーティ）ON / OFF ----
    public static boolean partyOn() {
        try {
            return P.getBoolean("party_on", true);
        } catch (Exception e) {
            return true;
        }
    }

    public static void setPartyOn(boolean on) {
        try {
            P.putBoolean("party_on", on);
        } catch (Exception e) {
            System.out.println("party save failed: " + e.getMessage());
        }
    }
}
