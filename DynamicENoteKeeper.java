import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

class Note {
    String title;
    String content;

    public Note(String title, String content) {
        this.title = title;
        this.content = content;
    }

    @Override
    public String toString() {
        return title;
    }
}

public class DynamicENoteKeeper extends JFrame {
    private ArrayList<Note> notes;

    // Left panel
    private DefaultListModel<Note> noteListModel;
    private JList<Note> noteList;

    // Right panel dynamic components
    private JPanel rightPanel;
    private JTextField titleField;
    private JTextArea contentArea;
    private JButton addButton;
    private JTextPane noteDisplayPane;

    private JTextField searchField;

    public DynamicENoteKeeper() {
        notes = new ArrayList<>();

        setTitle("ENoteKeeper");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(5, 5));

        // --- TOP SEARCH PANEL ---
        JPanel topPanel = new JPanel(new BorderLayout(5,5));
        searchField = new JTextField();
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchNotes());
        topPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);
        topPanel.add(searchButton, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // --- LEFT NOTE LIST ---
        noteListModel = new DefaultListModel<>();
        noteList = new JList<>(noteListModel);
        noteList.setFont(new Font("Arial", Font.BOLD, 14));
        noteList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(noteList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Notes"));

        // --- RIGHT PANEL DYNAMIC ---
        rightPanel = new JPanel(new BorderLayout(5,5));
        setupEditorPanel(); // default editor view

        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, rightPanel);
        splitPane.setDividerLocation(250);
        splitPane.setResizeWeight(0.3);

        add(splitPane, BorderLayout.CENTER);

        // --- EVENTS ---
        noteList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) {
                Note selected = noteList.getSelectedValue();
                if(selected != null) displayNote(selected, searchField.getText().trim());
            }
        });

        setVisible(true);
    }

    // --- Setup Editor Panel ---
    private void setupEditorPanel() {
        rightPanel.removeAll();

        JPanel editorPanel = new JPanel(new BorderLayout(5,5));
        titleField = new JTextField();
        titleField.setFont(new Font("Arial", Font.BOLD, 18));
        titleField.setBorder(BorderFactory.createTitledBorder("Title"));

        contentArea = new JTextArea();
        contentArea.setFont(new Font("Arial", Font.PLAIN, 16));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);

        addButton = new JButton("Add Note");
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        addButton.addActionListener(e -> addNote());

        editorPanel.add(titleField, BorderLayout.NORTH);
        editorPanel.add(contentScroll, BorderLayout.CENTER);
        editorPanel.add(addButton, BorderLayout.SOUTH);

        rightPanel.add(editorPanel, BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    // --- Setup Display Panel (for search / view note) ---
    private void setupDisplayPanel() {
        rightPanel.removeAll();
        noteDisplayPane = new JTextPane();
        noteDisplayPane.setEditable(false);
        noteDisplayPane.setFont(new Font("Arial", Font.PLAIN, 16));
        JScrollPane scroll = new JScrollPane(noteDisplayPane);
        rightPanel.add(scroll, BorderLayout.CENTER);
        rightPanel.revalidate();
        rightPanel.repaint();
    }

    // --- Add Note ---
    private void addNote() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        if(title.isEmpty() && content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a title or content.");
            return;
        }
        Note n = new Note(title.isEmpty() ? "Untitled" : title, content);
        notes.add(n);
        noteListModel.addElement(n);

        titleField.setText("");
        contentArea.setText("");
    }

    // --- Search Notes ---
    private void searchNotes() {
        String term = searchField.getText().trim().toLowerCase();
        noteListModel.clear();
        for(Note n : notes) {
            if(term.isEmpty() || n.title.toLowerCase().contains(term) || n.content.toLowerCase().contains(term)) {
                noteListModel.addElement(n);
            }
        }
        setupDisplayPanel();
        if(!noteListModel.isEmpty()) noteList.setSelectedIndex(0);
    }

    // --- Display Note with Highlight ---
    private void displayNote(Note note, String highlightTerm) {
        if(noteDisplayPane == null) setupDisplayPanel();

        StyledDocument doc = noteDisplayPane.getStyledDocument();
        try {
            doc.remove(0, doc.getLength());

            SimpleAttributeSet titleStyle = new SimpleAttributeSet();
            StyleConstants.setBold(titleStyle, true);
            StyleConstants.setFontSize(titleStyle, 20);

            SimpleAttributeSet contentStyle = new SimpleAttributeSet();
            StyleConstants.setFontSize(contentStyle, 16);

            SimpleAttributeSet highlightStyle = new SimpleAttributeSet();
            StyleConstants.setBackground(highlightStyle, Color.YELLOW);

            doc.insertString(doc.getLength(), note.title + "\n\n", titleStyle);
            int contentStart = doc.getLength();
            doc.insertString(doc.getLength(), note.content, contentStyle);

            if(!highlightTerm.isEmpty()) {
                String fullText = (note.title + "\n\n" + note.content).toLowerCase();
                String lowerTerm = highlightTerm.toLowerCase();
                int index = 0;
                while((index = fullText.indexOf(lowerTerm, index)) >=0) {
                    doc.setCharacterAttributes(index, lowerTerm.length(), highlightStyle, false);
                    index += lowerTerm.length();
                }
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DynamicENoteKeeper::new);
    }
}
