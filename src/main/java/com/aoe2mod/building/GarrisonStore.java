package com.aoe2mod.building;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/**
 * Kho lính đồn trú (công trình hoặc xe ram). Mỗi lính đang ở trong là một CompoundTag (toàn bộ dữ liệu thực thể, kèm "id" và "aoe2_max" = máu tối đa),
 * còn thực thể thật đã bị gỡ khỏi thế giới; thả ra thì dựng lại từ NBT (giữ nguyên UUID, máu, chủ, nâng cấp).
 */
public final class GarrisonStore {
    public static final String KEY = "Garrison";

    private final List<CompoundTag> units = new ArrayList<>();

    public int size() { return units.size(); }

    public boolean isEmpty() { return units.isEmpty(); }

    public List<CompoundTag> list() { return units; }

    public void save(CompoundTag tag) {
        if (units.isEmpty()) return;
        ListTag l = new ListTag();
        l.addAll(units);
        tag.put(KEY, l);
    }

    public void load(CompoundTag tag) {
        units.clear();
        for (Tag t : tag.getList(KEY, 10)) units.add((CompoundTag) t);
    }
}
