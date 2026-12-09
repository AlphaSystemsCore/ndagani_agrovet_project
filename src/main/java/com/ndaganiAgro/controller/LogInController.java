package com.ndaganiAgro.controller;

import com.ndaganiAgro.Model.Role;
import com.ndaganiAgro.Services.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LogInController {
    @FXML private ComboBox roleComboBox;
    @FXML  private TextField usernameText;
    @FXML private PasswordField passwordField;
    @FXML  private Button clearBtn, loginBtn;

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
        UserService userService = new UserService();
        try{
            int userId = userService.loginUser(usernameText.getText(), passwordField.getText(), Role.valueOf(roleComboBox.getValue().toString()));
            if(userId == 0){
                Alert alert = new Alert(AlertType.WARNING);
                alert.setContentText("Username or password is invalide!");
                alert.setHeaderText("Invalid credentials");
            }else{
                // to the main navigator
            }

        }catch(Exception e){
            Alert alert = new Alert(AlertType.ERROR);
            alert.setContentText("An Error occured:" + e.getMessage());
        }
        


    }

}
