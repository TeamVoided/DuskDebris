// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


public class LargeEnemyJellyfish<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "largeenemyjellyfish"), "main");
	private final ModelPart jellyfish;
	private final ModelPart membrane;
	private final ModelPart membrane_extra;
	private final ModelPart tendrils_east;
	private final ModelPart tendrils_north;
	private final ModelPart tendrils_west;
	private final ModelPart tendrils_south;

	public LargeEnemyJellyfish(ModelPart root) {
		this.jellyfish = root.getChild("jellyfish");
		this.membrane = this.jellyfish.getChild("membrane");
		this.membrane_extra = this.membrane.getChild("membrane_extra");
		this.tendrils_east = this.jellyfish.getChild("tendrils_east");
		this.tendrils_north = this.jellyfish.getChild("tendrils_north");
		this.tendrils_west = this.jellyfish.getChild("tendrils_west");
		this.tendrils_south = this.jellyfish.getChild("tendrils_south");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition jellyfish = partdefinition.addOrReplaceChild("jellyfish", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition membrane = jellyfish.addOrReplaceChild("membrane", CubeListBuilder.create().texOffs(0, 0).addBox(-16.0F, -32.0F, -16.0F, 32.0F, 32.0F, 32.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition membrane_extra = membrane.addOrReplaceChild("membrane_extra", CubeListBuilder.create().texOffs(16, 64).addBox(-27.0F, 0.0F, 3.0F, 24.0F, 4.0F, 24.0F, new CubeDeformation(0.0F)), PartPose.offset(15.0F, 0.0F, -15.0F));

		PartDefinition tendrils_east = jellyfish.addOrReplaceChild("tendrils_east", CubeListBuilder.create().texOffs(40, 68).addBox(0.0F, 0.0F, -12.0F, 0.0F, 8.0F, 24.0F, new CubeDeformation(0.0F)), PartPose.offset(-8.0F, 0.0F, 0.0F));

		PartDefinition tendrils_north = jellyfish.addOrReplaceChild("tendrils_north", CubeListBuilder.create().texOffs(40, 92).addBox(-12.0F, 0.0F, 0.0F, 24.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -8.0F));

		PartDefinition tendrils_west = jellyfish.addOrReplaceChild("tendrils_west", CubeListBuilder.create().texOffs(40, 68).addBox(0.0F, 0.0F, -12.0F, 0.0F, 8.0F, 24.0F, new CubeDeformation(0.0F)), PartPose.offset(8.0F, 0.0F, 0.0F));

		PartDefinition tendrils_south = jellyfish.addOrReplaceChild("tendrils_south", CubeListBuilder.create().texOffs(40, 92).addBox(-12.0F, 0.0F, 0.0F, 24.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 8.0F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		jellyfish.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}