package com.example.catminer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class ClientEvents {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(CatMiner.MODID, "textures/entity/cat.png");

    /** Сколько тиков кот остаётся после последнего удара по блоку (чтобы не мигало). */
    private static final int HOLD_TICKS = 6;

    private static int hold = 0;
    private static CatModel model;

    public static boolean isCat() {
        return hold > 0;
    }

    @Mod.EventBusSubscriber(modid = CatMiner.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions e) {
            e.registerLayerDefinition(CatModel.LAYER, CatModel::createBodyLayer);
        }
    }

    @Mod.EventBusSubscriber(modid = CatMiner.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeBus {

        @SubscribeEvent
        public static void onTick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.gameMode == null) {
                hold = 0;
                return;
            }
            if (mc.gameMode.isDestroying()) {
                hold = HOLD_TICKS;
            } else if (hold > 0) {
                hold--;
            }
        }

        /** Пока мы кот, рука от первого лица не показывается. */
        @SubscribeEvent
        public static void onHand(RenderHandEvent e) {
            if (isCat()) e.setCanceled(true);
        }

        @SubscribeEvent
        public static void onRenderPlayer(RenderPlayerEvent.Pre e) {
            Player p = e.getEntity();
            Minecraft mc = Minecraft.getInstance();
            if (p != mc.player || !isCat()) return;

            if (model == null) {
                model = new CatModel(mc.getEntityModels().bakeLayer(CatModel.LAYER));
            }

            e.setCanceled(true); // не рисуем обычного игрока

            PoseStack ps = e.getPoseStack();
            float pt = e.getPartialTick();
            ps.pushPose();
            float bodyRot = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot);
            ps.mulPose(Axis.YP.rotationDegrees(180.0F - bodyRot));
            ps.scale(-1.0F, -1.0F, 1.0F);
            ps.translate(0.0F, -1.501F, 0.0F);

            model.animate(p.tickCount + pt);
            VertexConsumer vc = e.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            model.renderToBuffer(ps, vc, e.getPackedLight(), OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
            ps.popPose();
        }
    }
}
