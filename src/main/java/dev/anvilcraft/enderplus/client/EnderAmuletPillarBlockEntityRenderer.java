package dev.anvilcraft.enderplus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.anvilcraft.enderplus.init.blocks.ender_amulet_pillar.EnderAmuletPillarBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 末影护符柱上挂载护符的 26.4 客户端渲染器。 */
public class EnderAmuletPillarBlockEntityRenderer
    implements BlockEntityRenderer<EnderAmuletPillarBlockEntity, EnderAmuletPillarBlockEntityRenderer.State> {

    private final ItemModelResolver itemModelResolver;

    public EnderAmuletPillarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(
        EnderAmuletPillarBlockEntity blockEntity,
        State state,
        float partialTick,
        net.minecraft.world.phys.Vec3 cameraPosition,
        ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPosition, crumblingOverlay);
        state.amulets.clear();

        long seed = blockEntity.getBlockPos().asLong();
        for (Map.Entry<Direction, List<ItemStack>> entry : blockEntity.getAmuletsBySide().entrySet()) {
            Direction side = entry.getKey();
            List<ItemStack> sideList = entry.getValue();
            for (int index = 0; index < sideList.size(); index++) {
                ItemStack stack = sideList.get(index);
                if (stack.isEmpty()) {
                    continue;
                }

                float y = EnderAmuletPillarBlockEntity.AMULET_Y_TOP
                    - index * EnderAmuletPillarBlockEntity.AMULET_Y_SPACING;
                float x = 0.5F;
                float z = 0.5F;
                float rotation = 0.0F;
                switch (side) {
                    case SOUTH -> {
                        z += EnderAmuletPillarBlockEntity.AMULET_RADIUS;
                    }
                    case EAST -> {
                        x += EnderAmuletPillarBlockEntity.AMULET_RADIUS;
                        rotation = 90.0F;
                    }
                    case NORTH -> {
                        z -= EnderAmuletPillarBlockEntity.AMULET_RADIUS;
                        rotation = 180.0F;
                    }
                    case WEST -> {
                        x -= EnderAmuletPillarBlockEntity.AMULET_RADIUS;
                        rotation = 270.0F;
                    }
                    default -> {
                        continue;
                    }
                }

                ItemStackRenderState itemState = new ItemStackRenderState();
                int itemSeed = (int) (seed + side.get2DDataValue() * 1000L + index);
                itemModelResolver.updateForTopItem(
                    itemState,
                    stack,
                    ItemDisplayContext.FIXED,
                    blockEntity.getLevel(),
                    null,
                    itemSeed
                );
                state.amulets.add(new DisplayedAmulet(itemState, x, y, z, rotation));
            }
        }
    }

    @Override
    public void submit(
        State state,
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        CameraRenderState cameraRenderState
    ) {
        for (DisplayedAmulet amulet : state.amulets) {
            poseStack.pushPose();
            poseStack.translate(amulet.x, amulet.y, amulet.z);
            poseStack.rotateDegrees(Axis.YP, amulet.rotation);
            poseStack.scale(
                EnderAmuletPillarBlockEntity.AMULET_SCALE,
                EnderAmuletPillarBlockEntity.AMULET_SCALE,
                EnderAmuletPillarBlockEntity.AMULET_SCALE
            );
            amulet.itemState.submit(
                poseStack,
                submitNodeCollector,
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                net.minecraft.client.renderer.entity.state.EntityRenderState.NO_OUTLINE
            );
            poseStack.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    public static final class State extends BlockEntityRenderState {
        private final List<DisplayedAmulet> amulets = new ArrayList<>();
    }

    private record DisplayedAmulet(ItemStackRenderState itemState, float x, float y, float z, float rotation) {
    }
}
