package com.example.totemshift.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin {

    private static final int OFFHAND_SLOT = 45;

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void totemshift$moveTotemsToOffhand(Player player, int index,
                                                CallbackInfoReturnable<ItemStack> cir) {
        if (index < 9 || index > 44) return;

        InventoryMenu menu = (InventoryMenu) (Object) this;
        Slot from = menu.slots.get(index);
        Slot offhand = menu.slots.get(OFFHAND_SLOT);

        ItemStack stack = from.getItem();
        if (stack.isEmpty() || !stack.is(Items.TOTEM_OF_UNDYING)) return;

        ItemStack off = offhand.getItem();
        int max = stack.getMaxStackSize();

        if (off.isEmpty()) {
            offhand.set(stack.split(Math.min(stack.getCount(), max)));
        } else if (ItemStack.isSameItemSameComponents(off, stack) && off.getCount() < max) {
            int n = Math.min(stack.getCount(), max - off.getCount());
            stack.shrink(n);
            off.grow(n);
        } else {
            return;
        }

        if (stack.isEmpty()) from.set(ItemStack.EMPTY);
        from.setChanged();
        offhand.setChanged();
        cir.setReturnValue(ItemStack.EMPTY);
    }
}
