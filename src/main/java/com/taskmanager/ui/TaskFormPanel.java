package com.taskmanager.ui;

import com.taskmanager.model.DeadlineTask;
import com.taskmanager.model.Priority;
import com.taskmanager.model.Task;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class TaskFormPanel extends JPanel {

    private final JTextField  titleField;
    private final JTextArea   descriptionArea;
    private final JComboBox<Priority> priorityCombo;
    private final JCheckBox   deadlineCheckBox;
    private final JTextField  deadlineField;

    public TaskFormPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(260, 0));
        setBackground(MainFrame.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
                new EmptyBorder(16, 16, 16, 16)
        ));

        // ── Header ──────────────────────────────────────
        JLabel header = new JLabel("New Task");
        header.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.setForeground(MainFrame.TEXT_PRIMARY);
        header.setBorder(new EmptyBorder(0, 0, 14, 0));

        // ── Fields panel ────────────────────────────────
        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);

        titleField = darkField();
        descriptionArea = new JTextArea(4, 1);
        styleTextArea(descriptionArea);
        priorityCombo = new JComboBox<>(Priority.values());
        styleCombo(priorityCombo);
        priorityCombo.setSelectedItem(Priority.MEDIUM);
        deadlineCheckBox = new JCheckBox("Add deadline?");
        styleCheckBox(deadlineCheckBox);
        deadlineField = darkField();
        deadlineField.setText("YYYY-MM-DD");
        deadlineField.setForeground(MainFrame.TEXT_MUTED);
        deadlineField.setEnabled(false);

        fields.add(fieldLabel("Title *"));
        fields.add(titleField);
        fields.add(Box.createVerticalStrut(10));
        fields.add(fieldLabel("Description"));
        fields.add(new JScrollPane(descriptionArea) {{
            setPreferredSize(new Dimension(Integer.MAX_VALUE, 80));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
            setBorder(BorderFactory.createLineBorder(MainFrame.BORDER_COLOR));
            getViewport().setBackground(MainFrame.BG_DARK);
        }});
        fields.add(Box.createVerticalStrut(10));
        fields.add(fieldLabel("Priority *"));
        fields.add(priorityCombo);
        fields.add(Box.createVerticalStrut(10));
        fields.add(deadlineCheckBox);
        fields.add(Box.createVerticalStrut(4));
        fields.add(deadlineField);

        deadlineCheckBox.addActionListener(e -> {
            boolean on = deadlineCheckBox.isSelected();
            deadlineField.setEnabled(on);
            deadlineField.setText(on ? "" : "YYYY-MM-DD");
            deadlineField.setForeground(on ? MainFrame.TEXT_PRIMARY : MainFrame.TEXT_MUTED);
        });

        add(header, BorderLayout.NORTH);
        add(fields, BorderLayout.CENTER);
    }

    // ── Build task from form ─────────────────────────────────────
    public Task buildTask() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a task title.", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String desc     = descriptionArea.getText().trim();
        Priority priority = (Priority) priorityCombo.getSelectedItem();

        if (deadlineCheckBox.isSelected()) {
            try {
                LocalDate dl = LocalDate.parse(deadlineField.getText().trim());
                return new DeadlineTask(title, desc, priority, dl);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this,
                        "Use format YYYY-MM-DD  e.g. 2025-12-31",
                        "Date Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        return new Task(title, desc, priority);
    }

    public void clearForm() {
        titleField.setText("");
        descriptionArea.setText("");
        priorityCombo.setSelectedItem(Priority.MEDIUM);
        deadlineCheckBox.setSelected(false);
        deadlineField.setText("YYYY-MM-DD");
        deadlineField.setForeground(MainFrame.TEXT_MUTED);
        deadlineField.setEnabled(false);
        titleField.requestFocus();
    }

    // ── Style helpers ────────────────────────────────────────────
    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(MainFrame.TEXT_MUTED);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 0, 3, 0));
        return lbl;
    }

    private JTextField darkField() {
        JTextField f = new JTextField();
        f.setBackground(MainFrame.BG_DARK);
        f.setForeground(MainFrame.TEXT_PRIMARY);
        f.setCaretColor(MainFrame.ACCENT_BLUE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MainFrame.BORDER_COLOR),
                new EmptyBorder(6, 8, 6, 8)
        ));
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        f.setAlignmentX(LEFT_ALIGNMENT);
        return f;
    }

    private void styleTextArea(JTextArea ta) {
        ta.setBackground(MainFrame.BG_DARK);
        ta.setForeground(MainFrame.TEXT_PRIMARY);
        ta.setCaretColor(MainFrame.ACCENT_BLUE);
        ta.setFont(new Font("SansSerif", Font.PLAIN, 13));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(new EmptyBorder(6, 8, 6, 8));
    }

    private void styleCombo(JComboBox<?> cb) {
        cb.setBackground(MainFrame.BG_DARK);
        cb.setForeground(MainFrame.TEXT_PRIMARY);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER_COLOR));
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cb.setAlignmentX(LEFT_ALIGNMENT);

        // Fix dropdown text visibility
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? MainFrame.ACCENT_BLUE : MainFrame.BG_DARK);
                setForeground(MainFrame.TEXT_PRIMARY);
                setBorder(new EmptyBorder(4, 8, 4, 8));
                return this;
            }
        });
    }

    private void styleCheckBox(JCheckBox cb) {
        cb.setOpaque(false);
        cb.setForeground(MainFrame.TEXT_MUTED);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cb.setAlignmentX(LEFT_ALIGNMENT);
    }
}