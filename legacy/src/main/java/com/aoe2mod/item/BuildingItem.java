package com.aoe2mod.item;

import com.aoe2mod.block.ConstructionSiteBlockEntity;
import com.aoe2mod.building.Building;
import com.aoe2mod.building.BuildingPlacement;
import com.aoe2mod.economy.ResourceData;
import com.aoe2mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

/** A building "blueprint": use on the ground to place a construction site (costs resources, the blueprint is not consumed). */
public class BuildingItem extends Item {
    public final Building building;

    public BuildingItem(Building building, Properties properties) {
        super(properties);
        this.building = building;
    }

    /** Floor centre cell: the targeted cell itself if replaceable (grass), otherwise the one above. */
    public static BlockPos originFor(Level level, BlockPos clicked) {
        return level.getBlockState(clicked).canBeReplaced() ? clicked : clicked.above();
    }

    /** v837: same, one block lower for a building whose bottom layer sinks into the ground (RoN). */
    public static BlockPos originFor(Level level, BlockPos clicked, com.aoe2mod.building.Building b, String variant) {
        BlockPos o = originFor(level, clicked);
        return b != null && com.aoe2mod.building.Building.sinks(b, variant) ? o.below() : o;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;
        BlockState clickedState = level.getBlockState(ctx.getClickedPos());
        if (ctx.getClickedFace() != Direction.UP && !clickedState.canBeReplaced()) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.aoe2.building.face"), true);
            return InteractionResult.FAIL;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockPos origin = originFor(level, ctx.getClickedPos(), building, com.aoe2mod.building.BuildingTemplate.variantOf(level.getServer(), player.getUUID()));
        Rotation rot = BuildingPlacement.rotationFor(player.getDirection());
        return placeAt(player, level, building, origin, rot) ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }

    /** Place building `b` at origin (server): check Age (RTS), placement, pay and start building. Used by blueprints and the RTS camera. */
    public static boolean placeAt(Player player, Level level, Building b, BlockPos origin, Rotation rot) {
        return placeAt(player, level, b, origin, rot, false);
    }

