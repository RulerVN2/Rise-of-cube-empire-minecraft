package com.aoe2mod.client.campaign;

import com.aoe2mod.game.ScenarioData;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Comparator;
import java.util.concurrent.CompletableFuture;

/**
 * Start a campaign level: copy the level world into saves (a fresh copy every time, so "Retry" always starts over),
 * write the difficulty to aoe2_scenario.json and the marker aoe2_campaign.json (the server seats you and starts the match), then open the world.
 */
public final class CampaignLauncher {
    private CampaignLauncher() {}

    public static volatile boolean busy;
    public static volatile String error = "";

    public static String folderOf(CampaignData c, CampaignData.Level l) {
        return "roce_" + c.id + "_" + l.id;
    }

    /** Copy + open. `after` runs on the main thread on error (so the calling screen updates). */
    public static void launch(Minecraft mc, CampaignData c, CampaignData.Level l, int difficulty, Runnable onError) {
        if (busy) return;
        Path src = c.dir.resolve(l.world).normalize();
        if (!src.startsWith(c.dir.normalize()) || !Files.isRegularFile(src.resolve("level.dat"))) {
            error = "missing";
            if (onError != null) onError.run();
            return;
        }
        Path saves = mc.gameDirectory.toPath().resolve("saves");
        String folder = folderOf(c, l);
        Path dst = saves.resolve(folder);
        busy = true;
        error = "";
        CompletableFuture.runAsync(() -> copyWorld(src, dst, l.name, c, l, difficulty)).whenComplete((v, err) -> mc.execute(() -> {
            busy = false;
            if (err != null) {
                com.mojang.logging.LogUtils.getLogger().warn("[aoe2] could not copy the campaign level: {}", err.toString());
                error = "copy";
                if (onError != null) onError.run();
                return;
            }
            CampaignSession.campaign = c;
            CampaignSession.level = l;
            CampaignSession.difficulty = difficulty;
            open(mc, folder);
        }));
    }

    private static void copyWorld(Path src, Path dst, String display, CampaignData c, CampaignData.Level l, int difficulty) {
        try {
            deleteTree(dst);
            Files.walkFileTree(src, new SimpleFileVisitor<>() {
                @Override public FileVisitResult preVisitDirectory(Path d, BasicFileAttributes a) throws IOException {
                    Files.createDirectories(dst.resolve(src.relativize(d).toString()));
                    return FileVisitResult.CONTINUE;
                }
                @Override public FileVisitResult visitFile(Path f, BasicFileAttributes a) throws IOException {
                    if (f.getFileName().toString().equals("session.lock")) return FileVisitResult.CONTINUE;
                    Files.copy(f, dst.resolve(src.relativize(f).toString()), StandardCopyOption.REPLACE_EXISTING);
                    return FileVisitResult.CONTINUE;
                }
            });
            for (String sub : new String[]{"playerdata", "stats", "advancements"}) deleteTree(dst.resolve(sub));
            Path data = dst.resolve("data");
            if (Files.isDirectory(data)) {
                try (var st = Files.list(data)) {
                    for (Path f : (Iterable<Path>) st::iterator) if (f.getFileName().toString().startsWith("aoe2_")) Files.deleteIfExists(f);
                }
            }
            java.io.File lvl = dst.resolve("level.dat").toFile();
            net.minecraft.nbt.CompoundTag root = net.minecraft.nbt.NbtIo.readCompressed(lvl);
            root.getCompound("Data").putString("LevelName", display);
            root.getCompound("Data").remove("Player");
            net.minecraft.nbt.NbtIo.writeCompressed(root, lvl);
            Files.deleteIfExists(dst.resolve("level.dat_old"));
            Path sj = dst.resolve(ScenarioData.FILE);
            if (Files.isRegularFile(sj)) {
                JsonObject o = JsonParser.parseString(Files.readString(sj)).getAsJsonObject();
                o.addProperty("difficulty", Math.max(0, Math.min(2, difficulty)));
                Files.writeString(sj, o.toString());
            }
            JsonObject mk = new JsonObject();
            mk.addProperty("campaign", c.id);
            mk.addProperty("level", l.id);
            Files.writeString(dst.resolve(ScenarioData.CAMPAIGN_MARKER), mk.toString());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void deleteTree(Path p) throws IOException {
        if (!Files.exists(p)) return;
        try (var st = Files.walk(p)) {
            for (Path f : (Iterable<Path>) st.sorted(Comparator.reverseOrder())::iterator) Files.deleteIfExists(f);
        }
    }

    /** Open the copied world; if the API can't be called go to the world list. */
    private static void open(Minecraft mc, String folder) {
        try {
            var flows = mc.createWorldOpenFlows();
            for (String name : new String[]{"openWorld", "checkForBackupAndLoad"}) {
                try {
                    java.lang.reflect.Method m = flows.getClass().getMethod(name, String.class, Runnable.class);
                    m.invoke(flows, folder, (Runnable) () -> mc.setScreen(new TitleScreen()));
                    return;
                } catch (NoSuchMethodException ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        mc.setScreen(new net.minecraft.client.gui.screens.worldselection.SelectWorldScreen(new TitleScreen()));
    }

    /** Leave the current world (like Save and Quit) then run `then` on the title screen. */
    public static void leaveWorld(Minecraft mc, Runnable then) {
        if (mc.level != null) {
            boolean local = mc.isLocalServer();
            mc.level.disconnect();
            if (local) mc.clearLevel(new GenericDirtMessageScreen(Component.translatable("menu.savingLevel")));
            else mc.clearLevel();
        }
        CampaignSession.clear();
        then.run();
    }
}
