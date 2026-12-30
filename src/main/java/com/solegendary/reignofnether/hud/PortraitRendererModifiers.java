package com.solegendary.reignofnether.hud;

import com.mojang.datafixers.util.Pair;
import com.solegendary.reignofnether.entities.TotemOfCasting;
import com.solegendary.reignofnether.entities.TotemOfProtection;
import com.solegendary.reignofnether.entities.TotemOfRegeneration;
import com.solegendary.reignofnether.entities.TotemOfShielding;
import com.solegendary.reignofnether.unit.UnitClientEvents;
import com.solegendary.reignofnether.unit.units.monsters.BatUnit;
import com.solegendary.reignofnether.unit.units.monsters.NecromancerUnit;
import com.solegendary.reignofnether.unit.units.monsters.WretchedWraithUnit;
import com.solegendary.reignofnether.unit.units.neutral.PolarBearUnit;
import com.solegendary.reignofnether.unit.units.piglins.*;
import com.solegendary.reignofnether.unit.units.villagers.EnchanterUnit;
import com.solegendary.reignofnether.unit.units.villagers.RoyalGuardUnit;
import com.solegendary.reignofnether.unit.units.villagers.ScoutCatProd;
import com.solegendary.reignofnether.unit.units.villagers.ScoutCatUnit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.animal.horse.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.warden.Warden;

public class PortraitRendererModifiers {

    /** ROCE: units whose model stuck out of the portrait frame, by entity id: {yOffset, scale}. Measured in the game
     *  (how many pixels each model reached past the frame); Demolisher and Organ Ballista are shown whole. */
    private static final java.util.Map<String, int[]> FIT = new java.util.HashMap<>();
    static {
        FIT.put("abomination_unit", new int[] {-38, -31});
        FIT.put("cataphract_unit", new int[] {-17, -9});
        FIT.put("dark_footman_unit", new int[] {-10, -6});
        FIT.put("demolisher_unit", new int[] {-65, -29});
        FIT.put("flittermass_swarm_unit", new int[] {7, -24});
        FIT.put("gladiator_unit", new int[] {-83, -28});
        FIT.put("immortal_unit", new int[] {-13, -12});
        FIT.put("kipchack_unit", new int[] {-17, -8});
        FIT.put("knight_unit", new int[] {-13, -15});
        FIT.put("marauder_unit", new int[] {-43, -27});
        FIT.put("militia_unit", new int[] {8, 0});
        FIT.put("mounted_crossbowman_unit", new int[] {-23, -14});
        FIT.put("nordic_troops_unit", new int[] {-10, -6});
        FIT.put("organ_ballista_unit", new int[] {-25, -27});
        FIT.put("piglin_doctor_unit", new int[] {7, 0});
        FIT.put("piglin_merchant_unit", new int[] {-40, -30});
        FIT.put("piglin_tarkan_unit", new int[] {-23, -11});
        FIT.put("plague_doctor_unit", new int[] {-6, -8});
        FIT.put("priest_unit", new int[] {-10, -6});
        FIT.put("raider_unit", new int[] {-10, -6});
        FIT.put("royal_guard_unit", new int[] {-21, -20});
        FIT.put("shield_archer_unit", new int[] {-12, -7});
        FIT.put("skeleton_vanguard_unit", new int[] {-19, -11});
        FIT.put("steam_tank_unit", new int[] {-74, -28});
        FIT.put("steam_vanguard_unit", new int[] {-21, -11});
        FIT.put("swordman_unit", new int[] {-5, -5});
        FIT.put("windcaller_unit", new int[] {-32, -21});
        FIT.put("witch_unit", new int[] {-10, -12});
        FIT.put("witherborn_unit", new int[] {-40, -27});
        FIT.put("wretched_wraith_unit", new int[] {2, -24});
    }

