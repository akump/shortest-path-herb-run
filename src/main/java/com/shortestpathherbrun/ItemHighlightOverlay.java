package com.shortestpathherbrun;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/** Outlines the compost and the seeds in the inventory when it's time to use them. */
class ItemHighlightOverlay extends WidgetItemOverlay
{
	static final Color COLOR = Color.CYAN;

	private final Client client;
	private final ItemManager itemManager;
	private final ShortestPathHerbRunPlugin plugin;

	@Inject
	ItemHighlightOverlay(Client client, ItemManager itemManager, ShortestPathHerbRunPlugin plugin)
	{
		this.client = client;
		this.itemManager = itemManager;
		this.plugin = plugin;
		showOnInterfaces(InterfaceID.INVENTORY);
	}

	@Override
	public void renderItemOverlay(Graphics2D graphics, int itemId, WidgetItem widgetItem)
	{
		final HerbRun run = plugin.getRun();
		final PatchStep step = run == null ? null : run.getStep();
		if (step == null || !isUsedFor(step, itemId))
		{
			return;
		}
		final Rectangle bounds = widgetItem.getCanvasBounds();
		graphics.drawImage(itemManager.getItemOutline(itemId, widgetItem.getQuantity(), COLOR), bounds.x, bounds.y, null);
	}

	private boolean isUsedFor(PatchStep step, int itemId)
	{
		return step.usesCompost() && Compost.ITEMS.contains(itemId)
			|| step.usesSeeds() && HerbSeeds.isSource(itemId, HerbSeeds.items(client, InventoryID.INV));
	}
}