    /** needBuilders: the site rises only with villagers working on it (RTS camera). */
    public static boolean placeAt(Player player, Level level, Building b, BlockPos origin, Rotation rot, boolean needBuilders) {
        if (!level.isClientSide && com.aoe2mod.game.DefeatData.isDefeated(level.getServer(), player.getUUID())) {      // defeated / surrendered
            player.displayClientMessage(Component.translatable("message.aoe2.surrender.defeated"), true);
            return false;
        }
        final String v = level.isClientSide || level.getServer() == null ? "" : com.aoe2mod.building.BuildingTemplate.variantOf(level.getServer(), player.getUUID());
        String err = BuildingPlacement.check(level, origin, b, v, rot);
        if (err != null) {
            player.displayClientMessage(Component.translatable("message.aoe2.building." + err), true);
            return false;
        }
        if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer nsp) {                       // v623: Nether builds only on Nether floor
            String zr = com.aoe2mod.game.NetherZone.rule(nsp.server, com.aoe2mod.civ.CivData.getCiv(nsp), nsp.getUUID(), b, origin);
            if (zr != null) { player.displayClientMessage(Component.translatable("message.aoe2.building." + zr), true); return false; }
        }
        boolean free = com.aoe2mod.play.PlayStyleData.freeBuild(player);
        if (!free && com.aoe2mod.play.PlayStyleData.current(level) == com.aoe2mod.play.PlayStyle.RTS
                && player instanceof net.minecraft.server.level.ServerPlayer sp) {
            int need = com.aoe2mod.tech.Techs.buildingAge(b.core);
            if (com.aoe2mod.tech.PlayerTechData.get(sp.server).age(sp.getUUID()) < need) {
                player.displayClientMessage(Component.translatable("message.aoe2.building.age",
                        Component.translatable("age.aoe2." + com.aoe2mod.tech.Age.byOrdinal(need).key)), true);
                return false;
            }
            if (!com.aoe2mod.civ.CivData.allows(sp, b.id)) {
                player.displayClientMessage(Component.translatable("message.aoe2.civ.unavailable"), true);
                return false;
            }
            boolean sandbox = com.aoe2mod.game.MatchControl.sandbox(sp.server);                 // v943: Sandbox drops all building / tech requirements
            com.aoe2mod.economy.AreaKind needB = sandbox ? null : com.aoe2mod.tech.Techs.requiredBuilding(b.core);
            if (needB != null && com.aoe2mod.economy.AreaRegistry.countByOwner(level, sp.getUUID()).getOrDefault(needB.id, 0) <= 0) {
                player.displayClientMessage(Component.translatable("message.aoe2.building.need_building", com.aoe2mod.building.BuildingNames.of(needB.id.replace("_core", ""), com.aoe2mod.civ.CivData.getCiv(sp) == null ? "" : com.aoe2mod.civ.CivData.getCiv(sp).id)), true);
                return false;
            }
            com.aoe2mod.civ.Civ myCiv = com.aoe2mod.civ.CivData.getCiv(sp);
            for (com.aoe2mod.economy.AreaKind x : sandbox ? java.util.List.<com.aoe2mod.economy.AreaKind>of() : com.aoe2mod.tech.Techs.extraBuildings(b.core, myCiv == null ? "" : myCiv.id)) {
                if (com.aoe2mod.economy.AreaRegistry.countByOwner(level, sp.getUUID()).getOrDefault(x.id, 0) <= 0) {
                    player.displayClientMessage(Component.translatable("message.aoe2.building.need_building", com.aoe2mod.building.BuildingNames.of(x.id.replace("_core", ""), myCiv == null ? "" : myCiv.id)), true);
                    return false;
                }
            }
            String req = com.aoe2mod.tech.Techs.requiredTech(b.core);
            if (req != null && !sandbox && !com.aoe2mod.tech.PlayerTechData.get(sp.server).has(sp.getUUID(), req)) {
                player.displayClientMessage(Component.translatable("message.aoe2.building.tech", Component.translatable("tech.aoe2." + req)), true);
                return false;
            }
        }
        if (!free) {
            int[] bc = com.aoe2mod.economy.BuildCost.of(b, player);                 // bonus civ: Britons TC, Franks Castle
            if (!ResourceData.has(player, bc[0], bc[1], bc[2], bc[3])) {
                player.displayClientMessage(Component.translatable("message.aoe2.building.cost", costText(b, bc)), true);
                return false;
            }
            ResourceData.spend(player, bc[0], bc[1], bc[2], bc[3]);
        }
        BuildingPlacement.fillBase(level, origin, b, v, rot);
        level.setBlock(origin, ModBlocks.CONSTRUCTION_SITE.get().defaultBlockState(), 3);
        if (level.getBlockEntity(origin) instanceof ConstructionSiteBlockEntity site) {
            site.start(b, rot, player.getUUID(), !free, com.aoe2mod.civ.CivData.getColor(player).ordinal());
            site.setNeedBuilders(needBuilders);
        }
        player.displayClientMessage(Component.translatable("message.aoe2.building.started"), true);
        return true;
    }

    public Component costText() { return costText(building); }

    /** Price shown by the client player's civ (ClientTech.civ). */
    public static Component costText(Building building) {
        return costText(building, com.aoe2mod.economy.BuildCost.client(building));
    }

    public static Component costText(Building building, int[] amounts) {
        net.minecraft.network.chat.MutableComponent out = Component.empty();
        String[] keys = {"food", "wood", "gold", "stone"};
        boolean first = true;
        for (int i = 0; i < 4; i++) {
            if (amounts[i] <= 0) continue;
            if (!first) out.append(", ");
            out.append(amounts[i] + " ").append(Component.translatable("resource.aoe2." + keys[i]));
            first = false;
        }
        return out;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.aoe2.building.cost", costText()));
        tooltip.add(Component.translatable("tooltip.aoe2.building.hint"));
    }
}