    public static Pair<Integer, Integer> getPortraitRendererModifiers(LivingEntity entity) {
        int yOffset = 0;
        int scale = 0;

        var id = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        int[] fit = id == null ? null : FIT.get(id.getPath());
        if (fit != null) {
            yOffset = fit[0];
            scale = fit[1];
            if (entity instanceof RoyalGuardUnit royalGuard)   // the avatar is larger: moved up with it, as below
                yOffset -= (int) (26 * royalGuard.getAvatarScaleTicks() / (float) royalGuard.AVATAR_SCALE_TICKS_MAX);
            return new Pair<>(yOffset, scale);
        }

        if (entity instanceof com.solegendary.reignofnether.roce.ShipPrototype) {
            var hull = ((com.solegendary.reignofnether.roce.ShipPrototype) entity).hull();
            yOffset = -25;   // the whole ship, mast included, inside the frame
            scale = -33;
            if (hull == com.solegendary.reignofnether.roce.ShipPrototype.Hull.RAIDER_FLAGSHIP
                    || hull == com.solegendary.reignofnether.roce.ShipPrototype.Hull.ANCIENT_CARAVEL)
                scale = -35;     // the tallest masts
            else if (hull == com.solegendary.reignofnether.roce.ShipPrototype.Hull.STEAM_SUBMARINE) {
                yOffset = -36;   // a low hull: raised clear of the health bar
                scale = -30;
            }
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.illagers.MountedCatapultUnit) {
            yOffset = -14;
            scale = -26;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.illagers.AirshipUnit) {
            yOffset = -100;
            scale = -34;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.villagers.SteamTankUnit) {
            yOffset = -79;   // tall hitbox: the eye-height based position put the hull below the frame; shown whole
            scale = -28;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.villagers.BombardCannonUnit) {
            yOffset = -20;
            scale = -14;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.villagers.BoomhandGunnerUnit) {
            yOffset = -35;   // hitbox is 2.6 tall, so the eye-height based position puts the head below the 60px frame
            scale = -10;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.illagers.WarBearUnit) {
            yOffset = -45;
            scale = -18;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.monsters.AcidThrowerUnit) {
            yOffset = -38;
            scale = -20;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.illagers.WarWagonUnit) {
            yOffset = -63;
            scale = -25;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.monsters.ZombieBruteUnit) {
            yOffset = -50;
            scale = -23;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.monsters.AbominationUnit) {
            yOffset = -57;
            scale = -31;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.piglins.NetherGuardUnit) {
            yOffset = -20;
            scale = -14;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.piglins.PiglinMortarUnit) {
            yOffset = -30;
            scale = -30;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.piglins.NetherGolemUnit) {
            yOffset = -84;
            scale = -28;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.villagers.SteamChariotUnit) {
            yOffset = -56;
            scale = -28;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.piglins.GildedTuskerUnit) {
            yOffset = -32;
            scale = -16;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.monsters.CorpseWagonUnit) {
            yOffset = -26;
            scale = -26;
        } else if (entity instanceof com.solegendary.reignofnether.unit.units.piglins.LavaTankUnit) {
            yOffset = -42;
            scale = -18;
        } else if (entity instanceof Warden) {
            yOffset = -60;
            scale = -21;
        } else if (entity instanceof Horse || entity instanceof SkeletonHorse || entity instanceof ZombieHorse) {
            yOffset = -6;
            scale = -10;
        } else if (entity instanceof Panda) {
            yOffset = -15;
            scale = -15;
        } else if (entity instanceof PolarBear) {
            yOffset = -15;
            scale = -15;
        } else if (entity instanceof Pig) {
            yOffset = 10;
        } else if (entity instanceof IronGolem) {
            yOffset = -54;
            scale = -17;
        } else if (entity instanceof AbstractFish) {
            yOffset = 20;
        } else if (entity instanceof Squid) {
            yOffset = 10;
            scale = -20;
        } else if (entity instanceof Turtle) {
            yOffset = 14;
            scale = -14;
        } else if (entity instanceof CaveSpider) {
            yOffset = 9;
            scale = -11;
        } else if (entity instanceof Spider) {
            scale = -18;
        } else if (entity instanceof Rabbit) {
            yOffset = 18;
            scale = 15;
        } else if (entity instanceof Chicken) {
            yOffset = 14;
        } else if (entity instanceof Blaze && !(entity instanceof WildfireUnit)) {
            yOffset = -10;
            scale = -5;
        } else if (entity instanceof MushroomCow) {
            scale = -5;
        } else if (entity instanceof Donkey || entity instanceof Mule) {
            scale = -5;
        }  else if (entity instanceof ScoutCatUnit) {
            yOffset = 22;
            scale = -2;
        } else if (entity instanceof Ocelot || entity instanceof Cat) {
            yOffset = 7;
        } else if (entity instanceof Fox) {
            yOffset = 20;
        } else if (entity instanceof Vex) {
            yOffset = 5;
        }  else if (entity instanceof Phantom) {
            yOffset = 20;
        } else if (entity instanceof BabyHoglinUnit) {
            yOffset = 11;
            scale = -11;
        } else if (entity instanceof Hoglin || entity instanceof Zoglin) {
            yOffset = -18;
            scale = -18;
        } else if (entity instanceof Slime slime) { // largest size only
            yOffset = 33 - (17 * slime.getSize());
            scale = -32;
        } else if (entity instanceof Wolf) {
            yOffset = 12;
        } else if (entity instanceof Silverfish) {
            yOffset = 26;
        } else if (entity instanceof EnderMan) {
            yOffset = -15;
        } else if (entity instanceof Ravager) {
            yOffset = -54;
            scale = -25;
        } else if (entity instanceof Dolphin) {
            yOffset = 20;
            scale = -10;
        } else if (entity instanceof Bee) {
            yOffset = 20;
            scale = -5;
        } else if (entity instanceof WitherbornUnit) {
            yOffset = -21;
            scale = -18;
        }  else if (entity instanceof WitherSkeleton) {
            yOffset = -15;
            scale = -4;
        } else if (entity instanceof Ghast) {
            yOffset = -118;
            scale = -37;
        } else if (entity instanceof NecromancerUnit) {
            yOffset = -11;
            scale = -9;
        } else if (entity instanceof PiglinMerchantUnit) {
            yOffset = -35;
            scale = -27;
        } else if (entity instanceof RoyalGuardUnit royalGuardUnit) {
            yOffset = -14;
            scale = -16;
            float avatarPercent = (float) royalGuardUnit.getAvatarScaleTicks() / royalGuardUnit.AVATAR_SCALE_TICKS_MAX;
            yOffset -= (26 * avatarPercent);
        } else if (entity instanceof GruntUnit ||
                entity instanceof BruteUnit ||
                entity instanceof HeadhunterUnit) {
            yOffset = -6;
        } else if (entity instanceof WretchedWraithUnit) {
            yOffset = -6;
            scale = -24;
        } else if (entity instanceof WildfireUnit) {
            yOffset = -38;
            scale = -32;
        } else if (entity instanceof EnchanterUnit) {
            yOffset = -12;
            scale = -16;
        } else if (entity instanceof MarauderUnit) {
            yOffset = -34;
            scale = -22;
        } else if (entity instanceof Strider) {
            yOffset = -24;
            scale = -16;
        } else if (entity instanceof BatUnit) {
            yOffset = -2;
            scale = -10;
        } else if (entity instanceof TotemOfRegeneration) {
            yOffset = -7;
            scale = -7;
        } else if (entity instanceof TotemOfShielding) {
            yOffset = -8;
            scale =-7;
        } else if (entity instanceof TotemOfProtection) {
            yOffset = -14;
            scale = -7;
        } else if (entity instanceof TotemOfCasting) {
            yOffset = -6;
            scale = -7;
        }

        return new Pair<>(yOffset, scale);
    }
}
