package fuzs.bloomcraft.common.init;

import fuzs.bloomcraft.common.world.entity.animal.MobVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;

public class ModDataComponentTypes {
    public static final Holder.Reference<DataComponentType<Holder<MobVariant>>> MOOBLOOM_VARIANT_DATA_COMPONENT_TYPE = ModRegistry.REGISTRIES.registerDataComponentType(
            "moobloom/variant",
            (DataComponentType.Builder<Holder<MobVariant>> builder) -> builder.persistent(MobVariant.codec(
                            MoobloomVariants.REGISTRY_KEY))
                    .networkSynchronized(MobVariant.streamCodec(MoobloomVariants.REGISTRY_KEY)));
    public static final Holder.Reference<DataComponentType<Holder<MobVariant>>> CLUCKBLOOM_VARIANT_DATA_COMPONENT_TYPE = ModRegistry.REGISTRIES.registerDataComponentType(
            "cluckbloom/variant",
            (DataComponentType.Builder<Holder<MobVariant>> builder) -> builder.persistent(MobVariant.codec(
                            CluckbloomVariants.REGISTRY_KEY))
                    .networkSynchronized(MobVariant.streamCodec(CluckbloomVariants.REGISTRY_KEY)));

    public static void bootstrap() {
        // NO-OP
    }
}
