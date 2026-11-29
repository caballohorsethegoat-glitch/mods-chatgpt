package com.dronmod.mixin;

import com.dronmod.DronMod;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Evita que los materiales importantes del mod desaparezcan por fuego o explosiones. */
@Mixin(ItemEntity.class)
public abstract class ProtectedItemEntityMixin {
    @Shadow public abstract ItemStack getStack();

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void dronmod$protectComponents(DamageSource source, float amount,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (!getStack().isEmpty() && DronMod.isProtectedItem(getStack().getItem())
                && (source.isOf(DamageTypes.IN_FIRE)
                || source.isOf(DamageTypes.ON_FIRE)
                || source.isOf(DamageTypes.LAVA)
                || source.isOf(DamageTypes.EXPLOSION)
                || source.isOf(DamageTypes.PLAYER_EXPLOSION)
                || source.isOf(DamageTypes.FIREBALL))) {
            cir.setReturnValue(false);
        }
    }
}
