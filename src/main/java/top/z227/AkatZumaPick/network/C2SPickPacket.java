package top.z227.AkatZumaPick.network;


import com.tom.storagemod.Content;
import com.tom.storagemod.block.entity.StorageTerminalBlockEntity;
import com.tom.storagemod.components.WorldPos;
import com.tom.storagemod.inventory.StoredItemStack;
import com.tom.storagemod.item.WirelessTerminal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import top.z227.AkatZumaPick.AkatZumaPick;
import com.tom.storagemod.util.PlayerInvUtil;
import java.util.function.Function;


public class C2SPickPacket implements CustomPacketPayload {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(AkatZumaPick.MODID, "pick_packet");
    public static final Type<C2SPickPacket> TYPE = new Type<C2SPickPacket>(ID);
    private static ItemStack pcikItemStack;

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    // 定义这个包的类型，用于注册和处理网络消息
    public static final StreamCodec<RegistryFriendlyByteBuf,C2SPickPacket> STREAM_CODEC =
            CustomPacketPayload.codec(C2SPickPacket::write,C2SPickPacket::new);



    public C2SPickPacket(RegistryFriendlyByteBuf buffer) {
        pcikItemStack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
    }

    public C2SPickPacket(ItemStack itemStack) {
        this.pcikItemStack = itemStack;
    }

    public void write(RegistryFriendlyByteBuf buf) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, pcikItemStack != null ? pcikItemStack : ItemStack.EMPTY);
    }

    public static void handler(final C2SPickPacket data, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            getWirelessTerminal(ctx.player());
        });

    }

    public static void getWirelessTerminal(Player player){
        ItemStack itemStack = (ItemStack) PlayerInvUtil.findItem(player, (i) -> {
            Item patt2382$temp = i.getItem();
            boolean var10000;
            if (patt2382$temp instanceof WirelessTerminal e) {
                if (e.canOpen(i)) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }, ItemStack.EMPTY, Function.identity());
        if (!itemStack.isEmpty()) {
            pickItemStack(itemStack, player);

        }
    }

    //服务端处理
    public static void pickItemStack(ItemStack stack, Player player) {
        WorldPos pos = (WorldPos)stack.get((DataComponentType) Content.boundPosComponent.get());
        Level worldIn = player.level();
        if (pos != null) {
//            if (worldIn.isClientSide) {
//                return null;
//            }
            int x = pos.pos().getX();
            int y = pos.pos().getY();
            int z = pos.pos().getZ();
            Level termWorld = worldIn.getServer().getLevel(pos.dim());
            if (termWorld.isLoaded(new BlockPos(x, y, z))) {
                BlockEntity blockEntity = termWorld.getBlockEntity(pos.pos());
                if(blockEntity instanceof StorageTerminalBlockEntity terminal){
                    int count = pcikItemStack.getMaxStackSize();
                    StoredItemStack storedStack = new StoredItemStack(pcikItemStack, count);
                    terminal.getStacks();
                    terminal.updateServer();
                    StoredItemStack storedItemStack =  terminal.pullStack(storedStack, count);
                    if(storedItemStack == null)return;
                    ItemStack itemStack = storedItemStack.getStack();   // 获取汤姆存储里面的物品
                    itemStack.setCount(((int) storedItemStack.getQuantity())); // 设置物品数量
                    Inventory playerInv = player.getInventory();
                    int selected = playerInv.selected;
                    ItemStack oldItem = playerInv.getItem(selected);
                    playerInv.setItem(selected, itemStack); // 将汤姆存储里面的物品放入玩家背包
                    if(!oldItem.isEmpty()){
                        terminal.pushStack(oldItem);    // 将玩家背包的物品放入汤姆存储
                    }
                }
            }
        }
    }




}
