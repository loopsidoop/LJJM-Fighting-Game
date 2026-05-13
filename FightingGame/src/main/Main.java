	/***********************************************************
	 *  This program is a fighting game where two users can choose their fighter 
	 *  from two playable characters each with their specific basic & heavy attack.
	 *  The users can control the movement of their character left, right and dash.
	 *  The player who wins best of three rounds wins the game.
	 *  There is also a maximum of 2 minutes, if there are no winners, it is a tie.
	 *
	 *  @author Lascano, Jana Mei Clarice M.
	 *  @author Macatangay, Lawrence Joel J.
	 *  @created_date 2024-12-1 12:00pm
	 *
	 ***********************************************************/

package main;

import javafx.application.Application;
import javafx.stage.Stage;
import ui.Menu;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;

public class Main extends Application {

	public static void main(String[] args) {
        launch(args);
    }
	
    @Override
    public void start(Stage stage){
        Menu menu = new Menu(stage, false);
        menu.setStage(stage);
    }	

    @Override
    public void stop() throws Exception {
        game.NetworkManager.shutdown();
        super.stop();
        System.exit(0);
    }
}
