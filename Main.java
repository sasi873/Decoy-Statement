import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {

    private int mouseX, mouseY;

    public Main(){

        setUndecorated(true);
        setSize(700,450);
        setLocationRelativeTo(null);
        setBackground(new Color(0,0,0,0));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setShape(new java.awt.geom.RoundRectangle2D.Double(
                0, 0, 700, 450, 30, 30));

        // ===== BACKGROUND =====
        JPanel background = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(15,23,42),
                        0, getHeight(), new Color(30,41,59)
                );

                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        background.setLayout(new BorderLayout());
        setContentPane(background);

        // ===== TOP BAR =====
        JPanel topPanel = createTopBar();
        background.add(topPanel, BorderLayout.NORTH);

        // ===== CENTER CONTENT =====
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        background.add(centerPanel, BorderLayout.CENTER);

        centerPanel.add(Box.createVerticalStrut(70));

        // Lock image
        ImageIcon lockIcon = new ImageIcon("lock.png");
        Image img = lockIcon.getImage().getScaledInstance(160, 160, Image.SCALE_SMOOTH);
        JLabel lockLabel = new JLabel(new ImageIcon(img));
        lockLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(lockLabel);

        centerPanel.add(Box.createVerticalStrut(20));

        JLabel tagline = new JLabel(
                "AES-Based Secure Decoy File Sharing System");
        tagline.setForeground(new Color(180,180,180));
        tagline.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Securely Embedding Confidential Files Within Decoy Containers");
        subtitle.setForeground(new Color(140,140,140));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(subtitle);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(tagline);

        // ===== BUTTONS =====
        JButton encodeBtn = new JButton("Encode File");
        JButton decodeBtn = new JButton("Decode File");

        styleMainButton(encodeBtn);
        styleMainButton(decodeBtn);

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnPanel.add(encodeBtn);
        btnPanel.add(decodeBtn);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0,0,40,0));

        background.add(btnPanel, BorderLayout.SOUTH);

        // ===== ACTIONS =====
        encodeBtn.addActionListener(e -> {
            new EncodeFrame().setVisible(true);
            dispose();
        });

        decodeBtn.addActionListener(e -> {
            new DecodeFrame().setVisible(true);
            dispose();
        });
    }

    // ===== CREATE TOP BAR =====
    private JPanel createTopBar() {

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        topPanel.setOpaque(false);
        topPanel.setPreferredSize(new Dimension(700, 35));

        JButton minimizeBtn = new JButton("—");
        JButton closeBtn = new JButton("\u00D7");

        styleWindowButton(minimizeBtn);
        styleWindowButton(closeBtn);

        minimizeBtn.addActionListener(e -> setState(JFrame.ICONIFIED));
        closeBtn.addActionListener(e -> System.exit(0));

        topPanel.add(minimizeBtn);
        topPanel.add(closeBtn);

        // Drag window
        topPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });

        topPanel.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent e) {
                setLocation(e.getXOnScreen() - mouseX,
                        e.getYOnScreen() - mouseY);
            }
        });

        return topPanel;
    }

    // ===== BUTTON STYLE =====
    private void styleMainButton(JButton btn){
        btn.setBackground(new Color(37,99,235));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setPreferredSize(new Dimension(180,45));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(59,130,246));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(37,99,235));
            }
        });
    }

    // ===== WINDOW BUTTON STYLE =====
    private void styleWindowButton(JButton btn){

        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(40,25));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseEntered(java.awt.event.MouseEvent evt) {

                if(btn.getText().equals("\u00D7")){
                    btn.setOpaque(true);
                    btn.setBackground(new Color(220,38,38));
                } else {
                    btn.setOpaque(true);
                    btn.setBackground(new Color(255,255,255,40));
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setOpaque(false);
            }
        });
    }

    public static void main(String[] args){
        new SplashScreen();
    }
}
