package com.taskmanager.ui;

import com.taskmanager.model.Task;
import com.taskmanager.service.TaskManager;
import com.taskmanager.service.XmlStorageService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;
import java.util.logging.Logger;

public class MainFrame extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(MainFrame.class.getName());

    // ── Dark theme colors ──────────────────────────────────────
    static final Color BG_DARK      = new Color(18, 18, 28);
    static final Color BG_PANEL     = new Color(26, 26, 40);
    static final Color BG_CARD      = new Color(34, 34, 52);
    static final Color ACCENT_BLUE  = new Color(64, 156, 255);
    static final Color ACCENT_HOVER = new Color(90, 175, 255);
    static final Color TEXT_PRIMARY = new Color(220, 225, 240);
    static final Color TEXT_MUTED   = new Color(120, 130, 160);
    static final Color BORDER_COLOR = new Color(50, 55, 80);

    private final TaskManager taskManager;
    private final XmlStorageService storageService;
    private final TaskFormPanel formPanel;
    private final TaskTablePanel pendingTablePanel;
    private final TaskTablePanel completedTablePanel;
    private final JLabel statusLabel;

    public MainFrame() {
        this.taskManager       = new TaskManager();
        this.storageService    = new XmlStorageService();
        this.formPanel         = new TaskFormPanel();
        this.pendingTablePanel = new TaskTablePanel();
        this.completedTablePanel = new TaskTablePanel();
        this.statusLabel       = new JLabel("Ready");

        initWindow();
        loadTasksFromFile();
    }

    private void initWindow() {
        setTitle("Smart Task Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        // Set window icon (colored square as fallback)
        setIconImage(createAppIcon());

        add(buildTitleBar(),   BorderLayout.NORTH);
        add(buildMainArea(),   BorderLayout.CENTER);
        add(buildStatusBar(),  BorderLayout.SOUTH);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveTasksToFile();
            }
        });
    }

    // ── Title bar ────────────────────────────────────────────────
    private JPanel buildTitleBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(12, 20, 12, 20)
        ));

        // Left: icon + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        JLabel iconLabel = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT_BLUE);
                g2.fillRoundRect(0, 0, 32, 32, 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String t = "ST";
                g2.drawString(t, (32 - fm.stringWidth(t)) / 2, (32 + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        iconLabel.setPreferredSize(new Dimension(32, 32));

        JLabel titleLabel = new JLabel("Smart Task Manager");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel versionLabel = new JLabel("v1.0");
        versionLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        versionLabel.setForeground(TEXT_MUTED);

        left.add(iconLabel);
        left.add(titleLabel);
        left.add(versionLabel);

        // Right: action buttons
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JButton addBtn      = iconButton("+ Add Task",  ACCENT_BLUE,            new Color(30, 30, 50));
        JButton completeBtn = iconButton("✓ Complete",  new Color(39, 174, 96),  new Color(30, 50, 35));
        JButton deleteBtn   = iconButton("✕ Delete",    new Color(220, 60, 60),  new Color(50, 25, 25));
        JButton saveBtn     = iconButton("↓ Save",      new Color(100, 100, 180),new Color(28, 28, 48));
        JButton loadBtn     = iconButton("↑ Load",      new Color(140, 100, 50), new Color(35, 28, 18));
        JButton statsBtn = iconButton("≡ Stats", new Color(140, 80, 180), new Color(35, 20, 45));
        statsBtn.addActionListener(e -> showStats());
        right.add(statsBtn);

        addBtn.addActionListener(e -> onAddTask());
        completeBtn.addActionListener(e -> onCompleteTask());
        deleteBtn.addActionListener(e -> onDeleteTask());
        saveBtn.addActionListener(e -> { saveTasksToFile();   setStatus("Saved to tasks.xml"); });
        loadBtn.addActionListener(e -> { loadTasksFromFile(); setStatus("Loaded from tasks.xml"); });

        for (JButton b : new JButton[]{addBtn, completeBtn, deleteBtn, saveBtn, loadBtn})
            right.add(b);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ── Main area: form (left) + tabs (right) ────────────────────
    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout(12, 0));
        main.setBackground(BG_DARK);
        main.setBorder(new EmptyBorder(14, 16, 8, 16));

        main.add(formPanel,      BorderLayout.WEST);
        main.add(buildTabArea(), BorderLayout.CENTER);
        return main;
    }

    private JComponent buildTabArea() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(MainFrame.BG_CARD);
        tabs.setForeground(MainFrame.TEXT_PRIMARY);
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabs.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        // Force tab text to be visible
        UIManager.put("TabbedPane.selected",             BG_PANEL);
        UIManager.put("TabbedPane.foreground",           TEXT_PRIMARY);
        UIManager.put("TabbedPane.selectedForeground",   TEXT_PRIMARY);
        UIManager.put("TabbedPane.unselectedForeground", TEXT_MUTED);
        UIManager.put("TabbedPane.background",           BG_CARD);

        tabs.addTab("  Pending Tasks  ",   pendingTablePanel);
        tabs.addTab("  Completed Tasks  ", completedTablePanel);
        return tabs;
    }

    // ── Status bar ───────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(6, 20, 6, 20)
        ));

        statusLabel.setForeground(TEXT_MUTED);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel hint = new JLabel("Click a row to select, then use the buttons above");
        hint.setForeground(new Color(70, 80, 110));
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));

        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(hint,        BorderLayout.EAST);
        return bar;
    }

    // ── Button factory ───────────────────────────────────────────
    private JButton iconButton(String text, Color fg, Color bg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed()  ? fg.darker() :
                        getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(fg.darker());
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                super.paintComponent(g);
            }
        };
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(110, 34));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── App icon (32x32 drawn in code) ───────────────────────────
    private Image createAppIcon() {
        Image img = new java.awt.image.BufferedImage(32, 32,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = (Graphics2D) img.getGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ACCENT_BLUE);
        g2.fillRoundRect(0, 0, 32, 32, 8, 8);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("ST", 6, 22);
        g2.dispose();
        return img;
    }

    // ── Event handlers ───────────────────────────────────────────
    private void onAddTask() {
        Task task = formPanel.buildTask();
        if (task == null) return;
        try {
            taskManager.addTask(task);
            formPanel.clearForm();
            refreshPendingTable();
            setStatus("Added: \"" + task.getTitle() + "\"  [" + task.getPriority() + "]");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onCompleteTask() {
        int row = pendingTablePanel.getSelectedRow();
        if (row < 0) { setStatus("Select a task first, then click Complete."); return; }

        List<Task> pending = taskManager.getPendingTasks();
        if (row >= pending.size()) return;

        Task task = pending.get(row);
        int ok = JOptionPane.showConfirmDialog(this,
                "Mark \"" + task.getTitle() + "\" as complete?",
                "Complete Task", JOptionPane.YES_NO_OPTION);

        if (ok == JOptionPane.YES_OPTION) {
            taskManager.completeTask(task.getId());
            refreshPendingTable();
            refreshCompletedTable();
            setStatus("Completed: \"" + task.getTitle() + "\" — check the Completed Tasks tab");

            // Auto-switch to Completed tab so user can see it immediately
            Container parent = completedTablePanel.getParent();
            if (parent instanceof JTabbedPane) {
                ((JTabbedPane) parent).setSelectedComponent(completedTablePanel);
            }
        }
    }

    private void onDeleteTask() {
        int row = pendingTablePanel.getSelectedRow();
        if (row < 0) { setStatus("Select a task first, then click Delete."); return; }
        Task task = taskManager.getPendingTasks().get(row);
        int ok = JOptionPane.showConfirmDialog(this,
                "Permanently delete \"" + task.getTitle() + "\"?",
                "Delete Task", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            taskManager.deleteTask(task.getId());
            refreshPendingTable();
            setStatus("Deleted: \"" + task.getTitle() + "\"");
        }
    }

    private void refreshPendingTable()   { pendingTablePanel.refreshTasks(taskManager.getPendingTasks()); }
    private void refreshCompletedTable() { completedTablePanel.refreshTasks(taskManager.getCompletedTasks()); }
    private void setStatus(String msg)   { statusLabel.setText(msg); LOGGER.info("Status: " + msg); }
    private void saveTasksToFile() {
        // Now saves BOTH pending and completed
        storageService.saveTasks(
                taskManager.getPendingTasks(),
                taskManager.getCompletedTasks()
        );
    }
    // ── Stats dashboard popup ────────────────────────────────────
    private void showStats() {
        List<Task> pending   = taskManager.getPendingTasks();
        List<Task> completed = taskManager.getCompletedTasks();
        int total    = pending.size() + completed.size();
        int high     = (int) pending.stream().filter(t -> t.getPriority().name().equals("HIGH")).count();
        int medium   = (int) pending.stream().filter(t -> t.getPriority().name().equals("MEDIUM")).count();
        int low      = (int) pending.stream().filter(t -> t.getPriority().name().equals("LOW")).count();
        int overdue  = (int) pending.stream()
                .filter(t -> t instanceof com.taskmanager.model.DeadlineTask)
                .filter(t -> ((com.taskmanager.model.DeadlineTask) t).getDeadline() != null
                        && ((com.taskmanager.model.DeadlineTask) t).getDeadline()
                        .isBefore(java.time.LocalDate.now()))
                .count();

        JDialog dialog = new JDialog(this, "Task Statistics", true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_DARK);
        dialog.setLayout(new BorderLayout());

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG_DARK);
        content.setBorder(new javax.swing.border.EmptyBorder(20, 24, 20, 24));

        // Title
        JLabel title = new JLabel("Task Statistics");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(20));

        // Stat cards row
        JPanel cards = new JPanel(new GridLayout(1, 3, 10, 0));
        cards.setOpaque(false);
        cards.add(statCard("Total",     String.valueOf(total),            new Color(64, 156, 255)));
        cards.add(statCard("Pending",   String.valueOf(pending.size()),   new Color(200, 150, 30)));
        cards.add(statCard("Completed", String.valueOf(completed.size()), new Color(39, 174, 96)));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        content.add(cards);
        content.add(Box.createVerticalStrut(20));

        // Priority breakdown
        JLabel breakTitle = new JLabel("Pending by priority");
        breakTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        breakTitle.setForeground(TEXT_MUTED);
        content.add(breakTitle);
        content.add(Box.createVerticalStrut(10));
        content.add(progressRow("HIGH",   high,   pending.size(), new Color(220, 60, 60)));
        content.add(Box.createVerticalStrut(6));
        content.add(progressRow("MEDIUM", medium, pending.size(), new Color(200, 150, 30)));
        content.add(Box.createVerticalStrut(6));
        content.add(progressRow("LOW",    low,    pending.size(), new Color(39, 174, 96)));

        if (overdue > 0) {
            content.add(Box.createVerticalStrut(16));
            JLabel overdueLabel = new JLabel("  " + overdue + " overdue task" + (overdue > 1 ? "s" : "") + "!");
            overdueLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
            overdueLabel.setForeground(new Color(220, 60, 60));
            overdueLabel.setOpaque(true);
            overdueLabel.setBackground(new Color(60, 20, 20));
            overdueLabel.setBorder(new javax.swing.border.EmptyBorder(8, 10, 8, 10));
            content.add(overdueLabel);
        }

        dialog.add(content, BorderLayout.CENTER);

        JButton closeBtn = iconButton("Close", TEXT_MUTED, BG_PANEL);
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(BG_DARK);
        bottom.add(closeBtn);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JPanel statCard(String label, String value, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new javax.swing.border.EmptyBorder(12, 8, 12, 8)
        ));
        JLabel val = new JLabel(value);
        val.setFont(new Font("SansSerif", Font.BOLD, 28));
        val.setForeground(color);
        val.setAlignmentX(CENTER_ALIGNMENT);
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(CENTER_ALIGNMENT);
        card.add(val);
        card.add(lbl);
        return card;
    }

    private JPanel progressRow(String label, int count, int total, Color color) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXT_MUTED);
        lbl.setPreferredSize(new Dimension(60, 20));

        // Progress bar
        int pct = total == 0 ? 0 : (int)((count / (double) total) * 100);
        JPanel bar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 4, getWidth(), 12, 6, 6);
                if (pct > 0) {
                    g2.setColor(color);
                    g2.fillRoundRect(0, 4, (int)(getWidth() * pct / 100.0), 12, 6, 6);
                }
            }
        };
        bar.setOpaque(false);

        JLabel countLbl = new JLabel(count + " (" + pct + "%)");
        countLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        countLbl.setForeground(color);
        countLbl.setPreferredSize(new Dimension(70, 20));

        row.add(lbl,      BorderLayout.WEST);
        row.add(bar,      BorderLayout.CENTER);
        row.add(countLbl, BorderLayout.EAST);
        return row;
    }
    private void loadTasksFromFile() {
        taskManager.clearAll();

        // Load pending tasks
        storageService.loadPendingTasks().forEach(taskManager::addTask);

        // Load completed tasks directly into the completed list
        List<Task> completed = storageService.loadCompletedTasks();
        completed.forEach(taskManager::addCompletedTask);

        refreshPendingTable();
        refreshCompletedTable();
        setStatus("Loaded " + taskManager.getPendingTasks().size()
                + " pending, " + completed.size() + " completed tasks.");
    }
}