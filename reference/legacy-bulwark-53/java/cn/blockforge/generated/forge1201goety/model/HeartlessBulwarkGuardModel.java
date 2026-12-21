package cn.blockforge.generated.goetysupreme.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** 无心盾卫（heartless bulwark guard）模型，由用户提供的 Blockbench 导出转写。 */
public class HeartlessBulwarkGuardModel<T extends Entity> extends HierarchicalModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath("goety_supreme", "heartless_bulwark_guard"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart rightArm;
	private final ModelPart handRight;
	private final ModelPart shield;
	private final ModelPart shieldLeaf3;
	private final ModelPart shieldLeaf1;
	private final ModelPart shieldLeaf2;
	private final ModelPart shieldLeaf4;
	private final ModelPart shoulderPadRight;
	private final ModelPart leftArm;
	private final ModelPart handLeft;
	private final ModelPart spear;
	private final ModelPart spearTail;
	private final ModelPart shoulderPadLeft;
	private final ModelPart cape;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	public HeartlessBulwarkGuardModel(ModelPart root) {
		this.root = root.getChild("root");
		this.body = this.root.getChild("body");
		this.head = this.body.getChild("head");
		this.rightArm = this.body.getChild("rightArm");
		this.handRight = this.rightArm.getChild("handRight");
		this.shield = this.handRight.getChild("shield");
		this.shieldLeaf3 = this.shield.getChild("shieldLeaf3");
		this.shieldLeaf1 = this.shield.getChild("shieldLeaf1");
		this.shieldLeaf2 = this.shield.getChild("shieldLeaf2");
		this.shieldLeaf4 = this.shield.getChild("shieldLeaf4");
		this.shoulderPadRight = this.rightArm.getChild("shoulderPadRight");
		this.leftArm = this.body.getChild("leftArm");
		this.handLeft = this.leftArm.getChild("handLeft");
		this.spear = this.handLeft.getChild("spear");
		this.spearTail = this.spear.getChild("cube_r11");
		this.shoulderPadLeft = this.leftArm.getChild("shoulderPadLeft");
		this.cape = this.body.getChild("cape");
		this.leftLeg = this.root.getChild("leftLeg");
		this.rightLeg = this.root.getChild("rightLeg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(42, 8).addBox(-4.0F, -11.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(24, 37).addBox(-4.0F, -10.0F, -2.0F, 8.0F, 7.0F, 4.0F, new CubeDeformation(0.01F))
		.texOffs(52, 53).addBox(-4.0F, -1.0F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.01F))
		.texOffs(68, 0).addBox(-4.0F, -3.0F, 1.0F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -13.0F, 0.0F));

		PartDefinition cube_r1 = body.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(76, 52).addBox(-2.6F, -4.0F, -0.4F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-1.0F, -6.0F, -2.0F, 0.0F, 0.0F, 0.7854F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 21).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offset(0.0F, -10.0F, 0.0F));

		PartDefinition rightArm = body.addOrReplaceChild("rightArm", CubeListBuilder.create(), PartPose.offsetAndRotation(4.0F, -9.0F, 1.0F, -1.2208F, -0.0843F, -0.0226F));

		PartDefinition handRight = rightArm.addOrReplaceChild("handRight", CubeListBuilder.create().texOffs(66, 72).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.01F))
		.texOffs(58, 74).addBox(-1.0F, 5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(12, 76).addBox(-1.5F, 4.0F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.01F))
		.texOffs(68, 3).addBox(-1.5F, 10.0F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offset(1.0F, 0.0F, 0.0F));

		PartDefinition shield = handRight.addOrReplaceChild("shield", CubeListBuilder.create().texOffs(42, 16).addBox(-4.1491F, -1.2586F, -1.6986F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.01F))
		.texOffs(28, 76).addBox(-1.7169F, 8.7414F, -3.6986F, 0.0F, 9.0F, 1.0F, new CubeDeformation(0.01F))
		.texOffs(74, 41).addBox(-3.4169F, 8.0414F, -2.6986F, 3.0F, 10.0F, 1.0F, new CubeDeformation(0.01F, 0.01F, 0.05F))
		.texOffs(0, 21).addBox(-7.1491F, -10.2586F, -2.6986F, 11.0F, 25.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(1.1007F, 11.1511F, -0.4973F, 1.1814F, -0.0619F, 0.0173F));

		PartDefinition cube_r2 = shield.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(78, 16).addBox(-3.0F, -4.0F, 0.9F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-2.3491F, 3.7414F, -3.6986F, 0.0F, 0.0F, 0.7854F));

		PartDefinition shieldLeaf3 = shield.addOrReplaceChild("shieldLeaf3", CubeListBuilder.create().texOffs(0, 47).mirror().addBox(4.2644F, -26.7F, -1.0F, 7.0F, 15.0F, 1.0F, new CubeDeformation(0.01F, 0.01F, 0.02F)).mirror(false)
		.texOffs(48, 60).addBox(7.5F, -25.0F, -2.0F, 0.0F, 13.0F, 1.0F, new CubeDeformation(0.01F, 0.0F, 0.01F))
		.texOffs(16, 48).addBox(4.0F, -26.5F, -1.0F, 7.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.1491F, 14.7414F, -1.6986F));

		PartDefinition shieldLeaf1 = shield.addOrReplaceChild("shieldLeaf1", CubeListBuilder.create(), PartPose.offset(-14.1491F, 16.7414F, -1.6986F));

		PartDefinition cube_r3 = shieldLeaf1.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(56, 16).addBox(-5.0F, -14.0F, -1.0F, 6.0F, 14.0F, 1.0F, new CubeDeformation(0.01F, 0.01F, 0.03F)), PartPose.offsetAndRotation(10.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

		PartDefinition cube_r4 = shieldLeaf1.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(52, 59).addBox(-5.0F, -15.5F, -1.0F, 6.0F, 14.0F, 1.0F, new CubeDeformation(0.01F, 0.01F, 0.04F)), PartPose.offsetAndRotation(11.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

		PartDefinition cube_r5 = shieldLeaf1.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(50, 60).addBox(-17.5F, -11.0F, -1.0F, 0.0F, 11.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(26.0F, -1.0F, -1.0F, 0.0F, 0.0F, -0.0873F));

		PartDefinition shieldLeaf2 = shield.addOrReplaceChild("shieldLeaf2", CubeListBuilder.create().texOffs(0, 47).addBox(3.8F, -26.7F, -1.0F, 7.0F, 15.0F, 1.0F, new CubeDeformation(0.01F, 0.01F, 0.02F))
		.texOffs(48, 60).addBox(7.5F, -25.0F, -2.0F, 0.0F, 13.0F, 1.0F, new CubeDeformation(0.01F, 0.0F, 0.01F))
		.texOffs(16, 48).addBox(4.0F, -26.5F, -1.0F, 7.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-14.1491F, 14.7414F, -1.6986F));

		PartDefinition shieldLeaf4 = shield.addOrReplaceChild("shieldLeaf4", CubeListBuilder.create(), PartPose.offset(-4.1491F, 16.7414F, -1.6986F));

		PartDefinition cube_r6 = shieldLeaf4.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(56, 16).mirror().addBox(-5.0F, -14.0F, -1.0F, 6.0F, 14.0F, 1.0F, new CubeDeformation(0.01F, 0.01F, 0.03F)).mirror(false), PartPose.offsetAndRotation(9.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

		PartDefinition cube_r7 = shieldLeaf4.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(52, 59).addBox(-5.0F, -15.5F, -1.0F, 6.0F, 14.0F, 1.0F, new CubeDeformation(0.01F, 0.01F, 0.04F)), PartPose.offsetAndRotation(8.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

		PartDefinition cube_r8 = shieldLeaf4.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(50, 60).addBox(-17.5F, -11.0F, -1.0F, 0.0F, 11.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(25.0F, -1.0F, -1.0F, 0.0F, 0.0F, 0.0873F));

		PartDefinition shoulderPadRight = rightArm.addOrReplaceChild("shoulderPadRight", CubeListBuilder.create().texOffs(48, 37).addBox(-1.0F, 0.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.01F))
		.texOffs(16, 64).addBox(-1.0F, -6.0F, -3.0F, 1.0F, 6.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(32, 48).addBox(0.0F, -5.5F, -3.0F, 4.0F, 6.0F, 6.0F, new CubeDeformation(0.02F)), PartPose.offset(2.0F, 3.0F, 0.0F));

		PartDefinition cube_r9 = shoulderPadRight.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(14, 80).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F))
		.texOffs(80, 3).addBox(-1.0F, -2.0F, -8.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 1.0F, 4.0F, 0.0F, 0.0F, 0.5236F));

		PartDefinition cube_r10 = shoulderPadRight.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(78, 24).addBox(-0.7F, -6.0F, -0.5F, 2.0F, 6.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 6.0F, -3.0F, 0.0F, 0.0F, 0.0436F));

		PartDefinition leftArm = body.addOrReplaceChild("leftArm", CubeListBuilder.create(), PartPose.offsetAndRotation(-4.0F, -8.6F, 1.3F, 0.0F, 0.0F, 0.1309F));

		PartDefinition handLeft = leftArm.addOrReplaceChild("handLeft", CubeListBuilder.create().texOffs(58, 74).addBox(-1.0F, 2.6569F, -1.2426F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(12, 76).addBox(-1.5F, 1.6569F, -1.7426F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.01F))
		.texOffs(68, 3).addBox(-1.5F, 7.6569F, -1.7426F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.01F))
		.texOffs(30, 71).addBox(-1.0F, -1.3431F, -1.2426F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-1.0522F, 1.2897F, 0.3863F, 0.1339F, 0.05F, -0.0099F));

		PartDefinition spear = handLeft.addOrReplaceChild("spear", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0236F, -0.658F, -14.8036F, 1.0F, 1.0F, 20.0F, new CubeDeformation(0.01F))
		.texOffs(46, 74).addBox(-1.5236F, -1.158F, 4.1963F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.01F))
		.texOffs(66, 59).addBox(-1.5236F, -1.158F, -19.8036F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.01F))
		.texOffs(24, 76).addBox(-1.0236F, -4.1579F, -16.8036F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.01F))
		.texOffs(76, 78).addBox(-1.0236F, -3.158F, -12.8036F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.01F))
		.texOffs(20, 80).addBox(-1.0236F, -2.158F, -19.6036F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.01F))
		.texOffs(32, 60).addBox(-0.5236F, -4.6579F, -26.8036F, 0.0F, 3.0F, 8.0F, new CubeDeformation(0.01F))
		.texOffs(0, 63).addBox(-0.5236F, 1.342F, -26.8036F, 0.0F, 3.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.9131F, 8.9127F, -0.3694F, -0.1282F, -0.023F, -0.0663F));

		PartDefinition cube_r11 = spear.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(52, 44).addBox(-3.0F, -1.9575F, -2.4575F, 6.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.5131F, -0.1415F, 8.6406F, -0.7854F, 0.0F, 0.0F));

		PartDefinition shoulderPadLeft = leftArm.addOrReplaceChild("shoulderPadLeft", CubeListBuilder.create().texOffs(48, 37).mirror().addBox(-1.0F, 1.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(16, 64).mirror().addBox(-1.0F, -5.0F, -3.0F, 1.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(32, 48).mirror().addBox(0.0F, -4.5F, -3.0F, 4.0F, 6.0F, 6.0F, new CubeDeformation(0.02F)).mirror(false), PartPose.offsetAndRotation(-2.0522F, 1.6034F, 0.7F, 0.0F, 3.1416F, 0.0F));

		PartDefinition cube_r12 = shoulderPadLeft.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(14, 80).mirror().addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)).mirror(false)
		.texOffs(80, 3).mirror().addBox(-1.0F, -2.0F, -8.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 2.0F, 4.0F, 0.0F, 0.0F, 0.5236F));

		PartDefinition cube_r13 = shoulderPadLeft.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(78, 24).mirror().addBox(-0.7F, -6.0F, -0.5F, 2.0F, 6.0F, 0.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(0.0F, 7.0F, 4.0F, 0.0F, 0.0F, 0.0436F));

		PartDefinition cape = body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(30, 64).addBox(0.0F, -4.0F, 1.0F, 0.0F, 4.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, -7.0F, 1.0F, 0.0436F, 0.0F, 0.0F));

		PartDefinition cube_r14 = cape.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(72, 37).addBox(-0.5F, -0.9538F, 0.64F, 1.0F, 5.0F, 0.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(0.0F, 17.0F, 2.0F, 0.48F, 0.0F, 0.0F));

		PartDefinition cube_r15 = cape.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(74, 78).addBox(4.0F, -9.2F, -0.7F, 0.0F, 9.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-4.0F, 16.0F, 3.0F, 0.1047F, 0.0F, 0.0F));

		PartDefinition cube_r16 = cape.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(12, 80).addBox(4.0F, -7.2F, -0.7F, 0.0F, 7.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(-4.0F, 7.0F, 2.0F, 0.1047F, 0.0F, 0.0F));

		PartDefinition cube_r17 = cape.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(74, 30).addBox(-3.5F, -10.2F, -1.1F, 3.0F, 10.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(2.0F, 17.0F, 3.0F, 0.0873F, 0.0F, 0.0F));

		PartDefinition cube_r18 = cape.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(66, 8).addBox(-7.5F, -7.2F, -1.0F, 7.0F, 7.0F, 1.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(4.0F, 7.0F, 2.0F, 0.0873F, 0.0F, 0.0F));

		PartDefinition leftLeg = root.addOrReplaceChild("leftLeg", CubeListBuilder.create().texOffs(70, 16).addBox(-0.9128F, -0.0038F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.01F))
		.texOffs(0, 74).mirror().addBox(-1.4128F, 6.1962F, -1.6F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(-2.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0873F));

		PartDefinition cube_r19 = leftLeg.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(74, 72).mirror().addBox(-3.5F, -4.0F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.01F)).mirror(false), PartPose.offsetAndRotation(2.0872F, 7.9962F, -2.0F, -0.1309F, 0.0F, 0.0F));

		PartDefinition rightLeg = root.addOrReplaceChild("rightLeg", CubeListBuilder.create().texOffs(38, 71).addBox(-1.0872F, -0.0038F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.01F))
		.texOffs(0, 74).addBox(-1.5872F, 6.1962F, -1.6F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(2.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.0873F));

		PartDefinition cube_r20 = rightLeg.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(74, 72).addBox(-3.5F, -4.0F, -1.0F, 3.0F, 4.0F, 2.0F, new CubeDeformation(0.01F)), PartPose.offsetAndRotation(1.9128F, 7.9962F, -2.0F, -0.1309F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	/** 头盔层用：暴露 head 部件。 */
	public ModelPart head() {
		return this.head;
	}

	public void translateHead(PoseStack poseStack) {
		this.root.translateAndRotate(poseStack);
		this.body.translateAndRotate(poseStack);
		this.head.translateAndRotate(poseStack);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root().getAllParts().forEach(ModelPart::resetPose);
		this.spearTail.xScale = 0.5F;
		this.spearTail.yScale = 0.5F;
		this.spearTail.zScale = 0.5F;
		if (entity instanceof cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard guard) {
            if (guard.getAction() == cn.blockforge.generated.goetysupreme.entity.AbstractBulwarkGuard.ACTION_NONE
                    && guard.isMoving()) {
				if (guard.hasShield()) {
					this.animateWalk(cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.WALK,
							limbSwing, limbSwingAmount, 2.0F, 2.5F);
				} else {
					this.animateWalk(cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.WALK_BROKEN,
							limbSwing, limbSwingAmount, 2.0F, 2.5F);
				}
			}
			this.animate(guard.idleAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.IDLE, ageInTicks);
			this.animate(guard.idleBrokenAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.IDLE_BROKEN, ageInTicks);
			this.animate(guard.idleCombatAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.IDLE_COMBAT, ageInTicks);
			this.animate(guard.idleCombatBrokenAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.IDLE_COMBAT_BROKEN, ageInTicks);
			this.animate(guard.attackAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.ATTACK, ageInTicks);
			this.animate(guard.attackBrokenAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.ATTACK_BROKEN, ageInTicks);
			this.animate(guard.shieldBreakAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.SHIELD_BREAK, ageInTicks);
			this.animate(guard.chargeAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.CHARGE, ageInTicks);
			this.animate(guard.chargeEndAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.CHARGE_END, ageInTicks);
			this.animate(guard.stayAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.STAY, ageInTicks);
			this.animate(guard.stayBrokenAnimation,
					cn.blockforge.generated.goetysupreme.animation.HeartlessBulwarkGuardAnimations.STAY_BROKEN, ageInTicks);
			// 动画切换过渡（3 刻线性混合），避免骨骼硬切
			this.applyTransition(guard, guard.currentAnimState(), ageInTicks);
		}
	}

	/** 上一帧最终姿势，切换动画时做过渡用。 */
	private final java.util.List<net.minecraft.client.model.geom.ModelPart> cachedParts =
			new java.util.ArrayList<>();
	private final java.util.Map<Entity, TransitionState> transitions = new java.util.WeakHashMap<>();
	private static final int TRANSITION_TICKS = 3;

	private static final class TransitionState {
		private float[][] previousPose;
		private float[][] transitionPose;
		private float startAge;
		private net.minecraft.world.entity.AnimationState animation;
	}

	private java.util.List<net.minecraft.client.model.geom.ModelPart> parts() {
		if (this.cachedParts.isEmpty()) {
			this.root().getAllParts().forEach(this.cachedParts::add);
		}
		return this.cachedParts;
	}

	private void capturePose(TransitionState state) {
		java.util.List<net.minecraft.client.model.geom.ModelPart> ps = this.parts();
		if (state.previousPose == null || state.previousPose.length != ps.size()) {
			state.previousPose = new float[ps.size()][6];
		}
		for (int i = 0; i < ps.size(); i++) {
			net.minecraft.client.model.geom.ModelPart p = ps.get(i);
			float[] pose = state.previousPose[i];
			pose[0] = p.xRot;
			pose[1] = p.yRot;
			pose[2] = p.zRot;
			pose[3] = p.x;
			pose[4] = p.y;
			pose[5] = p.z;
		}
	}

	private void applyTransition(Entity entity, net.minecraft.world.entity.AnimationState anim, float ageInTicks) {
		if (anim == null) {
			return;
		}
		TransitionState state = this.transitions.computeIfAbsent(entity, key -> new TransitionState());
		if (anim != state.animation) {
			state.animation = anim;
			state.startAge = ageInTicks;
			if (state.previousPose != null) {
				state.transitionPose = new float[state.previousPose.length][6];
				for (int i = 0; i < state.previousPose.length; i++) {
					System.arraycopy(state.previousPose[i], 0, state.transitionPose[i], 0, 6);
				}
			}
		}
		if (state.transitionPose != null) {
			float w = net.minecraft.util.Mth.clamp((ageInTicks - state.startAge) / TRANSITION_TICKS, 0.0F, 1.0F);
			java.util.List<net.minecraft.client.model.geom.ModelPart> ps = this.parts();
			for (int i = 0; i < ps.size() && i < state.transitionPose.length; i++) {
				net.minecraft.client.model.geom.ModelPart p = ps.get(i);
				float[] f = state.transitionPose[i];
				p.xRot = f[0] + (p.xRot - f[0]) * w;
				p.yRot = f[1] + (p.yRot - f[1]) * w;
				p.zRot = f[2] + (p.zRot - f[2]) * w;
				p.x = f[3] + (p.x - f[3]) * w;
				p.y = f[4] + (p.y - f[4]) * w;
				p.z = f[5] + (p.z - f[5]) * w;
			}
			if (w >= 1.0F) {
				state.transitionPose = null;
			}
		}
		this.capturePose(state);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}