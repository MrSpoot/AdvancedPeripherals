package de.srendi.advancedperipherals.common.data;

import de.srendi.advancedperipherals.common.setup.APDataComponents;
import de.srendi.advancedperipherals.common.setup.APRegistration;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.Holder;
import java.util.stream.Stream;
import com.mojang.math.Quadrant;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.blocks.base.BaseBlock;
import de.srendi.advancedperipherals.common.setup.APBlocks;
import de.srendi.advancedperipherals.common.setup.APItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;


public class BlockStatesAndModelsProvider extends ModelProvider {
    private static final Material BOTTOM = material("bottom");

    public BlockStatesAndModelsProvider(PackOutput output) {
        super(output, AdvancedPeripherals.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        peripheralBlock(blockModels, APBlocks.ENVIRONMENT_DETECTOR.get());
        peripheralBlock(blockModels, APBlocks.CHAT_BOX.get());
        peripheralBlock(blockModels, APBlocks.ME_BRIDGE.get());
        peripheralBlock(blockModels, APBlocks.INVENTORY_MANAGER.get());
        peripheralBlock(blockModels, APBlocks.GEO_SCANNER.get());
        peripheralBlock(blockModels, APBlocks.RS_BRIDGE.get());
        peripheralBlock(blockModels, APBlocks.NBT_STORAGE.get());
        peripheralBlock(blockModels, APBlocks.ENERGY_DETECTOR.get(), baseMapping(APBlocks.ENERGY_DETECTOR.get())
                .put(TextureSlot.SOUTH, texture(APBlocks.ENERGY_DETECTOR.get(), "back"))
                .put(TextureSlot.EAST, texture(APBlocks.ENERGY_DETECTOR.get(), "east")));

        peripheralBlock(blockModels, APBlocks.FLUID_DETECTOR.get(), baseMapping(APBlocks.FLUID_DETECTOR.get())
                .put(TextureSlot.SOUTH, texture(APBlocks.FLUID_DETECTOR.get(), "back"))
                .put(TextureSlot.EAST, texture(APBlocks.FLUID_DETECTOR.get(), "east")));

        Block playerDetector = APBlocks.PLAYER_DETECTOR.get();
        Material playerSide = texture(playerDetector, "side");
        peripheralBlock(blockModels, playerDetector, new TextureMapping()
                .put(TextureSlot.NORTH, texture(playerDetector, "front"))
                .put(TextureSlot.SOUTH, playerSide)
                .put(TextureSlot.EAST, playerSide)
                .put(TextureSlot.WEST, playerSide)
                .put(TextureSlot.UP, texture(playerDetector, "top"))
                .put(TextureSlot.DOWN, BOTTOM)
                .put(TextureSlot.PARTICLE, texture(playerDetector, "front")));

        sidedBlock(blockModels, APBlocks.BLOCK_READER.get());
        sidedBlock(blockModels, APBlocks.DISTANCE_DETECTOR.get());

        Block casing = APBlocks.PERIPHERAL_CASING.get();
        Material casingTexture = TextureMapping.getBlockTexture(casing);
        peripheralBlock(blockModels, casing, new TextureMapping()
                .put(TextureSlot.NORTH, casingTexture)
                .put(TextureSlot.SOUTH, casingTexture)
                .put(TextureSlot.EAST, casingTexture)
                .put(TextureSlot.WEST, casingTexture)
                .put(TextureSlot.UP, casingTexture)
                .put(TextureSlot.DOWN, BOTTOM)
                .put(TextureSlot.PARTICLE, casingTexture));

        for (DeferredHolder<Item, ? extends Item> item : APRegistration.ITEMS.getEntries()) {
            if (item != APItems.MEMORY_CARD && (!(item.get() instanceof BlockItem) || item.get() == APBlocks.SMART_RAIL.get().asItem())) {
                itemModels.itemModelOutput.accept(item.get(), ItemModelUtils.plainModel(itemModel(item)));
            }
        }
        itemModels.itemModelOutput.accept(APItems.MEMORY_CARD.get(), ItemModelUtils.conditional(
                ItemModelUtils.hasComponent(APDataComponents.OWNER.get()),
                ItemModelUtils.plainModel(itemModel(APItems.MEMORY_CARD).withSuffix("_bounded")),
                ItemModelUtils.plainModel(itemModel(APItems.MEMORY_CARD))));
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return super.getKnownBlocks().filter(block -> block.value() != APBlocks.SMART_RAIL.get());
    }

    private static Identifier itemModel(DeferredHolder<Item, ? extends Item> item) {
        return item.getId().withPrefix("item/");
    }

    private static void sidedBlock(BlockModelGenerators blockModels, Block block) {
        peripheralBlock(blockModels, block, new TextureMapping()
                .put(TextureSlot.NORTH, texture(block, "north"))
                .put(TextureSlot.SOUTH, texture(block, "south"))
                .put(TextureSlot.EAST, texture(block, "east"))
                .put(TextureSlot.WEST, texture(block, "west"))
                .put(TextureSlot.UP, texture(block, "up"))
                .put(TextureSlot.DOWN, BOTTOM)
                .put(TextureSlot.PARTICLE, texture(block, "north")));
    }

    private static TextureMapping baseMapping(Block block) {
        Material side = TextureMapping.getBlockTexture(block);
        return new TextureMapping()
                .put(TextureSlot.NORTH, texture(block, "front"))
                .put(TextureSlot.SOUTH, side)
                .put(TextureSlot.EAST, side)
                .put(TextureSlot.WEST, side)
                .put(TextureSlot.UP, texture(block, "top"))
                .put(TextureSlot.DOWN, BOTTOM)
                .put(TextureSlot.PARTICLE, texture(block, "front"));
    }

    private static void peripheralBlock(BlockModelGenerators blockModels, Block block) {
        peripheralBlock(blockModels, block, baseMapping(block));
    }

    private static void peripheralBlock(BlockModelGenerators blockModels, Block block, TextureMapping textures) {
        Identifier model = ModelTemplates.CUBE.create(block, textures, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model))
                .with(PropertyDispatch.modify(BaseBlock.ORIENTATION).generate(BlockStatesAndModelsProvider::rotation)));
    }

    private static VariantMutator rotation(FrontAndTop orientation) {
        int x = 0;
        int y;
        if (orientation.top().getAxis() == Direction.Axis.Y) {
            y = (int) (orientation.front().toYRot() + 180) % 360;
        } else if (orientation.front() == Direction.DOWN) {
            x = 90;
            y = (int) (orientation.top().toYRot() + 180) % 360;
        } else {
            x = 270;
            y = (int) orientation.top().toYRot();
        }
        return VariantMutator.X_ROT.withValue(quadrant(x)).then(VariantMutator.Y_ROT.withValue(quadrant(y)));
    }

    private static Quadrant quadrant(int degrees) {
        return switch (degrees) {
            case 0 -> Quadrant.R0;
            case 90 -> Quadrant.R90;
            case 180 -> Quadrant.R180;
            case 270 -> Quadrant.R270;
            default -> throw new IllegalArgumentException("Not a right angle: " + degrees);
        };
    }

    private static Material texture(Block block, String suffix) {
        return TextureMapping.getBlockTexture(block, "_" + suffix);
    }

    private static Material material(String blockTexture) {
        return new Material(AdvancedPeripherals.getRL("block/" + blockTexture));
    }
}
