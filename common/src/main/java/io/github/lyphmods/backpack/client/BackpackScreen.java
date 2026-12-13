package io.github.lyphmods.backpack.client;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.inventory.BackpackMenu;
import io.github.lyphmods.backpack.item.BackpackItems;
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
 * seven, SPEC.md §17), plus a small panel on its right for the specialized slots (SPEC.md §12).
 *
 * <p>With the upgrades, tabs on the left like the recipe book's: one that shows or hides the
 * crafting grid's panel beside the backpack (SPEC.md §16), remembered for the rest of the game
 * session; under the panel, two that show the backpack or the ender chest in the same window
 * (SPEC.md §18). On the left rather than on top, as the creative inventory has them: a seven-row
 * window is as tall as a small screen, and tabs on top would be cut off.
 */
public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {
	private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
	private static final Identifier PANEL = LyphBackpack.id("textures/gui/container/attachments.png");
	private static final Identifier CRAFTING_PANEL = LyphBackpack.id("textures/gui/container/crafting.png");
	private static final Identifier SIDE_TAB = Identifier.withDefaultNamespace("recipe_book/tab");
	private static final Identifier SIDE_TAB_SELECTED = Identifier.withDefaultNamespace("recipe_book/tab_selected");
	/** The chest background's title strip, then one strip per row, then the inventory part. */
	private static final int HEADER_HEIGHT = 17;
	private static final int INVENTORY_V = 126;
	private static final int INVENTORY_HEIGHT = 96;
	/** Background grey, over the rows the ender chest tab doesn't use. */
	private static final int BACKGROUND_GREY = 0xFFC6C6C6;
	private static final int LABEL_COLOR = 0xFF404040;
	/** Overlaps the chest background's right border by 3 px, so the two read as one frame. */
	private static final int PANEL_LEFT = 173;
	private static final int PANEL_TOP = BackpackMenu.GRID_TOP;
	private static final int PANEL_WIDTH = 30;
	private static final int PANEL_HEIGHT = 14 + BackpackAttachment.count() * BackpackMenu.SLOT_SIZE;
	private static final int CRAFTING_PANEL_TOP = BackpackMenu.GRID_TOP;
	private static final int CRAFTING_PANEL_WIDTH = 70;
	private static final int CRAFTING_PANEL_HEIGHT = 98;
	/** Side tabs: 35×27 sprites whose right end slides under the panel they stick out of. */
	private static final int SIDE_TAB_WIDTH = 35;
	private static final int SIDE_TAB_HEIGHT = 27;
	private static final int SIDE_TAB_OVERLAP = 4;
	private static final int SIDE_TAB_Y = BackpackMenu.GRID_TOP + 4;
	/** Backpack and ender chest tabs: under the crafting panel, one every 28 px. */
	private static final int VIEW_TAB_Y = CRAFTING_PANEL_TOP + CRAFTING_PANEL_HEIGHT + 4;
	private static final int VIEW_TAB_STEP = 28;
	/** A selected tab sticks out a little further, as in vanilla's recipe book. */
	private static final int SELECTED_SHIFT = 2;
	/** Translucent black over a switched-off slot item. */
	private static final int OFF_SHADE = 0xA0000000;
	private static final ItemStack ENDER_CHEST = new ItemStack(Items.ENDER_CHEST);
	private static final ItemStack CRAFTING_TABLE = new ItemStack(Items.CRAFTING_TABLE);

	/** Whether the player last chose to see the crafting grid, kept for the game session. */
	private static boolean craftingGridShown = true;

	public BackpackScreen(BackpackMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 114 + menu.rows() * 18);
		this.inventoryLabelY = this.imageHeight - 94;
		menu.setCraftingGridShown(craftingGridShown);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int left = leftPos;
		int top = topPos;
		if (menu.hasEnderPocket()) {
			for (int tab = BackpackMenu.BACKPACK_TAB; tab <= BackpackMenu.ENDER_TAB; tab++) {
				extractViewTab(graphics, tab);
			}
		}
		if (menu.hasCraftingGrid()) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, menu.isCraftingGridShown() ? SIDE_TAB_SELECTED : SIDE_TAB,
					left + sideTabX(), top + SIDE_TAB_Y, SIDE_TAB_WIDTH, SIDE_TAB_HEIGHT);
			graphics.item(CRAFTING_TABLE, left + sideTabX() + 9, top + SIDE_TAB_Y + 5);
		}
		graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL, left + PANEL_LEFT, top + PANEL_TOP, 0.0F, 0.0F,
				PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);
		if (menu.isCraftingGridShown()) {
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
		if (menu.isShowingEnder() && menu.rows() > BackpackMenu.ENDER_ROWS) {
			int y = top + BackpackMenu.GRID_TOP + BackpackMenu.ENDER_ROWS * BackpackMenu.SLOT_SIZE;
			graphics.fill(left + BackpackMenu.GRID_LEFT - 1, y, left + BackpackMenu.GRID_LEFT - 1 + 9 * BackpackMenu.SLOT_SIZE,
					top + BackpackMenu.GRID_TOP + menu.rows() * BackpackMenu.SLOT_SIZE, BACKGROUND_GREY);
		}
	}

	private void extractViewTab(GuiGraphicsExtractor graphics, int tab) {
		int x = leftPos - SIDE_TAB_WIDTH + SIDE_TAB_OVERLAP - (isSelected(tab) ? SELECTED_SHIFT : 0);
		int y = topPos + VIEW_TAB_Y + tab * VIEW_TAB_STEP;
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, isSelected(tab) ? SIDE_TAB_SELECTED : SIDE_TAB, x, y, SIDE_TAB_WIDTH, SIDE_TAB_HEIGHT);
		graphics.item(tab == BackpackMenu.ENDER_TAB ? ENDER_CHEST : new ItemStack(BackpackItems.backpack()), x + 9, y + 5);
	}

	/** The title follows the tab; a switched-off slot item (lantern, compass) is shown dimmed. */
	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		Component shown = menu.isShowingEnder() ? Component.translatable("container.enderchest") : this.title;
		graphics.text(this.font, shown, this.titleLabelX, this.titleLabelY, LABEL_COLOR, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, LABEL_COLOR, false);
		for (BackpackAttachment kind : BackpackAttachment.values()) {
			if (!menu.isOn(kind) && menu.getSlot(menu.rows() * 9 + kind.index()).hasItem()) {
				int x = BackpackMenu.ATTACHMENTS_LEFT;
				int y = BackpackMenu.ATTACHMENTS_TOP + kind.index() * BackpackMenu.SLOT_SIZE;
				graphics.fill(x, y, x + 16, y + 16, OFF_SHADE);
			}
		}
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractTooltip(graphics, mouseX, mouseY);
		if (!menu.getCarried().isEmpty()) {
			return;
		}
		if (menu.hasEnderPocket()) {
			if (onViewTab(BackpackMenu.BACKPACK_TAB, mouseX, mouseY)) {
				graphics.setTooltipForNextFrame(this.title, mouseX, mouseY);
			} else if (onViewTab(BackpackMenu.ENDER_TAB, mouseX, mouseY)) {
				graphics.setTooltipForNextFrame(Component.translatable("container.enderchest"), mouseX, mouseY);
			}
		}
		if (menu.hasCraftingGrid() && onSideTab(mouseX, mouseY)) {
			graphics.setTooltipForNextFrame(Component.translatable(menu.isCraftingGridShown()
					? "gui.lyph_backpack.crafting_grid.hide" : "gui.lyph_backpack.crafting_grid.show"), mouseX, mouseY);
		}
	}

	/**
	 * Tabs: the backpack and ender ones switch what the window shows (on the server too), the crafting
	 * one only shows or hides. Any mouse button works: a tab has nothing to do on a right click, and
	 * Lyphmeno's clicks came in as other buttons (2026-12-13).
	 */
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (menu.hasEnderPocket()) {
			for (int tab = BackpackMenu.BACKPACK_TAB; tab <= BackpackMenu.ENDER_TAB; tab++) {
				if (onViewTab(tab, event.x(), event.y())) {
					if (!isSelected(tab)) {
						menu.clickMenuButton(minecraft.player, tab);
						minecraft.gameMode.handleInventoryButtonClick(menu.containerId, tab);
					}
					return true;
				}
			}
		}
		if (menu.hasCraftingGrid() && onSideTab(event.x(), event.y())) {
			craftingGridShown = !menu.isCraftingGridShown();
			menu.setCraftingGridShown(craftingGridShown);
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	private boolean isSelected(int tab) {
		return menu.isShowingEnder() == (tab == BackpackMenu.ENDER_TAB);
	}

	private boolean onViewTab(int tab, double mouseX, double mouseY) {
		return inside(mouseX, mouseY, leftPos - SIDE_TAB_WIDTH + SIDE_TAB_OVERLAP, topPos + VIEW_TAB_Y + tab * VIEW_TAB_STEP,
				SIDE_TAB_WIDTH - SIDE_TAB_OVERLAP, SIDE_TAB_HEIGHT);
	}

	/** Left of the window, or left of the crafting panel when it is shown. */
	private int sideTabX() {
		return menu.isCraftingGridShown()
				? BackpackMenu.CRAFTING_PANEL_LEFT - SIDE_TAB_WIDTH + SIDE_TAB_OVERLAP - SELECTED_SHIFT
				: -SIDE_TAB_WIDTH + SIDE_TAB_OVERLAP;
	}

	private boolean onSideTab(double mouseX, double mouseY) {
		return inside(mouseX, mouseY, leftPos + sideTabX(), topPos + SIDE_TAB_Y, SIDE_TAB_WIDTH - SIDE_TAB_OVERLAP, SIDE_TAB_HEIGHT);
	}

	/** The panels and tabs are part of the screen: a click there must not drop the carried item. */
	@Override
	protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
		boolean inPanel = inside(mouseX, mouseY, left + PANEL_LEFT, top + PANEL_TOP, PANEL_WIDTH, PANEL_HEIGHT)
				|| menu.isCraftingGridShown() && inside(mouseX, mouseY, left + BackpackMenu.CRAFTING_PANEL_LEFT, top + CRAFTING_PANEL_TOP,
						CRAFTING_PANEL_WIDTH, CRAFTING_PANEL_HEIGHT)
				|| menu.hasCraftingGrid() && onSideTab(mouseX, mouseY)
				|| menu.hasEnderPocket() && (onViewTab(BackpackMenu.BACKPACK_TAB, mouseX, mouseY) || onViewTab(BackpackMenu.ENDER_TAB, mouseX, mouseY));
		return !inPanel && super.hasClickedOutside(mouseX, mouseY, left, top);
	}

	private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}
}
