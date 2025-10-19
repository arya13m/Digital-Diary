import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

class Note {
    String title;
    String content;
    LocalDateTime createdAt;
    boolean isLocked;
    String password;
}
    public Note(String title, String content) {
        this.title = title;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.isLocked = false;
        this.password = "";
    }

    @Override
    public String toString() {
        return (isLocked ? "🔒 " : "") + title;
    }
}

public class DigitalENote1 extends JFrame {
    private ArrayList<Note> notes;

    private DefaultListModel<Note> noteListModel;
    private JList<Note> noteList;

    private JPanel rightPanel;
    private JTextField titleField;
    private JTextArea contentArea;
    private JButton addButton;
    private JButton deleteButton;
    private JButton deleteAllButton;
    private JTextPane noteDisplayPane;

    private JTextField searchField;
    private JTextField dateField;

    public DigitalENote1() {
        notes = new ArrayList<>();

        setTitle("DigitalENote");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5,5));

        // --- TOP PANEL ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setBackground(new Color(255, 210, 230));

        searchField = new JTextField();
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        searchField.setPreferredSize(new Dimension(250, 30));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 150, 200), 2, true),
                BorderFactory.createEmptyBorder(3,5,3,5)
        ));

        dateField = new JTextField();
        dateField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        dateField.setPreferredSize(new Dimension(120, 28));
        dateField.setToolTipText("Enter day, month, or year to filter");
        dateField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 150, 200), 2, true),
                BorderFactory.createEmptyBorder(3,5,3,5)
        ));

        JButton searchButton = new JButton("Search");
        searchButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        searchButton.setBackground(new Color(255, 180, 210));
        searchButton.setFocusPainted(false);
        searchButton.setBorder(new LineBorder(new Color(255, 150, 200),2,true));
        searchButton.addActionListener(e -> filterNotes());

        JButton homeButton = new JButton("Home");
        homeButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        homeButton.setBackground(new Color(255, 180, 210));
        homeButton.setFocusPainted(false);
        homeButton.setBorder(new LineBorder(new Color(255, 150, 200),2,true));
        homeButton.addActionListener(e -> {
            searchField.setText("");
            dateField.setText("");
            noteList.clearSelection();
            setupEditorPanel();
        });

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterNotes(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterNotes(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterNotes(); }
        });
        dateField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterNotes(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterNotes(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterNotes(); }
        });

        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(new JLabel("Date:"));
        topPanel.add(dateField);
        topPanel.add(homeButton);

        add(topPanel, BorderLayout.NORTH);

        // --- LEFT NOTE LIST ---
        noteListModel = new DefaultListModel<>();
        noteList = new JList<>(noteListModel);
        noteList.setFont(new Font("Georgia", Font.BOLD, 14));
        noteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        noteList.setBackground(new Color(255, 245, 250));
        noteList.setSelectionBackground(new Color(255, 200, 220));
        JScrollPane listScroll = new JScrollPane(noteList);
        listScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(255,150,200),2,true),
                "Notes"));

        // --- RIGHT PANEL ---
        rightPanel = new JPanel(new BorderLayout(5,5));
        rightPanel.setBackground(new Color(255, 230, 245));
        setupEditorPanel();

        // --- SPLIT PANE ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, rightPanel);
        splitPane.setDividerLocation(250);
        splitPane.setResizeWeight(0.3);
        add(splitPane, BorderLayout.CENTER);

        noteList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) {
                Note selected = noteList.getSelectedValue();
                if(selected != null) {
                    setupDisplayPanel();
                    if(selected.isLocked) {
                        String entered = JOptionPane.showInputDialog(this,
                                "Enter password for \"" + selected.title + "\":");
                        if(entered == null || !entered.equals(selected.password)) {
                            if(entered != null) {
                                JOptionPane.showMessageDialog(this, "Incorrect password!", "Access Denied", JOptionPane.ERROR_MESSAGE);
                            }
                            noteList.clearSelection();
                            return;
                        }
                    }
                    displayNote(selected, searchField.getText().trim());
                }
            }
        });

        setVisible(true);
    }

    // --- Editor Panel ---
    private void setupEditorPanel() {
        rightPanel.removeAll();

        JPanel editorPanel = new JPanel(new BorderLayout(5,5));
        editorPanel.setBackground(new Color(255, 230, 245));

        titleField = new JTextField("Title");
        titleField.setFont(new Font("Georgia", Font.BOLD, 22));
        titleField.setPreferredSize(new Dimension(400, 40));
        titleField.setForeground(Color.GRAY);
        titleField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if(titleField.getText().equals("Title")) {
                    titleField.setText(""); titleField.setForeground(Color.BLACK);
                }
            }
            public void focusLost(FocusEvent e) {
                if(titleField.getText().isEmpty()) {
                    titleField.setForeground(Color.GRAY); titleField.setText("Title");
                }
            }
        });
        titleField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 150, 200),2,true),
                BorderFactory.createEmptyBorder(5,5,5,5)
        ));

        contentArea = new JTextArea("Content");
        contentArea.setFont(new Font("SansSerif", Font.PLAIN, 16));
        contentArea.setLineWrap(true); contentArea.setWrapStyleWord(true);
        contentArea.setForeground(Color.GRAY);
        contentArea.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if(contentArea.getText().equals("Content")) {
                    contentArea.setText(""); contentArea.setForeground(Color.BLACK);
                }
            }
            public void focusLost(FocusEvent e) {
                if(contentArea.getText().isEmpty()) {
                    contentArea.setForeground(Color.GRAY); contentArea.setText("Content");
                }
            }
        });
        contentArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(255, 180, 210),2,true),
                BorderFactory.createEmptyBorder(5,5,5,5)
        ));
        JScrollPane contentScroll = new JScrollPane(contentArea);

        addButton = new JButton("Add Note");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        addButton.setBackground(new Color(255, 150, 200));
        addButton.setFocusPainted(false);
        addButton.setBorder(new LineBorder(new Color(255, 100, 180),2,true));
        addButton.setPreferredSize(new Dimension(100,40));
        addButton.addActionListener(e -> addNote());

        deleteButton = new JButton("Delete Note");
        deleteButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        deleteButton.setBackground(new Color(255, 150, 200));
        deleteButton.setFocusPainted(false);
        deleteButton.setBorder(new LineBorder(new Color(255, 100, 180),2,true));
        deleteButton.setPreferredSize(new Dimension(120,40));
        deleteButton.addActionListener(e -> deleteSelectedNote());

        deleteAllButton = new JButton("Delete All Notes");
        deleteAllButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        deleteAllButton.setBackground(new Color(255, 150, 200));
        deleteAllButton.setFocusPainted(false);
        deleteAllButton.setBorder(new LineBorder(new Color(255, 100, 180),2,true));
        deleteAllButton.setPreferredSize(new Dimension(140,40));
        deleteAllButton.addActionListener(e -> deleteAllNotes());

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT,5,5));
        titlePanel.setBackground(new Color(255, 230, 245));
        titlePanel.add(titleField);
        titlePanel.add(addButton);
        titlePanel.add(deleteButton);
        titlePanel.add(deleteAllButton);

        editorPanel.add(titlePanel, BorderLayout.NORTH);
        editorPanel.add(contentScroll, BorderLayout.CENTER);

        rightPanel.add(editorPanel, BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    // --- Display Panel ---
    private void setupDisplayPanel() {
        rightPanel.removeAll();
        noteDisplayPane = new JTextPane();
        noteDisplayPane.setEditable(false);
        noteDisplayPane.setFont(new Font("SansSerif", Font.PLAIN, 16));
        noteDisplayPane.setBackground(new Color(255, 230, 245));
        JScrollPane scroll = new JScrollPane(noteDisplayPane);
        rightPanel.add(scroll, BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    // --- Add Note ---
    private void addNote() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        if(title.isEmpty() || title.equals("Title")) title = "Untitled";
        if(content.isEmpty() || content.equals("Content")) content = "";

        Note n = new Note(title, content);

        int lockChoice = JOptionPane.showConfirmDialog(this,
                "Do you want to lock this note with a password?",
                "Lock Note", JOptionPane.YES_NO_OPTION);
        if(lockChoice == JOptionPane.YES_OPTION) {
            String pass = JOptionPane.showInputDialog(this, "Enter password for this note:");
            if(pass != null && !pass.trim().isEmpty()) {
                n.isLocked = true;
                n.password = pass.trim();
            }
        }

        notes.add(n);
        noteListModel.addElement(n);

        noteList.setSelectedValue(n, true);
        if(n.isLocked) {
            String entered = JOptionPane.showInputDialog(this, "Enter password for \"" + n.title + "\":");
            if(entered != null && entered.equals(n.password)) {
                displayNote(n, searchField.getText().trim());
            } else {
                JOptionPane.showMessageDialog(this, "Incorrect password!", "Access Denied", JOptionPane.ERROR_MESSAGE);
                noteList.clearSelection();
            }
        } else displayNote(n, searchField.getText().trim());

        titleField.setText("Title"); titleField.setForeground(Color.GRAY);
        contentArea.setText("Content"); contentArea.setForeground(Color.GRAY);
    }

    // --- Delete ---
    private void deleteSelectedNote() {
        Note selected = noteList.getSelectedValue();
        if(selected != null) {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this note?", "Confirm", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                notes.remove(selected);
                noteListModel.removeElement(selected);
                setupEditorPanel();
            }
        }
    }

    private void deleteAllNotes() {
        int confirm = JOptionPane.showConfirmDialog(this, "Delete ALL notes?", "Confirm", JOptionPane.YES_NO_OPTION);
        if(confirm == JOptionPane.YES_OPTION) {
            notes.clear();
            noteListModel.clear();
            setupEditorPanel();
        }
    }

    // --- Filter Notes ---
    private void filterNotes() {
        String term = searchField.getText().trim().toLowerCase();
        String dateTerm = dateField.getText().trim();
        noteListModel.clear();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        for (Note n : notes) {
            String noteDate = n.createdAt.format(formatter);
            boolean matchesDate = dateTerm.isEmpty() || noteDate.contains(dateTerm);
            boolean matchesText = term.isEmpty() || n.title.toLowerCase().contains(term) || n.content.toLowerCase().contains(term);
            if(matchesDate && matchesText) noteListModel.addElement(n);
        }

        if(!term.isEmpty() || !dateTerm.isEmpty()) {
            if(noteListModel.isEmpty()) {
                noteListModel.addElement(new Note("No matches", ""));
                setupDisplayPanel();
            } else {
                setupDisplayPanel();
                noteList.setSelectedIndex(0);
            }
        } else setupEditorPanel();
    }

    // --- Display Note ---
    private void displayNote(Note note, String highlightTerm) {
        if(noteDisplayPane == null) setupDisplayPanel();
        StyledDocument doc = noteDisplayPane.getStyledDocument();
        try {
            doc.remove(0, doc.getLength());
            SimpleAttributeSet titleStyle = new SimpleAttributeSet();
            StyleConstants.setBold(titleStyle, true);
            StyleConstants.setFontSize(titleStyle, 22);
            SimpleAttributeSet contentStyle = new SimpleAttributeSet();
            StyleConstants.setFontSize(contentStyle, 16);
            SimpleAttributeSet timestampStyle = new SimpleAttributeSet();
            StyleConstants.setItalic(timestampStyle, true);
            StyleConstants.setFontSize(timestampStyle, 12);
            StyleConstants.setForeground(timestampStyle, Color.DARK_GRAY);
            SimpleAttributeSet highlightStyle = new SimpleAttributeSet();
            StyleConstants.setBackground(highlightStyle, Color.YELLOW);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
            doc.insertString(doc.getLength(), note.title + "\n", titleStyle);
            doc.insertString(doc.getLength(), note.createdAt.format(formatter) + "\n\n", timestampStyle);
            doc.insertString(doc.getLength(), note.content, contentStyle);

            if(!highlightTerm.isEmpty()) {
                String fullText = (note.title + "\n" + note.createdAt.format(formatter) + "\n\n" + note.content).toLowerCase();
                String lowerTerm = highlightTerm.toLowerCase();
                int index = 0;
                while((index = fullText.indexOf(lowerTerm, index)) >=0) {
                    doc.setCharacterAttributes(index, lowerTerm.length(), highlightStyle, false);
                    index += lowerTerm.length();
                }
            }
        } catch(Exception e) { e.printStackTrace(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DigitalENote::new);
    }
}