package com.astrolabs.exthermal.content.menu;

import com.astrolabs.exthermal.content.blockentity.PulverizerBlockEntity;
import com.astrolabs.exthermal.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class PulverizerMenu extends AbstractContainerMenu {
    private final PulverizerBlockEntity be;
    private final ContainerLevelAccess access;
    private int progress, maxProgress, energy, maxEnergy;

    public PulverizerMenu(int id, @NotNull Inventory inv, @NotNull FriendlyByteBuf data) {
        this(id, inv, getBlockEntity(inv, data));
    }

    private static @NotNull PulverizerBlockEntity getBlockEntity(@NotNull Inventory inv, @NotNull FriendlyByteBuf data) {
        BlockPos pos = data.readBlockPos();
        Level level = inv.player.level();
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof PulverizerBlockEntity mach) return mach;
        throw new IllegalStateException("PulverizerBlockEntity not found at " + pos);
    }

    public PulverizerMenu(int id, @NotNull Inventory inv, @NotNull PulverizerBlockEntity be) {
        super(ModMenuTypes.PULVERIZER.get(), id);
        this.be = be;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        // Pulverizer slots
        // Input (0)
        this.addSlot(new SlotItemHandler(be.getItems(), 0, 56, 35));
        // Outputs (1..4) 2x2 grid on right
        this.addSlot(new SlotItemHandler(be.getItems(), 1, 116, 35) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        this.addSlot(new SlotItemHandler(be.getItems(), 2, 134, 35) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        this.addSlot(new SlotItemHandler(be.getItems(), 3, 116, 53) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });
        this.addSlot(new SlotItemHandler(be.getItems(), 4, 134, 53) {
            @Override public boolean mayPlace(@NotNull ItemStack stack) { return false; }
        });

        // Sync progress/energy to client
        ContainerData data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> be.getProgress();
                    case 1 -> be.getMaxProgress();
                    case 2 -> be.getEnergyStored();
                    case 3 -> be.getMaxEnergyStored();
                    default -> 0;
                };
            }
            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> progress = value;
                    case 1 -> maxProgress = value;
                    case 2 -> energy = value;
                    case 3 -> maxEnergy = value;
                }
            }
            @Override
            public int getCount() { return 4; }
        };
        this.addDataSlots(data);

        // Player inventory
        int startX = 8;
        int startY = 84;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, startX + col * 18, startY + row * 18));
            }
        }
        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, startX + col * 18, startY + 58));
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(access, player, be.getBlockState().getBlock());
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            itemstack = stack.copy();
            int beSlots = 5;
            int playerStart = beSlots;
            int playerEnd = this.slots.size();
            if (index < beSlots) { // from BE to player
                if (!this.moveItemStackTo(stack, playerStart, playerEnd, true)) return ItemStack.EMPTY;
            } else { // from player to BE (input only)
                if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return itemstack;
    }

    public @NotNull PulverizerBlockEntity getBlockEntity() { return be; }
    public int getProgress() { return progress; }
    public int getMaxProgress() { return Math.max(1, maxProgress); }
    public int getEnergy() { return energy; }
    public int getMaxEnergy() { return Math.max(1, maxEnergy); }
}
