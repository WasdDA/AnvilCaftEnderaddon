package dev.anvilcraft.enderplus.client;

import dev.anvilcraft.enderplus.AnvilcraftEnderplus;
import dev.anvilcraft.enderplus.init.AddonBlocks;
import dev.anvilcraft.enderplus.init.AddonEntities;
import dev.anvilcraft.enderplus.client.tooltip.EnderPoleTooltipProvider;
import dev.dubhe.anvilcraft.api.tooltip.HudTooltipManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@Mod(value = AnvilcraftEnderplus.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = AnvilcraftEnderplus.MOD_ID, value = Dist.CLIENT)
public class AnvilcraftEnderplusClient {
    private static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS =
        DependentDeferredRegister.createBlockEntityRenderers(AnvilcraftEnderplus.MOD_ID);
    private static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
        DependentDeferredRegister.createEntityRenderers(AnvilcraftEnderplus.MOD_ID);

    static {
        BLOCK_ENTITY_RENDERERS.registerRenderer(
            AddonBlocks.ENDER_AMULET_PILLAR_ENTITY,
            EnderAmuletPillarBlockEntityRenderer::new
        );
        ENTITY_RENDERERS.registerRenderer(
            AddonEntities.FALLING_GIANT_SPECTRAL_ANVIL,
            context -> new FallingBlockRenderer(context)
        );
    }

    public AnvilcraftEnderplusClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(KeyBindings::onRegisterKeyMappings);
        BLOCK_ENTITY_RENDERERS.register(modBus);
        ENTITY_RENDERERS.register(modBus);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        AnvilcraftEnderplus.LOGGER.info("HELLO FROM CLIENT SETUP");
        AnvilcraftEnderplus.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        // 末影输电杆：与原版输电杆一致，持铁砧锤查看时显示电网信息 HUD tooltip
        HudTooltipManager.INSTANCE.registerBlockEntityTooltip(new EnderPoleTooltipProvider());
    }

}
