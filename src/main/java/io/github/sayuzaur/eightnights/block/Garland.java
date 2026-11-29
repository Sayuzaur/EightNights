/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.block.BlockState;
import net.modificationstation.stationapi.api.item.ItemPlacementContext;
import net.modificationstation.stationapi.api.state.StateManager;
import net.modificationstation.stationapi.api.state.property.DirectionProperty;
import net.modificationstation.stationapi.api.state.property.Properties;
import net.modificationstation.stationapi.api.template.block.TemplateBlock;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.math.Direction;
import net.modificationstation.stationapi.api.world.BlockStateView;

public class Garland extends TemplateBlock {
    public static final DirectionProperty HORIZONTAL_FACING;

    static {
        HORIZONTAL_FACING = Properties.HORIZONTAL_FACING;
    }

    public Garland(Identifier identifier) {
        super(identifier, Material.WOOL);
        this.setHardness(0.1F);
        this.setSoundGroup(WOOL_SOUND_GROUP);
        setDefaultState(getStateManager().getDefaultState().with(HORIZONTAL_FACING, Direction.NORTH));
    }

    @Override
    public void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext context) {
        return getStateManager().getDefaultState().with(HORIZONTAL_FACING, context.getSide().getOpposite());
    }

    @Override
    public boolean isOpaque() {
        return false;
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public Box getCollisionShape(World world, int x, int y, int z) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public Box getBoundingBox(World world, int x, int y, int z) {
        this.updateBoundingBox(world, x, y, z);
        return super.getBoundingBox(world, x, y, z);
    }

    public void updateBoundingBox(BlockView blockView, int x, int y, int z) {
        if (!(blockView instanceof BlockStateView view)) {
            return;
        }
        if (blockView.getBlockId(x, y, z) == this.id) {
            if (view.getBlockState(x, y, z).get(HORIZONTAL_FACING) == Direction.NORTH) {
                this.setBoundingBox(0.0F, 0.5F, 0.0F, 1.0F, 0.9375F, 0.125F);
            } else if (view.getBlockState(x, y, z).get(HORIZONTAL_FACING) == Direction.SOUTH) {
                this.setBoundingBox(0.0F, 0.5F, 0.875F, 1.0F, 0.9375F, 1.0F);
            } else if (view.getBlockState(x, y, z).get(HORIZONTAL_FACING) == Direction.WEST) {
                this.setBoundingBox(0.0F, 0.5F, 0.0F, 0.125F, 0.9375F, 1.0F);
            } else if (view.getBlockState(x, y, z).get(HORIZONTAL_FACING) == Direction.EAST) {
                this.setBoundingBox(0.875F, 0.5F, 0.0F, 1.0F, 0.9375F, 1.0F);
            }
        }
    }

    public boolean canPlaceOn(World world, int x, int y, int z) {
        return world.getBlockState(x, y, z).getBlock().isFullCube();
    }

    @Override
    public boolean canPlaceAt(World world, int x, int y, int z, int side) {
        if (side == 0 || side == 1 || world.getBlockState(x, y, z).getMaterial() == Material.WATER) {
            return false;
        }
        return super.canPlaceAt(world, x, y, z)
                && canPlaceOn(world, x + 1, y, z)
                || canPlaceOn(world, x - 1, y, z)
                || canPlaceOn(world, x, y, z + 1)
                || canPlaceOn(world, x, y, z - 1);
    }

    public boolean properPlacement(World world, int x, int y, int z, BlockState state) {
        Direction facing =  state.get(HORIZONTAL_FACING);
        if (facing == Direction.NORTH && !canPlaceOn(world, x, y, z - 1)) {
            return false;
        } else if (facing == Direction.SOUTH && !canPlaceOn(world, x, y, z + 1)) {
            return false;
        } else if (facing == Direction.WEST && !canPlaceOn(world, x - 1, y, z)) {
            return false;
        } else if (facing == Direction.EAST && !canPlaceOn(world, x + 1, y, z)) {
            return false;
        } else {
            return true;
        }

    }

    public void updateState(World world, int x, int y, int z, BlockState state) {
        if (canPlaceOn(world, x, y, z - 1)) {
            world.setBlockState(x, y, z, state.with(HORIZONTAL_FACING, Direction.NORTH));
        }
        if (canPlaceOn(world, x, y, z + 1)) {
            world.setBlockState(x, y, z, state.with(HORIZONTAL_FACING, Direction.SOUTH));
        }
        if (canPlaceOn(world, x - 1, y, z)) {
            world.setBlockState(x, y, z, state.with(HORIZONTAL_FACING, Direction.WEST));
        }
        if (canPlaceOn(world, x + 1, y, z)) {
            world.setBlockState(x, y, z, state.with(HORIZONTAL_FACING, Direction.EAST));
        }
    }

    @Override
    public void onPlaced(World world, int x, int y, int z) {
        if (world.getBlockId(x, y, z) == this.id) {
            BlockState state = world.getBlockState(x, y, z);
            if (!properPlacement(world, x, y, z, state)) {
                updateState(world, x, y, z, state);
            }
        }
    }

    private boolean canStay(World world, int x, int y, int z) {
        BlockState state = world.getBlockState(x, y, z);
        return properPlacement(world, x, y, z, state);
    }

    protected final void breakIfCannotStay(World world, int x, int y, int z) {
        if (!canStay(world, x, y, z)) {
            this.dropStacks(world, x, y, z, world.getBlockMeta(x, y, z));
            world.setBlock(x, y, z, 0);
        }
    }

    public void neighborUpdate(World world, int x, int y, int z, int id) {
        super.neighborUpdate(world, x, y, z, id);
        this.breakIfCannotStay(world, x, y, z);
    }
}
