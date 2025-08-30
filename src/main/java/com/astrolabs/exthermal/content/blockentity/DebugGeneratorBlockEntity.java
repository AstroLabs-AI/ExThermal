package com.astrolabs.exthermal.content.blockentity;

import com.astrolabs.exthermal.registry.ModBlockEntities;
import com.astrolabs.exthermal.registry.ModConfigs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DebugGeneratorBlockEntity extends BlockEntity implements MenuProvider {
    private final EnergyStorage energy = new EnergyStorage(
            () -> ModConfigs.GENERATOR_CAPACITY.get(),
            () -> ModConfigs.GENERATOR_FE_TICK.get(),
            () -> ModConfigs.GENERATOR_FE_TICK.get()
    );
    private LazyOptional<IEnergyStorage> energyCap = LazyOptional.empty();

    public DebugGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEBUG_GENERATOR.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.energyCap = LazyOptional.of(() -> energy);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.energyCap.invalidate();
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ENERGY)
            return energyCap.cast();
        return super.getCapability(cap, side);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DebugGeneratorBlockEntity be) {
        if (level.isClientSide) return;
        if (!ModConfigs.DEBUG_POWER.get()) return;

        int perTick = ModConfigs.GENERATOR_FE_TICK.get();
        // Generate
        be.energy.receiveEnergy(perTick, false);
        // Push to neighbors
        for (Direction dir : Direction.values()) {
            BlockPos np = pos.relative(dir);
            BlockEntity neighbor = level.getBlockEntity(np);
            if (neighbor == null) continue;
            neighbor.getCapability(ForgeCapabilities.ENERGY, dir.getOpposite()).ifPresent(target -> {
                int canExtract = be.energy.extractEnergy(perTick, true);
                if (canExtract > 0) {
                    int accepted = target.receiveEnergy(canExtract, false);
                    if (accepted > 0) {
                        be.energy.extractEnergy(accepted, false);
                    }
                }
            });
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.exthermal.debug_generator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory inv, @NotNull Player player) {
        return null; // No UI for debug generator
    }

    // Small helper to allow dynamic capacity
    private static class EnergyStorage extends net.minecraftforge.energy.EnergyStorage {
        private final java.util.function.IntSupplier capacitySup;
        private final java.util.function.IntSupplier recvSup;
        private final java.util.function.IntSupplier extSup;
        public EnergyStorage(java.util.function.IntSupplier capacity, java.util.function.IntSupplier recv, java.util.function.IntSupplier ext) {
            super(capacity.getAsInt(), recv.getAsInt(), ext.getAsInt());
            this.capacitySup = capacity; this.recvSup = recv; this.extSup = ext;
        }
        @Override public int getMaxEnergyStored() { return capacitySup.getAsInt(); }
        @Override public int receiveEnergy(int maxReceive, boolean simulate) { this.maxReceive = recvSup.getAsInt(); this.maxExtract = extSup.getAsInt(); return super.receiveEnergy(maxReceive, simulate); }
        @Override public int extractEnergy(int maxExtract, boolean simulate) { this.maxReceive = recvSup.getAsInt(); this.maxExtract = extSup.getAsInt(); return super.extractEnergy(maxExtract, simulate); }
    }
}
