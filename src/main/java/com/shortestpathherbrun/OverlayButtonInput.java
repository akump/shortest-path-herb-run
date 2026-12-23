package com.shortestpathherbrun;

import java.awt.event.MouseEvent;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.client.input.MouseAdapter;

/** Clicks on the overlay's buttons. They're kept from the game, so you don't also walk to what's behind them. */
class OverlayButtonInput extends MouseAdapter
{
	private final Client client;
	private final HerbRunOverlay overlay;
	/** Whether a button is being clicked, from the press until the click ends. */
	private boolean pressed;

	@Inject
	OverlayButtonInput(Client client, HerbRunOverlay overlay)
	{
		this.client = client;
		this.overlay = overlay;
	}

	@Override
	public MouseEvent mousePressed(MouseEvent e)
	{
		// Alt is for moving overlays, and the game's right-click menu can be open over a button
		final OverlayButton button = SwingUtilities.isLeftMouseButton(e) && !e.isAltDown()
			&& client.getGameState() == GameState.LOGGED_IN && !client.isMenuOpen() ? overlay.buttonAt(e.getPoint()) : null;
		pressed = button != null;
		if (pressed)
		{
			e.consume();
			button.click();
		}
		return e;
	}

	@Override
	public MouseEvent mouseReleased(MouseEvent e)
	{
		if (pressed)
		{
			e.consume();
		}
		return e;
	}

	@Override
	public MouseEvent mouseClicked(MouseEvent e)
	{
		if (pressed)
		{
			pressed = false;
			e.consume();
		}
		return e;
	}
}
