package arsenal.firework_rework.enchantment;

import arsenal.firework_rework.enchantment.custom.RocketBoostEnchantment;
import arsenal.firework_rework.enchantment.custom.ShotgunEnchantment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEnchantments {

    public static Enchantment ROCKET_BOOST;
    public static Enchantment SHOTGUN;

    public static void register() {
        System.out.println("Registering enchantments");

        ROCKET_BOOST = Registry.register(
                Registries.ENCHANTMENT,
                new Identifier("firework_rework", "rocket_boost"),
                new RocketBoostEnchantment()
        );

        SHOTGUN = Registry.register(
                Registries.ENCHANTMENT,
                new Identifier("firework_rework", "shotgun"),
                new ShotgunEnchantment()
        );
    }
}