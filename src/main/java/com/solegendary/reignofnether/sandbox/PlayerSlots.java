package com.solegendary.reignofnether.sandbox;

import com.solegendary.reignofnether.scenario.ScenarioRole;
import com.solegendary.reignofnether.scenario.ScenarioUtils;

/**
 * ROCE: who a sandbox author places things for: nobody (neutral), Player 1 (the author) or Player 2 to 8. The numbers
 * are the scenario roles, so what is placed this way is ready for a scenario match. Player 2 to 8 own things under
 * their role's name and behave as the sandbox's old "Enemy" did.
 */
public final class PlayerSlots {
    public static final int NEUTRAL = -1, AUTHOR = 0, COUNT = 8;

    private PlayerSlots() {}

    public static String roleName(boolean client, int slot) {
        ScenarioRole role = ScenarioUtils.getScenarioRole(client, slot);
        return role == null ? "Player " + (slot + 1) : role.name;
    }

    /** the owner name under which a slot's things are held */
    public static String owner(boolean client, int slot, String author) {
        return slot < 0 ? "" : slot == AUTHOR ? author : roleName(client, slot);
    }

    /** 1 to 7 for the name of another player's slot, else -1 */
    public static int npcSlot(boolean client, String owner) {
        for (int i = 1; i < COUNT; i++)
            if (roleName(client, i).equals(owner)) return i;
        return NEUTRAL;
    }

    /** a side no person is playing in the sandbox */
    public static boolean isNpc(boolean client, String owner) {
        return "Enemy".equals(owner) || npcSlot(client, owner) > 0;
    }

    /** server: the scenario role of something that now belongs to this owner */
    public static int roleFor(String owner) {
        return SandboxServer.isSandboxPlayer(owner) ? AUTHOR : npcSlot(false, owner);
    }
}
