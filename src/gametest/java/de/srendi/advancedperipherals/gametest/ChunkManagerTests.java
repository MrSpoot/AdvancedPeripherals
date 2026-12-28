package de.srendi.advancedperipherals.gametest;

import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.util.ChunkManager;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;
import net.neoforged.neoforge.common.world.chunk.ForcedChunkManager;
import net.neoforged.neoforge.common.world.chunk.TicketSet;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Tests for the chunk manager that keeps the chunks of chunky turtles loaded.
 */
public final class ChunkManagerTests {

    private ChunkManagerTests() {
    }

    public static void register() {
        TestRegistry.add("chunk_manager_removes_tickets_without_record", 20, ChunkManagerTests::removesStaleTickets);
    }

    /**
     * NeoForge saves the chunk tickets of chunky turtles and restores them when the world loads. A ticket whose owner
     * has no record in the chunk manager (e.g. from a world whose records this version can't read) must be removed
     * then, because nothing else would ever remove it. Tickets with a record must stay.
     * <p>
     * Runs NeoForge's loading of saved tickets on a separate ticket storage, so the test world is not changed.
     */
    private static void removesStaleTickets(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ChunkPos testChunk = ChunkPos.containing(helper.absolutePos(BlockPos.ZERO));
        ChunkPos staleChunk = new ChunkPos(testChunk.x() + 40, testChunk.z() + 40);
        ChunkPos knownChunk = new ChunkPos(testChunk.x() + 44, testChunk.z() + 40);
        UUID stale = UUID.randomUUID();
        UUID known = UUID.randomUUID();

        ChunkManager manager = ChunkManager.get(level.getServer());
        manager.addForceChunk(level, known, knownChunk);
        try {
            // The tickets as NeoForge reads them from the save
            ForcedChunkManager.OwnedChunks saved = new ForcedChunkManager.OwnedChunks(AdvancedPeripherals.getRL("chunkcontroller"), Map.of(),
                    Map.of(stale, ticketsAt(staleChunk), known, ticketsAt(knownChunk)));
            TicketStorage storage = ForcedChunkManager.readStoredTickets(tickets -> new TicketStorage(), List.of(), List.of(saved));
            ForcedChunkManager.activateAllDeactivatedTickets(level, storage);

            helper.assertFalse(isForced(storage, staleChunk), "the ticket without record should be removed, tickets: " + storage.getTickets(staleChunk.pack()));
            helper.assertTrue(isForced(storage, knownChunk), "the ticket with a record should stay");
        } finally {
            manager.removeForceChunk(level, known);
        }
        helper.succeed();
    }

    // Forced chunks have tickets without timeout, loading a chunk also adds a short one
    private static boolean isForced(TicketStorage storage, ChunkPos pos) {
        return storage.getTickets(pos.pack()).stream().anyMatch(ticket -> !ticket.getType().hasTimeout());
    }

    // The chunk manager forces chunks with natural spawning, like a player would keep them
    private static TicketSet ticketsAt(ChunkPos pos) {
        LongSet naturalSpawning = new LongOpenHashSet();
        naturalSpawning.add(pos.pack());
        return new TicketSet(new LongOpenHashSet(), naturalSpawning);
    }
}
