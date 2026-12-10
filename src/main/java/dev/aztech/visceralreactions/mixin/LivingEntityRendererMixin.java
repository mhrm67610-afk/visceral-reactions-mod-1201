package dev.aztech.visceralreactions.mixin;

import dev.aztech.visceralreactions.client.LimbJointRenderLayer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {

    @Shadow
    protected M model;

    @Shadow
    public abstract boolean addLayer(RenderLayer<T, M> layer);

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "<init>", at = @At("TAIL"))
    private void visceralReactions$attachElbowKneeLayer(
            EntityRendererProvider.Context context,
            M model,
            float shadowRadius,
            CallbackInfo ci
    ) {
        if (model instanceof HumanoidModel<?>) {
            this.addLayer(new LimbJointRenderLayer((RenderLayerParent) this));
        }
    }
}
