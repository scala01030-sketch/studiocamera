package studio.pose.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import studio.pose.client.StudioState;
import studio.pose.data.ActorTransform;
import studio.pose.model.*;
import studio.pose.network.StudioNetwork.Entry;

@Mixin(EntityRenderDispatcher.class)
public abstract class DispatcherMixin {
    @Redirect(method="extractEntity",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/entity/EntityRenderer;createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;"))
    private EntityRenderState pose$extract(EntityRenderer renderer,Entity entity,float partial){
        var actor=StudioState.INSTANCE.actors.get(entity.getUUID());
        var transform=actor!=null&&actor.frozen?actor.transform:new ActorTransform(entity.getX(),entity.getY(),entity.getZ(),entity.getYRot(),entity.getXRot());
        EntityRenderState state=ActorOrientation.extract(entity,()->renderer.createRenderState(entity,actor!=null&&actor.frozen?0:partial));
        if(actor!=null&&actor.frozen&&state instanceof net.minecraft.client.renderer.entity.state.LivingEntityRenderState living){
            living.pose=net.minecraft.world.entity.Pose.STANDING;living.bedOrientation=null;living.bodyRot=living.xRot=living.yRot=0;living.deathTime=living.walkAnimationSpeed=living.walkAnimationPos=0;living.isAutoSpinAttack=false;
            if(living instanceof net.minecraft.client.renderer.entity.state.HumanoidRenderState h){h.isCrouching=h.isFallFlying=h.isVisuallySwimming=h.isPassenger=h.isUsingItem=false;h.swimAmount=0;}
        }
        state.setData(RenderContext.ENTRY,new Entry(entity.getUUID(),transform));return state;
    }
    @Inject(method="submit",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V"))
    private void pose$before(EntityRenderState state,CameraRenderState camera,double x,double y,double z,PoseStack stack,SubmitNodeCollector collector,CallbackInfo ci){
        var s=StudioState.INSTANCE;var entry=state.getData(RenderContext.ENTRY);var actor=entry==null?null:s.actors.get(entry.actor());
        stack.pushPose();
        Entity entity=entry==null?null:s.entity(entry.actor());
        if(entity!=null)RenderContext.begin(entity,net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity));
        else RenderContext.beginModel(null,null);
        if(s.active&&actor!=null&&actor.frozen){stack.mulPose(ActorOrientation.rotation(actor.transform));if(!ShaderPass.shadow())actor.lastMainRenderNanos=System.nanoTime();}
    }
    @Inject(method="submit",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/entity/EntityRenderer;submit(Lnet/minecraft/client/renderer/entity/state/EntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",shift=At.Shift.AFTER))
    private void pose$after(EntityRenderState state,CameraRenderState camera,double x,double y,double z,PoseStack stack,SubmitNodeCollector collector,CallbackInfo ci){RenderContext.end();stack.popPose();}
}
