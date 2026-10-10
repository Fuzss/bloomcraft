package fuzs.bloomcraft.common.init;

import fuzs.bloomcraft.common.Bloomcraft;
import fuzs.bloomcraft.common.world.entity.animal.MobVariant;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class CluckbloomVariants {
    public static final ResourceKey<Registry<MobVariant>> REGISTRY_KEY = ResourceKey.createRegistryKey(Bloomcraft.id(
            "cluckbloom_variant"));
    public static final ResourceKey<MobVariant> ALLIUM = register("allium");
    public static final ResourceKey<MobVariant> AZURE_BLUET = register("azure_bluet");
    public static final ResourceKey<MobVariant> BLUE_ORCHID = register("blue_orchid");
    public static final ResourceKey<MobVariant> BUTTERCUP = register("buttercup");
    public static final ResourceKey<MobVariant> CORNFLOWER = register("cornflower");
    public static final ResourceKey<MobVariant> DANDELION = register("dandelion");
    public static final ResourceKey<MobVariant> EYEBLOSSOM = register("eyeblossom");
    public static final ResourceKey<MobVariant> GOLDEN_DANDELION = register("golden_dandelion");
    public static final ResourceKey<MobVariant> LILY_OF_THE_VALLEY = register("lily_of_the_valley");
    public static final ResourceKey<MobVariant> ORANGE_TULIP = register("orange_tulip");
    public static final ResourceKey<MobVariant> OXEYE_DAISY = register("oxeye_daisy");
    public static final ResourceKey<MobVariant> PINK_DAISY = register("pink_daisy");
    public static final ResourceKey<MobVariant> PINK_TULIP = register("pink_tulip");
    public static final ResourceKey<MobVariant> POPPY = register("poppy");
    public static final ResourceKey<MobVariant> RED_TULIP = register("red_tulip");
    public static final ResourceKey<MobVariant> TORCHFLOWER = register("torchflower");
    public static final ResourceKey<MobVariant> WHITE_TULIP = register("white_tulip");
    public static final ResourceKey<MobVariant> WITHER_ROSE = register("wither_rose");

    private static ResourceKey<MobVariant> register(String path) {
        return ResourceKey.create(REGISTRY_KEY, Bloomcraft.id(path));
    }

    public static void bootstrap(BootstrapContext<MobVariant> context) {
        register(context, ALLIUM, Blocks.ALLIUM);
        register(context, AZURE_BLUET, Blocks.AZURE_BLUET);
        register(context, BLUE_ORCHID, Blocks.BLUE_ORCHID);
        register(context, BUTTERCUP, ModBlocks.BUTTERCUP.value());
        register(context, CORNFLOWER, Blocks.CORNFLOWER);
        register(context, DANDELION, Blocks.DANDELION);
        register(context, EYEBLOSSOM, Blocks.OPEN_EYEBLOSSOM);
        register(context, GOLDEN_DANDELION, Blocks.GOLDEN_DANDELION);
        register(context, LILY_OF_THE_VALLEY, Blocks.LILY_OF_THE_VALLEY);
        register(context, ORANGE_TULIP, Blocks.ORANGE_TULIP);
        register(context, OXEYE_DAISY, Blocks.OXEYE_DAISY);
        register(context, PINK_DAISY, ModBlocks.PINK_DAISY.value());
        register(context, PINK_TULIP, Blocks.PINK_TULIP);
        register(context, POPPY, Blocks.POPPY);
        register(context, RED_TULIP, Blocks.RED_TULIP);
        register(context, TORCHFLOWER, Blocks.TORCHFLOWER);
        register(context, WHITE_TULIP, Blocks.WHITE_TULIP);
        register(context, WITHER_ROSE, Blocks.WITHER_ROSE);
    }

    private static void register(BootstrapContext<MobVariant> context, ResourceKey<MobVariant> key, Block block) {
        context.register(key,
                MobVariant.create(ModEntityTypes.CLUCKBLOOM_ENTITY_TYPE, key.identifier().getPath(), block));
    }
}
