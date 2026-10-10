package fuzs.bloomcraft.common.world.entity.animal.chicken;

import fuzs.bloomcraft.common.Bloomcraft;
import fuzs.bloomcraft.common.init.CluckbloomVariants;
import fuzs.bloomcraft.common.init.ModDataComponentTypes;
import fuzs.bloomcraft.common.init.ModEntityDataSerializers;
import fuzs.bloomcraft.common.world.entity.ai.goal.BlockTrailRandomStrollGoal;
import fuzs.bloomcraft.common.world.entity.animal.MobVariant;
import fuzs.bloomcraft.common.world.entity.animal.MobVariantUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SpellParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.NoSuchElementException;
import java.util.UUID;

public class Cluckbloom extends Chicken implements Shearable {
    public static final EntityDataAccessor<Holder<MobVariant>> DATA_VARIANT_ID = SynchedEntityData.defineId(
            Cluckbloom.class,
            ModEntityDataSerializers.CLUCKBLOOM_VARIANT_ENTITY_DATA_SERIALIZER.value());

    @Nullable
    private UUID lastLightningBoltUUID;

    public Cluckbloom(EntityType<? extends Chicken> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(WaterAvoidingRandomStrollGoal.class::isInstance);
        this.goalSelector.addGoal(5, new BlockTrailRandomStrollGoal(this, 1.0) {
            @Override
            protected BlockState getBlockState() {
                return ((Cluckbloom) this.mob).getFlowerVariant().value().blockState();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        Registry<MobVariant> registry = this.registryAccess()
                .lookupOrThrow(CluckbloomVariants.CLUCKBLOOM_VARIANT_KEY);
        builder.define(DATA_VARIANT_ID, registry.getAny().orElseThrow());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand interactionHand) {
        ItemStack itemInHand = player.getItemInHand(interactionHand);
        // need both checks for clients, do not use age getter as it will never return zero
        if (itemInHand.is(Items.BOWL) && !this.isBaby() && this.age == 0) {
            Block block = this.getFlowerVariant().value().blockState().getBlock();
            if (block instanceof SuspiciousEffectHolder suspiciousEffectHolder) {

                if (this.level() instanceof ServerLevel serverLevel) {
                    SuspiciousStewEffects stewEffects = suspiciousEffectHolder.getSuspiciousEffects();
                    ItemStack itemStack = new ItemStack(Items.SUSPICIOUS_STEW);
                    itemStack.set(DataComponents.SUSPICIOUS_STEW_EFFECTS, stewEffects);

                    ItemStack newItemInHand = ItemUtils.createFilledResult(itemInHand, player, itemStack, false);
                    player.setItemInHand(interactionHand, newItemInHand);

                    // use this as a cooldown, it will tick down to zero again
                    this.setAge(6000);

                    SpellParticleOption spellParticleOption = SpellParticleOption.create(ParticleTypes.EFFECT,
                            -1,
                            1.0F);
                    for (int j = 0; j < 4; j++) {
                        serverLevel.addParticle(spellParticleOption,
                                this.getX() + this.random.nextDouble() / 2.0,
                                this.getY(0.5),
                                this.getZ() + this.random.nextDouble() / 2.0,
                                0.0,
                                this.random.nextDouble() / 5.0,
                                0.0);
                    }

                    this.playSound(SoundEvents.MOOSHROOM_MILK_SUSPICIOUSLY, 1.0F, 1.0F);
                }

                return InteractionResult.SUCCESS;
            }

            return InteractionResult.PASS;
        } else if (itemInHand.is(Items.SHEARS) && this.readyForShearing()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                this.shear(serverLevel, SoundSource.PLAYERS, itemInHand);
                this.gameEvent(GameEvent.SHEAR, player);
                itemInHand.hurtAndBreak(1, player, interactionHand.asEquipmentSlot());
            }

            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(player, interactionHand);
        }
    }

    @Override
    public void aiStep() {
        // prevent chicken from laying an egg
        this.eggTime = 6000;
        super.aiStep();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData spawnGroupData) {
        Holder<MobVariant> variant;
        if (spawnGroupData instanceof MobVariantUtil.VariantGroupData variantGroupData) {
            variant = variantGroupData.variant;
        } else {
            Holder<Biome> biome = level.getBiome(this.blockPosition());
            variant = MobVariantUtil.getSpawnVariant(this.registryAccess()
                    .lookupOrThrow(CluckbloomVariants.CLUCKBLOOM_VARIANT_KEY), biome, level.getRandom());
            spawnGroupData = new MobVariantUtil.VariantGroupData(variant);
        }

        this.setFlowerVariant(variant);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }

    @Override
    public void thunderHit(ServerLevel serverLevel, LightningBolt lightningBolt) {
        UUID uuid = lightningBolt.getUUID();
        if (!uuid.equals(this.lastLightningBoltUUID)) {
            Registry<MobVariant> registry = this.registryAccess()
                    .lookupOrThrow(CluckbloomVariants.CLUCKBLOOM_VARIANT_KEY);
            int newIndex = (registry.getIdOrThrow(this.getFlowerVariant().value()) + 1) % registry.size();
            this.setFlowerVariant(registry.get(newIndex).orElseThrow(NoSuchElementException::new));
            this.lastLightningBoltUUID = uuid;
            this.playSound(SoundEvents.MOOSHROOM_CONVERT, 2.0F, 1.0F);
        }
    }

    @Override
    public void shear(ServerLevel serverLevel, SoundSource soundSource, ItemStack shearsItemStack) {
        serverLevel.playSound(null, this, SoundEvents.MOOSHROOM_SHEAR, soundSource, 1.0F, 1.0F);
        this.convertTo(EntityTypes.CHICKEN, ConversionParams.single(this, false, false), (Chicken chicken) -> {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION,
                    this.getX(),
                    this.getY(0.5),
                    this.getZ(),
                    1,
                    0.0,
                    0.0,
                    0.0,
                    0.0);
            this.dropFromShearingLootTable(serverLevel,
                    this.getFlowerVariant().value().shearingLootTable(),
                    shearsItemStack,
                    (ServerLevel serverLevelX, ItemStack itemStackX) -> {
                        for (int i = 0; i < itemStackX.getCount(); i++) {
                            serverLevelX.addFreshEntity(new ItemEntity(serverLevelX,
                                    this.getX(),
                                    this.getY(1.0),
                                    this.getZ(),
                                    itemStackX.copyWithCount(1)));
                        }
                    });
        });
    }

    @Override
    public boolean readyForShearing() {
        return this.isAlive() && !this.isBaby();
    }

    public void setFlowerVariant(Holder<MobVariant> variant) {
        this.entityData.set(DATA_VARIANT_ID, variant);
    }

    public Holder<MobVariant> getFlowerVariant() {
        return this.entityData.get(DATA_VARIANT_ID);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        super.addAdditionalSaveData(valueOutput);
        valueOutput.store(Bloomcraft.id("variant").toString(),
                MobVariant.codec(CluckbloomVariants.CLUCKBLOOM_VARIANT_KEY),
                this.getFlowerVariant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
        super.readAdditionalSaveData(valueInput);
        valueInput.read(Bloomcraft.id("variant").toString(),
                MobVariant.codec(CluckbloomVariants.CLUCKBLOOM_VARIANT_KEY)).ifPresent(this::setFlowerVariant);
    }

    @Nullable
    @Override
    public <T> T get(DataComponentType<? extends T> dataComponentType) {
        if (dataComponentType == ModDataComponentTypes.CLUCKBLOOM_VARIANT_DATA_COMPONENT_TYPE.value()) {
            return castComponentValue((DataComponentType<T>) dataComponentType, this.getFlowerVariant());
        } else {
            return super.get(dataComponentType);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter dataComponentGetter) {
        this.applyImplicitComponentIfPresent(dataComponentGetter,
                ModDataComponentTypes.CLUCKBLOOM_VARIANT_DATA_COMPONENT_TYPE.value());
        super.applyImplicitComponents(dataComponentGetter);
    }

    @Override
    protected <T> boolean applyImplicitComponent(DataComponentType<T> dataComponentType, T object) {
        if (dataComponentType == ModDataComponentTypes.CLUCKBLOOM_VARIANT_DATA_COMPONENT_TYPE.value()) {
            this.setFlowerVariant(castComponentValue(ModDataComponentTypes.CLUCKBLOOM_VARIANT_DATA_COMPONENT_TYPE.value(),
                    object));
            return true;
        } else {
            return super.applyImplicitComponent(dataComponentType, object);
        }
    }

    @Nullable
    @Override
    public Cluckbloom getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Cluckbloom cluckbloom = (Cluckbloom) this.getType().create(level, EntitySpawnReason.BREEDING);
        if (cluckbloom != null) {
            cluckbloom.setFlowerVariant(this.getFlowerVariant());
        }

        return cluckbloom;
    }
}
