package dev.anvilcraft.enderplus.data;

import dev.anvilcraft.lib.v2.registrum.providers.ProviderType;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumItemModelGenerator;
import dev.anvilcraft.enderplus.AnvilcraftEnderplus;
import dev.anvilcraft.enderplus.data.lang.AddonLangHandler;
import dev.anvilcraft.enderplus.enchantment.EnchantmentEffects;
import dev.anvilcraft.enderplus.init.AddonItems;
import net.minecraft.core.registries.Registries;

import static dev.anvilcraft.enderplus.AnvilcraftEnderplus.REGISTRATE;

public class AddonDatagen {
    /**
     * 初始化生成器
     */
    public static void init() {
        REGISTRATE.addDataGenerator(ProviderType.LANG, AddonLangHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.ITEM_MODEL, (RegistrumItemModelGenerator generator) -> {
            generator.createWithExistingModel(AddonItems.Magnet.get(), AnvilcraftEnderplus.of("item/magnet"));
            generator.createWithExistingModel(AddonItems.ENDER_AMULET.get(), AnvilcraftEnderplus.of("item/ender_amulet"));
        });
        REGISTRATE.getDataGenInitializer().add(
                Registries.ENCHANTMENT,
                EnchantmentEffects::bootstrap
        );
    }
}
