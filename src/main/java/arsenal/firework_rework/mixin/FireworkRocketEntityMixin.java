package arsenal.firework_rework.mixin;

import arsenal.firework_rework.api.FireworkExplosionScheduler;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityMixin {

    @Inject(method = "explodeAndRemove", at = @At("HEAD"))
    private void launchPlayers(CallbackInfo ci) {

        FireworkRocketEntity rocket = (FireworkRocketEntity)(Object) this;

        if (rocket.getWorld().isClient()) return;

        ItemStack stack = rocket.getStack();
        if (stack == null || !stack.hasNbt()) return;

        NbtCompound nbt = stack.getNbt();

        World world = rocket.getWorld();

        int starCount = getFireworkStarCount(rocket);

        double starBonus = starCount * 0.2;
        double boostBonus = 0.0;

        boolean boosted = false;

        if (nbt != null && nbt.getBoolean("RocketBoost")) {
            boosted = true;
            boostBonus = nbt.getInt("RocketBoostLevel") * 0.3;
        }

        double powerMultiplier = 1.0 + starBonus + boostBonus;

        // ONLY override behavior if boosted
        if (boosted) {
            FireworkExplosionScheduler.schedule(rocket, starCount, powerMultiplier);
        }
    }

    private int getFireworkStarCount(FireworkRocketEntity rocket) {
        ItemStack stack = rocket.getStack();

        if (stack == null || !stack.hasNbt()) return 0;

        NbtCompound fireworks = stack.getSubNbt("Fireworks");
        if (fireworks == null) return 0;

        NbtList explosions = fireworks.getList("Explosions", 10);

        return explosions.size();
    }
}