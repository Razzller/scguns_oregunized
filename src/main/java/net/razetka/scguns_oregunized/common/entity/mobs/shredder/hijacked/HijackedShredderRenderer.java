package net.razetka.scguns_oregunized.common.entity.mobs.shredder.hijacked;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.ShredderEntity;
import net.razetka.scguns_oregunized.common.entity.mobs.shredder.ShredderRenderer;

import static net.razetka.scguns_oregunized.ScGunsOregunized.MOD_ID;

@OnlyIn(Dist.CLIENT)
public class HijackedShredderRenderer extends ShredderRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(MOD_ID, "textures/entity/hijacked_shredder.png");

    public HijackedShredderRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
    }

    @Override
    public ResourceLocation getTextureLocation(ShredderEntity pEntity) {
        return TEXTURE;
    }
}
