package fuzs.bloomcraft.common.world.entity.ai.goal;

import fuzs.puzzleslib.common.api.util.v1.EntityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public abstract class BlockTrailRandomStrollGoal extends WaterAvoidingRandomStrollGoal {
    private final int randomChance;

    public BlockTrailRandomStrollGoal(PathfinderMob pathfinderMob, double speedModifier) {
        this(pathfinderMob, speedModifier, 1000);
    }

    public BlockTrailRandomStrollGoal(PathfinderMob pathfinderMob, double speedModifier, int randomChance) {
        super(pathfinderMob, speedModifier);
        this.randomChance = randomChance;
    }

    protected abstract BlockState getBlockState();

    @Override
    public void tick() {
        ServerLevel serverLevel = getServerLevel(this.mob);
        if (EntityHelper.isMobGriefingAllowed(serverLevel, this.mob)) {
            if (!this.mob.isBaby() && serverLevel.getRandom().nextInt(this.randomChance) == 0
                    && this.mob.getDeltaMovement().lengthSqr() > 1.0E-5F) {
                BlockPos blockPos = this.mob.blockPosition();
                BlockState blockState = this.getBlockState();
                if (serverLevel.getBlockState(blockPos).isAir() && blockState.canSurvive(serverLevel, blockPos)) {
                    serverLevel.setBlockAndUpdate(blockPos, blockState);
                    BlockSoundSet soundSet = blockState.getSounds(serverLevel);
                    // copied from placing block item
                    soundSet.placeSound().ifPresent(sound -> serverLevel.playSound(null,
                            blockPos,
                            sound.value(),
                            SoundSource.BLOCKS,
                            (soundSet.volume() + 1.0F) / 2.0F,
                            soundSet.pitch() * 0.8F));
                    serverLevel.gameEvent(GameEvent.BLOCK_PLACE, blockPos, GameEvent.Context.of(this.mob, blockState));
                }
            }
        }
    }
}
