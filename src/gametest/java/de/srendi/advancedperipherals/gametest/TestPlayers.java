package de.srendi.advancedperipherals.gametest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestListener;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fake players for tests that need a player on the server, like the one {@link GameTestHelper#makeMockServerPlayerInLevel}
 * creates, but with a unique name (tests run at the same time and some peripherals look players up by name) and with
 * the system messages they get recorded.
 */
public final class TestPlayers {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestPlayers() {
    }

    /**
     * Adds a player to the server at the given position in the test. The player is removed when the test ends. Only
     * use it in tests added with {@link TestRegistry#addWithPlayers}.
     */
    public static ServerPlayer create(GameTestHelper helper, BlockPos pos) {
        String name = "aptest" + COUNTER.incrementAndGet();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), name), false);
        // Must be exactly this class, everything else counts as a fake player
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
        Connection connection = new RecordingConnection();
        new EmbeddedChannel(connection);
        NetworkRegistry.configureMockConnection(connection);
        helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(GameType.SURVIVAL);
        Vec3 position = Vec3.atBottomCenterOf(helper.absolutePos(pos));
        player.teleportTo(position.x, position.y, position.z);

        // Remove the player when the test ends, also when it fails
        helper.testInfo.addListener(new GameTestListener() {
            @Override
            public void testStructureLoaded(GameTestInfo info) {
            }

            @Override
            public void testPassed(GameTestInfo info, GameTestRunner runner) {
                remove(helper, player);
            }

            @Override
            public void testFailed(GameTestInfo info, GameTestRunner runner) {
                remove(helper, player);
            }

            @Override
            public void testAddedForRerun(GameTestInfo original, GameTestInfo rerun, GameTestRunner runner) {
            }
        });
        return player;
    }

    private static void remove(GameTestHelper helper, ServerPlayer player) {
        if (helper.getLevel().getServer().getPlayerList().getPlayer(player.getUUID()) == player)
            helper.getLevel().getServer().getPlayerList().remove(player);
    }

    /**
     * @return the system messages the player got
     */
    public static List<String> messages(ServerPlayer player) {
        return ((RecordingConnection) player.connection.getConnection()).messages;
    }

    /**
     * @return the custom packets of this type the player got
     */
    public static <T extends CustomPacketPayload> List<T> payloads(ServerPlayer player, Class<T> type) {
        return ((RecordingConnection) player.connection.getConnection()).payloads.stream().filter(type::isInstance).map(type::cast).toList();
    }

    private static final class RecordingConnection extends Connection {

        private final List<String> messages = new ArrayList<>();
        private final List<CustomPacketPayload> payloads = new ArrayList<>();

        private RecordingConnection() {
            super(PacketFlow.SERVERBOUND);
        }

        // Like single player, so NeoForge does not try to sync the server configs
        @Override
        public boolean isMemoryConnection() {
            return true;
        }

        @Override
        public void send(Packet<?> packet, @Nullable ChannelFutureListener listener, boolean flush) {
            if (packet instanceof ClientboundSystemChatPacket message)
                messages.add(message.content().getString());
            if (packet instanceof ClientboundCustomPayloadPacket custom)
                payloads.add(custom.payload());
            super.send(packet, listener, flush);
        }
    }
}
