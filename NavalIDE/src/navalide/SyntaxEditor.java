package navalide;

import java.awt.Color;
import java.awt.Font;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JTextPane;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/** Java 8 compatible syntax highlighting editor: no external libraries. */
public final class SyntaxEditor extends JTextPane {
    private static final long serialVersionUID=1L;
    private static final Pattern TOKENS = Pattern.compile("//[^\\r\\n]*|(?:\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?)|[\\p{L}_][\\p{L}\\p{N}_]*|[{}()\\[\\].,=+*/^<>!-]");
    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
        "ship","beam","wave","domainfunction","function","if","else","for","to","step","return"));
    private static final Set<String> BUILTINS = new HashSet<>(Arrays.asList(
        "print","plot","bar","model","sqrt","sin","cos","tan","abs","mean","min","max","matmul",
        "volume","displacement","froude","effectivePower","sectionModulus","bendingStress",
        "waveSpeed","waveFrequency","pointLoadMoment","pointLoadStress","pointLoadDeflection"));
    private static final Set<String> UNITS = new HashSet<>(Arrays.asList(
        "m","m2","m3","m4","mm","cm","km","s","ms","N","kN","Pa","kPa","MPa","GPa","kg","t","knot","Hz"));
    private boolean dark;

    public SyntaxEditor(String source) {
        super();
        setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        setText(source);
        setCaretPosition(0);
        setTabSize(4);
        refreshSyntax();
    }
    @Override public boolean getScrollableTracksViewportWidth() {
        return getParent()==null || getUI().getPreferredSize(this).width <= getParent().getSize().width;
    }
    public void setTabSize(int count) {
        SimpleAttributeSet attrs=new SimpleAttributeSet();
        javax.swing.text.TabStop[] stops=new javax.swing.text.TabStop[64];
        int step=getFontMetrics(getFont()).charWidth(' ') * count;
        for(int i=0;i<stops.length;i++) stops[i]=new javax.swing.text.TabStop((i+1)*step);
        StyleConstants.setTabSet(attrs,new javax.swing.text.TabSet(stops));
        getStyledDocument().setParagraphAttributes(0,getDocument().getLength(),attrs,false);
    }
    public void setLineWrap(boolean ignored) { }
    private Element root(){ return getDocument().getDefaultRootElement(); }
    public int getLineCount(){return root().getElementCount();}
    public int getLineOfOffset(int offset) throws BadLocationException {
        if(offset<0||offset>getDocument().getLength())throw new BadLocationException("line offset",offset);
        return root().getElementIndex(offset);
    }
    public int getLineStartOffset(int line) throws BadLocationException {
        if(line<0||line>=getLineCount())throw new BadLocationException("line",line);
        return root().getElement(line).getStartOffset();
    }
    public int getLineEndOffset(int line) throws BadLocationException {
        if(line<0||line>=getLineCount())throw new BadLocationException("line",line);
        return Math.min(getDocument().getLength(),root().getElement(line).getEndOffset());
    }
    public void replaceRange(String str,int start,int end) {
        try {
            getDocument().remove(start,end-start);
            getDocument().insertString(start,str,null);
        } catch(BadLocationException e) { throw new IllegalArgumentException(e); }
    }
    public void applySyntaxTheme(boolean isDark) {
        dark=isDark;
        setBackground(dark?new Color(23,29,39):Color.WHITE);
        setCaretColor(dark?new Color(222,232,242):new Color(35,48,67));
        setSelectionColor(dark?new Color(51,84,126):new Color(198,222,251));
        refreshSyntax();
    }
    public void refreshSyntax() {
        StyledDocument doc=getStyledDocument();
        int len=doc.getLength();
        if(len==0)return;
        String src;
        try{src=doc.getText(0,len);}catch(BadLocationException e){return;}
        SimpleAttributeSet base=colors(dark?new Color(220,229,240):new Color(39,52,69),false);
        doc.setCharacterAttributes(0,len,base,true);
        Matcher m=TOKENS.matcher(src);
        boolean inComment=false; int commentEnd=-1;
        while(m.find()) {
            String token=m.group(); int start=m.start();
            if(start<commentEnd)continue;
            Color color=null;boolean bold=false;
            if(token.startsWith("//")) {
                color=dark?new Color(124,147,156):new Color(133,144,151);
                commentEnd=m.end();
            } else if(KEYWORDS.contains(token)) {
                color=dark?new Color(187,151,247):new Color(117,70,180);bold=true;
            } else if(Character.isDigit(token.charAt(0))) {
                color=dark?new Color(236,188,118):new Color(170,99,31);
            } else if(UNITS.contains(token)) {
                color=dark?new Color(166,212,143):new Color(66,128,60);
            } else if(BUILTINS.contains(token) || isCall(src,m.end())) {
                color=dark?new Color(105,207,225):new Color(17,113,157);
            } else if(token.length()==1&&"=+-*/^<>".contains(token)) {
                color=dark?new Color(182,191,205):new Color(99,111,130);
            }
            if(color!=null) doc.setCharacterAttributes(start,m.end()-start,colors(color,bold),false);
        }
    }
    private boolean isCall(String src,int index){
        while(index<src.length() && (src.charAt(index)==' '||src.charAt(index)=='\t'))index++;
        return index<src.length()&&src.charAt(index)=='(';
    }
    private static SimpleAttributeSet colors(Color c,boolean bold){
        SimpleAttributeSet attrs=new SimpleAttributeSet();
        StyleConstants.setForeground(attrs,c);
        StyleConstants.setBold(attrs,bold);
        return attrs;
    }
}
