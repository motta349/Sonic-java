package com.motta.sonic;

import java.util.EnumMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

/** Modelos de armadura do addon, um por peca. Armaduras de mods usam a textura de ferro. */
public final class SonicArmor {
    private static final EquipmentSlot[] SLOTS =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<EquipmentSlot, ModelPart> MODELS = new EnumMap<>(EquipmentSlot.class);

    private static ModelPart model(EquipmentSlot slot) {
        return MODELS.computeIfAbsent(slot, s -> switch (s) {
            case HEAD -> SonicModels.helmet().bakeRoot();
            case CHEST -> SonicModels.chestplate().bakeRoot();
            case LEGS -> SonicModels.leggings().bakeRoot();
            default -> SonicModels.boots().bakeRoot();
        });
    }

    public static boolean wears(Player player, EquipmentSlot slot) {
        return player.getItemBySlot(slot).getItem() instanceof ArmorItem;
    }

    /** Copia a pose do corpo para a armadura, osso por osso (mesmos nomes). */
    private static void copy(ModelPart body, ModelPart armor, String... names) {
        for (String name : names) {
            if (!body.hasChild(name) || !armor.hasChild(name)) continue;
            ModelPart from = body.getChild(name), to = armor.getChild(name);
            to.copyFrom(from);
        }
    }

    private static ModelPart pose(ModelPart body, EquipmentSlot slot) {
        ModelPart armor = model(slot);
        armor.getAllParts().forEach(ModelPart::resetPose);
        walk(body, armor, "sonic", "root", "full");
        ModelPart bf = body.getChild("sonic").getChild("root").getChild("full");
        ModelPart af = armor.getChild("sonic").getChild("root").getChild("full");
        copy(bf, af, "pelvis", "leg_left", "leg_right");
        for (String leg : new String[] {"leg_left", "leg_right"}) {
            if (af.hasChild(leg)) copy(bf.getChild(leg), af.getChild(leg), "foot_left", "foot_right");
        }
        if (af.hasChild("pelvis")) {
            ModelPart bp = bf.getChild("pelvis"), ap = af.getChild("pelvis");
            copy(bp, ap, "skull", "chest", "arm_left", "arm_right");
            for (String side : new String[] {"left", "right"}) {
                if (ap.hasChild("arm_" + side)) {
                    copy(bp.getChild("arm_" + side), ap.getChild("arm_" + side), "hand_" + side);
                }
            }
        }
        return armor;
    }

    private static void walk(ModelPart body, ModelPart armor, String... path) {
        for (String name : path) {
            copy(body, armor, name);
            body = body.getChild(name);
            armor = armor.getChild(name);
        }
    }

    public static void render(Player player, ModelPart body, PoseStack pose, MultiBufferSource buffers,
                              int light, int overlay) {
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.getItem() instanceof ArmorItem item) {
                draw(stack, item, pose(body, slot), pose, buffers, light, overlay);
            }
        }
    }

    /** Manga da armadura em primeira pessoa. */
    public static void renderArm(Player player, String name, ModelPart bodyArm, PoseStack pose,
                                 MultiBufferSource buffers, int light) {
        ItemStack stack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(stack.getItem() instanceof ArmorItem item)) return;
        ModelPart armor = model(EquipmentSlot.CHEST);
        armor.getAllParts().forEach(ModelPart::resetPose);
        ModelPart arm = armor.getChild("sonic").getChild("root").getChild("full").getChild("pelvis").getChild(name);
        arm.copyFrom(bodyArm);
        draw(stack, item, arm, pose, buffers, light, OverlayTexture.NO_OVERLAY);
    }

    private static void draw(ItemStack stack, ArmorItem item, ModelPart model, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay) {
        String material = item.getMaterial().getName();
        String name = switch (material) {
            case "leather", "iron", "diamond", "gold", "turtle", "netherite" -> material;
            case "chainmail" -> "chain";
            default -> "iron";
        };
        float r = 1F, g = 1F, b = 1F;
        if (stack.getItem() instanceof DyeableLeatherItem dye) {
            int color = dye.getColor(stack);
            r = (color >> 16 & 255) / 255F;
            g = (color >> 8 & 255) / 255F;
            b = (color & 255) / 255F;
        }
        ResourceLocation texture = new ResourceLocation(SonicMod.ID, "textures/armor/sd_" + name + ".png");
        VertexConsumer buffer = ItemRenderer.getArmorFoilBuffer(buffers,
                RenderType.armorCutoutNoCull(texture), false, stack.hasFoil());
        model.render(pose, buffer, light, overlay, r, g, b, 1F);
    }
}
