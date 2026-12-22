package dev.anvilcraft.enderplus.gametest;

import dev.anvilcraft.enderplus.init.blocks.ender_transmission_pole.EnderPoleLinkCountGameTest;
import dev.anvilcraft.enderplus.init.blocks.ender_transmission_pole.EnderPoleChunkLoaderGameTest;
import dev.anvilcraft.enderplus.AnvilcraftEnderplus;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Consumer;

public class AddonGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> TESTS =
            DeferredRegister.create(Registries.TEST_FUNCTION, AnvilcraftEnderplus.MOD_ID);

    public static void register(IEventBus bus) {
        var enderAmuletAcquisition = new EnderAmuletAcquisitionGameTest();
        TESTS.register("enderman_damage_matches_ender_definition", () -> enderAmuletAcquisition::endermanDamageMatchesEnderDefinition);
        TESTS.register("raffle_grants_ender_amulet_at_hundred_percent", () -> enderAmuletAcquisition::raffleGrantsEnderAmuletAtHundredPercent);
        TESTS.register("raffle_probability_zero_when_amulet_in_main_inventory", () -> enderAmuletAcquisition::raffleProbabilityZeroWhenAmuletInMainInventory);
        TESTS.register("jewel_crafting_recipe_cached_for_ender_amulet", () -> enderAmuletAcquisition::jewelCraftingRecipeCachedForEnderAmulet);

        var enderAmuletBridge = new EnderAmuletBridgeGameTest();
        TESTS.register("bound_amulet_grants_hung_charm", () -> enderAmuletBridge::boundAmuletGrantsHungCharm);
        TESTS.register("bound_amulet_in_offhand_grants_hung_charm", () -> enderAmuletBridge::boundAmuletInOffhandGrantsHungCharm);
        TESTS.register("bound_amulet_in_main_inventory_grants_nothing", () -> enderAmuletBridge::boundAmuletInMainInventoryGrantsNothing);
        TESTS.register("unbound_amulet_grants_nothing", () -> enderAmuletBridge::unboundAmuletGrantsNothing);
        TESTS.register("air_right_click_unbinds_amulet", () -> enderAmuletBridge::airRightClickUnbindsAmulet);
        TESTS.register("bound_amulet_in_curios_charm_slot_grants_hung_charm", () -> enderAmuletBridge::boundAmuletInCuriosCharmSlotGrantsHungCharm);
        TESTS.register("bound_amulet_grants_hung_charm_cross_dimension", () -> enderAmuletBridge::boundAmuletGrantsHungCharmCrossDimension);

        var enderPoleChunkLoader = new EnderPoleChunkLoaderGameTest();
        TESTS.register("multiply_bound_unbind_releases_all_chunk_forces", () -> enderPoleChunkLoader::multiplyBoundUnbindReleasesAllChunkForces);

        var enderPoleLinkCount = new EnderPoleLinkCountGameTest();
        TESTS.register("link_count_reflects_bound_poles", () -> enderPoleLinkCount::linkCountReflectsBoundPoles);

        var giantSpectralAnvil = new GiantSpectralAnvilGameTest();
        TESTS.register("stays_floating_without_support_or_levitation", () -> giantSpectralAnvil::staysFloatingWithoutSupportOrLevitation);
        TESTS.register("breaking_outer_part_drops_one_spectral_anvil", () -> giantSpectralAnvil::breakingOuterPartDropsOneSpectralAnvil);
        TESTS.register("magnet_levitation_releases_ghost_on_demagnetize", () -> giantSpectralAnvil::magnetLevitationReleasesGhostOnDemagnetize);
        TESTS.register("portal_conversion_distribution", () -> giantSpectralAnvil::portalConversionDistribution);
        TESTS.register("spectral_anvil_land_places_full_structure", () -> giantSpectralAnvil::spectralAnvilLandPlacesFullStructure);
        TESTS.register("giant_anvil_teleports_through_end_portal", () -> giantSpectralAnvil::giantAnvilTeleportsThroughEndPortal);

        TESTS.register(bus);
        bus.addListener(AddonGameTests::registerInstances);
    }

    private static void registerInstances(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(AnvilcraftEnderplus.of("default"));
        var data = new TestData<>(environment, AnvilcraftEnderplus.of("amulet_bridge"), 100, 0, true);
        for (var test : TESTS.getEntries()) {
            event.registerTest(test.getId(), new FunctionGameTestInstance(test.key(), data));
        }
    }
}
