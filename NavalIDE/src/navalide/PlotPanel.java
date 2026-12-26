package navalide;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

/** Line and bar chart panel using only Java Swing. */
public final class PlotPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Interpreter.ChartData data;
    private boolean dark;
    private static final Color INK = new Color(44, 56, 73);
    private static final Color GRID = new Color(227, 233, 239);
    private static final Color ACCENT = new Color(34, 111, 206);

    public PlotPanel(Interpreter.ChartData data) {
        this.data = data;
        setBackground(Color.WHITE);
        setToolTipText("plot / bar \uCD9C\uB825");
    }

    public void setDark(boolean value) { dark=value; setBackground(ThemeStyler.canvas(value)); repaint(); }
    private Color ink(){return dark?new Color(219,228,241):INK;}
    private Color grid(){return dark?new Color(56,68,84):GRID;}
    private Color accent(){return dark?new Color(104,173,237):ACCENT;}
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D q = (Graphics2D) g.create();
        try {
            q.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            q.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int width = getWidth(), height = getHeight();
            if (width < 240 || height < 105) return;
            int left = 85, right = width - 36, top = 47, bottom = height - 57;
            q.setFont(new Font(Font.DIALOG, Font.BOLD, 15));
            q.setColor(ink()); q.drawString(data.title(), left, 25);
            List<Double> xs = data.x(), ys = data.y();
            double xmin = xs.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            double xmax = xs.stream().mapToDouble(Double::doubleValue).max().orElse(1);
            double ymin = ys.stream().mapToDouble(Double::doubleValue).min().orElse(0);
            double ymax = ys.stream().mapToDouble(Double::doubleValue).max().orElse(1);
            if (data.kind().equals("bar")) { ymin = Math.min(0, ymin); ymax = Math.max(0, ymax); }
            if (ymin == ymax) { double span = Math.max(1, Math.abs(ymax) * 0.1); ymin -= span; ymax += span; }
            else { double margin = (ymax - ymin) * 0.08; ymin -= margin; ymax += margin; }
            if (xmin == xmax) { xmin -= 1; xmax += 1; }
            q.setFont(new Font(Font.DIALOG, Font.PLAIN, 11));
            for (int i = 0; i <= 5; i++) {
                double val = ymin + (ymax - ymin) * i / 5.0;
                int yy = bottom - (int)Math.round((bottom - top) * (double)i / 5.0);
                q.setColor(grid()); q.drawLine(left, yy, right, yy);
                q.setColor(ink());
                String label = tickLabel(val);
                FontMetrics fm = q.getFontMetrics();
                q.drawString(label, left - 12 - fm.stringWidth(label), yy + 4);
            }
            q.setColor(ink());
            q.setStroke(new BasicStroke(1.2f));
            q.drawLine(left, top, left, bottom); q.drawLine(left, bottom, right, bottom);
            int w = Math.max(1, right - left), h = Math.max(1, bottom - top);
            if (data.kind().equals("bar")) {
                double slot = (double) w / ys.size();
                int bw = Math.max(2, (int)Math.min(74, slot * 0.7));
                int y0 = (int)Math.round(bottom - (0 - ymin) / (ymax - ymin) * h);
                q.setColor(dark?new Color(93,157,219):new Color(24, 107, 193));
                for (int i = 0; i < ys.size(); i++) {
                    int cx = left + (int)Math.round(slot * (i + 0.5));
                    int yy = bottom - (int)Math.round((ys.get(i) - ymin) / (ymax - ymin) * h);
                    q.fillRoundRect(cx - bw / 2, Math.min(y0, yy), bw, Math.max(1, Math.abs(y0 - yy)), 4, 4);
                    if (ys.size() <= 24) {
                        q.setColor(ink());
                        drawCentered(q, tickLabel(xs.get(i)), cx, bottom + 17);
                        if (ys.size() <= 16) drawCentered(q, tickLabel(ys.get(i)), cx, Math.max(top+12, yy-8));
                        q.setColor(dark?new Color(93,157,219):new Color(24, 107, 193));
                    }
                }
            } else {
                q.setColor(accent()); q.setStroke(new BasicStroke(2.3f));
                int previousX = 0, previousY = 0;
                for (int i = 0; i < xs.size(); i++) {
                    int xx = left + (int)Math.round((xs.get(i) - xmin) / (xmax - xmin) * w);
                    int yy = bottom - (int)Math.round((ys.get(i) - ymin) / (ymax - ymin) * h);
                    if (i > 0) q.drawLine(previousX, previousY, xx, yy);
                    if (xs.size() <= 200) q.fillOval(xx - 3, yy - 3, 6, 6);
                    previousX = xx; previousY = yy;
                }
                q.setStroke(new BasicStroke(1f));
                q.setColor(ink());
                for (int i=0; i<=5; i++) {
                    double v = xmin + (xmax-xmin)*i/5.0;
                    int px = left + (int)Math.round((right-left)*i/5.0);
                    drawCentered(q, tickLabel(v), px, bottom + 18);
                }
            }
            q.setColor(ink()); q.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
            drawCentered(q, "X", (left + right) / 2, height - 13);
            q.drawString("Y", 20, top + 2);
        } finally { q.dispose(); }
    }
    private static String tickLabel(double n) {
        if (Math.abs(n) >= 1e5 || (n != 0 && Math.abs(n) < 0.001)) return String.format(java.util.Locale.US, "%.2e", n);
        return String.format(java.util.Locale.US, "%.3f", n).replaceAll("0+$", "").replaceAll("\\.$", "");
    }
    private static void drawCentered(Graphics2D g, String value, int center, int baseline) {
        g.drawString(value, center - g.getFontMetrics().stringWidth(value) / 2, baseline);
    }
}
