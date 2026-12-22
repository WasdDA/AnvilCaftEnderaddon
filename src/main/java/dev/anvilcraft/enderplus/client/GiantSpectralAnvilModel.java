package dev.anvilcraft.enderplus.client;

import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.model.IModelBuilder;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.SimpleUnbakedGeometry;

import java.util.function.Function;

final class GiantSpectralAnvilModel extends SimpleUnbakedGeometry<GiantSpectralAnvilModel> {
    static final IGeometryLoader<GiantSpectralAnvilModel> LOADER = (json, context) ->
        new GiantSpectralAnvilModel(ResourceLocation.parse(GsonHelper.getAsString(json, "parent")));

    private final ResourceLocation parent;

    private GiantSpectralAnvilModel(ResourceLocation parent) {
        this.parent = parent;
    }

    @Override
    protected void addQuads(
        IGeometryBakingContext context, IModelBuilder<?> builder, ModelBaker baker,
        Function<Material, TextureAtlasSprite> sprites, ModelState state
    ) {
        if (!(baker.getModel(parent) instanceof BlockModel model)) return;
        for (var element : model.getElements()) {
            element.faces.forEach((direction, face) -> {
                var sprite = sprites.apply(context.getMaterial(face.texture()));
                var quad = BlockModel.bakeFace(element, spectralFace(face), sprite, direction, state);
                if (face.cullForDirection() == null) {
                    builder.addUnculledFace(quad);
                } else {
                    builder.addCulledFace(state.getRotation().rotateTransform(face.cullForDirection()), quad);
                }
            });
        }
    }

    private static BlockElementFace spectralFace(BlockElementFace face) {
        if (!face.texture().equals("#side")) return face;

        // 巨型铁砧侧面展开图的砧面、砧腰、底座分界在 V=5.5、11.5。
        // 幻灵砧对应区域宽度分别为 16、8、12 像素，砧腰和底座两侧是透明留白。
        float[] original = face.uv().uvs;
        if (Math.max(original[1], original[3]) <= 5.5F) return face;

        boolean base = Math.min(original[1], original[3]) >= 11.5F;
        float[] uv = original.clone();
        for (int i = 0; i < uv.length; i += 2) {
            if (base) {
                uv[i] = Mth.clampedMap(uv[i], 1, 11, 2, 14);
                uv[i + 1] = Mth.clampedMap(uv[i + 1], 11.5F, 13.5F, 12, 16);
            } else {
                uv[i] = Mth.clampedMap(uv[i], 0, 13, 4, 12);
                uv[i + 1] = Mth.clampedMap(uv[i + 1], 5.5F, 11.5F, 6, 12);
            }
        }
        return new BlockElementFace(face.cullForDirection(), face.tintIndex(), face.texture(),
            new BlockFaceUV(uv, face.uv().rotation), face.faceData(), face.parent());
    }
}
