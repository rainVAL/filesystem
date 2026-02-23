package filesystem.gui;

import java.awt.*;
import java.io.File;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.tree.*;

public class FileExplorerPanel extends JPanel {
    private JTree fileTree;

    public interface FileSelectionListener {
        void onFileSelected(File file);
    }

    private FileSelectionListener listener;

    public FileExplorerPanel() {
        setPreferredSize(new Dimension(250, 600));
        setLayout(new BorderLayout());

        // Start from home folder
        File rootFile = new File(System.getProperty("user.home"));
        DefaultMutableTreeNode rootNode = createFileTree(rootFile);
        fileTree = new JTree(rootNode);
        fileTree.setRootVisible(true);

        // Display just file/folder names
        fileTree.setCellRenderer(new DefaultTreeCellRenderer() {
            public Component getTreeCellRendererComponent(JTree tree, Object value,
                                                          boolean selected, boolean expanded,
                                                          boolean leaf, int row, boolean hasFocus) {
                super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) value;
                Object userObject = node.getUserObject();
                if (userObject instanceof File) {
                    setText(((File) userObject).getName());
                }
                return this;
            }
        });
        
        //Expandable Tree
        fileTree.addTreeWillExpandListener(new TreeWillExpandListener() {
            @Override
            public void treeWillExpand(TreeExpansionEvent event) {
                DefaultMutableTreeNode node = (DefaultMutableTreeNode) event.getPath().getLastPathComponent();
                Object userObject = node.getUserObject();
                if (!(userObject instanceof File)) return;

                // Only populate if it's not already done
                if (node.getChildCount() == 1 &&
                    node.getChildAt(0).toString().equals("Loading...")) {
                    node.removeAllChildren(); 
                    File file = (File) userObject;
                    File[] children = file.listFiles();
                    if (children != null) {
                        for (File child : children) {
                            DefaultMutableTreeNode childNode = new DefaultMutableTreeNode(child);
                            if (child.isDirectory()) {
                                childNode.add(new DefaultMutableTreeNode("Loading..."));
                            }
                            node.add(childNode);
                        }
                    }

                    ((DefaultTreeModel) fileTree.getModel()).reload(node);
                }
            }

            @Override
            public void treeWillCollapse(TreeExpansionEvent event) {
            }
        });


        // On selection
        fileTree.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) fileTree.getLastSelectedPathComponent();
            if (selectedNode != null) {
                Object userObject = selectedNode.getUserObject();
                if (userObject instanceof File && listener != null) {
                    listener.onFileSelected((File) userObject);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(fileTree);
        add(scrollPane, BorderLayout.CENTER);
    }

    private DefaultMutableTreeNode createFileTree(File file) {
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(file);

        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    DefaultMutableTreeNode childNode = new DefaultMutableTreeNode(child);
                        if (child.isDirectory()) {
                            // Add dummy node to make it expandable
                            childNode.add(new DefaultMutableTreeNode("Loading..."));
                        }
                        node.add(childNode);
                }
            }
        }
        return node;
    }

    public void setFileSelectionListener(FileSelectionListener listener) {
        this.listener = listener;
        }

        public File getSelectedFolder() {
        TreePath path = fileTree.getSelectionPath();
        if (path == null) return null;

        DefaultMutableTreeNode node = (DefaultMutableTreeNode) path.getLastPathComponent();
        Object userObject = node.getUserObject();
        if (userObject instanceof File) {
            File file = (File) userObject;
            return file.isDirectory() ? file : file.getParentFile();
        }
        return null;

        }
        public JTree getTree() {
            return fileTree;
        }

    public void refreshSelectedNode() {
        TreePath path = fileTree.getSelectionPath();
        if (path == null) return;

        DefaultTreeModel model = (DefaultTreeModel) fileTree.getModel();
        DefaultMutableTreeNode oldNode = (DefaultMutableTreeNode) path.getLastPathComponent();
        File file = (File) oldNode.getUserObject();

        // Create a NEW node from scratch to avoid stale state
        DefaultMutableTreeNode newNode = createFileTree(file);

        // Replace the old node with the new one in the parent
        DefaultMutableTreeNode parentNode = (DefaultMutableTreeNode) oldNode.getParent();
        if (parentNode != null) {
            int index = parentNode.getIndex(oldNode);
            parentNode.remove(index);
            parentNode.insert(newNode, index);
            model.reload(parentNode);
            fileTree.expandPath(path.getParentPath());
        } else {
            // We're refreshing the root
            model.setRoot(newNode);
        }

        fileTree.setSelectionPath(new TreePath(newNode.getPath())); // Reselect node
        fileTree.expandPath(new TreePath(newNode.getPath()));       // Expand refreshed folder
    }


    

    public void reloadEntireTree() {
    File rootFile = new File(System.getProperty("user.home"));
    DefaultMutableTreeNode newRoot = createFileTree(rootFile);
    DefaultTreeModel model = new DefaultTreeModel(newRoot);
    fileTree.setModel(model);
    }

    

    


    



}
