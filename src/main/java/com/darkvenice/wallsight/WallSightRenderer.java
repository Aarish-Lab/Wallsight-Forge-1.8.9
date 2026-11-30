package com.darkvenice.wallsight;

import com.darkvenice.wallsight.config.WallSightConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class WallSightRenderer {
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void render(RenderWorldLastEvent event) {
        if (!WallSightConfig.enabled || mc.theWorld == null || mc.thePlayer == null) return;
        RenderManager rm = mc.getRenderManager();
        double vx = rm.viewerPosX, vy = rm.viewerPosY, vz = rm.viewerPosZ;
        double maxSq = WallSightConfig.radius * WallSightConfig.radius;

        GL11.glPushMatrix();
        GL11.glTranslated(-vx, -vy, -vz);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glLineWidth(1.5F);

        try {
            for (Object obj : mc.theWorld.loadedEntityList) {
                if (!(obj instanceof Entity)) continue;
                Entity entity = (Entity) obj;
                if (entity == mc.thePlayer || entity.isDead) continue;
                if (mc.thePlayer.getDistanceSqToEntity(entity) > maxSq) continue;

                if (WallSightConfig.players && entity instanceof EntityPlayer) {
                    drawBox(entity.getEntityBoundingBox(), 0.2F, 0.75F, 1.0F);
                } else if (WallSightConfig.hostileMobs && entity instanceof EntityMob) {
                    drawBox(entity.getEntityBoundingBox(), 1.0F, 0.25F, 0.2F);
                }
            }

            if (WallSightConfig.containers) {
                for (Object obj : mc.theWorld.loadedTileEntityList) {
                    if (!(obj instanceof TileEntity)) continue;
                    TileEntity tile = (TileEntity) obj;
                    if (!isContainer(tile)) continue;
                    double dx = tile.getPos().getX() + 0.5D - mc.thePlayer.posX;
                    double dy = tile.getPos().getY() + 0.5D - mc.thePlayer.posY;
                    double dz = tile.getPos().getZ() + 0.5D - mc.thePlayer.posZ;
                    if (dx*dx + dy*dy + dz*dz > maxSq) continue;
                    double x = tile.getPos().getX(), y = tile.getPos().getY(), z = tile.getPos().getZ();
                    drawBox(new AxisAlignedBB(x, y, z, x + 1, y + 1, z + 1), 1.0F, 0.8F, 0.15F);
                }
            }
        } finally {
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glPopMatrix();
        }
    }

    private boolean isContainer(TileEntity t) {
        return t instanceof TileEntityChest || t instanceof TileEntityEnderChest ||
               t instanceof TileEntityDispenser || t instanceof TileEntityFurnace ||
               t instanceof TileEntityHopper;
    }

    private void drawBox(AxisAlignedBB b, float r, float g, float bl) {
        GL11.glColor4f(r, g, bl, 1.0F);
        double x1=b.minX, y1=b.minY, z1=b.minZ, x2=b.maxX, y2=b.maxY, z2=b.maxZ;
        GL11.glBegin(GL11.GL_LINE_LOOP);
        GL11.glVertex3d(x1,y1,z1); GL11.glVertex3d(x2,y1,z1);
        GL11.glVertex3d(x2,y1,z2); GL11.glVertex3d(x1,y1,z2);
        GL11.glEnd();
        GL11.glBegin(GL11.GL_LINE_LOOP);
        GL11.glVertex3d(x1,y2,z1); GL11.glVertex3d(x2,y2,z1);
        GL11.glVertex3d(x2,y2,z2); GL11.glVertex3d(x1,y2,z2);
        GL11.glEnd();
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex3d(x1,y1,z1); GL11.glVertex3d(x1,y2,z1);
        GL11.glVertex3d(x2,y1,z1); GL11.glVertex3d(x2,y2,z1);
        GL11.glVertex3d(x2,y1,z2); GL11.glVertex3d(x2,y2,z2);
        GL11.glVertex3d(x1,y1,z2); GL11.glVertex3d(x1,y2,z2);
        GL11.glEnd();
    }
}
