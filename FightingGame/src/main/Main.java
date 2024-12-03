package main;

import application.Menu;
	
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;

// MAIN MENU
public class Main extends Application {

	public static void main(String[] args) {
        launch(args);
    }
	// THIS IS IT GUMAGANA NA fuck you no fuck you
    @Override
    public void start(Stage stage){
        Menu menu = new Menu(stage, false);
        menu.setStage(stage);
    }	
}
