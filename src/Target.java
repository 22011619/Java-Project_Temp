public class Target implements Damageable {
    private String name;
    private int maxHp;
    private int curHp;
    private int stage;
    private String imagePath;

    public Target() {
        this("C", 100, 1, "C.png");
    }

    public Target(String name, int maxHp, int stage, String imagePath) {
        this.name = name;
        this.maxHp = maxHp;
        curHp = maxHp;
        this.stage=stage;
        this.imagePath = imagePath;
    }

    public String getName() {
        return name;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurHp() {
        return curHp;
    }

    public int getStage() {
        return stage;
    }

    public void restore(String name, int maxHp, int curHp) {
        this.name = name;
        this.maxHp = maxHp;
        this.curHp = curHp;
    }

    @Override
    public void takeDamage(int amount) {
        if (curHp >= amount)
            curHp -= amount;
        // 사망 처리
    }

    // 스테이지 별 이름, 스탯 작성
    public Target stage1() {
        return new Target("C", 100, 1, "C.png");
    }
}
