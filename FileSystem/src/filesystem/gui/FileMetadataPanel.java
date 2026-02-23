package filesystem.gui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;

public class FileMetadataPanel extends JPanel {
    private JTextArea metadataArea;

    public FileMetadataPanel() {
        setPreferredSize(new Dimension(200, 600));
        setLayout(new BorderLayout());

        metadataArea = new JTextArea("File details will appear here.");
        metadataArea.setEditable(false);
        add(new JScrollPane(metadataArea), BorderLayout.CENTER);
    }

    public void setMetadata(File file) {
        if (file == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("Name: ").append(file.getName()).append("\n");
        sb.append("Path: ").append(file.getAbsolutePath()).append("\n");
        sb.append("Type: ").append(file.isDirectory() ? "Folder" : "File").append("\n");
        sb.append("Size: ").append(file.length()).append(" bytes\n");
        sb.append("Last Modified: ").append(
            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(file.lastModified())
        ).append("\n");

        metadataArea.setText(sb.toString());
    }
}
