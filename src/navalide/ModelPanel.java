package navalide;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import javax.swing.*;

/** Java2D schematic viewer; not a full geometry or finite-element solver. */
public class ModelPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(38, 54, 72);
    private static final Color GRID = new Color(219, 226, 234);
    private static final Color BLUE = new Color(33, 119, 181);
    private static final Color RED = new Color(194, 76, 64);
    private boolean dark = false;
    private JPanel heading;
    private JLabel headingLabel;
    private final DecimalFormat fmt = new DecimalFormat("0.###");
    private Interpreter.ModelData model;
    private final BiConsumer<String, Double> editListener;
    private final Drawing drawing = new Drawing();
    private final JLabel notes = new JLabel(" ");
    private final JToggleButton animate = new JToggleButton("\uD30C\uD615 \uC6C0\uC9C1\uC774\uAE30");
    private final Timer frameTimer;
    private double phase = 0;
    private String dragging = null;
    private final Map<String, Double> temporary = new LinkedHashMap<>();

    public ModelPanel(Interpreter.ModelData data, BiConsumer<String, Double> editListener) {
        super(new BorderLayout(4, 6));
        this.model = data;
        this.editListener = editListener;
        setBackground(Color.WHITE);
        heading = new JPanel(new BorderLayout(8, 2));
        heading.setBorder(BorderFactory.createEmptyBorder(7, 9, 5, 9));
        heading.setBackground(new Color(248, 250, 253));
        headingLabel = new JLabel(data.type().toUpperCase() + "  |  " + data.name() + "  \u00B7  2D \uBAA8\uB378 \uBDF0\uC5B4");
        headingLabel.setFont(headingLabel.getFont().deriveFont(Font.BOLD, 13f));
        heading.add(headingLabel, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
        right.setOpaque(false);
        animate.setVisible(data.type().equals("wave"));
        frameTimer = new Timer(50, e -> {phase += 2 * Math.PI * .05 / Math.max(.2, v("Tw", 5)); drawing.repaint();});
        animate.addActionListener(e -> {if (animate.isSelected()) frameTimer.start(); else frameTimer.stop();});
        right.add(animate);
        heading.add(right, BorderLayout.EAST);
        add(heading, BorderLayout.NORTH);
        drawing.setBackground(Color.WHITE);
        drawing.setPreferredSize(new Dimension(480, 300));
        drawing.setMinimumSize(new Dimension(280, 240));
        add(drawing, BorderLayout.CENTER);
        notes.setForeground(new Color(91, 102, 116));
        notes.setBorder(BorderFactory.createEmptyBorder(5, 9, 8, 9));
        add(notes, BorderLayout.SOUTH);
        if (data.type().equals("wave")) {animate.setSelected(true); frameTimer.start();}
        updateNotes();
    }

    public void setDark(boolean value) {
        dark=value;
        setBackground(ThemeStyler.panel(dark));
        heading.setBackground(dark?new Color(35,45,58):new Color(248,250,253));
        headingLabel.setForeground(ThemeStyler.text(dark));
        notes.setForeground(ThemeStyler.muted(dark));
        drawing.setBackground(ThemeStyler.canvas(dark));
        ThemeStyler.apply(animate,dark);
        repaint();
    }
    private Color ink(){return dark?new Color(218,229,241):INK;}
    private Color grid(){return dark?new Color(47,58,72):GRID;}
    private Color blue(){return dark?new Color(100,178,236):BLUE;}
    private Color red(){return dark?new Color(240,119,108):RED;}
    public void updateModel(Interpreter.ModelData fresh) {
        model = fresh;
        temporary.clear();
        updateNotes();
        drawing.repaint();
    }
    public void stop() { frameTimer.stop(); }
    private double v(String key, double fallback) { return temporary.getOrDefault(key, model.variables().getOrDefault(key, fallback)); }
    private int toX(double m, int left, int right, double length) {
        return (int)Math.round(left + Math.max(0, Math.min(length, m)) / length * (right-left));
    }
    private void updateNotes() {
        switch (model.type()) {
            case "ship": notes.setText("\uAC1C\uB7B5 \uC120\uD615(\uBE44\uB840\uB3C4)  |  LWL " + fmt.format(v("LWL",60)) + " m, B "
                    + fmt.format(v("B",10)) + " m, T " + fmt.format(v("T",3)) + " m, Cb " + fmt.format(v("Cb",.7))
                    + ""); break;
            case "wave": notes.setText("H " + fmt.format(v("H",2)) + " m \u00B7 \u03BB "
                    + fmt.format(v("lambda",20)) + " m \u00B7 T " + fmt.format(v("Tw",5)) + " s  |  \uC120\uD615 \uADDC\uCE59\uD30C \uC608\uC2DC"); break;
            case "beam": {
                double L = Math.max(.01, v("L",5)), a = v("supportA",0), b=v("supportB", L);
                double load = v("loadPos",L/2), p = v("P",0), E=v("E",0), I=v("I",0);
                String def = "";
                if (E > 0 && I > 0 && b>a && load>=a && load<=b) {
                    double aa = load-a, bb = b-load, span = b-a;
                    double atLoad = p * aa*aa*bb*bb / (3*span*E*I);
                    double maxDef=0, maxPos=a;
                    for (int k=0;k<=500;k++) {
                        double local=span*k/500.0;
                        double val=beamDeflection(local,aa,bb,span,p,E,I);
                        if (Math.abs(val)>Math.abs(maxDef)) { maxDef=val; maxPos=local; }
                    }
                    def = " \u00B7 \uD558\uC911\uC810 " + fmt.format(atLoad*1000) + " mm \u00B7 \uCD5C\uB300 "
                        + fmt.format(maxDef*1000) + " mm (x=" + fmt.format(a+maxPos) + " m)";
                }
                notes.setText("\uBCF4 L " + fmt.format(L) + " m \u00B7 \uD558\uC911 " + fmt.format(p) + " N" + def);
                break;
            }
            default: notes.setText("\uC9C0\uC6D0\uD558\uC9C0 \uC54A\uB294 \uBAA8\uB378 \uC720\uD615\uC785\uB2C8\uB2E4."); break;
        }
    }

    /** Euler-Bernoulli simply supported beam with one downward point load. */
    static double beamDeflection(double x,double a,double b,double span,double P,double E,double I) {
        if (span<=0 || E<=0 || I<=0 || x<0 || x>span) return 0;
        if (x<=a) return P*b*x*(span*span-b*b-x*x)/(6*span*E*I);
        double z=span-x;
        return P*a*z*(span*span-a*a-z*z)/(6*span*E*I);
    }
    static double waveElevation(double distance,double H,double lambda,double phase) {
        return .5*H*Math.sin(2*Math.PI*distance/lambda-phase);
    }
    private class Drawing extends JPanel {
        private static final long serialVersionUID=1L;
        private int left, right, lineY;
        Drawing() {
            MouseAdapter mouse = new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) {beginDrag(e);}
                @Override public void mouseDragged(MouseEvent e) {drag(e);}
                @Override public void mouseReleased(MouseEvent e) {finishDrag(e);}
            };
            addMouseListener(mouse); addMouseMotionListener(mouse);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D c = (Graphics2D) g.create();
            c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            c.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            c.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            int w = getWidth(), h = getHeight();
            left=62; right=Math.max(left+80, w-62); lineY=h/2;
            c.setColor(grid());
            for (int x=25;x<w;x+=48) c.drawLine(x,28,x,h-27);
            for (int y=30;y<h;y+=48) c.drawLine(25,y,w-25,y);
            if (model.type().equals("ship")) drawShip(c,w,h);
            else if (model.type().equals("beam")) drawBeam(c,w,h);
            else if (model.type().equals("wave")) drawWave(c,w,h);
            c.dispose();
        }
        private void title(Graphics2D c, String t) {
            c.setColor(ink()); c.setFont(new Font(Font.SANS_SERIF,Font.BOLD,13)); c.drawString(t,22,20);
            c.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,12));
        }
        private void drawShip(Graphics2D c, int w, int h) {
            title(c, "SHIP \u00B7 \uCE21\uBA74 \uBC0F \uD3C9\uBA74 \uAC1C\uB7B5\uB3C4");
            double L = Math.max(1,v("LWL",60)), B=Math.max(.1,v("B",10)), T=Math.max(.1,v("T",3)), Cb=v("Cb",.7);
            double roundness=Math.max(.15,Math.min(.9,Cb));
            int x0=left, x1=right;
            int water=Math.max(74,h/2-20), depth=Math.max(26,Math.min(85,(int)(T/L * (x1-x0)*5.0)));
            c.setStroke(new BasicStroke(1.1f)); c.setColor(blue());
            c.draw(new Line2D.Double(22,water,w-20,water));
            c.drawString("Waterline",28,water-6);
            Path2D hull=new Path2D.Double();
            hull.moveTo(x0,water-10); hull.lineTo(x1,water-10);
            hull.curveTo(x1-12,water+depth*.78,x1-(x1-x0)*.34,water+depth,
                    (x0+x1)/2d,water+depth);
            hull.curveTo(x0+(x1-x0)*.35,water+depth,x0+16,water+depth*.78,x0,water-10);
            hull.closePath(); c.setColor(dark?new Color(77,115,145,175):new Color(168,190,211,170)); c.fill(hull); c.setColor(ink()); c.draw(hull);
            c.setStroke(new BasicStroke(1f)); c.setColor(blue());
            arrowMeasure(c,x0,water+depth+18,x1,water+depth+18,"LWL = "+fmt.format(L)+" m");
            c.drawLine(x1+9,water,x1+9,water+depth); c.drawLine(x1+5,water,x1+13,water);
            c.drawLine(x1+5,water+depth,x1+13,water+depth);
            c.setColor(ink());c.drawString("T = "+fmt.format(T)+" m",Math.max(20,x1-90),water+depth+13);
            int topY=Math.min(h-36,water+depth+85);
            // Block coefficient affects only the schematic hull shape.
            int breadth=Math.max(16,Math.min(70,(int)(B/L*(x1-x0)*2.2*(.60+.55*roundness))));
            if (topY+breadth/2>h-12) topY=h-16-breadth/2;
            Path2D top=new Path2D.Double(); top.moveTo(x0,topY);
            top.curveTo(x0+8,topY-breadth*.44,x1-25,topY-breadth*.6,x1,topY);
            top.curveTo(x1-25,topY+breadth*.6,x0+8,topY+breadth*.44,x0,topY);
            c.setColor(dark?new Color(77,106,129,170):new Color(206,216,228,175));c.fill(top);c.setColor(ink());c.draw(top);
            c.drawString("B = "+fmt.format(B)+" m  |  Cb = "+fmt.format(roundness),x0+9,topY-9);
            c.setColor(new Color(98,110,123)); c.drawString("\uCC38\uACE0: \uCE58\uC218 \uBC0F \uBC29\uD615\uACC4\uC218\uB97C \uBC14\uD0D5\uC73C\uB85C \uD55C \uAC1C\uB7B5 \uD45C\uD604",26,h-13);
        }
        private void arrowMeasure(Graphics2D c, int x0,int y0,int x1,int y1,String label) {
            c.drawLine(x0,y0,x1,y1); c.drawLine(x0,y0-5,x0,y0+5);c.drawLine(x1,y1-5,x1,y1+5);
            c.setColor(ink()); c.drawString(label,(x0+x1)/2-40,y0-5);
        }
        private void drawBeam(Graphics2D c,int w,int h) {
            title(c,"BEAM \u00B7 2D \uD558\uC911 \uBC0F \uC9C0\uC9C0\uC870\uAC74 \uBAA8\uB378");
            double L=Math.max(.01,v("L",5));
            int xa=toX(v("supportA",0),left,right,L);
            int xb=toX(v("supportB",L),left,right,L);
            int xp=toX(v("loadPos",L/2),left,right,L);
            c.setColor(dark?new Color(136,154,172):new Color(148,159,173));
            c.setStroke(new BasicStroke(2f,BasicStroke.CAP_BUTT,BasicStroke.JOIN_ROUND,1f,new float[]{7,5},0));
            c.drawLine(left,lineY,right,lineY);
            c.setStroke(new BasicStroke(1.5f));
            drawSupport(c,xa,lineY); drawSupport(c,xb,lineY);
            c.setColor(red()); c.setStroke(new BasicStroke(2.5f));
            c.drawLine(xp,lineY-89,xp,lineY-13);
            Path2D arrow=new Path2D.Double();arrow.moveTo(xp,lineY-3);arrow.lineTo(xp-8,lineY-18);
            arrow.lineTo(xp+8,lineY-18);arrow.closePath();c.fill(arrow);
            c.drawString("P = "+fmt.format(v("P",0))+" N",Math.min(w-120,xp+11),lineY-79);
            c.setColor(blue());c.setStroke(new BasicStroke(1.6f));
            int yD=lineY+18; c.drawLine(left,yD,right,yD);
            c.drawLine(left,yD-5,left,yD+5);c.drawLine(right,yD-5,right,yD+5);
            c.drawString("L = "+fmt.format(L)+" m",(left+right)/2-33,yD+16);
            double P=v("P",0), E=v("E",0),I=v("I",0);
            double sa=v("supportA",0),sb=v("supportB",L), lp=v("loadPos",L/2);
            if (P>0 && E>0 && I>0 && sb>sa && lp>=sa && lp<=sb) {
                double span=sb-sa, a=lp-sa, b=sb-lp;
                double centerReference=Math.abs(P)*span*span*span/(48.0*E*I);
                if(Double.isFinite(centerReference) && centerReference>0) {
                    // Same reference scale for every load position with identical P/L/E/I.
                    double pxPerMeter=Math.min(72,Math.max(28,h*.20))/centerReference;
                    Path2D deformed=new Path2D.Double();
                    for(int j=0;j<=160;j++) {
                        double x=j/160d*L, local=x-sa;
                        double def=beamDeflection(local,a,b,span,P,E,I);
                        double py=lineY+pxPerMeter*def;
                        double px=left+j/160d*(right-left);
                        if(j==0) deformed.moveTo(px,py);else deformed.lineTo(px,py);
                    }
                    c.setColor(blue());
                    c.setStroke(new BasicStroke(2.6f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                    c.draw(deformed);
                    c.setFont(new Font(Font.SANS_SERIF,Font.PLAIN,11));
                    c.drawString("\uD30C\uB780 \uC2E4\uC120: \uBCC0\uD615 \uD6C4 \u00B7 \uD68C\uC0C9 \uC810\uC120: \uBCC0\uD615 \uC804 (\uACE0\uC815 \uBC30\uC728)",left+5,Math.min(h-26,lineY+99));
                }
            }
            c.setColor(new Color(98,110,123)); c.drawString("\uB4DC\uB798\uADF8: \uC9C0\uC9C0\uC810 \u25B2 \u00B7 \uC9D1\uC911\uD558\uC911 \u2193",25,h-13);
        }
        private void drawSupport(Graphics2D c,int x,int y) {
            Path2D tri=new Path2D.Double();tri.moveTo(x,y+2);tri.lineTo(x-12,y+23);tri.lineTo(x+12,y+23);tri.closePath();
            c.setColor(dark?new Color(78,104,130):new Color(204,218,230));c.fill(tri);c.setColor(ink());c.setStroke(new BasicStroke(1.5f));c.draw(tri);
            c.setColor(new Color(99,115,128)); c.drawLine(x-17,y+26,x+17,y+26);
        }
        private void drawWave(Graphics2D c,int w,int h) {
            title(c,"WAVE \u00B7 \uC120\uD615 \uADDC\uCE59\uD30C(\uC9C4\uD589\uD30C) \uC2DC\uAC01\uD654");
            double H=Math.max(0,v("H",2)), lambda=Math.max(.1,v("lambda",20)), Tw=Math.max(.1,v("Tw",5));
            double xSpan=60.0, dx=(right-left)/xSpan; // fixed physical distance so wavelength changes are visible
            int baseline=h/2;
            c.setColor(new Color(122,133,145));c.setStroke(new BasicStroke(1f));
            c.drawLine(left,baseline,right,baseline);
            c.drawString("\uD3C9\uADE0 \uC218\uBA74",left+3,baseline-9);
            double ampPx = Math.max(0, Math.min(85, H * 17.0));
            Path2D surface = new Path2D.Double(), water=new Path2D.Double();
            for(int x=left;x<=right;x++) {
                double distance=(x-left)/dx;
                double yy=baseline-ampPx*Math.sin(2*Math.PI*distance/lambda-phase);
                if(x==left){surface.moveTo(x,yy);water.moveTo(x,yy);}else {surface.lineTo(x,yy);water.lineTo(x,yy);}
            }
            water.lineTo(right,h-28); water.lineTo(left,h-28);water.closePath();
            c.setColor(dark?new Color(73,152,201,55):new Color(97,177,218,50)); c.fill(water);
            c.setColor(blue());c.setStroke(new BasicStroke(2.5f));c.draw(surface);
            c.setColor(ink());c.setStroke(new BasicStroke(1f));
            int waveEnd=left+(int)(lambda*dx);
            int markY=Math.min(h-68,(int)(baseline+ampPx+16));
            if(waveEnd<=right) {
                c.drawLine(left,markY,waveEnd,markY);
                c.drawLine(left,markY-5,left,markY+5);
                c.drawLine(waveEnd,markY-5,waveEnd,markY+5);
            }
            c.drawString("\u03BB = "+fmt.format(lambda)+" m",left+12,Math.min(h-53,markY+17));
            c.drawString("\uD45C\uC2DC \uAC70\uB9AC: 0\u201360 m",Math.max(left,right-138),h-13);
            c.drawString("\uD30C\uC18D c = "+fmt.format(lambda/Tw)+" m/s",left+3,h-13);
            c.drawString("H = "+fmt.format(H)+" m",right-95,(int)(baseline-ampPx-10));
        }
        private void beginDrag(MouseEvent e) {
            if(!model.type().equals("beam")) return;
            double L=Math.max(.01,v("L",5));
            int mx=e.getX(),my=e.getY();
            int xa=toX(v("supportA",0),left,right,L), xb=toX(v("supportB",L),left,right,L);
            int xp=toX(v("loadPos",L/2),left,right,L);
            if(Math.abs(my-lineY)<34 && Math.abs(mx-xa)<16) dragging="supportA";
            else if(Math.abs(my-lineY)<34 && Math.abs(mx-xb)<16) dragging="supportB";
            else if(Math.abs(my-(lineY-30))<65 && Math.abs(mx-xp)<16) dragging="loadPos";
            if(dragging!=null) setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        private void drag(MouseEvent e) {
            if(dragging==null)return;
            double L=Math.max(.01,v("L",5));
            double x=L*(e.getX()-left)/(double)(right-left);
            double gap=Math.max(.001,.025*L);
            double sa=v("supportA",0),sb=v("supportB",L),load=v("loadPos",L/2);
            if(dragging.equals("supportA")) x=Math.max(0,Math.min(x,Math.min(load-gap,sb-2*gap)));
            if(dragging.equals("supportB")) x=Math.min(L,Math.max(x,Math.max(load+gap,sa+2*gap)));
            if(dragging.equals("loadPos")) x=Math.max(sa+gap,Math.min(x,sb-gap));
            temporary.put(dragging,Math.round(x*10000d)/10000d);
            updateNotes();repaint();
        }
        private void finishDrag(MouseEvent e) {
            if(dragging==null)return;
            drag(e);
            String edited=dragging;double value=v(edited,0);
            dragging=null;setCursor(Cursor.getDefaultCursor());
            if(editListener!=null)editListener.accept(edited,value);
        }
    }
}
