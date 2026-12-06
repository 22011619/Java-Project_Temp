import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Target {
    // {이름, 이미지 경로, 기본 체력, 특징}
    private static final ArrayList<String[]> TARGET_POOL = new ArrayList<>();
    static {
        TARGET_POOL.add(new String[]{"Assembly", "images/assembly.png", "10", "최초의 프로그래밍 언어이다."});
        TARGET_POOL.add(new String[]{"C", "images/c.png", "25", "어셈블리의 진화형이다. 다루기 힘들다."});
        TARGET_POOL.add(new String[]{"C++", "images/cpp.png", "40", "자바와 같은 객체지향 언어다. 여전히 다루기 힘들다."});
        TARGET_POOL.add(new String[]{"Kotlin", "images/kotlin.png", "60", "자바와 완벽히 호환되면서 간결한 문법, Null 안전성을 지녀 생산성이 높아졌다."});
    }

    private int stage;
    private String name;
    private int maxHp;
    private int curHP;
    private String imagePath;

    public Target() {
        reset();
    }

    public static List<String[]> getTargetPool() {
        return Collections.unmodifiableList(TARGET_POOL);
    }

    public int takeDamage(int amount) {
        if (amount <= 0 || !isAlive()) return 0;
        int actualDamage = Math.min(this.curHP, amount);
        this.curHP -= actualDamage;
        return actualDamage;
    }

    public boolean isAlive() {
        return curHP > 0;
    }

    public void nextStage() {
        applyStage(this.stage + 1);
    }

    public void reset() {
        applyStage(1);
    }

    private void applyStage(int targetStage) {
        this.stage = Math.max(1, targetStage);
        int index = (this.stage - 1) % TARGET_POOL.size();
        int cycle = (this.stage - 1) / TARGET_POOL.size();

        String[] preset = TARGET_POOL.get(index);
        this.name = preset[0];
        this.imagePath = preset[1];
        int baseHp = Integer.parseInt(preset[2]);

        this.maxHp = (int) (baseHp * Math.pow(2.0, cycle));
        this.curHP = this.maxHp;
    }

    public void restore(int stage, String name, int maxHp, int curHP) {
        applyStage(stage);
        this.name = name;
        this.maxHp = maxHp;
        this.curHP = curHP;
    }

    public int getStage() { return stage; }
    public String getName() { return name; }
    public int getMaxHp() { return maxHp; }
    public int getCurHP() { return curHP; }
    public String getImagePath() { return imagePath; }
}