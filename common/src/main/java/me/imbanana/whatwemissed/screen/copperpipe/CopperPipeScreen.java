package me.imbanana.whatwemissed.screen.copperpipe;

import me.imbanana.whatwemissed.WhatWeMissed;
import me.imbanana.whatwemissed.util.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;

import java.util.function.Supplier;

public class CopperPipeScreen extends AbstractContainerScreen<CopperPipeMenu> {
    public static final Identifier CONTAINER_TEXTURE = WhatWeMissed.idOf("textures/gui/container/copper_pipe.png");

    public CopperPipeScreen(CopperPipeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.inventoryLabelY = this.imageHeight - 108;
    }

    @Override
    protected void init() {
        super.init();

        CopperPipeContainerData data = this.getMenu().getContainerData();
        this.addRenderableWidget(new FilterModeButton(26, 20, data::getOutputFilterMode, CopperPipeMenu.OUTPUT_MODE_BUTTON));
        this.addRenderableWidget(new FilterModeButton(26, 38, data::getInputFilterMode, CopperPipeMenu.INPUT_MODE_BUTTON));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT);

    }

    public class FilterModeButton extends Checkbox {
        private static final WidgetSprites SPRITES = new WidgetSprites(
                WhatWeMissed.idOf("widget/filter_blacklist_button"),
                WhatWeMissed.idOf("widget/filter_whitelist_button"),
                WhatWeMissed.idOf("widget/filter_blacklist_button_highlighted"),
                WhatWeMissed.idOf("widget/filter_whitelist_button_highlighted")
        );

        private final Supplier<FilterMode> modeGetter;
        private final int buttonId;

        public FilterModeButton(int x, int y, Supplier<FilterMode> getter, int buttonId) {
            super(CopperPipeScreen.this.leftPos + x, CopperPipeScreen.this.topPos + y, 16, CommonComponents.EMPTY, CopperPipeScreen.this.getFont(), false, (checkbox, value) -> { });

            this.modeGetter = getter;
            this.buttonId = buttonId;
        }

        @Override
        public boolean selected() {
            return this.modeGetter.get() == FilterMode.BLACKLIST;
        }

        @Override
        public void onPress(InputWithModifiers input) {
            Minecraft minecraft = Minecraft.getInstance();
            if (CopperPipeScreen.this.menu.clickMenuButton(minecraft.player, this.buttonId)) {
                minecraft.gameMode.handleInventoryButtonClick(CopperPipeScreen.this.menu.containerId, this.buttonId);
            }
        }

        @Override
        public void extractContents(GuiGraphicsExtractor graphics) {
            graphics.blitSprite(
                    GuiPipeline.TEXTURED, SPRITES.get(this.selected(), this.isHighlighted()), this.getX(), this.getY(), 16, 16, ARGB.white(this.alpha)
            );
        }
    }
}
