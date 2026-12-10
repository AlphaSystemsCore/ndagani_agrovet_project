package com.ndaganiAgro.view;

import com.ndaganiAgro.model.User;
import com.ndaganiAgro.service.SyncService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// TASK 6(b): sync in a background Task; on failure show "Head office offline"
public class SyncController implements UserAware, ShellAware {

    @FXML private ProgressIndicator progress;
    @FXML private Label statusLabel;
    @FXML private Label lastSyncLabel;

    private final SyncService syncService = new SyncService();

    private User currentUser;
    private DashboardNavigationController shell;

    @Override public void setCurrentUser(User user) { this.currentUser = user; }
    @Override public void setShell(DashboardNavigationController shell) { this.shell = shell; }

    @FXML
    public void initialize() {
        progress.setVisible(false);
        statusLabel.setText("Ready to synchronise.");
        lastSyncLabel.setText("");
    }

    @FXML
    private void onSync() {
        progress.setVisible(true);
        statusLabel.setText("Connecting to head office...");
        if (shell != null) shell.setStatus("Sync in progress...");

        Task<String> task = new Task<>() {
            @Override protected String call() throws Exception {
                return syncService.syncToday();
            }
        };

        task.setOnSucceeded(e -> {
            progress.setVisible(false);
            String result = task.getValue();
            statusLabel.setText(result);
            lastSyncLabel.setText("Last sync: " +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            if (shell != null) shell.setStatus("Sync complete");
        });

        task.setOnFailed(e -> {
            progress.setVisible(false);
            Throwable ex = task.getException();

            // TASK 6(b): explicitly show "Head office offline" and keep working
            statusLabel.setText("Head office offline");
            if (shell != null) shell.setStatus("Head office offline");

            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setHeaderText("Head office offline");
            a.setContentText("Could not reach the head office RMI service.\n"
                    + "You can keep selling. Try syncing again later.\n\n"
                    + "Reason: " + (ex == null ? "unknown" : ex.getMessage()));
            a.showAndWait();
        });

        new Thread(task, "sync-task").start();
    }
}