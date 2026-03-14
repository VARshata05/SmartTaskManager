package com.taskmanager.ui;

import com.taskmanager.model.DeadlineTask;
import com.taskmanager.model.Priority;
import com.taskmanager.model.Task;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class TaskTablePanel extends JPanel {

    private static final String[] COLUMNS = {"#", "Title", "Priority", "Due In", "Type / Deadline", "Created"};

    private final JTable table;
    private final DefaultTableModel tableModel;

    // Search filter
    private String searchQuery = "";

    // Full unfiltered list (so search can reset)
    private List<Task> allTasks = new java.util.ArrayList<>();

    public TaskTablePanel() {
        setLayout(new BorderLayout());
        setBackground(MainFrame.BG_CARD);

        tableModel = new DefaultTableModel(new Object[0][0], COLUMNS) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setBackground(MainFrame.BG_CARD);
        table.setForeground(MainFrame.TEXT_PRIMARY);
        table.setSelectionBackground(new Color(40, 80, 140));
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(160);
        table.getColumnModel().getColumn(5).setPreferredWidth(140);

        // Dark styled header
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(22, 22, 36));
        header.setForeground(MainFrame.TEXT_MUTED);
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER_COLOR));
        header.setPreferredSize(new Dimension(0, 36));

        table.setDefaultRenderer(Object.class, new DarkPriorityRenderer());

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(MainFrame.BG_CARD);
        scroll.getViewport().setBackground(MainFrame.BG_CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        add(buildSearchBar(), BorderLayout.NORTH);
        add(scroll,           BorderLayout.CENTER);
    }

    // ── Search bar ───────────────────────────────────────────────
    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(MainFrame.BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER_COLOR),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JLabel icon = new JLabel("Search:");
        icon.setForeground(MainFrame.TEXT_MUTED);
        icon.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JTextField searchField = new JTextField();
        searchField.setBackground(MainFrame.BG_DARK);
        searchField.setForeground(MainFrame.TEXT_PRIMARY);
        searchField.setCaretColor(MainFrame.ACCENT_BLUE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
                new EmptyBorder(4, 8, 4, 8)
        ));
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JLabel countLabel = new JLabel("0 tasks");
        countLabel.setForeground(MainFrame.TEXT_MUTED);
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        countLabel.setPreferredSize(new Dimension(60, 20));

        // Live search on every keystroke
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(searchField.getText(), countLabel); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(searchField.getText(), countLabel); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(searchField.getText(), countLabel); }
        });

        bar.add(icon,        BorderLayout.WEST);
        bar.add(searchField, BorderLayout.CENTER);
        bar.add(countLabel,  BorderLayout.EAST);
        return bar;
    }

    // ── Filter logic ─────────────────────────────────────────────
    private void applyFilter(String query, JLabel countLabel) {
        searchQuery = query.toLowerCase().trim();
        tableModel.setRowCount(0);

        List<Task> filtered = allTasks.stream()
                .filter(t -> searchQuery.isEmpty()
                        || t.getTitle().toLowerCase().contains(searchQuery)
                        || t.getDescription().toLowerCase().contains(searchQuery)
                        || t.getPriority().name().toLowerCase().contains(searchQuery))
                .collect(java.util.stream.Collectors.toList());

        for (int i = 0; i < filtered.size(); i++) {
            addRow(i + 1, filtered.get(i));
        }

        countLabel.setText(filtered.size() + " task" + (filtered.size() == 1 ? "" : "s"));
    }

    // ── Refresh (called from MainFrame) ──────────────────────────
    public void refreshTasks(List<Task> tasks) {
        allTasks = new java.util.ArrayList<>(tasks);
        tableModel.setRowCount(0);

        for (int i = 0; i < tasks.size(); i++) {
            addRow(i + 1, tasks.get(i));
        }
    }

    private void addRow(int rowNum, Task t) {
        String typeLabel = (t instanceof DeadlineTask)
                ? ((DeadlineTask) t).getTypeLabel() : "General";

        // ── Due-in countdown ──────────────────────────
        String dueIn = "—";
        if (t instanceof DeadlineTask) {
            LocalDate deadline = ((DeadlineTask) t).getDeadline();
            if (deadline != null) {
                long days = ChronoUnit.DAYS.between(LocalDate.now(), deadline);
                if (days < 0)       dueIn = "Overdue";
                else if (days == 0) dueIn = "Today!";
                else if (days == 1) dueIn = "1 day";
                else                dueIn = days + " days";
            }
        }

        tableModel.addRow(new Object[]{
                rowNum,
                t.getTitle(),
                t.getPriority(),
                dueIn,
                typeLabel,
                t.getCreatedAtFormatted()
        });
    }

    public int getSelectedRow() { return table.getSelectedRow(); }

    // ── Dark theme renderer with countdown colors ────────────────
    private static class DarkPriorityRenderer extends DefaultTableCellRenderer {

        private static final Color HIGH_ROW   = new Color(60, 28, 28);
        private static final Color MEDIUM_ROW = new Color(42, 42, 22);
        private static final Color LOW_ROW    = new Color(22, 48, 36);
        private static final Color ALT_ROW    = new Color(30, 30, 46);

        private static final Color HIGH_BADGE   = new Color(220, 60,  60);
        private static final Color MEDIUM_BADGE = new Color(200, 150, 30);
        private static final Color LOW_BADGE    = new Color(39,  174, 96);

        private static final Color OVERDUE_COLOR = new Color(220, 60, 60);
        private static final Color TODAY_COLOR   = new Color(220, 150, 30);
        private static final Color SOON_COLOR    = new Color(64,  156, 255);
        private static final Color OK_COLOR      = new Color(39,  174, 96);

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value,
                boolean isSelected, boolean hasFocus,
                int row, int col) {

            super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);

            setFont(new Font("SansSerif", Font.PLAIN, 13));
            setBorder(new EmptyBorder(0, 10, 0, 10));

            Object priorityObj = table.getModel().getValueAt(row, 2);
            Priority p = (priorityObj instanceof Priority) ? (Priority) priorityObj : null;

            if (isSelected) {
                setBackground(new Color(40, 80, 140));
                setForeground(Color.WHITE);
            } else {
                setForeground(MainFrame.TEXT_PRIMARY);
                if (p == null) {
                    setBackground(row % 2 == 0 ? MainFrame.BG_CARD : ALT_ROW);
                } else {
                    switch (p) {
                        case HIGH   -> setBackground(HIGH_ROW);
                        case MEDIUM -> setBackground(MEDIUM_ROW);
                        case LOW    -> setBackground(LOW_ROW);
                    }
                }
            }

            // Priority column — colored text
            if (col == 2 && p != null && !isSelected) {
                switch (p) {
                    case HIGH   -> { setForeground(HIGH_BADGE);   setFont(new Font("SansSerif", Font.BOLD, 12)); }
                    case MEDIUM -> { setForeground(MEDIUM_BADGE); setFont(new Font("SansSerif", Font.BOLD, 12)); }
                    case LOW    -> { setForeground(LOW_BADGE);    setFont(new Font("SansSerif", Font.BOLD, 12)); }
                }
            }

            // Due-in column — colored countdown
            if (col == 3 && !isSelected) {
                String val = value != null ? value.toString() : "";
                if      (val.equals("Overdue"))  { setForeground(OVERDUE_COLOR); setFont(new Font("SansSerif", Font.BOLD, 12)); }
                else if (val.equals("Today!"))   { setForeground(TODAY_COLOR);   setFont(new Font("SansSerif", Font.BOLD, 12)); }
                else if (val.equals("1 day"))    { setForeground(SOON_COLOR);    setFont(new Font("SansSerif", Font.BOLD, 12)); }
                else if (!val.equals("—")) {
                    try {
                        int days = Integer.parseInt(val.replace(" days", "").trim());
                        setForeground(days <= 7 ? SOON_COLOR : OK_COLOR);
                    } catch (NumberFormatException ignored) {}
                }
            }

            return this;
        }
    }
}