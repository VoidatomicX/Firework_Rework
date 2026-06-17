package arsenal.firework_rework.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntity.class)
public abstract class PlayerAirMovementMixin {

    @Inject(method = "travel", at = @At("HEAD"))
    private void airStrafe(Vec3d movementInput, CallbackInfo ci) {

        PlayerEntity player = (PlayerEntity)(Object)this;

        // Only affect normal air movement
        if (player.isOnGround()) return;
        if (player.isFallFlying()) return;
        if (player.isTouchingWater()) return;
        if (player.isInLava()) return;

        Vec3d velocity = player.getVelocity();

        // Air acceleration
        double accel = 0.08;

        // Forward/back movement
        if (movementInput.z != 0) {
            Vec3d forward = player.getRotationVec(1.0F)
                    .multiply(movementInput.z * accel);

            velocity = velocity.add(forward.x, 0, forward.z);
        }

        // Side movement
        if (movementInput.x != 0) {
            Vec3d right = player.getRotationVec(1.0F)
                    .crossProduct(new Vec3d(0, 1, 0))
                    .normalize()
                    .multiply(-movementInput.x * accel);

            velocity = velocity.add(right.x, 0, right.z);
        }

        player.setVelocity(velocity);
    }
}