package filesystem.gui;
import javax.swing.*;
import java.io.File;
import java.nio.file.Files;
import java.util.function.Consumer;
import java.awt.*;

public class FileLoaderTask extends SwingWorker<String, Void> {
    private final File file;
    private final Consumer<String> onComplete;
    private final JDialog loadingDialog;

    public FileLoaderTask(File file, Consumer<String> onComplete, JFrame owner) {
        this.file = file;
        this.onComplete = onComplete;
        this.loadingDialog = createLoadingDialog(owner);
    }

    private JDialog createLoadingDialog(JFrame owner) {
        JDialog dialog = new JDialog(owner, "Loading", true);
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Loading file..."), BorderLayout.NORTH);
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        panel.add(progressBar, BorderLayout.CENTER);
        dialog.setContentPane(panel);
        dialog.setSize(300, 100);
        dialog.setLocationRelativeTo(owner);
        return dialog;
    }

    @Override
    protected String doInBackground() throws Exception {
        // 💤 Simulate a delay (e.g. 2 seconds)
        Thread.sleep(1000);

        // Then read the actual file content
        return Files.readString(file.toPath());
    }


    @Override
    protected void done() {
        loadingDialog.dispose();
        try {
            String content = get();
            onComplete.accept(content);
        } catch (Exception e) {
            onComplete.accept("Error reading file: " + e.getMessage());
        }
    }

    public void start() {
        execute();
        loadingDialog.setVisible(true);
    }
}
