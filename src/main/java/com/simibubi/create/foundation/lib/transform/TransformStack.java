package com.simibubi.create.foundation.lib.transform;


import com.mojang.blaze3d.vertex.PoseStack;

@Deprecated
public interface TransformStack<Self extends TransformStack<Self>> extends Transform<Self> {
    static PoseTransformStack of(PoseStack stack) {
        return new PoseTransformStack(stack);
    }

    Self pushPose();

    Self popPose();
}
