package studio.pose.mixin;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo
@Mixin(targets="traben.entity_model_features.models.parts.EMFModelPart",remap=false)
public abstract class EmfMeshMixin {
    @Inject(method={"compile","method_22702"},at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private void pose$limb(PoseStack.Pose pose,VertexConsumer vertices,int light,int overlay,int color,CallbackInfo ci){if(studio.pose.mesh.PlayerLimbMesh.render((ModelPart)(Object)this,pose,vertices,light,overlay,color))ci.cancel();}
    @ModifyVariable(method={"compile","method_22702"},at=@At("HEAD"),argsOnly=true,ordinal=0,require=0,remap=false)
    private VertexConsumer pose$customChildMesh(VertexConsumer original){return studio.pose.mesh.SkinLayerMesh.wrapDescendant((ModelPart)(Object)this,original);}
}
