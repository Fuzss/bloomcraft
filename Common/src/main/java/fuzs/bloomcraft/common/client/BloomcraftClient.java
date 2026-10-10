package fuzs.bloomcraft.common.client;

import fuzs.bloomcraft.common.client.model.geom.ModModelLayers;
import fuzs.bloomcraft.common.client.renderer.entity.CluckbloomRenderer;
import fuzs.bloomcraft.common.client.renderer.entity.MoobloomRenderer;
import fuzs.bloomcraft.common.init.ModEntityTypes;
import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.core.v1.context.EntityRenderersContext;
import fuzs.puzzleslib.common.api.client.core.v1.context.LayerDefinitionsContext;
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
import net.minecraft.client.model.animal.chicken.BabyChickenModel;
import net.minecraft.client.model.animal.cow.BabyCowModel;
import net.minecraft.client.model.animal.cow.CowModel;

public class BloomcraftClient implements ClientModConstructor {

    @Override
    public void onRegisterEntityRenderers(EntityRenderersContext context) {
        context.registerEntityRenderer(ModEntityTypes.MOOBLOOM_ENTITY_TYPE.value(), MoobloomRenderer::new);
        context.registerEntityRenderer(ModEntityTypes.CLUCKBLOOM_ENTITY_TYPE.value(), CluckbloomRenderer::new);
    }

    @Override
    public void onRegisterLayerDefinitions(LayerDefinitionsContext context) {
        context.registerLayerDefinition(ModModelLayers.MOOBLOOM, CowModel::createBodyLayer);
        context.registerLayerDefinition(ModModelLayers.MOOBLOOM_BABY, BabyCowModel::createBodyLayer);
        context.registerLayerDefinition(ModModelLayers.CLUCKBLOOM, AdultChickenModel::createBodyLayer);
        context.registerLayerDefinition(ModModelLayers.CLUCKBLOOM_BABY, BabyChickenModel::createBodyLayer);
    }
}
