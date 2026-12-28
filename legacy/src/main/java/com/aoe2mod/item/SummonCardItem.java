package com.aoe2mod.item;

import com.aoe2mod.entity.AoeUnitEntity;
import com.aoe2mod.registry.ModEntities;
import com.aoe2mod.unit.UnitType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Summon card: use once on the ground to call a soldier belonging to the user. */
public class SummonCardItem extends Item {
    private final UnitType unit;

    public SummonCardItem(UnitType unit, Item.Properties props) {
        super(props);
        this.unit = unit;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (com.aoe2mod.play.PlayStyleData.current(level) == com.aoe2mod.play.PlayStyle.RTS
                && (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild)) {
            if (ctx.getPlayer() != null) ctx.getPlayer().displayClientMessage(
                    net.minecraft.network.chat.Component.translatable("message.aoe2.style.no_cards"), true);
            return InteractionResult.FAIL;                    // RTS: soldiers only come from buildings
        }
        BlockPos clicked = ctx.getClickedPos();
        Direction face = ctx.getClickedFace();
        BlockPos pos = level.getBlockState(clicked).getCollisionShape(level, clicked).isEmpty()
                ? clicked : clicked.relative(face);

        AoeUnitEntity entity = ModEntities.UNITS.get(unit).get().spawn(server, ctx.getItemInHand(),
                ctx.getPlayer(), pos, MobSpawnType.MOB_SUMMONED, true, false);
        if (entity == null) return InteractionResult.FAIL;
        entity.setOwner(ctx.getPlayer());
        if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) ctx.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
