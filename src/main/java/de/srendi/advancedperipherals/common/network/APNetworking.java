package de.srendi.advancedperipherals.common.network;

import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import de.srendi.advancedperipherals.AdvancedPeripherals;
import de.srendi.advancedperipherals.common.network.toclient.NarrateToClientPacket;
import de.srendi.advancedperipherals.common.network.toclient.SaddleTurtleInfoPacket;
import de.srendi.advancedperipherals.common.network.toclient.ToastToClientPacket;
import de.srendi.advancedperipherals.common.network.toclient.UsernameToCachePacket;
import de.srendi.advancedperipherals.common.network.toserver.RetrieveUsernamePacket;
import de.srendi.advancedperipherals.common.network.toserver.SaddleTurtleControlPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamDecoder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber
public class APNetworking {

    private static void init(PayloadRegistrar registrar) {
        registrar.playToClient(NarrateToClientPacket.TYPE, makeReader(NarrateToClientPacket::new), NarrateToClientPacket::handle);
        registrar.playToClient(SaddleTurtleInfoPacket.TYPE, makeReader(SaddleTurtleInfoPacket::new), SaddleTurtleInfoPacket::handle);
        registrar.playToClient(ToastToClientPacket.TYPE, makeReader(ToastToClientPacket::new), ToastToClientPacket::handle);
        registrar.playToClient(UsernameToCachePacket.TYPE, makeReader(UsernameToCachePacket::new), UsernameToCachePacket::handle);

        registrar.playToServer(RetrieveUsernamePacket.TYPE, makeReader(RetrieveUsernamePacket::new), RetrieveUsernamePacket::handle);
        registrar.playToServer(SaddleTurtleControlPacket.TYPE, makeReader(SaddleTurtleControlPacket::new), SaddleTurtleControlPacket::handle);
    }

    private static <T extends IAPPacket> StreamCodec<RegistryFriendlyByteBuf, T> makeReader(StreamDecoder<RegistryFriendlyByteBuf, T> reader) {
        return StreamCodec.ofMember(IAPPacket::write, reader);
    }

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final String version = ModLoadingContext.get().getActiveContainer().getModInfo().getVersion().toString();
        final PayloadRegistrar registrar = event.registrar(AdvancedPeripherals.MOD_ID).versioned(version);
        init(registrar);
    }
}
