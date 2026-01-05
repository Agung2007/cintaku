import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DeteksiSwingGUI extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JTextField tfTidur, tfScreen, tfAktivitas, tfAir;
    private JSlider sliderTidur, sliderScreen, sliderAktivitas, sliderAir;
    private int tidur, screen, aktivitas, air;
    private String hasilAnalisis;
    
    // Color Scheme
    private final Color PRIMARY = new Color(37, 99, 235);
    private final Color SUCCESS = new Color(16, 185, 129);
    private final Color WARNING = new Color(245, 158, 11);
    private final Color DANGER = new Color(239, 68, 68);
    private final Color BG_LIGHT = new Color(248, 250, 252);
    private final Color CARD_BG = Color.WHITE;
    private final Color TEXT_PRIMARY = new Color(31, 41, 55);
    private final Color TEXT_SECONDARY = new Color(107, 114, 128);

    public DeteksiSwingGUI() {
        setTitle("💤 Deteksi Kebiasaan Harian");
        setSize(500, 750); // DITINGGIKAN untuk kotak saran lebih besar
        setMinimumSize(new Dimension(450, 700));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_LIGHT);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BG_LIGHT);

        mainPanel.add(panelTidur(), "TIDUR");
        mainPanel.add(panelScreen(), "SCREEN");
        mainPanel.add(panelAktivitas(), "AKTIVITAS");
        mainPanel.add(panelAir(), "AIR");

        add(mainPanel);
        cardLayout.show(mainPanel, "TIDUR");
        setVisible(true);
        
        // Enter key navigation
        setupKeyboardNavigation();
    }

    // ================= TEMPLATE PANEL DENGAN IKON =================
    private JPanel basePanel(
            String title,
            String icon,
            String question,
            int step,
            JPanel inputPanel,
            Runnable nextAction,
            Runnable prevAction
    ) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // HEADER PANEL
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BG_LIGHT);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Progress indicator
        JPanel progressPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        progressPanel.setBackground(BG_LIGHT);
        for (int i = 1; i <= 4; i++) {
            JLabel dot = new JLabel("●");
            dot.setFont(new Font("Segoe UI", Font.BOLD, 16));
            dot.setForeground(i == step ? PRIMARY : (i < step ? SUCCESS : new Color(209, 213, 219)));
            progressPanel.add(dot);
        }
        
        JLabel lblStep = new JLabel("Langkah " + step + " dari 4");
        lblStep.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStep.setForeground(TEXT_SECONDARY);
        lblStep.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(progressPanel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(lblStep);

        // CONTENT PANEL (CARD)
        JPanel contentCard = new JPanel();
        contentCard.setLayout(new BoxLayout(contentCard, BoxLayout.Y_AXIS));
        contentCard.setBackground(CARD_BG);
        contentCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(16, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));

        // Icon and Title
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        titlePanel.setBackground(CARD_BG);
        
        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(TEXT_PRIMARY);
        
        titlePanel.add(lblIcon);
        titlePanel.add(lblTitle);

        // Question
        JLabel lblQuestion = new JLabel("<html><div style='text-align: center;'>" + question + "</div></html>");
        lblQuestion.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblQuestion.setForeground(TEXT_SECONDARY);
        lblQuestion.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentCard.add(titlePanel);
        contentCard.add(Box.createVerticalStrut(25));
        contentCard.add(lblQuestion);
        contentCard.add(Box.createVerticalStrut(30));
        contentCard.add(inputPanel);
        contentCard.add(Box.createVerticalStrut(40));

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(CARD_BG);

        if (prevAction != null) {
            JButton btnBack = createButton("← Kembali", TEXT_SECONDARY, new Color(243, 244, 246));
            btnBack.addActionListener(e -> prevAction.run());
            buttonPanel.add(btnBack);
        }

        JButton btnNext = createButton(
            step == 4 ? " Lihat Hasil" : "Lanjut →",
            PRIMARY,
            new Color(239, 246, 255)
        );
        btnNext.addActionListener(e -> nextAction.run());
        buttonPanel.add(btnNext);

        contentCard.add(buttonPanel);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentCard, BorderLayout.CENTER);

        return panel;
    }

    // ================= CUSTOM ROUNDED BORDER =================
    class RoundBorder extends LineBorder {
        private int radius;
        
        public RoundBorder(int radius, Color color) {
            super(color, 1);
            this.radius = radius;
        }
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getLineColor());
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
    }

    // ================= CREATE STYLED BUTTON =================
    private JButton createButton(String text, Color textColor, Color bgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw rounded background
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Draw border
                g2.setColor(textColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(textColor);
        btn.setBackground(bgColor);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        
        // Hover effect
        btn.addMouseListener(new MouseAdapter() {
            private Color originalText = textColor;
            private Color originalBg = bgColor;
            
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(originalText.darker());
                btn.setBackground(originalBg.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(originalText);
                btn.setBackground(originalBg);
            }
        });
        
        return btn;
    }

    // ================= PANEL INPUT DENGAN SLIDER =================
    private JPanel panelTidur() {
        tfTidur = new JTextField();
        tfTidur.setDocument(new LimitedDocument(2));
        
        sliderTidur = new JSlider(1, 10, 7);
        styleSlider(sliderTidur, " jam");
        
        sliderTidur.addChangeListener(e -> {
            if (!sliderTidur.getValueIsAdjusting()) {
                tfTidur.setText(String.valueOf(sliderTidur.getValue()));
            }
        });
        
        tfTidur.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override
            public void update() {
                try {
                    int value = Integer.parseInt(tfTidur.getText());
                    if (value >= 1 && value <= 10) {
                        sliderTidur.setValue(value);
                    }
                } catch (NumberFormatException e) {}
            }
        });
        
        JPanel inputPanel = createInputPanel(tfTidur, sliderTidur, "jam");
        
        return basePanel(
            "Jam Tidur",
            "💤",
            "Berapa jam Anda tidur setiap hari?",
            1,
            inputPanel,
            () -> {
                int v = validasi(tfTidur, 1, 10, "Jam tidur");
                if (v != -1) {
                    tidur = v;
                    slideToPanel("SCREEN");
                }
            },
            null
        );
    }

    private JPanel panelScreen() {
        tfScreen = new JTextField();
        tfScreen.setDocument(new LimitedDocument(2));
        
        sliderScreen = new JSlider(0, 24, 4);
        styleSlider(sliderScreen, " jam");
        
        sliderScreen.addChangeListener(e -> {
            if (!sliderScreen.getValueIsAdjusting()) {
                tfScreen.setText(String.valueOf(sliderScreen.getValue()));
            }
        });
        
        tfScreen.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override
            public void update() {
                try {
                    int value = Integer.parseInt(tfScreen.getText());
                    if (value >= 0 && value <= 24) {
                        sliderScreen.setValue(value);
                    }
                } catch (NumberFormatException e) {}
            }
        });
        
        JPanel inputPanel = createInputPanel(tfScreen, sliderScreen, "jam");
        
        return basePanel(
            "Screen Time",
            "📱",
            "Berapa lama screen time Anda sehari?",
            2,
            inputPanel,
            () -> {
                int v = validasi(tfScreen, 0, 24, "Screen time");
                if (v != -1) {
                    screen = v;
                    slideToPanel("AKTIVITAS");
                }
            },
            () -> slideToPanel("TIDUR")
        );
    }

    private JPanel panelAktivitas() {
        tfAktivitas = new JTextField();
        tfAktivitas.setDocument(new LimitedDocument(3));
        
        sliderAktivitas = new JSlider(0, 300, 30);
        styleSlider(sliderAktivitas, " menit");
        
        sliderAktivitas.addChangeListener(e -> {
            if (!sliderAktivitas.getValueIsAdjusting()) {
                tfAktivitas.setText(String.valueOf(sliderAktivitas.getValue()));
            }
        });
        
        tfAktivitas.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override
            public void update() {
                try {
                    int value = Integer.parseInt(tfAktivitas.getText());
                    if (value >= 0 && value <= 300) {
                        sliderAktivitas.setValue(value);
                    }
                } catch (NumberFormatException e) {}
            }
        });
        
        JPanel inputPanel = createInputPanel(tfAktivitas, sliderAktivitas, "menit");
        
        return basePanel(
            "Aktivitas Fisik",
            "🏃",
            "Berapa menit aktivitas fisik Anda?",
            3,
            inputPanel,
            () -> {
                int v = validasi(tfAktivitas, 0, 300, "Aktivitas fisik");
                if (v != -1) {
                    aktivitas = v;
                    slideToPanel("AIR");
                }
            },
            () -> slideToPanel("SCREEN")
        );
    }

    private JPanel panelAir() {
        tfAir = new JTextField();
        tfAir.setDocument(new LimitedDocument(2));
        
        sliderAir = new JSlider(0, 20, 8);
        styleSlider(sliderAir, " gelas");
        
        sliderAir.addChangeListener(e -> {
            if (!sliderAir.getValueIsAdjusting()) {
                tfAir.setText(String.valueOf(sliderAir.getValue()));
            }
        });
        
        tfAir.getDocument().addDocumentListener(new SimpleDocumentListener() {
            @Override
            public void update() {
                try {
                    int value = Integer.parseInt(tfAir.getText());
                    if (value >= 0 && value <= 20) {
                        sliderAir.setValue(value);
                    }
                } catch (NumberFormatException e) {}
            }
        });
        
        JPanel inputPanel = createInputPanel(tfAir, sliderAir, "gelas");
        
        return basePanel(
            "Air Minum",
            "💧",
            "Berapa gelas air yang Anda minum?",
            4,
            inputPanel,
            () -> {
                int v = validasi(tfAir, 0, 20, "Air minum");
                if (v != -1) {
                    air = v;
                    tampilkanHasil();
                }
            },
            () -> slideToPanel("AKTIVITAS")
        );
    }

    // ================= STYLE SLIDER =================
    private void styleSlider(JSlider slider, String suffix) {
        slider.setMajorTickSpacing(slider.getMaximum() / 4);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        slider.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        slider.setForeground(TEXT_PRIMARY);
        
        slider.setUI(new javax.swing.plaf.basic.BasicSliderUI(slider) {
            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(PRIMARY);
                g2d.fillOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);
            }
            
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Track background
                g2d.setColor(new Color(229, 231, 235));
                g2d.fillRoundRect(trackRect.x, trackRect.y + trackRect.height/2 - 2, 
                                 trackRect.width, 4, 2, 2);
                
                // Track fill
                int fillWidth = (int) ((double) slider.getValue() / slider.getMaximum() * trackRect.width);
                g2d.setColor(PRIMARY);
                g2d.fillRoundRect(trackRect.x, trackRect.y + trackRect.height/2 - 2, 
                                 fillWidth, 4, 2, 2);
            }
        });
    }

    // ================= CREATE INPUT PANEL =================
    private JPanel createInputPanel(JTextField textField, JSlider slider, String unit) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BG);
        
        // Text input with unit
        JPanel textPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        textPanel.setBackground(CARD_BG);
        
        textField.setPreferredSize(new Dimension(80, 45));
        textField.setFont(new Font("Segoe UI", Font.BOLD, 18));
        textField.setHorizontalAlignment(JTextField.CENTER);
        textField.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(8, new Color(209, 213, 219)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        JLabel unitLabel = new JLabel(unit);
        unitLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        unitLabel.setForeground(TEXT_SECONDARY);
        
        textPanel.add(textField);
        textPanel.add(unitLabel);
        
        // Slider
        slider.setPreferredSize(new Dimension(300, 60));
        
        panel.add(textPanel);
        panel.add(Box.createVerticalStrut(25));
        panel.add(slider);
        
        return panel;
    }

    // ================= PANEL HASIL DENGAN VISUALISASI =================
    private void tampilkanHasil() {
        hasilAnalisis = Deteksi.analisis(tidur, screen, aktivitas, air);
        
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // HEADER
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(BG_LIGHT);
        
        JLabel title = new JLabel(" Hasil Analisis");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Evaluasi kebiasaan harian Anda");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitle);
        headerPanel.add(Box.createVerticalStrut(20));

        // CONTENT CARD
        JPanel contentCard = new JPanel();
        contentCard.setLayout(new BoxLayout(contentCard, BoxLayout.Y_AXIS));
        contentCard.setBackground(CARD_BG);
        contentCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(16, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        // Score Visualization
        int skor = calculateScore();
        JPanel scorePanel = createScorePanel(skor);
        contentCard.add(scorePanel);
        contentCard.add(Box.createVerticalStrut(25));
        
        // Category Cards
        contentCard.add(createCategoryCard(" Tidur", tidur + " jam", 
            tidur >= 7 && tidur <= 9 ? SUCCESS : 
            tidur >= 5 ? WARNING : DANGER));
        contentCard.add(Box.createVerticalStrut(10));
        
        contentCard.add(createCategoryCard(" Screen Time", screen + " jam", 
            screen <= 4 ? SUCCESS : 
            screen <= 6 ? WARNING : DANGER));
        contentCard.add(Box.createVerticalStrut(10));
        
        contentCard.add(createCategoryCard(" Aktivitas", aktivitas + " menit", 
            aktivitas >= 30 ? SUCCESS : 
            aktivitas >= 15 ? WARNING : DANGER));
        contentCard.add(Box.createVerticalStrut(10));
        
        contentCard.add(createCategoryCard(" Air Minum", air + " gelas", 
            air >= 8 ? SUCCESS : 
            air >= 5 ? WARNING : DANGER));
        contentCard.add(Box.createVerticalStrut(25));

        // Analysis Result - KOTAK SARAN DIPERBESAR
        JTextArea hasil = new JTextArea(hasilAnalisis);
        hasil.setEditable(false);
        hasil.setFont(new Font("Consolas", Font.PLAIN, 13));
        hasil.setLineWrap(true);
        hasil.setWrapStyleWord(true);
        hasil.setBackground(new Color(243, 244, 246));
        hasil.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(8, new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JScrollPane scroll = new JScrollPane(hasil);
        scroll.setPreferredSize(new Dimension(420, 180)); // DIPERBESAR
        scroll.setMaximumSize(new Dimension(420, 180));   // DIPERBESAR
        
        contentCard.add(scroll);
        contentCard.add(Box.createVerticalStrut(25));

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(CARD_BG);

        JButton btnUlang = createButton(" Mulai Ulang", TEXT_SECONDARY, new Color(243, 244, 246));
        btnUlang.addActionListener(e -> {
            resetForm();
            slideToPanel("TIDUR");
        });

        JButton btnPDF = createButton(" Download PDF", PRIMARY, new Color(239, 246, 255));
        btnPDF.addActionListener(e -> downloadPDF());

        buttonPanel.add(btnUlang);
        buttonPanel.add(btnPDF);
        
        contentCard.add(buttonPanel);

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentCard, BorderLayout.CENTER);

        mainPanel.add(panel, "HASIL");
        slideToPanel("HASIL");
    }

    // ================= SCORE CALCULATION =================
    private int calculateScore() {
        int skor = 0;
        if (tidur >= 7 && tidur <= 9) skor += 2;
        else if (tidur >= 5) skor += 1;
        else skor -= 2;

        if (screen <= 4) skor += 2;
        else if (screen <= 6) skor += 0;
        else skor -= 2;

        if (aktivitas >= 30) skor += 2;
        else if (aktivitas >= 15) skor += 1;
        else skor -= 1;

        if (air >= 8) skor += 2;
        else if (air >= 5) skor += 1;
        else skor -= 1;
        
        return skor;
    }

    // ================= SCORE PANEL =================
    private JPanel createScorePanel(int skor) {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0));
        panel.setBackground(CARD_BG);
        
        // Circular Progress
        JPanel circlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int diameter = 80;
                int x = (getWidth() - diameter) / 2;
                int y = (getHeight() - diameter) / 2;
                
                // Background circle
                g2.setColor(new Color(229, 231, 235));
                g2.fillOval(x, y, diameter, diameter);
                
                // Progress arc
                double progress = (skor + 8) / 16.0; // Normalize to 0-1
                int arcAngle = (int) (progress * 360);
                
                Color scoreColor = skor >= 6 ? SUCCESS : 
                                 skor >= 2 ? WARNING : DANGER;
                g2.setColor(scoreColor);
                g2.fillArc(x, y, diameter, diameter, 90, -arcAngle);
                
                // Center text
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                String scoreText = skor >= 0 ? "+" + skor : String.valueOf(skor);
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(scoreText);
                int textHeight = fm.getHeight();
                g2.drawString(scoreText, 
                    (getWidth() - textWidth) / 2, 
                    (getHeight() + textHeight / 2) / 2);
                
                // Label
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(TEXT_SECONDARY);
                String label = "Skor";
                textWidth = g2.getFontMetrics().stringWidth(label);
                g2.drawString(label, 
                    (getWidth() - textWidth) / 2, 
                    (getHeight() + textHeight / 2) / 2 + 20);
            }
        };
        
        circlePanel.setPreferredSize(new Dimension(100, 100));
        
        // Status Panel
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setBackground(CARD_BG);
        
        String statusText = "";
        Color statusColor = TEXT_PRIMARY;
        
        if (skor >= 6) {
            statusText = "SEHAT ";
            statusColor = SUCCESS;
        } else if (skor >= 2) {
            statusText = "PERLU PERBAIKAN ";
            statusColor = WARNING;
        } else {
            statusText = "TIDAK SEHAT ";
            statusColor = DANGER;
        }
        
        JLabel status = new JLabel(statusText);
        status.setFont(new Font("Segoe UI", Font.BOLD, 18));
        status.setForeground(statusColor);
        
        JLabel desc = new JLabel("<html><div style='text-align: center; width: 150px;'>"
            + "Berdasarkan input dan analisis sistem</div></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(TEXT_SECONDARY);
        
        statusPanel.add(status);
        statusPanel.add(Box.createVerticalStrut(5));
        statusPanel.add(desc);
        
        panel.add(circlePanel);
        panel.add(statusPanel);
        
        return panel;
    }

    // ================= CATEGORY CARD =================
    private JPanel createCategoryCard(String title, String value, Color color) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20));
        panel.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(8, new Color(color.getRed(), color.getGreen(), color.getBlue(), 100)),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        panel.setMaximumSize(new Dimension(400, 50));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(color);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        valueLabel.setForeground(color);
        
        panel.add(titleLabel, BorderLayout.WEST);
        panel.add(valueLabel, BorderLayout.EAST);
        
        return panel;
    }

    // ================= SLIDE ANIMATION =================
    private void slideToPanel(String panelName) {
        Timer timer = new Timer(10, null);
        final int[] x = {0};
        
        timer.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                x[0] += 20;
                if (x[0] >= getWidth()) {
                    cardLayout.show(mainPanel, panelName);
                    mainPanel.setLocation(0, 0);
                    timer.stop();
                } else {
                    mainPanel.setLocation(-x[0], 0);
                }
            }
        });
        timer.start();
    }

    // ================= RESET FORM =================
    private void resetForm() {
        tfTidur.setText("7");
        tfScreen.setText("4");
        tfAktivitas.setText("30");
        tfAir.setText("8");
        
        sliderTidur.setValue(7);
        sliderScreen.setValue(4);
        sliderAktivitas.setValue(30);
        sliderAir.setValue(8);
    }

    // ================= KEYBOARD NAVIGATION =================
    private void setupKeyboardNavigation() {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "next");
        getRootPane().getActionMap().put("next", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Component focus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                if (focus instanceof JTextField) {
                    ((JTextField)focus).transferFocus();
                }
            }
        });
        
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "back");
        getRootPane().getActionMap().put("back", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String current = getCurrentCard();
                if (current.equals("SCREEN")) slideToPanel("TIDUR");
                else if (current.equals("AKTIVITAS")) slideToPanel("SCREEN");
                else if (current.equals("AIR")) slideToPanel("AKTIVITAS");
                else if (current.equals("HASIL")) slideToPanel("AIR");
            }
        });
    }
    
    private String getCurrentCard() {
        for (java.awt.Component comp : mainPanel.getComponents()) {
            if (comp.isVisible()) {
                return comp.getName();
            }
        }
        return "TIDUR";
    }

    // ================= VALIDASI =================
    private int validasi(JTextField field, int min, int max, String label) {
        try {
            int v = Integer.parseInt(field.getText().trim());
            if (v < min || v > max) {
                showError(field, label + " harus antara " + min + " - " + max);
                return -1;
            }
            clearError(field);
            return v;
        } catch (NumberFormatException e) {
            showError(field, label + " harus berupa angka");
            return -1;
        }
    }
    
    private void showError(JTextField field, String message) {
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(8, DANGER),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        field.setToolTipText(message);
        field.requestFocus();
    }
    
    private void clearError(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(8, new Color(209, 213, 219)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        field.setToolTipText(null);
    }

    // ================= PDF FUNCTION (FIXED - NO FINAL VARIABLE ERROR) =================
    private void downloadPDF() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan PDF");
        
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        fileChooser.setSelectedFile(new File("Hasil_Analisis_" + timestamp + ".pdf"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            // BUAT FINAL COPY untuk menghindari error
            final File fileToSaveFinal = ensurePdfExtension(fileChooser.getSelectedFile());
            
            // Show loading dialog
            JDialog loadingDialog = createLoadingDialog();
            
            // Generate PDF in background
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    generatePDF(fileToSaveFinal);
                    return null;
                }
                
                @Override
                protected void done() {
                    loadingDialog.dispose();
                    try {
                        get(); // Check for exceptions
                        showSuccessMessage(fileToSaveFinal);
                    } catch (Exception ex) {
                        showErrorMessage(ex);
                    }
                }
            };
            
            // Show loading and start worker
            Timer showTimer = new Timer(100, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    loadingDialog.setVisible(true);
                }
            });
            showTimer.setRepeats(false);
            showTimer.start();
            
            worker.execute();
        }
    }
    
    // Helper method untuk memastikan ekstensi .pdf
    private File ensurePdfExtension(File file) {
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            return new File(file.getAbsolutePath() + ".pdf");
        }
        return file;
    }
    
    // Helper method untuk membuat loading dialog
    private JDialog createLoadingDialog() {
        JDialog loading = new JDialog(this, "Membuat PDF...", true);
        loading.setSize(250, 120);
        loading.setLocationRelativeTo(this);
        loading.setLayout(new BorderLayout());
        
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel label = new JLabel("⏳ Sedang membuat PDF...");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setPreferredSize(new Dimension(200, 20));
        
        content.add(label);
        content.add(Box.createVerticalStrut(15));
        content.add(progressBar);
        
        loading.add(content, BorderLayout.CENTER);
        loading.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        
        return loading;
    }
    
    // Helper method untuk menampilkan pesan sukses
    private void showSuccessMessage(File file) {
        JOptionPane.showMessageDialog(
            this,
            "✅ PDF berhasil disimpan di:\n" + file.getAbsolutePath(),
            "Sukses",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    // Helper method untuk menampilkan pesan error
    private void showErrorMessage(Exception ex) {
        JOptionPane.showMessageDialog(
            this,
            "❌ Gagal menyimpan PDF:\n" + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
    
    // Method generate PDF
    private void generatePDF(File file) throws Exception {
        com.itextpdf.text.Document document = new com.itextpdf.text.Document();
        com.itextpdf.text.pdf.PdfWriter.getInstance(document, new FileOutputStream(file));
        
        document.open();
        
        com.itextpdf.text.Font titleFont = com.itextpdf.text.FontFactory.getFont(
            com.itextpdf.text.FontFactory.HELVETICA_BOLD, 20);
        com.itextpdf.text.Font headerFont = com.itextpdf.text.FontFactory.getFont(
            com.itextpdf.text.FontFactory.HELVETICA_BOLD, 12);
        com.itextpdf.text.Font normalFont = com.itextpdf.text.FontFactory.getFont(
            com.itextpdf.text.FontFactory.HELVETICA, 11);
        
        com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph(
            "LAPORAN ANALISIS KEBIASAAN HARIAN", titleFont);
        title.setAlignment(com.itextpdf.text.Paragraph.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);
        
        String date = new SimpleDateFormat("dd MMMM yyyy HH:mm").format(new Date());
        com.itextpdf.text.Paragraph datePara = new com.itextpdf.text.Paragraph(
            "Tanggal: " + date, normalFont);
        datePara.setAlignment(com.itextpdf.text.Paragraph.ALIGN_CENTER);
        datePara.setSpacingAfter(30);
        document.add(datePara);
        
        com.itextpdf.text.Paragraph dataHeader = new com.itextpdf.text.Paragraph(
            "DATA INPUT", headerFont);
        dataHeader.setSpacingAfter(15);
        document.add(dataHeader);
        
        String inputData = 
            "1. Jam Tidur          : " + tidur + " jam\n" +
            "2. Screen Time       : " + screen + " jam\n" +
            "3. Aktivitas Fisik   : " + aktivitas + " menit\n" +
            "4. Air Minum         : " + air + " gelas\n\n";
            
        document.add(new com.itextpdf.text.Paragraph(inputData, normalFont));
        
        com.itextpdf.text.Paragraph hasilHeader = new com.itextpdf.text.Paragraph(
            "HASIL ANALISIS", headerFont);
        hasilHeader.setSpacingAfter(15);
        document.add(hasilHeader);
        
        String pdfHasil = hasilAnalisis.replace("", "[SEHAT]")
                                      .replace("", "[PERHATIAN]")
                                      .replace("", "[TIDAK SEHAT]");
        
        document.add(new com.itextpdf.text.Paragraph(pdfHasil, normalFont));
        
        document.close();
    }

    // ================= HELPER CLASSES =================
    class LimitedDocument extends javax.swing.text.PlainDocument {
        private int limit;
        
        public LimitedDocument(int limit) {
            this.limit = limit;
        }
        
        @Override
        public void insertString(int offset, String str, javax.swing.text.AttributeSet attr) 
                throws javax.swing.text.BadLocationException {
            if (str == null) return;
            
            if ((getLength() + str.length()) <= limit) {
                super.insertString(offset, str, attr);
            }
        }
    }
    
    abstract class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        public abstract void update();
        
        @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
        @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
        @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            
            new DeteksiSwingGUI();
        });
    }
}