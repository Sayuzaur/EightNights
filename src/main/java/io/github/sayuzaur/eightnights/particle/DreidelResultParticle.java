/*
 * Copyright (c) 2026 Sayuzaur
 * Licensed under the EUPL-1.2-or-later.
 */

package io.github.sayuzaur.eightnights.particle;

import farn.farn_util.api.particle.ParticleDisableQuadDraw;
import io.github.sayuzaur.eightnights.block.DreidelState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class DreidelResultParticle extends Particle implements ParticleDisableQuadDraw {
    private static final String DREIDEL_TEXTURE = "/assets/eightnights/stationapi/textures/gui/dreidel.png";
    private float alpha;
    private int texIndex;

    public DreidelResultParticle(World world, int x, int y, int z, DreidelState dreidelResult) {
        super(world, x, y, z, 0, 0, 0);
        this.setPosition(x + 0.5F, y + 0.5F, z + 0.5F);
        this.scale = 2.0F;
        this.alpha = 0.9F;

        this.gravityStrength = 0.0008F;
        this.velocityX = 0.0F;
        this.velocityY = 0.02F;
        this.velocityZ = 0.0F;
        this.noClip = true;

        this.maxParticleAge = 70;

        switch (dreidelResult) {
            case NUN -> texIndex = 0;
            case GIML -> texIndex = 1;
            case HEY -> texIndex = 2;
            case SHIN -> texIndex = 3;
        }
    }

    @Override
    public void render(Tessellator tess, float partialTicks, float horizontalSize, float verticalSize, float depthSize, float widthOffset, float heightOffset) {
        float uMin = (float) (texIndex % 2) * 0.5F;
        float uMax = uMin + 0.5F;
        float vMin = (float) (texIndex / 2) * 0.5F;
        float vMax = vMin + 0.5F;

        LivingEntity view = Minecraft.INSTANCE.camera;
        double interpX = view.lastTickX + (view.x - view.lastTickX) * partialTicks;
        double interpY = view.lastTickY + (view.y - view.lastTickY) * partialTicks;
        double interpZ = view.lastTickZ + (view.z - view.lastTickZ) * partialTicks;
        float partialPosX = (float) (prevX + (x - prevX) * partialTicks - interpX);
        float partialPosY = (float) (prevY + (y - prevY) * partialTicks - interpY);
        float partialPosZ = (float) (prevZ + (z - prevZ) * partialTicks - interpZ);
        float scalePar = 0.1F * scale;
        float light = this.getBrightnessAtEyes(1.0F);

        GL11.glBindTexture(GL11.GL_TEXTURE_2D, Minecraft.INSTANCE.textureManager.getTextureId(DREIDEL_TEXTURE));
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);

        tess.startQuads();
        tess.color(red * light, green * light, blue * light, alpha);
        tess.vertex(partialPosX - horizontalSize * scalePar - widthOffset * scalePar, partialPosY - verticalSize * scalePar, partialPosZ - depthSize * scalePar - heightOffset * scalePar, uMax, vMax);
        tess.vertex(partialPosX - horizontalSize * scalePar + widthOffset * scalePar, partialPosY + verticalSize * scalePar, partialPosZ - depthSize * scalePar + heightOffset * scalePar, uMax, vMin);
        tess.vertex(partialPosX + horizontalSize * scalePar + widthOffset * scalePar, partialPosY + verticalSize * scalePar, partialPosZ + depthSize * scalePar + heightOffset * scalePar, uMin, vMin);
        tess.vertex(partialPosX + horizontalSize * scalePar - widthOffset * scalePar, partialPosY - verticalSize * scalePar, partialPosZ + depthSize * scalePar - heightOffset * scalePar, uMin, vMax);
        tess.draw();

        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
    }

    @Override
    public int getGroup() {
        return 3;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;

        ++particleAge;

        if (this.particleAge >= this.maxParticleAge || this.scale <= 0.0F) {
            this.markDead();
        }

        this.velocityY = this.velocityY - this.gravityStrength;
        if (this.velocityY < 0.0F) {
            this.velocityY = 0.0F;
            ++particleAge;
        }
        this.move(0.0F, this.velocityY, 0.0F);

        if (this.particleAge >= this.maxParticleAge - 12) {
            if (this.scale >= 0.0F) {
                this.alpha = this.alpha - 0.09F;
            }
        }
    }
}
