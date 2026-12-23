package com.shortestpathherbrun;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import net.runelite.client.ui.overlay.components.LayoutableRenderableEntity;

/** A button on the overlay. */
class OverlayButton implements LayoutableRenderableEntity
{
	private static final int HEIGHT = 20;
	private static final int GAP = 4;
	private static final Color BORDER = new Color(30, 20, 16);

	private final String text;
	private final Color fill;
	private final Color hoverFill;
	private final Runnable action;
	private final Rectangle bounds = new Rectangle();
	/** Where it can be clicked, relative to the overlay, or null when it isn't shown. */
	private volatile Rectangle clickArea;
	private boolean hovered;

	/** @param action what a click does. It's run on the mouse's thread. */
	OverlayButton(String text, Color fill, Color hoverFill, Runnable action)
	{
		this.text = text;
		this.fill = fill;
		this.hoverFill = hoverFill;
		this.action = action;
	}

	void click()
	{
		action.run();
	}

	void setHovered(boolean hovered)
	{
		this.hovered = hovered;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final int y = bounds.y + GAP;
		bounds.height = HEIGHT + GAP;
		graphics.setColor(hovered ? hoverFill : fill);
		graphics.fillRect(bounds.x, y, bounds.width, HEIGHT);
		graphics.setColor(BORDER);
		graphics.drawRect(bounds.x, y, bounds.width - 1, HEIGHT - 1);

		final FontMetrics metrics = graphics.getFontMetrics();
		final int textX = bounds.x + (bounds.width - metrics.stringWidth(text)) / 2;
		final int textY = y + (HEIGHT - metrics.getHeight()) / 2 + metrics.getAscent();
		graphics.setColor(Color.BLACK);
		graphics.drawString(text, textX + 1, textY + 1);
		graphics.setColor(Color.WHITE);
		graphics.drawString(text, textX, textY);
		clickArea = new Rectangle(bounds.x, y, bounds.width, HEIGHT);
		return new Dimension(bounds.width, bounds.height);
	}

	/** Whether a point, relative to the overlay, is on the button. */
	boolean contains(int x, int y)
	{
		final Rectangle area = clickArea;
		return area != null && area.contains(x, y);
	}

	void hide()
	{
		clickArea = null;
	}

	@Override
	public Rectangle getBounds()
	{
		return bounds;
	}

	@Override
	public void setPreferredLocation(Point position)
	{
		bounds.setLocation(position);
	}

	@Override
	public void setPreferredSize(Dimension dimension)
	{
		bounds.width = dimension.width;
	}
}
