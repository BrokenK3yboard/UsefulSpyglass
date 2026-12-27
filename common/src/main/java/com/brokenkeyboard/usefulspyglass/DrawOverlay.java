package com.brokenkeyboard.usefulspyglass;

import com.brokenkeyboard.usefulspyglass.config.ClientConfig;
import com.brokenkeyboard.usefulspyglass.platform.Services;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.apache.commons.lang3.mutable.MutableInt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;

public class DrawOverlay {

    private static final ConcurrentMap<String, String> MODLIST = Services.PLATFORM.getModList();
    private static final Minecraft CLIENT = Minecraft.getInstance();
    public static HitResult hitResult = null;

    @SuppressWarnings("deprecation")
    public static void drawGUI(GuiGraphics graphics) {
        int screenWidth = CLIENT.getWindow().getGuiScaledWidth();
        int screenHeight = CLIENT.getWindow().getGuiScaledHeight();
        int xPos = (int) (screenWidth * ClientConfig.HUD_X.get());
        int yPos = (int) (screenHeight * ClientConfig.HUD_Y.get());
        ArrayList<InfoTooltip> tooltips = new ArrayList<>();
        ArrayList<InfoTooltip> eventTooltips = new ArrayList<>();
        TooltipDimensions tooltipDimensions = createTooltips(hitResult, tooltips, eventTooltips);

        boolean isBlock = DrawOverlay.hitResult instanceof BlockHitResult && CLIENT.player != null;
        boolean isOneLineTooltip = tooltips.size() == 1;
        boolean hasExtraTooltips = !eventTooltips.isEmpty();
        int originalRectangleX = xPos - tooltipDimensions.width / 2;
        int rectangleX = clampPosWithinScreen(originalRectangleX, tooltipDimensions.width, screenWidth);
        int rectangleY = clampPosWithinScreen(yPos, tooltipDimensions.baseTooltipsHeight + tooltipDimensions.extraTooltipsHeight, screenHeight);
        int extraTooltipHeight = hasExtraTooltips ? (isBlock && isOneLineTooltip ? 8 : 2) : 0;
        int rectangleHeight = isBlock && isOneLineTooltip && !hasExtraTooltips ? 18 : tooltipDimensions.baseTooltipsHeight + tooltipDimensions.extraTooltipsHeight + extraTooltipHeight;
        int yOffset = isBlock && isOneLineTooltip ? rectangleY + CLIENT.font.lineHeight - (CLIENT.font.lineHeight / 2) : rectangleY;

        graphics.pose().pushPose();
        graphics.drawManaged(() -> TooltipRenderUtil.renderTooltipBackground(graphics, rectangleX, rectangleY, tooltipDimensions.width, rectangleHeight, 400));

        if (isBlock) {
            BlockState state = CLIENT.player.level().getBlockState(((BlockHitResult) hitResult).getBlockPos());
            ItemStack stack = state.getBlock().getCloneItemStack(CLIENT.player.level(), ((BlockHitResult) hitResult).getBlockPos(), state);
            int stackYPos = isOneLineTooltip ? rectangleY : rectangleY + tooltipDimensions.baseTooltipsHeight / 2 - 8;
            renderStack(graphics, stack, xPos - tooltipDimensions.baseTooltipsXOffset, stackYPos);
        }

        for (InfoTooltip info : tooltips) {
            info.render(graphics, xPos - tooltipDimensions.baseTooltipsXOffset, yOffset);
            yOffset += info.getHeight();
        }

        if (hasExtraTooltips) {
            yOffset += 4;
        }

        for (InfoTooltip info : eventTooltips) {
            info.render(graphics, xPos - tooltipDimensions.extraTooltipsXOffset, yOffset);
            yOffset += info.getHeight();
        }
        graphics.pose().popPose();
    }

