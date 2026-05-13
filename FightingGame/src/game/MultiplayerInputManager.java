package game;

import java.util.HashMap;
import java.util.Map;

import javafx.scene.input.KeyCode;
import utils.KeyBinds;

public class MultiplayerInputManager {
    
    private int localPlayerId;
    // the local player functionality is retained, we just
    // map it to its WASD equivalent 
    
    // player ID -> (Standard Input Key -> Target Player Key)
    private Map<Integer, Map<KeyCode, KeyCode>> playerKeyMappings;
    
    public MultiplayerInputManager(int localPlayerId) {
        this.localPlayerId = localPlayerId;
        this.playerKeyMappings = new HashMap<>();
        initializeMappings();
    }
    
    private void initializeMappings() {
        // all local clients use WASD and FGH for their controls in multiplayer.
        // map these standard inputs to the specific keycodes that the game engine 
        // expects for the assigned player.
        
        // player 1 mapping (WASD/FGH -> Player 1 Keys)
        Map<KeyCode, KeyCode> p1Map = new HashMap<>();
        p1Map.put(KeyCode.A, KeyBinds.P1_MOVE_LEFT);
        p1Map.put(KeyCode.D, KeyBinds.P1_MOVE_RIGHT);
        p1Map.put(KeyCode.F, KeyBinds.P1_BASIC);
        p1Map.put(KeyCode.G, KeyBinds.P1_HEAVY);
        p1Map.put(KeyCode.H, KeyBinds.P1_BLOCK);
        playerKeyMappings.put(1, p1Map);
        
        // player 2 mapping (WASD/FGH -> Player 2 Keys)
        Map<KeyCode, KeyCode> p2Map = new HashMap<>();
        p2Map.put(KeyCode.A, KeyBinds.P2_MOVE_LEFT);
        p2Map.put(KeyCode.D, KeyBinds.P2_MOVE_RIGHT);
        p2Map.put(KeyCode.F, KeyBinds.P2_BASIC);
        p2Map.put(KeyCode.G, KeyBinds.P2_HEAVY);
        p2Map.put(KeyCode.H, KeyBinds.P2_BLOCK);
        playerKeyMappings.put(2, p2Map);
        
        // player 3 mapping (WASD/FGH -> Player 3 Keys)
        Map<KeyCode, KeyCode> p3Map = new HashMap<>();
        p3Map.put(KeyCode.A, KeyBinds.P3_MOVE_LEFT);
        p3Map.put(KeyCode.D, KeyBinds.P3_MOVE_RIGHT);
        p3Map.put(KeyCode.F, KeyBinds.P3_BASIC);
        p3Map.put(KeyCode.G, KeyBinds.P3_HEAVY);
        p3Map.put(KeyCode.H, KeyBinds.P3_BLOCK);
        playerKeyMappings.put(3, p3Map);

        // player 4 mapping (WASD/FGH -> Player 4 Keys)
        Map<KeyCode, KeyCode> p4Map = new HashMap<>();
        p4Map.put(KeyCode.A, KeyBinds.P4_MOVE_LEFT);
        p4Map.put(KeyCode.D, KeyBinds.P4_MOVE_RIGHT);
        p4Map.put(KeyCode.F, KeyBinds.P4_BASIC);
        p4Map.put(KeyCode.G, KeyBinds.P4_HEAVY);
        p4Map.put(KeyCode.H, KeyBinds.P4_BLOCK);
        playerKeyMappings.put(4, p4Map);
    }
    
    public KeyCode translateLocalKey(KeyCode input) {
        Map<KeyCode, KeyCode> mapping = playerKeyMappings.get(localPlayerId);
        if (mapping != null && mapping.containsKey(input)) {
            return mapping.get(input);
        }
        return null; // Return null if the key is not part of the standard multiplayer controls
    }

    public int getLocalPlayerId() {
        return localPlayerId;
    }
    
    public void setLocalPlayerId(int localPlayerId) {
        this.localPlayerId = localPlayerId;
    }
}
