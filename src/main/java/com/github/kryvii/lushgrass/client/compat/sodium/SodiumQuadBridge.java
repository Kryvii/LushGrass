package com.github.kryvii.lushgrass.client.compat.sodium;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

public final class SodiumQuadBridge {
    private final Class<?> quadClass;
    private final MethodHandle setTintIndex;
    private final MethodHandle setLight;

    public static SodiumQuadBridge create(Class<?> quadClass) throws ReflectiveOperationException {
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();
        return new SodiumQuadBridge(
                quadClass,
                lookup.unreflect(quadClass.getMethod("setTintIndex", int.class)),
                lookup.unreflect(quadClass.getMethod("setLight", int.class, int.class))
        );
    }

    private SodiumQuadBridge(Class<?> quadClass, MethodHandle setTintIndex, MethodHandle setLight) {
        this.quadClass = quadClass;
        this.setTintIndex = setTintIndex;
        this.setLight = setLight;
    }

    public boolean supports(Class<?> candidate) {
        return this.quadClass == candidate;
    }

    public void prepareTuft(Object quad, int packedLight) throws ReflectiveOperationException {
        try {
            this.setTintIndex.invoke(quad, 0);
            for (int vertex = 0; vertex < 4; vertex++) {
                this.setLight.invoke(quad, vertex, packedLight);
            }
        } catch (RuntimeException | Error exception) {
            throw exception;
        } catch (Throwable throwable) {
            throw new ReflectiveOperationException(throwable);
        }
    }
}
