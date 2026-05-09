/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Project/Maven2/JavaApp/src/main/java/${packagePath}/${mainClassName}.java to edit this template
 */

package com.mycompany.fifopagereplacement;

/**
 *
 * @author Rauf
 */
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * FIFO Page Replacement Algorithm Simulator
 * Provides a visual, step-by-step simulation of the FIFO algorithm.
 */
public class FIFOPageReplacement extends JFrame {

    // ── UI Components ────────────────────────────────────────────────
    private JTextField referenceStringField;
    private JSpinner   frameSizeSpinner;
    private JButton    runButton;
    private JButton    stepButton;
    private JButton    resetButton;
    private JPanel     framesPanel;
    private JPanel     summaryPanel;
    private JLabel     hitLabel, faultLabel, ratioLabel;
    private JTextArea  logArea;
    private JScrollPane logScroll;
    private JTable     resultTable;
    private DefaultTableModel tableModel;
    private JPanel     tablePanel;

    // ── Simulation State ─────────────────────────────────────────────
    private int[]       referenceString;
    private int         frameCount;
    private List<int[]> snapshots   = new ArrayList<>();   // memory state after each page
    private List<Boolean> faults    = new ArrayList<>();
    private List<Integer> replaced  = new ArrayList<>();   // which slot was replaced (-1 = none)
    private int         currentStep = -1;
    private int         totalFaults = 0;
    private int         totalHits   = 0;

    // ── Colour Palette ───────────────────────────────────────────────
    private static final Color BG          = new Color(13,  17,  23);
    private static final Color PANEL_BG    = new Color(22,  27,  34);
    private static final Color BORDER_CLR  = new Color(48,  54,  61);
    private static final Color ACCENT      = new Color(88, 166, 255);
    private static final Color GREEN       = new Color(63, 185, 80);
    private static final Color RED         = new Color(248, 81,  73);
    private static final Color YELLOW      = new Color(210,153,  34);
    private static final Color TEXT_MAIN   = new Color(230, 237, 243);
    private static final Color TEXT_DIM    = new Color(110, 118, 129);
    private static final Color FRAME_EMPTY = new Color(33,  38,  45);

    // ── Fonts ────────────────────────────────────────────────────────
    private static final Font MONO  = new Font("JetBrains Mono", Font.PLAIN, 13);
    private static final Font MONO_B = new Font("JetBrains Mono", Font.BOLD,  13);
    private static final Font TITLE  = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font LABEL  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font LABEL_B = new Font("Segoe UI", Font.BOLD, 13);

