package fuzs.bloomcraft.common.client.renderer.entity;

import fuzs.bloomcraft.common.client.model.geom.ModModelLayers;
import fuzs.bloomcraft.common.client.renderer.entity.layer.CluckbloomBlockStateLayer;
import fuzs.bloomcraft.common.client.renderer.entity.state.CluckbloomRenderState;
import fuzs.bloomcraft.common.world.entity.animal.chicken.Cluckbloom;
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
import net.minecraft.client.model.animal.chicken.BabyChickenModel;
import net.minecraft.client.model.animal.chicken.ChickenModel;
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
import net.minecraft.util.Mth;

public class CluckbloomRenderer extends AgeableMobRenderer<Cluckbloom, CluckbloomRenderState, ChickenModel> {
    private final BlockModelResolver blockModelResolver;

    public CluckbloomRenderer(Context context) {
        super(context,
                new AdultChickenModel(context.bakeLayer(ModModelLayers.CLUCKBLOOM)),
                new BabyChickenModel(context.bakeLayer(ModModelLayers.CLUCKBLOOM_BABY)),
                0.3F);
        this.blockModelResolver = context.getBlockModelResolver();
        this.addLayer(new CluckbloomBlockStateLayer(this));
    }

    public static LayerDefinition createBodyLayer() {
        return AdultChickenModel.createBodyLayer().apply((MeshDefinition meshDefinition) -> {
            PartDefinition partDefinition = meshDefinition.getRoot();
            // Pin the rotation point attached to the body, so it does not float in the air.
            partDefinition.addOrReplaceChild("left_wing",
                    CubeListBuilder.create().texOffs(24, 13).addBox(0.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F),
                    PartPose.offset(3.0F, 13.0F, 0.0F));
            partDefinition.addOrReplaceChild("right_wing",
                    CubeListBuilder.create().texOffs(24, 13).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F),
                    PartPose.offset(-3.0F, 13.0F, 0.0F));
            return meshDefinition;
        });
    }

    @Override
    public Identifier getTextureLocation(CluckbloomRenderState state) {
        return state.variant == null ? MissingTextureAtlasSprite.getLocation() :
                state.isBaby ? state.variant.babyTexture().texturePath() : state.variant.adultTexture().texturePath();
    }

    @Override
    public CluckbloomRenderState createRenderState() {
        return new CluckbloomRenderState();
    }

    @Override
    public void extractRenderState(Cluckbloom cluckbloom, CluckbloomRenderState state, float partialTick) {
        super.extractRenderState(cluckbloom, state, partialTick);
        state.flap = Mth.lerp(partialTick, cluckbloom.oFlap, cluckbloom.flap);
        state.flapSpeed = Mth.lerp(partialTick, cluckbloom.oFlapSpeed, cluckbloom.flapSpeed);
        state.variant = cluckbloom.getFlowerVariant().value();
        this.blockModelResolver.update(state.blockModel,
                cluckbloom.getFlowerVariant().value().blockState(),
                MushroomCowRenderer.BLOCK_DISPLAY_CONTEXT);
    }
}
