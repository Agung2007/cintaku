import javax.swing.*;
import java.awt.*;

public class DeteksiSwingGUI extends JFrame {

    private JTextField tfTidur, tfScreen, tfAktivitas, tfAir;
    private JTextArea taHasil;

    public DeteksiSwingGUI() {

        setTitle("Deteksi Kebiasaan Harian");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ===== PANEL UTAMA =====
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ===== JUDUL =====
        JLabel title = new JLabel("Deteksi Kebiasaan Harian", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(52, 152, 219));
        mainPanel.add(title, BorderLayout.NORTH);

        // ===== PANEL INPUT =====
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Input Data"));

        tfTidur = new JTextField();
        tfScreen = new JTextField();
        tfAktivitas = new JTextField();
        tfAir = new JTextField();

        inputPanel.add(new JLabel("Jam Tidur"));
        inputPanel.add(tfTidur);

        inputPanel.add(new JLabel("Screen Time (jam)"));
        inputPanel.add(tfScreen);

        inputPanel.add(new JLabel("Aktivitas Fisik (menit)"));
        inputPanel.add(tfAktivitas);

        inputPanel.add(new JLabel("Air Minum (gelas)"));
        inputPanel.add(tfAir);

        // ===== TOMBOL =====
        JButton btnAnalisis = new JButton("Analisis");
        btnAnalisis.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAnalisis.addActionListener(e -> prosesAnalisis());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnAnalisis);

        // ===== PANEL HASIL =====
        taHasil = new JTextArea(7, 20);
        taHasil.setEditable(false);
        taHasil.setFont(new Font("Consolas", Font.PLAIN, 14));
        taHasil.setBorder(BorderFactory.createTitledBorder("Hasil Analisis"));

        JScrollPane scroll = new JScrollPane(taHasil);

        // ===== GABUNG =====
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);
        centerPanel.add(scroll, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        setVisible(true);
    }

    private void prosesAnalisis() {
        try {
            int tidur = Integer.parseInt(tfTidur.getText());
            int screen = Integer.parseInt(tfScreen.getText());
            int aktivitas = Integer.parseInt(tfAktivitas.getText());
            int air = Integer.parseInt(tfAir.getText());

            String hasil = Deteksi.analisis(tidur, screen, aktivitas, air);
            taHasil.setText(hasil);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Semua input harus berupa angka!",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new DeteksiSwingGUI();
    }
}
