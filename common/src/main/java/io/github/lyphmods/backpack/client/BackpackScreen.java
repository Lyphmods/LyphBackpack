package io.github.lyphmods.backpack.client;

import io.github.lyphmods.backpack.inventory.BackpackMenu;
import io.github.lyphmods.backpack.inventory.BackpackStorage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * The backpack screen. Provisional look: the vanilla chest background, drawn the way
 * {@code ContainerScreen} draws it, until the final design (ROADMAP.md, step 8).
 */
public class BackpackScreen extends AbstractContainerScreen<BackpackMenu> {
	private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
	private static final int GRID_HEIGHT = BackpackStorage.ROWS * 18 + 17;

	public BackpackScreen(BackpackMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, 176, 114 + BackpackStorage.ROWS * 18);
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int left = (this.width - this.imageWidth) / 2;
		int top = (this.height - this.imageHeight) / 2;
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top, 0.0F, 0.0F, this.imageWidth, GRID_HEIGHT, 256, 256);
		graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, left, top + GRID_HEIGHT, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
	}
}
