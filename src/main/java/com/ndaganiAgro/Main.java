package com.ndaganiAgro;

import  com.ndaganiAgro.DAO.DBSetup;
import com.ndaganiAgro.Utils.PasswordHandler;
import  com.ndaganiAgro.DAO.UserDao;
import javafx.fxml.FXMLLoader;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class Main extends Application {
   
    @Override 
    public  void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/view/DashboardNavigation.fxml")
        );
    Scene scene = new Scene(loader.load(), 600, 700);
    stage.setScene(scene);
    stage.setTitle("Agrovet System");
    stage.show();
    }

     public static void main(String [] args){
        System.out.println("Program started");
        launch(args);
    
    }
}

