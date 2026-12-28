package com.aoe2mod.client.campaign;

/** The campaign level being played (set on Start, cleared on leaving the world). Client only. */
public final class CampaignSession {
    private CampaignSession() {}

    public static CampaignData campaign;
    public static CampaignData.Level level;
    public static int difficulty = 1;

    public static boolean active() { return campaign != null && level != null; }

    public static void clear() { campaign = null; level = null; }
}
