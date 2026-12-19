package com.bookofdragons.client;

import com.bookofdragons.BookOfDragons;
import com.bookofdragons.DragonLike;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

public class DragonRenderer extends MobRenderer<Mob, DragonRenderState, DragonModel> {
	private static final Identifier FALLBACK = BookOfDragons.id("textures/entity/dragon/shadowwing.png");

	public DragonRenderer(EntityRendererProvider.Context context) {
		super(context, new DragonModel(context.bakeLayer(BookOfDragonsClient.DRAGON_LAYER)), 0.9F);
	}

	@Override
	public DragonRenderState createRenderState() {
		return new DragonRenderState();
	}

	@Override
	public void extractRenderState(Mob entity, DragonRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		if (entity instanceof DragonLike dragon) {
			state.texture = BookOfDragons.id("textures/entity/dragon/" + dragon.dragonTexture() + ".png");
			state.modelScale = dragon.modelScale();
		}
	}

	@Override
	public Identifier getTextureLocation(DragonRenderState state) {
		return state.texture != null ? state.texture : FALLBACK;
	}

	@Override
	protected void scale(DragonRenderState state, PoseStack poseStack) {
		poseStack.scale(state.modelScale, state.modelScale, state.modelScale);
	}
}
