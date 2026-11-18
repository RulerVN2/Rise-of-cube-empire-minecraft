package com.aoe2mod.client.campaign;

/** Màn chiến dịch đang chơi (đặt khi bấm Bắt đầu, xóa khi thoát thế giới). Chỉ ở client. */
public final class CampaignSession {
    private CampaignSession() {}

    public static CampaignData campaign;
    public static CampaignData.Level level;
    public static int difficulty = 1;

    public static boolean active() { return campaign != null && level != null; }

    public static void clear() { campaign = null; level = null; }
}
