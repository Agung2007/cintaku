import javax.swing.*;
import java.awt.*;

public class DeteksiSwingGUI extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    private JTextField tfTidur, tfScreen, tfAktivitas, tfAir;

    private int tidur, screen, aktivitas, air;

    public DeteksiSwingGUI() {
        setTitle("Deteksi Kebiasaan Harian");
        setSize(440, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(new Color(245, 247, 250));

        mainPanel.add(panelTidur(), "TIDUR");
        mainPanel.add(panelScreen(), "SCREEN");
        mainPanel.add(panelAktivitas(), "AKTIVITAS");
        mainPanel.add(panelAir(), "AIR");

        add(mainPanel);
        cardLayout.show(mainPanel, "TIDUR");
        setVisible(true);
    }

    // ================= TEMPLATE PANEL =================
    private JPanel basePanel(
            String title,
            String question,
            int step,
            JTextField field,
            Runnable nextAction
    ) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel lblStep = new JLabel("Langkah " + step + " dari 4");
        lblStep.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblStep.setForeground(Color.GRAY);
        lblStep.setAlignmentX(Component.CENTER_ALIGNMENT);

        JProgressBar progress = new JProgressBar(0, 4);
        progress.setValue(step);
        progress.setMaximumSize(new Dimension(320, 12));
        progress.setForeground(new Color(37, 99, 235));
        progress.setBackground(new Color(229, 231, 235));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblQuestion = new JLabel(question);
        lblQuestion.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblQuestion.setForeground(Color.DARK_GRAY);
        lblQuestion.setAlignmentX(Component.CENTER_ALIGNMENT);

        field.setMaximumSize(new Dimension(300, 40));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setHorizontalAlignment(JTextField.CENTER);

        JButton btn = new JButton(step == 4 ? "Proses" : "Lanjut");
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(140, 40));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(37, 99, 235));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> nextAction.run());

        panel.add(lblStep);
        panel.add(Box.createVerticalStrut(12));
        panel.add(progress);
        panel.add(Box.createVerticalStrut(35));
        panel.add(lblTitle);
        panel.add(Box.createVerticalStrut(12));
        panel.add(lblQuestion);
        panel.add(Box.createVerticalStrut(25));
        panel.add(field);
        panel.add(Box.createVerticalStrut(30));
        panel.add(btn);

        return panel;
    }

    // ================= PANEL INPUT =================
    private JPanel panelTidur() {
        tfTidur = new JTextField();
        return basePanel(
                "Jam Tidur",
                "Masukkan jam tidur (1 - 10 jam)",
                1,
                tfTidur,
                () -> {
                    int v = validasi(tfTidur, 1, 10, "Jam tidur");
                    if (v != -1) {
                        tidur = v;
                        cardLayout.show(mainPanel, "SCREEN");
                    }
                }
        );
    }

    private JPanel panelScreen() {
        tfScreen = new JTextField();
        return basePanel(
                "Screen Time",
                "Masukkan screen time (0 - 24 jam)",
                2,
                tfScreen,
                () -> {
                    int v = validasi(tfScreen, 0, 24, "Screen time");
                    if (v != -1) {
                        screen = v;
                        cardLayout.show(mainPanel, "AKTIVITAS");
                    }
                }
        );
    }

    private JPanel panelAktivitas() {
        tfAktivitas = new JTextField();
        return basePanel(
                "Aktivitas Fisik",
                "Masukkan aktivitas fisik (0 - 300 menit)",
                3,
                tfAktivitas,
                () -> {
                    int v = validasi(tfAktivitas, 0, 300, "Aktivitas fisik");
                    if (v != -1) {
                        aktivitas = v;
                        cardLayout.show(mainPanel, "AIR");
                    }
                }
        );
    }

    private JPanel panelAir() {
        tfAir = new JTextField();
        return basePanel(
                "Air Minum",
                "Masukkan air minum (0 - 20 gelas)",
                4,
                tfAir,
                () -> {
                    int v = validasi(tfAir, 0, 20, "Air minum");
                    if (v != -1) {
                        air = v;
                        tampilkanHasil();
                    }
                }
        );
    }

    // ================= HASIL =================
    private void tampilkanHasil() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Hasil Analisis");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea hasil = new JTextArea(
                Deteksi.analisis(tidur, screen, aktivitas, air)
        );
        hasil.setEditable(false);
        hasil.setFont(new Font("Consolas", Font.PLAIN, 14));
        hasil.setLineWrap(true);
        hasil.setWrapStyleWord(true);
        hasil.setBackground(new Color(243, 244, 246));
        hasil.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scroll = new JScrollPane(hasil);
        scroll.setMaximumSize(new Dimension(340, 240));

        JButton ulang = new JButton("Mulai Ulang");
        ulang.setAlignmentX(Component.CENTER_ALIGNMENT);
        ulang.setMaximumSize(new Dimension(160, 40));
        ulang.setFont(new Font("Segoe UI", Font.BOLD, 14));
        ulang.setBackground(new Color(107, 114, 128));
        ulang.setForeground(Color.WHITE);
        ulang.setFocusPainted(false);
        ulang.addActionListener(e -> {
            tfTidur.setText("");
            tfScreen.setText("");
            tfAktivitas.setText("");
            tfAir.setText("");
            cardLayout.show(mainPanel, "TIDUR");
        });

        panel.add(title);
        panel.add(Box.createVerticalStrut(20));
        panel.add(scroll);
        panel.add(Box.createVerticalStrut(30));
        panel.add(ulang);

        mainPanel.add(panel, "HASIL");
        cardLayout.show(mainPanel, "HASIL");
    }

    // ================= VALIDASI =================
    private int validasi(JTextField field, int min, int max, String label) {
        try {
            int v = Integer.parseInt(field.getText().trim());
            if (v < min || v > max) {
                JOptionPane.showMessageDialog(
                        this,
                        label + " harus antara " + min + " - " + max,
                        "Input Tidak Valid",
                        JOptionPane.WARNING_MESSAGE
                );
                return -1;
            }
            return v;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    label + " harus berupa angka",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );
            return -1;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DeteksiSwingGUI::new);
    }
}
