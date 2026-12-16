package com.example.upgradedwolves.entities.plushy;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

// Made with Blockbench 3.9.2
// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
// Paste this class into your mod and generate all required imports


public class CreeperPlushyModel extends EntityModel<EntityRenderState> {

	public CreeperPlushyModel(ModelPart modelPart) {
		super(modelPart);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		
		partdefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -4.0F, -2.5F, 4.0F, 4.0F, 4.0F),PartPose.rotation(1.5708F, 0.0F, 0.0F));
		partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 8).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 7.0F, 2.0F),PartPose.rotation(1.5708F, 0.0F, 0.0F));

		partdefinition.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 17).addBox(-0.0F, 7.0F, 0.5F, 2.0F, 3.0F, 2.0F),PartPose.rotation(1.5708F, 0.0F, 0.0F));
		partdefinition.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(16, 0).addBox(-2.0F, 7.0F, 0.5F, 2.0F, 3.0F, 2.0F),PartPose.rotation(1.5708F, 0.0F, 0.0F));
	
		partdefinition.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(12, 8).addBox(-2.0F, 7.0F, -3.5F, 2.0F, 3.0F, 2.0F),PartPose.rotation(1.5708F, 0.0F, 0.0F));
		partdefinition.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(12, 13).addBox(0.0F, 7.0F, -3.5F, 2.0F, 3.0F, 2.0F),PartPose.rotation(1.5708F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 32, 32); 
	}
}