public class Player {
    private int dollar;
    private int atk;
    private int upgradeCost;

    public Player() {
        reset();
    }

    public void attack(Target target) {
        if (target == null || !target.isAlive()) return;
        int dealt = target.takeDamage(this.atk);
        this.dollar += dealt;
    }

    public boolean canUpgrade() {
        return dollar >= upgradeCost;
    }

    public boolean upgrade() {
        if (!canUpgrade()) return false;
        dollar -= upgradeCost;
        atk += 1;
        upgradeCost = Math.max(upgradeCost + 1, (int) (upgradeCost * 1.5));
        return true;
    }

    public void reset() {
        this.dollar = 0;
        this.atk = 1;
        this.upgradeCost = 10;
    }

    public void restore(int dollar, int atk, int upgradeCost) {
        this.dollar = dollar;
        this.atk = atk;
        this.upgradeCost = upgradeCost;
    }

    public int getDollar() { return dollar; }
    public int getAtk() { return atk; }
    public int getUpgradeCost() { return upgradeCost; }
}