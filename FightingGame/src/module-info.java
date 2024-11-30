module FightingGame {
	requires javafx.base;
	requires javafx.graphics;
	requires javafx.controls;
	
	requires javafx.media;
	
	opens application to javafx.graphics;
	opens main to javafx.graphics;
	
}
