package de.srendi.advancedperipherals.common.items;

import java.util.function.Consumer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.minecraft.world.item.component.TooltipDisplay;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.common.setup.APItems;
import de.srendi.advancedperipherals.common.setup.APTranslations;
import de.srendi.advancedperipherals.common.util.EnumColor;
import de.srendi.advancedperipherals.lib.metaphysics.IFeedableAutomataCore;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import static de.srendi.advancedperipherals.common.setup.APDataComponents.CONSUMED_ENTITY_COMPOUND;

public class WeakAutomataCore extends APItem implements IFeedableAutomataCore {

    private static final String CONSUMED_ENTITY_COUNT = "consumed_entity_count";
    private static final String CONSUMED_ENTITY_NAME = "consumed_entity_name";
    private static final Map<String, WeakAutomataCoreRecord> AUTOMATA_CORE_REGISTRY = new HashMap<>();

    static {
        Map<String, Integer> endSouls = new HashMap<>();
        endSouls.put(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.ENDERMAN).toString(), 10);
        WeakAutomataCoreRecord endSoulRecord = new WeakAutomataCoreRecord(endSouls, () -> APItems.END_AUTOMATA_CORE.get());

        Map<String, Integer> husbandrySouls = new HashMap<>();
        husbandrySouls.put(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.COW).toString(), 3);
        husbandrySouls.put(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.SHEEP).toString(), 3);
        husbandrySouls.put(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.CHICKEN).toString(), 3);
        WeakAutomataCoreRecord husbandrySoulRecord = new WeakAutomataCoreRecord(husbandrySouls, () -> APItems.HUSBANDRY_AUTOMATA_CORE.get());

        endSoulRecord.ingredients.keySet().forEach(entityType -> AUTOMATA_CORE_REGISTRY.put(entityType, endSoulRecord));
        husbandrySoulRecord.ingredients.keySet().forEach(entityType -> AUTOMATA_CORE_REGISTRY.put(entityType, husbandrySoulRecord));
    }

    public WeakAutomataCore(Properties properties) {
        super(properties, APConfig.METAPHYSICS_CONFIG.enableWeakAutomataCore);
    }


    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip, @NotNull TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);

        CustomData consumedData = stack.get(CONSUMED_ENTITY_COMPOUND);
        if (consumedData != null) {
            consumedData.copyTag().keySet().forEach(key -> {
                WeakAutomataCoreRecord record = AUTOMATA_CORE_REGISTRY.get(key);
                CompoundTag recordData = consumedData.copyTag().getCompoundOrEmpty(key);
                tooltip.accept(EnumColor.buildTextComponent(Component.literal(String.format("Consumed: %d/%d %s", recordData.getIntOr(CONSUMED_ENTITY_COUNT, 0), record.getRequiredCount(key), recordData.getStringOr(CONSUMED_ENTITY_NAME, "")))));
            });
        }
    }

    @Override
    @NotNull
    public InteractionResult interactLivingEntity(@NotNull ItemStack stack, @NotNull Player player, @NotNull LivingEntity entity, @NotNull InteractionHand hand) {
        if (!(player instanceof FakePlayer)) {
            player.sendOverlayMessage(Component.translatable(APTranslations.AUTOMATA_CORE_FEED_BY_PLAYER));
            return InteractionResult.FAIL;
        }
        String entityType = EntityType.getKey(entity.getType()).toString();

        if (!AUTOMATA_CORE_REGISTRY.containsKey(entityType)) {
            return InteractionResult.FAIL;
        }
        CompoundTag consumedData = stack.getOrDefault(CONSUMED_ENTITY_COMPOUND, CustomData.EMPTY).copyTag();
        WeakAutomataCoreRecord record;
        if (consumedData.isEmpty()) {
            record = AUTOMATA_CORE_REGISTRY.get(entityType);
        } else {
            Optional<String> anyKey = consumedData.keySet().stream().findAny();
            if (!anyKey.isPresent()) {
                return InteractionResult.FAIL;
            }
            record = AUTOMATA_CORE_REGISTRY.get(anyKey.get());
        }
        if (!record.isSuitable(entityType, consumedData)) {
            return InteractionResult.FAIL;
        }
        entity.remove(Entity.RemovalReason.KILLED);
        CompoundTag entityCompound = consumedData.getCompoundOrEmpty(entityType);
        entityCompound.putInt(CONSUMED_ENTITY_COUNT, entityCompound.getIntOr(CONSUMED_ENTITY_COUNT, 0) + 1);
        entityCompound.putString(CONSUMED_ENTITY_NAME, entity.getName().getString());
        consumedData.put(entityType, entityCompound);
        if (record.isFinished(consumedData)) {
            player.setItemInHand(hand, new ItemStack(record.resultSoul().get()));
        }
        stack.set(CONSUMED_ENTITY_COMPOUND, CustomData.of(consumedData));
        return InteractionResult.SUCCESS;
    }

    public record WeakAutomataCoreRecord(Map<String, Integer> ingredients, Supplier<Item> resultSoul) {

        public int getRequiredCount(String entityType) {
            return this.ingredients.getOrDefault(entityType, 0);
        }

        public boolean isSuitable(String entityType, CompoundTag consumedData) {
            if (!ingredients.containsKey(entityType))
                return false;
            int requiredCount = ingredients.get(entityType);
            int currentCount = consumedData.getCompoundOrEmpty(entityType).getIntOr(CONSUMED_ENTITY_COUNT, 0);
            return currentCount < requiredCount;
        }

        public boolean isFinished(CompoundTag consumedData) {
            return ingredients.entrySet().stream().map(entry -> entry.getValue() == consumedData.getCompoundOrEmpty(entry.getKey()).getIntOr(CONSUMED_ENTITY_COUNT, 0)).reduce((a, b) -> a && b).orElse(true);
        }
    }
}
