package com.ndaganiAgro.controller;

package com.ndaganiAgro.Controller;

import com.ndaganiAgro.Model.Role;
import com.ndaganiAgro.Model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

public class DashboardController {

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