    // ─────────────────────────────────────────────────────────────────
    public FIFOPageReplacement() {
        super("FIFO Page Replacement Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 720);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(),      BorderLayout.NORTH);
        add(buildCenter(),      BorderLayout.CENTER);
        add(buildStatusBar(),   BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Header ───────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(PANEL_BG);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        p.setPreferredSize(new Dimension(0, 52));

        JLabel title = new JLabel("  FIFO  Page Replacement Simulator");
        title.setFont(TITLE);
        title.setForeground(ACCENT);

        JLabel sub = new JLabel("Operating Systems · Memory Management  ");
        sub.setFont(LABEL);
        sub.setForeground(TEXT_DIM);

        p.add(title, BorderLayout.WEST);
        p.add(sub,   BorderLayout.EAST);
        return p;
    }

    // ── Status Bar ───────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        p.setBackground(PANEL_BG);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));

        JLabel info = new JLabel("Enter a page reference string (e.g. 7 0 1 2 0 3 0 4 2 3 0 3 2) and choose the number of frames.");
        info.setFont(LABEL);
        info.setForeground(TEXT_DIM);
        p.add(info);
        return p;
    }

    // ── Centre Layout ────────────────────────────────────────────────
    private JSplitPane buildCenter() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildLeftPanel(), buildRightPanel());
        split.setDividerLocation(370);
        split.setDividerSize(4);
        split.setBackground(BG);
        split.setBorder(null);
        return split;
    }

    // ── Left Panel (controls + frames + summary) ─────────────────────
    private JPanel buildLeftPanel() {
        JPanel p = new JPanel();
        p.setBackground(BG);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(16, 16, 16, 8));

        p.add(buildInputCard());
        p.add(Box.createVerticalStrut(12));
        p.add(buildFrameCard());
        p.add(Box.createVerticalStrut(12));
        p.add(buildSummaryCard());
        p.add(Box.createVerticalGlue());
        return p;
    }

    private JPanel buildInputCard() {
        JPanel card = card("Configuration");

        // Reference string
        JLabel refLbl = styledLabel("Reference String");
        referenceStringField = new JTextField("7 0 1 2 0 3 0 4 2 3 0 3 2");
        styleTextField(referenceStringField);

        // Frame count
        JLabel frameLbl = styledLabel("Number of Frames");
        frameSizeSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        styleSpinner(frameSizeSpinner);

        // Buttons
        runButton   = styledButton("▶  Run All",  ACCENT);
        stepButton  = styledButton("⏭  Step",     GREEN);
        resetButton = styledButton("↺  Reset",    new Color(60,60,68));

        runButton.addActionListener(e -> runAll());
        stepButton.addActionListener(e -> stepForward());
        resetButton.addActionListener(e -> reset());

        JPanel btnRow = new JPanel(new GridLayout(1, 3, 8, 0));
        btnRow.setOpaque(false);
        btnRow.add(runButton);
        btnRow.add(stepButton);
        btnRow.add(resetButton);

        card.add(refLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(referenceStringField);
        card.add(Box.createVerticalStrut(10));
        card.add(frameLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(frameSizeSpinner);
        card.add(Box.createVerticalStrut(14));
        card.add(btnRow);
        return card;
    }

    private JPanel buildFrameCard() {
        JPanel card = card("Memory Frames");
        framesPanel = new JPanel();
        framesPanel.setOpaque(false);
        framesPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        card.add(framesPanel);
        refreshFrameDisplay(null, -1);
        return card;
    }

    private JPanel buildSummaryCard() {
        JPanel card = card("Statistics");
        summaryPanel = new JPanel(new GridLayout(1, 3, 8, 0));
        summaryPanel.setOpaque(false);

        hitLabel   = statLabel("Hits",   "–", GREEN);
        faultLabel = statLabel("Faults", "–", RED);
        ratioLabel = statLabel("Hit Rate","–", YELLOW);

        summaryPanel.add(hitLabel.getParent());
        summaryPanel.add(faultLabel.getParent());
        summaryPanel.add(ratioLabel.getParent());
        card.add(summaryPanel);
        return card;
    }

    // ── Right Panel (table + log) ─────────────────────────────────────
    private JPanel buildRightPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(BG);
        p.setBorder(new EmptyBorder(16, 8, 16, 16));

        tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(PANEL_BG);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR),
                new EmptyBorder(8, 8, 8, 8)));

        JLabel tLabel = new JLabel("Step-by-Step Trace");
        tLabel.setFont(LABEL_B);
        tLabel.setForeground(TEXT_DIM);
        tLabel.setBorder(new EmptyBorder(0, 0, 8, 0));
        tablePanel.add(tLabel, BorderLayout.NORTH);

        setupTable();
        tablePanel.add(new JScrollPane(resultTable), BorderLayout.CENTER);

        // Log
        logArea = new JTextArea(6, 40);
        logArea.setEditable(false);
        logArea.setBackground(FRAME_EMPTY);
        logArea.setForeground(TEXT_DIM);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBorder(new EmptyBorder(6, 8, 6, 8));
        logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        logScroll.setPreferredSize(new Dimension(0, 120));

        JPanel logCard = new JPanel(new BorderLayout());
        logCard.setBackground(PANEL_BG);
        logCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR),
                new EmptyBorder(8, 8, 8, 8)));
        JLabel lLabel = new JLabel("Event Log");
        lLabel.setFont(LABEL_B);
        lLabel.setForeground(TEXT_DIM);
        lLabel.setBorder(new EmptyBorder(0, 0, 6, 0));
        logCard.add(lLabel, BorderLayout.NORTH);
        logCard.add(logScroll, BorderLayout.CENTER);

        p.add(tablePanel, BorderLayout.CENTER);
        p.add(logCard,    BorderLayout.SOUTH);
        return p;
    }

    private void setupTable() {
        tableModel = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        resultTable = new JTable(tableModel);
        resultTable.setBackground(PANEL_BG);
        resultTable.setForeground(TEXT_MAIN);
        resultTable.setFont(MONO);
        resultTable.setRowHeight(28);
        resultTable.setShowGrid(false);
        resultTable.setIntercellSpacing(new Dimension(0, 1));
        resultTable.getTableHeader().setBackground(FRAME_EMPTY);
        resultTable.getTableHeader().setForeground(TEXT_DIM);
        resultTable.getTableHeader().setFont(MONO_B);
        resultTable.setDefaultRenderer(Object.class, new FIFOCellRenderer());
        resultTable.setSelectionBackground(new Color(40, 60, 90));
        resultTable.setSelectionForeground(TEXT_MAIN);
    }

    // ── Simulation Logic ──────────────────────────────────────────────
    private boolean parseInput() {
        String raw = referenceStringField.getText().trim();
        if (raw.isEmpty()) { showError("Reference string cannot be empty."); return false; }
        String[] parts = raw.split("[\\s,]+");
        referenceString = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; i++) referenceString[i] = Integer.parseInt(parts[i]);
        } catch (NumberFormatException ex) {
            showError("Reference string must contain integers only."); return false;
        }
        frameCount = (int) frameSizeSpinner.getValue();
        return true;
    }

    private void computeAll() {
        snapshots.clear(); faults.clear(); replaced.clear();
        int[] frames = new int[frameCount];
        Arrays.fill(frames, -1);
        Queue<Integer> queue = new LinkedList<>();   // FIFO queue of page positions

        for (int page : referenceString) {
            boolean hit = false;
            for (int f : frames) if (f == page) { hit = true; break; }

            int repSlot = -1;
            if (!hit) {
                if (queue.size() < frameCount) {
                    // Find next empty slot
                    for (int i = 0; i < frameCount; i++) {
                        if (frames[i] == -1) { frames[i] = page; repSlot = i; break; }
                    }
                    queue.add(repSlot);
                } else {
                    // FIFO: evict oldest
                    repSlot = queue.poll();
                    frames[repSlot] = page;
                    queue.add(repSlot);
                }
            }
            faults.add(!hit);
            replaced.add(repSlot);
            snapshots.add(Arrays.copyOf(frames, frameCount));
        }
    }

    private void buildTable() {
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);

        tableModel.addColumn("Step");
        tableModel.addColumn("Page");
        for (int i = 1; i <= frameCount; i++) tableModel.addColumn("Frame " + i);
        tableModel.addColumn("Result");

        for (int s = 0; s < snapshots.size(); s++) {
            Object[] row = new Object[3 + frameCount];
            row[0] = s + 1;
            row[1] = referenceString[s];
            int[] snap = snapshots.get(s);
            for (int f = 0; f < frameCount; f++)
                row[2 + f] = snap[f] == -1 ? "–" : String.valueOf(snap[f]);
            row[2 + frameCount] = faults.get(s) ? "FAULT" : "HIT";
            tableModel.addRow(row);
        }
        tableModel.fireTableDataChanged();
    }

    private void runAll() {
        if (!parseInput()) return;
        computeAll();
        buildTable();

        totalFaults = 0; totalHits = 0;
        for (boolean f : faults) { if (f) totalFaults++; else totalHits++; }

        // Show final state
        currentStep = referenceString.length - 1;
        refreshFrameDisplay(snapshots.get(currentStep), replaced.get(currentStep));
        updateStats();
        logAll();
        resultTable.setRowSelectionInterval(currentStep, currentStep);
        resultTable.scrollRectToVisible(resultTable.getCellRect(currentStep, 0, true));
    }

    private void stepForward() {
        if (snapshots.isEmpty()) {
            if (!parseInput()) return;
            computeAll();
            buildTable();
            totalFaults = 0; totalHits = 0;
            for (boolean f : faults) { if (f) totalFaults++; else totalHits++; }
            currentStep = -1;
            logArea.setText("");
        }
        if (currentStep < referenceString.length - 1) {
            currentStep++;
            refreshFrameDisplay(snapshots.get(currentStep), replaced.get(currentStep));
            updateStepStats();
            logStep(currentStep);
            resultTable.setRowSelectionInterval(currentStep, currentStep);
            resultTable.scrollRectToVisible(resultTable.getCellRect(currentStep, 0, true));
        } else {
            log("[End] Simulation complete.");
        }
    }

    private void reset() {
        snapshots.clear(); faults.clear(); replaced.clear();
        currentStep = -1; totalFaults = 0; totalHits = 0;
        tableModel.setRowCount(0); tableModel.setColumnCount(0);
        logArea.setText("");
        refreshFrameDisplay(null, -1);
        hitLabel.setText("–"); faultLabel.setText("–"); ratioLabel.setText("–");
    }

    // ── Display Helpers ───────────────────────────────────────────────
    private void refreshFrameDisplay(int[] frames, int highlightSlot) {
        framesPanel.removeAll();
        int count = (int) frameSizeSpinner.getValue();
        for (int i = 0; i < count; i++) {
            String val = (frames == null || frames[i] == -1) ? "–"
                        : String.valueOf(frames[i]);
            boolean isNew = (i == highlightSlot);
            framesPanel.add(buildFrameBox(val, i, isNew));
        }
        framesPanel.revalidate();
        framesPanel.repaint();
    }

    private JPanel buildFrameBox(String val, int idx, boolean highlight) {
        JPanel box = new JPanel();
        box.setPreferredSize(new Dimension(54, 54));
        box.setLayout(new BorderLayout());
        box.setBackground(highlight ? new Color(30, 60, 100) : FRAME_EMPTY);
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(highlight ? ACCENT : BORDER_CLR, highlight ? 2 : 1),
            new EmptyBorder(4, 4, 4, 4)));

        JLabel num = new JLabel("F" + (idx + 1), SwingConstants.CENTER);
        num.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        num.setForeground(TEXT_DIM);

        JLabel val2 = new JLabel(val, SwingConstants.CENTER);
        val2.setFont(new Font("JetBrains Mono", Font.BOLD, 18));
        val2.setForeground(highlight ? ACCENT : TEXT_MAIN);

        box.add(num,  BorderLayout.NORTH);
        box.add(val2, BorderLayout.CENTER);
        return box;
    }

    private void updateStats() {
        hitLabel.setText(String.valueOf(totalHits));
        faultLabel.setText(String.valueOf(totalFaults));
        double rate = totalHits * 100.0 / referenceString.length;
        ratioLabel.setText(String.format("%.1f%%", rate));
    }

    private void updateStepStats() {
        int h = 0, f = 0;
        for (int i = 0; i <= currentStep; i++) { if (faults.get(i)) f++; else h++; }
        hitLabel.setText(String.valueOf(h));
        faultLabel.setText(String.valueOf(f));
        double rate = h * 100.0 / (currentStep + 1);
        ratioLabel.setText(String.format("%.1f%%", rate));
    }

    private void logAll() {
        logArea.setText("");
        for (int i = 0; i < referenceString.length; i++) logStep(i);
    }

    private void logStep(int i) {
        boolean isFault = faults.get(i);
        int page = referenceString[i];
        int rep  = replaced.get(i);
        int[] snap = snapshots.get(i);
        String framesStr = Arrays.toString(snap).replace("-1", "–");
        String event = isFault
            ? (rep >= 0 && snap[rep] != page ? "PAGE FAULT (evict F"+(rep+1)+")" : "PAGE FAULT (load)")
            : "PAGE HIT";
        log(String.format("Step %2d | Page %2d | %s | Frames: %s", i+1, page, event, framesStr));
    }

    private void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    // ── Widget Factories ──────────────────────────────────────────────
    private JPanel card(String title) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(PANEL_BG);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(14, 14, 14, 14)));

        JLabel lbl = new JLabel(title.toUpperCase());
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(TEXT_DIM);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(Box.createVerticalStrut(10));
        return p;
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(LABEL);
        l.setForeground(TEXT_MAIN);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleTextField(JTextField f) {
        f.setBackground(FRAME_EMPTY);
        f.setForeground(TEXT_MAIN);
        f.setCaretColor(ACCENT);
        f.setFont(MONO);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(6, 8, 6, 8)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    }

    private void styleSpinner(JSpinner s) {
        s.setBackground(FRAME_EMPTY);
        s.setForeground(TEXT_MAIN);
        s.setFont(MONO);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        JComponent editor = s.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setBackground(FRAME_EMPTY);
            tf.setForeground(TEXT_MAIN);
            tf.setFont(MONO);
            tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR),
                new EmptyBorder(4, 8, 4, 8)));
        }
    }

    private JButton styledButton(String text, Color accent) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? accent.darker() :
                            getModel().isRollover() ? accent.brighter() : getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(TEXT_MAIN);
        b.setBackground(accent.darker().darker());
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1),
            new EmptyBorder(7, 12, 7, 12)));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JLabel statLabel(String title, String value, Color color) {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(FRAME_EMPTY);
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            new EmptyBorder(10, 12, 10, 12)));

        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        t.setForeground(TEXT_DIM);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 24));
        v.setForeground(color);
        v.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(t);
        box.add(Box.createVerticalStrut(4));
        box.add(v);
        return v;   // return the value label so we can update it
    }

    // ── Custom Table Cell Renderer ────────────────────────────────────
    private class FIFOCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(col == 0 || col == 1 ? MONO_B : MONO);
            setBackground(isSelected ? new Color(40, 60, 90) : (row % 2 == 0 ? PANEL_BG : FRAME_EMPTY));
            setForeground(TEXT_MAIN);
            setBorder(new EmptyBorder(0, 6, 0, 6));

            if (col > 0 && value != null) {
                String v = value.toString();
                if ("FAULT".equals(v)) { setForeground(RED);   setFont(MONO_B); }
                else if ("HIT".equals(v)) { setForeground(GREEN); setFont(MONO_B); }
            }

            // Highlight replaced frame cell
            if (row < replaced.size() && col >= 2 && col < 2 + frameCount) {
                int slot = replaced.get(row);
                if (slot == col - 2 && faults.get(row)) {
                    setBackground(isSelected ? new Color(40,60,90) : new Color(30,50,80));
                    setForeground(ACCENT);
                }
            }
            return this;
        }
    }

    // ── Entry Point ───────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(FIFOPageReplacement::new);
    }
}
