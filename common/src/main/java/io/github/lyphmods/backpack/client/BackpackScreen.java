package io.github.lyphmods.backpack.client;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.inventory.BackpackMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * The backpack screen. Provisional look until the final design (ROADMAP.md, step 8): the vanilla
 * chest background, drawn the way {@code ContainerScreen} draws it, one row strip per row (three to
 * seven, SPEC.md §17), plus a small panel on its right for the specialized slots (SPEC.md §12) and,
 * with the upgrades, the crafting grid's panel on its left (SPEC.md §16) and the ender pocket's
 * button under the specialized slots (SPEC.md §18).
 */
public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {
	private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
	private static final Identifier PANEL = LyphBackpack.id("textures/gui/container/attachments.png");
	private static final Identifier CRAFTING_PANEL = LyphBackpack.id("textures/gui/container/crafting.png");
	private static final Identifier ENDER_PANEL = LyphBackpack.id("textures/gui/container/ender_pocket.png");
	/** The chest background's title strip, then one strip per row, then the inventory part. */
	private static final int HEADER_HEIGHT = 17;
	private static final int INVENTORY_V = 126;
	private static final int INVENTORY_HEIGHT = 96;
	/** Overlaps the chest background's right border by 3 px, so the two read as one frame. */
	private static final int PANEL_LEFT = 173;
	private static final int PANEL_TOP = BackpackMenu.GRID_TOP;
	private static final int PANEL_WIDTH = 30;
	private static final int PANEL_HEIGHT = 14 + BackpackAttachment.count() * BackpackMenu.SLOT_SIZE;
	private static final int CRAFTING_PANEL_TOP = BackpackMenu.GRID_TOP;
	private static final int CRAFTING_PANEL_WIDTH = 70;
	private static final int CRAFTING_PANEL_HEIGHT = 98;
	private static final int ENDER_PANEL_TOP = PANEL_TOP + PANEL_HEIGHT + 2;
	private static final int ENDER_PANEL_SIZE = 30;
	private static final int ENDER_BUTTON_LEFT = BackpackMenu.ATTACHMENTS_LEFT;
	private static final int ENDER_BUTTON_TOP = ENDER_PANEL_TOP + 7;
	private static final ItemStack ENDER_CHEST = new ItemStack(Items.ENDER_CHEST);
	/** Translucent black over a switched-off slot item. */
	private static final int OFF_SHADE = 0xA0000000;
	/** Vanilla's slot highlight, over the ender pocket's button when hovered. */
	private static final int HOVER_SHADE = 0x80FFFFFF;

	public BackpackScreen(BackpackMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 114 + menu.rows() * 18);
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int left = (this.width - this.imageWidth) / 2;
		int top = (this.height - this.imageHeight) / 2;
		graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL, left + PANEL_LEFT, top + PANEL_TOP, 0.0F, 0.0F,
				PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);
		if (menu.hasEnderPocket()) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, ENDER_PANEL, left + PANEL_LEFT, top + ENDER_PANEL_TOP, 0.0F, 0.0F,
					ENDER_PANEL_SIZE, ENDER_PANEL_SIZE, ENDER_PANEL_SIZE, ENDER_PANEL_SIZE);
		}
		if (menu.hasCraftingGrid()) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, CRAFTING_PANEL, left + BackpackMenu.CRAFTING_PANEL_LEFT, top + CRAFTING_PANEL_TOP,
					0.0F, 0.0F, CRAFTING_PANEL_WIDTH, CRAFTING_PANEL_HEIGHT, CRAFTING_PANEL_WIDTH, CRAFTING_PANEL_HEIGHT);
		}
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top, 0.0F, 0.0F, this.imageWidth, HEADER_HEIGHT, 256, 256);
		for (int row = 0; row < menu.rows(); row++) {
			graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top + HEADER_HEIGHT + row * BackpackMenu.SLOT_SIZE,
					0.0F, HEADER_HEIGHT, this.imageWidth, BackpackMenu.SLOT_SIZE, 256, 256);
		}
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top + HEADER_HEIGHT + menu.rows() * BackpackMenu.SLOT_SIZE,
				0.0F, INVENTORY_V, this.imageWidth, INVENTORY_HEIGHT, 256, 256);
	}

	/** A switched-off slot item (lantern, compass) is shown dimmed; the ender pocket shows an ender chest. */
	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractLabels(graphics, mouseX, mouseY);
		for (BackpackAttachment kind : BackpackAttachment.values()) {
			if (!menu.isOn(kind) && menu.getSlot(menu.rows() * 9 + kind.index()).hasItem()) {
				int x = BackpackMenu.ATTACHMENTS_LEFT;
				int y = BackpackMenu.ATTACHMENTS_TOP + kind.index() * BackpackMenu.SLOT_SIZE;
				graphics.fill(x, y, x + 16, y + 16, OFF_SHADE);
			}
		}
		if (menu.hasEnderPocket()) {
			graphics.item(ENDER_CHEST, ENDER_BUTTON_LEFT, ENDER_BUTTON_TOP);
			if (onEnderButton(mouseX, mouseY)) {
				graphics.fill(ENDER_BUTTON_LEFT, ENDER_BUTTON_TOP, ENDER_BUTTON_LEFT + 16, ENDER_BUTTON_TOP + 16, HOVER_SHADE);
			}
		}
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractTooltip(graphics, mouseX, mouseY);
		if (menu.hasEnderPocket() && menu.getCarried().isEmpty() && onEnderButton(mouseX, mouseY)) {
			graphics.setTooltipForNextFrame(Component.translatable("upgrade.lyph_backpack.ender_pocket.open"), mouseX, mouseY);
		}
	}

	/** The ender pocket's button: the server opens the ender chest (BackpackMenu#clickMenuButton). */
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (menu.hasEnderPocket() && event.button() == 0 && menu.getCarried().isEmpty() && onEnderButton(event.x(), event.y())) {
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			minecraft.gameMode.handleInventoryButtonClick(menu.containerId, BackpackMenu.ENDER_POCKET_BUTTON);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	private boolean onEnderButton(double mouseX, double mouseY) {
		return inside(mouseX, mouseY, leftPos + ENDER_BUTTON_LEFT - 1, topPos + ENDER_BUTTON_TOP - 1, 18, 18);
	}

	/** The side panels are part of the screen: a click there must not drop the carried item. */
	@Override
	protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
		boolean inPanel = inside(mouseX, mouseY, left + PANEL_LEFT, top + PANEL_TOP, PANEL_WIDTH, PANEL_HEIGHT)
				|| menu.hasCraftingGrid() && inside(mouseX, mouseY, left + BackpackMenu.CRAFTING_PANEL_LEFT, top + CRAFTING_PANEL_TOP,
						CRAFTING_PANEL_WIDTH, CRAFTING_PANEL_HEIGHT)
				|| menu.hasEnderPocket() && inside(mouseX, mouseY, left + PANEL_LEFT, top + ENDER_PANEL_TOP, ENDER_PANEL_SIZE, ENDER_PANEL_SIZE);
		return !inPanel && super.hasClickedOutside(mouseX, mouseY, left, top);
	}

	private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}
}
