package navalide;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Font;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;

/** A beginner-friendly function registry; no domainfunction boilerplate required. */
public final class UserFunctionDialog extends JDialog {
    private static final long serialVersionUID=1L;
    private final DefaultListModel<FunctionItem> items=new DefaultListModel<>();
    private final JList<FunctionItem> list=new JList<>(items);
    private final JComboBox<String> type=new JComboBox<>(new String[]{"ship","beam","wave"});
    private final JTextField name=new JTextField(22),expression=new JTextField(22);
    private final Runnable onSaved;
    private final boolean dark;
    private String prelude="";

    private static final class FunctionItem {
        final String domain,method,expression,raw;
        FunctionItem(String domain,String method,String expression,String raw) {
            this.domain=domain;this.method=method;this.expression=expression;this.raw=raw;
        }
        public String toString(){return (domain.isEmpty()?"\uC77C\uBC18 \uD568\uC218":domain)+" \u00B7 "+method+"()";}
        boolean simple(){return !domain.isEmpty()&&expression!=null;}
    }

    public UserFunctionDialog(JFrame owner,boolean dark,Runnable onSaved) {
        super(owner,"\uC0AC\uC6A9\uC790 \uD568\uC218 \uAD00\uB9AC",true);
        this.dark=dark;this.onSaved=onSaved;
        setSize(695,420);setMinimumSize(new Dimension(595,370));setLocationRelativeTo(owner);
        load();
        JPanel form=new JPanel(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(7,8,7,8);c.anchor=GridBagConstraints.WEST;
        c.gridx=0;c.gridy=0;form.add(new JLabel("\uACC4\uC0B0 \uB300\uC0C1"),c);
        c.gridy++;form.add(new JLabel("\uD568\uC218 \uC774\uB984"),c);
        c.gridy++;form.add(new JLabel("\uACC4\uC0B0\uC2DD"),c);
        c.gridx=1;c.gridy=0;c.weightx=1;c.fill=GridBagConstraints.HORIZONTAL;form.add(type,c);
        c.gridy++;form.add(name,c);
        c.gridy++;form.add(expression,c);
        c.gridy++;form.add(new JLabel("\uC608: LWL / B  \u2192  \uC120\uBC15 A\uC5D0\uC11C A.ratio()\uB85C \uC0AC\uC6A9"),c);
        JButton add=new JButton("\uB4F1\uB85D / \uC218\uC815"),clear=new JButton("\uC0C8 \uD568\uC218"),remove=new JButton("\uC0AD\uC81C"),advanced=new JButton("\uACE0\uAE09 \uD3B8\uC9D1");
        add.addActionListener(e->saveSelected());
        clear.addActionListener(e->clear());
        remove.addActionListener(e->removeSelected());
        advanced.addActionListener(e->advanced());
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,6,4));
        actions.add(clear);actions.add(remove);actions.add(advanced);actions.add(add);
        JPanel right=new JPanel(new BorderLayout(5,8));
        right.add(new JLabel("\uD568\uC218 \uC774\uB984\uACFC \uACC4\uC0B0\uC2DD\uB9CC \uC785\uB825\uD558\uBA74 \uB4F1\uB85D\uB429\uB2C8\uB2E4."),BorderLayout.NORTH);
        right.add(form,BorderLayout.CENTER);right.add(actions,BorderLayout.SOUTH);
        JPanel left=new JPanel(new BorderLayout(4,5));
        left.add(new JLabel("\uC800\uC7A5\uB41C \uD568\uC218"),BorderLayout.NORTH);
        left.add(new JScrollPane(list),BorderLayout.CENTER);
        JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,left,right);
        split.setDividerLocation(205);split.setResizeWeight(.3);
        JPanel content=new JPanel(new BorderLayout(7,7));content.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        content.add(split,BorderLayout.CENTER);
        content.add(new JLabel("\uD568\uC218\uB294 \uC790\uB3D9 \uC800\uC7A5\uB418\uBA70, \uB2E4\uB978 .dsl \uD30C\uC77C\uC5D0\uC11C\uB3C4 \uC0AC\uC6A9\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4."),BorderLayout.SOUTH);
        setContentPane(content);
        list.addListSelectionListener(e->{if(!e.getValueIsAdjusting())showSelected();});
        ThemeStyler.apply(content,dark);
        ThemeStyler.apply(list,dark);
        clear();
    }
    private void load(){
        try {
            String source=UserFunctionLibrary.read();
            Pattern start=Pattern.compile("(?m)^[ \\t]*(?:domainfunction|function)\\b");
            Matcher mat=start.matcher(source);List<Integer> offsets=new ArrayList<>();
            while(mat.find()) offsets.add(mat.start());
            if(offsets.isEmpty()){prelude=source;return;}
            prelude=source.substring(0,offsets.get(0));
            for(int i=0;i<offsets.size();i++){
                String raw=source.substring(offsets.get(i),i+1<offsets.size()?offsets.get(i+1):source.length()).trim();
                Matcher f=Pattern.compile("(?s)^domainfunction\\s+(ship|beam|wave)\\s+([\\p{L}_][\\p{L}\\p{N}_]*)\\s*\\(\\s*\\)\\s*\\{\\s*return\\s+([^{}\\r\\n]+)\\s*\\}\\s*$").matcher(raw);
                if(f.matches())items.addElement(new FunctionItem(f.group(1),f.group(2),f.group(3).trim(),raw));
                else {
                    Matcher d=Pattern.compile("^(?:domainfunction\\s+(ship|beam|wave)\\s+|function\\s+)([\\p{L}_][\\p{L}\\p{N}_]*)").matcher(raw);
                    if(d.find())items.addElement(new FunctionItem(d.group(1)==null?"":d.group(1),d.group(2),null,raw));
                    else prelude+=raw+"\n";
                }
            }
        }catch(IOException e){JOptionPane.showMessageDialog(this,"\uC800\uC7A5\uB41C \uD568\uC218\uB97C \uC77D\uC744 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.\n"+e.getMessage());}
    }
    private void clear(){list.clearSelection();name.setText("");expression.setText("");type.setSelectedItem("ship");name.requestFocusInWindow();}
    private void showSelected(){
        FunctionItem v=list.getSelectedValue();if(v==null)return;
        if(!v.simple()){
            name.setText(v.method);type.setSelectedItem(v.domain.isEmpty()?"ship":v.domain);
            expression.setText("");expression.setToolTipText("\uC774 \uD568\uC218\uB294 \uBCF5\uC7A1\uD55C \uC815\uC758\uB97C \uD3EC\uD568\uD558\uBBC0\uB85C \uACE0\uAE09 \uD3B8\uC9D1\uC744 \uC0AC\uC6A9\uD558\uC138\uC694.");
        } else {
            type.setSelectedItem(v.domain);name.setText(v.method);expression.setText(v.expression);
            expression.setToolTipText(null);
        }
    }
    private void persist(){
        StringBuilder source=new StringBuilder(prelude.trim());
        for(int i=0;i<items.getSize();i++){
            if(source.length()>0)source.append("\n\n");
            source.append(items.getElementAt(i).raw);
        }
        try {UserFunctionLibrary.write(source.toString());onSaved.run();}
        catch(Exception ex){throw new IllegalArgumentException(ex.getMessage(),ex);}
    }
    private void saveSelected(){
        String domain=(String)type.getSelectedItem(),method=name.getText().trim(),expr=expression.getText().trim();
        if(!method.matches("[\\p{L}_][\\p{L}\\p{N}_]*")){problem("\uD568\uC218 \uC774\uB984\uC740 \uBB38\uC790 \uB610\uB294 \uBC11\uC904\uB85C \uC2DC\uC791\uD574\uC57C \uD569\uB2C8\uB2E4.");return;}
        if(expr.isEmpty()){problem("\uACC4\uC0B0\uC2DD\uC744 \uC785\uB825\uD574 \uC8FC\uC138\uC694. (\uC608: LWL / B)");return;}
        String raw="domainfunction "+domain+" "+method+"() {\n    return "+expr+"\n}";
        int selected=list.getSelectedIndex();
        if(selected>=0&&!items.getElementAt(selected).simple()){
            problem("\uBCF5\uC7A1\uD55C \uD568\uC218\uB294 \uACE0\uAE09 \uD3B8\uC9D1\uC5D0\uC11C \uC218\uC815\uD574 \uC8FC\uC138\uC694.");return;
        }
        for(int i=0;i<items.size();i++)if(i!=selected){
            FunctionItem old=items.getElementAt(i);
            if(old.domain.equals(domain)&&old.method.equals(method)){problem("\uC774\uBBF8 \uB4F1\uB85D\uB41C \uD568\uC218 \uC774\uB984\uC785\uB2C8\uB2E4.");return;}
        }
        FunctionItem replacement=new FunctionItem(domain,method,expr,raw);
        FunctionItem previous=selected>=0?items.getElementAt(selected):null;
        if(selected>=0)items.set(selected,replacement);else {items.addElement(replacement);selected=items.size()-1;}
        try{persist();list.setSelectedIndex(selected);JOptionPane.showMessageDialog(this,method+"() \uD568\uC218\uB97C \uC800\uC7A5\uD588\uC2B5\uB2C8\uB2E4.");}
        catch(IllegalArgumentException e){
            if(previous!=null)items.set(selected,previous);else items.remove(selected);
            problem("\uC800\uC7A5\uD560 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4: "+e.getMessage());
        }
    }
    private void removeSelected(){
        int index=list.getSelectedIndex();if(index<0){problem("\uC0AD\uC81C\uD560 \uD568\uC218\uB97C \uBA3C\uC800 \uC120\uD0DD\uD574 \uC8FC\uC138\uC694.");return;}
        FunctionItem removed=items.remove(index);
        try {persist();clear();}catch(IllegalArgumentException e){items.add(index,removed);problem(e.getMessage());}
    }
    private void advanced(){
        StringBuilder text=new StringBuilder(prelude);
        for(int i=0;i<items.size();i++)text.append("\n\n").append(items.get(i).raw);
        JTextArea area=new JTextArea(text.toString(),20,60);area.setFont(new Font(Font.MONOSPACED,Font.PLAIN,13));
        int choice=JOptionPane.showConfirmDialog(this,new JScrollPane(area),"\uACE0\uAE09 \uD568\uC218 \uCF54\uB4DC \uD3B8\uC9D1",JOptionPane.OK_CANCEL_OPTION);
        if(choice!=JOptionPane.OK_OPTION)return;
        try{UserFunctionLibrary.write(area.getText());items.clear();prelude="";load();onSaved.run();clear();}
        catch(Exception e){problem(e.getMessage());}
    }
    private void problem(String msg){JOptionPane.showMessageDialog(this,msg,"\uD568\uC218 \uB4F1\uB85D",JOptionPane.WARNING_MESSAGE);}
}
