package filesystem.gui;

import javax.swing.*;
import java.awt.*;

public class ToolbarPanel extends JPanel {
    private JButton createButton;
    private JButton deleteButton;
    private JButton renameButton;
    private JButton moveButton;
    private JButton searchButton;
    private JButton saveButton; // NEW

    public ToolbarPanel() {
        createButton = new JButton("Create");
        deleteButton = new JButton("Delete");
        renameButton = new JButton("Rename");
        moveButton = new JButton("Move");
        searchButton = new JButton("Search");
        saveButton = new JButton("Save"); // NEW

        add(createButton);
        add(deleteButton);
        add(renameButton);
        add(moveButton);
        add(searchButton);
        add(saveButton); // NEW
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public JButton getCreateButton() {
        return createButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public JButton getRenameButton() {
        return renameButton;
    }

    public JButton getMoveButton() {
        return moveButton;
    }

    public JButton getSearchButton() {
        return searchButton;
    }


    
}
