import java.util.ArrayList;
import java.util.List;

public class Enemy extends Character {
    private int rewardExp;
    private int dropCoin;
    private List<Skill> skills = new ArrayList<>(); // DBから読み込む敵のスキル一覧
    private String imagePath; // 敵の画像パス

    //状態異常・デバフ管理用フィールド
    private int burnTurns = 0;      // 火傷の残りターン
    private int burnDamage = 0;     // 火傷の毎ターンダメージ
    private boolean frozen = false; // 凍結状態（1回行動不能）
    private int atkDownTurns = 0;   // 感電（攻撃力ダウン）の残りターン
    private int mgcDownTurns = 0;   // 水浸し（魔力ダウン）の残りターン
    private int damageUpTurns = 0;  // 受上（被ダメージ増加）の残りターン

    // DBのENEMYテーブルの値をそのまま使って生成するコンストラクタ
    public Enemy(String name, int hp, int atk, int mgc, String imagePath, int rewardExp, int dropCoin) {
        super(name, hp, atk, mgc, imagePath, 1);
        this.rewardExp = rewardExp;
        this.dropCoin = dropCoin;
        this.imagePath = imagePath;
    }

    public String getImagePath() {
        return this.imagePath;
    }

    // 攻撃力取得（感電中は0.7倍になる）
    public int getAtk() {
        if (atkDownTurns > 0) {
            return Math.max(1, (int)(this.atk * 0.7));
        }
        return this.atk;
    }

    // 魔力取得（水浸し中は0.7倍になる）
    @Override
    public int getMgc() {
        if (mgcDownTurns > 0) {
            return Math.max(1, (int)(this.mgc * 0.7));
        }
        return this.mgc;
    }

    public void setAtk(int atk) {
        this.atk = atk;
    }

    // 状態異常の付与・管理メソッド
    public void applyBurn(int turns, int damage) {
        this.burnTurns = turns;
        this.burnDamage = Math.max(1, damage);
    }

    public int getBurnTurns() { return burnTurns; }
    public int getBurnDamage() { return burnDamage; }
    public void decrementBurnTurns() { if (burnTurns > 0) burnTurns--; }

    public boolean isFrozen() { return frozen; }
    public void setFrozen(boolean frozen) { this.frozen = frozen; }

    public void applyAtkDown(int turns) { this.atkDownTurns = turns; }
    public int getAtkDownTurns() { return atkDownTurns; }
    public void decrementAtkDownTurns() { if (atkDownTurns > 0) atkDownTurns--; }

    public void applyMgcDown(int turns) { this.mgcDownTurns = turns; }
    public int getMgcDownTurns() { return mgcDownTurns; }
    public void decrementMgcDownTurns() { if (mgcDownTurns > 0) mgcDownTurns--; }

    public int getRewardExp() {
        return this.rewardExp;
    }

    public void setRewardExp(int rewardExp) {
        this.rewardExp = rewardExp;
    }

    public int getDropCoin() {
        return this.dropCoin;
    }

    public void setDropCoin(int dropCoin) {
        this.dropCoin = dropCoin;
    }

    public List<Skill> getSkills() {
        return this.skills;
    }

    public void setSkills(List<Skill> skills) {
        this.skills = skills;
    }

    public void applyDamageUp(int turns) { this.damageUpTurns = turns; }
    public int getDamageUpTurns() { return damageUpTurns; }
    public void decrementDamageUpTurns() { if (damageUpTurns > 0) damageUpTurns--; }
    // 受上中は1.3倍ダメージ
    public double getDamageTakenMultiplier() { return (damageUpTurns > 0) ? 1.3 : 1.0; } 
}