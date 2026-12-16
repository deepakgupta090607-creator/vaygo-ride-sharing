package com.vaygo.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Uber-style 3D Interactive Route Map with live travelling GPS position,
 * real Tricity/Punjab lat-lng interpolation, pan/zoom, and 2D/3D tilt toggle.
 */
public class RideMapPanel extends JPanel {

    private static final Map<String, double[]> LANDMARKS = new LinkedHashMap<>();
    private static final Map<String, double[]> LATLNG = new LinkedHashMap<>();

    static {
        LANDMARKS.put("kharar",              new double[]{0.28, 0.16});
        LANDMARKS.put("mohali",              new double[]{0.52, 0.22});
        LANDMARKS.put("chandigarh",          new double[]{0.72, 0.14});
        LANDMARKS.put("sector 17",           new double[]{0.74, 0.18});
        LANDMARKS.put("panchkula",           new double[]{0.88, 0.20});
        LANDMARKS.put("tribune",             new double[]{0.70, 0.25});
        LANDMARKS.put("zirakpur",            new double[]{0.74, 0.36});
        LANDMARKS.put("dera bassi",          new double[]{0.78, 0.50});
        LANDMARKS.put("banur",               new double[]{0.54, 0.48});
        LANDMARKS.put("chitkara university", new double[]{0.44, 0.56});
        LANDMARKS.put("chitkara",            new double[]{0.44, 0.56});
        LANDMARKS.put("liberty chowk",       new double[]{0.34, 0.65});
        LANDMARKS.put("rajpura",             new double[]{0.27, 0.72});
        LANDMARKS.put("bahadurgarh",         new double[]{0.18, 0.78});
        LANDMARKS.put("patiala",             new double[]{0.10, 0.86});
        LANDMARKS.put("ambala",              new double[]{0.64, 0.86});

        LATLNG.put("chandigarh",          new double[]{30.7333, 76.7794});
        LATLNG.put("sector 17",           new double[]{30.7415, 76.7830});
        LATLNG.put("mohali",              new double[]{30.7046, 76.7179});
        LATLNG.put("zirakpur",            new double[]{30.6425, 76.8173});
        LATLNG.put("banur",               new double[]{30.5542, 76.7186});
        LATLNG.put("chitkara university", new double[]{30.5162, 76.6598});
        LATLNG.put("chitkara",            new double[]{30.5162, 76.6598});
        LATLNG.put("rajpura",             new double[]{30.4786, 76.5924});
        LATLNG.put("patiala",             new double[]{30.3398, 76.3869});
    }

    // 3D City Block footprints [nx, ny, w, h, height]
    private static final double[][] CITY_BLOCKS = {
        {0.18, 0.28, 0.05, 0.04, 16}, {0.26, 0.34, 0.06, 0.04, 22},
        {0.38, 0.28, 0.05, 0.05, 18}, {0.62, 0.30, 0.05, 0.04, 24},
        {0.48, 0.66, 0.06, 0.04, 20}, {0.58, 0.60, 0.05, 0.05, 14},
        {0.16, 0.56, 0.05, 0.04, 15}, {0.82, 0.62, 0.05, 0.05, 19},
        {0.34, 0.44, 0.04, 0.04, 14}, {0.66, 0.42, 0.05, 0.04, 17}
    };

    private final List<String> routeNames = new ArrayList<>();
    private final List<double[]> routePoints = new ArrayList<>();
    private final List<double[]> routeLatLng = new ArrayList<>();

    private boolean liveTracking;
    private boolean isBike;
    private boolean mode3D = true;
    private double progress = 0.15;
    private float pulse = 0f;
    private double zoom = 1.0;
    private double panX = 0.0;
    private double panY = 0.0;
    private Point lastDrag;
    private Timer animTimer;

