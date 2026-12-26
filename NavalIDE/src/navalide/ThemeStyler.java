package navalide;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;

/** Restricted flat palette for ordinary desktop IDE components. */
public final class ThemeStyler {
    private ThemeStyler() { }
    public static final Color LIGHT_BG=new Color(244,246,249),LIGHT_PANEL=Color.WHITE, LIGHT_TEXT=new Color(45,58,74);
    public static final Color DARK_BG=new Color(20,26,35),DARK_PANEL=new Color(30,38,49),DARK_TEXT=new Color(222,229,240);
    public static Color text(boolean dark){return dark?DARK_TEXT:LIGHT_TEXT;}
    public static Color panel(boolean dark){return dark?DARK_PANEL:LIGHT_PANEL;}
    public static Color canvas(boolean dark){return dark?new Color(23,29,39):Color.WHITE;}
    public static Color border(boolean dark){return dark?new Color(58,69,84):new Color(218,225,233);}
    public static Color muted(boolean dark){return dark?new Color(163,176,190):new Color(102,115,130);}
    public static void apply(Component c,boolean dark){
        if(c instanceof ModelPanel){((ModelPanel)c).setDark(dark);return;}
        if(c instanceof PlotPanel){((PlotPanel)c).setDark(dark);return;}
        Color fg=text(dark),bg=panel(dark);
        if(c instanceof JPanel){
            c.setBackground(bg);c.setForeground(fg);
        }else if(c instanceof JScrollPane){
            c.setBackground(bg);c.setForeground(fg);
        }else if(c instanceof JTextComponent){
            c.setBackground(canvas(dark));c.setForeground(fg);((JTextComponent)c).setCaretColor(fg);
        }else if(c instanceof JList){
            c.setBackground(canvas(dark));c.setForeground(fg);
            ((JList<?>)c).setSelectionBackground(dark?new Color(48,72,99):new Color(215,231,248));
            ((JList<?>)c).setSelectionForeground(fg);
        }else if(c instanceof JButton || c instanceof JToggleButton){
            AbstractButton b=(AbstractButton)c;
            b.setFocusPainted(false);b.setOpaque(true);b.setContentAreaFilled(false);b.setOpaque(true);
            b.setForeground(fg);b.setBackground(dark?new Color(40,50,64):new Color(247,249,252));
            b.setBorder(new CompoundBorder(BorderFactory.createLineBorder(border(dark)),new EmptyBorder(5,10,5,10)));
        }else if(c instanceof JComboBox){
            c.setForeground(fg);c.setBackground(dark?new Color(42,52,65):Color.WHITE);
        }else if(c instanceof JLabel){c.setForeground(fg);}
        else if(c instanceof JTabbedPane){c.setBackground(bg);c.setForeground(fg);}
        else if(c instanceof JMenuBar||c instanceof JMenu||c instanceof JMenuItem){c.setBackground(bg);c.setForeground(fg);}
        else {c.setBackground(bg);c.setForeground(fg);}
        if(c instanceof Container){for(Component child:((Container)c).getComponents())apply(child,dark);}
    }
}
