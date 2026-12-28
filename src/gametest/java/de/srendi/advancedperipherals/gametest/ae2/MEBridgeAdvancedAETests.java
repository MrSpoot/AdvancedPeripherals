package de.srendi.advancedperipherals.gametest.ae2;

import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.parts.PartHelper;
import appeng.api.util.AEColor;
import appeng.blockentity.crafting.CraftingBlockEntity;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.core.definitions.AEParts;
import appeng.core.definitions.AEBlocks;
import de.srendi.advancedperipherals.common.addons.ae2.AECraftJob;
import de.srendi.advancedperipherals.common.util.StatusConstants;
import de.srendi.advancedperipherals.gametest.LuaResults;
import de.srendi.advancedperipherals.gametest.TestComputer;
import de.srendi.advancedperipherals.gametest.TestRegistry;
import net.minecraft.core.BlockPos;
import dan200.computercraft.api.lua.ObjectArguments;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.world.item.Items;
import net.pedroksl.advanced_ae.common.blocks.AAECraftingUnitType;
import net.pedroksl.advanced_ae.common.definitions.AAEBlocks;
import net.pedroksl.advanced_ae.common.entities.AdvCraftingBlockEntity;

import java.util.List;
import java.util.Map;

/**
 * ME Bridge tests for the AdvancedAE Quantum Computer.
 */
public final class MEBridgeAdvancedAETests {

    private static final String QUANTUM_NAME = "Quantum";
    private static final String QUANTUM_B_NAME = "Quantum B";
    private static final String NORMAL_NAME = "Normal";

    private MEBridgeAdvancedAETests() {
    }

    public static void register() {
        TestRegistry.add("me_bridge_quantum_cpu_listed", 100, MEBridgeAdvancedAETests::quantumCpuListed);
        TestRegistry.add("me_bridge_quantum_cpu_crafts_by_name", 600, MEBridgeAdvancedAETests::craftsOnNamedQuantumCpu);
    }

    /**
     * The quantum computer shows up in getCraftingCPUs with isQuantum = true.
     */
    private static void quantumCpuListed(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        buildQuantumComputer(helper, new BlockPos(4, 0, 0), QUANTUM_NAME);

        helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenWaitUntil(() -> {
                List<Object> cpus = LuaResults.list(helper, "getCraftingCPUs", network.bridge().getCraftingCPUs());
                Map<Object, Object> quantum = findCpu(helper, cpus, QUANTUM_NAME);
                helper.assertValueEqual(quantum.get("isQuantum"), true, "isQuantum of the quantum computer");
                helper.assertValueEqual(quantum.get("isBusy"), false, "isBusy of the idle quantum computer");
            })
            .thenSucceed();
    }

    /**
     * craftItem with a CPU name runs the job on exactly that CPU. The network has two quantum computers and one AE2
     * crafting CPU, and every one of them is targeted once. AE2 ignores targets that are not its own CPUs and
     * AdvancedAE then picks a quantum computer on its own, so without the bridge handing the job to the named quantum
     * computer directly, at least one of the jobs lands on the wrong CPU. Every job is also tracked until it is done.
     */
    private static void craftsOnNamedQuantumCpu(GameTestHelper helper) {
        AENetworkFixture network = AENetworkFixture.build(helper);
        buildQuantumComputer(helper, new BlockPos(4, 0, 0), QUANTUM_NAME);
        // The second quantum computer sits above the first one, with a gap so they do not merge into one multiblock.
        // A cable from the bridge connects it to the network.
        buildQuantumComputer(helper, new BlockPos(4, 4, 0), QUANTUM_B_NAME);
        for (int y = 2; y <= 5; y++)
            PartHelper.setPart(helper.getLevel(), helper.absolutePos(new BlockPos(3, y, 1)), null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));

        // A normal AE2 crafting CPU
        BlockPos normalCpu = new BlockPos(2, 1, 2);
        helper.setBlock(normalCpu, AEBlocks.CRAFTING_STORAGE_1K.block());
        helper.getBlockEntity(normalCpu, CraftingBlockEntity.class).setName(NORMAL_NAME);

