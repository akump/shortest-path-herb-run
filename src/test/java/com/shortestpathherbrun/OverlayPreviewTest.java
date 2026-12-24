package com.shortestpathherbrun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.ui.FontManager;
import org.junit.Test;

/** Draws the overlay, also to build/overlay.png to look at. */
public class OverlayPreviewTest
{
	@Test
	public void buttonsCanBeClickedWhereTheyAreDrawn() throws Exception
	{
		final HerbRun run = new HerbRun(Set.of(HerbPatch.MORYTANIA, HerbPatch.WEISS, HerbPatch.HOSIDIUS),
			patch -> TravelMethods.Morytania.ECTOPHIAL);
		final WorldPoint landing = new WorldPoint(3660, 3522, 0);
		run.travelTo(HerbPatch.MORYTANIA, landing, Set.of(landing));

		final List<String> clicks = new ArrayList<>();
		// Without herb seeds or compost, for the warnings
		final ItemContainer inventory = (ItemContainer) Proxy.newProxyInstance(ItemContainer.class.getClassLoader(),
			new Class<?>[]{ItemContainer.class}, (proxy, method, args) -> new Item[0]);
		final Client client = (Client) Proxy.newProxyInstance(Client.class.getClassLoader(), new Class<?>[]{Client.class},
			(proxy, method, args) -> method.getName().equals("getItemContainer") && (int) args[0] == InventoryID.INV
				? inventory : method.getReturnType() == int.class ? 0 : null);
		final HerbRunOverlay overlay = new HerbRunOverlay(client, new ShortestPathHerbRunPlugin()
		{
			@Override
			HerbRun getRun()
			{
				return run;
			}

			@Override
			boolean finishesPatches()
			{
				return true;
			}

			@Override
			void skip()
			{
				clicks.add("skip");
			}

			@Override
			void cancel()
			{
				clicks.add("cancel");
			}
		});

		final BufferedImage image = new BufferedImage(480, 498, BufferedImage.TYPE_INT_RGB);
		final Graphics2D graphics = image.createGraphics();
		graphics.setColor(new java.awt.Color(74, 92, 48));
		graphics.fillRect(0, 0, 480, 498);
		graphics.scale(3, 3);
		graphics.translate(15, 8);
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
		graphics.setFont(FontManager.getRunescapeFont());
		// A panel takes its size from the frame before
		overlay.render(graphics);
		final Dimension size = overlay.render(graphics);
		graphics.dispose();
		new File("build").mkdirs();
		ImageIO.write(image, "png", new File("build/overlay.png"));

		overlay.getBounds().setBounds(100, 50, size.width, size.height);
		final int middle = 100 + size.width / 2;
		final int bottom = 50 + size.height;
		assertNull("title", overlay.buttonAt(new Point(middle, 60)));
		assertNull("not moved to where the overlay is", overlay.buttonAt(new Point(size.width / 2, size.height - 12)));
		overlay.buttonAt(new Point(middle, bottom - 36)).click();
		assertEquals(List.of("skip"), clicks);
		overlay.buttonAt(new Point(middle, bottom - 12)).click();
		assertEquals(List.of("skip", "cancel"), clicks);
		overlay.hide();
		assertNull(overlay.buttonAt(new Point(middle, bottom - 12)));
	}
}
