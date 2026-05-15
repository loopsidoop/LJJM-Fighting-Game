package utils;

import javafx.scene.input.KeyCode;
import java.util.List;

public class KeyBinds {
	public static final KeyCode P1_JUMP = KeyCode.W;
	public static final KeyCode P1_MOVE_LEFT = KeyCode.A;
	public static final KeyCode P1_MOVE_RIGHT = KeyCode.D;
	public static final KeyCode P1_BASIC= KeyCode.F;
	public static final KeyCode P1_HEAVY = KeyCode.G;
	public static final KeyCode P1_BLOCK = KeyCode.H;
	
	public static final KeyCode P2_JUMP = KeyCode.UP;
	public static final KeyCode P2_MOVE_LEFT = KeyCode.LEFT;
	public static final KeyCode P2_MOVE_RIGHT = KeyCode.RIGHT;
	public static final KeyCode P2_BASIC= KeyCode.NUMPAD1;
	public static final KeyCode P2_HEAVY = KeyCode.NUMPAD2;
	public static final KeyCode P2_BLOCK = KeyCode.NUMPAD3;



	public static final List<KeyCode> P1_KEYS = List.of(P1_JUMP, P1_MOVE_LEFT, P1_MOVE_RIGHT, P1_BASIC, P1_HEAVY, P1_BLOCK);
	public static final List<KeyCode> P2_KEYS = List.of(P2_JUMP, P2_MOVE_LEFT, P2_MOVE_RIGHT, P2_BASIC, P2_HEAVY, P2_BLOCK);

}
