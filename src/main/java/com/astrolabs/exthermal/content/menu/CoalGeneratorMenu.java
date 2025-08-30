package com.astrolabs.exthermal.content.menu;

import com.astrolabs.exthermal.content.blockentity.CoalGeneratorBlockEntity;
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

public class CoalGeneratorMenu extends AbstractContainerMenu {
    private final CoalGeneratorBlockEntity be;
    private final ContainerLevelAccess access;
    private int burn, burnMax, energy, maxEnergy;

    public CoalGeneratorMenu(int id, @NotNull Inventory inv, @NotNull FriendlyByteBuf data) {
        this(id, inv, getBlockEntity(inv, data));
    }

    private static @NotNull CoalGeneratorBlockEntity getBlockEntity(@NotNull Inventory inv, @NotNull FriendlyByteBuf data) {
        BlockPos pos = data.readBlockPos();
        Level level = inv.player.level();
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof CoalGeneratorBlockEntity gen) return gen;
        throw new IllegalStateException("CoalGeneratorBlockEntity not found at " + pos);
    }

    public CoalGeneratorMenu(int id, @NotNull Inventory inv, @NotNull CoalGeneratorBlockEntity be) {
        super(ModMenuTypes.COAL_GENERATOR.get(), id);
        this.be = be;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        // Fuel slot (0)
        this.addSlot(new SlotItemHandler(be.getItems(), 0, 56, 35));

        // Sync burn/energy
        ContainerData data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> be.getBurnTime();
                    case 1 -> be.getMaxBurnTime();
                    case 2 -> be.getEnergyStored();
                    case 3 -> be.getMaxEnergyStored();
                    default -> 0;
                };
            }
            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> burn = value;
                    case 1 -> burnMax = value;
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
            int beSlots = 1;
            int playerStart = beSlots;
            int playerEnd = this.slots.size();
            if (index < beSlots) { // from BE to player
                if (!this.moveItemStackTo(stack, playerStart, playerEnd, true)) return ItemStack.EMPTY;
            } else { // from player to BE (fuel slot only)
                if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return itemstack;
    }

    public @NotNull CoalGeneratorBlockEntity getBlockEntity() { return be; }
    public int getBurn() { return burn; }
    public int getBurnMax() { return Math.max(1, burnMax); }
    public int getEnergy() { return energy; }
    public int getMaxEnergy() { return Math.max(1, maxEnergy); }
}
