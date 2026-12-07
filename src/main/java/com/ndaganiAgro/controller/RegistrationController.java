package com.ndaganiAgro.controller;

import  javafx.fxml.FXML;
import  javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import  java.sql.SQLException;


import  com.ndaganiAgro.Services.UserService;


public class RegistrationController {
    @FXML private Button cancelBtn, registrationBtn;
    @FXML private TextField usernameText;
    @FXML  private PasswordField passwordField;
    
    @FXML 
    private void  clearForm(){
        usernameText.clear();
        passwordField.clear();
    }
    @FXML 
    private void registerUser(){
        if(usernameText.getText().isBlank() || passwordField.getText().isBlank()){
            Alert alert = new Alert(AlertType.WARNING);
            alert.setContentText("Please enter the username!");
            alert.showAndWait();
        }else{
            UserService userService = new UserService();
         
                Boolean isCreated = userService.registerUser(usernameText.getText(), passwordField.getText());
                if (isCreated){
                    Alert alert = new Alert(AlertType.INFORMATION);
                    alert.setContentText("User Registered successfully");
                }else{
                    Alert alert = new Alert(AlertType.WARNING);
                    alert.setContentText("user already exist!");
                    alert.showAndWait();

                }

            
            
            
        }
    }
    
}
