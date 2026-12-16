package com.example.upgradedwolves.containers;

import com.example.upgradedwolves.UpgradedWolves;
import com.example.upgradedwolves.powerup.gui.PowerUpGui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class WolfScreen extends AbstractContainerScreen<WolfContainer> {
    private static final Identifier INVENTORY = UpgradedWolves.getId("gui/wolf_chest_gui.png");
    private static final Identifier TABS = UpgradedWolves.getId("gui/wolf_tabs_gui.png");
    private static final Identifier POWERUP = UpgradedWolves.getId("gui/wolf_powerup_gui.png");
    Wolf wolf;
    PowerUpGui powerUpGui;
    String strength,speed,intelligence;
    float strNum,spdNum,intNum;
    int slots;
    boolean inventoryTab = true;
    CompoundTag nbt;

    public WolfScreen(WolfContainer screenContainer, Inventory inv, Component titleIn) {
        super(screenContainer, inv, titleIn, 174, 175);
        this.wolf = screenContainer.wolf;
        this.slots = screenContainer.wolfItemHandler.getSlots();
        this.nbt = screenContainer.nbt;
        int strength = nbt.getIntOr("strLevel", 0);
        int speed = nbt.getIntOr("spdLevel", 0);
        int intelligence = nbt.getIntOr("intLevel", 0);
        this.strNum = nbt.getFloatOr("strNum", 0.0F);
        this.spdNum = nbt.getFloatOr("spdNum", 0.0F);
        this.intNum = nbt.getFloatOr("intNum", 0.0F);
        this.strength = "STR: " + strength;
        this.speed = "SPD: " + speed;
        this.intelligence = "INT: " + intelligence;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics) {
        final int BAG_LABEL_YPOS = 5;

        Component bagLabel = Component.translatable("chestScreen.header.wolf");
        if(wolf.hasCustomName())
            bagLabel = wolf.getCustomName();
        int BAG_LABEL_XPOS = (int)((imageWidth * .7F) - this.font.width(bagLabel.getString()) / 2.0F);                  // centre the label
        // 26.4: text() skips drawing when the color's alpha byte is 0, so white needs 0xFFFFFFFF
        graphics.text(font, bagLabel, BAG_LABEL_XPOS, BAG_LABEL_YPOS, 0xFFFFFFFF);            //this.font.drawString;

        if(inventoryTab){
            drawInventoryForeground(graphics);
        } else {
            drawPowerUpForeground(graphics);
        }

    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if(event.isLeftMouse()){
            double mouseX = event.x();
            double mouseY = event.y();
            if((171 + leftPos) < mouseX && mouseX < (207 + leftPos)
                && (7 + topPos) < mouseY &&  mouseY < (31 + topPos) ){
                inventoryTab = true;
                this.menu.setupContainer();
                // 26.4: slots are cached as SlotWidget children; rebuild them so the new slot list renders
                this.updateSlotWidgets();
            }
            else if((171 + leftPos) < mouseX && mouseX < (207 + leftPos)
                && (31 + topPos) < mouseY && mouseY < (57 + topPos)){
                inventoryTab = false;
                this.menu.clearContainer();
                this.updateSlotWidgets();
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        powerUpGui.dragSelectedGui(dragX, dragY);
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        if(inventoryTab){
            graphics.blit(GuiPipeline.TEXTURED, INVENTORY, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
            drawInventoryBackground(graphics);
        } else {
            drawPowerUpBackground(graphics);
            graphics.blit(GuiPipeline.TEXTURED, POWERUP, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight, 256, 256);
        }

        drawTabs(graphics);
        EntityPortraitWidget.extractEntityInInventoryFollowsMouse(graphics, leftPos + 8, topPos, leftPos + 71, topPos + 56, 40, 0.25F, wolf);
    }

    @Override
    public void init() {
        super.init();
        powerUpGui = new PowerUpGui(minecraft,wolf,nbt);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        if(!inventoryTab){
            powerUpGui.drawTooltips(graphics, graphics.mouseX(), graphics.mouseY(), width, height, leftPos + 17, topPos + 68);
        }
    }

    void drawInventoryForeground(GuiGraphicsExtractor graphics){
        final int PLAYER_LABEL_XPOS = 8;
        final int PLAYER_LABEL_DISTANCE_FROM_BOTTOM = (96 - 2);

        int PLAYER_LABEL_YPOS = imageHeight - PLAYER_LABEL_DISTANCE_FROM_BOTTOM;
        graphics.text(font, this.playerInventoryTitle,                             //this.font.drawString;
        PLAYER_LABEL_XPOS, PLAYER_LABEL_YPOS, 0xFFFFFFFF);

        graphics.text(font, Component.literal(strength), 76, 29, 0xFFFFFFFF);
        graphics.text(font, Component.literal(speed), 76, 39, 0xFFFFFFFF);
        graphics.text(font, Component.literal(intelligence), 76, 49, 0xFFFFFFFF);
    }

    void drawPowerUpForeground(GuiGraphicsExtractor graphics){

    }

    void drawInventoryBackground(GuiGraphicsExtractor graphics){

        //Draw hearts: 10 hearts = the wolf's max health, so the row always tracks actual health
        // (a fixed 2 HP-per-heart scale hides all damage on high-max-health wolves)
        float maxHealth = wolf.getMaxHealth();
        float hearts = maxHealth > 0.0F ? wolf.getHealth() / maxHealth * 10.0F : 0.0F;
        int fullHearts = (int) hearts;
        for(int index = 0; index < fullHearts && index < 10; index++){
            graphics.blit(GuiPipeline.TEXTURED, INVENTORY, leftPos + 76 + (index * 9), topPos + 14, 29, 182, 9, 9, 256, 256);
        }
        if(fullHearts < 10 && hearts - fullHearts >= 0.5F)
            graphics.blit(GuiPipeline.TEXTURED, INVENTORY, leftPos + 76 + (fullHearts * 9), topPos + 14, 19, 182, 9, 9, 256, 256);

        buildXpBar(graphics, leftPos + 113, topPos + 31, 39, 185, (int)(strNum * 52));
        buildXpBar(graphics, leftPos + 113, topPos + 41, 39, 179, (int)(spdNum * 52));
        buildXpBar(graphics, leftPos + 113, topPos + 51, 94, 179, (int)(intNum * 52));
        extraSlots(graphics, slots - 1);
    }

    void drawPowerUpBackground(GuiGraphicsExtractor graphics){
        graphics.pose().pushMatrix();
        graphics.pose().translate((float)(leftPos + 17), (float)(topPos + 68));
        powerUpGui.drawTabBackground(graphics);
        graphics.pose().popMatrix();
    }

    void buildXpBar(GuiGraphicsExtractor graphics, int x,int y,int u,int v, int amount){
        graphics.blit(GuiPipeline.TEXTURED, INVENTORY, x, y, u, v, amount, 5, 256, 256);
    }

    void extraSlots(GuiGraphicsExtractor graphics,int amount){
        for(int i = 0; i < amount; i++){
            graphics.blit(GuiPipeline.TEXTURED, INVENTORY, leftPos + 24 + (i * 18), topPos + 62, 0, 177, 18, 18, 256, 256);
        }
    }

    void drawTabs(GuiGraphicsExtractor graphics){
        if(inventoryTab){
            graphics.blit(GuiPipeline.TEXTURED, TABS, leftPos + 171, topPos + 7, 0, 27, 36, 26, 256, 256);
            graphics.blit(GuiPipeline.TEXTURED, TABS, leftPos + 170, topPos + 34, 0, 0, 36, 26, 256, 256);
        } else {
            graphics.blit(GuiPipeline.TEXTURED, TABS, leftPos + 170, topPos + 7, 0, 0, 36, 26, 256, 256);
            graphics.blit(GuiPipeline.TEXTURED, TABS, leftPos + 171, topPos + 33, 0, 27, 36, 26, 256, 256);
        }
    }


}