import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class EncodeFrame extends JFrame {

    private File fakeFile;
    private File secretFile;

    public EncodeFrame() {

        setUndecorated(true);
        setSize(700, 550);
        setLocationRelativeTo(null);
        setBackground(new Color(0,0,0,0));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setShape(new RoundRectangle2D.Double(
                0, 0, 700, 550, 30, 30));

        // ===== BACKGROUND =====
        JPanel background = new JPanel(){
            protected void paintComponent(Graphics g){
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0,0,new Color(15,23,42),
                        0,getHeight(),new Color(30,41,59));
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };

        background.setLayout(new BorderLayout());
        setContentPane(background);
        background.add(createTopBar(), BorderLayout.NORTH);


        // ===== TOP PANEL =====
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,5));
        topPanel.setOpaque(false);

        JButton minimizeBtn = new JButton("—");
        JButton closeBtn = new JButton("\u00D7");

        styleWindowButton(minimizeBtn);
        styleWindowButton(closeBtn);

        topPanel.add(minimizeBtn);
        topPanel.add(closeBtn);
        background.add(topPanel,BorderLayout.NORTH);

        minimizeBtn.addActionListener(e->setState(JFrame.ICONIFIED));
        closeBtn.addActionListener(e->System.exit(0));

        // ===== CENTER PANEL =====
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel,BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(centerPanel);
        scroll.setBorder(null);
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);

        background.add(scroll,BorderLayout.CENTER);

        centerPanel.add(Box.createVerticalStrut(40));

        JLabel title = new JLabel("Encode Secret File");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI",Font.BOLD,20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(title);

        centerPanel.add(Box.createVerticalStrut(30));

        // ===== FIELDS =====
        JTextField fakeField = createStyledField();
        JTextField secretField = createStyledField();

        fakeField.setEditable(false);
        secretField.setEditable(false);

        JButton fakeBtn = new JButton("Select Fake File");
        JButton secretBtn = new JButton("Select Secret File");

        styleMainButton(fakeBtn);
        styleMainButton(secretBtn);

        fakeBtn.addActionListener(e->{
            JFileChooser fc = new JFileChooser();
            if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
                fakeFile = fc.getSelectedFile();
                fakeField.setText(fakeFile.getAbsolutePath());
            }
        });

        secretBtn.addActionListener(e->{
            JFileChooser fc = new JFileChooser();
            if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
                secretFile = fc.getSelectedFile();
                secretField.setText(secretFile.getAbsolutePath());
            }
        });

        addField(centerPanel,"Fake File",fakeField,fakeBtn);
        addField(centerPanel,"Secret File",secretField,secretBtn);

        // ===== PASSWORD =====
        centerPanel.add(label("Password"));
        centerPanel.add(Box.createVerticalStrut(5));

        JPasswordField passwordField = new JPasswordField();
