package arsenal.firework_rework.mixin;

import arsenal.firework_rework.enchantment.ModEnchantments;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin {

    @Inject(method = "shoot", at = @At("HEAD"), cancellable = true)
    private static void shotgunShoot(
            World world,
            LivingEntity shooter,
            Hand hand,
            ItemStack crossbow,
            ItemStack projectile,
            float soundPitch,
            boolean creative,
            float speed,
            float divergence,
            float simulated,
            CallbackInfo ci
    ) {

        int shotgunLevel = EnchantmentHelper.getLevel(ModEnchantments.SHOTGUN, crossbow);
        int boostLevel = EnchantmentHelper.getLevel(ModEnchantments.ROCKET_BOOST, crossbow);

        if (world.isClient()) return;
        if (!(shooter instanceof PlayerEntity player)) return;

        // No enchants = vanilla
        if (shotgunLevel <= 0 && boostLevel <= 0) return;

        // Rocket boost tags firework ammo
        if (boostLevel > 0) {
            projectile.getOrCreateNbt().putInt("RocketBoostLevel", boostLevel);
            projectile.getOrCreateNbt().putBoolean("RocketBoost", true);
        }

        // No shotgun? let vanilla continue
        if (shotgunLevel <= 0) return;

        // Shotgun takes over
        ci.cancel();

        for (int i = 0; i < shotgunLevel + 2; i++) {

            PersistentProjectileEntity arrow =
                    CrossbowAccessor.invokeCreateArrow(world, shooter, crossbow, projectile);

            if (i > 0) {
                arrow.pickupType = PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY;
            }

            float spread = (i - ((shotgunLevel + 1) / 2f)) * 6f;
            spread += (world.random.nextFloat() - 0.5f) * 4f;

            Vec3d vec3d = shooter.getOppositeRotationVector(1.0F);

            Quaternionf quaternionf = (new Quaternionf()).setAngleAxis(
                    (double)(spread * 0.017453292F),
                    vec3d.x,
                    vec3d.y,
                    vec3d.z
            );

            Vec3d vec3d2 = shooter.getRotationVec(1.0F);
            Vector3f vector3f = vec3d2.toVector3f().rotate(quaternionf);

            arrow.setVelocity(
                    vector3f.x(),
                    vector3f.y(),
                    vector3f.z(),
                    speed,
                    divergence
            );

            world.spawnEntity(arrow);
        }

        crossbow.damage(1, shooter, e -> e.sendToolBreakStatus(hand));
    }
}