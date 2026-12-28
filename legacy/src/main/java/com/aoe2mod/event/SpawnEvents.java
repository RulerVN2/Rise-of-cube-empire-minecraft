package com.aoe2mod.event;

import com.aoe2mod.Aoe2Mod;
import com.aoe2mod.ModConfig;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Option to remove vanilla monsters (config disableVanillaMonsters). */
@Mod.EventBusSubscriber(modid = Aoe2Mod.MODID)
public class SpawnEvents {
    /** Don't let wild / vanilla livestock spawn around starting areas (starting sheep are placed by MapEvents). */
    private static boolean nearStart(MobSpawnEvent.FinalizeSpawn event) {
        var level = event.getLevel().getLevel();
        if (!(level.getChunkSource().getGenerator() instanceof com.aoe2mod.world.ArabiaChunkGenerator gen)) return false;
        com.aoe2mod.world.ArabiaLayout lay = gen.layout();
        double r = com.aoe2mod.world.ArabiaLayout.BLEND_R + 6;
        for (int i = 0; i < lay.players; i++) {
            double dx = event.getX() - lay.startX(i), dz = event.getZ() - lay.startZ(i);
            if (dx * dx + dz * dz < r * r) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onAnimalSpawn(MobSpawnEvent.FinalizeSpawn event) {
        Mob mob = event.getEntity();
        boolean animal = mob instanceof net.minecraft.world.entity.animal.Animal || mob instanceof com.aoe2mod.entity.WildGameEntity;
        if (!animal) return;
        MobSpawnType type = event.getSpawnType();
        if ((type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION) && nearStart(event)) event.setSpawnCancelled(true);
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!ModConfig.DISABLE_VANILLA_MONSTERS.get()) return;
        Mob mob = event.getEntity();
        if (mob.getType().getCategory() != MobCategory.MONSTER) return;
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (key == null || !"minecraft".equals(key.getNamespace())) return;
        MobSpawnType type = event.getSpawnType();
        if (type == MobSpawnType.NATURAL || type == MobSpawnType.CHUNK_GENERATION || type == MobSpawnType.STRUCTURE
                || type == MobSpawnType.PATROL || type == MobSpawnType.REINFORCEMENT || type == MobSpawnType.SPAWNER
                || type == MobSpawnType.JOCKEY) {
            event.setSpawnCancelled(true);
        }
    }
}
