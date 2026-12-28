package de.srendi.advancedperipherals.common.blocks.blockentities;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import de.srendi.advancedperipherals.common.addons.computercraft.peripheral.DistanceDetectorPeripheral;
import de.srendi.advancedperipherals.common.blocks.base.PeripheralBlockEntity;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.common.setup.APBlockEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class DistanceDetectorEntity extends PeripheralBlockEntity<DistanceDetectorPeripheral> {

    private volatile float maxRange = APConfig.PERIPHERALS_CONFIG.distanceDetectorRange.get().floatValue();
    private volatile float currentDistance = -1;
    private volatile boolean showLaser = true;

    private int lerpSteps = 0;
    public float currentDistanceLerped = 0;
    public float currentDistanceO = 0;

    public DistanceDetectorEntity(BlockPos pos, BlockState state) {
        super(APBlockEntityTypes.DISTANCE_DETECTOR.get(), pos, state);
    }

    @Override
    @NotNull
    protected DistanceDetectorPeripheral buildPeripheral() {
        return new DistanceDetectorPeripheral(this);
    }

    public float getMaxRange() {
        return this.maxRange;
    }

    public void setMaxRange(float maxRange) {
        this.maxRange = Math.min(Math.max(maxRange, 0), APConfig.PERIPHERALS_CONFIG.distanceDetectorRange.get().floatValue());
    }

    public boolean detected() {
        return this.currentDistance != -1f;
    }

    public float getCurrentDistance() {
        return this.currentDistance;
    }

    public void setCurrentDistance(float currentDistance) {
        this.currentDistance = currentDistance;
    }

    public boolean getShowLaser() {
        return this.showLaser;
    }

    public void setShowLaser(boolean showLaser) {
        this.showLaser = showLaser;
    }

    @Override
    protected void loadAdditional(@NotNull ValueInput input) {
        this.setMaxRange(input.getFloatOr("maxRange", this.maxRange));
        this.currentDistance = input.getFloatOr("currentDistance", -1);
        this.lerpSteps = 2;
        this.showLaser = input.getBooleanOr("showLaser", true);
        super.loadAdditional(input);
    }

    @Override
    protected void saveShared(@NotNull ValueOutput output) {
        super.saveShared(output);
        output.putFloat("maxRange", this.maxRange);
        output.putFloat("currentDistance", this.currentDistance);
        output.putBoolean("showLaser", this.showLaser);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public <U extends BlockEntity> void handleTick(Level level, BlockState state, BlockEntityType<U> type) {
        super.handleTick(level, state, type);
        if (!level.isClientSide()) {
            return;
        }
        this.currentDistanceO = this.currentDistanceLerped;
        if (this.lerpSteps > 0) {
            float dt = 1.0f / this.lerpSteps;
            this.lerpSteps--;
            float distance = this.currentDistance;
            this.currentDistanceLerped = Mth.lerp(dt, this.currentDistanceLerped, distance == -1 ? this.getMaxRange() : distance);
        }
    }
}
