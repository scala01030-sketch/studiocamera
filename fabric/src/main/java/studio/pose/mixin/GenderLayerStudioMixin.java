package studio.pose.mixin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import studio.pose.model.*;
@Pseudo
@Mixin(targets="com.wildfire.render.GenderLayer",remap=false)
public abstract class GenderLayerStudioMixin {
    @Shadow(remap=false) protected boolean breathingAnimation;
    @Inject(method="setupRender",at=@At("RETURN"),require=0,remap=false)
    private void pose$breathing(HumanoidRenderState state,@Coerce Object gender,CallbackInfoReturnable<Boolean> ci){var frame=RenderContext.current();if(frame!=null&&frame.actor()!=null)breathingAnimation=false;}
    @Inject(method="renderSides",at=@At("HEAD"),require=0,remap=false)
    private void pose$body(HumanoidRenderState state,HumanoidModel<?> model,PoseStack stack,java.util.function.Consumer<?> renderer,CallbackInfo ci){PoseController.before(model.body);}
    @Inject(method="renderSides",at=@At("RETURN"),require=0,remap=false)
    private void pose$restore(HumanoidRenderState state,HumanoidModel<?> model,PoseStack stack,java.util.function.Consumer<?> renderer,CallbackInfo ci){PoseController.after(model.body);}
}
