package navalide;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Component;
import java.awt.Insets;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.ListSelectionModel;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.Timer;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.JCheckBoxMenuItem;
import java.util.prefs.Preferences;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;

/** Swing IDE with file operations, a reference guide, and error highlighting. */
public class IDEFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    // The initial Beam example is also restored by the example button.
    public static final String EXAMPLE = String.join("\n",
        "// NavalIDE | BEAM \uC885\uD569 \uC608\uC81C",
        "// \uACC4\uC0B0 \uB300\uC0C1 \uC815\uC758 -> \uACC4\uC0B0 -> 2D \uBAA8\uB378 -> \uC0AC\uC6A9\uC790 \uD568\uC218 -> \uC870\uAC74\uBB38/\uBC18\uBCF5\uBB38 -> \uADF8\uB798\uD504/\uD589\uB82C",
        "",
        "// 1. \uBCF4 \uAD6C\uC870\uBB3C\uACFC \uC7AC\uB8CC/\uC9C0\uC9C0\uC870\uAC74 \uC815\uC758",
        "beam B1 {",
        "    L = 5 m",
        "    E = 200000000000 Pa",
        "    I = 0.00001 m4",
        "    c = 0.1 m",
        "    P = 10000 N",
        "    loadPos = 2.5 m",
        "    supportA = 0 m",
        "    supportB = 5 m",
        "    M = 12500 N*m",
        "}",
        "",
        "// 2. \uC804\uACF5 \uB0B4\uC7A5 \uD568\uC218\uC640 2D \uBAA8\uB378\uB9C1",
        "print(B1.sectionModulus())",
        "print(B1.bendingStress())",
        "print(B1.pointLoadMoment())",
        "print(B1.pointLoadStress())",
        "print(B1.pointLoadDeflection())",
        "model(B1)",
        "",
        "// 3. \uACC4\uC0B0 \uB300\uC0C1 \uC804\uC6A9 \uC0AC\uC6A9\uC790 \uD568\uC218 (\uC9C0\uC9C0\uC810 \uAC04 \uAC70\uB9AC \uBE44\uC728)",
        "domainfunction beam supportRatio() {",
        "    return (supportB - supportA) / L",
        "}",
        "print(B1.supportRatio())",
        "",
        "// 4. \uC870\uAC74\uBB38: \uD558\uC911\uC774 \uBCF4\uC758 \uC911\uC559\uC5D0 \uC788\uB294\uC9C0 \uD655\uC778",
        "if (B1.loadPos == B1.L / 2) {",
        "    print(B1.pointLoadDeflection())",
        "} else {",
        "    print(B1.pointLoadMoment())",
        "}",
        "",
        "// 5. \uC77C\uBC18 \uC0AC\uC6A9\uC790 \uD568\uC218\uC640 \uBC18\uBCF5\uBB38",
        "// \uC911\uC559 \uC9D1\uC911\uD558\uC911 \uCC98\uC9D0 (mm). \uC774 \uC608\uC81C\uC758 L=5m, E=200GPa, I=0.00001m4\uC5D0 \uD574\uB2F9",
        "function midDeflectionMm(forceN) {",
        "    return forceN * 5 * 5 * 5 * 1000 / (48 * 200000000000 * 0.00001)",
        "}",
        "for k = 1 to 3 {",
        "    print(midDeflectionMm(k * 2000))",
        "}",
        "",
        "// 6. \uBC30\uC5F4\uACFC \uADF8\uB798\uD504: \uD558\uC911(N)\uC5D0 \uB530\uB978 \uC911\uC559 \uCC98\uC9D0(mm)",
        "loads = [2000, 4000, 6000, 8000, 10000]",
        "d2 = midDeflectionMm(2000)",
        "d4 = midDeflectionMm(4000)",
        "d6 = midDeflectionMm(6000)",
        "d8 = midDeflectionMm(8000)",
        "d10 = midDeflectionMm(10000)",
        "deflectionMm = [d2, d4, d6, d8, d10]",
        "plot(loads, deflectionMm)",
        "bar(loads, deflectionMm)",
        "",
        "// 7. \uD589\uB82C \uACC4\uC0B0 (\uAD6C\uC870\uD574\uC11D\uC5D0 \uC0AC\uC6A9\uD558\uB294 \uAE30\uBCF8 \uC5F0\uC0B0 \uD615\uD0DC)",
        "K = [[2, -1], [-1, 2]]",
        "u = [[1], [2]]",
        "print(matmul(K, u))"
    ) + "\n";

    private final SyntaxEditor editor = new SyntaxEditor(EXAMPLE);
    private final JTextArea output = new JTextArea("\uC2E4\uD589 \uBC84\uD2BC\uC744 \uB20C\uB7EC \uACC4\uC0B0 \uACB0\uACFC\uB97C \uD655\uC778\uD558\uC138\uC694.");
    private final JTabbedPane resultTabs = new JTabbedPane();
    private final JLabel status = new JLabel("\uC900\uBE44\uB428");
    private final JLabel cursorStatus = new JLabel("1\uD589, 1\uC5F4");
    private final Interpreter interpreter = new Interpreter();
    private final Map<String, ModelPanel> modelPanels = new LinkedHashMap<>();
    private final Timer modelPreviewTimer = new Timer(850, event -> updateModelPreview());
    private final Timer syntaxTimer = new Timer(120, event -> editor.refreshSyntax());
    private final Preferences preferences = Preferences.userNodeForPackage(IDEFrame.class);
    private boolean darkMode;
    private JButton runButton;
    private JSplitPane mainSplit;
    private JToggleButton themeButton;
    private JCheckBoxMenuItem themeMenu;
    private boolean initialDividerApplied;

    // An independent line-number gutter shares the editor font.
    private final JTextArea lineNumbers = new JTextArea("1");
    private final JComboBox<String> domainSelector = new JComboBox<>(new String[]{"ship", "beam", "wave"});
    private final JLabel activeScopeLabel = new JLabel("\uAE30\uBCF8 \uC548\uB0B4: ship");
    private final DefaultListModel<DomainCatalog.VariableInfo> variableModel = new DefaultListModel<>();
    private final DefaultListModel<DomainCatalog.FunctionInfo> functionModel = new DefaultListModel<>();
    private final JList<DomainCatalog.VariableInfo> variableList = new JList<>(variableModel);
    private final JList<DomainCatalog.FunctionInfo> functionList = new JList<>(functionModel);
    private final JTextArea details = new JTextArea("\uBCC0\uC218\uB098 \uD568\uC218\uB97C \uC120\uD0DD\uD558\uBA74 \uC124\uBA85\uC774 \uD45C\uC2DC\uB429\uB2C8\uB2E4.");
    private Scope scopeAtCaret;
    private boolean updatingSelection;
    private boolean functionSelectedLast;
    private Object problemHighlight;

    private static final Pattern OBJECT_OPEN = Pattern.compile(
            "^\\s*(ship|beam|wave)\\s+([\\p{L}_][\\p{L}\\p{N}_]*)\\s*\\{");

    private static final class Scope {
    private final String type;
    private final String name;
    Scope(String type,String name) {
        this.type = type;
        this.name = name;
    }
    public String type() { return type; }
    public String name() { return name; }
    @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof Scope)) return false; Scope that=(Scope)other; return java.util.Objects.equals(this.type, that.type) && java.util.Objects.equals(this.name, that.name); }
    @Override public int hashCode() { return java.util.Objects.hash(type, name); }
 

    }

    // Track the active file and unsaved edits.
    private Path currentFile;
    private String lastSavedText = EXAMPLE;
    private boolean modified;

    public IDEFrame() {
        super("NavalIDE");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1240, 900);
        setMinimumSize(new Dimension(800, 700));
        setLocationRelativeTo(null);
        modelPreviewTimer.setRepeats(false);
        syntaxTimer.setRepeats(false);
        darkMode=preferences.getBoolean("darkMode",false);
        buildUI();
        installListeners();
        applyTheme(darkMode);
        updateTitle();
        updateCursorPosition();
        updateGuideFromCaret();
    }

    private void buildUI() {
        editor.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        editor.setTabSize(4);
        editor.setLineWrap(false);
        editor.setMargin(new Insets(6, 8, 6, 8));
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        output.setEditable(false);
        output.setMargin(new Insets(6, 8, 6, 8));

        // Display line numbers in a separate text area to avoid overlap.
        lineNumbers.setEditable(false);
        lineNumbers.setFocusable(false);
        lineNumbers.setFont(editor.getFont());
        lineNumbers.setMargin(new Insets(6, 5, 6, 8));
        lineNumbers.setColumns(3);
        lineNumbers.setBackground(new Color(244, 245, 248));
        lineNumbers.setForeground(new Color(107, 114, 128));
        lineNumbers.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(215, 218, 223)));
        JScrollPane editorScroll = new JScrollPane(editor);
        editorScroll.setRowHeaderView(lineNumbers);
        updateLineNumbers();

        JButton newButton = new JButton("\uC0C8 \uD30C\uC77C");
        newButton.addActionListener(event -> newFile());
        JButton openButton = new JButton("\uC5F4\uAE30");
        openButton.addActionListener(event -> openFile());
        JButton saveButton = new JButton("\uC800\uC7A5");
        saveButton.addActionListener(event -> saveFile());
        JButton saveAsButton = new JButton("\uB2E4\uB978 \uC774\uB984\uC73C\uB85C \uC800\uC7A5");
        saveAsButton.addActionListener(event -> saveFileAs());
        runButton = new JButton("\u25B6 \uC2E4\uD589 (Ctrl+Enter)");
        runButton.addActionListener(event -> execute());
        JButton functionButton = new JButton("\uC0AC\uC6A9\uC790 \uD568\uC218 \uB4F1\uB85D");
        functionButton.addActionListener(event -> editLibrary());
        JButton resetButton = new JButton("Beam \uC608\uC81C \uBCF5\uC6D0");
        resetButton.addActionListener(event -> restoreExample());

        // File menus and keyboard shortcuts.
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("\uD30C\uC77C");
        fileMenu.add(makeMenuItem("\uC0C8 \uD30C\uC77C", KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK, this::newFile));
        fileMenu.add(makeMenuItem("\uC5F4\uAE30", KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK, this::openFile));
        fileMenu.add(makeMenuItem("\uC800\uC7A5", KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK, this::saveFile));
        fileMenu.add(makeMenuItem("\uB2E4\uB978 \uC774\uB984\uC73C\uB85C \uC800\uC7A5", KeyEvent.VK_S,
                InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK, this::saveFileAs));
        fileMenu.addSeparator();
        fileMenu.add(makeMenuItem("\uC885\uB8CC", 0, 0, this::closeWindow));
        JMenu runMenu = new JMenu("\uC2E4\uD589");
        runMenu.add(makeMenuItem("\uCF54\uB4DC \uC2E4\uD589", KeyEvent.VK_ENTER,
                InputEvent.CTRL_DOWN_MASK, this::execute));
        menuBar.add(fileMenu);
        JMenu toolMenu = new JMenu("\uB3C4\uAD6C");
        toolMenu.add(makeMenuItem("\uC0AC\uC6A9\uC790 \uD568\uC218 \uB77C\uC774\uBE0C\uB7EC\uB9AC", 0, 0, this::editLibrary));
        toolMenu.add(makeMenuItem("\uBAA8\uB378\uB9C1 \uC608\uC81C \uC0BD\uC785", 0, 0, this::insertModelDemo));
        menuBar.add(runMenu);
        menuBar.add(toolMenu);
        JMenu viewMenu=new JMenu("\uBCF4\uAE30");
        themeMenu=new JCheckBoxMenuItem("\uB2E4\uD06C \uBAA8\uB4DC");
        themeMenu.addActionListener(event -> applyTheme(themeMenu.isSelected()));
        viewMenu.add(themeMenu);
        menuBar.add(viewMenu);
        setJMenuBar(menuBar);

        // Run the DSL source with Ctrl+Enter.
        editor.getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK), "runDsl");
        editor.getActionMap().put("runDsl", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                execute();
            }
        });

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JLabel brand=new JLabel("NavalIDE");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD,16f));
        brand.setBorder(new EmptyBorder(0,0,0,12));
        toolbar.add(brand);
        toolbar.add(newButton);
        toolbar.add(openButton);
        toolbar.add(saveButton);
        toolbar.add(saveAsButton);
        toolbar.add(runButton);
        toolbar.add(functionButton);
        toolbar.add(resetButton);
        themeButton=new JToggleButton("\uB2E4\uD06C \uBAA8\uB4DC");
        themeButton.addActionListener(event -> applyTheme(themeButton.isSelected()));
        toolbar.add(themeButton);

        JPanel editorPanel = new JPanel(new BorderLayout(0, 5));
        editorPanel.add(new JLabel("DSL \uCF54\uB4DC \uD3B8\uC9D1"), BorderLayout.NORTH);
        editorPanel.add(editorScroll, BorderLayout.CENTER);

        JPanel outputPanel = new JPanel(new BorderLayout(0, 5));
        outputPanel.add(new JLabel("\uC2E4\uD589 \uACB0\uACFC / \uADF8\uB798\uD504"), BorderLayout.NORTH);
        resultTabs.addTab("\uC2E4\uD589 \uACB0\uACFC", new JScrollPane(output));
        outputPanel.add(resultTabs, BorderLayout.CENTER);

        // Keep the editor and reference guide above the result panel.
        JSplitPane editorAndGuide = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                editorPanel, createGuidePanel());
        editorAndGuide.setResizeWeight(0.74);
        editorAndGuide.setDividerLocation(710);
        editorAndGuide.setContinuousLayout(true);

        outputPanel.setMinimumSize(new Dimension(260, 350));
        editorAndGuide.setMinimumSize(new Dimension(380, 240));
        mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, editorAndGuide, outputPanel);
        mainSplit.setResizeWeight(0.45);
        mainSplit.setContinuousLayout(true);
        mainSplit.setDividerLocation(350);

        JPanel statusBar = new JPanel(new BorderLayout(12, 0));
        statusBar.add(status, BorderLayout.CENTER);
        statusBar.add(cursorStatus, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(new EmptyBorder(8, 12, 10, 12));
        content.add(toolbar, BorderLayout.NORTH);
        content.add(mainSplit, BorderLayout.CENTER);
        content.add(statusBar, BorderLayout.SOUTH);
        setContentPane(content);
    }

    private void applyTheme(boolean dark) {
        darkMode=dark;
        preferences.putBoolean("darkMode",dark);
        if(themeButton!=null){themeButton.setSelected(dark);themeButton.setText(dark?"\uB77C\uC774\uD2B8 \uBAA8\uB4DC":"\uB2E4\uD06C \uBAA8\uB4DC");}
        if(themeMenu!=null)themeMenu.setSelected(dark);
        ThemeStyler.apply(getContentPane(),dark);
        if(getJMenuBar()!=null)ThemeStyler.apply(getJMenuBar(),dark);
        editor.applySyntaxTheme(dark);
        lineNumbers.setBackground(dark?new Color(32,41,53):new Color(244,246,249));
        lineNumbers.setForeground(ThemeStyler.muted(dark));
        lineNumbers.setBorder(BorderFactory.createMatteBorder(0,0,0,1,ThemeStyler.border(dark)));
        details.setBackground(dark?new Color(34,43,55):new Color(247,249,252));
        activeScopeLabel.setForeground(ThemeStyler.muted(dark));
        runButton.setBackground(dark?new Color(52,108,157):new Color(40,111,170));
        runButton.setForeground(Color.WHITE);
        for(ModelPanel panel:modelPanels.values())panel.setDark(dark);
        if(resultTabs!=null){
            for(int i=0;i<resultTabs.getTabCount();i++) {
                java.awt.Component c=resultTabs.getComponentAt(i);
                if(c instanceof PlotPanel)((PlotPanel)c).setDark(dark);
                else if(c instanceof ModelPanel)((ModelPanel)c).setDark(dark);
            }
        }
        getContentPane().revalidate();getContentPane().repaint();
    }

    private JPanel createGuidePanel() {
        JPanel guide = new JPanel(new BorderLayout(5, 8));
        guide.setPreferredSize(new Dimension(330, 450));
        guide.setMinimumSize(new Dimension(240, 250));
        guide.setBorder(new EmptyBorder(4, 9, 4, 2));

        JLabel header = new JLabel("\uC804\uACF5 \uBCC0\uC218\uC640 \uD568\uC218 \uC548\uB0B4");
        header.setFont(header.getFont().deriveFont(Font.BOLD, 14f));
        JPanel heading = new JPanel(new BorderLayout(3, 5));
        heading.add(header, BorderLayout.NORTH);
        JPanel selectRow = new JPanel(new BorderLayout(5, 4));
        selectRow.add(new JLabel("\uACC4\uC0B0 \uB300\uC0C1"), BorderLayout.WEST);
        selectRow.add(domainSelector, BorderLayout.CENTER);
        heading.add(selectRow, BorderLayout.CENTER);
        JPanel scopeRow = new JPanel(new BorderLayout());
        activeScopeLabel.setForeground(new Color(90, 98, 108));
        scopeRow.add(activeScopeLabel, BorderLayout.CENTER);
        heading.add(scopeRow, BorderLayout.SOUTH);
        guide.add(heading, BorderLayout.NORTH);

        variableList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        functionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultListCellRenderer renderer = new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof DomainCatalog.VariableInfo) setText(((DomainCatalog.VariableInfo)value).displayText());
                if (value instanceof DomainCatalog.FunctionInfo) setText(((DomainCatalog.FunctionInfo)value).displayText());
                setBorder(new EmptyBorder(4, 6, 4, 3));
                return this;
            }
        };
        variableList.setCellRenderer(renderer);
        functionList.setCellRenderer(renderer);
        variableList.addListSelectionListener(event -> {
            if (event.getValueIsAdjusting() || updatingSelection) return;
            DomainCatalog.VariableInfo info = variableList.getSelectedValue();
            if (info == null) return;
            updatingSelection = true;
            functionList.clearSelection();
            updatingSelection = false;
            functionSelectedLast = false;
            details.setText(info.name() + " \u2014 " + info.description()
                    + "\n\uB2E8\uC704: " + (info.unit().trim().isEmpty() ? "\uC5C6\uC74C" : info.unit())
                    + "\n\uD5C8\uC6A9 \uBC94\uC704: " + info.range() + "\n" + info.help());
            details.setCaretPosition(0);
        });
        functionList.addListSelectionListener(event -> {
            if (event.getValueIsAdjusting() || updatingSelection) return;
            DomainCatalog.FunctionInfo info = functionList.getSelectedValue();
            if (info == null) return;
            updatingSelection = true;
            variableList.clearSelection();
            updatingSelection = false;
            functionSelectedLast = true;
            details.setText(info.name() + "() \u2014 " + info.description()
                    + "\n\uACC4\uC0B0\uC2DD: " + info.formula()
                    + "\n\uD544\uC694\uD55C \uBCC0\uC218: " + info.requiredVariables());
            details.setCaretPosition(0);
        });
        MouseAdapter insertOnDoubleClick = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) insertSelected();
            }
        };
        variableList.addMouseListener(insertOnDoubleClick);
        functionList.addMouseListener(insertOnDoubleClick);

        JPanel vars = new JPanel(new BorderLayout(0, 4));
        vars.add(new JLabel("\uAE30\uBCF8 \uBCC0\uC218 (\uB450 \uBC88 \uD074\uB9AD\uD558\uBA74 \uC785\uB825)"), BorderLayout.NORTH);
        vars.add(new JScrollPane(variableList), BorderLayout.CENTER);
        JPanel funcs = new JPanel(new BorderLayout(0, 4));
        funcs.add(new JLabel("\uB0B4\uC7A5 \uD568\uC218 (\uB450 \uBC88 \uD074\uB9AD\uD558\uBA74 \uC785\uB825)"), BorderLayout.NORTH);
        funcs.add(new JScrollPane(functionList), BorderLayout.CENTER);
        JSplitPane guideLists = new JSplitPane(JSplitPane.VERTICAL_SPLIT, vars, funcs);
        guideLists.setResizeWeight(0.56);
        guideLists.setDividerLocation(120);
        guide.add(guideLists, BorderLayout.CENTER);

        details.setEditable(false);
        details.setFocusable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setFont(new Font(Font.DIALOG, Font.PLAIN, 12));
        details.setBackground(new Color(247, 248, 250));
        details.setMargin(new Insets(8, 8, 8, 8));
        JScrollPane detailScroll = new JScrollPane(details);
        detailScroll.setPreferredSize(new Dimension(280, 68));
        JButton insertButton = new JButton("\uC120\uD0DD\uD55C \uBCC0\uC218 / \uD568\uC218 \uCF54\uB4DC\uC5D0 \uC0BD\uC785");
        insertButton.addActionListener(event -> insertSelected());
        JPanel bottom = new JPanel(new BorderLayout(0, 5));
        bottom.add(detailScroll, BorderLayout.CENTER);
        bottom.add(insertButton, BorderLayout.SOUTH);
        guide.add(bottom, BorderLayout.SOUTH);

        domainSelector.addActionListener(event -> {
            if (!updatingSelection) showDomain((String) domainSelector.getSelectedItem());
        });
        showDomain("ship");
        return guide;
    }

    private void showDomain(String type) {
        if (type == null) return;
        variableModel.clear();
        functionModel.clear();
        for (DomainCatalog.VariableInfo info : DomainCatalog.variables(type)) variableModel.addElement(info);
        for (DomainCatalog.FunctionInfo info : DomainCatalog.functions(type)) functionModel.addElement(info);
        try {
            for (Parser.Statement node : new Parser(new Lexer(UserFunctionLibrary.read()).tokenize()).parse()) {
                if (node instanceof Parser.DomainFunctionDef && ((Parser.DomainFunctionDef)node).domain().equals(type)) {
                    Parser.DomainFunctionDef fn = (Parser.DomainFunctionDef) node;

                    functionModel.addElement(new DomainCatalog.FunctionInfo(fn.name(), "\uC0AC\uC6A9\uC790 \uB4F1\uB85D \uD568\uC218",
                        "\uC0AC\uC6A9\uC790\uAC00 \uC815\uC758\uD55C \uD568\uC218", String.join(", ", fn.parameters())));
                }
            }
        } catch (Exception ignored) { /* Incomplete definitions are validated when saved. */ }
        details.setText("\uBCC0\uC218 \uB610\uB294 \uD568\uC218\uB97C \uC120\uD0DD\uD574 \uC758\uBBF8, \uB2E8\uC704\uC640 \uACC4\uC0B0\uC2DD\uC744 \uD655\uC778\uD558\uC138\uC694.\n"
                + "\uAE30\uBCF8 \uBCC0\uC218 \uC678\uC5D0 \uC6D0\uD558\uB294 \uC0AC\uC6A9\uC790 \uC815\uC758 \uBCC0\uC218\uB3C4 \uB9CC\uB4E4 \uC218 \uC788\uC2B5\uB2C8\uB2E4.");
        functionSelectedLast = false;
    }

    /** Use text before the cursor to detect scopes in partially written code. */
    private static Scope findScope(String source, int caret) {
        String prefix = source.substring(0, Math.max(0, Math.min(caret, source.length())));
        Scope active = null;
        int braceDepth = 0;
        int activeDepth = -1;
        for (String line : prefix.split("\\R", -1)) {
            int comment = line.indexOf("//");
            String code = comment >= 0 ? line.substring(0, comment) : line;
            Matcher match = OBJECT_OPEN.matcher(code);
            if (match.find() && active == null) {
                active = new Scope(match.group(1), match.group(2));
                activeDepth = braceDepth + 1;
            }
            for (int i = 0; i < code.length(); i++) {
                char c = code.charAt(i);
                if (c == '{') braceDepth++;
                else if (c == '}') {
                    braceDepth = Math.max(0, braceDepth - 1);
                    if (active != null && braceDepth < activeDepth) {
                        active = null;
                        activeDepth = -1;
                    }
                }
            }
        }
        return active;
    }

    private void updateGuideFromCaret() {
        scopeAtCaret = findScope(editor.getText(), editor.getCaretPosition());
        if (scopeAtCaret == null) {
            activeScopeLabel.setText("\uD604\uC7AC \uC704\uCE58: \uBE14\uB85D \uBC16 (\uC9C1\uC811 \uC120\uD0DD \uAC00\uB2A5)");
            return;
        }
        activeScopeLabel.setText("\uD604\uC7AC \uC704\uCE58: " + scopeAtCaret.type() + " " + scopeAtCaret.name());
        if (!scopeAtCaret.type().equals(domainSelector.getSelectedItem())) {
            updatingSelection = true;
            domainSelector.setSelectedItem(scopeAtCaret.type());
            updatingSelection = false;
            showDomain(scopeAtCaret.type());
        }
    }

    private void insertSelected() {
        String code = null;
        if (functionSelectedLast && functionList.getSelectedValue() != null) {
            DomainCatalog.FunctionInfo fn = functionList.getSelectedValue();
            String type = (String) domainSelector.getSelectedItem();
            String objectName = scopeAtCaret != null && scopeAtCaret.type().equals(type)
                    ? scopeAtCaret.name() : findFirstObjectName(type);
            if (objectName == null) {
                JOptionPane.showMessageDialog(this,
                        "\uBA3C\uC800 " + type + " A { ... } \uD615\uD0DC\uC758 \uACC4\uC0B0 \uB300\uC0C1\uC744 \uC791\uC131\uD558\uC138\uC694.\n"
                        + "\uADF8\uB2E4\uC74C \uD568\uC218\uB97C \uC785\uB825\uD560 \uC218 \uC788\uC2B5\uB2C8\uB2E4.",
                        "\uACC4\uC0B0 \uB300\uC0C1\uC774 \uD544\uC694\uD569\uB2C8\uB2E4", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            code = objectName + "." + fn.name() + "()";
        } else if (variableList.getSelectedValue() != null) {
            code = variableList.getSelectedValue().name();
        } else if (functionList.getSelectedValue() != null) {
            functionSelectedLast = true;
            insertSelected();
            return;
        }
        if (code == null) {
            JOptionPane.showMessageDialog(this, "\uBCC0\uC218\uB098 \uD568\uC218\uB97C \uBA3C\uC800 \uC120\uD0DD\uD574 \uC8FC\uC138\uC694.");
            return;
        }
        editor.requestFocusInWindow();
        editor.replaceSelection(code);
    }

    private String findFirstObjectName(String type) {
        for (String line : editor.getText().split("\\R")) {
            Matcher m = OBJECT_OPEN.matcher(line);
            if (m.find() && type.equals(m.group(1))) return m.group(2);
        }
        return null;
    }

    private void updateLineNumbers() {
        int count = Math.max(1, editor.getLineCount());
        int previousCount = lineNumbers.getLineCount();
        if (count == previousCount && !lineNumbers.getText().isEmpty()) return;
        StringBuilder numbers = new StringBuilder();
        for (int i = 1; i <= count; i++) {
            if (i > 1) numbers.append('\n');
            numbers.append(i);
        }
        lineNumbers.setColumns(Math.max(3, Integer.toString(count).length() + 1));
        lineNumbers.setText(numbers.toString());
    }

    private void clearProblemHighlight() {
        if (problemHighlight != null) {
            editor.getHighlighter().removeHighlight(problemHighlight);
            problemHighlight = null;
        }
    }

    private void highlightProblemLine(int line, boolean error) {
        clearProblemHighlight();
        if (line < 1 || line > editor.getLineCount()) return;
        try {
            int start = editor.getLineStartOffset(line - 1);
            int end = editor.getLineEndOffset(line - 1);
            problemHighlight = editor.getHighlighter().addHighlight(start, end,
                    new DefaultHighlighter.DefaultHighlightPainter(
                            error ? (darkMode?new Color(103,45,53):new Color(255,218,218)) : (darkMode?new Color(96,78,45):new Color(255,241,190))));
            if (error) {
                editor.setCaretPosition(start);
                editor.requestFocusInWindow();
            }
        } catch (BadLocationException ignored) {
            // Retry highlighting at the next execution if the line was removed.
        }
    }

    private JMenuItem makeMenuItem(String text, int keyCode, int modifiers, Runnable action) {
        JMenuItem item = new JMenuItem(text);
        if (keyCode != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(keyCode, modifiers));
        }
        item.addActionListener(event -> action.run());
        return item;
    }

    private void installListeners() {
        editor.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { onEdited(); }
            @Override public void removeUpdate(DocumentEvent event) { onEdited(); }
            @Override public void changedUpdate(DocumentEvent event) { /* syntax style, no text change */ }
        });
        editor.addCaretListener(event -> {
            updateCursorPosition();
            updateGuideFromCaret();
        });
        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent event) { fitInitialDivider(); }
            @Override public void windowClosing(WindowEvent event) { closeWindow(); }
        });
    }

    private void onEdited() {
        syntaxTimer.restart();
        if (!modelPanels.isEmpty()) modelPreviewTimer.restart();
        boolean isModified = !editor.getText().equals(lastSavedText);
        if (modified != isModified) {
            modified = isModified;
            updateTitle();
        }
        // Defer related Swing document updates until the document event completes.
        SwingUtilities.invokeLater(() -> {
            updateLineNumbers();
            clearProblemHighlight();
            updateGuideFromCaret();
        });
    }

    private void fitInitialDivider() {
        if(initialDividerApplied)return;
        initialDividerApplied=true;
        int available=mainSplit.getHeight()-mainSplit.getDividerSize();
        if(available>0) {
            int bottom=Math.max(350,(int)(available*.52));
            mainSplit.setDividerLocation(Math.max(240,available-bottom));
        }
    }

    private void updateTitle() {
        String name = currentFile == null ? "\uC0C8 \uD30C\uC77C" : currentFile.getFileName().toString();
        setTitle((modified ? "* " : "") + name + " - NavalIDE");
    }

    private void updateCursorPosition() {
        try {
            int position = editor.getCaretPosition();
            int line = editor.getLineOfOffset(position);
            int column = position - editor.getLineStartOffset(line);
            cursorStatus.setText((line + 1) + "\uD589, " + (column + 1) + "\uC5F4");
        } catch (BadLocationException ignored) {
            cursorStatus.setText("");
        }
    }

    private boolean confirmSaveChanges() {
        if (!modified) {
            return true;
        }
        String[] choices = {"\uC800\uC7A5", "\uC800\uC7A5\uD558\uC9C0 \uC54A\uC74C", "\uCDE8\uC18C"};
        int result = JOptionPane.showOptionDialog(this,
                "\uC218\uC815\uD55C \uCF54\uB4DC\uAC00 \uC544\uC9C1 \uC800\uC7A5\uB418\uC9C0 \uC54A\uC558\uC2B5\uB2C8\uB2E4. \uC800\uC7A5\uD560\uAE4C\uC694?",
                "\uC800\uC7A5\uB418\uC9C0 \uC54A\uC740 \uBCC0\uACBD \uB0B4\uC6A9", JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE, null, choices, choices[0]);
        if (result == 0) {
            return saveFile();
        }
        return result == 1;
    }

    private void newFile() {
        if (!confirmSaveChanges()) {
            return;
        }
        currentFile = null;
        editor.setText("");
        editor.setCaretPosition(0);
        markSaved("");
        output.setText("\uC2E4\uD589 \uBC84\uD2BC\uC744 \uB20C\uB7EC \uACC4\uC0B0 \uACB0\uACFC\uB97C \uD655\uC778\uD558\uC138\uC694.");
        clearCharts();
        status.setText("\uC0C8 \uD30C\uC77C\uC744 \uB9CC\uB4E4\uC5C8\uC2B5\uB2C8\uB2E4.");
    }

    private void restoreExample() {
        if (!confirmSaveChanges()) {
            return;
        }
        currentFile = null;
        editor.setText(EXAMPLE);
        editor.setCaretPosition(0);
        markSaved(EXAMPLE);
        clearCharts();
        status.setText("\uC608\uC81C \uCF54\uB4DC\uB97C \uBD88\uB7EC\uC654\uC2B5\uB2C8\uB2E4.");
    }

    /** Restricts DSL files to the project and returns a relative path. */
    private Path toProjectRelativePath(java.io.File selectedFile) {
        Path project = java.nio.file.Paths.get("").toAbsolutePath().normalize();
        Path selected = selectedFile.toPath().toAbsolutePath().normalize();
        if (!selected.startsWith(project) || selected.equals(project)) {
            JOptionPane.showMessageDialog(this,
                    "DSL files must be inside the project folder.",
                    "Invalid file location", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return project.relativize(selected);
    }

    private JFileChooser newFileChooser() {
        JFileChooser chooser = new JFileChooser(new java.io.File("."));
        chooser.setFileFilter(new FileNameExtensionFilter("NavalIDE \uCF54\uB4DC (*.dsl, *.txt)", "dsl", "txt"));
        if (currentFile != null) {
            chooser.setSelectedFile(currentFile.toFile());
        }
        return chooser;
    }

    private void openFile() {
        if (!confirmSaveChanges()) {
            return;
        }
        JFileChooser chooser = newFileChooser();
        chooser.setDialogTitle("DSL \uD30C\uC77C \uC5F4\uAE30");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path selected = toProjectRelativePath(chooser.getSelectedFile());
        if (selected == null) return;
        try {
            String text = new String(Files.readAllBytes(selected), StandardCharsets.UTF_8);
            if (text.startsWith("\uFEFF")) {
                text = text.substring(1);
            }
            currentFile = selected;
            editor.setText(text);
            editor.setCaretPosition(0);
            markSaved(text);
            clearCharts();
            status.setText("\uBD88\uB7EC\uC634: " + selected.getFileName());
        } catch (IOException exception) {
            showFileError("\uD30C\uC77C\uC744 \uC5F4 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.", exception);
        }
    }

    private boolean saveFile() {
        if (currentFile == null) {
            return saveFileAs();
        }
        return writeFile(currentFile);
    }

    private boolean saveFileAs() {
        JFileChooser chooser = newFileChooser();
        chooser.setDialogTitle("DSL \uD30C\uC77C \uC800\uC7A5");
        if (currentFile == null) {
            chooser.setSelectedFile(new java.io.File("untitled.dsl"));
        }
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        Path selected = toProjectRelativePath(chooser.getSelectedFile());
        if (selected == null) return false;
        String fileName = selected.getFileName().toString();
        if (!fileName.contains(".")) {
            selected = selected.resolveSibling(fileName + ".dsl");
        }
        if (Files.exists(selected) && !selected.equals(currentFile)) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "\uC774\uBBF8 \uC874\uC7AC\uD558\uB294 \uD30C\uC77C\uC785\uB2C8\uB2E4. \uB36E\uC5B4\uC4F8\uAE4C\uC694?\n" + selected,
                    "\uB36E\uC5B4\uC4F0\uAE30 \uD655\uC778", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return false;
            }
        }
        return writeFile(selected);
    }

    private boolean writeFile(Path path) {
        try {
            String text = editor.getText();
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            Files.write(path, text.getBytes(StandardCharsets.UTF_8));
            currentFile = path;
            markSaved(text);
            status.setText("\uC800\uC7A5\uB428: " + path.getFileName());
            return true;
        } catch (IOException exception) {
            showFileError("\uD30C\uC77C\uC744 \uC800\uC7A5\uD560 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.", exception);
            return false;
        }
    }

    private void markSaved(String text) {
        lastSavedText = text;
        modified = false;
        updateTitle();
    }

    private void showFileError(String message, IOException exception) {
        JOptionPane.showMessageDialog(this, message + "\n" + exception.getMessage(),
                "\uD30C\uC77C \uC624\uB958", JOptionPane.ERROR_MESSAGE);
        status.setText(message);
    }

    private void closeWindow() {
        if (confirmSaveChanges()) {
            dispose();
        }
    }

    @Override public void dispose() {
        modelPreviewTimer.stop();
        syntaxTimer.stop();
        for (ModelPanel pane : modelPanels.values()) pane.stop();
        super.dispose();
    }

    /** User-friendly fields in place of editing long domainfunction source. */
    private void editLibrary() {
        new UserFunctionDialog(this,darkMode,() -> {
            showDomain((String)domainSelector.getSelectedItem());
            status.setText("\uC0AC\uC6A9\uC790 \uD568\uC218\uB97C \uC800\uC7A5\uD588\uC2B5\uB2C8\uB2E4.");
        }).setVisible(true);
    }

    private void insertModelDemo() {
        if (!confirmSaveChanges()) return;
        currentFile=null;
        editor.setText("// NavalIDE v7 | \uBAA8\uB378\uB9C1 \uC608\uC81C: model(\uACC4\uC0B0\uB300\uC0C1)\nship A {\n    LWL = 60 m\n    B = 10 m\n    T = 3 m\n    Cb = 0.7\n    rho = 1025 kg/m3\n    V = 10 m/s\n    RT = 50000 N\n}\nprint(A.volume())\nprint(A.froude())\nmodel(A)\n\nbeam B1 {\n    L = 5 m\n    P = 10000 N\n    loadPos = 2.5 m\n    supportA = 0 m\n    supportB = 5 m\n    E = 200000000000 Pa\n    I = 0.00001 m4\n    c = 0.1 m\n    M = 12500 N*m\n}\nprint(B1.bendingStress())\nprint(B1.pointLoadMoment())\nprint(B1.pointLoadDeflection())\nmodel(B1)\n\nwave W1 {\n    H = 2 m\n    lambda = 20 m\n    Tw = 5 s\n}\nprint(W1.waveSpeed())\nmodel(W1)\n");
        lastSavedText=""; modified=true; updateTitle();
        execute();
    }

    /** Synchronizes Beam mouse edits with the corresponding DSL object block. */
    private void updateBeamCode(String objectName, String variable, double value) {
        String source=editor.getText();
        Pattern begin=Pattern.compile("(?m)^\\s*beam\\s+"+Pattern.quote(objectName)+"\\s*\\{[^\\n]*\\n");
        Matcher open=begin.matcher(source);
        if(!open.find()) {status.setText("beam " + objectName + " \uC815\uC758\uB97C \uCC3E\uC9C0 \uBABB\uD588\uC2B5\uB2C8\uB2E4.");return;}
        Pattern end=Pattern.compile("(?m)^\\s*\\}\\s*$");
        Matcher close=end.matcher(source);
        if(!close.find(open.end())) {status.setText("\uB2EB\uB294 \uC911\uAD04\uD638\uB97C \uCC3E\uC9C0 \uBABB\uD588\uC2B5\uB2C8\uB2E4.");return;}
        int bodyStart=open.end(),bodyEnd=close.start();
        String body=source.substring(bodyStart,bodyEnd);
        String valueString=String.format(java.util.Locale.US,"%.4f",value);
        Pattern variableLine=Pattern.compile("(?m)^([ \t]*)"+Pattern.quote(variable)+"[ \t]*=.*$");
        Matcher found=variableLine.matcher(body);
        if(found.find()) body=found.replaceFirst(java.util.regex.Matcher.quoteReplacement(found.group(1)
                    +variable+" = "+valueString+" m"));
        else body+= "    "+variable+" = "+valueString+" m\n";
        editor.replaceRange(body,bodyStart,bodyEnd);
        execute();
        for(int i=1;i<resultTabs.getTabCount();i++) {
            if(resultTabs.getTitleAt(i).equals("\uBAA8\uB378: "+objectName)) {resultTabs.setSelectedIndex(i);break;}
        }
    }

    /** Refreshes model previews after 850 ms of editing inactivity. */
    private void updateModelPreview() {
        if(modelPanels.isEmpty())return;
        try {
            Interpreter.ExecutionReport report=new Interpreter().executeDetailed(editor.getText(),UserFunctionLibrary.read());
            for(Interpreter.ModelData data:report.models()) {
                ModelPanel panel=modelPanels.get(data.name());
                if(panel!=null)panel.updateModel(data);
            }
        } catch (RuntimeException | IOException ignored) {
            // Retain the last valid preview while the source is incomplete.
        }
    }

    private void clearCharts() {
        for (ModelPanel pane : modelPanels.values()) pane.stop();
        modelPanels.clear();
        while (resultTabs.getTabCount() > 1) resultTabs.removeTabAt(1);
        resultTabs.setSelectedIndex(0);
    }

    private void execute() {
        clearProblemHighlight();
        clearCharts();
        try {
            Interpreter.ExecutionReport report = interpreter.executeDetailed(editor.getText(), UserFunctionLibrary.read());
            StringBuilder text = new StringBuilder();
            for (Interpreter.Warning warning : report.warnings()) {
                text.append("[\uBCC0\uC218\uBA85 \uD655\uC778] ").append(warning.line()).append("\uBC88\uC9F8 \uC904: ")
                    .append(warning.message()).append('\n');
            }
            if (!report.warnings().isEmpty()) text.append('\n');
            text.append(report.output());
            output.setText(text.toString());
            for (Interpreter.ChartData chart : report.charts()) {
                PlotPanel panel = new PlotPanel(chart);
                panel.setDark(darkMode);
                resultTabs.addTab(chart.title(), panel);
            }
            for (Interpreter.ModelData data : report.models()) {
                ModelPanel panel = new ModelPanel(data, (variable,value)->updateBeamCode(data.name(),variable,value));
                panel.setDark(darkMode);
                modelPanels.put(data.name(),panel);
                resultTabs.addTab("\uBAA8\uB378: " + data.name(), panel);
            }
            if (!report.charts().isEmpty() || !report.models().isEmpty()) resultTabs.setSelectedIndex(1);
            if (!report.warnings().isEmpty()) {
                status.setText("\uC2E4\uD589 \uC644\uB8CC (\uBCC0\uC218\uBA85 \uD655\uC778 " + report.warnings().size() + "\uAC74)");
                highlightProblemLine(report.warnings().get(0).line(), false);
            } else {
                status.setText("\uC2E4\uD589 \uC644\uB8CC");
            }
        } catch (DslException exception) {
            output.setText("[DSL \uC624\uB958] " + exception.getMessage());
            status.setText("\uC2E4\uD589 \uC2E4\uD328: " + exception.line() + "\uBC88\uC9F8 \uC904\uC744 \uD655\uC778\uD558\uC138\uC694.");
            highlightProblemLine(exception.line(), true);
        } catch (Exception exception) {
            output.setText("[\uC608\uC0C1\uD558\uC9C0 \uBABB\uD55C \uC624\uB958] " + exception.getMessage());
            status.setText("\uC2E4\uD589 \uC2E4\uD328");
        }
        output.setCaretPosition(0);
    }

}
