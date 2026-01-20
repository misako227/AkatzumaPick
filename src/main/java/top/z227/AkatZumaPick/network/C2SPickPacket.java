package top.z227.AkatZumaPick.network;

import com.tom.storagemod.item.WirelessTerminal;
import com.tom.storagemod.tile.StorageTerminalBlockEntity;
import com.tom.storagemod.util.PlayerInvUtil;
import com.tom.storagemod.util.StoredItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Function;
import java.util.function.Supplier;

public class C2SPickPacket {
    private ItemStack pcikItemStack;

    public C2SPickPacket(FriendlyByteBuf buffer) {
        pcikItemStack = buffer.readItem();
    }

    public C2SPickPacket(ItemStack itemStack) {
        this.pcikItemStack = itemStack;
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeItem(pcikItemStack);
    }

    public void handler(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
                getWirelessTerminal(ctx.get().getSender());
        });
        ctx.get().setPacketHandled(true);

    }

    public void getWirelessTerminal(Player player){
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
            //todo
            BlockPos pos = getTerminalPos(itemStack, player);
            if (pos != null) {
                System.out.println( pos);
            }
        }
    }

    //服务端处理
    public BlockPos getTerminalPos(ItemStack stack, Player player) {
        Level worldIn = player.level();
        if (stack.hasTag() && stack.getTag().contains("BindX")) {
//            if (worldIn.isClientSide) {
//                return null;
//            }

            int x = stack.getTag().getInt("BindX");
            int y = stack.getTag().getInt("BindY");
            int z = stack.getTag().getInt("BindZ");
            String dim = stack.getTag().getString("BindDim");
            Level termWorld = worldIn.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(dim)));
            BlockPos pos = new BlockPos(x, y, z);
            if (termWorld.isLoaded(pos)) {
                BlockEntity blockEntity = termWorld.getBlockEntity(pos);
                if(blockEntity instanceof StorageTerminalBlockEntity terminal){
                    int count = pcikItemStack.getMaxStackSize();
                    StoredItemStack storedStack = new StoredItemStack(pcikItemStack, count);
                    StoredItemStack storedItemStack =  terminal.pullStack(storedStack, count);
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
            return pos;
        }
        return null;
    }

}
