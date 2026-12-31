// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


public class volatile_jelly<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "volatile_jelly"), "main");
	private final ModelPart root;
	private final ModelPart membrane;
	private final ModelPart membrane_extra;
	private final ModelPart tendrils_north;
	private final ModelPart tendrils_north_lower;
	private final ModelPart tendrils_south;
	private final ModelPart tendrils_south_lower;
	private final ModelPart tendrils_west;
	private final ModelPart tendrils_west_lower;
	private final ModelPart tendrils_east;
	private final ModelPart tendrils_east_lower;

	public volatile_jelly(ModelPart root) {
		this.root = root.getChild("root");
		this.membrane = this.root.getChild("membrane");
		this.membrane_extra = this.membrane.getChild("membrane_extra");
		this.tendrils_north = this.root.getChild("tendrils_north");
		this.tendrils_north_lower = this.tendrils_north.getChild("tendrils_north_lower");
		this.tendrils_south = this.root.getChild("tendrils_south");
		this.tendrils_south_lower = this.tendrils_south.getChild("tendrils_south_lower");
		this.tendrils_west = this.root.getChild("tendrils_west");
		this.tendrils_west_lower = this.tendrils_west.getChild("tendrils_west_lower");
		this.tendrils_east = this.root.getChild("tendrils_east");
		this.tendrils_east_lower = this.tendrils_east.getChild("tendrils_east_lower");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition membrane = root.addOrReplaceChild("membrane", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition membrane_extra = membrane.addOrReplaceChild("membrane_extra", CubeListBuilder.create().texOffs(1, 32).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 4.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition tendrils_north = root.addOrReplaceChild("tendrils_north", CubeListBuilder.create().texOffs(2, 50).addBox(-6.0F, 0.0F, 0.0F, 12.0F, 16.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -4.0F));

		PartDefinition tendrils_north_lower = tendrils_north.addOrReplaceChild("tendrils_north_lower", CubeListBuilder.create().texOffs(2, 66).addBox(-6.0F, 0.0F, 0.0F, 12.0F, 16.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, 0.0F));

		PartDefinition tendrils_south = root.addOrReplaceChild("tendrils_south", CubeListBuilder.create().texOffs(34, 50).addBox(-6.0F, 0.0F, 0.0F, 12.0F, 16.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 4.0F));

		PartDefinition tendrils_south_lower = tendrils_south.addOrReplaceChild("tendrils_south_lower", CubeListBuilder.create().texOffs(34, 66).addBox(-6.0F, 0.0F, 0.0F, 12.0F, 16.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, 0.0F));

		PartDefinition tendrils_west = root.addOrReplaceChild("tendrils_west", CubeListBuilder.create().texOffs(2, 38).addBox(0.0F, 0.0F, -6.0F, 0.0F, 16.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, 0.0F, 0.0F));

		PartDefinition tendrils_west_lower = tendrils_west.addOrReplaceChild("tendrils_west_lower", CubeListBuilder.create().texOffs(2, 54).addBox(0.0F, 0.0F, -6.0F, 0.0F, 16.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, 0.0F));

		PartDefinition tendrils_east = root.addOrReplaceChild("tendrils_east", CubeListBuilder.create().texOffs(34, 38).addBox(0.0F, 0.0F, -6.0F, 0.0F, 16.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 0.0F, 0.0F));

		PartDefinition tendrils_east_lower = tendrils_east.addOrReplaceChild("tendrils_east_lower", CubeListBuilder.create().texOffs(34, 54).addBox(0.0F, 0.0F, -6.0F, 0.0F, 16.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 16.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 128);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}