    private static TooltipDimensions createTooltips(HitResult result, ArrayList<InfoTooltip> tooltips, ArrayList<InfoTooltip> eventTooltips) {
        MutableInt tooltipsWidth = new MutableInt(0);
        MutableInt tooltipsHeight = new MutableInt(0);
        MutableInt extraTooltipsWidth = new MutableInt(0);
        MutableInt extraTooltipsHeight = new MutableInt(0);
        ArrayList<ClientTooltipComponent> tooltipLines = new ArrayList<>();

        if (result instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity entity) {
            String entityName = entity.getDisplayName().getString();

            Consumer<ClientTooltipComponent> createEntityTextLine = tooltip -> {
                InfoTooltip.Text text = new InfoTooltip.Text(tooltip);
                tooltips.add(text);
                tooltipsHeight.add(text.getHeight());
                tooltipsWidth.setValue(Math.max(tooltipsWidth.getValue(), text.getWidth()));
            };

            createTextLines(createEntityTextLine, entityName, getEntityColor(entity));

            Map<InfoTooltip.Icon, ClientTooltipComponent> map = new HashMap<>();
            map.put(InfoTooltip.Icon.HEALTH, ClientTooltipComponent.create(Component.literal(String.valueOf((int) entity.getHealth())).getVisualOrderText()));

            if (entity.getArmorValue() > 0) {
                map.put(InfoTooltip.Icon.ARMOR, ClientTooltipComponent.create(Component.literal(String.valueOf(entity.getArmorValue())).getVisualOrderText()));
            }

            InfoTooltip.MobStatus status = new InfoTooltip.MobStatus(map);
            tooltips.add(status);
            tooltipsHeight.add(status.getHeight());
            tooltipsWidth.setValue(Math.max(tooltipsWidth.getValue(), status.getWidth()));

            if (ClientConfig.DISPLAY_NAMESPACE.get()) {
                String namespace = MODLIST.get(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace());
                createTextLines(createEntityTextLine, namespace, ChatFormatting.BLUE);
            }

            Services.PLATFORM.livingTooltipCallback(entity, tooltipLines);
        } else if (result instanceof BlockHitResult blockHit && CLIENT.player != null) {
            BlockPos pos = blockHit.getBlockPos();
            BlockState state = CLIENT.player.level().getBlockState(pos);
            String blockName = state.getBlock().getName().getString();

            Consumer<ClientTooltipComponent> createBlockTextLine = tooltip -> {
                InfoTooltip.Text text = new InfoTooltip.BlockName(tooltip);
                tooltips.add(text);
                tooltipsHeight.add(text.getHeight());
                tooltipsWidth.setValue(Math.max(tooltipsWidth.getValue(), text.getWidth()));
            };

            createTextLines(createBlockTextLine, blockName, ChatFormatting.WHITE);

            if (ClientConfig.DISPLAY_NAMESPACE.get()) {
                String namespace = MODLIST.get(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace());
                createTextLines(createBlockTextLine, namespace, ChatFormatting.BLUE);
            }

            Services.PLATFORM.blockTooltipCallback(state, pos, tooltipLines);
        }

        for (ClientTooltipComponent component : tooltipLines) {
            InfoTooltip.Text text = new InfoTooltip.Text(component);
            eventTooltips.add(text);
            extraTooltipsHeight.add(text.getHeight());
            extraTooltipsWidth.setValue(Math.max(extraTooltipsWidth.getValue(), text.getWidth()));
        }

        int baseTooltipsXOffset = tooltipsWidth.getValue() / 2;
        int extraTooltipsXOffset = tooltipsWidth.getValue() > extraTooltipsWidth.getValue() ? baseTooltipsXOffset : extraTooltipsWidth.getValue() / 2;
        int width = Math.max(tooltipsWidth.getValue(), extraTooltipsWidth.getValue());
        return new TooltipDimensions(baseTooltipsXOffset, tooltipsHeight.getValue(), extraTooltipsXOffset, extraTooltipsHeight.getValue(), width);
    }

    private static void createTextLines(Consumer<ClientTooltipComponent> consumer, String text, ChatFormatting color) {
        String[] strings = text.split(" +");

        if (strings.length > 1) {
            int maxLength = (CLIENT.getWindow().getGuiScaledWidth() / 5);
            StringBuilder str = new StringBuilder();

            for (String addStr : strings) {
                if (ClientTooltipComponent.create(Component.literal(str + " " + addStr).getVisualOrderText()).getWidth(CLIENT.font) > maxLength && !str.isEmpty()) {
                    consumer.accept(ClientTooltipComponent.create(Component.literal(str.toString()).withStyle(color).getVisualOrderText()));
                    str = new StringBuilder();
                }

                if(!str.isEmpty()) {
                    str.append(" ");
                }

                str.append(addStr);
            }
            consumer.accept(ClientTooltipComponent.create(Component.literal(str.toString()).withStyle(color).getVisualOrderText()));
        } else {
            consumer.accept(ClientTooltipComponent.create(Component.literal(text).withStyle(color).getVisualOrderText()));
        }
    }

    private static int clampPosWithinScreen(int pos, int offset, int max) {
        if (pos - 4 < 0) {
            return 4;
        } else if (pos + offset + 4 > max) {
            return max - offset - 4;
        }
        return pos;
    }

    private static ChatFormatting getEntityColor(LivingEntity entity) {
        if (entity instanceof Player) return ChatFormatting.BLUE;
        if (entity instanceof NeutralMob) return ChatFormatting.YELLOW;
        if (entity.getType().getCategory().isFriendly()) return ChatFormatting.GREEN;
        if (entity.getType().getCategory() == MobCategory.MONSTER) return ChatFormatting.RED;
        return ChatFormatting.WHITE;
    }

    private static void renderStack(GuiGraphics graphics, ItemStack stack, int x, int y) {
        graphics.pose().translate(0, 0, 400);
        graphics.pose().pushPose();
        Lighting.setupFor3DItems();
        RenderSystem.enableDepthTest();
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(CLIENT.font, stack, x, y, null);
        Lighting.setupForFlatItems();
        RenderSystem.disableDepthTest();
        graphics.pose().popPose();
    }

    private record TooltipDimensions(int baseTooltipsXOffset, int baseTooltipsHeight, int extraTooltipsXOffset, int extraTooltipsHeight, int width) { }
}