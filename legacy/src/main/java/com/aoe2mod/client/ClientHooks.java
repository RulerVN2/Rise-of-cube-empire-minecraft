package com.aoe2mod.client;

import net.minecraft.client.Minecraft;

/** Cầu nối từ gói tin sang màn hình client (tách riêng để server không nạp class Minecraft client). */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openVillagerMenu(int entityId, int profession, boolean hasFarm) {
        Minecraft.getInstance().setScreen(new VillagerOrderScreen(entityId, profession, hasFarm));
    }

    public static void openUnitMenu(int entityId, String unitId, int command, int stance, int groupCount) {
        Minecraft.getInstance().setScreen(new UnitOrderScreen(entityId, unitId, command, stance, groupCount));
    }

    /** Nhận trạng thái ngoại giao: làm mới bảng đang mở, hoặc mở bảng nếu server yêu cầu. */
    public static void diplomacy(boolean open, boolean hasMarket, int tributeFee, java.util.List<com.aoe2mod.network.ModNetwork.DipRow> rows) {
        ClientDiplomacy.set(hasMarket, tributeFee, rows);
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof DiplomacyScreen ds) ds.refresh();
        else if (open) mc.setScreen(new DiplomacyScreen(mc.screen));
    }

    public static void openCivScreen(String current, int color) {
        Minecraft.getInstance().setScreen(new CivSelectScreen(current, color));
    }

    /** Mở bảng huấn luyện, hoặc làm mới nếu đang mở đúng Town Center đó. */
    public static void openTrainMenu(net.minecraft.core.BlockPos pos, String kind, int progress, java.util.List<String> queue, boolean open,
                                     net.minecraft.core.BlockPos rally) {
        Minecraft mc = Minecraft.getInstance();
        if (RtsCamera.active && mc.screen instanceof CommandScreen cs) {
            // camera RTS: bảng huấn luyện nằm ngay trên thanh dưới (không mở cửa sổ riêng)
            if (open) {
                CommandScreen.clearSelection();                 // chọn công trình thì bỏ chọn lính (như RTS)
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
                CommandScreen.clearSelection();                 // chọn công trình thì bỏ chọn lính (như RTS)
                RtsRally.select(pos, rally);
            }
            mc.setScreen(new TrainScreen(pos, kind, progress, queue, rally));
        }
    }
}
