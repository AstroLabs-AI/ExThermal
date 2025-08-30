package com.astrolabs.exthermal.content.recipe;

import com.astrolabs.exthermal.registry.ModRecipeSerializers;
import com.astrolabs.exthermal.registry.ModRecipeTypes;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SieveRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient input;
    private final ItemStack result;
    private final int energy;
    private final int time;
    private final Ingredient meshRequirement;
    private final List<ResultEntry> results;

    public SieveRecipe(ResourceLocation id, Ingredient input, ItemStack result, int energy, int time, Ingredient meshRequirement) {
        this(id, input, result, energy, time, meshRequirement, Collections.emptyList());
    }

    public SieveRecipe(ResourceLocation id, Ingredient input, ItemStack result, int energy, int time, Ingredient meshRequirement, List<ResultEntry> results) {
        this.id = id;
        this.input = input;
        this.result = result;
        this.energy = energy;
        this.time = time;
        this.meshRequirement = meshRequirement;
        this.results = results == null ? Collections.emptyList() : List.copyOf(results);
    }

    public Ingredient getInput() { return input; }
    public ItemStack getResultItemSample() { return result; }
    public int getEnergy() { return energy; }
    public int getTime() { return time; }
    public Ingredient getMeshRequirement() { return meshRequirement; }
    public List<ResultEntry> getResults() { return results; }
    public boolean hasMultiResults() { return !results.isEmpty(); }

    @Override
    public boolean matches(Container container, Level level) {
        // Not used by vanilla crafting; Sieve BE will match manually
        return false;
    }

    @Override
    public @NotNull ItemStack assemble(Container container, RegistryAccess access) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) { return true; }

    @Override
    public @NotNull ItemStack getResultItem(RegistryAccess access) { return result.copy(); }

    @Override
    public @NotNull ResourceLocation getId() { return id; }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() { return ModRecipeSerializers.SIEVING.get(); }

    @Override
    public @NotNull RecipeType<?> getType() { return ModRecipeTypes.SIEVING.get(); }

    @Override
    public boolean isSpecial() { return true; }

    @Override
    public @NotNull NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(input);
        return list;
    }

    public static class Serializer implements RecipeSerializer<SieveRecipe> {
        @Override
        public @NotNull SieveRecipe fromJson(ResourceLocation id, JsonObject json) {
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(json, "input"));
            int energy = GsonHelper.getAsInt(json, "energy", 200);
            int time = GsonHelper.getAsInt(json, "time", 100);
            Ingredient mesh = Ingredient.EMPTY;
            if (json.has("mesh")) {
                mesh = Ingredient.fromJson(json.get("mesh"));
            }
            // Parse multi-results (optional, v2)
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
            // Legacy single result (optional in v2). If absent, derive from first multi-result for UI/sample.
            ItemStack result = ItemStack.EMPTY;
            if (json.has("result")) {
                result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            } else if (!results.isEmpty()) {
                result = results.get(0).getStack().copy();
            }
            return new SieveRecipe(id, input, result, energy, time, mesh, results);
        }

        @Override
        public SieveRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            Ingredient input = Ingredient.fromNetwork(buf);
            ItemStack result = buf.readItem();
            int energy = buf.readVarInt();
            int time = buf.readVarInt();
            boolean hasMesh = buf.readBoolean();
            Ingredient mesh = hasMesh ? Ingredient.fromNetwork(buf) : Ingredient.EMPTY;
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
            return new SieveRecipe(id, input, result, energy, time, mesh, results);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, SieveRecipe recipe) {
            recipe.input.toNetwork(buf);
            buf.writeItem(recipe.result);
            buf.writeVarInt(recipe.energy);
            buf.writeVarInt(recipe.time);
            boolean hasMesh = !recipe.meshRequirement.isEmpty();
            buf.writeBoolean(hasMesh);
            if (hasMesh) recipe.meshRequirement.toNetwork(buf);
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

        public ResultEntry(ItemStack stack, float chance) {
            this.stack = stack;
            this.chance = chance;
        }

        public ItemStack getStack() { return stack; }
        public float getChance() { return chance; }
    }
}
