package com.ndaganiAgro.view;

import com.ndaganiAgro.model.Role;
import com.ndaganiAgro.model.User;
import com.ndaganiAgro.viewmodel.LoginViewModel;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LogInController {
    @FXML private ComboBox<Role> roleComboBox;
    @FXML private TextField usernameText;
    @FXML private PasswordField passwordField;
    @FXML private Button clearBtn, loginBtn;
    @FXML private Label statusLabel;

    private final LoginViewModel vm = new LoginViewModel();
    private Timeline lockCountdown;

    @FXML
    public void initialize() {
        roleComboBox.getItems().setAll(Role.values());
        roleComboBox.setValue(Role.CASHIER);
        // bind view <-> viewmodel
        usernameText.textProperty().bindBidirectional(vm.username);
        passwordField.textProperty().bindBidirectional(vm.password);
        roleComboBox.valueProperty().bindBidirectional(vm.role);
        loginBtn.disableProperty().bind(vm.loginDisabled);
        loginBtn.textProperty().bind(vm.loginButtonText);
        statusLabel.textProperty().bind(vm.status);
    }

    @FXML
    public void clearForm() {
        vm.username.set(""); vm.password.set("");
        vm.role.set(Role.CASHIER); vm.status.set("");
        usernameText.requestFocus();
    }

    @FXML
    private void logInUser() {
        User user = vm.attemptLogin();
        if (user == null) {
            passwordField.clear();
            passwordField.requestFocus();
            startLockoutIfNeeded();
            return;
        }
        openDashboard(user);
    }

    private void startLockoutIfNeeded() {
        if (!vm.status.get().startsWith("Too many failed attempts")) return;
        long seconds = parseSeconds(vm.status.get());
        lockButton(seconds);
    }
    private long parseSeconds(String msg) {
        try {
            String digits = msg.replaceAll("[^0-9]", "");
            return digits.isEmpty() ? 30 : Long.parseLong(digits);
        } catch (Exception e) { return 30; }
    }
    private void lockButton(long seconds) {
        vm.loginDisabled.set(true);
        final long[] left = { seconds };
        vm.loginButtonText.set("Locked (" + left[0] + "s)");
        if (lockCountdown != null) lockCountdown.stop();
        lockCountdown = new Timeline(new KeyFrame(Duration.seconds(1), ev -> {
            left[0]--;
            if (left[0] <= 0) {
                lockCountdown.stop();
                vm.loginDisabled.set(false);
                vm.loginButtonText.set("Login");
                vm.status.set("");
            } else {
                vm.loginButtonText.set("Locked (" + left[0] + "s)");
            }
        }));
        lockCountdown.setCycleCount(Timeline.INDEFINITE);
        lockCountdown.play();
    }

    private void openDashboard(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/DashboardNavigation.fxml"));
            Parent root = loader.load();
            DashboardNavigationController c = loader.getController();
            c.setCurrentUser(user);
            Stage stage = (Stage) usernameText.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Ndagani POS - " + user.getRole());
            stage.centerOnScreen();
        } catch (Exception e) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setHeaderText("Navigation error");
            a.setContentText(e.getMessage());
            a.showAndWait();
        }
    }
}