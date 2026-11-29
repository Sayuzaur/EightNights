/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.block;

import io.github.sayuzaur.eightnights.event.init.ItemListener;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.block.BlockState;
import net.modificationstation.stationapi.api.item.ItemPlacementContext;
import net.modificationstation.stationapi.api.state.StateManager;
import net.modificationstation.stationapi.api.state.property.IntProperty;
import net.modificationstation.stationapi.api.template.block.TemplateBlock;
import net.modificationstation.stationapi.api.util.Identifier;

import java.util.ArrayList;
import java.util.List;

import static io.github.sayuzaur.eightnights.compat.gcapi3.EightNightsConfig.ENIGHTS_INTERACTIONS;

public class GeltStack extends TemplateBlock {
    public static final IntProperty NUM_GELT;
    public static final IntProperty STACK_SIZE;
    private static final int STACK_MEDIUM = 5;
    private static final int STACK_BIG = 9;

    static {
        NUM_GELT = IntProperty.of("number_of_gelt", 1, 16);
        STACK_SIZE = IntProperty.of("stack_size", 1, 3);
    }

    public GeltStack(Identifier identifier) {
        super(identifier, Material.SOLID_ORGANIC);
        this.setHardness(0.0F);
        this.setSoundGroup(WOOL_SOUND_GROUP);
        this.setBoundingBox(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
        setDefaultState(getStateManager().getDefaultState().with(NUM_GELT, 1).with(STACK_SIZE, 1));
    }

    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(NUM_GELT, STACK_SIZE);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        return getStateManager().getDefaultState().with(NUM_GELT, 1).with(STACK_SIZE, 1);
    }

    @Override
    public Box getCollisionShape(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean isOpaque() {
        return false;
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    public boolean canPlaceOnTop(World world, int x, int y, int z) {
        return world.getBlockState(x, y, z).getBlock().isFullCube();
    }

    @Override
    public boolean canPlaceAt(World world, int x, int y, int z, int side) {
        return super.canPlaceAt(world, x, y, z) && canPlaceOnTop(world, x, y - 1, z) && world.getBlockState(x, y, z).getMaterial() != Material.WATER;
    }

    protected final void breakIfCannotStay(World world, int x, int y, int z) {
        if (!canPlaceOnTop(world, x, y - 1, z)) {
            this.dropStacks(world, x, y, z, world.getBlockMeta(x, y, z));
            world.setBlock(x, y, z, 0);
        }
    }

    public void neighborUpdate(World world, int x, int y, int z, int id) {
        super.neighborUpdate(world, x, y, z, id);
        this.breakIfCannotStay(world, x, y, z);
    }

    @Override
    public List<ItemStack> getDropList(World world, int x, int y, int z, BlockState state, int meta) {
        Item geltItem = ItemListener.GELT;
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(geltItem, state.get(NUM_GELT)));
        return drops;
    }

    @Override
    public boolean onUse(World world, int x, int y, int z, PlayerEntity player) {
        ItemStack userHand = player.getHand();
        BlockState state = world.getBlockState(x, y, z);
        int geltNum = state.get(NUM_GELT);
        int stackSize;
        Item geltItem = ItemListener.GELT;

        if (!world.isRemote) {
            if (userHand == null) {
                //PICKING FROM STACK
                int takenGeltCount;
                if (player.isSneaking() || geltNum == 1) {
                    //If sneaking take whole stack and destroy block itself.
                    //The same action if stack contains only 1 gelt, you can't take half out of it.
                    takenGeltCount = geltNum;
                    world.setBlock(x, y, z, 0);
                } else {
                    //Take half of stack
                    boolean isEven = geltNum % 2 == 0;
                    if (isEven) {
                        takenGeltCount = geltNum / 2;
                    } else {
                        if (ENIGHTS_INTERACTIONS.roundUpGelt) {
                            takenGeltCount = (geltNum + 1) / 2;
                        } else {
                            takenGeltCount = (geltNum - 1) / 2;
                        }
                    }
                    //Update stack block.
                    geltNum = geltNum - takenGeltCount;
                    stackSize = updateStackSize(geltNum);
                    world.setBlockState(x, y, z, state.with(NUM_GELT, geltNum).with(STACK_SIZE, stackSize));
                }
                player.inventory.addStack(new ItemStack(geltItem, takenGeltCount));
                playInteractionSound(world, x, y, z);

                return true;
            } else if (userHand.itemId == geltItem.id) {
                //ADDING GELT TO STACK
                if (geltNum == 16) {
                    //GELT OVERFLOW
                    //'return false' here would result in player eating gelt by accident.
                    userHand.count--;
                    ItemEntity geltOverflowEntity = new ItemEntity(world, ((float) x + 0.5F), ((float) y + 0.5F), ((float) z + 0.5F), new ItemStack(geltItem));
                    geltOverflowEntity.pickupDelay = 30; //Longer pickup delay than default to give time for reaction.
                    world.spawnEntity(geltOverflowEntity);
                    playInteractionSound(world, x, y, z);

                    return true;
                }
                userHand.count--;
                geltNum++;
                stackSize = updateStackSize(geltNum);
                world.setBlockState(x, y, z, state.with(NUM_GELT, geltNum).with(STACK_SIZE, stackSize));
                playInteractionSound(world, x, y, z);

                return true;
            } else {
                return false;
            }
        }
        //TODO Add sounds when playing on server.
        return true;
    }

    private int updateStackSize(int geltCount) {
        if (geltCount < STACK_MEDIUM) {
            return 1;
        } else if (geltCount < STACK_BIG) {
            return 2;
        } else {
            return 3;
        }
    }

    private void playInteractionSound(World world, int x, int y, int z) {
        //world.playSound(x + 0.5F, y + 0.1F, z + 0.5F, this.soundGroup.getSound(), world.random.nextFloat() * 0.33F + 0.75F, world.random.nextFloat() * 0.33F + 0.75F);
        world.playSound(x + 0.5F, y + 0.5F, z + 0.5F, "mob.chickenplop", 0.6F, world.random.nextFloat() * 0.3F + 0.2F);
    }
}
