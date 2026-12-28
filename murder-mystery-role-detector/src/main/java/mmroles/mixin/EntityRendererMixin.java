package mmroles.mixin;

import mmroles.RoleManager;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    // Only changes the text of a name tag; visibility stays as the server set it.
    @Inject(method = "getNameTag", at = @At("RETURN"), cancellable = true)
    private void mmroles$tag(Entity entity, CallbackInfoReturnable<Component> cir) {
        if (entity instanceof Player player && cir.getReturnValue() != null) {
            cir.setReturnValue(RoleManager.decorate(cir.getReturnValue(), player.getGameProfile().name()));
        }
    }
}
