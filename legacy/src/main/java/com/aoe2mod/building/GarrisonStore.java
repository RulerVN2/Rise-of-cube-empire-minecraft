package com.aoe2mod.building;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

/**
 * Storage of garrisoned soldiers (building or ram). Each soldier inside is a CompoundTag (all entity data, with "id" and "aoe2_max" = max health),
 * while the real entity is removed from the world; releasing rebuilds it from NBT (same UUID, health, owner, upgrades).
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
