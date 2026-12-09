package dev.elifian.netherward.common.mixin.item;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.elifian.netherward.common.init.NetherwardTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    @ModifyReturnValue(method = "canBeHurtBy", at = @At("RETURN"))
    private boolean netherward$resistExplosions(boolean hurt, DamageSource source) {
        return hurt && !(source.is(DamageTypeTags.IS_EXPLOSION) && ((ItemStack) (Object) this).is(NetherwardTags.EXPLOSION_RESISTANT));
    }
}
