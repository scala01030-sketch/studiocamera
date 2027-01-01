package studio.pose.mixin;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import studio.pose.model.RenderContext;
@Mixin(ModelFeatureRenderer.class)
public abstract class ModelFeatureMixin {
    @Inject(method="renderModel",at=@At("HEAD"))
    private void pose$begin(SubmitNodeStorage.ModelSubmit<?> submit,net.minecraft.client.renderer.rendertype.RenderType type,com.mojang.blaze3d.vertex.VertexConsumer vertices,net.minecraft.client.renderer.OutlineBufferSource outlines,net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers,CallbackInfo ci){RenderContext.beginModel(submit.state(),submit.model());}
    @Inject(method="renderModel",at=@At("RETURN"))
    private void pose$end(CallbackInfo ci){RenderContext.end();}
}
