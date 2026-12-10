package com.ndaganiAgro.controller;

import java.io.IOException;

import com.ndaganiAgro.Model.*;
import com.ndaganiAgro.Services.UserService;
import com.ndaganiAgro.controller.DashboardController;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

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
    private void logInUser(){
        UserService userService = new UserService();
    
      
        try{
            int userId = userService.loginUser(usernameText.getText(), passwordField.getText(), Role.valueOf(roleComboBox.getValue().toString()));
            if(userId == 0){
                Alert alert = new Alert(AlertType.WARNING);
                alert.setContentText("Username or password is invalide!");
                alert.setHeaderText("Invalid credentials");
                alert.showAndWait();
            }else{
                        try {
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
                            Parent root = loader.load();

                            DashboardNavigationController controller = loader.getController();
                            controller.setCurrentUser(user);

                            Stage stage = (Stage) usernameText.getScene().getWindow();
                            stage.setScene(new Scene(root));
                            stage.setTitle("Ndagani Agrovet - Dashboard");
                            stage.centerOnScreen();
                            stage.show();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                
        }
    }catch(Exception e){
            Alert alert = new Alert(AlertType.ERROR);
            alert.setContentText("An Error occured: " + e.getMessage());
            alert.showAndWait();
        }
        


    }

}
