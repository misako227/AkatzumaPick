package top.z227.AkatZumaPick.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import top.z227.AkatZumaPick.AkatZumaPick;

import java.util.Optional;

public class NetworkHandle {
    public static SimpleChannel INSTANCE;
    public static final String VERSION = "1.0";

    public static void register() {
        INSTANCE = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(AkatZumaPick.MODID, "network"),
                () -> VERSION,
                (version) -> version.equals(VERSION),
                (version) -> version.equals(VERSION)
        );

        INSTANCE.registerMessage(1,C2SPickPacket.class, C2SPickPacket::toBytes, C2SPickPacket::new,C2SPickPacket::handler, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
