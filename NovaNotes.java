/ File: NovaNotes.java
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

class Note {
    String title;
    String content;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    boolean isLocked;
    String password;

    public Note(String title, String content) {
        this.title = title;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        this.isLocked = false;
        this.password = "";
    }

    public String preview() {
        String s = content == null ? "" : content.trim();
        if (s.isEmpty()) return "";
        String[] lines = s.split("\\r?\\n");
        return lines[0].length() > 60 ? lines[0].substring(0, 60) + "…" : lines[0];
    }

    @Override
    public String toString() {
        return (isLocked ? "🔒 " : "") + title;
    }
}

public class NovaNotes extends JFrame {
    // Data
    private final ArrayList<Note> notes = new ArrayList<>();

    // UI
    private DefaultListModel<Note> listModel;
    private JList<Note> noteList;
    private JTextField searchField;
    private JTextField dateField;
    private JButton themeButton;

    private JTextField titleField;
    private JTextArea contentArea;
    private JLabel timestampLabel;

    private JButton addButton;
    private JButton saveButton;
    private JButton deleteButton;
    private JButton lockButton;
    private JButton homeButton;

    // Theme colors
    private boolean dark = false;
    private final Color BG_LIGHT = new Color(0xF5F6F8);
    private final Color PANEL_LIGHT = Color.WHITE;
    private final Color TEXT_LIGHT = new Color(0x222222);
    private final Color ACCENT_LIGHT = new Color(0x5B8CFF);

    private final Color BG_DARK = new Color(0x15161A);
    private final Color PANEL_DARK = new Color(0x232428);
    private final Color TEXT_DARK = new Color(0xE6E6EA);
    private final Color ACCENT_DARK = new Color(0x60CFFF);

