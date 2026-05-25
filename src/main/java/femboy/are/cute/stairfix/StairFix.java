package femboys.are.cute.stairFix;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class StairFix extends JavaPlugin {

    @Override
    public void onEnable() {
        getServer().getScheduler().runTaskLater(this, this::fixStairRecipes, 1L);
    }

    private void fixStairRecipes() {
        Tag<Material> stairsTag = Bukkit.getTag(Tag.REGISTRY_BLOCKS, NamespacedKey.minecraft("stairs"), Material.class);

        if (stairsTag == null) {
            getLogger().severe("Please a Version that has Minecrafts Item/Block Tag System (1.13+)");
            return;
        }

        List<ShapedRecipe> newRecipes = new ArrayList<>();
        List<NamespacedKey> keysToRemove = new ArrayList<>();
        Iterator<Recipe> recipeIterator = Bukkit.recipeIterator();

        while (recipeIterator.hasNext()) {
            Recipe recipe = recipeIterator.next();

            if (!(recipe instanceof ShapedRecipe)) {
                continue;
            }

            ShapedRecipe shapedRecipe = (ShapedRecipe) recipe;
            Material resultType = shapedRecipe.getResult().getType();

            if (!stairsTag.isTagged(resultType)) {
                continue;
            }

            RecipeChoice ingredientChoice = null;
            for (RecipeChoice choice : shapedRecipe.getChoiceMap().values()) {
                if (choice != null) {
                    ingredientChoice = choice;
                    break;
                }
            }

            if (ingredientChoice == null) {
                continue;
            }

            keysToRemove.add(shapedRecipe.getKey());

            NamespacedKey originalKey = shapedRecipe.getKey();
            ShapedRecipe fixedRecipe = new ShapedRecipe(originalKey, shapedRecipe.getResult());

            fixedRecipe.shape(
                    "I ",
                    "II"
            );
            fixedRecipe.setIngredient('I', ingredientChoice);

            newRecipes.add(fixedRecipe);
        }

        for (NamespacedKey key : keysToRemove) {
            Bukkit.removeRecipe(key);
        }

        for (ShapedRecipe fixedRecipe : newRecipes) {
            Bukkit.addRecipe(fixedRecipe);
        }

        getLogger().info(newRecipes.size() + " Stair Recipies have been fixed!");
    }
}