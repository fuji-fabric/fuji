package mod.fuji.module.initializer.view.gui;

import mod.fuji.core.auxiliary.minecraft.GuiHelper;
import mod.fuji.core.auxiliary.minecraft.TextHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.server.level.ServerPlayer;

public class InventoryRedirectScreenFactory extends RedirectScreenHandlerFactory {

    // NOTE: main (36) + armor (4) + offhand (1). In newer MC versions, the PlayerInventory also contains the `body` and `saddle` slots, which are not used by a player.
    private static final int VIEWABLE_SLOT_COUNT = 41;
    private static final int SCREEN_SLOT_COUNT = 45;

    public InventoryRedirectScreenFactory(ServerPlayer sourcePlayer, String targetPlayerName) {
        super(targetPlayerName, TextHelper.getTextByKey(sourcePlayer, "view.inv.title", targetPlayerName));
    }

    @Override
    public Container makeTargetInventoryRedirectScreen() {
        // NOTE: Only expose the first 41 slots of the target inventory, so that the placeholders are never written into the target's `body` and `saddle` slots.
        Container firstInventory = new SlotRangeContainer(getTargetPlayer().getInventory(), VIEWABLE_SLOT_COUNT);
        SimpleContainer secondInventory = new SimpleContainer(SCREEN_SLOT_COUNT - VIEWABLE_SLOT_COUNT);
        for (int i = 0; i < secondInventory.getContainerSize(); i++) {
            secondInventory.setItem(i, GuiHelper.Validator.makeBannedSlotPlaceholderItemStack());
        }

        return new CompoundContainer(firstInventory, secondInventory);
    }

    @Override
    public MenuType<ChestMenu> getTargetInventorySize() {
        return MenuType.GENERIC_9x5;
    }

    @Override
    public boolean canClick(AbstractContainerMenu screenHandler, int i) {
        return !GuiHelper.Validator.isBannedSlotIndex(screenHandler, i);
    }

    /**
     * A view of the first N slots of a container.
     */
    private static class SlotRangeContainer implements Container {

        private final Inventory delegate;
        private final int size;

        SlotRangeContainer(Inventory delegate, int size) {
            this.delegate = delegate;
            this.size = Math.min(size, delegate.getContainerSize());
        }

        @Override
        public int getContainerSize() {
            return this.size;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < this.size; i++) {
                if (!this.delegate.getItem(i).isEmpty()) return false;
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return this.delegate.getItem(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return this.delegate.removeItem(slot, amount);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return this.delegate.removeItemNoUpdate(slot);
        }

        @Override
        public void setItem(int slot, ItemStack itemStack) {
            this.delegate.setItem(slot, itemStack);
        }

        @Override
        public int getMaxStackSize() {
            return this.delegate.getMaxStackSize();
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack itemStack) {
            return this.delegate.canPlaceItem(slot, itemStack);
        }

        @Override
        public void setChanged() {
            this.delegate.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return this.delegate.stillValid(player);
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < this.size; i++) {
                this.delegate.setItem(i, ItemStack.EMPTY);
            }
        }
    }
}