    // Date format for display & search
    private final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    public NovaNotes() {
        super("Digital Diary");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top bar: title + search + date + home + theme
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        topBar.setOpaque(false);

        JLabel logo = new JLabel("Digital Diary");
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 18f));
        topBar.add(logo);

        topBar.add(Box.createHorizontalStrut(8));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(260, 32));
        searchField.setToolTipText("Search title/content (supports partial date parts)");
        topBar.add(searchField);

        JButton searchButton = new JButton("Search");
        topBar.add(searchButton);

        topBar.add(new JLabel("Date:"));
        dateField = new JTextField();
        dateField.setPreferredSize(new Dimension(110, 28));
        dateField.setToolTipText("Type day (18), month (10), year (2025) or dd-MM-yyyy parts");
        topBar.add(dateField);

        homeButton = new JButton("Home");
        topBar.add(homeButton);

        themeButton = new JButton("Toggle Theme");
        topBar.add(themeButton);

        add(topBar, BorderLayout.NORTH);

        // Left panel: notes list
        listModel = new DefaultListModel<>();
        noteList = new JList<>(listModel);
        noteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        noteList.setFixedCellHeight(56);
        noteList.setCellRenderer(new NoteCellRenderer());
        JScrollPane leftScroll = new JScrollPane(noteList);
        leftScroll.setBorder(BorderFactory.createTitledBorder("Notes"));

        // Right panel: editor
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        titleField = new JTextField("Title");
        titleField.setFont(titleField.getFont().deriveFont(Font.BOLD, 26f));
        titleField.setPreferredSize(new Dimension(400, 56));
        titleField.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        contentArea = new JTextArea("Content");
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(contentArea.getFont().deriveFont(15f));
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true));
        contentScroll.setPreferredSize(new Dimension(400, 360));

        JPanel editorTop = new JPanel(new BorderLayout(8, 8));
        editorTop.add(titleField, BorderLayout.CENTER);

        timestampLabel = new JLabel(" ");
        timestampLabel.setFont(timestampLabel.getFont().deriveFont(12f));
        editorTop.add(timestampLabel, BorderLayout.SOUTH);

        // Buttons row
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        addButton = new JButton("New");
        saveButton = new JButton("Save");
        deleteButton = new JButton("Delete");
        lockButton = new JButton("Lock");

        buttonRow.add(addButton);
        buttonRow.add(saveButton);
        buttonRow.add(deleteButton);
        buttonRow.add(lockButton);

        rightPanel.add(editorTop, BorderLayout.NORTH);
        rightPanel.add(contentScroll, BorderLayout.CENTER);
        rightPanel.add(buttonRow, BorderLayout.SOUTH);

        // Put left and right in split pane
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftScroll, rightPanel);
        split.setDividerLocation(300);
        split.setResizeWeight(0.3);
        add(split, BorderLayout.CENTER);

        // Bottom status
        JLabel status = new JLabel("Ready");
        status.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        add(status, BorderLayout.SOUTH);

        // Wire actions
        addButton.addActionListener(e -> createNewNote());
        saveButton.addActionListener(e -> saveCurrentNote(status));
        deleteButton.addActionListener(e -> deleteCurrentNote(status));
        lockButton.addActionListener(e -> toggleLockCurrentNote());
        homeButton.addActionListener(e -> resetToHome());
        themeButton.addActionListener(e -> toggleTheme());

        // Search actions
        searchButton.addActionListener(e -> applyFilters());
        searchField.getDocument().addDocumentListener(new SimpleDocumentListener(this::applyFilters));
        dateField.getDocument().addDocumentListener(new SimpleDocumentListener(this::applyFilters));

        // List selection
        noteList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Note sel = noteList.getSelectedValue();
                if (sel != null) {
                    if (sel.isLocked) {
                        String entered = JOptionPane.showInputDialog(this, "Enter password for \"" + sel.title + "\":");
                        if (entered == null) {
                            noteList.clearSelection();
                            return;
                        }
                        if (!entered.equals(sel.password)) {
                            JOptionPane.showMessageDialog(this, "Incorrect password!", "Access Denied", JOptionPane.ERROR_MESSAGE);
                            noteList.clearSelection();
                            return;
                        }
                    }
                    displayNote(sel);
                }
            }
        });

        // Initial demo notes (optional)
        addDemoNotes();

        // Apply initial theme
        applyTheme();
    }

    private void addDemoNotes() {
        Note n1 = new Note("Welcome to your Digital Diary", "This is a new entry. Use the large title field and the big editor to write.\nTry the theme toggle to change your theme!");
        notes.add(n1);
        Note n2 = new Note("Locked example", "This note is locked. Select it and enter the password.");
        n2.isLocked = true;
        n2.password = "1234";
        notes.add(n2);
        refreshListModel();
    }

    private void createNewNote() {
        Note n = new Note("Untitled", "");
        notes.add(0, n); // newest first
        refreshListModel();
        noteList.setSelectedIndex(0);
        titleField.requestFocus();
    }

    private void saveCurrentNote(JLabel status) {
        Note sel = noteList.getSelectedValue();
        if (sel == null) {
            status.setText("No note selected to save.");
            return;
        }
        sel.title = titleField.getText().trim().isEmpty() ? "Untitled" : titleField.getText().trim();
        sel.content = contentArea.getText();
        sel.updatedAt = LocalDateTime.now();
        refreshListModel();
        status.setText("Saved at " + sel.updatedAt.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private void deleteCurrentNote(JLabel status) {
        Note sel = noteList.getSelectedValue();
        if (sel == null) {
            status.setText("No note selected to delete.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Delete \"" + sel.title + "\"?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            notes.remove(sel);
            refreshListModel();
            clearEditor();
            status.setText("Deleted");
        }
    }

    private void toggleLockCurrentNote() {
        Note sel = noteList.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Select a note first.");
            return;
        }
        if (!sel.isLocked) {
            String pass = JOptionPane.showInputDialog(this, "Enter password to lock this entry:");
            if (pass != null && !pass.trim().isEmpty()) {
                sel.isLocked = true;
                sel.password = pass.trim();
                refreshListModel();
                JOptionPane.showMessageDialog(this, "Note locked.");
            }
        } else {
            String cur = JOptionPane.showInputDialog(this, "Enter current password to unlock:");
            if (cur == null) return;
            if (cur.equals(sel.password)) {
                sel.isLocked = false;
                sel.password = "";
                refreshListModel();
                JOptionPane.showMessageDialog(this, "Note unlocked.");
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetToHome() {
        searchField.setText("");
        dateField.setText("");
        refreshListModel();
        clearEditor();
    }

    private void displayNote(Note n) {
        titleField.setText(n.title);
        contentArea.setText(n.content);
        timestampLabel.setText("Created: " + n.createdAt.format(DATETIME_FMT) + (n.updatedAt.isAfter(n.createdAt) ? "  •  Updated: " + n.updatedAt.format(DATETIME_FMT) : ""));
    }

    private void clearEditor() {
        titleField.setText("Title");
        contentArea.setText("Content");
        timestampLabel.setText(" ");
    }

    private void refreshListModel() {
        listModel.clear();
        for (Note n : notes) listModel.addElement(n);
    }

    private void applyFilters() {
        String term = searchField.getText().trim().toLowerCase();
        String dateTerm = dateField.getText().trim();
        listModel.clear();
        DateTimeFormatter fmt = DATE_FMT;
        for (Note n : notes) {
            boolean matchesText = term.isEmpty() || n.title.toLowerCase().contains(term) || (n.content != null && n.content.toLowerCase().contains(term));
            String noteDate = n.createdAt.format(fmt); // dd-MM-yyyy
            boolean matchesDate = dateTerm.isEmpty() || noteDate.contains(dateTerm);
            if (matchesText && matchesDate) listModel.addElement(n);
        }
        if (listModel.isEmpty()) {
            listModel.addElement(new Note("No matches", ""));
        } else {
            noteList.setSelectedIndex(0);
        }
    }

    private void changeTheme() {
        dark = !dark;
        applyTheme();
    }

    private void applyTheme() {
        Color bg = dark ? BG_DARK : BG_LIGHT;
        Color panel = dark ? PANEL_DARK : PANEL_LIGHT;
        Color txt = dark ? TEXT_DARK : TEXT_LIGHT;
        Color accent = dark ? ACCENT_DARK : ACCENT_LIGHT;

        getContentPane().setBackground(bg);

        // Top-level components
        searchField.setBackground(panel);
        searchField.setForeground(txt);
        dateField.setBackground(panel);
        dateField.setForeground(txt);

        titleField.setBackground(panel);
        titleField.setForeground(txt);

        contentArea.setBackground(panel);
        contentArea.setForeground(txt);

        noteList.setBackground(panel);
        noteList.setForeground(txt);

        // Buttons style
        for (AbstractButton b : new AbstractButton[]{addButton, saveButton, deleteButton, lockButton, themeButton, homeButton}) {
            if (b == null) continue; // in case called early
            b.setBackground(accent);
            b.setForeground(dark ? Color.BLACK : Color.WHITE);
            b.setBorder(BorderFactory.createLineBorder(accent.darker(), 1, true));
        }

        // Panels & scroll viewports
        SwingUtilities.invokeLater(() -> {
            // update scroll viewports
            for (Component comp : getContentPane().getComponents()) {
                comp.setBackground(bg);
            }
            repaint();
        });
    }

    // Custom cell renderer for a nicer look
    private class NoteCellRenderer extends JPanel implements ListCellRenderer<Note> {
        private final JLabel titleLabel = new JLabel();
        private final JLabel previewLabel = new JLabel();
        private final JLabel dateLabel = new JLabel();

        public NoteCellRenderer() {
            setLayout(new BorderLayout(6, 4));
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
            top.add(titleLabel, BorderLayout.WEST);
            top.add(dateLabel, BorderLayout.EAST);
            previewLabel.setFont(previewLabel.getFont().deriveFont(12f));
            previewLabel.setForeground(Color.GRAY);
            add(top, BorderLayout.NORTH);
            add(previewLabel, BorderLayout.CENTER);
            setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Note> list, Note value, int index, boolean isSelected, boolean cellHasFocus) {
            if (value == null) {
                titleLabel.setText("");
                previewLabel.setText("");
                dateLabel.setText("");
                return this;
            }
            titleLabel.setText(value.toString());
            previewLabel.setText(value.preview());
            dateLabel.setText(value.createdAt.format(DATE_FMT));
            Color bg = dark ? PANEL_DARK : PANEL_LIGHT;
            Color selBg = dark ? new Color(0x2A2C31) : new Color(0xEEF6FF);
            Color fg = dark ? TEXT_DARK : TEXT_LIGHT;

            setBackground(isSelected ? selBg : bg);
            titleLabel.setForeground(fg);
            previewLabel.setForeground(isSelected ? fg : Color.GRAY);
            dateLabel.setForeground(isSelected ? fg : Color.GRAY);

            return this;
        }
    }

    // Simple DocumentListener helper
    private static class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        private final Runnable onChange;
        public SimpleDocumentListener(Runnable r) { this.onChange = r; }
        public void insertUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
        public void removeUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
        public void changedUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            NovaNotes app = new NovaNotes();
            app.setVisible(true);
        });
    }
}