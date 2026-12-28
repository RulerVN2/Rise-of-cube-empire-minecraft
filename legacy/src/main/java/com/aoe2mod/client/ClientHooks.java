package com.aoe2mod.client;

import net.minecraft.client.Minecraft;

/** Bridge from packets to client screens (separate so the server doesn't load Minecraft client classes). */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openVillagerMenu(int entityId, int profession, boolean hasFarm) {
        Minecraft.getInstance().setScreen(new VillagerOrderScreen(entityId, profession, hasFarm));
    }

    public static void openUnitMenu(int entityId, String unitId, int command, int stance, int groupCount) {
        Minecraft.getInstance().setScreen(new UnitOrderScreen(entityId, unitId, command, stance, groupCount));
    }

    /** Receive diplomacy state: refresh the open panel, or open it if the server asks. */
    public static void diplomacy(boolean open, boolean hasMarket, int tributeFee, java.util.List<com.aoe2mod.network.ModNetwork.DipRow> rows) {
        ClientDiplomacy.set(hasMarket, tributeFee, rows);
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof DiplomacyScreen ds) ds.refresh();
        else if (open) mc.setScreen(new DiplomacyScreen(mc.screen));
    }

    public static void openCivScreen(String current, int color) {
        Minecraft.getInstance().setScreen(new CivSelectScreen(current, color));
    }

    /** Open the training panel, or refresh it if already open for that Town Center. */
    public static void openTrainMenu(net.minecraft.core.BlockPos pos, String kind, int progress, java.util.List<String> queue, boolean open,
                                     net.minecraft.core.BlockPos rally) {
        Minecraft mc = Minecraft.getInstance();
        if (RtsCamera.active && mc.screen instanceof CommandScreen cs) {
            // RTS camera: the training panel sits right on the bottom bar (no separate window)
            if (open) {
                CommandScreen.clearSelection();                 // selecting a building deselects soldiers (like an RTS)
                ClientBuilding.select(pos, kind, progress, queue, rally);
            } else if (pos.equals(ClientBuilding.pos)) {
                ClientBuilding.update(progress, queue, rally);
            }
            cs.onBuildingChanged();
            return;
        }
        RtsRally.update(pos, rally);
        if (mc.screen instanceof TrainScreen ts && ts.pos().equals(pos)) ts.update(progress, queue, rally);
        else if (open) {
            if (RtsCamera.active) {
                CommandScreen.clearSelection();                 // selecting a building deselects soldiers (like an RTS)
                RtsRally.select(pos, rally);
            }
            mc.setScreen(new TrainScreen(pos, kind, progress, queue, rally));
        }
    }
}
