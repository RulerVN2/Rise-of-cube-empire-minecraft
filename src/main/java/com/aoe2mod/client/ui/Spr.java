package com.aoe2mod.client.ui;

import com.aoe2mod.Aoe2Mod;
import net.minecraft.resources.ResourceLocation;

/** Một ảnh giao diện trong textures/gui/ui (sinh bởi tools/slice_ui_2a.py): tên tệp và kích thước px. */
public record Spr(String name, int w, int h) {
    public ResourceLocation rl() {
        return new ResourceLocation(Aoe2Mod.MODID, "textures/gui/ui/" + name + ".png");
    }
}
