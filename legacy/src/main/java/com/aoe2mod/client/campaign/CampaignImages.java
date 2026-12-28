package com.aoe2mod.client.campaign;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** The campaign's own images (banner, map, preview) loaded from PNG files in the campaign folder. */
public final class CampaignImages {
    private CampaignImages() {}

    public record Img(ResourceLocation rl, int w, int h) {}

    private static final Map<Path, Img> CACHE = new HashMap<>();
    private static final Img NONE = new Img(null, 0, 0);

    /** null if no file or read error. Call on the main thread (registers a texture). */
    public static Img get(Path file) {
        if (file == null) return null;
        Img c = CACHE.get(file);
        if (c == null) {
            c = load(file);
            CACHE.put(file, c);
        }
        return c == NONE ? null : c;
    }

    private static Img load(Path file) {
        try {
            if (!Files.isRegularFile(file)) return NONE;
            try (InputStream in = Files.newInputStream(file)) {
                NativeImage img = NativeImage.read(in);
                DynamicTexture tex = new DynamicTexture(img);
                ResourceLocation rl = Minecraft.getInstance().getTextureManager().register("aoe2_campaign_img", tex);
                return new Img(rl, img.getWidth(), img.getHeight());
            }
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("[aoe2] could not read image {}: {}", file, e.toString());
            return NONE;
        }
    }

    public static Path resolve(CampaignData c, String rel) {
        if (rel == null || rel.isEmpty() || rel.contains("..")) return null;
        return c.dir.resolve(rel);
    }
}
