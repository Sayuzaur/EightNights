/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.block;

import farn.farn_util.api.particle.ParticleAPI;
import io.github.sayuzaur.eightnights.event.init.BlockListener;
import io.github.sayuzaur.eightnights.particle.DreidelResultParticle;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.block.BlockState;
import net.modificationstation.stationapi.api.item.ItemPlacementContext;
import net.modificationstation.stationapi.api.state.StateManager;
import net.modificationstation.stationapi.api.state.property.*;
import net.modificationstation.stationapi.api.template.block.TemplateBlock;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.math.Direction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static io.github.sayuzaur.eightnights.compat.gcapi3.EightNightsConfig.ENIGHTS_INTERACTIONS;

public class Dreidel extends TemplateBlock {
    public static final EnumProperty<DreidelState> DREIDEL_STATE = EnumProperty.of("dreidel_state", DreidelState.class);
    public static final DirectionProperty HORIZONTAL_FACING;
    private static final int COPIES_IN_POOL = 3;

    static {
        HORIZONTAL_FACING = Properties.HORIZONTAL_FACING;
    }

    private static final DreidelState[] SPIN_RESULTS = {
            DreidelState.NUN,
            DreidelState.GIML,
            DreidelState.HEY,
            DreidelState.SHIN
    };

    private final List<DreidelState> spinResultsPool = new ArrayList<>();

    public Dreidel(Identifier identifier) {
        super(identifier, Material.WOOD);
        this.setHardness(0.0F);
        this.setSoundGroup(WOOD_SOUND_GROUP);
        this.setBoundingBox(0.25F, 0.0F, 0.25F, 0.75F, 0.25F, 0.75F);
        this.setTickRandomly(false);
        setDefaultState(getStateManager().getDefaultState().with(HORIZONTAL_FACING, Direction.NORTH).with(DREIDEL_STATE, DreidelState.NUN));
    }

    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(DREIDEL_STATE, HORIZONTAL_FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        return getStateManager().getDefaultState().with(HORIZONTAL_FACING,context.getHorizontalPlayerFacing()).with(DREIDEL_STATE, DreidelState.NUN);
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
    public void onPlaced(World world, int x, int y, int z) {
        if (world.getBlockId(x, y, z) == this.id) {
            BlockState state = world.getBlockState(x, y, z);
            spinDreidel(world, x, y, z, state);
        }
    }

    public int getTickRate() {
        return 90;
    }

    public void onTick(World world, int x, int y, int z, Random random) {
        if (!world.isRemote) {
            BlockState state = world.getBlockState(x, y, z);
            DreidelState newDreidelState;
            Direction newDirection;

            if (ENIGHTS_INTERACTIONS.simpleRandDreidel) {
                switch (random.nextInt(4)) {
                    case 0 -> newDreidelState = DreidelState.NUN;
                    case 1 -> newDreidelState = DreidelState.GIML;
                    case 2 -> newDreidelState = DreidelState.HEY;
                    case 3 -> newDreidelState = DreidelState.SHIN;
                    default -> throw new IllegalStateException("Unexpected value: " + random.nextInt(4));
                }
            } else {
                newDreidelState = getSpinResult(random);
            }

            switch (random.nextInt(4)) {
                case 0 -> newDirection = Direction.NORTH;
                case 1 -> newDirection = Direction.EAST;
                case 2 -> newDirection = Direction.SOUTH;
                case 3 -> newDirection = Direction.WEST;
                default -> throw new IllegalStateException("Unexpected value: " + random.nextInt(4));
            }

            world.playSound(x + 0.5F, y + 0.5F, z + 0.5F, "step.wood", 0.8F, world.random.nextFloat() * 0.4F + 0.2F);
            world.setBlockState(x, y, z, state.with(DREIDEL_STATE, newDreidelState).with(HORIZONTAL_FACING, newDirection));
            if (ENIGHTS_INTERACTIONS.dreidelResultParticle) {
                ParticleAPI.addParticle(new DreidelResultParticle(world, x, y, z, newDreidelState));
            }
        }
        //TODO Server side sounds etc.
    }

    @Override
    public boolean onUse(World world, int x, int y, int z, PlayerEntity player) {
        ItemStack userHand = player.getHand();
        BlockState state = world.getBlockState(x, y, z);
        DreidelState dreidelState = state.get(DREIDEL_STATE);

        if (!world.isRemote) {
            if (userHand == null) {
                //DEFAULT INTERACTION
                if (dreidelState != DreidelState.SPINNING) {
                    spinDreidel(world, x, y, z, state);
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
        //TODO Add sounds when playing on server.
        return true;
    }

    private void spinDreidel(World world, int x, int y, int z, BlockState state) {
        float spinPitch = world.random.nextFloat() * 0.4F + 0.8F;
        int spinDuration = Math.round(this.getTickRate() / spinPitch);

        world.setBlockState(x, y, z, state.with(DREIDEL_STATE, DreidelState.SPINNING));
        world.scheduleBlockUpdate(x, y, z, this.id, spinDuration);
        world.playSound(x + 0.5F, y + 0.1F, z + 0.5F, "eightnights:random.spinning", world.random.nextFloat() * 0.33F + 0.75F, spinPitch);
    }

    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (ENIGHTS_INTERACTIONS.dreidelSpinParticle) {
            BlockState state = world.getBlockState(x, y, z);
            if (state.get(DREIDEL_STATE) == DreidelState.SPINNING) {
                float xOffset = (random.nextFloat() - random.nextFloat()) * 0.1F;
                float zOffset = (random.nextFloat() - random.nextFloat()) * 0.1F;
                world.addParticle("smoke", x + 0.5F + xOffset, y + 0.0625F, z + 0.5F + zOffset, xOffset, 0.0F, zOffset);
            }
        }
    }

    private void resetSpinResultsPool(Random random) {
        for (DreidelState result : SPIN_RESULTS) {
            for (int i = 0; i < COPIES_IN_POOL; i++) {
                spinResultsPool.add(result);
            }
        }
        Collections.shuffle(spinResultsPool, random);
    }

    private DreidelState getSpinResult(Random random) {
        if (spinResultsPool.isEmpty()) {
            resetSpinResultsPool(random);
        }
        return spinResultsPool.remove(spinResultsPool.size() - 1);
    }
}