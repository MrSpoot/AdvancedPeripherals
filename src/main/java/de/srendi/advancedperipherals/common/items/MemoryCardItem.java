package de.srendi.advancedperipherals.common.items;

import de.srendi.advancedperipherals.client.ClientUUIDCache;
import de.srendi.advancedperipherals.common.configuration.APConfig;
import de.srendi.advancedperipherals.common.setup.APTranslations;
import de.srendi.advancedperipherals.common.util.EnumColor;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;

import static de.srendi.advancedperipherals.common.setup.APDataComponents.OWNER;

public class MemoryCardItem extends APItem {
    public MemoryCardItem(Properties properties) {
        super(properties.stacksTo(1), APConfig.PERIPHERALS_CONFIG.enableInventoryManager);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip, @NotNull TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        UUID uuid = stack.get(OWNER);
        if (uuid == null) {
            return;
        }
        String username = ClientUUIDCache.getUsername(uuid);
        if (username == null) {
            username = uuid.toString();
        }
        tooltip.accept(EnumColor.buildTextComponent(Component.translatable(APTranslations.TOOLTIP_MEMORY_CARD_BOUND, username)));
    }

    @Override
    public @NotNull InteractionResult use(Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            if (player.getClass() != ServerPlayer.class) {
                return InteractionResult.FAIL;
            }
            if (stack.has(OWNER)) {
                player.sendOverlayMessage(Component.translatable(APTranslations.MEMORY_CARD_CLEAR));
                stack.remove(OWNER);
            } else {
                player.sendOverlayMessage(Component.translatable(APTranslations.MEMORY_CARD_BOUND));
                stack.set(OWNER, player.getUUID());
            }
        }
        return InteractionResult.SUCCESS;
    }
}
