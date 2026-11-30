import java.io.*;

public class FileManager {
    private final File saveFile;

    public FileManager(String filePath) {
        saveFile = new File(filePath);
    }

    public boolean hasSaveFile() {
        return saveFile.exists() && saveFile.isFile() && saveFile.length() > 0;
    }

    public void save(Player p, Target t) throws IOException { // 파일에 데이터 저장
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(saveFile))) {
            bw.write(p.getAtk() + ",");
            bw.write(p.getDollar() + ",");
            bw.write(p.getCost());
            bw.newLine();

            bw.write(t.getName() + ",");
            bw.write(t.getMaxHp() + ",");
            bw.write(t.getCurHp() + ",");
            bw.write(t.getStage());
        }
    }

    public void load(Player p, Target t) throws IOException { // 파일에서 데이터 불러오기
            try (BufferedReader br = new BufferedReader(new FileReader(saveFile))) {
                String[] pData = br.readLine().split(",");
                p.restore(
                        Integer.parseInt(pData[0]),
                        Integer.parseInt(pData[1]),
                        Integer.parseInt(pData[2])
                );

                String[] tData = br.readLine().split(",");
                t.restore(
                        tData[0],
                        Integer.parseInt(tData[1]),
                        Integer.parseInt(tData[2])
                );
            }
    }
}
