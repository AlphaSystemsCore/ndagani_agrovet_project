package com.ndaganiAgro.controller;

import com.ndaganiAgro.Model.Role;
import com.ndaganiAgro.Model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class DashboardNavigationController {

    @FXML
    private Button profileBtn, dashboardBtn, sellBtn, viewStockLevelBtn, synchronizeBtn;

    private User currentUser;

    public void setCurrentUser(User user) {
        this.currentUser = user;

        boolean isAdmin = user.getRole() == Role.ADMIN;
        viewStockLevelBtn.setVisible(isAdmin);
        viewStockLevelBtn.setManaged(isAdmin);
    }
}
