package com.ndaganiAgro.view;

import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// TASK 2(b): the SHELL. Only the CENTER swaps; menus show/hide per role.
public class DashboardNavigationController {

    @FXML private Label welcomeLabel, statusLabel, clockLabel;
    @FXML private Button sellBtn, stockBtn, syncBtn, backOfficeBtn, profileBtn;
    @FXML private StackPane contentArea;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome " + user.getUsername() + " (" + user.getRole() + ")");
        statusLabel.setText("Logged in as " + user.getUsername());

        // TASK 2(b): role-based menu visibility
        Role r = user.getRole();
        show(sellBtn,       true);
        show(stockBtn,      r == Role.SUPERVISOR || r == Role.ADMIN);
        show(syncBtn,       r == Role.SUPERVISOR || r == Role.ADMIN);
        show(backOfficeBtn, r == Role.ADMIN);
        show(profileBtn,    true);

        startClock();
        showSell();   // default landing screen
    }

    private void show(Button b, boolean v) { b.setVisible(v); b.setManaged(v); }

    // ---------- status bar helpers ----------

    /** Lets any center-page controller say what's happening (e.g. "Sale saved"). */
    public void setStatus(String msg) { statusLabel.setText(msg); }

    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        Timeline t = new Timeline(new KeyFrame(Duration.seconds(1), e ->
                clockLabel.setText(LocalTime.now().format(fmt))));
        t.setCycleCount(Timeline.INDEFINITE);
        t.play();
    }

    // ---------- center swap ----------

    private void swap(String fxmlPath, String statusMsg) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            Object controller = loader.getController();

            // Pass current user AND this shell (so pages can update the status bar)
            if (controller instanceof UserAware) {
                ((UserAware) controller).setCurrentUser(currentUser);
            }
            if (controller instanceof ShellAware) {
                ((ShellAware) controller).setShell(this);
            }

            contentArea.getChildren().setAll(view);
            statusLabel.setText(statusMsg);
        } catch (Exception e) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setHeaderText("Navigation error");
            a.setContentText(fxmlPath + "\n" + e.getMessage());
            a.showAndWait();
        }
    }

    // ---------- menu handlers ----------

    @FXML private void showSell()   { swap("/view/PosView.fxml",    "Point of Sale"); }
    @FXML private void showStock()  { swap("/view/StockView.fxml",  "Stock Levels"); }
    @FXML private void showSync()   { swap("/view/SyncView.fxml",   "Sync with Head Office"); }
    @FXML private void showProfile(){ swap("/view/ProfileView.fxml","Profile"); }

    @FXML
    private void openBackOffice() {
        // TASK 5: Swing app launched from the JavaFX shell (Admin only)
        javax.swing.SwingUtilities.invokeLater(
                () -> new com.ndaganiAgro.backoffice.BackOfficeApp().setVisible(true));
        statusLabel.setText("Back Office opened");
    }

    @FXML
    private void onLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LoginForm.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Ndagani Agrovet - Login");
        } catch (Exception e) { e.printStackTrace(); }
    }
}