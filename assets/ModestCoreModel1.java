// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


public class volatile_jelly_core<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "volatile_jelly_core"), "main");
	private final ModelPart jellyfish;
	private final ModelPart core;
	private final ModelPart tendrils_north;
	private final ModelPart tendrils_south;
	private final ModelPart tendrils_west;
	private final ModelPart tendrils_east;

	public volatile_jelly_core(ModelPart root) {
		this.jellyfish = root.getChild("jellyfish");
		this.core = this.jellyfish.getChild("core");
		this.tendrils_north = this.jellyfish.getChild("tendrils_north");
		this.tendrils_south = this.jellyfish.getChild("tendrils_south");
		this.tendrils_west = this.jellyfish.getChild("tendrils_west");
		this.tendrils_east = this.jellyfish.getChild("tendrils_east");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition jellyfish = partdefinition.addOrReplaceChild("jellyfish", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 0.0F));

		PartDefinition core = jellyfish.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition tendrils_north = jellyfish.addOrReplaceChild("tendrils_north", CubeListBuilder.create().texOffs(0, 16).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -2.0F));

		PartDefinition tendrils_south = jellyfish.addOrReplaceChild("tendrils_south", CubeListBuilder.create().texOffs(17, 16).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 2.0F));

		PartDefinition tendrils_west = jellyfish.addOrReplaceChild("tendrils_west", CubeListBuilder.create().texOffs(0, 10).addBox(0.0F, 0.0F, -3.0F, 0.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 0.0F, 0.0F));

		PartDefinition tendrils_east = jellyfish.addOrReplaceChild("tendrils_east", CubeListBuilder.create().texOffs(17, 10).addBox(0.0F, 0.0F, -3.0F, 0.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		jellyfish.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}