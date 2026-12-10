package com.ndaganiAgro.view;

import com.ndaganiAgro.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ProfileController implements UserAware, ShellAware {

    @FXML private Label usernameLabel, roleLabel, userIdLabel;

    private User currentUser;
    private DashboardNavigationController shell;

    @Override
    public void setCurrentUser(User user) {
        this.currentUser = user;
        usernameLabel.setText("Username: " + user.getUsername());
        roleLabel.setText("Role: " + user.getRole());
        userIdLabel.setText("User ID: " + user.getUserId());
    }

    @Override
    public void setShell(DashboardNavigationController shell) { this.shell = shell; }
}