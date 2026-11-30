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

import java.util.ArrayList;
import java.util.List;

public class WallSightRenderer {
    private static final long REFRESH_INTERVAL_MS = 250L;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final List<RenderBox> boxes = new ArrayList<RenderBox>();
    private long lastRefreshMs;

    @SubscribeEvent
    public void render(RenderWorldLastEvent event) {
        // Do not spend time drawing the overlay behind menus or text/chat screens.
        if (mc.currentScreen != null) {
            lastRefreshMs = 0L;
            return;
        }
        if (!WallSightConfig.enabled || mc.theWorld == null || mc.thePlayer == null) {
            boxes.clear();
            lastRefreshMs = 0L;
            return;
        }

        long now = System.currentTimeMillis();
        if (lastRefreshMs == 0L || now - lastRefreshMs >= REFRESH_INTERVAL_MS) {
            refreshBoxes();
            lastRefreshMs = now;
        }
        if (boxes.isEmpty()) return;

        RenderManager rm = mc.getRenderManager();
        double vx = rm.viewerPosX, vy = rm.viewerPosY, vz = rm.viewerPosZ;

        GL11.glPushMatrix();
        GL11.glTranslated(-vx, -vy, -vz);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glLineWidth(1.5F);

        try {
            // One batch avoids thousands of begin/end calls in busy areas.
            GL11.glBegin(GL11.GL_LINES);
            for (RenderBox box : boxes) {
                GL11.glColor4f(box.red, box.green, box.blue, 1.0F);
                drawBoxLines(box.bounds);
            }
            GL11.glEnd();
        } finally {
            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glPopMatrix();
        }
    }

    private void refreshBoxes() {
        List<RenderBox> updated = new ArrayList<RenderBox>();
        double maxSq = WallSightConfig.radius * WallSightConfig.radius;

        for (Object obj : mc.theWorld.loadedEntityList) {
            if (!(obj instanceof Entity)) continue;
            Entity entity = (Entity) obj;
            if (entity == mc.thePlayer || entity.isDead) continue;
            if (mc.thePlayer.getDistanceSqToEntity(entity) > maxSq) continue;

            if (WallSightConfig.players && entity instanceof EntityPlayer) {
                updated.add(new RenderBox(entity.getEntityBoundingBox(), 0.2F, 0.75F, 1.0F));
            } else if (WallSightConfig.hostileMobs && entity instanceof EntityMob) {
                updated.add(new RenderBox(entity.getEntityBoundingBox(), 1.0F, 0.25F, 0.2F));
            }
        }

        if (WallSightConfig.containers) {
            for (Object obj : mc.theWorld.loadedTileEntityList) {
                if (!(obj instanceof TileEntity)) continue;
                TileEntity tile = (TileEntity) obj;
                if (!isContainer(tile)) continue;
                double x = tile.getPos().getX();
                double y = tile.getPos().getY();
                double z = tile.getPos().getZ();
                double dx = x + 0.5D - mc.thePlayer.posX;
                double dy = y + 0.5D - mc.thePlayer.posY;
                double dz = z + 0.5D - mc.thePlayer.posZ;
                if (dx * dx + dy * dy + dz * dz > maxSq) continue;
                updated.add(new RenderBox(new AxisAlignedBB(x, y, z, x + 1, y + 1, z + 1),
                        1.0F, 0.8F, 0.15F));
            }
        }

        boxes.clear();
        boxes.addAll(updated);
    }

    private boolean isContainer(TileEntity t) {
        return t instanceof TileEntityChest || t instanceof TileEntityEnderChest ||
               t instanceof TileEntityDispenser || t instanceof TileEntityFurnace ||
               t instanceof TileEntityHopper;
    }

    private void drawBoxLines(AxisAlignedBB b) {
        double x1 = b.minX, y1 = b.minY, z1 = b.minZ;
        double x2 = b.maxX, y2 = b.maxY, z2 = b.maxZ;

        line(x1, y1, z1, x2, y1, z1);
        line(x2, y1, z1, x2, y1, z2);
        line(x2, y1, z2, x1, y1, z2);
        line(x1, y1, z2, x1, y1, z1);

        line(x1, y2, z1, x2, y2, z1);
        line(x2, y2, z1, x2, y2, z2);
        line(x2, y2, z2, x1, y2, z2);
        line(x1, y2, z2, x1, y2, z1);

        line(x1, y1, z1, x1, y2, z1);
        line(x2, y1, z1, x2, y2, z1);
        line(x2, y1, z2, x2, y2, z2);
        line(x1, y1, z2, x1, y2, z2);
    }

    private void line(double x1, double y1, double z1, double x2, double y2, double z2) {
        GL11.glVertex3d(x1, y1, z1);
        GL11.glVertex3d(x2, y2, z2);
    }

    private static final class RenderBox {
        private final AxisAlignedBB bounds;
        private final float red;
        private final float green;
        private final float blue;

        private RenderBox(AxisAlignedBB bounds, float red, float green, float blue) {
            this.bounds = bounds;
            this.red = red;
            this.green = green;
            this.blue = blue;
        }
    }
}
