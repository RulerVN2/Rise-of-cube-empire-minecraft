package com.aoe2mod.client;

import com.aoe2mod.network.ModNetwork.DipRow;

import java.util.ArrayList;
import java.util.List;

/** The player's own diplomacy state (sent by the server): whether a Market exists, tribute fee, relations with others. */
public final class ClientDiplomacy {
    public static boolean hasMarket;
    public static int tributeFee = 30;
    public static List<DipRow> rows = new ArrayList<>();

    private ClientDiplomacy() {}

    public static void set(boolean market, int fee, List<DipRow> r) { hasMarket = market; tributeFee = fee; rows = new ArrayList<>(r); }
}
