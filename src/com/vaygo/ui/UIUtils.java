package com.vaygo.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * VAYGO Design System & UI Toolkit — Modern SaaS-grade components,
 * consistent spacing, status badges, sidebar navigation, and toast alerts.
 */
public class UIUtils {

    // ─── Color Palette ───────────────────────────────────────────────────────
    public static final Color PRIMARY_NAVY   = new Color(15, 23, 42);
    public static final Color PRIMARY_DARK   = new Color(9, 14, 28);
    public static final Color SIDEBAR_BG     = new Color(15, 23, 42);
    public static final Color SIDEBAR_HOVER  = new Color(30, 41, 59);
    public static final Color ACCENT_TEAL    = new Color(6, 182, 212);
    public static final Color ACCENT_VIOLET  = new Color(139, 92, 246);
    public static final Color ACCENT_GREEN   = new Color(16, 185, 129);
    public static final Color ACCENT_AMBER   = new Color(245, 158, 11);
    public static final Color ACCENT_ROSE    = new Color(244, 63, 94);
    public static final Color ACCENT_HOVER   = new Color(8, 145, 178);

    public static final Color BG_LIGHT       = new Color(248, 250, 252);
    public static final Color BG_SECTION     = new Color(241, 245, 249);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color CARD_BORDER    = new Color(226, 232, 240);
    public static final Color CARD_SHADOW    = new Color(15, 23, 42, 14);

    public static final Color TEXT_DARK      = new Color(15, 23, 42);
    public static final Color TEXT_MUTED     = new Color(100, 116, 139);
    public static final Color TEXT_LIGHT     = new Color(248, 250, 252);

    // Status Colors
    public static final Color STATUS_SUCCESS_BG  = new Color(209, 250, 229);
    public static final Color STATUS_SUCCESS_FG  = new Color(6, 95, 70);
    public static final Color STATUS_WARNING_BG  = new Color(254, 243, 199);
    public static final Color STATUS_WARNING_FG  = new Color(120, 53, 15);
    public static final Color STATUS_INFO_BG     = new Color(224, 242, 254);
    public static final Color STATUS_INFO_FG     = new Color(7, 89, 133);
    public static final Color STATUS_DANGER_BG   = new Color(255, 228, 230);
    public static final Color STATUS_DANGER_FG   = new Color(136, 19, 55);
    public static final Color STATUS_NEUTRAL_BG  = new Color(241, 245, 249);
    public static final Color STATUS_NEUTRAL_FG  = new Color(71, 85, 105);

    // ─── Typography ──────────────────────────────────────────────────────────
    public static final Font FONT_LOGO     = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HERO     = new Font("Segoe UI", Font.BOLD, 32);
    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEADER   = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_REGULAR  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BADGE    = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_STAT     = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_STAT_LBL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_ICON     = new Font("Segoe UI Emoji", Font.PLAIN, 18);

    public static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter IST_CLOCK_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy  •  hh:mm:ss a 'IST'");

