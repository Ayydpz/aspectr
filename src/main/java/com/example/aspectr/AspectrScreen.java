package com.ayydpz.aspectr;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public class AspectrScreen extends Screen {
    private RatioSlider slider;

    public AspectrScreen() {
        super(Component.literal("Aspectr"));
    }

    private float getNativeRatio() {
        if (this.minecraft != null && this.minecraft.getWindow() != null && this.minecraft.getWindow().getHeight() > 0) {
            return (float) this.minecraft.getWindow().getWidth() / (float) this.minecraft.getWindow().getHeight();
        }
        return 16.0f / 9.0f;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        float current = AspectrConfig.isNative() ? getNativeRatio() : AspectrConfig.getAspectRatio();
        this.slider = new RatioSlider(cx - 100, cy - 36, 200, 20, current);
        this.addRenderableWidget(this.slider);

        this.addRenderableWidget(Button.builder(Component.literal("4:3"), b -> applyPreset(4.0f / 3.0f))
                .bounds(cx - 100, cy - 8, 47, 20)
                .build());
        this.addRenderableWidget(Button.builder(Component.literal("5:4"), b -> applyPreset(5.0f / 4.0f))
                .bounds(cx - 49, cy - 8, 47, 20)
                .build());
        this.addRenderableWidget(Button.builder(Component.literal("1:1"), b -> applyPreset(1.0f))
                .bounds(cx + 2, cy - 8, 47, 20)
                .build());
        this.addRenderableWidget(Button.builder(Component.literal("Native"), b -> applyPreset(0.0f))
                .bounds(cx + 53, cy - 8, 47, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
                .bounds(cx - 50, cy + 24, 100, 20)
                .build());
    }

    private void applyPreset(float ratio) {
        AspectrConfig.setAspectRatio(ratio);
        float display = ratio <= 0.0f ? getNativeRatio() : ratio;
        this.slider.syncToRatio(display);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0x80000000);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 58, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static class RatioSlider extends AbstractSliderButton {
        RatioSlider(int x, int y, int width, int height, float initialRatio) {
            super(x, y, width, height, Component.empty(), toNormalized(initialRatio));
            this.updateMessage();
        }

        private static double toNormalized(float ratio) {
            float clamped = Math.max(AspectrConfig.MIN_RATIO, Math.min(AspectrConfig.MAX_RATIO, ratio));
            return (clamped - AspectrConfig.MIN_RATIO) / (AspectrConfig.MAX_RATIO - AspectrConfig.MIN_RATIO);
        }

        private float toRatio() {
            return (float) (AspectrConfig.MIN_RATIO + this.value * (AspectrConfig.MAX_RATIO - AspectrConfig.MIN_RATIO));
        }

        void syncToRatio(float ratio) {
            this.value = toNormalized(ratio);
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            if (AspectrConfig.isNative()) {
                this.setMessage(Component.literal("Aspect Ratio: Native"));
            } else {
                this.setMessage(Component.literal(String.format(Locale.ROOT, "Aspect Ratio: %.2f", toRatio())));
            }
        }

        @Override
        protected void applyValue() {
            AspectrConfig.setAspectRatio(toRatio());
        }
    }
}
