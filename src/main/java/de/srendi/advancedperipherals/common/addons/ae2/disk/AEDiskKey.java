package de.srendi.advancedperipherals.common.addons.ae2.disk;

import net.minecraft.world.level.storage.ValueOutput;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dan200.computercraft.shared.util.NonNegativeId;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.List;

public final class AEDiskKey extends AEKey {
    public static final MapCodec<AEDiskKey> MAP_CODEC = RecordCodecBuilder.mapCodec(
        builder -> builder
            .group(NonNegativeId.Disk.CODEC.fieldOf("id").forGetter(AEDiskKey::getDiskId))
            .apply(builder, AEDiskKey::of)
    );

    private final NonNegativeId.Disk id;
    private final Identifier rlId;

    private AEDiskKey(NonNegativeId.Disk id) {
        this.id = id;
        this.rlId = AdvancedPeripherals.getRL("_disk_" + this.id.id());
    }

    public static AEDiskKey of(NonNegativeId.Disk id) {
        return new AEDiskKey(id);
    }

    @Override
    public AEKeyType getType() {
        return AEDiskKeys.INSTANCE;
    }

    public NonNegativeId.Disk getDiskId() {
        return this.id;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AEDiskKey key)) {
            return false;
        }
        return this.id.equals(key.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public AEKey dropSecondary() {
        return this;
    }

    @Override
    public void toTag(ValueOutput output) {
        output.putInt("id", this.id.id());
    }

    @Override
    public Object getPrimaryKey() {
        return this.id;
    }

    @Override
    public Identifier getId() {
        return this.rlId;
    }

    @Override
    public void writeToPacket(RegistryFriendlyByteBuf buffer) {
        NonNegativeId.Disk.STREAM_CODEC.encode(buffer, this.id);
    }

    @Override
    protected Component computeDisplayName() {
        return Component.literal("Disk " + this.id.id());
    }

    @Override
    public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {}

    @Override
    public boolean hasComponents() {
        return false;
    }

    @Override
    public String toString() {
        return "AEDiskKey(" + this.id.id() + ")";
    }
}