    public static String formatIndianDateTime(Date date) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.forLanguageTag("en-IN"));
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));
        return sdf.format(date);
    }

    public static String formatIndianClockNow() {
        return ZonedDateTime.now(IST_ZONE).format(IST_CLOCK_FMT);
    }

    // ─── Look and Feel Setup ─────────────────────────────────────────────────
    public static void initializeLookAndFeel() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        Locale.setDefault(Locale.forLanguageTag("en-IN"));
        try {
            System.setProperty("flatlaf.useWindowDecorations", "false");
            FlatLightLaf.setup();
            UIManager.put("defaultFont", FONT_REGULAR);
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ProgressBar.arc", 10);
            UIManager.put("TabbedPane.showTabSeparators", true);
            UIManager.put("TabbedPane.tabHeight", 38);
            UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
            UIManager.put("TabbedPane.selectedForeground", ACCENT_TEAL);
            UIManager.put("TabbedPane.underlineColor", ACCENT_TEAL);
            UIManager.put("Table.selectionBackground", new Color(224, 242, 254));
            UIManager.put("Table.selectionForeground", TEXT_DARK);
            UIManager.put("Table.gridColor", new Color(241, 245, 249));
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
            UIManager.put("ScrollBar.width", 8);
        } catch (Exception e) {
            System.err.println("FlatLaf fallback: " + e.getMessage());
        }
    }

    // ─── Buttons ─────────────────────────────────────────────────────────────
    public static JButton createPrimaryButton(String text) {
        return styledBtn(text, ACCENT_TEAL, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return styledBtn(text, PRIMARY_NAVY, Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return styledBtn(text, ACCENT_GREEN, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return styledBtn(text, ACCENT_ROSE, Color.WHITE);
    }

    public static JButton createVioletButton(String text) {
        return styledBtn(text, ACCENT_VIOLET, Color.WHITE);
    }

    public static JButton createAmberButton(String text) {
        return styledBtn(text, ACCENT_AMBER, Color.WHITE);
    }

    private static JButton styledBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = !isEnabled()
                        ? new Color(203, 213, 225)
                        : getModel().isPressed() ? bg.darker()
                        : getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setForeground(fg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        return btn;
    }

    public static JButton createOutlinedButton(String text, Color borderColor, Color textColor) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover()
                        ? new Color(borderColor.getRed(), borderColor.getGreen(), borderColor.getBlue(), 18)
                        : Color.WHITE;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setForeground(textColor);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 16, 7, 16));
        return btn;
    }

    /** Sleek sidebar navigation button with active highlight bar. */
    public static JButton createSidebarButton(String text, Color accent) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = Boolean.TRUE.equals(getClientProperty("active"));
                if (active) {
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 26));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(accent);
                    g2.fillRoundRect(0, 6, 4, getHeight() - 12, 4, 4);
                } else if (getModel().isRollover()) {
                    g2.setColor(BG_SECTION);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(FONT_BOLD);
        btn.setForeground(TEXT_DARK);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return btn;
    }

    public static void setSidebarButtonActive(JButton btn, boolean active, Color accent) {
        btn.putClientProperty("active", active);
        btn.setForeground(active ? accent.darker() : TEXT_MUTED);
        btn.repaint();
    }

    public static JButton createIconButton(String icon, Color color, String tooltip) {
        JButton btn = new JButton(icon) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 25));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), getWidth(), getHeight());
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_ICON);
        btn.setForeground(color);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);
        btn.setBorder(new EmptyBorder(4, 8, 4, 8));
        return btn;
    }

    // ─── Avatar & Empty State ────────────────────────────────────────────────
    public static JPanel createAvatar(String name, Color bg, int size) {
        String initial = (name != null && !name.isBlank()) ? name.substring(0, 1).toUpperCase() : "U";
        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, bg, getWidth(), getHeight(), bg.darker());
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, size / 2 - 4)));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initial, (getWidth() - fm.stringWidth(initial)) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(size, size));
        avatar.setMinimumSize(new Dimension(size, size));
        avatar.setMaximumSize(new Dimension(size, size));
        avatar.setOpaque(false);
        return avatar;
    }

    public static JPanel createEmptyState(String icon, String title, String subtitle) {
        JPanel p = createCardPanel(14);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(42, 24, 42, 24));

        JLabel ico = new JLabel(icon, SwingConstants.CENTER);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        ico.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(FONT_HEADER);
        t.setForeground(TEXT_DARK);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel s = new JLabel(subtitle, SwingConstants.CENTER);
        s.setFont(FONT_SMALL);
        s.setForeground(TEXT_MUTED);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(ico);
        p.add(Box.createVerticalStrut(10));
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    // ─── Card Panels ─────────────────────────────────────────────────────────
    public static JPanel createCardPanel() {
        return createCardPanel(14);
    }

    public static JPanel createCardPanel(int arc) {
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_SHADOW);
                g2.fillRoundRect(2, 3, getWidth() - 3, getHeight() - 2, arc, arc);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, arc, arc);
                g2.setColor(CARD_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, arc, arc);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));
        return panel;
    }

    public static JPanel createHoverCard(Color hoverBorderColor) {
        JPanel card = new JPanel() {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_SHADOW);
                g2.fillRoundRect(1, 2, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.setColor(hovered ? new Color(250, 253, 255) : CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.setColor(hovered ? hoverBorderColor : CARD_BORDER);
                g2.setStroke(new BasicStroke(hovered ? 1.8f : 1f));
                g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        return card;
    }

    // ─── Stat Card ───────────────────────────────────────────────────────────
    public static JPanel createStatCard(String icon, JLabel valLbl, String label, Color accent) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_SHADOW);
                g2.fillRoundRect(1, 2, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.setColor(accent);
                g2.fillRoundRect(0, 10, 4, getHeight() - 20, 4, 4);
                g2.setColor(CARD_BORDER);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BorderLayout(12, 2));
        card.setBorder(new EmptyBorder(14, 18, 14, 14));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 24));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        iconLbl.setPreferredSize(new Dimension(42, 42));

        valLbl.setFont(FONT_STAT);
        valLbl.setForeground(TEXT_DARK);

        JLabel nameLbl = new JLabel(label);
        nameLbl.setFont(FONT_STAT_LBL);
        nameLbl.setForeground(TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);
        textPanel.add(valLbl);
        textPanel.add(nameLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    public static JPanel createStatCard(String icon, String value, String label, Color accent) {
        return createStatCard(icon, new JLabel(value), label, accent);
    }

    // ─── Pill Badges ─────────────────────────────────────────────────────────
    public static JLabel createPillBadge(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        label.setFont(FONT_BADGE);
        label.setForeground(fg);
        label.setOpaque(false);
        label.setBorder(new EmptyBorder(3, 10, 3, 10));
        return label;
    }

    public static JLabel createStatusBadge(String status) {
        String s = status != null ? status.trim().toUpperCase() : "UNKNOWN";
        Color bg = STATUS_NEUTRAL_BG, fg = STATUS_NEUTRAL_FG;
        if ("ACCEPTED|VERIFIED|YES|ACTIVE|PAID".contains(s))               { bg = STATUS_SUCCESS_BG; fg = STATUS_SUCCESS_FG; }
        else if ("PENDING|SCHEDULED|OPEN|IN_INVESTIGATION".contains(s))    { bg = STATUS_WARNING_BG; fg = STATUS_WARNING_FG; }
        else if ("COMPLETED|RESOLVED".contains(s))                         { bg = STATUS_INFO_BG;    fg = STATUS_INFO_FG; }
        else if ("REJECTED|CANCELLED|NO|DISMISSED".contains(s))            { bg = STATUS_DANGER_BG;  fg = STATUS_DANGER_FG; }
        return createPillBadge(s, bg, fg);
    }

    // ─── Section Header ──────────────────────────────────────────────────────
    public static JPanel createSectionHeader(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(FONT_HEADER);
        t.setForeground(TEXT_DARK);
        JLabel s = new JLabel(subtitle);
        s.setFont(FONT_SMALL);
        s.setForeground(TEXT_MUTED);
        p.add(t, BorderLayout.NORTH);
        p.add(s, BorderLayout.CENTER);
        return p;
    }

    public static JProgressBar createStyledProgressBar(int value, int max, Color color) {
        JProgressBar bar = new JProgressBar(0, Math.max(1, max));
        bar.setValue(value);
        bar.setStringPainted(false);
        bar.setForeground(color);
        bar.setBackground(BG_SECTION);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 7));
        return bar;
    }

    public static JSeparator createSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(CARD_BORDER);
        return sep;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    public static JTextField createTextField(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(FONT_REGULAR);
        f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return f;
    }

    // ─── Toast Notification ──────────────────────────────────────────────────
    public static void showToast(JFrame parent, String message, boolean success) {
        if (parent == null) return;
        JWindow toast = new JWindow(parent);
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(success ? new Color(6, 95, 70) : new Color(136, 19, 55));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 18, 10, 18));
        JLabel lbl = new JLabel((success ? "✓  " : "✗  ") + message);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(Color.WHITE);
        p.add(lbl);
        toast.add(p);
        toast.pack();

        Point loc = parent.getLocation();
        Dimension sz = parent.getSize();
        toast.setLocation(loc.x + sz.width - toast.getWidth() - 24,
                loc.y + sz.height - toast.getHeight() - 56);
        toast.setVisible(true);

        Timer t = new Timer(2600, e -> toast.dispose());
        t.setRepeats(false);
        t.start();
    }

    // ─── Table Styling ───────────────────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(FONT_REGULAR);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(CARD_BG);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(header.getWidth(), 42));
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object value, boolean selected, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, selected, focus, row, col);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                if (!selected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 252, 255));
                    c.setForeground(TEXT_DARK);
                }
                return c;
            }
        });
    }

    public static void autoFitTableColumns(JTable table, int[] minWidths) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        for (int i = 0; i < minWidths.length && i < table.getColumnCount(); i++) {
            TableColumn col = table.getColumnModel().getColumn(i);
            col.setPreferredWidth(minWidths[i]);
        }
    }

    // ─── Status Badge Renderer ───────────────────────────────────────────────
    public static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
            String status = value != null ? value.toString().trim() : "";
            Color bg = STATUS_NEUTRAL_BG, fg = STATUS_NEUTRAL_FG;
            if ("ACCEPTED|VERIFIED|YES|ACTIVE|PAID".contains(status.toUpperCase()))             { bg = STATUS_SUCCESS_BG; fg = STATUS_SUCCESS_FG; }
            else if ("PENDING|SCHEDULED|OPEN|IN_INVESTIGATION".contains(status.toUpperCase()))  { bg = STATUS_WARNING_BG; fg = STATUS_WARNING_FG; }
            else if ("COMPLETED|RESOLVED".contains(status.toUpperCase()))                       { bg = STATUS_INFO_BG;    fg = STATUS_INFO_FG; }
            else if ("REJECTED|CANCELLED|NO|DISMISSED".contains(status.toUpperCase()))          { bg = STATUS_DANGER_BG;  fg = STATUS_DANGER_FG; }

            final Color fBg = bg; final Color fFg = fg;
            JLabel lbl = new JLabel(status, SwingConstants.CENTER) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (!selected) {
                        g2.setColor(fBg);
                        int w = Math.min(getWidth() - 12, 115);
                        int x = (getWidth() - w) / 2;
                        g2.fillRoundRect(x, 8, w, getHeight() - 16, 12, 12);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            lbl.setFont(FONT_BADGE);
            lbl.setForeground(selected ? table.getSelectionForeground() : fFg);
            lbl.setOpaque(false);
            return lbl;
        }
    }
}
