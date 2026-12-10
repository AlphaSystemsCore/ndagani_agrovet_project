package com.ndaganiAgro.view;

import com.ndaganiAgro.model.User;
import com.ndaganiAgro.service.SyncService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;

// TASK 6(b): runs SyncService in a Task, shows "Head office offline" on failure
public class SyncController {
    @FXML private ProgressIndicator progress;
    @FXML private Label statusLabel;

    private final SyncService syncService = new SyncService();
    private User currentUser;
    public void setCurrentUser(User u) { this.currentUser = u; }

    @FXML
    public void initialize() { progress.setVisible(false); }

    @FXML
    private void onSync() {
        progress.setVisible(true);
        statusLabel.setText("Synchronising...");
        Task<String> task = new Task<>() {
            @Override protected String call() throws Exception { return syncService.syncToday(); }
        };
        task.setOnSucceeded(e -> {
            progress.setVisible(false);
            statusLabel.setText(task.getValue());
        });
        task.setOnFailed(e -> {
            progress.setVisible(false);
            statusLabel.setText("Head office offline");
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setHeaderText("Head office offline");
            a.setContentText("Price sync failed. You can continue selling.");
            a.showAndWait();
        });
        new Thread(task).start();
    }
}