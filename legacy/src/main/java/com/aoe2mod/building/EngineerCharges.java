package com.aoe2mod.building;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.block.OwnedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** War Engineer (Chinese) explosive charge: a 4-second fuse then explodes for 15% of the building's max health. Each building takes only one charge at a time. */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public final class EngineerCharges {
    public static final int FUSE_TICKS = 80;
    public static final float DAMAGE_FRACTION = 0.15F;

    private static final class Charge {
        final ResourceKey<Level> dim;
        final BlockPos core;
        final UUID owner;
        int ticks = FUSE_TICKS;

        Charge(ResourceKey<Level> dim, BlockPos core, UUID owner) { this.dim = dim; this.core = core; this.owner = owner; }
    }

    private static final Map<String, Charge> CHARGES = new HashMap<>();

    private EngineerCharges() {}

    private static String key(ServerLevel level, BlockPos core) { return level.dimension().location() + "|" + core.asLong(); }

    public static boolean has(ServerLevel level, BlockPos core) { return CHARGES.containsKey(key(level, core)); }

    /** Place one charge; false if the building already has one. */
    public static boolean place(ServerLevel level, BlockPos core, UUID owner) {
        String k = key(level, core);
        if (CHARGES.containsKey(k)) return false;
        CHARGES.put(k, new Charge(level.dimension(), core, owner));
        level.playSound(null, core, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        return true;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || CHARGES.isEmpty()) return;
        List<String> done = new ArrayList<>();
        for (Map.Entry<String, Charge> en : CHARGES.entrySet()) {
            Charge c = en.getValue();
            ServerLevel level = event.getServer().getLevel(c.dim);
            if (level == null) { done.add(en.getKey()); continue; }
            OwnedBlockEntity be = BuildingHealth.at(level, c.core);
            if (be == null) { done.add(en.getKey()); continue; }                 // building gone
            var box = be.hitbox();
            double x = box != null ? box.getCenter().x : c.core.getX() + 0.5D, z = box != null ? box.getCenter().z : c.core.getZ() + 0.5D;
            double y = box != null ? box.minY + 1.2D : c.core.getY() + 1.2D;
            if (c.ticks % 4 == 0) level.sendParticles(ParticleTypes.SMOKE, x, y, z, 2, 0.4D, 0.2D, 0.4D, 0.01D);
            if (c.ticks % 20 == 0) level.sendParticles(ParticleTypes.FLAME, x, y, z, 3, 0.3D, 0.1D, 0.3D, 0.01D);
            if (--c.ticks > 0) continue;
            level.playSound(null, c.core, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.4F, 0.9F);
            level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 3, 0.8D, 0.5D, 0.8D, 0.0D);
            BuildingHealth.damage(level, be, be.getMaxHp() * DAMAGE_FRACTION, c.owner, null, BuildingHealth.Hit.SIEGE);
            done.add(en.getKey());
        }
        for (String k : done) CHARGES.remove(k);
    }
}
