/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.item;

import io.github.sayuzaur.eightnights.event.init.BlockListener;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.template.item.TemplateStackableFoodItem;
import net.modificationstation.stationapi.api.util.Identifier;

public class Gelt extends TemplateStackableFoodItem {
    private static final Block GELT_BLOCK = BlockListener.GELT_STACK;

    public Gelt(Identifier identifier) {
        super(identifier, 1, false, 16);
    }

    @Override
    public boolean useOnBlock(ItemStack stack, PlayerEntity player, World world, int x, int y, int z, int side) {
        //idk why I had add additional isFullCube check because it was ignoring canPlaceAt
        if (GELT_BLOCK.canPlaceAt(world, x, y + 1, z) && world.getBlockState(x, y, z).getBlock().isFullCube() && side == 1) {
            world.setBlock(x, y + 1, z, GELT_BLOCK.id);
            stack.count--;

            world.playSound(x + 0.5F, y + 0.1F, z + 0.5F, GELT_BLOCK.soundGroup.getSound(), world.random.nextFloat() * 0.33F + 0.75F, world.random.nextFloat() * 0.33F + 0.75F);
            return true;
        }
        return false;
    }
}
