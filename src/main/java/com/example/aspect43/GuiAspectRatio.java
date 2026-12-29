package com.example.aspect43;

import java.io.IOException;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.MathHelper;

public class GuiAspectRatio extends GuiScreen {
    private static final int ID_SLIDER = 0;
    private static final int ID_PRESET_4_3 = 1;
    private static final int ID_PRESET_5_4 = 2;
    private static final int ID_PRESET_1_1 = 3;
    private static final int ID_PRESET_NATIVE = 4;
    private static final int ID_DONE = 5;

    private AspectSliderButton slider;

    @Override
    public void initGui() {
        this.buttonList.clear();
        int centerX = this.width / 2;
        int topY = this.height / 2 - 36;

        this.slider = new AspectSliderButton(ID_SLIDER, centerX - 100, topY, 200, 20);
        this.buttonList.add(this.slider);

        int rowY = topY + 28;
        this.buttonList.add(new GuiButton(ID_PRESET_4_3, centerX - 100, rowY, 48, 20, "4:3"));
        this.buttonList.add(new GuiButton(ID_PRESET_5_4, centerX - 49, rowY, 48, 20, "5:4"));
        this.buttonList.add(new GuiButton(ID_PRESET_1_1, centerX + 2, rowY, 48, 20, "1:1"));
        this.buttonList.add(new GuiButton(ID_PRESET_NATIVE, centerX + 52, rowY, 48, 20, "Native"));

        this.buttonList.add(new GuiButton(ID_DONE, centerX - 100, topY + 60, 200, 20, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (!button.enabled) {
            return;
        }
        if (button.id == ID_PRESET_4_3) {
            Aspect43Mod.setCustomRatio(4.0F / 3.0F);
            this.slider.syncFromConfig();
        } else if (button.id == ID_PRESET_5_4) {
            Aspect43Mod.setCustomRatio(5.0F / 4.0F);
            this.slider.syncFromConfig();
        } else if (button.id == ID_PRESET_1_1) {
            Aspect43Mod.setCustomRatio(1.0F);
            this.slider.syncFromConfig();
        } else if (button.id == ID_PRESET_NATIVE) {
            Aspect43Mod.setUseNative(true);
            this.slider.syncFromConfig();
        } else if (button.id == ID_DONE) {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, "Aspect Ratio Settings", this.width / 2, this.height / 2 - 58, 16777215);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private static class AspectSliderButton extends GuiButton {
        private float sliderValue;
        private boolean dragging;

        AspectSliderButton(int id, int x, int y, int width, int height) {
            super(id, x, y, width, height, "");
            syncFromConfig();
        }

        void syncFromConfig() {
            float span = Aspect43Mod.MAX_RATIO - Aspect43Mod.MIN_RATIO;
            this.sliderValue = MathHelper.clamp_float((Aspect43Mod.customRatio - Aspect43Mod.MIN_RATIO) / span, 0.0F, 1.0F);
            updateLabel();
        }

        private void updateLabel() {
            if (Aspect43Mod.useNative) {
                this.displayString = "Aspect Ratio: Native";
            } else {
                this.displayString = String.format(Locale.ROOT, "Aspect Ratio: %.2f", Aspect43Mod.customRatio);
            }
        }

        private void applyFromMouse(int mouseX) {
            this.sliderValue = MathHelper.clamp_float(
                    (float) (mouseX - (this.xPosition + 4)) / (float) (this.width - 8),
                    0.0F,
                    1.0F
            );
            float ratio = Aspect43Mod.MIN_RATIO + this.sliderValue * (Aspect43Mod.MAX_RATIO - Aspect43Mod.MIN_RATIO);
            Aspect43Mod.setCustomRatio(ratio);
            updateLabel();
        }

        @Override
        protected int getHoverState(boolean mouseOver) {
            return 0;
        }

        @Override
        protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
            if (this.visible) {
                if (this.dragging) {
                    applyFromMouse(mouseX);
                }
                mc.getTextureManager().bindTexture(buttonTextures);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                int knobX = this.xPosition + (int) (this.sliderValue * (float) (this.width - 8));
                this.drawTexturedModalRect(knobX, this.yPosition, 0, 66, 4, 20);
                this.drawTexturedModalRect(knobX + 4, this.yPosition, 196, 66, 4, 20);
            }
        }

        @Override
        public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
            if (super.mousePressed(mc, mouseX, mouseY)) {
                applyFromMouse(mouseX);
                this.dragging = true;
                return true;
            }
            return false;
        }

        @Override
        public void mouseReleased(int mouseX, int mouseY) {
            this.dragging = false;
        }
    }
}
