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

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class DashboardNavigationController {

    @FXML private Label welcomeLabel, statusLabel, clockLabel;
    @FXML private Button sellBtn, stockBtn, syncBtn, backOfficeBtn, profileBtn;
    @FXML private StackPane contentArea;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;
        welcomeLabel.setText("Welcome " + user.getUsername() + " (" + user.getRole() + ")");
        statusLabel.setText("Logged in as " + user.getUsername());

        Role r = user.getRole();
        show(sellBtn,       true);
        show(stockBtn,      r == Role.SUPERVISOR || r == Role.ADMIN);
        show(syncBtn,       r == Role.SUPERVISOR || r == Role.ADMIN);
        show(backOfficeBtn, r == Role.ADMIN);
        show(profileBtn,    true);

        startClock();
        System.out.println("[Shell] contentArea = " + contentArea);
        System.out.println("[Shell] loading default screen (PosView)");
        showSell();
    }

    private void show(Button b, boolean v) { b.setVisible(v); b.setManaged(v); }

    public void setStatus(String msg) { statusLabel.setText(msg); }

    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        Timeline t = new Timeline(new KeyFrame(Duration.seconds(1),
                e -> clockLabel.setText(LocalTime.now().format(fmt))));
        t.setCycleCount(Timeline.INDEFINITE);
        t.play();
    }

    private void swap(String fxmlPath, String statusMsg) {
        System.out.println("[Shell] swap() -> " + fxmlPath);
        try {
            java.net.URL url = getClass().getResource(fxmlPath);
            System.out.println("[Shell]   resolved URL = " + url);
            if (url == null) {
                showErrorInCenter("FXML not found on classpath: " + fxmlPath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(url);
            Parent view = loader.load();
            System.out.println("[Shell]   loaded view: " + view);

            Object controller = loader.getController();
            System.out.println("[Shell]   controller: " + controller);

            if (controller instanceof UserAware) {
                ((UserAware) controller).setCurrentUser(currentUser);
                System.out.println("[Shell]   setCurrentUser called");
            }
            if (controller instanceof ShellAware) {
                ((ShellAware) controller).setShell(this);
                System.out.println("[Shell]   setShell called");
            }

            contentArea.getChildren().setAll(view);
            System.out.println("[Shell]   center swapped, children=" + contentArea.getChildren().size());
            statusLabel.setText(statusMsg);

        } catch (Throwable e) {
            System.out.println("[Shell]   SWAP FAILED: " + e);
            e.printStackTrace();
            showErrorInCenter("Failed to load " + fxmlPath + "\n\n" + shortTrace(e));
        }
    }

    private void showErrorInCenter(String message) {
        Label l = new Label(message);
        l.setWrapText(true);
        l.setStyle("-fx-text-fill:red; -fx-font-family:monospace; -fx-padding:20;");
        contentArea.getChildren().setAll(l);
        statusLabel.setText("Navigation error");
    }

    private String shortTrace(Throwable e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String s = sw.toString();
        return s.length() > 800 ? s.substring(0, 800) + "..." : s;
    }

    @FXML private void showSell()   { swap("/view/PosView.fxml",    "Point of Sale"); }
    @FXML private void showStock()  { swap("/view/StockView.fxml",  "Stock Levels"); }
    @FXML private void showSync()   { swap("/view/SyncView.fxml",   "Sync with Head Office"); }
    @FXML private void showProfile(){ swap("/view/ProfileView.fxml","Profile"); }

    @FXML
    private void openBackOffice() {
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