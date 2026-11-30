import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

public class GameFrame extends JFrame {
    private Player player = new Player();
    private Target target = new Target();
    private FileManager fm = new FileManager("save.txt");

    private JLabel goldLabel;
    private JLabel atkLabel;
    private JLabel targetNameLabel;
    private JProgressBar hpBar;
    private JLabel targetImageLabel;
    private JButton upgradeButton;
    private JButton cheatButton;
    private JButton resetButton;
    private JMenuItem saveItem;
    private JMenuItem loadItem;

    public GameFrame() {
        super("Java Punch");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Container c = getContentPane();
        setVisible(true);
        setLayout(new BorderLayout());

        initMenuBar();
        initTopPanel();
        initCenterPanel();
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("파일(F)");
        saveItem = new JMenuItem("저장하기");
        loadItem = new JMenuItem("불러오기");
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private void initTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        // 상단 스탯, 적 이름, 체력바
        JLabel dollarLabel = new JLabel(player.getDollar() + " $");
        dollarLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 35));
        JLabel atkLabel = new JLabel("ATK: " + player.getDmg());
        atkLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 35));

        JPanel targetHeader = new JPanel(new GridLayout(2, 1, 0, 8));
        targetHeader.setOpaque(false);

        targetNameLabel = new JLabel("", SwingConstants.CENTER);
        targetNameLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 36));

        hpBar = new JProgressBar(0, target.getMaxHp());
        hpBar.setValue(target.getCurHp());
        hpBar.setStringPainted(true);
        hpBar.setForeground(new Color(220, 30, 30));
        hpBar.setBackground(Color.WHITE);
        hpBar.setFont(new Font("Malgun Gothic", Font.BOLD, 20));
        hpBar.setBorder(new LineBorder(Color.BLACK, 2));

        targetHeader.add(targetNameLabel);
        targetHeader.add(hpBar);

        topPanel.add(dollarLabel, BorderLayout.WEST);
        topPanel.add(targetHeader, BorderLayout.CENTER);
        topPanel.add(atkLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
    }

    // 중앙 적
    private void initCenterPanel() {
        targetImageLabel = new JLabel("", SwingConstants.CENTER);
        targetImageLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(targetNameLabel, BorderLayout.CENTER);
    }

    private void initBottomPanel() {
        JPanel bottomPanel = new JPanel(new GridBagLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        cheatButton = createStyledButton("치트", 18, Color.WHITE, 90, 45);
        upgradeButton = createStyledButton("", 20, Color.WHITE, 200, 100);
        resetButton = createStyledButton("처음부터", 18, new Color(255, 30, 30), 110, 45);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.SOUTHWEST;
        bottomPanel.add(cheatButton, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.SOUTH;
        bottomPanel.add(upgradeButton, gbc);

        gbc.gridx = 2;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.SOUTHEAST;
        bottomPanel.add(resetButton, gbc);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JButton createStyledButton(String text, int fontSize, Color bgColor, int width, int height) {
        JButton button = new JButton(text);
        button.setFont(new Font("Malgun Gothic", Font.BOLD, fontSize));
        button.setFocusPainted(false);
        button.setBackground(bgColor);
        button.setBorder(new LineBorder(Color.BLACK, 2, true));
        button.setPreferredSize(new Dimension(width, height));
        return button;
    }

    private void bindEvents() {
        targetImageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                player.attack(target);
                if (!target.isAlive()) {
                    target.nextStage();
                }
                refreshUI();
            }
        });

        upgradeButton.addActionListener(e -> {
            if (player.upgrade()) {
                refreshUI();
            }
        });

        cheatButton.addActionListener(e -> {
            player.addDollar(100);
            refreshUI();
        });

        resetButton.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "처음부터 다시 시작하시겠습니까?", "초기화", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                player.reset();
                target.reset();
                refreshUI();
            }
        });

        saveItem.addActionListener(e -> {
            try {
                fm.save(player, target);
                refreshUI();
                JOptionPane.showMessageDialog(this, "저장 완료!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "저장 실패: " + ex.getMessage());
            }
        });

        loadItem.addActionListener(e -> {
            try {
                fm.load(player, target);
                refreshUI();
                JOptionPane.showMessageDialog(this, "불러오기 완료!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "불러오기 실패: " + ex.getMessage());
            }
        });
    }

    private void refreshUI() {
        dollarLabel.setText(player.getDollar() + " $");
        atkLabel.setText("ATK: " + player.getAtk());
        targetNameLabel.setText("Stage " + target.getStage() + " - " + target.getName());

        hpBar.setMaximum(target.getMaxHp());
        hpBar.setValue(target.getCurHp());
        hpBar.setString(target.getCurHp() + " / " + target.getMaxHp());

        updateTargetImage(target.getImagePath());

        upgradeButton.setText("<html><center>강화<br>+" + player.getAtk() + " → +" + (player.getAtk() + 1) + "<br>$" + player.getUpgradeCost() + "</center></html>");
        upgradeButton.setEnabled(player.canUpgrade());
        loadItem.setEnabled(fm.hasSaveFile());
    }

    private void updateTargetImage(String imagePath) {
        if (imageCache.containsKey(imagePath)) {
            targetImageLabel.setIcon(imageCache.get(imagePath));
            targetImageLabel.setText("");
            return;
        }

        File imgFile = new File(imagePath);
        if (imgFile.exists()) {
            ImageIcon rawIcon = new ImageIcon(imagePath);
            Image scaledImg = rawIcon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
            ImageIcon scaledIcon = new ImageIcon(scaledImg);
            imageCache.put(imagePath, scaledIcon);

            targetImageLabel.setIcon(scaledIcon);
            targetImageLabel.setText("");
        } else {
            targetImageLabel.setIcon(null);
            targetImageLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 100));
            targetImageLabel.setText(target.getName());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JavaPunchFrame().setVisible(true));
    }
}