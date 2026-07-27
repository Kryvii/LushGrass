package com.github.kryvii.lushgrass.client.compat.iris;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.world.level.block.Blocks;

public final class IrisMaterialBridge {
    private static final String SETTINGS_CLASS_NAME =
            "net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings";
    private static final boolean AVAILABLE = hasClassResource(SETTINGS_CLASS_NAME);

    private final Class<?> rendererClass;
    private final Method targetAccessor;
    private final Object settings;
    private final Method getBlockStateIds;
    private volatile Class<?> materialTargetClass;
    private volatile Method overrideBlock;
    private volatile Method restoreBlock;

    public static IrisMaterialBridge create(Class<?> rendererClass) throws ReflectiveOperationException {
        Class<?> settingsClass = Class.forName(SETTINGS_CLASS_NAME);
        Field settingsInstance = settingsClass.getField("INSTANCE");
        Method targetAccessor = null;
        Method overrideBlock;
        Method restoreBlock;
        try {
            overrideBlock = rendererClass.getMethod("overrideBlock", int.class);
            restoreBlock = rendererClass.getMethod("restoreBlock");
        } catch (NoSuchMethodException exception) {
            targetAccessor = rendererClass.getMethod("getBuffers");
            overrideBlock = null;
            restoreBlock = null;
        }
        return new IrisMaterialBridge(
                rendererClass,
                targetAccessor,
                settingsInstance.get(null),
                settingsClass.getMethod("getBlockStateIds"),
                overrideBlock,
                restoreBlock
        );
    }

    public static boolean isAvailable() {
        return AVAILABLE;
    }

    private static boolean hasClassResource(String className) {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        return classLoader != null
                && classLoader.getResource(className.replace('.', '/') + ".class") != null;
    }

    private IrisMaterialBridge(
            Class<?> rendererClass,
            Method targetAccessor,
            Object settings,
            Method getBlockStateIds,
            Method overrideBlock,
            Method restoreBlock
    ) {
        this.rendererClass = rendererClass;
        this.targetAccessor = targetAccessor;
        this.settings = settings;
        this.getBlockStateIds = getBlockStateIds;
        this.materialTargetClass = targetAccessor == null ? rendererClass : null;
        this.overrideBlock = overrideBlock;
        this.restoreBlock = restoreBlock;
    }

    public boolean supports(Class<?> candidate) {
        return this.rendererClass == candidate;
    }

    public int shortGrassMaterialId() throws ReflectiveOperationException {
        Object blockStateIds = this.getBlockStateIds.invoke(this.settings);
        if (!(blockStateIds instanceof Map<?, ?> materialIds)) {
            return -1;
        }
        Object value = materialIds.get(Blocks.SHORT_GRASS.defaultBlockState());
        return value instanceof Integer materialId ? materialId : -1;
    }

    public void override(Object renderer, int materialId) throws ReflectiveOperationException {
        Object target = this.materialTarget(renderer);
        this.overrideBlock.invoke(target, materialId);
    }

    public void restore(Object renderer) throws ReflectiveOperationException {
        Object target = this.materialTarget(renderer);
        this.restoreBlock.invoke(target);
    }

    private Object materialTarget(Object renderer) throws ReflectiveOperationException {
        Object target = this.targetAccessor == null ? renderer : this.targetAccessor.invoke(renderer);
        if (target == null) {
            throw new IllegalStateException("Iris material target is unavailable");
        }

        Class<?> candidateClass = target.getClass();
        if (this.materialTargetClass != candidateClass) {
            synchronized (this) {
                if (this.materialTargetClass != candidateClass) {
                    this.overrideBlock = candidateClass.getMethod("overrideBlock", int.class);
                    this.restoreBlock = candidateClass.getMethod("restoreBlock");
                    this.materialTargetClass = candidateClass;
                }
            }
        }
        return target;
    }
}
