package de.srendi.advancedperipherals.common.addons.oritech;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import de.srendi.advancedperipherals.lib.peripherals.APGenericPeripheral;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;
import rearth.oritech.block.base.entity.MachineBlockEntity;
import rearth.oritech.block.base.entity.UpgradableMachineBlockEntity;
import rearth.oritech.init.recipes.OritechRecipe;
import rearth.oritech.util.MachineAddonController;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Lets a computer run Oritech machines and generators: see what they work on and how fast, and turn them on and off
 * without a redstone addon, e.g. to only run them while there is enough energy, or to stop them when the output is
 * full. Covers the processing machines (pulverizer, foundry, assembler, centrifuge, ...) and the fuel generators.
 * <p>
 * Energy and inventories are not part of this, CC: Tweaked already exposes them as energy_storage and inventory.
 */
public class MachineIntegration implements APGenericPeripheral {

    // Oritech has a setter for this but no getter
    private static final @Nullable Field DISABLED_VIA_REDSTONE = OritechReflection.field(MachineBlockEntity.class, "disabledViaRedstone");

    @Override
    public String getPeripheralType() {
        return "oritech_machine";
    }

    /**
     * @return whether the machine produced or made progress in the last 15 ticks
     */
    @LuaFunction(mainThread = true)
    public final boolean isWorking(MachineBlockEntity machine) {
        // A machine that never worked has lastWorkedAt 0, which Oritech counts as working in the first ticks of a world
        return machine.getLevel() != null && machine.lastWorkedAt > 0 && machine.isActivelyWorking();
    }

    /**
     * @return whether the machine is turned on. Machines are on unless a computer or a redstone addon turned them off.
     */
    @LuaFunction(mainThread = true)
    public final boolean isEnabled(MachineBlockEntity machine) throws LuaException {
        return !(Boolean) OritechReflection.get(DISABLED_VIA_REDSTONE, machine);
    }

    /**
     * Turns the machine on or off, like a redstone addon in "input control" mode does. A machine that is off keeps its
     * progress. The setting is saved with the machine. A redstone addon on the machine changes it again when its
     * redstone signal changes.
     */
    @LuaFunction(mainThread = true)
    public final void setEnabled(MachineBlockEntity machine, boolean enabled) {
        machine.onRedstoneEvent(!enabled);
        machine.setChanged();
    }

    /**
     * @return whether the machine can run. Multiblock machines must be built completely, the other machines always
     * can.
     */
    @LuaFunction(mainThread = true)
    public final boolean isFormed(MachineBlockEntity machine) {
        return machine.isAssembled(machine.getBlockState());
    }

    /**
     * @return the progress of the current recipe or fuel item, from 0 to 1
     */
    @LuaFunction(mainThread = true)
    public final double getProgress(MachineBlockEntity machine) {
        float progress = machine.getProgress();
        return Float.isFinite(progress) ? Math.clamp(progress, 0, 1) : 0;
    }

    /**
     * @return the recipe the machine works on, nil if it has none. type is the kind of recipe (e.g.
     * oritech:pulverizer), inputs lists the items each input accepts and time is the ticks one craft takes with the
     * machine's current upgrades.
     */
    @LuaFunction(mainThread = true)
    public final @Nullable Map<String, Object> getRecipe(MachineBlockEntity machine) {
        OritechRecipe recipe = machine.getCurrentRecipe();
        if (recipe == null || recipe.equals(OritechRecipe.EMPTY.get()))
            return null;

        Map<String, Object> result = new HashMap<>();
        result.put("type", String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(recipe.recipeType())));
        List<List<String>> inputs = new ArrayList<>();
        for (Ingredient ingredient : recipe.itemInputs())
            inputs.add(ingredient.items().map(MachineIntegration::name).toList());
        result.put("inputs", inputs);

        List<Map<String, Object>> outputs = new ArrayList<>();
        for (ItemStackTemplate output : recipe.itemResults())
            outputs.add(Map.of("name", name(output.item()), "count", output.count()));
        result.put("outputs", outputs);

        Optional<SizedFluidIngredient> fluidInput = recipe.fluidInput();
        fluidInput.ifPresent(fluid -> result.put("fluidInput", Map.of(
                "fluids", fluid.ingredient().fluids().stream().map(MachineIntegration::name).toList(),
                "amount", fluid.amount())));
        List<Map<String, Object>> fluidOutputs = new ArrayList<>();
        for (FluidStackTemplate output : recipe.fluidOutputs())
            fluidOutputs.add(Map.of("name", name(output.fluid()), "amount", output.amount()));
        result.put("fluidOutputs", fluidOutputs);

        result.put("time", Math.round(machine.getRecipeDuration() * machine.getSpeedMultiplier()));
        return result;
    }

    /**
     * @return the energy the machine uses per tick while it works, with its current upgrades. For generators this is
     * the energy they produce per tick.
     */
    @LuaFunction(mainThread = true)
    public final double getEnergyUsage(MachineBlockEntity machine) {
        return machine.getDisplayedEnergyUsage();
    }

    /**
     * Speed below 1 means recipes take less time, efficiency below 1 means less energy per recipe.
     *
     * @return the effect of the addons connected to the machine
     */
    @LuaFunction(mainThread = true)
    public final Map<String, Object> getUpgrades(UpgradableMachineBlockEntity machine) {
        MachineAddonController.BaseAddonData data = machine.getBaseAddonData();
        Map<String, Object> result = new HashMap<>();
        result.put("addons", machine.getConnectedAddons().size());
        result.put("openSlots", machine.getOpenAddonSlots().size());
        result.put("speed", machine.getSpeedMultiplier());
        result.put("efficiency", machine.getEfficiencyMultiplier());
        result.put("energyBonusCapacity", data.energyBonusCapacity());
        result.put("energyBonusTransfer", data.energyBonusTransfer());
        result.put("extraChambers", data.extraChambers());
        return result;
    }

    private static String name(Holder<?> holder) {
        return holder.unwrapKey().map(key -> key.identifier().toString()).orElse("unknown");
    }
}
