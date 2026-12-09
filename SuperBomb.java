public class SuperBomb extends Item {
    private int bombDamage;

    public SuperBomb(String name, int bombDamage) {
        super(name);
        this.bombDamage = bombDamage;
    }

    @Override
    public String use(Player player, Enemy enemy) {
        int newHp = Math.max(0, enemy.getHp() - bombDamage);
        enemy.setHp(newHp);
        return "💣 " + getName() + " EXPLODED!! " + enemy.getName()
                + " लाई सीधा " + bombDamage + " DAMAGE लाग्यो!";
    }
}