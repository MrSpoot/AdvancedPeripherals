package de.srendi.advancedperipherals.client.smartglasses;

import com.mojang.blaze3d.vertex.PoseStack;
import de.srendi.advancedperipherals.common.items.SmartGlassesItem;
import de.srendi.advancedperipherals.common.setup.APItems;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class SmartGlassesCurioRenderer implements ICurioRenderer {
    // A bit larger than a helmet, so the glasses are visible on top of it
    private static final CubeDeformation SIZE = new CubeDeformation(1.1F);

    private final HumanoidModel<HumanoidRenderState> model = new HumanoidModel<>(
        LayerDefinition.create(HumanoidModel.createArmorMeshSet(SIZE, SIZE).head(), 64, 32).bakeRoot()
    );

    public static void register() {
        ICurioRenderer.register(APItems.SMART_GLASSES.get(), SmartGlassesCurioRenderer::new);
        ICurioRenderer.register(APItems.SMART_GLASSES_NETHERITE.get(), SmartGlassesCurioRenderer::new);
    }

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
        ItemStack stack,
        SlotContext slotContext,
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int packedLight,
        S renderState,
        RenderLayerParent<S, M> parent,
        EntityRendererProvider.Context context,
        float yRotation,
        float xRotation
    ) {
        if (renderState instanceof HumanoidRenderState humanoid) {
            context.getEquipmentRenderer().renderLayers(
                EquipmentClientInfo.LayerType.HUMANOID, SmartGlassesItem.EQUIPMENT_ASSET, this.model, humanoid, stack, poseStack, collector, packedLight, humanoid.outlineColor
            );
        }
    }
}
