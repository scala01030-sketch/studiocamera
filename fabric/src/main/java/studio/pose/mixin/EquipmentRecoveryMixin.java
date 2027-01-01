package studio.pose.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.pose.server.EquipmentSeparation;

@Mixin(LivingEntity.class)
public abstract class EquipmentRecoveryMixin implements EquipmentSeparation.Recovery {
    @Unique private CompoundTag pose$equipment=new CompoundTag();
    public CompoundTag pose$equipment(){return pose$equipment;}
    public void pose$equipment(CompoundTag tag){pose$equipment=tag;}
    @Inject(method="addAdditionalSaveData",at=@At("RETURN"))
    private void pose$save(ValueOutput output,CallbackInfo ci){output.store("posestudio_equipment",CompoundTag.CODEC,pose$equipment);}
    @Inject(method="readAdditionalSaveData",at=@At("RETURN"))
    private void pose$load(ValueInput input,CallbackInfo ci){pose$equipment=input.read("posestudio_equipment",CompoundTag.CODEC).orElseGet(CompoundTag::new);}
}
