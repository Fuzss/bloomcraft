package fuzs.bloomcraft.common.client.renderer.entity.state;

import fuzs.bloomcraft.common.world.entity.animal.MobVariant;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import org.jspecify.annotations.Nullable;

public class CluckbloomRenderState extends ChickenRenderState {
    public @Nullable MobVariant variant;
    public final BlockModelRenderState blockModel = new BlockModelRenderState();
}
