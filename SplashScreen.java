import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JWindow {

    public SplashScreen(){

        setSize(500,300);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(15,23,42));
        panel.setLayout(new BorderLayout());

        JLabel title = new JLabel("Decoy File Sharing", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(true);
        progress.setBackground(Color.BLACK);
        progress.setForeground(new Color(37,99,235));

        panel.add(title, BorderLayout.CENTER);
        panel.add(progress, BorderLayout.SOUTH);

        add(panel);

        setVisible(true);

        try {
            Thread.sleep(2500); // 2.5 sec loading
        } catch (Exception e) {}

        dispose();
        new Main().setVisible(true);
    }
}
