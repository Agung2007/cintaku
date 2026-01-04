import javax.swing.*;
import java.awt.*;

public class DeteksiSwingGUI extends JFrame {

    private JTextField tfTidur, tfScreen, tfAktivitas, tfAir;
    private JTextArea taHasil;

    public DeteksiSwingGUI() {
        setTitle("Deteksi Kebiasaan Harian");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Color bg = new Color(245, 247, 250);
        Color card = Color.WHITE;
        Color primary = new Color(52, 152, 219);

        setLayout(new BorderLayout());
        getContentPane().setBackground(bg);

        // ===== JUDUL =====
        JLabel title = new JLabel("Deteksi Kebiasaan Harian", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(primary);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        // ===== CARD =====
        JPanel cardPanel = new JPanel(new BorderLayout(20, 20));
        cardPanel.setBackground(card);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // ===== FORM =====
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(card);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfTidur = field();
        tfScreen = field();
        tfAktivitas = field();
        tfAir = field();

        addRow(form, gbc, 0, "Jam Tidur (jam)", tfTidur);
        addRow(form, gbc, 1, "Screen Time (jam)", tfScreen);
        addRow(form, gbc, 2, "Aktivitas Fisik (menit)", tfAktivitas);
        addRow(form, gbc, 3, "Air Minum (gelas)", tfAir);

        // ===== BUTTON =====
        JButton btn = new JButton("Analisis Kebiasaan");
        btn.setBackground(primary);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> proses());

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(card);
        btnPanel.add(btn);

        // ===== HASIL =====
        taHasil = new JTextArea(6, 20);
        taHasil.setEditable(false);
        taHasil.setFont(new Font("Consolas", Font.PLAIN, 14));
        taHasil.setLineWrap(true);
        taHasil.setWrapStyleWord(true);

        JScrollPane hasil = new JScrollPane(taHasil);
        hasil.setBorder(BorderFactory.createTitledBorder("Hasil Analisis"));

        cardPanel.add(form, BorderLayout.NORTH);
        cardPanel.add(btnPanel, BorderLayout.CENTER);
        cardPanel.add(hasil, BorderLayout.SOUTH);

        // ===== CENTER WRAPPER =====
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(bg);
        center.add(cardPanel);

        add(center, BorderLayout.CENTER);

        setVisible(true);
    }

    private JTextField field() {
        JTextField f = new JTextField(15);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return f;
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int y, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = y;
        gbc.weightx = 0;
        p.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        p.add(field, gbc);
    }

    private void proses() {
        try {
            int tidur = Integer.parseInt(tfTidur.getText());
            int screen = Integer.parseInt(tfScreen.getText());
            int aktivitas = Integer.parseInt(tfAktivitas.getText());
            int air = Integer.parseInt(tfAir.getText());

            taHasil.setText(Deteksi.analisis(tidur, screen, aktivitas, air));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Semua input harus berupa angka!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new DeteksiSwingGUI();
    }
}
