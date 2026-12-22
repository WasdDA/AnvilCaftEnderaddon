package dev.anvilcraft.enderplus.init;

import dev.anvilcraft.enderplus.AnvilcraftEnderplus;
import dev.dubhe.anvilcraft.api.amulet.Amulet;
import dev.dubhe.anvilcraft.init.registry.ModRegistryKeys;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonAmulets {
    private static final DeferredRegister<Amulet> REGISTER =
            DeferredRegister.create(ModRegistryKeys.AMULET, AnvilcraftEnderplus.MOD_ID);

    // 抽奖通过效果标识判断是否已持有。末影护符自身不施加效果，实际效果由绑定的护符柱提供。
    public static final DeferredHolder<Amulet, Amulet> ENDER = REGISTER.register(
            "ender", () -> Amulet.of((entity, amulet, context) -> {}));

    public static void register(IEventBus modEventBus) {
        REGISTER.register(modEventBus);
    }
}
