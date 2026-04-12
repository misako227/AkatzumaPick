package top.z227.AkatZumaPick.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import top.z227.AkatZumaPick.network.C2SPickPacket;


@Mixin(Minecraft.class)
public class MinecraftMixin {
    /**
     * 当玩家点击鼠标中键（拾取方块）时调用此方法。
     * 该方法处理方块和实体的拾取逻辑，支持创造模式下的特殊功能。
     */
    @Inject(method = "pickBlock", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;findSlotMatchingItem(Lnet/minecraft/world/item/ItemStack;)I",
            shift = At.Shift.BEFORE),
            locals = LocalCapture.CAPTURE_FAILSOFT,
            cancellable = true)
    public void pickBlock(CallbackInfo ci, boolean flag, BlockEntity blockentity, HitResult.Type hitresult$type,
                          ItemStack itemstack, Inventory inventory) {
        Minecraft minecraft = (Minecraft) (Object) this;
        LocalPlayer player = minecraft.player;

        int i = inventory.findSlotMatchingItem(itemstack);
        // 如果玩家处于创造模式下，将拾取的方块或实体添加到背包中
        if (flag) {
            inventory.setPickedItem(itemstack);
            minecraft.gameMode.handleCreativeModeItemAdd(player.getItemInHand(InteractionHand.MAIN_HAND), 36 + inventory.selected);
        } else if (i != -1) {// 生存模式下的处理逻辑
            // 如果在快捷栏中，直接选择该槽位
            if (Inventory.isHotbarSlot(i)) {
                inventory.selected = i;
            } else {
                // 否则将物品移动到快捷栏
                minecraft.gameMode.handlePickItem(i);
            }
        }else if(i == -1){
            //汤姆存储处理
            PacketDistributor.sendToServer(new C2SPickPacket(itemstack));

        }
        ci.cancel();

    }



}