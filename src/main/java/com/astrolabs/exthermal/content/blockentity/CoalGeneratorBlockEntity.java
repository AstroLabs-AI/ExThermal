package com.astrolabs.exthermal.content.blockentity;

import com.astrolabs.exthermal.registry.ModBlockEntities;
import com.astrolabs.exthermal.registry.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CoalGeneratorBlockEntity extends BlockEntity implements MenuProvider {
    private static class DynEnergyStorage extends net.minecraftforge.energy.EnergyStorage {
        private final java.util.function.IntSupplier capacitySup;
        private final java.util.function.IntSupplier recvSup;
        private final java.util.function.IntSupplier extSup;
        public DynEnergyStorage(java.util.function.IntSupplier capacity, java.util.function.IntSupplier recv, java.util.function.IntSupplier ext) {
            super(capacity.getAsInt(), recv.getAsInt(), ext.getAsInt());
            this.capacitySup = capacity; this.recvSup = recv; this.extSup = ext;
        }
        @Override public int getMaxEnergyStored() { return capacitySup.getAsInt(); }
        @Override public int receiveEnergy(int maxReceive, boolean simulate) { this.maxReceive = recvSup.getAsInt(); this.maxExtract = extSup.getAsInt(); return super.receiveEnergy(maxReceive, simulate); }
        @Override public int extractEnergy(int maxExtract, boolean simulate) { this.maxReceive = recvSup.getAsInt(); this.maxExtract = extSup.getAsInt(); return super.extractEnergy(maxExtract, simulate); }
        public void setEnergy(int value) { this.energy = Math.min(value, getMaxEnergyStored()); }
    }

    private final DynEnergyStorage energy = new DynEnergyStorage(
            () -> ModConfigs.COALGEN_CAPACITY.get(),
            () -> 0, // generator should not accept energy
            () -> ModConfigs.COALGEN_FE_TICK.get()
    );
    private LazyOptional<IEnergyStorage> energyCap = LazyOptional.empty();

    // Fuel slot 0
    private final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) { setChanged(); }
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0;
        }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.empty();

    private int burnTime = 0;
    private int maxBurnTime = 0;

    public CoalGeneratorBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        super(ModBlockEntities.COAL_GENERATOR.get(), pos, state);
    }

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

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ENERGY) return energyCap.cast();
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(cap, side);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.put("Items", items.serializeNBT());
        tag.putInt("Burn", burnTime);
        tag.putInt("BurnMax", maxBurnTime);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Energy")) energy.setEnergy(tag.getInt("Energy"));
        if (tag.contains("Items")) items.deserializeNBT(tag.getCompound("Items"));
        this.burnTime = tag.getInt("Burn");
        this.maxBurnTime = tag.getInt("BurnMax");
    }

    public static void serverTick(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull CoalGeneratorBlockEntity be) {
        if (level.isClientSide) return;

        int perTick = ModConfigs.COALGEN_FE_TICK.get();

        // If currently burning and there's room, generate power
        if (be.burnTime > 0) {
            int stored = be.energy.getEnergyStored();
            int capacity = be.energy.getMaxEnergyStored();
            if (stored < capacity) {
                int room = capacity - stored;
                int gen = Math.min(perTick, room);
                // add energy internally (receiveEnergy is disabled for input)
                be.energy.setEnergy(stored + gen);
                be.burnTime--;
                be.setChanged();
            }
        }

        // If not burning, try to start burning if energy not full and there is fuel
        if (be.burnTime <= 0 && be.energy.getEnergyStored() < be.energy.getMaxEnergyStored()) {
            ItemStack fuel = be.items.getStackInSlot(0);
            if (!fuel.isEmpty()) {
                int burn = ForgeHooks.getBurnTime(fuel, RecipeType.SMELTING);
                if (burn > 0) {
                    be.burnTime = burn;
                    be.maxBurnTime = burn;
                    ItemStack remainder = fuel.getCraftingRemainingItem();
                    be.items.extractItem(0, 1, false);
                    if (be.items.getStackInSlot(0).isEmpty() && !remainder.isEmpty()) {
                        be.items.setStackInSlot(0, remainder);
                    }
                    be.setChanged();
                }
            }
        }

        // Push energy to neighbors
        if (be.energy.getEnergyStored() > 0) {
            for (Direction dir : Direction.values()) {
                BlockPos np = pos.relative(dir);
                BlockEntity neighbor = level.getBlockEntity(np);
                if (neighbor == null) continue;
                neighbor.getCapability(ForgeCapabilities.ENERGY, dir.getOpposite()).ifPresent(target -> {
                    int canExtract = be.energy.extractEnergy(perTick, true);
                    if (canExtract > 0) {
                        int accepted = target.receiveEnergy(canExtract, false);
                        if (accepted > 0) be.energy.extractEnergy(accepted, false);
                    }
                });
            }
        }
    }

    public @NotNull ItemStackHandler getItems() { return items; }
    public @NotNull SimpleContainer getContainer() {
        SimpleContainer inv = new SimpleContainer(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) inv.setItem(i, items.getStackInSlot(i).copy());
        return inv;
    }

    @Override
    public @NotNull Component getDisplayName() { return Component.translatable("block.exthermal.coal_generator"); }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return new com.astrolabs.exthermal.content.menu.CoalGeneratorMenu(id, inv, this);
    }

    // Exposed for GUI syncing
    public int getEnergyStored() { return energy.getEnergyStored(); }
    public int getMaxEnergyStored() { return energy.getMaxEnergyStored(); }
    public int getBurnTime() { return burnTime; }
    public int getMaxBurnTime() { return Math.max(1, maxBurnTime); }
}
