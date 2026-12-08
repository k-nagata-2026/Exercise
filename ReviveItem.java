public class ReviveItem extends Item {
    public ReviveItem(int dbNo, String name, int price, String type, int value, String imagePath) {
        super(dbNo, name, price, type, value, imagePath);
    }

    @Override
    public String use(Player targetPlayer) {
        // すでに生きている場合は使えない
        if (targetPlayer.getHp() > 0) {
            return targetPlayer.getName() + " はすでに生きている！";
        }
        // 最大HPの半分で復活させる
        int reviveHp = Math.max(1, targetPlayer.getMaxHp() / 2);
        targetPlayer.setHp(reviveHp);
        return targetPlayer.getName() + " は " + getName() + " の力で息を吹き返した！（HP: " + reviveHp + "）";
    }

    // 戦闘中に使えるかの判断
    @Override
    public boolean canUseInBattle() {
        return true;
    }
}