        BlockPos provider = new BlockPos(3, 1, 2);
        helper.setBlock(provider, AEBlocks.PATTERN_PROVIDER.block());
        helper.setBlock(new BlockPos(3, 1, 3), AEBlocks.MOLECULAR_ASSEMBLER.block());
        helper.getBlockEntity(provider, PatternProviderBlockEntity.class).getLogic().getPatternInv().setItemDirect(0, MEBridgeTests.stickPattern(helper));

        GameTestSequence sequence = helper.startSequence()
            .thenWaitUntil(network::assertBooted)
            .thenExecute(() -> network.insert(Items.OAK_PLANKS, 6))
            .thenWaitUntil(() -> {
                List<Object> cpus = LuaResults.list(helper, "getCraftingCPUs", network.bridge().getCraftingCPUs());
                helper.assertValueEqual(findCpu(helper, cpus, QUANTUM_NAME).get("isQuantum"), true, "isQuantum of " + QUANTUM_NAME);
                helper.assertValueEqual(findCpu(helper, cpus, QUANTUM_B_NAME).get("isQuantum"), true, "isQuantum of " + QUANTUM_B_NAME);
                helper.assertValueEqual(findCpu(helper, cpus, NORMAL_NAME).get("isQuantum"), false, "isQuantum of " + NORMAL_NAME);
            });

        long expectedSticks = 0;
        for (String cpuName : List.of(QUANTUM_B_NAME, QUANTUM_NAME, NORMAL_NAME)) {
            expectedSticks += 4;
            long sticks = expectedSticks;
            TestComputer computer = new TestComputer();
            AECraftJob[] job = new AECraftJob[1];

            sequence = sequence
                .thenExecute(() -> {
                    Object result = LuaResults.value(helper, "craftItem", MEBridgeTests.call(() -> network.bridge().craftItem(computer, new ObjectArguments(Map.of("name", "minecraft:stick", "count", 4), cpuName))));
                    if (!(result instanceof AECraftJob craftJob))
                        throw helper.assertionException("craftItem should return the job, returned " + result);
                    job[0] = craftJob;
                })
                .thenWaitUntil(() -> {
                    ICraftingCPU cpu = job[0].getTargetCpu();
                    helper.assertTrue(cpu != null, "the job for " + cpuName + " did not start");
                    helper.assertValueEqual(cpu.getName() == null ? null : cpu.getName().getString(), cpuName, "name of the CPU the job runs on");
                    helper.assertValueEqual(network.stored(Items.STICK), sticks, "crafted sticks in the network");
                    boolean done = computer.events().stream().anyMatch(event -> StatusConstants.JOB_DONE.toString().equals(event.arguments()[2]));
                    helper.assertTrue(done, "the computer should get the JOB_DONE event for the job on " + cpuName + ", got " + computer.events());
                });
        }
        sequence.thenSucceed();
    }

    /**
     * Builds a 4x3x3 quantum computer: quantum structure blocks on the outside, a quantum core and a 128M quantum
     * storage inside.
     */
    private static void buildQuantumComputer(GameTestHelper helper, BlockPos min, String name) {
        BlockPos max = min.offset(3, 2, 2);
        BlockPos core = min.offset(1, 1, 1);
        BlockPos storage = min.offset(2, 1, 1);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            if (pos.equals(core))
                helper.setBlock(pos, AAEBlocks.QUANTUM_CORE.block());
            else if (pos.equals(storage))
                helper.setBlock(pos, AAECraftingUnitType.QUANTUM_STORAGE_128.getDefinition().block());
            else
                helper.setBlock(pos.immutable(), AAEBlocks.QUANTUM_STRUCTURE.block());
        }
        helper.getBlockEntity(core, AdvCraftingBlockEntity.class).setName(name);
    }

    private static Map<Object, Object> findCpu(GameTestHelper helper, List<Object> cpus, String name) {
        for (Object cpu : cpus) {
            Map<Object, Object> table = LuaResults.table(helper, "getCraftingCPUs", cpu);
            if (name.equals(table.get("name")))
                return table;
        }
        throw helper.assertionException("getCraftingCPUs() has no cpu named \"" + name + "\": " + cpus);
    }
}
