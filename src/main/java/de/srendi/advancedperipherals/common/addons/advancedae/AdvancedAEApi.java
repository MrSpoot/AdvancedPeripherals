package de.srendi.advancedperipherals.common.addons.advancedae;

import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.api.networking.crafting.ICraftingSubmitResult;
import appeng.api.networking.security.IActionSource;
import net.pedroksl.advanced_ae.common.cluster.AdvCraftingCPU;
import net.pedroksl.advanced_ae.common.cluster.AdvCraftingCPUCluster;
import net.pedroksl.advanced_ae.common.entities.AdvCraftingBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Integration with the Quantum Computer of AdvancedAE.
 * <p>
 * A quantum computer is one multiblock cluster that runs several jobs at once. AE2 sees one {@link AdvCraftingCPU} per
 * running job plus one for the remaining capacity, and all of them report the name of the cluster.
 * <p>
 * Only call this class after checking {@code APAddon.ADVANCED_AE.isLoaded()}.
 */
public final class AdvancedAEApi {

    private AdvancedAEApi() {
    }

    public static boolean isQuantumCpu(ICraftingCPU cpu) {
        return cpu instanceof AdvCraftingCPU;
    }

    // AdvancedAE does not expose the cluster on the CPU
    @Nullable
    private static AdvCraftingCPUCluster findCluster(IGrid grid, ICraftingCPU cpu) {
        for (AdvCraftingBlockEntity blockEntity : grid.getMachines(AdvCraftingBlockEntity.class)) {
            AdvCraftingCPUCluster cluster = blockEntity.getCluster();
            if (cluster != null && (cluster.getRemainingCapacityCPU() == cpu || cluster.getActiveCPUs().contains(cpu))) {
                return cluster;
            }
        }
        return null;
    }

    /**
     * @return the CPUs of the jobs that run on the same quantum computer as the given CPU
     */
    public static List<? extends ICraftingCPU> getActiveCpus(ICraftingCPU cpu) {
        IGrid grid = ((AdvCraftingCPU) cpu).getGrid();
        AdvCraftingCPUCluster cluster = grid == null ? null : findCluster(grid, cpu);
        return cluster == null ? List.of() : cluster.getActiveCPUs();
    }

    /**
     * Submits a job directly to the quantum computer the CPU belongs to. AE2's crafting service ignores targets that are
     * not one of its own CPUs and would pick any CPU instead.
     *
     * @return the submit result, or null if the CPU does not belong to a quantum computer on this grid
     */
    @Nullable
    public static ICraftingSubmitResult submitJob(IGrid grid, ICraftingCPU cpu, ICraftingPlan plan, IActionSource source, ICraftingRequester requester) {
        AdvCraftingCPUCluster cluster = findCluster(grid, cpu);
        return cluster == null ? null : cluster.submitJob(grid, plan, source, requester);
    }
}
