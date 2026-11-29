package com.dronmod.block;

import com.dronmod.DronMod;
import com.dronmod.entity.DroneEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Modelo/carcasa colocable del dron enemigo. El clic derecho lo despierta. */
public class MalignantDroneBlock extends Block {
    public MalignantDroneBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        DroneEntity drone = DronMod.DRON.create(world);
        if (drone == null) return ActionResult.FAIL;
        drone.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5,
                player.getYaw(), 0.0f);
        drone.setPersistent();
        if (!world.spawnEntity(drone)) return ActionResult.FAIL;
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        world.playSound(null, pos, SoundEvents.BLOCK_BEACON_POWER_SELECT,
                SoundCategory.BLOCKS, 0.8f, 0.65f);
        return ActionResult.SUCCESS;
    }
}
