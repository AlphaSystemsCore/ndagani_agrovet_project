package com.ndaganiAgro.controller;

import com.ndaganiAgro.Model.Role;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LogInController {
    @FXML private ComboBox roleComboBox;
    @FXML  private TextField usernameText;
    @FXML private PasswordField passwordField;

    @FXML
    public void initialize() {
        roleComboBox.getItems().setAll(Role.values());
        roleComboBox.setValue(Role.CASHIER);
    }

    private void saveUser() {
        Role selectedRole = Role.valueOf(roleComboBox.getValue().toString());
        
    }


    @FXML 
    public  void clearForm(){

    }
    @FXML 
    public void logInUser(){

    }

}
