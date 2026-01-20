package top.z227.AkatZumaPick.event;


import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import top.z227.AkatZumaPick.AkatZumaPick;
import top.z227.AkatZumaPick.network.NetworkHandle;

@Mod.EventBusSubscriber(modid = AkatZumaPick.MODID,bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvent {
    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        NetworkHandle.register();
    }
}
