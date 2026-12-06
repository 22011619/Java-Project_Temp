import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.HashMap;
import java.util.List;

public class JavaPunchFrame extends JFrame {
    private final Player player = new Player();
    private final Target target = new Target();
    private final FileManager fm = new FileManager("javapunch_save.csv");
    private final HashMap<String, ImageIcon> cache = new HashMap<>();

    private final JLabel dollarLabel = new JLabel();
    private final JLabel atkLabel = new JLabel();
    private final JLabel nameLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel imgLabel = new JLabel("", SwingConstants.CENTER);
    private final JProgressBar hpBar = new JProgressBar();
    private final JButton bookBtn = new JButton("적 도감");
    private final JButton upgBtn = new JButton();
    private final JButton resetBtn = new JButton("처음부터");
    private final JMenuItem saveItem = new JMenuItem("저장하기");
    private final JMenuItem loadItem = new JMenuItem("불러오기");

    public JavaPunchFrame() {
        setTitle("Java Punch");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Container c = getContentPane();
        c.setLayout(new BorderLayout());

        // 메뉴바
        JMenu menu = new JMenu("파일");
        menu.add(saveItem);
        menu.add(loadItem);
        JMenuBar bar = new JMenuBar();
        bar.add(menu);
        setJMenuBar(bar);

        // 상단 (골드 | 이름+체력 | 공격력)
        hpBar.setStringPainted(true);
        hpBar.setForeground(Color.RED);
        JPanel hpBox = new JPanel(new GridLayout(2, 1));
        hpBox.add(nameLabel);
        hpBox.add(hpBar);

        JPanel top = new JPanel(new BorderLayout(15, 0));
        top.add(dollarLabel, BorderLayout.WEST);
        top.add(hpBox, BorderLayout.CENTER);
        top.add(atkLabel, BorderLayout.EAST);
        c.add(top, BorderLayout.NORTH);

        // 중앙 (타겟 이미지)
        c.add(imgLabel, BorderLayout.CENTER);

        // 하단 (적 도감 | 강화 | 처음부터)
        JPanel bottom = new JPanel(new GridLayout(1, 3));
        bottom.add(bookBtn);
        bottom.add(upgBtn);
        bottom.add(resetBtn);
        c.add(bottom, BorderLayout.SOUTH);

        bindEvents();
        refresh();

        setSize(600, 450);
        setVisible(true);
    }

    private void bindEvents() {
        // 타겟 이미지 마우스 클릭
        imgLabel.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                player.attack(target);
                if (!target.isAlive()) {
                    target.nextStage();
                }
                refresh();
            }
        });

        // 적 도감 버튼
        bookBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showBook();
            }
        });

        // 강화 버튼
        upgBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (player.upgrade()) {
                    refresh();
                }
            }
        });

        // 처음부터 버튼
        resetBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int answer = JOptionPane.showConfirmDialog(
                        JavaPunchFrame.this, "초기화할까요?", "확인", JOptionPane.YES_NO_OPTION
                );
                if (answer == JOptionPane.YES_OPTION) {
                    player.reset();
                    target.reset();
                    refresh();
                }
            }
        });

        // 저장하기 메뉴
        saveItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    fm.save(player, target);
                    refresh();
                    JOptionPane.showMessageDialog(JavaPunchFrame.this, "저장 완료");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(JavaPunchFrame.this, "저장 실패: " + ex.getMessage());
                }
            }
        });

        // 불러오기 메뉴
        loadItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    fm.load(player, target);
                    refresh();
                    JOptionPane.showMessageDialog(JavaPunchFrame.this, "불러오기 완료");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(JavaPunchFrame.this, "불러오기 실패: " + ex.getMessage());
                }
            }
        });
    }

    private void showBook() {
        List<String[]> pool = Target.getTargetPool();
        JDialog d = new JDialog(this, "적 도감", true);
        Container dc = d.getContentPane();
        dc.setLayout(new BorderLayout());

        JLabel pic = new JLabel("", SwingConstants.CENTER);
        JLabel statLabel = new JLabel("", SwingConstants.CENTER);
        JLabel descLabel = new JLabel("", SwingConstants.CENTER);

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.add(statLabel);
        info.add(descLabel);

        JPanel btns = new JPanel(new FlowLayout());
        JButton[] pageBtns = new JButton[pool.size()];

        ActionListener pageListener = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                for (int i = 0; i < pageBtns.length; i++) {
                    if (e.getSource() == pageBtns[i]) {
                        updateBookPage(pool.get(i), i, pic, statLabel, descLabel);
                        break;
                    }
                }
            }
        };

        for (int i = 0; i < pool.size(); i++) {
            pageBtns[i] = new JButton(String.valueOf(i + 1));
            pageBtns[i].addActionListener(pageListener);
            btns.add(pageBtns[i]);
        }

        JPanel south = new JPanel(new BorderLayout());
        south.add(info, BorderLayout.CENTER);
        south.add(btns, BorderLayout.SOUTH);

        dc.add(pic, BorderLayout.CENTER);
        dc.add(south, BorderLayout.SOUTH);

        updateBookPage(pool.get(0), 0, pic, statLabel, descLabel);
        d.setSize(320, 340);
        d.setVisible(true);
    }

    private void updateBookPage(String[] preset, int index, JLabel pic, JLabel statLabel, JLabel descLabel) {
        ImageIcon icon = getIcon(preset[1]);
        pic.setIcon(icon);
        pic.setText(icon == null ? preset[0] : "");
        statLabel.setText((index + 1) + ". " + preset[0] + " (기본 HP: " + preset[2] + ")");
        descLabel.setText(preset[3]);
    }

    private void refresh() {
        dollarLabel.setText(" " + player.getDollar() + " $");
        atkLabel.setText("ATK: " + player.getAtk() + " ");
        nameLabel.setText("Stage " + target.getStage() + " - " + target.getName());

        hpBar.setMaximum(target.getMaxHp());
        hpBar.setValue(target.getCurHP());
        hpBar.setString(target.getCurHP() + " / " + target.getMaxHp());

        ImageIcon icon = getIcon(target.getImagePath());
        imgLabel.setIcon(icon);
        imgLabel.setText(icon == null ? target.getName() : "");

        upgBtn.setText("강화 (+" + player.getAtk() + " -> +" + (player.getAtk() + 1) + ") $" + player.getUpgradeCost());
        upgBtn.setEnabled(player.canUpgrade());
        loadItem.setEnabled(fm.hasSaveFile());
    }

    private ImageIcon getIcon(String path) {
        if (!cache.containsKey(path) && new File(path).exists()) {
            cache.put(path, new ImageIcon(path));
        }
        return cache.get(path);
    }
}