    public RideMapPanel(String source, String waypoints, String destination, boolean liveTracking, boolean isBike) {
        this.liveTracking = liveTracking;
        this.isBike = isBike;
        setPreferredSize(new Dimension(620, 320));
        setLayout(null);
        setRoute(source, waypoints, destination);

        // Interactive 3D/2D & Recenter controls
        JButton btn3D = createOverlayBtn("3D Tilt: ON");
        btn3D.setBounds(12, 12, 96, 28);
        btn3D.addActionListener(e -> {
            mode3D = !mode3D;
            btn3D.setText(mode3D ? "3D Tilt: ON" : "2D Flat");
            repaint();
        });

        JButton btnRecenter = createOverlayBtn("⌖ Recenter");
        btnRecenter.setBounds(114, 12, 92, 28);
        btnRecenter.addActionListener(e -> {
            zoom = 1.0;
            panX = 0.0;
            panY = 0.0;
            repaint();
        });

        add(btn3D);
        add(btnRecenter);

        MouseAdapter ma = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { lastDrag = e.getPoint(); }
            @Override public void mouseDragged(MouseEvent e) {
                if (lastDrag != null) {
                    panX += (e.getX() - lastDrag.x);
                    panY += (e.getY() - lastDrag.y);
                    lastDrag = e.getPoint();
                    repaint();
                }
            }
            @Override public void mouseWheelMoved(java.awt.event.MouseWheelEvent e) {
                zoom = Math.max(0.75, Math.min(2.2, zoom - e.getWheelRotation() * 0.12));
                repaint();
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
        addMouseWheelListener(ma);

        animTimer = new Timer(45, e -> {
            pulse += 0.14f;
            if (liveTracking) {
                progress += 0.0028;
                if (progress > 1.0) progress = 0.0;
            }
            repaint();
        });
        animTimer.start();
    }

    private JButton createOverlayBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(UIUtils.FONT_BADGE);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(15, 23, 42, 210));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(new Color(56, 189, 248, 120), 1, true));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        if (animTimer != null && animTimer.isRunning()) animTimer.stop();
    }

    public void setRoute(String source, String waypoints, String destination) {
        routeNames.clear();
        routePoints.clear();
        routeLatLng.clear();

        addStop(source, 0.25, 0.72);
        if (waypoints != null && !waypoints.isBlank()) {
            String[] parts = waypoints.split(",");
            for (int i = 0; i < parts.length; i++) {
                String wp = parts[i].trim();
                if (!wp.isEmpty()) {
                    double t = (i + 1.0) / (parts.length + 1.0);
                    addStop(wp, 0.25 + 0.3 * t, 0.72 - 0.22 * t);
                }
            }
        }
        addStop(destination, 0.44, 0.56);
        repaint();
    }

    private void addStop(String name, double fallbackX, double fallbackY) {
        if (name == null || name.isBlank()) return;
        String lower = name.toLowerCase();
        double[] coords = null;
        double[] ll = null;
        for (Map.Entry<String, double[]> entry : LANDMARKS.entrySet()) {
            if (lower.contains(entry.getKey())) {
                coords = entry.getValue();
                ll = LATLNG.getOrDefault(entry.getKey(), new double[]{30.5162, 76.6598});
                break;
            }
        }
        if (coords == null) {
            coords = new double[]{fallbackX, fallbackY};
            ll = new double[]{30.52 + (0.5 - fallbackY) * 0.25, 76.66 + (fallbackX - 0.5) * 0.25};
        }
        routeNames.add(name.trim());
        routePoints.add(coords);
        routeLatLng.add(ll);
    }

    public double getProgress() { return progress; }

    public String getCurrentPositionSummary() {
        if (routeLatLng.isEmpty()) return "30.5162° N, 76.6598° E";
        double[] ll = interpolate(routeLatLng, progress);
        String near = getNearestStopName();
        return String.format("Passing %s  •  %.4f° N, %.4f° E  •  42 km/h", near, ll[0], ll[1]);
    }

    public String getNearestStopName() {
        if (routeNames.isEmpty()) return "Campus Corridor";
        int idx = Math.min(routeNames.size() - 1, (int) Math.round(progress * (routeNames.size() - 1)));
        return routeNames.get(idx);
    }

    // ─── 3D Perspective Projection ───────────────────────────────────────────
    private Point project(double nx, double ny, int w, int h) {
        double cx = (nx - 0.5) * zoom;
        double cy = (ny - 0.5) * zoom;
        if (mode3D) {
            // Perspective foreshortening: top (horizon) narrows, bottom widens
            double depth = 0.72 + (ny * 0.48);
            double sx = w * 0.5 + cx * w * depth + panX;
            double sy = h * 0.54 + cy * h * 0.76 + panY;
            return new Point((int) sx, (int) sy);
        } else {
            return new Point((int) (w * 0.5 + cx * w + panX), (int) (h * 0.5 + cy * h + panY));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Uber-style dark slate 3D navigation canvas
        GradientPaint sky = new GradientPaint(0, 0, new Color(15, 23, 42), 0, h, new Color(24, 35, 58));
        g2.setPaint(sky);
        g2.fillRoundRect(0, 0, w, h, 14, 14);

        // Perspective grid lines
        g2.setColor(new Color(51, 65, 85, 95));
        g2.setStroke(new BasicStroke(1f));
        for (int i = 0; i <= 10; i++) {
            double v = i / 10.0;
            Point a = project(v, 0.05, w, h), b = project(v, 0.95, w, h);
            g2.drawLine(a.x, a.y, b.x, b.y);
            Point c = project(0.05, v, w, h), d = project(0.95, v, w, h);
            g2.drawLine(c.x, c.y, d.x, d.y);
        }

        // 3D Extruded City Blocks
        for (double[] blk : CITY_BLOCKS) {
            draw3DBuilding(g2, blk[0], blk[1], blk[2], blk[3], (int) blk[4], w, h);
        }

        // Background highway corridors
        g2.setColor(new Color(51, 65, 85));
        g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        drawHighway(g2, w, h, "patiala", "rajpura", "chitkara university", "banur", "zirakpur", "chandigarh");
        drawHighway(g2, w, h, "mohali", "banur", "ambala");

        // Landmarks
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        for (String key : new String[]{"chandigarh", "zirakpur", "banur", "chitkara university", "rajpura", "patiala", "mohali"}) {
            double[] pt = LANDMARKS.get(key);
            Point p = project(pt[0], pt[1], w, h);
            g2.setColor(new Color(148, 163, 184));
            g2.fillOval(p.x - 3, p.y - 3, 6, 6);
            String lbl = Character.toUpperCase(key.charAt(0)) + key.substring(1);
            g2.drawString(lbl, p.x + 6, p.y + 3);
        }

        // Active 3D Glowing Route
        if (routePoints.size() >= 2) {
            GeneralPath path = new GeneralPath();
            for (int i = 0; i < routePoints.size(); i++) {
                Point p = project(routePoints.get(i)[0], routePoints.get(i)[1], w, h);
                if (i == 0) path.moveTo(p.x, p.y);
                else path.lineTo(p.x, p.y);
            }
            // Outer neon glow
            g2.setColor(new Color(6, 182, 212, 65));
            g2.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(path);
            // Core route ribbon
            g2.setColor(new Color(34, 211, 238));
            g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(path);

            // Route pins with 3D ground shadow
            for (int i = 0; i < routePoints.size(); i++) {
                Point p = project(routePoints.get(i)[0], routePoints.get(i)[1], w, h);
                boolean isStart = (i == 0);
                boolean isEnd = (i == routePoints.size() - 1);
                Color pinColor = isStart ? UIUtils.ACCENT_GREEN : isEnd ? UIUtils.ACCENT_ROSE : UIUtils.ACCENT_AMBER;

                g2.setColor(new Color(0, 0, 0, 90));
                g2.fillOval(p.x - 7, p.y + 2, 14, 6);
                g2.setColor(Color.WHITE);
                g2.fillOval(p.x - 8, p.y - 8, 16, 16);
                g2.setColor(pinColor);
                g2.fillOval(p.x - 5, p.y - 5, 10, 10);

                g2.setFont(UIUtils.FONT_BADGE);
                String lbl = routeNames.get(i);
                int tw = g2.getFontMetrics().stringWidth(lbl) + 12;
                g2.setColor(new Color(15, 23, 42, 230));
                g2.fillRoundRect(p.x - tw / 2, p.y - 29, tw, 18, 10, 10);
                g2.setColor(Color.WHITE);
                g2.drawString(lbl, p.x - tw / 2 + 6, p.y - 16);
            }

            // Live Travelling Position ("YOU") + Driver Vehicle
            if (liveTracking) {
                double[] pos = interpolate(routePoints, progress);
                Point vp = project(pos[0], pos[1], w, h);

                // Pulsing "You are here" GPS radar ring
                float r = 16f + 8f * (float) Math.sin(pulse);
                g2.setColor(new Color(59, 130, 246, 85));
                g2.fill(new Ellipse2D.Double(vp.x - r, vp.y - r, r * 2, r * 2));

                // 3D vehicle shadow + puck
                g2.setColor(new Color(0, 0, 0, 110));
                g2.fillOval(vp.x - 11, vp.y + 4, 22, 9);
                g2.setColor(new Color(37, 99, 235));
                g2.fillOval(vp.x - 13, vp.y - 13, 26, 26);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawOval(vp.x - 13, vp.y - 13, 26, 26);

                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                g2.drawString(isBike ? "🏍" : "🚗", vp.x - 8, vp.y + 5);

                // Floating "YOU (LIVE)" tag
                g2.setFont(UIUtils.FONT_BADGE);
                String tag = "YOU • LIVE";
                int tw = g2.getFontMetrics().stringWidth(tag) + 10;
                g2.setColor(new Color(37, 99, 235));
                g2.fillRoundRect(vp.x - tw / 2, vp.y + 16, tw, 17, 8, 8);
                g2.setColor(Color.WHITE);
                g2.drawString(tag, vp.x - tw / 2 + 5, vp.y + 28);
            }
        }

        // Bottom-right live GPS HUD
        if (liveTracking) {
            String hud = getCurrentPositionSummary();
            g2.setFont(UIUtils.FONT_BADGE);
            int hw = g2.getFontMetrics().stringWidth(hud) + 20;
            g2.setColor(new Color(15, 23, 42, 220));
            g2.fillRoundRect(w - hw - 12, h - 34, hw, 24, 10, 10);
            g2.setColor(new Color(103, 232, 249));
            g2.drawString("📍 " + hud, w - hw - 2, h - 18);
        }

        g2.dispose();
    }

    private void draw3DBuilding(Graphics2D g2, double nx, double ny, double bw, double bh, int elev, int w, int h) {
        Point p1 = project(nx, ny, w, h);
        Point p2 = project(nx + bw, ny, w, h);
        Point p3 = project(nx + bw, ny + bh, w, h);
        Point p4 = project(nx, ny + bh, w, h);

        int e = mode3D ? elev : 0;
        // Side wall
        if (mode3D) {
            Polygon side = new Polygon(
                    new int[]{p4.x, p3.x, p3.x, p4.x},
                    new int[]{p4.y, p3.y, p3.y - e, p4.y - e}, 4);
            g2.setColor(new Color(30, 41, 59));
            g2.fillPolygon(side);
        }
        // Roof
        Polygon roof = new Polygon(
                new int[]{p1.x, p2.x, p3.x, p4.x},
                new int[]{p1.y - e, p2.y - e, p3.y - e, p4.y - e}, 4);
        g2.setColor(new Color(40, 53, 76));
        g2.fillPolygon(roof);
        g2.setColor(new Color(71, 85, 105, 120));
        g2.drawPolygon(roof);
    }

    private void drawHighway(Graphics2D g2, int w, int h, String... names) {
        GeneralPath p = new GeneralPath();
        for (int i = 0; i < names.length; i++) {
            double[] pt = LANDMARKS.get(names[i]);
            if (pt == null) continue;
            Point s = project(pt[0], pt[1], w, h);
            if (i == 0) p.moveTo(s.x, s.y);
            else p.lineTo(s.x, s.y);
        }
        g2.draw(p);
    }

    private double[] interpolate(List<double[]> pts, double t) {
        int segs = pts.size() - 1;
        if (segs <= 0) return pts.get(0);
        double scaled = t * segs;
        int idx = Math.min(segs - 1, (int) scaled);
        double localT = scaled - idx;
        double[] a = pts.get(idx);
        double[] b = pts.get(idx + 1);
        return new double[]{a[0] + (b[0] - a[0]) * localT, a[1] + (b[1] - a[1]) * localT};
    }
}
