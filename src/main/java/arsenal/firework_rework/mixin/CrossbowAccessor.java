package arsenal.firework_rework.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CrossbowItem.class)
public interface CrossbowAccessor {

    @Invoker("createArrow")
    static PersistentProjectileEntity invokeCreateArrow(
            World world,
            LivingEntity shooter,
            ItemStack crossbow,
            ItemStack projectile
    ) {
        throw new AssertionError();
    }
}