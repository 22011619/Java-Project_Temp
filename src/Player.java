public class Player implements Attacker {
    private int atk;
    private int dollar;
    private int cost;

    public Player() {
        this(1, 0, 30);
    }

    public Player(int atk, int dollar, int cost) {
        this.atk = atk;
        this.dollar = dollar;
        this.cost = cost;
    }

    public int getAtk() {
        return atk;
    }

    public int getDollar() {
        return dollar;
    }

    public int getCost() {
        return cost;
    }


    public void restore(int atk, int dollar, int cost) {
        this.atk = atk;
        this.dollar = dollar;
        this.cost = cost;
    }

    @Override
    public void attack(Damageable target) {
        target.takeDamage(atk);
    }

    public void upgrade(int amount) {
        atk += amount;
    }
}