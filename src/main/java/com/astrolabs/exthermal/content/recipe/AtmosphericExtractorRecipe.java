package com.astrolabs.exthermal.content.recipe;

import com.astrolabs.exthermal.registry.ModRecipeSerializers;
import com.astrolabs.exthermal.registry.ModRecipeTypes;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AtmosphericExtractorRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final ItemStack resultSample; // representative output for UI/sample
    private final int energy;
    private final int time;
    private final List<ResultEntry> results; // multi-results with chance

    public AtmosphericExtractorRecipe(@NotNull ResourceLocation id, @NotNull ItemStack resultSample, int energy, int time, List<ResultEntry> results) {
        this.id = id;
        this.resultSample = resultSample == null ? ItemStack.EMPTY : resultSample;
        this.energy = energy;
        this.time = time;
        this.results = results == null ? Collections.emptyList() : List.copyOf(results);
    }

    public int getEnergy() { return energy; }
    public int getTime() { return time; }
    public @NotNull List<ResultEntry> getResults() { return results; }
    public boolean hasMultiResults() { return !results.isEmpty(); }

    /** Representative sample output for JEI/UI. */
    public @NotNull ItemStack getResultItemSample() { return resultSample.copy(); }

    @Override
    public boolean matches(@NotNull Container container, @NotNull Level level) {
        // No input; the block entity will drive selection and processing.
        return false;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull Container container, @NotNull RegistryAccess access) {
        return resultSample.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) { return true; }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull RegistryAccess access) { return resultSample.copy(); }

    @Override
    public @NotNull ResourceLocation getId() { return id; }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() { return ModRecipeSerializers.ATMOSPHERIC_EXTRACTING.get(); }

    @Override
    public @NotNull RecipeType<?> getType() { return ModRecipeTypes.ATMOSPHERIC_EXTRACTING.get(); }

    @Override
    public boolean isSpecial() { return true; }

    @Override
    public @NotNull NonNullList<net.minecraft.world.item.crafting.Ingredient> getIngredients() {
        // No inputs
        return NonNullList.create();
    }

    public static class Serializer implements RecipeSerializer<AtmosphericExtractorRecipe> {
        @Override
        public @NotNull AtmosphericExtractorRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject json) {
            int energy = GsonHelper.getAsInt(json, "energy", 400);
            int time = GsonHelper.getAsInt(json, "time", 200);
            // Parse multi-results (required for this recipe type, but tolerate empty in case of data issues)
            List<ResultEntry> results = Collections.emptyList();
            if (json.has("results")) {
                JsonArray arr = GsonHelper.getAsJsonArray(json, "results");
                List<ResultEntry> tmp = new ArrayList<>();
                for (int i = 0; i < arr.size(); i++) {
                    JsonObject o = GsonHelper.convertToJsonObject(arr.get(i), "result");
                    ItemStack stack = ShapedRecipe.itemStackFromJson(o);
                    float chance = GsonHelper.getAsFloat(o, "chance", 1.0f);
                    tmp.add(new ResultEntry(stack, chance));
                }
                results = tmp;
            }
            // Optional representative result for UI if not specified, derive from first result
            ItemStack sample = ItemStack.EMPTY;
            if (json.has("result")) {
                sample = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            } else if (!results.isEmpty()) {
                sample = results.get(0).getStack().copy();
            }
            return new AtmosphericExtractorRecipe(id, sample, energy, time, results);
        }

        @Override
        public AtmosphericExtractorRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buf) {
            ItemStack sample = buf.readItem();
            int energy = buf.readVarInt();
            int time = buf.readVarInt();
            boolean hasList = buf.readBoolean();
            List<ResultEntry> results = Collections.emptyList();
            if (hasList) {
                int n = buf.readVarInt();
                List<ResultEntry> tmp = new ArrayList<>(n);
                for (int i = 0; i < n; i++) {
                    ItemStack stack = buf.readItem();
                    float chance = buf.readFloat();
                    tmp.add(new ResultEntry(stack, chance));
                }
                results = tmp;
            }
            return new AtmosphericExtractorRecipe(id, sample, energy, time, results);
        }

        @Override
        public void toNetwork(@NotNull FriendlyByteBuf buf, @NotNull AtmosphericExtractorRecipe recipe) {
            buf.writeItem(recipe.resultSample);
            buf.writeVarInt(recipe.energy);
            buf.writeVarInt(recipe.time);
            boolean hasList = !recipe.results.isEmpty();
            buf.writeBoolean(hasList);
            if (hasList) {
                buf.writeVarInt(recipe.results.size());
                for (ResultEntry re : recipe.results) {
                    buf.writeItem(re.stack);
                    buf.writeFloat(re.chance);
                }
            }
        }
    }

    public static class ResultEntry {
        private final ItemStack stack;
        private final float chance; // 0.0 - 1.0
        public ResultEntry(@NotNull ItemStack stack, float chance) {
            this.stack = stack; this.chance = chance;
        }
        public ItemStack getStack() { return stack; }
        public float getChance() { return chance; }
    }
}
