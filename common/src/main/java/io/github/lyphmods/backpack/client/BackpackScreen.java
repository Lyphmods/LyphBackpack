package io.github.lyphmods.backpack.client;

import io.github.lyphmods.backpack.LyphBackpack;
import io.github.lyphmods.backpack.attachment.BackpackAttachment;
import io.github.lyphmods.backpack.inventory.BackpackMenu;
import io.github.lyphmods.backpack.inventory.BackpackStorage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * The backpack screen. Provisional look until the final design (ROADMAP.md, step 8): the vanilla
 * chest background, drawn the way {@code ContainerScreen} draws it, plus a small panel on its right
 * for the specialized slots (SPEC.md §12).
 */
public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {
	private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
	private static final Identifier PANEL = LyphBackpack.id("textures/gui/container/attachments.png");
	private static final int GRID_HEIGHT = BackpackStorage.ROWS * 18 + 17;
	/** Overlaps the chest background's right border by 3 px, so the two read as one frame. */
	private static final int PANEL_LEFT = 173;
	private static final int PANEL_TOP = BackpackMenu.GRID_TOP;
	private static final int PANEL_WIDTH = 30;
	private static final int PANEL_HEIGHT = 14 + BackpackAttachment.count() * BackpackMenu.SLOT_SIZE;
	private static final int LANTERN_SLOT = BackpackStorage.SIZE + BackpackAttachment.LANTERN.index();
	/** Translucent black over a switched-off lantern. */
	private static final int UNLIT_SHADE = 0xA0000000;

	public BackpackScreen(BackpackMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 114 + BackpackStorage.ROWS * 18);
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int left = (this.width - this.imageWidth) / 2;
		int top = (this.height - this.imageHeight) / 2;
		graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL, left + PANEL_LEFT, top + PANEL_TOP, 0.0F, 0.0F,
				PANEL_WIDTH, PANEL_HEIGHT, PANEL_WIDTH, PANEL_HEIGHT);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top, 0.0F, 0.0F, this.imageWidth, GRID_HEIGHT, 256, 256);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top + GRID_HEIGHT, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
	}

	/** A switched-off lantern is shown dimmed in its slot. */
	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractLabels(graphics, mouseX, mouseY);
		if (!menu.isLanternLit() && menu.getSlot(LANTERN_SLOT).hasItem()) {
			int x = BackpackMenu.ATTACHMENTS_LEFT;
			int y = BackpackMenu.ATTACHMENTS_TOP + BackpackAttachment.LANTERN.index() * BackpackMenu.SLOT_SIZE;
			graphics.fill(x, y, x + 16, y + 16, UNLIT_SHADE);
		}
	}

	/** The side panel is part of the screen: a click there must not drop the carried item. */
	@Override
	protected boolean hasClickedOutside(double mouseX, double mouseY, int left, int top) {
		boolean inPanel = mouseX >= left + PANEL_LEFT && mouseX < left + PANEL_LEFT + PANEL_WIDTH
				&& mouseY >= top + PANEL_TOP && mouseY < top + PANEL_TOP + PANEL_HEIGHT;
		return !inPanel && super.hasClickedOutside(mouseX, mouseY, left, top);
	}
}
