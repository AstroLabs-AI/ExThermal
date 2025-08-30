package com.astrolabs.exthermal.content.recipe;

import com.astrolabs.exthermal.registry.ModRecipeSerializers;
import com.astrolabs.exthermal.registry.ModRecipeTypes;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Optional;

public class PulverizerRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient input;
    private final ItemStack primary;
    private final int energy;
    private final int time;
    private final Optional<Secondary> secondary;

    public PulverizerRecipe(@NotNull ResourceLocation id, @NotNull Ingredient input, @NotNull ItemStack primary, int energy, int time, @Nullable Optional<Secondary> secondary) {
        this.id = id;
        this.input = input;
        this.primary = primary;
        this.energy = energy;
        this.time = time;
        this.secondary = secondary == null ? Optional.empty() : secondary;
    }

    public @NotNull Ingredient getInput() { return input; }
    public @NotNull ItemStack getPrimaryResult() { return primary; }
    public int getEnergy() { return energy; }
    public int getTime() { return time; }
    public @NotNull Optional<Secondary> getSecondary() { return secondary; }

    @Override
    public boolean matches(@NotNull Container container, @NotNull Level level) {
        return container.getContainerSize() > 0 && input.test(container.getItem(0));
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Container container, @NotNull RegistryAccess access) { return primary.copy(); }

    @Override
    public boolean canCraftInDimensions(int width, int height) { return true; }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess access) { return primary.copy(); }

    @Override
    public @NotNull ResourceLocation getId() { return id; }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() { return ModRecipeSerializers.PULVERIZING.get(); }

    @Override
    public @NotNull RecipeType<?> getType() { return ModRecipeTypes.PULVERIZING.get(); }

    @Override
    public boolean isSpecial() { return true; }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(input);
        return list;
    }

    public static class Secondary {
        private final ItemStack stack;
        private final float chance; // 0..1
        public Secondary(@NotNull ItemStack stack, float chance) {
            this.stack = stack; this.chance = chance;
        }
        public @NotNull ItemStack getStack() { return stack; }
        public float getChance() { return chance; }
    }

    public static class Serializer implements RecipeSerializer<PulverizerRecipe> {
        @Override
        public @NotNull PulverizerRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject json) {
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "input"));
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            int energy = GsonHelper.getAsInt(json, "energy", 1000);
            int time = GsonHelper.getAsInt(json, "time", 200);
            Optional<Secondary> secondary = Optional.empty();
            if (json.has("secondary")) {
                JsonObject sec = GsonHelper.getAsJsonObject(json, "secondary");
                ItemStack s = ShapedRecipe.itemStackFromJson(sec);
                float chance = GsonHelper.getAsFloat(sec, "chance", 0.0f);
                secondary = Optional.of(new Secondary(s, chance));
            }
            return new PulverizerRecipe(id, input, result, energy, time, secondary);
        }

        @Override
        public @NotNull PulverizerRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buf) {
            Ingredient input = Ingredient.fromNetwork(buf);
            ItemStack result = buf.readItem();
            int energy = buf.readVarInt();
            int time = buf.readVarInt();
            boolean hasSec = buf.readBoolean();
            Optional<Secondary> sec = Optional.empty();
            if (hasSec) {
                ItemStack s = buf.readItem();
                float c = buf.readFloat();
                sec = Optional.of(new Secondary(s, c));
            }
            return new PulverizerRecipe(id, input, result, energy, time, sec);
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buf, @NotNull PulverizerRecipe recipe) {
            recipe.input.toNetwork(buf);
            buf.writeItem(recipe.primary);
            buf.writeVarInt(recipe.energy);
            buf.writeVarInt(recipe.time);
            buf.writeBoolean(recipe.secondary.isPresent());
            if (recipe.secondary.isPresent()) {
                Secondary sec = recipe.secondary.get();
                buf.writeItem(sec.stack);
                buf.writeFloat(sec.chance);
            }
        }
    }
}
