package com.dronmod.block;

import com.dronmod.DronMod;
import com.dronmod.entity.DronePetEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.entity.player.PlayerEntity;

/** Carcasa de mascota. Se despierta al usar una batería de dron. */
public class HackedDroneBlock extends Block {
    public HackedDroneBlock(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos,
                              PlayerEntity player, BlockHitResult hit) {
        ItemStack held = player.getMainHandStack();
        if (!held.isOf(DronMod.DRONE_BATTERY)) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;

        DronePetEntity pet = DronMod.DRONE_PET.create(world);
        if (pet == null) return ActionResult.FAIL;
        pet.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 0.25, pos.getZ() + 0.5,
                player.getYaw(), 0.0f);
        pet.setOwner(player);
        pet.setTamed(true, true);
        pet.setCustomName(Text.literal("Dron de " + player.getName().getString()));
        pet.setCustomNameVisible(true);
        pet.setColorIndex(0);
        if (!world.spawnEntity(pet)) return ActionResult.FAIL;

        world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        if (!player.getAbilities().creativeMode) held.decrement(1);
        world.playSound(null, pos, SoundEvents.BLOCK_BEACON_ACTIVATE,
                SoundCategory.BLOCKS, 0.8f, 1.35f);
        player.sendMessage(Text.translatable("message.dronmod.pet_awake"), true);
        return ActionResult.SUCCESS;
    }
}
