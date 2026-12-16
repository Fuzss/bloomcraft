package fuzs.bloomcraft.common.client;

import fuzs.bloomcraft.common.client.model.geom.ModModelLayers;
import fuzs.bloomcraft.common.client.renderer.entity.CluckbloomRenderer;
import fuzs.bloomcraft.common.client.renderer.entity.MoobloomRenderer;
import fuzs.bloomcraft.common.init.ModEntityTypes;
import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.core.v1.context.BuiltInClientContentContext;
import fuzs.puzzleslib.common.api.client.core.v1.context.LayerDefinitionsContext;
import net.minecraft.client.model.animal.chicken.AdultChickenModel;
import net.minecraft.client.model.animal.chicken.BabyChickenModel;
import net.minecraft.client.model.animal.cow.BabyCowModel;
import net.minecraft.client.model.animal.cow.CowModel;

public class BloomcraftClient implements ClientModConstructor {

    @Override
    public void onRegisterBuiltInClientContent(BuiltInClientContentContext context) {
        context.registerEntityRenderer(ModEntityTypes.MOOBLOOM, MoobloomRenderer::new);
        context.registerEntityRenderer(ModEntityTypes.CLUCKBLOOM, CluckbloomRenderer::new);
    }

    @Override
    public void onRegisterLayerDefinitions(LayerDefinitionsContext context) {
        context.registerLayerDefinition(ModModelLayers.MOOBLOOM, CowModel::createBodyLayer);
        context.registerLayerDefinition(ModModelLayers.MOOBLOOM_BABY, BabyCowModel::createBodyLayer);
        context.registerLayerDefinition(ModModelLayers.CLUCKBLOOM, AdultChickenModel::createBodyLayer);
        context.registerLayerDefinition(ModModelLayers.CLUCKBLOOM_BABY, BabyChickenModel::createBodyLayer);
    }
}
