package com.shortestpathherbrun;

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** Outlines Fertile Soil in the spellbook when it's time for compost and there's none in the inventory. */
class SpellHighlightOverlay extends Overlay
{
	private final Client client;
	private final ShortestPathHerbRunPlugin plugin;

	@Inject
	SpellHighlightOverlay(Client client, ShortestPathHerbRunPlugin plugin)
	{
		super(plugin);
		this.client = client;
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final HerbRun run = plugin.getRun();
		final PatchStep step = run == null ? null : run.getStep();
		if (step == null || !step.usesCompost() || Compost.isCarried(client))
		{
			return null;
		}
		final Widget spell = client.getWidget(InterfaceID.MagicSpellbook.FERTILE_SOIL);
		if (spell != null && !spell.isHidden())
		{
			graphics.setColor(ItemHighlightOverlay.COLOR);
			graphics.draw(spell.getBounds());
		}
		return null;
	}
}
