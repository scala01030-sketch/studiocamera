package studio.pose.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import studio.pose.client.EquipmentPreview;

@Mixin(net.minecraft.world.entity.LivingEntity.class)
public abstract class EquipmentPreviewMixin {
    @Inject(method="getItemBySlot", at=@At("HEAD"), cancellable=true)
    private void pose$preview(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> result) {
        ItemStack stack = EquipmentPreview.lookup(this,slot);
        if (stack != null) result.setReturnValue(stack);
    }
}
