import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.file.Files;

public class DecodeFrame extends JFrame {

    private File encryptedFile;

    public DecodeFrame() {

        setUndecorated(true);
        setSize(700, 550);
        setLocationRelativeTo(null);
        setBackground(new Color(0,0,0,0));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setShape(new RoundRectangle2D.Double(
                0,0,700,550,30,30));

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

        // ===== TOP BAR =====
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

        // ===== CENTER =====
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel,BoxLayout.Y_AXIS));
        background.add(centerPanel,BorderLayout.CENTER);

        centerPanel.add(Box.createVerticalStrut(30));

        JLabel title = new JLabel("Decode Secret File");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI",Font.BOLD,20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(title);

        centerPanel.add(Box.createVerticalStrut(30));

        // ===== FILE FIELD =====
        JTextField fileField = createStyledField();
        fileField.setEditable(false);

        JButton browseBtn = new JButton("Select Encrypted File");
        styleMainButton(browseBtn);

        browseBtn.addActionListener(e->{
            JFileChooser fc = new JFileChooser();
            if(fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION){
                encryptedFile = fc.getSelectedFile();
                fileField.setText(encryptedFile.getAbsolutePath());
            }
        });

        addField(centerPanel,"Encrypted File",fileField,browseBtn);

        // ===== PASSWORD =====
        centerPanel.add(label("Password"));
        centerPanel.add(Box.createVerticalStrut(5));

        JPasswordField passwordField = new JPasswordField();
        styleInputField(passwordField);
        passwordField.setEchoChar('•');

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
        JButton decodeBtn = new JButton("Decode");
        JButton backBtn = new JButton("Back");

        styleMainButton(decodeBtn);
        styleMainButton(backBtn);

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnPanel.add(decodeBtn);
        btnPanel.add(Box.createHorizontalStrut(15));
        btnPanel.add(backBtn);

        centerPanel.add(btnPanel);

        // ================= DECODE LOGIC =================
        decodeBtn.addActionListener(e->{

            if(encryptedFile==null){
                JOptionPane.showMessageDialog(this,
                        "Select encrypted file!");
                return;
            }

            String password =
                    new String(passwordField.getPassword()).trim();

            if(password.isEmpty()){
                JOptionPane.showMessageDialog(this,
                        "Enter password!");
                return;
            }

            try {

                byte[] allBytes =
                        Files.readAllBytes(encryptedFile.toPath());

                byte[] marker =
                        "<<DEC0Y>>".getBytes("UTF-8");

                int markerIndex = -1;

                for (int i = 0;
                     i <= allBytes.length - marker.length;
                     i++) {

                    boolean found = true;

                    for (int j = 0;
                         j < marker.length;
                         j++) {

                        if (allBytes[i + j]
                                != marker[j]) {
                            found = false;
                            break;
                        }
                    }

                    if (found) {
                        markerIndex = i;
                        break;
                    }
                }

                if (markerIndex == -1) {
                    JOptionPane.showMessageDialog(this,
                            "Invalid encrypted file!");
                    return;
                }

                ByteArrayInputStream bis =
                        new ByteArrayInputStream(
                                allBytes,
                                markerIndex + marker.length,
                                allBytes.length
                                        - markerIndex
                                        - marker.length);

                DataInputStream dis =
                        new DataInputStream(bis);

                int nameLength = dis.readInt();
                byte[] nameBytes =
                        new byte[nameLength];
                dis.readFully(nameBytes);

                String originalName =
                        new String(nameBytes,
                                "UTF-8");

                // ===== SAVE DIALOG WITH CORRECT NAME =====
                JFileChooser saveChooser =
                        new JFileChooser();

                saveChooser.setDialogTitle(
                        "Save Decoded File");

                saveChooser.setSelectedFile(
                        new File(originalName));

                if (saveChooser.showSaveDialog(this)
                        != JFileChooser.APPROVE_OPTION)
                    return;

                File outputFile =
                        saveChooser.getSelectedFile();

                JDialog loading =
                        createLoadingDialog();

                SwingWorker<Void,Void> worker =
                        new SwingWorker<>() {

                    protected Void doInBackground()
                            throws Exception {

                        AESUtil.decryptFile(
                                dis,
                                outputFile,
                                password);

                        return null;
                    }

                    protected void done() {
                        loading.dispose();
                        try {
                            get();
                            JOptionPane.showMessageDialog(
                                    DecodeFrame.this,
                                    "File Decoded Successfully!");
                        } catch (Exception ex) {

    try {

        RandomAccessFile raf =
                new RandomAccessFile(encryptedFile, "rw");

        byte[] allBytes =
                Files.readAllBytes(encryptedFile.toPath());

        byte[] marker =
                "<<DEC0Y>>".getBytes("UTF-8");

        int markerIndex = -1;

        for (int i = 0;
             i <= allBytes.length - marker.length;
             i++) {

            boolean found = true;

            for (int j = 0;
                 j < marker.length;
                 j++) {

                if (allBytes[i + j]
                        != marker[j]) {
                    found = false;
                    break;
                }
            }

            if (found) {
                markerIndex = i;
                break;
            }
        }

        if (markerIndex != -1) {

            long hiddenStart = markerIndex;
            long hiddenLength =
                    encryptedFile.length()
                            - hiddenStart;

            byte[] wipeBuffer =
                    new byte[4096];

            java.security.SecureRandom random =
                    new java.security.SecureRandom();

            // 🔥 Overwrite 3 passes
            for (int pass = 0; pass < 3; pass++) {

                raf.seek(hiddenStart);

                long remaining = hiddenLength;

                while (remaining > 0) {

                    random.nextBytes(wipeBuffer);

                    int writeSize =
                            (int)Math.min(
                                    wipeBuffer.length,
                                    remaining);

                    raf.write(wipeBuffer,0,writeSize);

                    remaining -= writeSize;
                }
            }

            // 🔥 Truncate file to fake only
            raf.setLength(markerIndex);
        }

        raf.close();

    } catch (Exception ignored) {}

    JOptionPane.showMessageDialog(
            DecodeFrame.this,
            "Wrong Password!\nSecure Data Permanently Destroyed.");
}

                    }
                };

                worker.execute();
                loading.setVisible(true);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid file format!");
            }
        });

        backBtn.addActionListener(e->{
            new Main().setVisible(true);
            dispose();
        });
    }

    // ===== UI HELPERS =====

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
        field.setBorder(
                BorderFactory.createEmptyBorder(8,12,8,12));
    }

    private void styleMainButton(JButton btn){
        btn.setBackground(new Color(37,99,235));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(170,40));
    }

    private void styleWindowButton(JButton btn){
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
    }

    private JDialog createLoadingDialog(){
        JDialog dialog =
                new JDialog(this,
                        "Decoding...",true);

        dialog.setSize(250,120);
        dialog.setLocationRelativeTo(this);

        JLabel label = new JLabel(
                "Decoding, please wait...",
                SwingConstants.CENTER);

        JProgressBar bar =
                new JProgressBar();
        bar.setIndeterminate(true);

        dialog.setLayout(new BorderLayout());
        dialog.add(label,BorderLayout.CENTER);
        dialog.add(bar,BorderLayout.SOUTH);

        return dialog;
    }
}
