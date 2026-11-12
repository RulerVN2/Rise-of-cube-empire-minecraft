package com.aoe2mod.client;

import com.aoe2mod.network.ModNetwork.DipRow;

import java.util.ArrayList;
import java.util.List;

/** Trạng thái ngoại giao của chính người chơi (server gửi): có Market không, phí tribute, quan hệ với người chơi khác. */
public final class ClientDiplomacy {
    public static boolean hasMarket;
    public static int tributeFee = 30;
    public static List<DipRow> rows = new ArrayList<>();

    private ClientDiplomacy() {}

    public static void set(boolean market, int fee, List<DipRow> r) { hasMarket = market; tributeFee = fee; rows = new ArrayList<>(r); }
}
