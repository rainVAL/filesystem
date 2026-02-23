package filesystem.gui;
import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class MainApp {
    private static File currentOpenFile;

    public static void main(String[] args) {
        
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("File System ni Quiboloy");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 700);
            frame.setLayout(new BorderLayout());

            //GUI panels
            FileMetadataPanel metadataPanel = new FileMetadataPanel();
            FileExplorerPanel explorerPanel = new FileExplorerPanel();
            TextEditorPanel editorPanel = new TextEditorPanel();
            ToolbarPanel toolbarPanel = new ToolbarPanel();

            

            //File Selection Event
            explorerPanel.setFileSelectionListener(file -> {
                metadataPanel.setMetadata(file);

                if (file.isFile() && file.canRead()) {
                    currentOpenFile = file;
                    new FileLoaderTask(file, content -> editorPanel.setText(content), frame).start();
                } else {
                    currentOpenFile = null;
                    editorPanel.setText("");
                }
            });
            //Save button
            toolbarPanel.getSaveButton().addActionListener(e -> {
                if (currentOpenFile == null || !currentOpenFile.isFile()) {
                    JOptionPane.showMessageDialog(null, "No file is open to save.");
                    return;
                }

                try {
                    String content = editorPanel.getText(); // get text from TextEditorPanel
                    Files.writeString(currentOpenFile.toPath(), content);
                    JOptionPane.showMessageDialog(null, "File saved successfully.");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Failed to save file: " + ex.getMessage());
                }
            });
            //Create button
            toolbarPanel.getCreateButton().addActionListener(e -> {
                String[] options = {"File", "Folder"};
                int choice = JOptionPane.showOptionDialog(null, "What would you like to create?", "Create",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

                if (choice == -1) return;

                String name = JOptionPane.showInputDialog("Enter name:");
                if (name == null || name.trim().isEmpty()) return;

                File parent = explorerPanel.getSelectedFolder();
                if (parent == null || !parent.isDirectory()) {
                    JOptionPane.showMessageDialog(null, "Please select a folder in the tree first.");
                    return;
                }

                try {
                    File newFile = new File(parent, name);
                    boolean success = (choice == 0) ? newFile.createNewFile() : newFile.mkdir();

                    if (success) {
                        JOptionPane.showMessageDialog(null, (choice == 0 ? "File" : "Folder") + " created!");
                        explorerPanel.refreshSelectedNode();
                    } else {
                        JOptionPane.showMessageDialog(null, "Failed to create.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
                }
            });
            //Rename button
            toolbarPanel.getRenameButton().addActionListener(e -> {
                TreePath path = explorerPanel.getTree().getSelectionPath();
                if (path == null) {
                    JOptionPane.showMessageDialog(null, "Please select a file or folder to rename.");
                    return;
                }

                DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
                Object userObject = node.getUserObject();

                if (!(userObject instanceof File)) return;

                File selectedFile = (File) userObject;
                String newName = JOptionPane.showInputDialog("Enter new name:", selectedFile.getName());
                if (newName == null || newName.trim().isEmpty()) return;

                File renamedFile = new File(selectedFile.getParentFile(), newName.trim());

                if (renamedFile.exists()) {
                    JOptionPane.showMessageDialog(null, "A file/folder with that name already exists.");
                    return;
                }

                boolean success = selectedFile.renameTo(renamedFile);
                if (success) {
                    JOptionPane.showMessageDialog(null, "Renamed to: " + renamedFile.getAbsolutePath());
                } else {
                    JOptionPane.showMessageDialog(null, "Failed to rename.");
                }

                TreePath parentPath = explorerPanel.getTree().getSelectionPath().getParentPath();
                if (parentPath != null) {
                    explorerPanel.getTree().setSelectionPath(parentPath);
                    explorerPanel.refreshSelectedNode();
                }

            });
            //Delete button
            toolbarPanel.getDeleteButton().addActionListener(e -> {
                TreePath path = explorerPanel.getTree().getSelectionPath();
                if (path == null) {
                    JOptionPane.showMessageDialog(null, "Please select a file or folder to delete.");
                    return;
                }

                DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
                Object userObject = node.getUserObject();

                if (!(userObject instanceof File)) return;

                File selectedFile = (File) userObject;

                int confirm = JOptionPane.showConfirmDialog(null,
                        "Are you sure you want to delete:\n" + selectedFile.getAbsolutePath() + "?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION);

                if (confirm != JOptionPane.YES_OPTION) return;

                boolean success = deleteRecursively(selectedFile);
                if (success) {
                    JOptionPane.showMessageDialog(null, "Deleted successfully.");

                    //Refresh the parent folder
                    TreePath parentPath = path.getParentPath();
                    if (parentPath != null) {
                        explorerPanel.getTree().setSelectionPath(parentPath);
                        explorerPanel.refreshSelectedNode();
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Failed to delete.");
                }

            });
            //Move button
            toolbarPanel.getMoveButton().addActionListener(e -> {
                JTree tree = explorerPanel.getTree();
                TreePath selectedPath = tree.getSelectionPath();

                if (selectedPath == null) {
                    JOptionPane.showMessageDialog(null, "Please select a file or folder to move.");
                    return;
                }

                DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) selectedPath.getLastPathComponent();
                File sourceFile = (File) selectedNode.getUserObject();

                
                JFileChooser chooser = new JFileChooser();
                chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                chooser.setDialogTitle("Select destination folder");

                int choice = chooser.showOpenDialog(null);
                if (choice != JFileChooser.APPROVE_OPTION) return;

                File destDir = chooser.getSelectedFile();
                File movedFile = new File(destDir, sourceFile.getName());

                
                boolean success = sourceFile.renameTo(movedFile);

                if (success) {
                    JOptionPane.showMessageDialog(null, "Moved successfully to:\n" + movedFile.getAbsolutePath());

                    TreePath parentPath = selectedPath.getParentPath();
                    if (parentPath != null) {
                        tree.setSelectionPath(parentPath);
                        explorerPanel.refreshSelectedNode();
                    }

                } else {
                    JOptionPane.showMessageDialog(null, "Failed to move file/folder.");
                }
            });
            //Search Button
            toolbarPanel.getSearchButton().addActionListener(e -> {
            String query = JOptionPane.showInputDialog(null, "Enter search keyword:");
            if (query == null || query.trim().isEmpty()) return;

            File root = explorerPanel.getSelectedFolder(); // start folder
            if (root == null || !root.isDirectory()) {
                JOptionPane.showMessageDialog(null, "Please select a folder in the tree to search in.");
                return;
            }

            //Wrap search in a LoadingTask
            new LoadingTask<List<File>>("Searching...", () -> {
                List<File> results = new ArrayList<>();
                searchFiles(root, query.toLowerCase(), results);
                return results;
            }, results -> {
                if (results.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No matches found for \"" + query + "\".");
                } else {
                    StringBuilder sb = new StringBuilder("Search results:\n\n");
                    for (File file : results) {
                        sb.append(file.getAbsolutePath()).append("\n");
                    }

                    JTextArea textArea = new JTextArea(sb.toString());
                    textArea.setEditable(false);
                    JScrollPane scrollPane = new JScrollPane(textArea);
                    scrollPane.setPreferredSize(new Dimension(600, 400));

                    JOptionPane.showMessageDialog(null, scrollPane, "Search Results", JOptionPane.INFORMATION_MESSAGE);
                }
            }, frame).start();
        });

            // Add panels
            frame.add(toolbarPanel, BorderLayout.NORTH);
            frame.add(explorerPanel, BorderLayout.WEST);
            frame.add(editorPanel, BorderLayout.CENTER);
            frame.add(metadataPanel, BorderLayout.EAST);

            frame.setVisible(true);
        });
    }

        //File tree will refresh if a file is deleted
        private static boolean deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] contents = file.listFiles();
            if (contents != null) {
                for (File child : contents) {
                    if (!deleteRecursively(child)) return false;
                }
            }
        }
        return file.delete();
        }

        
        private static void searchFiles(File dir, String query, List<File> results) {
            File[] files = dir.listFiles();
            if (files == null) return;

            for (File file : files) {
                if (file.getName().toLowerCase().contains(query)) {
                    results.add(file);
                }

                if (file.isDirectory()) {
                    searchFiles(file, query, results); // recurse
                }
            }
        }

        //Will trigger once the searching is complete
        private static class LoadingTask<T> extends SwingWorker<T, Void> {
        private final Callable<T> task;
        private final Consumer<T> onComplete;
        private final JDialog loadingDialog;

        public LoadingTask(String message, Callable<T> task, Consumer<T> onComplete, JFrame owner) {
            this.task = task;
            this.onComplete = onComplete;
            this.loadingDialog = createLoadingDialog(message, owner);
        }

        //Loading GUI panel
        private JDialog createLoadingDialog(String message, JFrame owner) {
            JDialog dialog = new JDialog(owner, "Please Wait", true);
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(new JLabel(message), BorderLayout.NORTH);
            JProgressBar bar = new JProgressBar();
            bar.setIndeterminate(true);
            panel.add(bar, BorderLayout.CENTER);
            dialog.setContentPane(panel);
            dialog.setSize(300, 100);
            dialog.setLocationRelativeTo(owner);
            return dialog;
        }

        @Override
        protected T doInBackground() throws Exception {
            return task.call();
        }

        @Override
        protected void done() {
            loadingDialog.dispose();
            try {
                onComplete.accept(get());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            }
        }

        public void start() {
            execute();
            loadingDialog.setVisible(true);
        }
    }


}
