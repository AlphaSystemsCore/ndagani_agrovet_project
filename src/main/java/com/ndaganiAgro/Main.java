package com.ndaganiAgro;

import javax.sound.midi.SysexMessage;

import  com.ndaganiAgro.DAO.DBSetup;
import com.ndaganiAgro.Utils.PasswordHandler;
import  com.ndaganiAgro.DAO.UserDao;
import com.ndaganiAgro.Model.Role;
import com.ndaganiAgro.Model.User;
import javafx.fxml.FXMLLoader;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class Main extend Application {
    public static void main(String [] args){
        System.out.println("Program started");
        

    }
    @Override 
    public  void start(Stage stage){
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/view/DashboardNavigaion.fxml")
        );
    }
    
    
}
