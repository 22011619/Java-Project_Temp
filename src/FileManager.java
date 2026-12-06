import java.io.*;

public class FileManager {
    private final File saveFile;

    public FileManager(String filePath) {
        this.saveFile = new File(filePath);
    }

    public boolean hasSaveFile() {
        return saveFile.exists() && saveFile.isFile() && saveFile.length() > 0;
    }

    public void save(Player player, Target target) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(saveFile))) {
            bw.write(player.getDollar() + "," + player.getAtk() + "," + player.getUpgradeCost());
            bw.newLine();
            bw.write(target.getStage() + "," + target.getName() + "," + target.getMaxHp() + "," + target.getCurHP());
        }
    }

    public void load(Player player, Target target) throws IOException {
        if (!hasSaveFile()) {
            throw new FileNotFoundException("저장된 세이브 파일이 없습니다.");
        }

        try (BufferedReader br = new BufferedReader(new FileReader(saveFile))) {
            String playerLine = br.readLine();
            String targetLine = br.readLine();

            if (playerLine == null || targetLine == null) {
                throw new IOException("세이브 파일 형식이 올바르지 않습니다.");
            }

            String[] pData = playerLine.split(",");
            int dollar = Integer.parseInt(pData[0].trim());
            int atk = Integer.parseInt(pData[1].trim());
            int upgradeCost = Integer.parseInt(pData[2].trim());

            String[] tData = targetLine.split(",");
            int stage = Integer.parseInt(tData[0].trim());
            String name = tData[1].trim();
            int maxHp = Integer.parseInt(tData[2].trim());
            int curHP = Integer.parseInt(tData[3].trim());

            if (dollar < 0 || atk <= 0 || upgradeCost <= 0 || stage <= 0 || maxHp <= 0 || curHP < 0 || curHP > maxHp || name.isEmpty()) {
                throw new IOException("세이브 파일에 유효하지 않은 수치가 포함되어 있습니다.");
            }

            player.restore(dollar, atk, upgradeCost);
            target.restore(stage, name, maxHp, curHP);

        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            throw new IOException("세이브 파일 데이터가 손상되었습니다.", e);
        }
    }
}