package com.astrolabs.exthermal.content.menu;

import com.astrolabs.exthermal.content.blockentity.SieveBlockEntity;
import com.astrolabs.exthermal.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraftforge.items.SlotItemHandler;
import com.astrolabs.exthermal.registry.ModTags;

public class SieveMenu extends AbstractContainerMenu {
    private final SieveBlockEntity be;
    private final ContainerLevelAccess access;
    private int progress, maxProgress, energy, maxEnergy;

    public SieveMenu(int id, Inventory inv, FriendlyByteBuf data) {
        this(id, inv, getBlockEntity(inv, data));
    }

    private static SieveBlockEntity getBlockEntity(Inventory inv, FriendlyByteBuf data) {
        BlockPos pos = data.readBlockPos();
        Level level = inv.player.level();
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof SieveBlockEntity sieve) return sieve;
        throw new IllegalStateException("SieveBlockEntity not found at " + pos);
    }

    public SieveMenu(int id, Inventory inv, SieveBlockEntity be) {
        super(ModMenuTypes.SIEVE.get(), id);
        this.be = be;
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());

        // Sieve slots
        // Input
        this.addSlot(new SlotItemHandler(be.getItems(), 0, 56, 35));
        // Mesh (accepts only items in exthermal:sieve_meshes)
        this.addSlot(new SlotItemHandler(be.getItems(), 1, 56, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModTags.SIEVE_MESHES);
            }
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        // Outputs (2x2 grid on right)
        this.addSlot(new SlotItemHandler(be.getItems(), 2, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        this.addSlot(new SlotItemHandler(be.getItems(), 3, 134, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        this.addSlot(new SlotItemHandler(be.getItems(), 4, 116, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });
        this.addSlot(new SlotItemHandler(be.getItems(), 5, 134, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) { return false; }
        });

        // Catalyst slot (below input)
        this.addSlot(new SlotItemHandler(be.getItems(), 6, 56, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModTags.SIEVE_CATALYSTS);
            }
            @Override
            public int getMaxStackSize() { return 1; }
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
    public boolean stillValid(Player player) {
        return stillValid(access, player, be.getBlockState().getBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            itemstack = stack.copy();
            int beSlots = 7;
            int playerStart = beSlots;
            int playerEnd = this.slots.size();
            if (index < beSlots) { // from BE to player
                if (!this.moveItemStackTo(stack, playerStart, playerEnd, true)) return ItemStack.EMPTY;
            } else { // from player to BE
                if (stack.is(ModTags.SIEVE_MESHES)) {
                    if (!this.moveItemStackTo(stack, 1, 2, false)) return ItemStack.EMPTY; // mesh slot only
                } else if (stack.is(ModTags.SIEVE_CATALYSTS)) {
                    if (!this.moveItemStackTo(stack, 6, 7, false)) return ItemStack.EMPTY; // catalyst slot only
                } else {
                    if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY; // input slot only
                }
            }
            if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return itemstack;
    }

    public SieveBlockEntity getBlockEntity() { return be; }

    public int getProgress() { return progress; }
    public int getMaxProgress() { return Math.max(1, maxProgress); }
    public int getEnergy() { return energy; }
    public int getMaxEnergy() { return Math.max(1, maxEnergy); }
}
