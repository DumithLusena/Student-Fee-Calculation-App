package edu.icet;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class Main extends JFrame {

    // ─── Fee Constants ───────────────────────────────────────────────────────────
    private static final double UG4_LOCAL  = 35000.00;
    private static final double UG4_INT    = 62000.00;
    private static final double UG5_LOCAL  = 38000.00;
    private static final double UG5_INT    = 67000.00;
    private static final double UG6_LOCAL  = 42000.00;
    private static final double UG6_INT    = 72000.00;
    private static final double PG7_LOCAL  = 55000.00;
    private static final double PG7_INT    = 95000.00;
    private static final double TUTOR_LOCAL = 1500.00;
    private static final double TUTOR_INT   = 2500.00;
    private static final double REG_LOCAL   = 5000.00;
    private static final double REG_INT     = 8000.00;
    private static final double INT_SURCHARGE = 1.10;
    private static final int    MAX_TUTORING  = 10;

    // ─── Module Boundaries [Level4, Level5, Level6, Level7] ──────────────────────
    private static final int[][] MODULE_BOUNDS = {
            {3, 5}, {3, 5}, {2, 4}, {2, 4}
    };

    // ─── Design Tokens ───────────────────────────────────────────────────────────
    private static final Color BG_DARK       = new Color(10, 14, 26);
    private static final Color BG_CARD       = new Color(18, 24, 42);
    private static final Color BG_INPUT      = new Color(25, 33, 55);
    private static final Color ACCENT_GOLD   = new Color(212, 175, 55);
    private static final Color ACCENT_TEAL   = new Color(0, 188, 188);
    private static final Color TEXT_PRIMARY  = new Color(240, 238, 230);
    private static final Color TEXT_MUTED    = new Color(140, 145, 165);
    private static final Color BORDER_SUBTLE = new Color(40, 50, 80);
    private static final Color ERROR_RED     = new Color(220, 80, 80);
    private static final Color SUCCESS_GREEN = new Color(80, 200, 120);

    private static final Font FONT_DISPLAY = new Font("Georgia", Font.BOLD, 20);
    private static final Font FONT_LABEL   = new Font("Tahoma", Font.BOLD, 11);
    private static final Font FONT_INPUT   = new Font("Tahoma", Font.PLAIN, 13);
    private static final Font FONT_MONO    = new Font("Consolas", Font.PLAIN, 13);
    private static final Font FONT_SMALL   = new Font("Tahoma", Font.PLAIN, 11);

    // ─── GUI Components ───────────────────────────────────────────────────────────
    private StyledTextField nameField, idField, modulesField, tutoringField;
    private StyledComboBox  programmeCombo, levelCombo, statusCombo;
    private JTextArea       outputArea;
    private AnimatedButton  calculateBtn, clearBtn;
    private JLabel          statusLabel;
    private DecimalFormat   df = new DecimalFormat("#,##0.00");

    public Main() {
        setTitle("Saegis Campus · Fee Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 660);
        setMinimumSize(new Dimension(700, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(),     BorderLayout.NORTH);
        add(buildBody(),       BorderLayout.CENTER);
        add(buildStatusBar(),  BorderLayout.SOUTH);

        // Wire events
        calculateBtn.addActionListener(new CalculateHandler());
        clearBtn.addActionListener(new ClearHandler());
    }

    // ─── Header Panel ─────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new GradientPanel(BG_DARK, BG_CARD);
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(20, 28, 18, 28));

        // Left: logo + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel logo = new JLabel("◈");
        logo.setFont(new Font("Arial", Font.PLAIN, 30));
        logo.setForeground(ACCENT_GOLD);
        left.add(logo);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Saegis Campus");
        title.setFont(FONT_DISPLAY);
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Student Fee Invoice Calculator");
        subtitle.setFont(FONT_SMALL);
        subtitle.setForeground(ACCENT_GOLD);

        titleBox.add(title);
        titleBox.add(subtitle);
        left.add(titleBox);

        // Right: badge
        JLabel badge = new JLabel("AT 2025–2026");
        badge.setFont(new Font("Tahoma", Font.BOLD, 10));
        badge.setForeground(ACCENT_TEAL);
        badge.setBorder(new CompoundBorder(
                new LineBorder(ACCENT_TEAL, 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        header.add(left,  BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);

        // Bottom divider
        JPanel divider = new JPanel();
        divider.setPreferredSize(new Dimension(1, 1));
        divider.setBackground(ACCENT_GOLD);
        header.add(divider, BorderLayout.SOUTH);

        return header;
    }

    // ─── Body: two columns ────────────────────────────────────────────────────────
    private JPanel buildBody() {
        JPanel body = new JPanel(new GridLayout(1, 2, 0, 0));
        body.setBackground(BG_DARK);

        body.add(buildInputPanel());
        body.add(buildOutputPanel());
        return body;
    }

    // ─── Left: Input Panel ────────────────────────────────────────────────────────
    private JPanel buildInputPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_CARD);
        panel.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 0, 1, BORDER_SUBTLE),
                new EmptyBorder(24, 24, 20, 22)
        ));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(sectionLabel("STUDENT INFORMATION"));
        panel.add(Box.createVerticalStrut(10));

        panel.add(fieldGroup("Full Name",  nameField  = new StyledTextField("e.g. Asel Perera")));
        panel.add(fieldGroup("Student ID", idField    = new StyledTextField("e.g. SC-20251001")));

        panel.add(Box.createVerticalStrut(6));
        panel.add(sectionLabel("PROGRAMME DETAILS"));
        panel.add(Box.createVerticalStrut(10));

        programmeCombo = new StyledComboBox(new String[]{"Undergraduate", "Postgraduate"});
        levelCombo     = new StyledComboBox(new String[]{"Level 4", "Level 5", "Level 6", "Level 7"});
        statusCombo    = new StyledComboBox(new String[]{"Local Student", "International Student"});

        panel.add(fieldGroup("Programme",    programmeCombo));
        panel.add(fieldGroup("Level",        levelCombo));
        panel.add(fieldGroup("Status",       statusCombo));

        panel.add(Box.createVerticalStrut(6));
        panel.add(sectionLabel("ENROLLMENT"));
        panel.add(Box.createVerticalStrut(10));

        panel.add(fieldGroup("Modules Registered", modulesField  = new StyledTextField("Enter number")));
        panel.add(fieldGroup("Tutoring Hours (0–10)", tutoringField = new StyledTextField("Enter hours")));

        panel.add(Box.createVerticalStrut(16));

        // Buttons row
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        calculateBtn = new AnimatedButton("Calculate", ACCENT_GOLD, BG_DARK);
        clearBtn     = new AnimatedButton("Clear", BG_INPUT, TEXT_MUTED);

        btnRow.add(calculateBtn);
        btnRow.add(clearBtn);
        panel.add(btnRow);

        return panel;
    }

    // ─── Right: Output Panel ──────────────────────────────────────────────────────
    private JPanel buildOutputPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(24, 22, 20, 24));

        JLabel heading = sectionLabel("FEE INVOICE");
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setBackground(BG_INPUT);
        outputArea.setForeground(TEXT_PRIMARY);
        outputArea.setFont(FONT_MONO);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setBorder(new EmptyBorder(16, 16, 16, 16));
        outputArea.setCaretColor(ACCENT_TEAL);
        outputArea.setText("\n  Enter student details on the left\n  and press Calculate to generate\n  the semester fee invoice.\n\n" +
                "  ─────────────────────────────\n\n" +
                "  Fees shown in LKR (Sri Lankan Rupees)");
        outputArea.setForeground(TEXT_MUTED);

        JScrollPane scroll = new JScrollPane(outputArea);
        scroll.setBorder(new LineBorder(BORDER_SUBTLE, 1, true));
        scroll.setBackground(BG_INPUT);
        scroll.getViewport().setBackground(BG_INPUT);
        styleScrollBar(scroll.getVerticalScrollBar());

        panel.add(heading, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(10), BorderLayout.CENTER); // spacing trick
        panel.add(scroll, BorderLayout.CENTER);

        // Fix layout: wrap in a box panel
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setBackground(BG_DARK);
        wrapper.setBorder(new EmptyBorder(24, 22, 20, 24));
        wrapper.add(heading, BorderLayout.NORTH);
        wrapper.add(scroll,  BorderLayout.CENTER);
        return wrapper;
    }

    // ─── Status Bar ───────────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(8, 12, 22));
        bar.setBorder(new EmptyBorder(6, 20, 6, 20));

        statusLabel = new JLabel("Ready  ·  AQDS Development  ·  Unit 1: Programming");
        statusLabel.setFont(new Font("Tahoma", Font.PLAIN, 10));
        statusLabel.setForeground(new Color(80, 90, 120));

        JLabel version = new JLabel("v2.0");
        version.setFont(new Font("Tahoma", Font.PLAIN, 10));
        version.setForeground(new Color(80, 90, 120));

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(version,     BorderLayout.EAST);
        return bar;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────────
    private JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Tahoma", Font.BOLD, 9));
        lbl.setForeground(ACCENT_TEAL);
        lbl.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(0, 188, 188, 60)),
                new EmptyBorder(0, 0, 6, 0)
        ));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        return lbl;
    }

    private JPanel fieldGroup(String labelText, JComponent field) {
        JPanel group = new JPanel();
        group.setOpaque(false);
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        group.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        group.add(lbl);
        group.add(Box.createVerticalStrut(4));
        group.add(field);
        return group;
    }

    private void styleScrollBar(JScrollBar bar) {
        bar.setBackground(BG_INPUT);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(60, 75, 115);
                trackColor = BG_INPUT;
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
            private JButton zeroButton() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b;
            }
        });
    }

    // ─── Procedural: Fee lookup ───────────────────────────────────────────────────
    private double getModuleFeePerUnit(boolean isPG, int levelIndex, boolean isInt) {
        if (isInt) {
            return switch (levelIndex) {
                case 0 -> UG4_INT;
                case 1 -> UG5_INT;
                case 2 -> UG6_INT;
                default -> PG7_INT;
            };
        }
        if (isPG) return PG7_LOCAL;
        return switch (levelIndex) {
            case 0 -> UG4_LOCAL;
            case 1 -> UG5_LOCAL;
            default -> UG6_LOCAL;
        };
    }

    // ─── OOP: Validation ──────────────────────────────────────────────────────────
    private boolean isValidModuleLoad(int modules, int levelIndex) {
        return modules >= MODULE_BOUNDS[levelIndex][0] && modules <= MODULE_BOUNDS[levelIndex][1];
    }

    //  ── Event-Driven: Calculate Handler  ───────────────────────────────────────────
    private class CalculateHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String name = nameField.getText().trim();
                String id   = idField.getText().trim();

                if (name.isEmpty() || id.isEmpty()) {
                    showError("Student name and ID are required.");
                    return;
                }

                boolean isPG       = programmeCombo.getSelectedIndex() == 1;
                int     levelIndex = levelCombo.getSelectedIndex();
                boolean isInt      = statusCombo.getSelectedIndex() == 1;
                int     modules    = Integer.parseInt(modulesField.getText().trim());
                int     tutoring   = Integer.parseInt(tutoringField.getText().trim());

                if (tutoring < 0 || tutoring > MAX_TUTORING) {
                    showError("Tutoring hours must be between 0 and 10.");
                    return;
                }
                if (!isValidModuleLoad(modules, levelIndex)) {
                    int min = MODULE_BOUNDS[levelIndex][0];
                    int max = MODULE_BOUNDS[levelIndex][1];
                    showError(String.format("Module load for %s must be %d–%d.",
                            levelCombo.getSelectedItem(), min, max));
                    return;
                }

                // ── Calculations (Procedural) ──
                double ratePerModule = getModuleFeePerUnit(isPG, levelIndex, isInt);
                double moduleFees  =  modules * ratePerModule;
                if (isInt) moduleFees *= INT_SURCHARGE;
                double tutoringFees  = tutoring * (isInt ? TUTOR_INT : TUTOR_LOCAL);
                double regFee        = isInt ? REG_INT : REG_LOCAL;
                double grandTotal    = moduleFees + tutoringFees + regFee;

                String levelName  = (String) levelCombo.getSelectedItem();
                String statusName = isInt ? "International" : "Local";
                String progName   = (String) programmeCombo.getSelectedItem();

                // ── Format Output ──
                String line  = "  ─────────────────────────────────────\n";
                String line2 = "  ═════════════════════════════════════\n";
                StringBuilder sb = new StringBuilder();
                sb.append("\n");
                sb.append("  SAEGIS CAMPUS — SEMESTER FEE INVOICE\n");
                sb.append(line2);
                sb.append(String.format("  Student   : %s\n", name));
                sb.append(String.format("  ID Number : %s\n", id));
                sb.append(String.format("  Programme : %s · %s\n", progName, levelName));
                sb.append(String.format("  Status    : %s Student\n", statusName));
                sb.append(line);
                sb.append("  ITEMISED CHARGES\n");
                sb.append(line);
                sb.append(String.format("  Module Fees  (%d × LKR %s)%n",
                        modules, df.format(ratePerModule)));
                if (isInt) {
                    sb.append("    + 10% International Surcharge\n");
                }
                sb.append(String.format("  Subtotal Modules : LKR %s%n", df.format(moduleFees)));
                sb.append(String.format("  Tutoring (%dh)    : LKR %s%n", tutoring, df.format(tutoringFees)));
                sb.append(String.format("  Registration Fee : LKR %s%n", df.format(regFee)));
                sb.append(line);
                sb.append(String.format("  TOTAL DUE        : LKR %s%n", df.format(grandTotal)));
                sb.append(line2);
                sb.append(String.format("  Module Load      : VALID  (%d modules — within %d–%d)%n",
                        modules, MODULE_BOUNDS[levelIndex][0], MODULE_BOUNDS[levelIndex][1]));
                sb.append("\n");

                outputArea.setForeground(TEXT_PRIMARY);
                outputArea.setText(sb.toString());
                statusLabel.setText("✔  Invoice generated for " + name);
                statusLabel.setForeground(SUCCESS_GREEN);

            } catch (NumberFormatException ex) {
                showError("Please enter valid numbers for Modules and Tutoring Hours.");
            }
        }
    }


    //  ─── Event-Driven: Clear Handler  ─────────────────────────────────────────────────
    private class ClearHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            nameField.setText("");
            idField.setText("");
            modulesField.setText("");
            tutoringField.setText("");
            programmeCombo.setSelectedIndex(0);
            levelCombo.setSelectedIndex(0);
            statusCombo.setSelectedIndex(0);
            outputArea.setForeground(TEXT_MUTED);
            outputArea.setText("\n  Enter student details on the left\n  and press Calculate to generate\n  the semester fee invoice.\n\n" +
                    "  ─────────────────────────────\n\n" +
                    "  Fees shown in LKR (Sri Lankan Rupees)");
            statusLabel.setText("Ready  ·  AQDS Development  ·  Unit 1: Programming");
            statusLabel.setForeground(new Color(80, 90, 120));
        }
    }

    private void showError(String msg) {
        outputArea.setForeground(ERROR_RED);
        outputArea.setText("\n  ⚠  ERROR\n\n  " + msg + "\n\n  Please correct the input and try again.");
        statusLabel.setText("⚠  " + msg);
        statusLabel.setForeground(ERROR_RED);
    }

    //  ────── Custom Components  ──────────────────────────────────────
    //  ───── Styled text field with dark theme and gold focus border  ────────
    static class StyledTextField extends JTextField {
        private boolean showingPlaceholder = true;
        private final String placeholder;

        StyledTextField(String ph) {
            super(20);
            this.placeholder = ph;
            setBackground(BG_INPUT);
            setCaretColor(ACCENT_GOLD);
            setFont(FONT_INPUT);
            setBorder(new CompoundBorder(
                    new LineBorder(BORDER_SUBTLE, 1, true),
                    new EmptyBorder(6, 10, 6, 10)
            ));

            // Show placeholder initially via super to avoid overridden getText()
            super.setText(placeholder);
            setForeground(TEXT_MUTED);

            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) {
                    if (showingPlaceholder) {
                        showingPlaceholder = false;
                        StyledTextField.super.setText("");
                        setForeground(TEXT_PRIMARY);
                    }
                    setBorder(new CompoundBorder(
                            new LineBorder(ACCENT_GOLD, 1, true),
                            new EmptyBorder(6, 10, 6, 10)
                    ));
                }
                @Override public void focusLost(FocusEvent e) {
                    if (StyledTextField.super.getText().isEmpty()) {
                        showingPlaceholder = true;
                        StyledTextField.super.setText(placeholder);
                        setForeground(TEXT_MUTED);
                    }
                    setBorder(new CompoundBorder(
                            new LineBorder(BORDER_SUBTLE, 1, true),
                            new EmptyBorder(6, 10, 6, 10)
                    ));
                }
            });
        }

        @Override
        public String getText() {
            return showingPlaceholder ? "" : super.getText();
        }
    }

    //  ───── Styled combo box  ──────────────────────────────────
    static class StyledComboBox extends JComboBox<String> {
        StyledComboBox(String[] items) {
            super(items);
            setBackground(BG_INPUT);
            setForeground(TEXT_PRIMARY);
            setFont(FONT_INPUT);
            setBorder(new CompoundBorder(
                    new LineBorder(BORDER_SUBTLE, 1, true),
                    new EmptyBorder(2, 4, 2, 4)
            ));
            setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value,
                                                              int index, boolean sel, boolean focus) {
                    super.getListCellRendererComponent(list, value, index, sel, focus);
                    setBackground(sel ? new Color(35, 48, 80) : BG_INPUT);
                    setForeground(sel ? ACCENT_GOLD : TEXT_PRIMARY);
                    setBorder(new EmptyBorder(6, 10, 6, 10));
                    return this;
                }
            });
        }
    }

    // ─── Animated button with hover effect ──────────────────────────────────
    static class AnimatedButton extends JButton {
        private Color baseColor, textColor;
        private float hoverAlpha = 0f;

        AnimatedButton(String text, Color base, Color fg) {
            super(text);
            this.baseColor = base;
            this.textColor = fg;
            setOpaque(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFont(new Font("Tahoma", Font.BOLD, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    animateTo(1f);
                }
                @Override public void mouseExited(MouseEvent e) {
                    animateTo(0f);
                }
            });
        }

        private void animateTo(float target) {
            Timer t = new Timer(16, null);
            t.addActionListener(e -> {
                hoverAlpha += (target - hoverAlpha) * 0.25f;
                if (Math.abs(hoverAlpha - target) < 0.01f) {
                    hoverAlpha = target; ((Timer) e.getSource()).stop();
                }
                repaint();
            });
            t.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();
            Color brighter = baseColor.brighter();
            Color blended = blend(baseColor, brighter, hoverAlpha);

            g2.setColor(blended);
            g2.fillRoundRect(0, 0, w, h, 8, 8);

            g2.setColor(textColor);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(getText())) / 2;
            int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(getText(), tx, ty);
            g2.dispose();
        }

        private Color blend(Color c1, Color c2, float ratio) {
            int r = (int)(c1.getRed()   + ratio * (c2.getRed()   - c1.getRed()));
            int g = (int)(c1.getGreen() + ratio * (c2.getGreen() - c1.getGreen()));
            int b = (int)(c1.getBlue()  + ratio * (c2.getBlue()  - c1.getBlue()));
            return new Color(Math.min(255, r), Math.min(255, g), Math.min(255, b));
        }
    }

    // ──── Gradient background panel ──────────────────────────────
    static class GradientPanel extends JPanel {
        Color from, to;
        GradientPanel(Color from, Color to) {
            this.from = from; this.to = to; setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setPaint(new GradientPaint(0, 0, from, 0, getHeight(), to));
            g2.fillRect(0, 0, getWidth(), getHeight());
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            new Main().setVisible(true);
        });
    }
}

