/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package segundoparcial;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 *
 * @author Franco
 */
public class SegundoParcial extends Application{

    
    @Override
    public void start(Stage stage) throws Exception{
        Parent root = FXMLLoader.load(getClass().getResource("/views/MainView.fxml"));
        
        Scene scene = new Scene(root);
        
        stage.setTitle("Segundo parcial");
        
        stage.setScene(scene);
        
        stage.show();
        
    }
    public static void main(String[] args) {
        
        Application.launch(args);
        
    }
    
}
