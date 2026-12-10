package com.ndaganiAgro.view;

import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

// TASK 2(b): menu items shown/disabled by role
public class DashboardNavigationController {
    @FXML private Button sellBtn, viewStockBtn, syncBtn, backOfficeBtn, profileBtn;
    @FXML private Label welcomeLabel;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome " + user.getUsername() + " (" + user.getRole() + ")");

        Role r = user.getRole();
        // Cashier can only sell
        show(sellBtn, true);
        // Supervisor + Admin can view stock and sync
        show(viewStockBtn, r == Role.SUPERVISOR || r == Role.ADMIN);
        show(syncBtn,      r == Role.SUPERVISOR || r == Role.ADMIN);
        // Admin only: back office
        show(backOfficeBtn, r == Role.ADMIN);
        show(profileBtn,    true);
    }
    private void show(Button b, boolean v) { b.setVisible(v); b.setManaged(v); }

    @FXML private void openSell() {
        try {
            FXMLLoader l = new FXMLLoader(getClass().getResource("/view/PosView.fxml"));
            Parent root = l.load();
            PosController c = l.getController();
            c.setCurrentUser(currentUser);
            Stage stage = (Stage) sellBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("POS - Sell");
        } catch (Exception e) { e.printStackTrace(); }
    }
    @FXML private void openStock() { /* simple read-only table - fill in later */ }
    @FXML private void openSync() {
        try {
            FXMLLoader l = new FXMLLoader(getClass().getResource("/view/SyncView.fxml"));
            Parent root = l.load();
            SyncController c = l.getController();
            c.setCurrentUser(currentUser);
            Stage stage = (Stage) syncBtn.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Sync with Head Office");
        } catch (Exception e) { e.printStackTrace(); }
    }
    @FXML private void openBackOffice() {
        // TASK 5: Swing app launched from JavaFX dashboard (Admin only)
        javax.swing.SwingUtilities.invokeLater(
                () -> new com.ndaganiAgro.backoffice.BackOfficeApp().setVisible(true));
    }
    @FXML private void openProfile() { /* optional */ }
}