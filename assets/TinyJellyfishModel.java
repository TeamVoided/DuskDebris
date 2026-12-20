// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


public class TinyJellyfish<T extends TinyJellyfishEntity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "tinyjellyfish"), "main");
	private final ModelPart jellyfish;
	private final ModelPart membrane;
	private final ModelPart membrane_extra;
	private final ModelPart tendrils_north;
	private final ModelPart tendrils_west;
	private final ModelPart tendrils_south;
	private final ModelPart tendrils_east;

	public TinyJellyfish(ModelPart root) {
		this.jellyfish = root.getChild("jellyfish");
		this.membrane = this.jellyfish.getChild("membrane");
		this.membrane_extra = this.jellyfish.getChild("membrane_extra");
		this.tendrils_north = this.jellyfish.getChild("tendrils_north");
		this.tendrils_west = this.jellyfish.getChild("tendrils_west");
		this.tendrils_south = this.jellyfish.getChild("tendrils_south");
		this.tendrils_east = this.jellyfish.getChild("tendrils_east");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition jellyfish = partdefinition.addOrReplaceChild("jellyfish", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition membrane = jellyfish.addOrReplaceChild("membrane", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition membrane_extra = jellyfish.addOrReplaceChild("membrane_extra", CubeListBuilder.create().texOffs(1, 16).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition tendrils_north = jellyfish.addOrReplaceChild("tendrils_north", CubeListBuilder.create().texOffs(13, 24).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -2.0F));

		PartDefinition tendrils_west = jellyfish.addOrReplaceChild("tendrils_west", CubeListBuilder.create().texOffs(13, 18).addBox(0.0F, 0.0F, -3.0F, 0.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(2.0F, 0.0F, 0.0F));

		PartDefinition tendrils_south = jellyfish.addOrReplaceChild("tendrils_south", CubeListBuilder.create().texOffs(1, 24).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 6.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 2.0F));

		PartDefinition tendrils_east = jellyfish.addOrReplaceChild("tendrils_east", CubeListBuilder.create().texOffs(1, 18).addBox(0.0F, 0.0F, -3.0F, 0.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

	@Override
	public void setupAnim(TinyJellyfishEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		jellyfish.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}