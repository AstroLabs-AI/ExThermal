package com.astrolabs.exthermal.content.blockentity;

import com.astrolabs.exthermal.registry.ModBlockEntities;
import com.astrolabs.exthermal.content.menu.SieveMenu;
import com.astrolabs.exthermal.content.recipe.SieveRecipe;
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
import com.astrolabs.exthermal.registry.ModConfigs;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.astrolabs.exthermal.registry.ModTags;
import java.util.List;
import java.util.stream.Collectors;
import java.util.ArrayList;
import net.minecraft.util.RandomSource;

public class SieveBlockEntity extends BlockEntity implements MenuProvider {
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

    private final ItemStackHandler items = new ItemStackHandler(7) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot == 1) return stack.is(ModTags.SIEVE_MESHES); // mesh only
            if (slot == 6) return stack.is(ModTags.SIEVE_CATALYSTS); // catalyst only
            if (slot >= 2 && slot <= 5) return false; // no insertion into output slots
            return super.isItemValid(slot, stack);
        }
        @Override
        public int getSlotLimit(int slot) {
            if (slot == 1 || slot == 6) return 1;
            return super.getSlotLimit(slot);
        }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.empty();

    private int progress = 0;
    private int maxProgress = 0;
    // Manual tick buffer consumed to progress without FE; filled by Hand Crank
    private int manualTickBuffer = 0;

    public SieveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SIEVE.get(), pos, state);
    }

    public ItemStackHandler getItems() {
        return items;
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

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.put("Items", items.serializeNBT());
        tag.putInt("Progress", progress);
        tag.putInt("ManualTicks", manualTickBuffer);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Energy")) {
            energy.setEnergy(tag.getInt("Energy"));
        }
        if (tag.contains("Items")) {
            // Backward-compat migration: pre-v2 saves may have only 3 slots.
            // Ensure handler size is at least 7 before deserializing.
            CompoundTag itemsTag = tag.getCompound("Items");
            int sz = itemsTag.contains("Size") ? itemsTag.getInt("Size") : 0;
            if (sz < 7) {
                itemsTag.putInt("Size", 7);
            }
            items.deserializeNBT(itemsTag);
        }
        this.progress = tag.getInt("Progress");
        if (tag.contains("ManualTicks")) {
            this.manualTickBuffer = Math.max(0, tag.getInt("ManualTicks"));
        }
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable net.minecraft.core.Direction side) {
        if (cap == ForgeCapabilities.ENERGY) return energyCap.cast();
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        return super.getCapability(cap, side);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SieveBlockEntity be) {
        if (!level.isClientSide) {
            ItemStack input = be.items.getStackInSlot(0);
            ItemStack mesh = be.items.getStackInSlot(1);
            if (input.isEmpty()) {
                be.resetProgress();
                return;
            }
            // require a mesh
            if (mesh.isEmpty() || !mesh.is(ModTags.SIEVE_MESHES)) {
                be.resetProgress();
                return;
            }

            // Find matching recipes by input and (optional) mesh requirement
            List<SieveRecipe> candidates = level.getRecipeManager()
                    .getAllRecipesFor(ModRecipeTypes.SIEVING.get())
                    .stream()
                    .filter(r -> r.getInput().test(input))
                    .filter(r -> r.getMeshRequirement().isEmpty() || r.getMeshRequirement().test(mesh))
                    .collect(Collectors.toList());

            SieveRecipe match = null;
            if (!candidates.isEmpty()) {
                // Prefer recipes that specify a mesh requirement when available
                List<SieveRecipe> prefMesh = candidates.stream()
                        .filter(r -> !r.getMeshRequirement().isEmpty())
                        .collect(Collectors.toList());
                List<SieveRecipe> pool = prefMesh.isEmpty() ? candidates : prefMesh;
                // Within the pool, prefer multi-output (v2) recipes over legacy single-output
                match = pool.stream().filter(SieveRecipe::hasMultiResults).findFirst()
                        .orElse(pool.get(0));
            }

            if (match == null) {
                be.resetProgress();
                return;
            }

            // Determine outputs (independent rolls); fallback to base result if none passed
            List<ItemStack> rollOutputs = new ArrayList<>();
            if (match.hasMultiResults()) {
                RandomSource rand = level.getRandom();
                for (SieveRecipe.ResultEntry re : match.getResults()) {
                    float chance = Math.max(0f, Math.min(1f, re.getChance()));
                    if (rand.nextFloat() < chance) {
                        rollOutputs.add(re.getStack().copy());
                    }
                }
                if (rollOutputs.isEmpty()) {
                    rollOutputs.add(match.getResultItem(level.registryAccess()));
                }
            } else {
                rollOutputs.add(match.getResultItem(level.registryAccess()));
            }

            // Apply contamination tag to outputs if enabled and conditions met
            boolean contamEnabled = ModConfigs.SIEVE_CONTAMINATION_ENABLED.get();
            if (contamEnabled && input.is(ModTags.CONTAMINATING_INPUTS) && !mesh.is(ModTags.RADIATION_SAFE_MESHES)) {
                String contamKey = ModConfigs.SIEVE_CONTAMINATED_NBT_KEY.get();
                for (ItemStack s : rollOutputs) {
                    CompoundTag t = s.getOrCreateTag();
                    t.putBoolean(contamKey, true);
                }
            }

            if (!be.canOutputAll(rollOutputs)) {
                return; // wait until space
            }

            int baseTime = Math.max(1, match.getTime());
            double tMul = ModConfigs.SIEVE_TIME_MULTIPLIER.get();
            // Catalyst speeds processing slightly when installed
            ItemStack catalyst = be.items.getStackInSlot(6);
            if (!catalyst.isEmpty() && catalyst.is(ModTags.SIEVE_CATALYSTS)) {
                tMul *= ModConfigs.SIEVE_CATALYST_TIME_MULTIPLIER.get();
            }
            int time = Math.max(1, (int) Math.round(baseTime * tMul));
            be.maxProgress = time;
            int baseEnergy = Math.max(1, match.getEnergy());
            double eMul = ModConfigs.SIEVE_ENERGY_MULTIPLIER.get();
            int totalEnergy = Math.max(1, (int) Math.round(baseEnergy * eMul));
            int energyPerTick = Math.max(1, (totalEnergy + time - 1) / time);
            // Debug auto-charge (alpha quality-of-life)
            if (ModConfigs.DEBUG_POWER.get()) {
                be.energy.receiveEnergy(Math.max(energyPerTick * 2, 200), false);
            }
            // Try to progress using FE; fallback to manual tick buffer if available
            boolean progressed = false;
            if (be.energy.extractEnergy(energyPerTick, true) >= energyPerTick) {
                be.energy.extractEnergy(energyPerTick, false);
                be.progress++;
                progressed = true;
            } else if (be.manualTickBuffer > 0) {
                be.manualTickBuffer--;
                be.progress++;
                progressed = true;
            }
            if (!progressed) {
                return; // neither FE nor manual ticks available
            }

            if (be.progress >= time) {
                // craft
                be.items.extractItem(0, 1, false);
                for (ItemStack s : rollOutputs) {
                    be.mergeOutput(s.copy());
                }
                be.progress = 0;
                be.maxProgress = 0;
                be.setChanged();
            }
        }
    }

    private boolean canOutputAll(List<ItemStack> stacks) {
        // simulate insertion across slots 2..5
        int outSlots = Math.min(4, Math.max(0, items.getSlots() - 2));
        ItemStack[] sim = new ItemStack[outSlots > 0 ? outSlots : 0];
        for (int i = 0; i < outSlots; i++) sim[i] = items.getStackInSlot(2 + i).copy();
        for (ItemStack in : stacks) {
            ItemStack toInsert = in.copy();
            // try merge into existing stacks first
            for (int i = 0; i < outSlots && !toInsert.isEmpty(); i++) {
                ItemStack ex = sim[i];
                if (!ex.isEmpty() && ItemStack.isSameItemSameTags(ex, toInsert)) {
                    int space = Math.min(ex.getMaxStackSize(), ex.getMaxStackSize()) - ex.getCount();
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
                    sim[i] = toInsert.copy();
                    toInsert.setCount(0);
                }
            }
            if (!toInsert.isEmpty()) return false;
        }
        return true;
    }

    private void mergeOutput(ItemStack stack) {
        // first try merge with matching stacks in 2..5
        int outSlots = Math.min(4, Math.max(0, items.getSlots() - 2));
        for (int i = 0; i < outSlots && !stack.isEmpty(); i++) {
            int idx = 2 + i;
            ItemStack ex = items.getStackInSlot(idx);
            if (!ex.isEmpty() && ItemStack.isSameItemSameTags(ex, stack)) {
                int space = Math.min(ex.getMaxStackSize(), ex.getMaxStackSize()) - ex.getCount();
                if (space > 0) {
                    int move = Math.min(space, stack.getCount());
                    ex.grow(move);
                    stack.shrink(move);
                }
            }
        }
        // then place into empty slot
        for (int i = 0; i < outSlots && !stack.isEmpty(); i++) {
            int idx = 2 + i;
            ItemStack ex = items.getStackInSlot(idx);
            if (ex.isEmpty()) {
                items.setStackInSlot(idx, stack.copy());
                stack.setCount(0);
                break;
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

    public SimpleContainer getContainer() {
        SimpleContainer inv = new SimpleContainer(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) {
            inv.setItem(i, items.getStackInSlot(i).copy());
        }
        return inv;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.exthermal.sieve");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new SieveMenu(id, playerInventory, this);
    }

    // Exposed for GUI syncing
    public int getProgress() {
        return progress;
    }
    public int getMaxProgress() {
        return Math.max(1, maxProgress);
    }
    public int getEnergyStored() {
        return energy.getEnergyStored();
    }
    public int getMaxEnergyStored() {
        return energy.getMaxEnergyStored();
    }

    // Hand Crank integration
    public void addManualTicks(int ticks) {
        if (ticks <= 0) return;
        // Prevent unbounded accumulation
        manualTickBuffer = Math.min(100, manualTickBuffer + ticks);
        setChanged();
    }
}
