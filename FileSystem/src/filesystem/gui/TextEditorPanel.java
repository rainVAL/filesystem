package filesystem.gui;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;

public class TextEditorPanel extends JPanel {
    private JTextArea textArea;
    private File currentFile;

    public TextEditorPanel() {
        setLayout(new BorderLayout());
        textArea = new JTextArea();
        add(new JScrollPane(textArea), BorderLayout.CENTER);
    }

    public void loadFile(File file) {
        try {
            if (!file.canRead()) {
                textArea.setText("Cannot read file: Permission denied.");
                return;
            }

            String content = Files.readString(file.toPath()); // Java 11+
            textArea.setText(content);
            currentFile = file;
        } catch (IOException e) {
            textArea.setText("Error loading file: " + e.getMessage());
        }
    }

    public void setText(String content) {
        textArea.setText(content);
    }

    public String getText() {
        return textArea.getText();
    }

    public File getCurrentFile() {
        return currentFile;
    }

    public boolean saveFile() {
    if (currentFile == null) {
        return false;
    }

    try {
        Files.writeString(currentFile.toPath(), textArea.getText()); // Java 11+
        return true;
    } catch (IOException e) {
        JOptionPane.showMessageDialog(this, "Failed to save file:\n" + e.getMessage(),
                "Save Error", JOptionPane.ERROR_MESSAGE);
        return false;
    }
}

}
