package com.astrolabs.exthermal.content.blockentity;

import com.astrolabs.exthermal.content.menu.PulverizerMenu;
import com.astrolabs.exthermal.content.recipe.PulverizerRecipe;
import com.astrolabs.exthermal.registry.ModBlockEntities;
import com.astrolabs.exthermal.registry.ModConfigs;
import com.astrolabs.exthermal.registry.ModRecipeTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class PulverizerBlockEntity extends BlockEntity implements MenuProvider {
    private static class ModEnergyStorage extends EnergyStorage {
        public ModEnergyStorage(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract);
        }
        public void setEnergy(int value) {
            this.energy = Math.min(value, getMaxEnergyStored());
        }
    }

    private final ModEnergyStorage energy = new ModEnergyStorage(10000, 200, 200);
    private LazyOptional<IEnergyStorage> energyCap = LazyOptional.empty();

    // 0 = input, 1..4 = outputs
    private final ItemStackHandler items = new ItemStackHandler(5) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            // No insertion into output slots
            if (slot >= 1) return false;
            return super.isItemValid(slot, stack);
        }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.empty();

    private int progress = 0;
    private int maxProgress = 0;

    public PulverizerBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        super(ModBlockEntities.PULVERIZER.get(), pos, state);
    }

    public @NotNull ItemStackHandler getItems() { return items; }

    @Override
    public void onLoad() {
        super.onLoad();
        this.energyCap = LazyOptional.of(() -> energy);
        this.itemCap = LazyOptional.of(() -> items);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.energyCap.invalidate();
        this.itemCap.invalidate();
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.put("Items", items.serializeNBT());
        tag.putInt("Progress", progress);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Energy")) {
            energy.setEnergy(tag.getInt("Energy"));
        }
        if (tag.contains("Items")) {
            // Ensure handler size is at least 5 before deserializing (future-proofing)
            CompoundTag itemsTag = tag.getCompound("Items");
            int sz = itemsTag.contains("Size") ? itemsTag.getInt("Size") : 0;
            if (sz < 5) itemsTag.putInt("Size", 5);
            items.deserializeNBT(itemsTag);
        }
        this.progress = tag.getInt("Progress");
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable net.minecraft.core.Direction side) {
        if (cap == ForgeCapabilities.ENERGY) return energyCap.cast();
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(cap, side);
    }

    public static void serverTick(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull PulverizerBlockEntity be) {
        if (level.isClientSide) return;

        ItemStack input = be.items.getStackInSlot(0);
        if (input.isEmpty()) {
            be.resetProgress();
            return;
        }

        // Find pulverizer recipe matching input
        PulverizerRecipe match = null;
        List<PulverizerRecipe> candidates = level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.PULVERIZING.get());
        for (PulverizerRecipe r : candidates) {
            if (r.getInput().test(input)) {
                match = r; break;
            }
        }
        if (match == null) {
            be.resetProgress();
            return;
        }

        // Determine outputs: primary plus optional secondary with chance
        List<ItemStack> outputs = new ArrayList<>();
        outputs.add(match.getPrimaryResult().copy());
        match.getSecondary().ifPresent(sec -> {
            float clamped = Math.max(0f, Math.min(1f, sec.getChance()));
            if (level.getRandom().nextFloat() < clamped) {
                outputs.add(sec.getStack().copy());
            }
        });

        if (!be.canOutputAll(outputs)) {
            return; // wait until space
        }

        int baseTime = Math.max(1, match.getTime());
        double tMul = ModConfigs.PULVERIZER_TIME_MULTIPLIER.get();
        int time = Math.max(1, (int) Math.round(baseTime * tMul));
        be.maxProgress = time;

        int baseEnergy = Math.max(1, match.getEnergy());
        double eMul = ModConfigs.PULVERIZER_ENERGY_MULTIPLIER.get();
        int totalEnergy = Math.max(1, (int) Math.round(baseEnergy * eMul));
        int energyPerTick = Math.max(1, (totalEnergy + time - 1) / time);

        if (ModConfigs.DEBUG_POWER.get()) {
            be.energy.receiveEnergy(Math.max(energyPerTick * 2, 200), false);
        }
        if (be.energy.extractEnergy(energyPerTick, true) < energyPerTick) {
            return;
        }
        be.energy.extractEnergy(energyPerTick, false);
        be.progress++;

        if (be.progress >= time) {
            be.items.extractItem(0, 1, false);
            for (ItemStack s : outputs) {
                be.mergeOutput(s.copy());
            }
            be.progress = 0;
            be.maxProgress = 0;
            be.setChanged();
        }
    }

    private boolean canOutputAll(@NotNull List<ItemStack> stacks) {
        // simulate insertion across slots 1..4
        int outSlots = Math.min(4, Math.max(0, items.getSlots() - 1));
        ItemStack[] sim = new ItemStack[outSlots > 0 ? outSlots : 0];
        for (int i = 0; i < outSlots; i++) sim[i] = items.getStackInSlot(1 + i).copy();
        for (ItemStack in : stacks) {
            ItemStack toInsert = in.copy();
            // try merge into existing stacks first
            for (int i = 0; i < outSlots && !toInsert.isEmpty(); i++) {
                ItemStack ex = sim[i];
                if (!ex.isEmpty() && ItemStack.isSameItemSameTags(ex, toInsert)) {
                    int limit = Math.min(ex.getMaxStackSize(), items.getSlotLimit(1 + i));
                    int space = limit - ex.getCount();
                    if (space > 0) {
                        int move = Math.min(space, toInsert.getCount());
                        ex.grow(move);
                        toInsert.shrink(move);
                    }
                }
            }
            // try place into empty slot
            for (int i = 0; i < outSlots && !toInsert.isEmpty(); i++) {
                if (sim[i].isEmpty()) {
                    int limit = Math.min(toInsert.getMaxStackSize(), items.getSlotLimit(1 + i));
                    int move = Math.min(limit, toInsert.getCount());
                    sim[i] = toInsert.copy();
                    sim[i].setCount(move);
                    toInsert.shrink(move);
                }
            }
            if (!toInsert.isEmpty()) return false;
        }
        return true;
    }

    private void mergeOutput(@NotNull ItemStack stack) {
        int outSlots = Math.min(4, Math.max(0, items.getSlots() - 1));
        // first try merge
        for (int i = 0; i < outSlots && !stack.isEmpty(); i++) {
            int idx = 1 + i;
            ItemStack ex = items.getStackInSlot(idx);
            if (!ex.isEmpty() && ItemStack.isSameItemSameTags(ex, stack)) {
                int limit = Math.min(ex.getMaxStackSize(), items.getSlotLimit(idx));
                int space = limit - ex.getCount();
                if (space > 0) {
                    int move = Math.min(space, stack.getCount());
                    ex.grow(move);
                    stack.shrink(move);
                }
            }
        }
        // then place into empty slot
        for (int i = 0; i < outSlots && !stack.isEmpty(); i++) {
            int idx = 1 + i;
            ItemStack ex = items.getStackInSlot(idx);
            if (ex.isEmpty()) {
                int limit = Math.min(stack.getMaxStackSize(), items.getSlotLimit(idx));
                int move = Math.min(limit, stack.getCount());
                ItemStack placed = stack.copy();
                placed.setCount(move);
                items.setStackInSlot(idx, placed);
                stack.shrink(move);
                if (stack.isEmpty()) break;
            }
        }
    }

    private void resetProgress() {
        if (this.progress != 0) {
            this.progress = 0;
            setChanged();
        }
        this.maxProgress = 0;
    }

    public @NotNull SimpleContainer getContainer() {
        SimpleContainer inv = new SimpleContainer(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) {
            inv.setItem(i, items.getStackInSlot(i).copy());
        }
        return inv;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("block.exthermal.pulverizer");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new PulverizerMenu(id, playerInventory, this);
    }

    // Exposed for GUI syncing
    public int getProgress() { return progress; }
    public int getMaxProgress() { return Math.max(1, maxProgress); }
    public int getEnergyStored() { return energy.getEnergyStored(); }
    public int getMaxEnergyStored() { return energy.getMaxEnergyStored(); }
}
