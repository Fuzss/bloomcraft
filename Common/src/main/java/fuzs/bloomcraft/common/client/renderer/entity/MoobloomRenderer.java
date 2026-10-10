package fuzs.bloomcraft.common.client.renderer.entity;

import fuzs.bloomcraft.common.client.model.geom.ModModelLayers;
import fuzs.bloomcraft.common.client.renderer.entity.layer.MoobloomBlockStateLayer;
import fuzs.bloomcraft.common.client.renderer.entity.state.MoobloomRenderState;
import fuzs.bloomcraft.common.world.entity.animal.cow.Moobloom;
import net.minecraft.client.model.animal.cow.BabyCowModel;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MushroomCowRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.Identifier;

public class MoobloomRenderer extends AgeableMobRenderer<Moobloom, MoobloomRenderState, CowModel> {
    private final BlockModelResolver blockModelResolver;

    public MoobloomRenderer(Context context) {
        super(context,
                new CowModel(context.bakeLayer(ModModelLayers.MOOBLOOM)),
                new BabyCowModel(context.bakeLayer(ModModelLayers.MOOBLOOM_BABY)),
                0.7F);
        this.blockModelResolver = context.getBlockModelResolver();
        this.addLayer(new MoobloomBlockStateLayer(this));
    }

    public static LayerDefinition createBodyLayer() {
        return CowModel.createBodyLayer().apply((MeshDefinition meshDefinition) -> {
            PartDefinition partDefinition = meshDefinition.getRoot();
            // Remove the udder part definition.
            partDefinition.addOrReplaceChild("body",
                    CubeListBuilder.create().texOffs(18, 4).addBox(-6.0F, -10.0F, -7.0F, 12.0F, 18.0F, 10.0F),
                    PartPose.offsetAndRotation(0.0F, 5.0F, 2.0F, ((float) Math.PI / 2F), 0.0F, 0.0F));
            return meshDefinition;
        });
    }

    @Override
    public Identifier getTextureLocation(MoobloomRenderState state) {
        return state.variant == null ? MissingTextureAtlasSprite.getLocation() :
                state.isBaby ? state.variant.babyTexture().texturePath() : state.variant.adultTexture().texturePath();
    }

    @Override
    public MoobloomRenderState createRenderState() {
        return new MoobloomRenderState();
    }

    @Override
    public void extractRenderState(Moobloom moobloom, MoobloomRenderState state, float partialTick) {
        super.extractRenderState(moobloom, state, partialTick);
        state.variant = moobloom.getFlowerVariant().value();
        this.blockModelResolver.update(state.blockModel,
                moobloom.getFlowerVariant().value().blockState(),
                MushroomCowRenderer.BLOCK_DISPLAY_CONTEXT);
    }
}
