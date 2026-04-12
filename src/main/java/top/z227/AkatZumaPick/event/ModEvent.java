package top.z227.AkatZumaPick.event;



import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import top.z227.AkatZumaPick.AkatZumaPick;
import top.z227.AkatZumaPick.network.C2SPickPacket;


@EventBusSubscriber(modid = AkatZumaPick.MODID)
public class ModEvent {
    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(AkatZumaPick.MODID);
        // 一个服务端处理的例子
        // 注册FuC2SPacket类型的网络消息，并指定其处理方式
        registrar.playBidirectional(
                C2SPickPacket.TYPE,
                C2SPickPacket.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        null,
                        C2SPickPacket::handler
                )
        );

    }
}