package com.brittleice.finder.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

public final class SliderWidget extends AbstractSliderButton {
    private final String messageKey;

    public SliderWidget(int x, int y, int width, int height, String messageKey, double initialValue) {
        super(x, y, width, height, Component.translatable(messageKey, (int) Math.round(initialValue * 255.0)), initialValue);
        this.messageKey = messageKey;
    }

    @Override
    protected void updateMessage() {
        this.setMessage(Component.translatable(this.messageKey, (int) Math.round(this.value * 255.0)));
    }

    @Override
    protected void applyValue() {
    }

    public double getValue() {
        return this.value;
    }

    public int getByteValue() {
        return Math.max(0, Math.min(255, (int) Math.round(this.value * 255.0)));
    }
}
