package utils;

import javafx.scene.input.KeyCode;
import java.util.List;

public class KeyBinds {
	public static final KeyCode P1_MOVE_LEFT = KeyCode.A;
	public static final KeyCode P1_MOVE_RIGHT = KeyCode.D;
	public static final KeyCode P1_BASIC= KeyCode.F;
	public static final KeyCode P1_HEAVY = KeyCode.G;
	public static final KeyCode P1_BLOCK = KeyCode.H;
	
	public static final KeyCode P2_MOVE_LEFT = KeyCode.LEFT;
	public static final KeyCode P2_MOVE_RIGHT = KeyCode.RIGHT;
	public static final KeyCode P2_BASIC= KeyCode.NUMPAD1;
	public static final KeyCode P2_HEAVY = KeyCode.NUMPAD2;
	public static final KeyCode P2_BLOCK = KeyCode.NUMPAD3;

	public static final KeyCode P3_MOVE_LEFT = KeyCode.J;
	public static final KeyCode P3_MOVE_RIGHT = KeyCode.L;
	public static final KeyCode P3_BASIC = KeyCode.I;
	public static final KeyCode P3_HEAVY = KeyCode.O;
	public static final KeyCode P3_BLOCK = KeyCode.P;

	public static final KeyCode P4_MOVE_LEFT = KeyCode.NUMPAD4;
	public static final KeyCode P4_MOVE_RIGHT = KeyCode.NUMPAD6;
	public static final KeyCode P4_BASIC = KeyCode.NUMPAD7;
	public static final KeyCode P4_HEAVY = KeyCode.NUMPAD8;
	public static final KeyCode P4_BLOCK = KeyCode.NUMPAD9;

	public static final List<KeyCode> P1_KEYS = List.of(P1_MOVE_LEFT, P1_MOVE_RIGHT, P1_BASIC, P1_HEAVY, P1_BLOCK);
	public static final List<KeyCode> P2_KEYS = List.of(P2_MOVE_LEFT, P2_MOVE_RIGHT, P2_BASIC, P2_HEAVY, P2_BLOCK);
	public static final List<KeyCode> P3_KEYS = List.of(P3_MOVE_LEFT, P3_MOVE_RIGHT, P3_BASIC, P3_HEAVY, P3_BLOCK);
	public static final List<KeyCode> P4_KEYS = List.of(P4_MOVE_LEFT, P4_MOVE_RIGHT, P4_BASIC, P4_HEAVY, P4_BLOCK);
}