styleInputField(passwordField);
passwordField.setEchoChar('•');   // Force hidden initially


        JPanel passPanel = new JPanel();
        passPanel.setOpaque(false);
        passPanel.setLayout(new BoxLayout(passPanel,BoxLayout.X_AXIS));
        passPanel.setMaximumSize(new Dimension(420,38));

        JButton eyeBtn = new JButton("👁");
        eyeBtn.setBorderPainted(false);
        eyeBtn.setContentAreaFilled(false);
        eyeBtn.setForeground(Color.WHITE);

        passPanel.add(passwordField);
        passPanel.add(eyeBtn);

        centerPanel.add(passPanel);
        centerPanel.add(Box.createVerticalStrut(30));

        eyeBtn.addActionListener(e->{
            if(passwordField.getEchoChar()==0){
                passwordField.setEchoChar('•');
            } else {
                passwordField.setEchoChar((char)0);
            }
        });

        // ===== BUTTONS =====
        JButton encryptBtn = new JButton("Encrypt");
        JButton backBtn = new JButton("Back");

        styleMainButton(encryptBtn);
        styleMainButton(backBtn);

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnPanel.add(encryptBtn);
        btnPanel.add(Box.createHorizontalStrut(15));
        btnPanel.add(backBtn);

        centerPanel.add(btnPanel);
        centerPanel.add(Box.createVerticalStrut(40));

    encryptBtn.addActionListener(e -> {

    if (fakeFile == null || secretFile == null) {
        JOptionPane.showMessageDialog(this,
                "Select both files first!");
        return;
    }

    String password =
            new String(passwordField.getPassword()).trim();

    if (password.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Enter Password!");
        return;
    }

    // ⭐ Let user choose location
    JFileChooser saveChooser = new JFileChooser();
    saveChooser.setDialogTitle("Save Encrypted File");
    saveChooser.setSelectedFile(
            new File("encrypted_" + fakeFile.getName()));

    int choice =
            saveChooser.showSaveDialog(this);

    if (choice != JFileChooser.APPROVE_OPTION) {
        return;
    }

    File outputFile =
            saveChooser.getSelectedFile();

    JDialog loading = createLoadingDialog();

    SwingWorker<Void, Void> worker =
            new SwingWorker<>() {

        protected Void doInBackground()
                throws Exception {

            Files.copy(fakeFile.toPath(),
                    outputFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            try (FileOutputStream fos =
                         new FileOutputStream(outputFile, true);
                 DataOutputStream dos =
                         new DataOutputStream(fos)) {

                dos.write("<<DEC0Y>>".getBytes("UTF-8"));


                byte[] nameBytes =
                        secretFile.getName()
                                .getBytes("UTF-8");

                dos.writeInt(nameBytes.length);
                dos.write(nameBytes);

                AESUtil.encryptFile(
                        secretFile, dos, password);
            }

            return null;
        }

       protected void done() {
    loading.dispose();
    try {
        get();
        JOptionPane.showMessageDialog(
                EncodeFrame.this,
                "Encryption Successful!");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
                EncodeFrame.this,
                "Encryption Failed!");
    }
}

    };

    worker.execute();
    loading.setVisible(true);
});

backBtn.addActionListener(e -> {
    new Main().setVisible(true);
    dispose();
});
    }

    private void addField(JPanel panel,String text,
                          JTextField field,JButton btn){

        panel.add(label(text));
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btn);
        panel.add(Box.createVerticalStrut(20));
    }

    private JLabel label(String text){
        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(180,180,180));
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    private JTextField createStyledField(){
        JTextField field = new JTextField();
        styleInputField(field);
        return field;
    }

    private void styleInputField(JTextField field){
        field.setMaximumSize(new Dimension(420,38));
        field.setBackground(new Color(51,65,85));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
    }

    private void styleMainButton(JButton btn){
        btn.setBackground(new Color(37,99,235));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(170,40));
    }
    private JPanel createTopBar() {

    JPanel topPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 5));

    topPanel.setOpaque(false);

    JButton minimizeBtn = new JButton("—");
    JButton closeBtn = new JButton("\u00D7");

    styleWindowButton(minimizeBtn);
    styleWindowButton(closeBtn);

    minimizeBtn.addActionListener(
            e -> setState(JFrame.ICONIFIED));

    closeBtn.addActionListener(
            e -> System.exit(0));

    topPanel.add(minimizeBtn);
    topPanel.add(closeBtn);

    return topPanel;
}

    private JDialog createLoadingDialog() {

    JDialog dialog = new JDialog(this,
            "Encrypting...", true);

    dialog.setSize(250,120);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(new BorderLayout());

    JLabel label = new JLabel(
            "Encrypting, please wait...",
            SwingConstants.CENTER);

    JProgressBar bar = new JProgressBar();
    bar.setIndeterminate(true);

    dialog.add(label, BorderLayout.CENTER);
    dialog.add(bar, BorderLayout.SOUTH);

    return dialog;
}


    private void styleWindowButton(JButton btn){
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
    }
}
