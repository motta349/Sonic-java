package com.motta.sonic;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Clicar num bloco deixa um anel flutuando. */
public class RingItem extends Item {
    public RingItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
            RingEntity ring = new RingEntity(ModContent.RING.get(), level);
            ring.setPos(pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5);
            level.addFreshEntity(ring);
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
