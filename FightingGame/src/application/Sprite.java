package application;
/*************************************************************************************************************************
*
* CMSC 22 Object-Oriented Programming
* Week 08 Exercise - GUI II
* 
* 
* @author Lawrence Joel J. Macatangay
* @created_date Nov. 20, 2024
*
*************************************************************************************************************************/

import javafx.scene.image.Image;
import javafx.scene.canvas.GraphicsContext;

public class Sprite {
	protected Image img;
	protected double xPos, yPos; // current x and y position
	protected int dx, dy; // movement speed
	protected double width; 
	protected double height;

    public Sprite(double xPos, double yPos, String filePath){
		this.xPos = xPos;
		this.yPos = yPos;
		this.loadImage(filePath);
	}

	private void setSize(){
		this.width = this.img.getWidth();
        this.height = this.img.getHeight();
	}

	protected void loadImage(String filePath){
		try{
			this.img = new Image(getClass().getResource(filePath).toExternalForm());;
	        this.setSize();
		} catch(Exception e)	{
			e.printStackTrace();
		}
	}
	
	// RENDER IMAGE
	public void render(GraphicsContext gc){
        gc.drawImage(this.img, this.xPos, this.yPos);
    }

	// SETTERS
	public Image getImage(){
		return this.img;
	}

	public double getXPos(){
		return this.xPos;
	}

	public double getYPos(){
		return this.yPos;
	}
	
	public int getDX(){
		return this.dx;
	}
	public int getDY(){
		return this.dy;
	}
	
	public double getWidth() {
		return this.width;
	}

	public double getHeight() {
		return this.height;
	}
	
	// GETTERS
	public void setXPos(int xPos){
		this.xPos = xPos;
	}

	public void setYPos(int yPos){
		this.yPos = yPos;
	}
	
	public void setDX(int dx){
		this.dx = dx;
	}
	
	public void setDY(int dy){
		this.dy = dy;
	}
}
