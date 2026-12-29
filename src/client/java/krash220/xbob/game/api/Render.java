package krash220.xbob.game.api;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import krash220.xbob.game.api.math.MatrixStack;
import krash220.xbob.mixin.GameRendererAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class Render {

    public static int getScaledWidth() {
        return MinecraftClient.getInstance().getWindow().getScaledWidth();
    }

    public static int getScaledHeight() {
        return MinecraftClient.getInstance().getWindow().getScaledHeight();
    }

    public static int getBlitOffset() {
        return 0;
    }

    public static boolean isDebugCrosshair() {
        MinecraftClient mc = MinecraftClient.getInstance();

        return mc.options.hudHidden || mc.inGameHud.getDebugHud().shouldShowDebugHud() && !mc.player.hasReducedDebugInfo() && !mc.options.getReducedDebugInfo().getValue();
    }

    public static void bobView(MatrixStack mat, float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();

        ((GameRendererAccessor) mc.gameRenderer).xbob$invokeTiltViewWhenHurt(mat.mat, partialTicks);
        if (mc.options.getBobView().getValue().booleanValue()) {
            ((GameRendererAccessor) mc.gameRenderer).xbob$invokeBobView(mat.mat, partialTicks);
        }
    }

    private static Boolean cameraOverhaulAvailable = null;

    public static void modCamera(MatrixStack mat) {
        if (cameraOverhaulAvailable == null) {
            try {
                Class.forName("mirsario.cameraoverhaul.core.callbacks.ModifyCameraTransformCallback", false, Render.class.getClassLoader());
                cameraOverhaulAvailable = true;
            } catch (ClassNotFoundException | LinkageError e) {
                cameraOverhaulAvailable = false;
            }
        }

        if (!cameraOverhaulAvailable.booleanValue()) {
            return;
        }

        try {
            ClassLoader loader = Render.class.getClassLoader();
            Class<?> callbackClass = Class.forName("mirsario.cameraoverhaul.core.callbacks.ModifyCameraTransformCallback", true, loader);
            Class<?> transformClass = Class.forName("mirsario.cameraoverhaul.core.structures.Transform", true, loader);
            Object event = callbackClass.getField("EVENT").get(null);
            Object invoker = event.getClass().getMethod("invoker").invoke(event);
            Object transform = transformClass.getDeclaredConstructor().newInstance();

            Method callback = null;
            for (Method method : invoker.getClass().getMethods()) {
                if (method.getName().equals("ModifyCameraTransform") && method.getParameterCount() == 2) {
                    callback = method;
                    break;
                }
            }

            if (callback == null) {
                cameraOverhaulAvailable = false;
                return;
            }

            Object result = callback.invoke(invoker, new Object[] {null, transform});
            Field eulerField = result.getClass().getField("eulerRot");
            Object euler = eulerField.get(result);

            mat.rotate(readRotation(euler, "z"), 0, 0, 1);
            mat.rotate(readRotation(euler, "x"), 1, 0, 0);
            mat.rotate(readRotation(euler, "y"), 0, 1, 0);
        } catch (ReflectiveOperationException | LinkageError e) {
            cameraOverhaulAvailable = false;
        }
    }

    private static float readRotation(Object vector, String axis) throws ReflectiveOperationException {
        return ((Number) vector.getClass().getField(axis).get(vector)).floatValue();
    }

    public static void updateCameraMatrix(MatrixStack mat, float partialTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();

        mat.mat.multiplyPositionMatrix(mc.gameRenderer.getBasicProjectionMatrix(((GameRendererAccessor) mc.gameRenderer).xbob$invokeGetFov(mc.gameRenderer.getCamera(), partialTicks, true)));
    }

    @SuppressWarnings("resource")
    public static float getReachDistance() {
        return (float) MinecraftClient.getInstance().player.getBlockInteractionRange();
    }

    public static void distortion(MatrixStack mat, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();

        float g = mc.options.getDistortionEffectScale().getValue().floatValue();
        float f = MathHelper.lerp(tickDelta, mc.player.prevNauseaIntensity, mc.player.nauseaIntensity) * g * g;
        if (f > 0.0F) {
           int i = mc.player.hasStatusEffect(StatusEffects.NAUSEA) ? 7 : 20;
           float f1 = 5.0F / (f * f + 5.0F) - f * 0.04F;
           f1 = f1 * f1;
           mat.rotate((((GameRendererAccessor) mc.gameRenderer).getTicks() + tickDelta) * i, 0.0F, MathHelper.SQUARE_ROOT_OF_TWO / 2.0F, MathHelper.SQUARE_ROOT_OF_TWO / 2.0F);
           mat.scale(1.0F / f1, 1.0F, 1.0F);
           float f2 = -(((GameRendererAccessor) mc.gameRenderer).getTicks() + tickDelta) * i;
           mat.rotate(f2, 0.0F, MathHelper.SQUARE_ROOT_OF_TWO / 2.0F, MathHelper.SQUARE_ROOT_OF_TWO / 2.0F);
        }
    }

    public static float getCenterDepth() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Entity entity = mc.getCameraEntity();
        float partialTicks = mc.getRenderTickCounter().getTickDelta(false);

        if (entity != null && mc.world != null) {
            Vec3d vec3d = entity.getCameraPosVec(partialTicks);
            Vec3d vec3d2 = entity.getRotationVec(partialTicks);
            Vec3d vec3d3 = vec3d.add(vec3d2.x * 1000F, vec3d2.y * 1000F, vec3d2.z * 1000F);
            HitResult result = mc.world.raycast(new RaycastContext(vec3d, vec3d3, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, entity));

            if (result.getType() != HitResult.Type.MISS) {
                Vec3d begin = entity.getCameraPosVec(partialTicks);
                Vec3d end = result.getPos();

                return (float) end.distanceTo(begin);
            }
        }

        return 1000F;
    }
}
