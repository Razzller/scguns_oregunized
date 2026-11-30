package net.razetka.scguns_oregunized.init;

import galena.oreganized.index.OTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.razetka.scguns_oregunized.ScGunsOregunized;

import java.util.function.Supplier;

public enum ModArmorMaterials implements ArmorMaterial {
    MAUVITE("potin", 26, new int[]{2, 7, 6, 2}, 5,
            SoundEvents.ARMOR_EQUIP_IRON, 0f, 0.1f, () -> Ingredient.of(ModItems.MAUVITE_INGOT.get())),

    LEAD_MASK("mauvite_mask", 26, new int[]{1, 0, 0, 0}, 5,
    SoundEvents.ARMOR_EQUIP_IRON, 0f, 0.2f, () -> Ingredient.of(ModItems.MAUVITE_INGOT.get())),

    ELECTRUM_MASK("electrum_mask", 33, new int[]{2, 0, 0, 0}, 20,
            SoundEvents.ARMOR_EQUIP_CHAIN, 0f, 0.0f, () -> Ingredient.of(OTags.Items.INGOTS_ELECTRUM));

    private final String name;
    private final int durabilityMultiplier;
    private final int[] protectionAmount;
    private final int enchantmentValue;
    private final SoundEvent equipSound;
    private final float toughness;
    private final float knockbackResistance;
    private final Supplier<Ingredient> repairIngridient;

    private static final int[] BASE_DURABILITY = {11, 16, 16, 13};

    ModArmorMaterials(String name, int durabilityMultiplier, int[] protectionAmounts, int enchantmentValue, SoundEvent equipSound,
                      float toughness, float knockbackResistance, Supplier<Ingredient> repairIngredient) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.protectionAmount = protectionAmounts;
        this.enchantmentValue = enchantmentValue;
        this.equipSound = equipSound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repairIngridient = repairIngredient;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type pType) {
        return BASE_DURABILITY[pType.ordinal()] * this.durabilityMultiplier;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type pType) {
        return this.protectionAmount[pType.ordinal()];
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return equipSound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return this.repairIngridient.get();
    }

    @Override
    public String getName() {
        return ScGunsOregunized.MOD_ID + ":" + this.name;
    }

    @Override
    public float getToughness() {
        return toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return knockbackResistance;
    }
}
