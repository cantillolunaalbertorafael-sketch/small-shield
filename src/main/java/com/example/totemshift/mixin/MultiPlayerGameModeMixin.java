package com.example.totemshift.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {

    @Inject(
        method = "handleInventoryMouseClick(IIILnet/minecraft/world/inventory/ClickType;Lnet/minecraft/world/entity/player/Player;)V",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private void totemshift$shiftClickTotem(int containerId, int slotId, int button,
                                            ClickType clickType, Player player, CallbackInfo ci) {
        if (clickType != ClickType.QUICK_MOVE || containerId != 0) return;
        if (slotId < 9 || slotId > 44) return;

        InventoryMenu menu = player.inventoryMenu;
        if (player.containerMenu != menu) return;
        if (!menu.getCarried().isEmpty()) return;

        ItemStack stack = menu.slots.get(slotId).getItem();
        if (stack.isEmpty() || !stack.is(Items.TOTEM_OF_UNDYING)) return;

        ItemStack off = menu.slots.get(45).getItem();
        boolean canMove = off.isEmpty()
            || (ItemStack.isSameItemSameComponents(off, stack) && off.getCount() < off.getMaxStackSize());
        if (!canMove) return;

        MultiPlayerGameMode self = (MultiPlayerGameMode) (Object) this;
        self.handleInventoryMouseClick(containerId, slotId, 0, ClickType.PICKUP, player);
        self.handleInventoryMouseClick(containerId, 45, 0, ClickType.PICKUP, player);
        if (!menu.getCarried().isEmpty()) {
            self.handleInventoryMouseClick(containerId, slotId, 0, ClickType.PICKUP, player);
        }
        ci.cancel();
    }
}
