package com.astrolabs.exthermal.content.blockentity;

import com.astrolabs.exthermal.content.menu.AtmosphericExtractorMenu;
import com.astrolabs.exthermal.content.recipe.AtmosphericExtractorRecipe;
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

public class AtmosphericExtractorBlockEntity extends BlockEntity implements MenuProvider {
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

    // 0..3 = outputs only (no input)
    private final ItemStackHandler items = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            // No insertion into any slots
            return false;
        }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.empty();

    private int progress = 0;
    private int maxProgress = 0;
    // Cached selection per operation for dynamic variety
    private int currentRecipeIndex = -1;
    private final List<ItemStack> pendingOutputs = new ArrayList<>();

    public AtmosphericExtractorBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        super(ModBlockEntities.ATMOSPHERIC_EXTRACTOR.get(), pos, state);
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
            CompoundTag itemsTag = tag.getCompound("Items");
            int sz = itemsTag.contains("Size") ? itemsTag.getInt("Size") : 0;
            if (sz < 4) itemsTag.putInt("Size", 4);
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

    public static void serverTick(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull AtmosphericExtractorBlockEntity be) {
        if (level.isClientSide) return;

        // No input; find an atmospheric recipe to run
        List<AtmosphericExtractorRecipe> recipes = level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.ATMOSPHERIC_EXTRACTING.get());
        if (recipes.isEmpty()) {
            be.resetProgress();
            return;
        }
        // Pick or validate a recipe index (random per operation)
        if (be.currentRecipeIndex < 0 || be.currentRecipeIndex >= recipes.size()) {
            be.currentRecipeIndex = level.getRandom().nextInt(recipes.size());
            be.pendingOutputs.clear();
            // ensure fresh operation start
            if (be.progress > 0) {
                be.progress = 0;
                be.maxProgress = 0;
            }
        }
        AtmosphericExtractorRecipe match = recipes.get(be.currentRecipeIndex);

        // Determine outputs once per operation; fallback to sample if none
        List<ItemStack> outputs = be.pendingOutputs;
        if (outputs.isEmpty()) {
            if (match.hasMultiResults()) {
                for (AtmosphericExtractorRecipe.ResultEntry re : match.getResults()) {
                    float chance = Math.max(0f, Math.min(1f, re.getChance()));
                    if (level.getRandom().nextFloat() < chance) {
                        outputs.add(re.getStack().copy());
                    }
                }
            }
            if (outputs.isEmpty()) {
                ItemStack sample = match.getResultItem(level.registryAccess());
                if (!sample.isEmpty()) outputs.add(sample.copy());
            }
            if (outputs.isEmpty()) {
                be.resetProgress();
                be.currentRecipeIndex = -1; // try again next tick
                return; // nothing to produce
            }
        }

        if (!be.canOutputAll(outputs)) {
            return; // wait until space
        }

        int baseTime = Math.max(1, match.getTime());
        double tMul = ModConfigs.ATMOSPHERIC_EXTRACTOR_TIME_MULTIPLIER.get();
        int time = Math.max(1, (int) Math.round(baseTime * tMul));
        be.maxProgress = time;

        int baseEnergy = Math.max(1, match.getEnergy());
        double eMul = ModConfigs.ATMOSPHERIC_EXTRACTOR_ENERGY_MULTIPLIER.get();
        int totalEnergy = Math.max(1, (int) Math.round(baseEnergy * eMul));
        int energyPerTick = Math.max(1, (totalEnergy + time - 1) / time);

        if (ModConfigs.DEBUG_POWER.get()) {
            be.energy.receiveEnergy(Math.max(energyPerTick * 2, 200), false);
        }
        if (be.energy.extractEnergy(energyPerTick, true) < energyPerTick) {
            return; // not enough FE
        }
        be.energy.extractEnergy(energyPerTick, false);
        be.progress++;

        if (be.progress >= time) {
            for (ItemStack s : outputs) {
                be.mergeOutput(s.copy());
            }
            outputs.clear();
            be.progress = 0;
            be.maxProgress = 0;
            be.currentRecipeIndex = -1; // pick a new recipe next op
            be.setChanged();
        }
    }

    private boolean canOutputAll(@NotNull List<ItemStack> stacks) {
        int outSlots = Math.min(4, Math.max(0, items.getSlots()));
        ItemStack[] sim = new ItemStack[outSlots > 0 ? outSlots : 0];
        for (int i = 0; i < outSlots; i++) sim[i] = items.getStackInSlot(i).copy();
        for (ItemStack in : stacks) {
            ItemStack toInsert = in.copy();
            // merge into existing
            for (int i = 0; i < outSlots && !toInsert.isEmpty(); i++) {
                ItemStack ex = sim[i];
                if (!ex.isEmpty() && ItemStack.isSameItemSameTags(ex, toInsert)) {
                    int limit = Math.min(ex.getMaxStackSize(), items.getSlotLimit(i));
                    int space = limit - ex.getCount();
                    if (space > 0) {
                        int move = Math.min(space, toInsert.getCount());
                        ex.grow(move);
                        toInsert.shrink(move);
                    }
                }
            }
            // place into empty
            for (int i = 0; i < outSlots && !toInsert.isEmpty(); i++) {
                if (sim[i].isEmpty()) {
                    int limit = Math.min(toInsert.getMaxStackSize(), items.getSlotLimit(i));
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
        int outSlots = Math.min(4, Math.max(0, items.getSlots()));
        // merge first
        for (int i = 0; i < outSlots && !stack.isEmpty(); i++) {
            ItemStack ex = items.getStackInSlot(i);
            if (!ex.isEmpty() && ItemStack.isSameItemSameTags(ex, stack)) {
                int limit = Math.min(ex.getMaxStackSize(), items.getSlotLimit(i));
                int space = limit - ex.getCount();
                if (space > 0) {
                    int move = Math.min(space, stack.getCount());
                    ex.grow(move);
                    stack.shrink(move);
                }
            }
        }
        // then place
        for (int i = 0; i < outSlots && !stack.isEmpty(); i++) {
            ItemStack ex = items.getStackInSlot(i);
            if (ex.isEmpty()) {
                int limit = Math.min(stack.getMaxStackSize(), items.getSlotLimit(i));
                int move = Math.min(limit, stack.getCount());
                ItemStack placed = stack.copy();
                placed.setCount(move);
                items.setStackInSlot(i, placed);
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
        return Component.translatable("block.exthermal.atmospheric_extractor");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new AtmosphericExtractorMenu(id, playerInventory, this);
    }

    // GUI syncing helpers
    public int getProgress() { return progress; }
    public int getMaxProgress() { return Math.max(1, maxProgress); }
    public int getEnergyStored() { return energy.getEnergyStored(); }
    public int getMaxEnergyStored() { return energy.getMaxEnergyStored(); }
}
