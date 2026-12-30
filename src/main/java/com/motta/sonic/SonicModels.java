package com.motta.sonic;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;

/** Gerado a partir dos modelos .geo.json do addon. */
public final class SonicModels {
    public static LayerDefinition sonic() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        PartDefinition b0 = top.addOrReplaceChild("sonic", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition b1 = b0.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition b2 = b1.addOrReplaceChild("full", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -18F, 0F, 0F, 0F, 0F));
        PartDefinition b3 = b2.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b4 = b3.addOrReplaceChild("skull", CubeListBuilder.create().texOffs(0, 0).mirror(false).addBox(-4F, -8F, -4F, 8F, 8F, 8F).texOffs(0, 56).mirror(false).addBox(-4F, -8F, -4.02F, 8F, 8F, 0F).texOffs(34, 50).mirror(false).addBox(4F, 0F, 1F, 0F, 1F, 3F).texOffs(34, 50).mirror(true).addBox(-4F, 0F, 1F, 0F, 1F, 3F).texOffs(12, 51).mirror(false).addBox(-0.5F, -2F, -6F, 1F, 1F, 2F), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F));
        b4.addOrReplaceChild("skull_r0", CubeListBuilder.create().texOffs(32, 17).mirror(false).addBox(0F, 1F, 0F, 0F, 7F, 6F), PartPose.offsetAndRotation(4F, -4F, 4F, 0F, 0.261799F, 0F));
        b4.addOrReplaceChild("skull_r1", CubeListBuilder.create().texOffs(32, 17).mirror(true).addBox(0F, 1F, 0F, 0F, 7F, 6F), PartPose.offsetAndRotation(-4F, -4F, 4F, 0F, -0.261799F, 0F));
        PartDefinition b5 = b4.addOrReplaceChild("eye_left", CubeListBuilder.create().texOffs(2, 2).mirror(false).addBox(-0.5F, -1F, -0.01F, 1F, 3F, 0F), PartPose.offsetAndRotation(1.5F, -4F, -4F, 0F, 0F, 0F));
        PartDefinition b6 = b4.addOrReplaceChild("eye_right", CubeListBuilder.create().texOffs(2, 2).mirror(false).addBox(-0.5F, -2F, -0.01F, 1F, 3F, 0F), PartPose.offsetAndRotation(-1.5F, -3F, -4F, 0F, 0F, 0F));
        PartDefinition b7 = b4.addOrReplaceChild("blink", CubeListBuilder.create().texOffs(44, 56).mirror(false).addBox(-4F, 0F, 0F, 8F, 6F, 2F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(0F, -8F, -4F, 0F, 0F, 0F));
        PartDefinition b8 = b4.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(42, 30).mirror(false).addBox(-4F, -8F, 4F, 8F, 0F, 3F).texOffs(18, 51).mirror(false).addBox(-4F, -10F, -2F, 2F, 2F, 1F).texOffs(18, 51).mirror(false).addBox(2F, -10F, -2F, 2F, 2F, 1F).texOffs(0, 44).mirror(false).addBox(0F, -6F, 4F, 0F, 5F, 6F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        b8.addOrReplaceChild("hat_r0", CubeListBuilder.create().texOffs(32, 12).mirror(true).addBox(0F, -4F, 0F, 0F, 5F, 6F), PartPose.offsetAndRotation(-4F, -4F, 4F, 0F, -0.261799F, 0F));
        b8.addOrReplaceChild("hat_r1", CubeListBuilder.create().texOffs(32, 12).mirror(false).addBox(0F, -4F, 0F, 0F, 5F, 6F), PartPose.offsetAndRotation(4F, -4F, 4F, 0F, 0.261799F, 0F));
        PartDefinition b9 = b3.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(24, 32).mirror(false).addBox(-2.5F, 0F, -2F, 5F, 5F, 4F), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F));
        b9.addOrReplaceChild("chest_r0", CubeListBuilder.create().texOffs(44, 27).mirror(false).addBox(-0.5F, 0F, 0F, 1F, 0F, 3F), PartPose.offsetAndRotation(0F, 5F, 2F, -0.698132F, 0F, 0F));
        PartDefinition b10 = b9.addOrReplaceChild("back", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        b10.addOrReplaceChild("back_r0", CubeListBuilder.create().texOffs(24, 50).mirror(false).addBox(0F, -2F, 0F, 0F, 5F, 3F), PartPose.offsetAndRotation(2.5F, 2F, 2F, 0F, 0.218166F, 0F));
        b10.addOrReplaceChild("back_r1", CubeListBuilder.create().texOffs(24, 50).mirror(false).addBox(0F, -2F, 0F, 0F, 5F, 3F), PartPose.offsetAndRotation(-2.5F, 2F, 2F, 0F, -0.218166F, 0F));
        PartDefinition b11 = b3.addOrReplaceChild("arm_left", CubeListBuilder.create().texOffs(30, 50).mirror(false).addBox(-0.5F, -1F, -0.5F, 1F, 5F, 1F), PartPose.offsetAndRotation(3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b12 = b11.addOrReplaceChild("hand_left", CubeListBuilder.create().texOffs(42, 43).mirror(false).addBox(-1.5F, 0F, -2F, 3F, 6F, 4F, new CubeDeformation(0.25F)).texOffs(42, 33).mirror(false).addBox(-1.5F, 0F, -2F, 3F, 6F, 4F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b13 = b12.addOrReplaceChild("leftArm", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b14 = b13.addOrReplaceChild("leftItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 7F, 0F, 0F, 0F, 0F));
        PartDefinition b15 = b3.addOrReplaceChild("arm_right", CubeListBuilder.create().texOffs(30, 50).mirror(true).addBox(-0.5F, -1F, -0.5F, 1F, 5F, 1F), PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b16 = b15.addOrReplaceChild("hand_right", CubeListBuilder.create().texOffs(42, 43).mirror(true).addBox(-1.5F, 0F, -2F, 3F, 6F, 4F, new CubeDeformation(0.25F)).texOffs(42, 33).mirror(true).addBox(-1.5F, 0F, -2F, 3F, 6F, 4F), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b17 = b16.addOrReplaceChild("rightArm", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition b18 = b17.addOrReplaceChild("rightItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        PartDefinition b19 = b2.addOrReplaceChild("leg_left", CubeListBuilder.create().texOffs(44, 19).mirror(true).addBox(-1F, 0F, -1F, 2F, 6F, 2F).texOffs(12, 44).mirror(true).addBox(-1.5F, 6F, -1.5F, 3F, 4F, 3F).texOffs(44, 12).mirror(true).addBox(-1.5F, 6F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(1F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b20 = b19.addOrReplaceChild("foot_left", CubeListBuilder.create().texOffs(32, 0).mirror(true).addBox(-2F, 0F, -6F, 4F, 4F, 8F, new CubeDeformation(0.25F)).texOffs(0, 32).mirror(true).addBox(-2F, 0F, -6F, 4F, 4F, 8F), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
        PartDefinition b21 = b2.addOrReplaceChild("leg_right", CubeListBuilder.create().texOffs(44, 19).mirror(false).addBox(-1F, 0F, -1F, 2F, 6F, 2F).texOffs(12, 44).mirror(false).addBox(-1.5F, 6F, -1.5F, 3F, 4F, 3F).texOffs(44, 12).mirror(false).addBox(-1.5F, 6F, -1.5F, 3F, 4F, 3F, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(-1F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b22 = b21.addOrReplaceChild("foot_right", CubeListBuilder.create().texOffs(32, 0).mirror(false).addBox(-2F, 0F, -6F, 4F, 4F, 8F, new CubeDeformation(0.25F)).texOffs(0, 32).mirror(false).addBox(-2F, 0F, -6F, 4F, 4F, 8F), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition ball() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        PartDefinition b0 = top.addOrReplaceChild("sonic", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition b1 = b0.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition b2 = b1.addOrReplaceChild("ball", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -15F, 0F, 0F, 0F, 0F));
        PartDefinition b3 = b2.addOrReplaceChild("spinball", CubeListBuilder.create().texOffs(0, 0).mirror(false).addBox(-5F, -5F, -5F, 10F, 10F, 10F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition b4 = b3.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(0, 10).mirror(false).addBox(0F, -24F, -24F, 0F, 24F, 24F), PartPose.offsetAndRotation(0F, -1F, 4F, 0.785398F, 0F, 0F));
        PartDefinition b5 = b1.addOrReplaceChild("tails2", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -13F, 3F, 0F, 0F, 0F));
        PartDefinition b6 = b5.addOrReplaceChild("tail_left2", CubeListBuilder.create().texOffs(0, 20).mirror(false).addBox(-2F, 0F, -2.5F, 4F, 9F, 5F).texOffs(18, 20).mirror(false).addBox(-2F, 9F, -2.5F, 4F, 1F, 5F), PartPose.offsetAndRotation(1F, 0F, 2.5F, 0F, 0F, 0F));
        PartDefinition b7 = b5.addOrReplaceChild("tail_right2", CubeListBuilder.create().texOffs(0, 20).mirror(true).addBox(-2F, 0F, -2.5F, 4F, 9F, 5F).texOffs(18, 20).mirror(true).addBox(-2F, 9F, -2.5F, 4F, 1F, 5F), PartPose.offsetAndRotation(-1F, 0F, 2.5F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition helmet() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        PartDefinition b0 = top.addOrReplaceChild("sonic", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition b1 = b0.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition b2 = b1.addOrReplaceChild("full", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -18F, 0F, 0F, 0F, 0F));
        PartDefinition b3 = b2.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b4 = b3.addOrReplaceChild("skull", CubeListBuilder.create().texOffs(0, 0).mirror(false).addBox(-4F, -8F, -4F, 8F, 8F, 8F, new CubeDeformation(1F)), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F));
        PartDefinition b5 = b4.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 16).mirror(false).addBox(-4F, -26F, -4F, 8F, 8F, 8F, new CubeDeformation(1.5F)), PartPose.offsetAndRotation(0F, 18F, 0F, 0F, 0F, 0F));
        PartDefinition b6 = b3.addOrReplaceChild("arm_right", CubeListBuilder.create(), PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b7 = b6.addOrReplaceChild("hand_right", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b8 = b7.addOrReplaceChild("rightItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        PartDefinition b9 = b3.addOrReplaceChild("arm_left", CubeListBuilder.create(), PartPose.offsetAndRotation(3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b10 = b9.addOrReplaceChild("hand_left", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b11 = b10.addOrReplaceChild("leftItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition chestplate() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        PartDefinition b0 = top.addOrReplaceChild("sonic", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition b1 = b0.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition b2 = b1.addOrReplaceChild("full", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -18F, 0F, 0F, 0F, 0F));
        PartDefinition b3 = b2.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b4 = b3.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(32, 0).mirror(false).addBox(-2.5F, 0F, -2F, 5F, 5F, 4F, new CubeDeformation(1.01F)), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F));
        PartDefinition b5 = b3.addOrReplaceChild("arm_right", CubeListBuilder.create().texOffs(32, 25).mirror(false).addBox(-1.5F, -1F, -0.5F, 1F, 5F, 1F, new CubeDeformation(1F)), PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b6 = b3.addOrReplaceChild("arm_left", CubeListBuilder.create().texOffs(32, 25).mirror(true).addBox(0.5F, -1F, -0.5F, 1F, 5F, 1F, new CubeDeformation(1F)), PartPose.offsetAndRotation(3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b7 = b5.addOrReplaceChild("hand_right", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b8 = b7.addOrReplaceChild("rightItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        PartDefinition b9 = b6.addOrReplaceChild("hand_left", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b10 = b9.addOrReplaceChild("leftItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition leggings() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        PartDefinition b0 = top.addOrReplaceChild("sonic", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition b1 = b0.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition b2 = b1.addOrReplaceChild("full", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -18F, 0F, 0F, 0F, 0F));
        PartDefinition b3 = b2.addOrReplaceChild("leg_right", CubeListBuilder.create().texOffs(24, 32).mirror(false).addBox(-1F, 0F, -1F, 2F, 6F, 2F, new CubeDeformation(0.49F)), PartPose.offsetAndRotation(-1F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b4 = b2.addOrReplaceChild("leg_left", CubeListBuilder.create().texOffs(24, 32).mirror(true).addBox(-1F, 0F, -1F, 2F, 6F, 2F, new CubeDeformation(0.49F)), PartPose.offsetAndRotation(1F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b5 = b2.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b6 = b5.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(32, 9).mirror(false).addBox(-2.5F, 0F, -2F, 5F, 5F, 4F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(0F, -5F, 0F, 0F, 0F, 0F));
        PartDefinition b7 = b5.addOrReplaceChild("arm_right", CubeListBuilder.create(), PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b8 = b7.addOrReplaceChild("hand_right", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b9 = b8.addOrReplaceChild("rightItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        PartDefinition b10 = b5.addOrReplaceChild("arm_left", CubeListBuilder.create(), PartPose.offsetAndRotation(3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b11 = b10.addOrReplaceChild("hand_left", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b12 = b11.addOrReplaceChild("leftItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition boots() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        PartDefinition b0 = top.addOrReplaceChild("sonic", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition b1 = b0.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition b2 = b1.addOrReplaceChild("full", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, -18F, 0F, 0F, 0F, 0F));
        PartDefinition b3 = b2.addOrReplaceChild("leg_left", CubeListBuilder.create().texOffs(32, 18).mirror(false).addBox(-1.5F, 6F, -1.5F, 3F, 4F, 3F, new CubeDeformation(1F)), PartPose.offsetAndRotation(1F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b4 = b3.addOrReplaceChild("foot_left", CubeListBuilder.create().texOffs(0, 32).mirror(true).addBox(-2F, 0F, -6F, 4F, 4F, 8F, new CubeDeformation(1F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
        PartDefinition b5 = b2.addOrReplaceChild("leg_right", CubeListBuilder.create().texOffs(32, 18).mirror(true).addBox(-1.5F, 6F, -1.5F, 3F, 4F, 3F, new CubeDeformation(1F)), PartPose.offsetAndRotation(-1F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b6 = b5.addOrReplaceChild("foot_right", CubeListBuilder.create().texOffs(0, 32).mirror(false).addBox(-2F, 0F, -6F, 4F, 4F, 8F, new CubeDeformation(1F)), PartPose.offsetAndRotation(0F, 9F, 0F, 0F, 0F, 0F));
        PartDefinition b7 = b2.addOrReplaceChild("pelvis", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 5F, 0F, 0F, 0F, 0F));
        PartDefinition b8 = b7.addOrReplaceChild("arm_right", CubeListBuilder.create(), PartPose.offsetAndRotation(-3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b9 = b8.addOrReplaceChild("hand_right", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b10 = b9.addOrReplaceChild("rightItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        PartDefinition b11 = b7.addOrReplaceChild("arm_left", CubeListBuilder.create(), PartPose.offsetAndRotation(3F, -4F, 0F, 0F, 0F, 0F));
        PartDefinition b12 = b11.addOrReplaceChild("hand_left", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 4F, 0F, 0F, 0F, 0F));
        PartDefinition b13 = b12.addOrReplaceChild("leftItem", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 3F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition ring() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        PartDefinition b0 = top.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offsetAndRotation(0F, 24F, 0F, 0F, 0F, 0F));
        PartDefinition b1 = b0.addOrReplaceChild("ring", CubeListBuilder.create().texOffs(0, 0).mirror(false).addBox(-4F, 2F, -1F, 8F, 2F, 2F).texOffs(0, 4).mirror(false).addBox(-4F, -4F, -1F, 8F, 2F, 2F).texOffs(0, 8).mirror(false).addBox(-4F, -2F, -1F, 2F, 4F, 2F).texOffs(8, 8).mirror(false).addBox(2F, -2F, -1F, 2F, 4F, 2F), PartPose.offsetAndRotation(0F, -10F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 32, 32);
    }
}
