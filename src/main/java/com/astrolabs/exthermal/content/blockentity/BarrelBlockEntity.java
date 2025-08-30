package com.astrolabs.exthermal.content.blockentity;

import com.astrolabs.exthermal.registry.ModBlockEntities;
import com.astrolabs.exthermal.registry.ModItems;
import com.astrolabs.exthermal.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BarrelBlockEntity extends BlockEntity implements MenuProvider {
    private static final int LEAF_WATER_MB = 250; // water gained per leaf item
    // Two slots: 0 = input, 1 = output
    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            markForUpdate();
        }
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot == 1) return false; // output only
            // input: allow dust or compostables
            return stack.is(ModItems.DUST.get()) || stack.is(ModTags.COMPOSTABLES);
        }
        @Override
        public int getSlotLimit(int slot) {
            return slot == 1 ? 64 : 64;
        }
    };
    private LazyOptional<IItemHandler> itemCap = LazyOptional.empty();

    // Simple tank: Wooden barrel holds 1000 mB; only water allowed
    private final FluidTank tank = new FluidTank(1000) {
        @Override
        protected void onContentsChanged() {
            markForUpdate();
        }
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.getFluid() == Fluids.WATER;
        }
    };
    private LazyOptional<IFluidHandler> fluidCap = LazyOptional.empty();

    // Processing state
    private int progress = 0;
    private int maxProgress = 0;
    private boolean mixingClay = false;
    private int compostUnits = 0; // 8 units -> 1 dirt

    public BarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BARREL.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        this.itemCap = LazyOptional.of(() -> items);
        this.fluidCap = LazyOptional.of(() -> tank);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.itemCap.invalidate();
        this.fluidCap.invalidate();
    }

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable net.minecraft.core.Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(cap, side);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Items", items.serializeNBT());
        CompoundTag tankTag = new CompoundTag();
        tank.writeToNBT(tankTag);
        tag.put("Tank", tankTag);
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putBoolean("MixingClay", mixingClay);
        tag.putInt("CompostUnits", compostUnits);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Items")) items.deserializeNBT(tag.getCompound("Items"));
        if (tag.contains("Tank")) tank.readFromNBT(tag.getCompound("Tank"));
        this.progress = tag.getInt("Progress");
        this.maxProgress = tag.getInt("MaxProgress");
        this.mixingClay = tag.getBoolean("MixingClay");
        this.compostUnits = tag.getInt("CompostUnits");
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BarrelBlockEntity be) {
        if (level.isClientSide) return;

        ItemStack in = be.items.getStackInSlot(0);
        ItemStack out = be.items.getStackInSlot(1);

        // Clay mixing: Dust + 1000 mB Water -> Clay block
        boolean canMixClay = !in.isEmpty() && in.is(ModItems.DUST.get())
                && be.tank.getFluidAmount() >= 1000
                && be.canOutput(new ItemStack(Blocks.CLAY));

        if (canMixClay) {
            be.mixingClay = true;
            be.maxProgress = 40;
            be.progress++;
            if (be.progress >= be.maxProgress) {
                be.items.extractItem(0, 1, false);
                be.tank.drain(1000, IFluidHandler.FluidAction.EXECUTE);
                be.mergeOutput(new ItemStack(Blocks.CLAY));
                be.resetProgress();
            }
            be.markForUpdate();
            return;
        }

        // If conditions no longer valid, reset mixing state
        if (be.mixingClay) {
            be.resetProgress();
        }

        // Composting path
        // Pull compostables into internal units until reaching 8
        if (be.compostUnits < 8 && !in.isEmpty() && in.is(ModTags.COMPOSTABLES)) {
            be.items.extractItem(0, 1, false);
            be.compostUnits++;
            be.markForUpdate();
        }

        boolean canMakeDirt = be.compostUnits >= 8 && be.canOutput(new ItemStack(Blocks.DIRT));
        if (canMakeDirt) {
            be.maxProgress = 200;
            be.progress++;
            if (be.progress >= be.maxProgress) {
                be.compostUnits -= 8;
                be.mergeOutput(new ItemStack(Blocks.DIRT));
                be.resetProgress();
            }
            be.markForUpdate();
        } else {
            be.resetProgressIfNeededNoWork();
        }
    }

    private void resetProgress() {
        this.progress = 0;
        this.maxProgress = 0;
        this.mixingClay = false;
        markForUpdate();
    }

    private void resetProgressIfNeededNoWork() {
        if (this.progress != 0 || this.maxProgress != 0 || this.mixingClay) {
            this.progress = 0;
            this.maxProgress = 0;
            this.mixingClay = false;
            markForUpdate();
        }
    }

    private boolean canOutput(ItemStack stack) {
        ItemStack ex = items.getStackInSlot(1);
        if (ex.isEmpty()) return true;
        if (!ItemStack.isSameItemSameTags(ex, stack)) return false;
        return ex.getCount() + stack.getCount() <= ex.getMaxStackSize();
    }

    private void mergeOutput(ItemStack stack) {
        ItemStack ex = items.getStackInSlot(1);
        if (ex.isEmpty()) {
            items.setStackInSlot(1, stack.copy());
        } else if (ItemStack.isSameItemSameTags(ex, stack)) {
            int move = Math.min(stack.getCount(), ex.getMaxStackSize() - ex.getCount());
            if (move > 0) {
                ex.grow(move);
                stack.shrink(move);
            }
        }
    }

    public boolean tryInsertItemFromPlayer(Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) return false;
        // Special case: leaves generate water directly and are NOT compostable here
        if (held.getItem() instanceof BlockItem && ((BlockItem) held.getItem()).getBlock().defaultBlockState().is(BlockTags.LEAVES)) {
            int space = tank.getCapacity() - tank.getFluidAmount();
            int per = LEAF_WATER_MB;
            if (space >= per) {
                int maxLeaves = Math.min(held.getCount(), space / per);
                if (maxLeaves > 0) {
                    int filled = tank.fill(new FluidStack(Fluids.WATER, maxLeaves * per), IFluidHandler.FluidAction.EXECUTE);
                    if (filled > 0) {
                        held.shrink(maxLeaves);
                        markForUpdate();
                        return true;
                    }
                }
            }
            // Not enough space to add at least one leaf's worth of water; do not treat leaves as compost
            return false;
        }
        if (!(held.is(ModItems.DUST.get()) || held.is(ModTags.COMPOSTABLES))) return false;
        ItemStack slot = items.getStackInSlot(0);
        int move = Math.min(held.getCount(), 64 - slot.getCount());
        if (move <= 0) return false;
        if (slot.isEmpty()) {
            ItemStack ins = held.copy();
            ins.setCount(Math.min(held.getCount(), 64));
            items.setStackInSlot(0, ins);
            held.shrink(ins.getCount());
        } else if (ItemStack.isSameItemSameTags(slot, held)) {
            int grow = Math.min(move, slot.getMaxStackSize() - slot.getCount());
            if (grow <= 0) return false;
            slot.grow(grow);
            held.shrink(grow);
        } else {
            return false;
        }
        markForUpdate();
        return true;
    }

    public boolean tryExtractOutputToPlayer(Player player) {
        ItemStack out = items.getStackInSlot(1);
        if (out.isEmpty()) return false;
        ItemStack copy = out.copy();
        if (player.addItem(copy)) {
            items.extractItem(1, copy.getCount(), false);
            setChanged();
            return true;
        }
        return false;
    }

    public SimpleContainer getContainer() {
        SimpleContainer c = new SimpleContainer(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) {
            c.setItem(i, items.getStackInSlot(i).copy());
        }
        return c;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.exthermal.wooden_barrel");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv, Player player) {
        // No GUI for now
        return null;
    }

    // Exposed for potential HUD/JEI info
    public int getProgress() { return progress; }
    public int getMaxProgress() { return Math.max(1, maxProgress); }
    public int getFluidAmount() { return tank.getFluidAmount(); }
    public int getFluidCapacity() { return tank.getCapacity(); }
    public boolean isWater() { return tank.getFluid().getFluid() == Fluids.WATER; }
    public int getCompostUnits() { return compostUnits; }

    // --- Client sync helpers ---
    private void markForUpdate() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
