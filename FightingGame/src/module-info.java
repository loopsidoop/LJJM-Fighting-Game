module FightingGame {
	requires javafx.base;
	requires javafx.graphics;
	requires javafx.controls;
	
	requires javafx.media;
	
	opens main to javafx.graphics;
	opens game to javafx.graphics;
	
}
