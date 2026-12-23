package com.shortestpathherbrun;

import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.util.Text;

/** Whether you're typing in the game, so that a hotkey that is also a character, such as Shift+H, leaves it be. */
class GameTyping
{
	/** What the core Key Remapping plugin shows in the chatbox while it keeps typing out of the chat. */
	static final String PRESS_ENTER_TO_CHAT = "Press Enter to Chat...";

	private final Client client;
	private final ConfigManager configManager;

	@Inject
	GameTyping(Client client, ConfigManager configManager)
	{
		this.client = client;
		this.configManager = configManager;
	}

	/**
	 * Whether an input box is open, or a chat message has been started. The chat always takes keys, so an empty line
	 * only counts with Key Remapping on, once Enter has been pressed to chat.
	 */
	boolean isTyping()
	{
		if (client.getFocusedInputFieldWidget() != null || client.getVarcIntValue(VarClientID.MESLAYERMODE) != 0)
		{
			return true;
		}
		final String message = client.getVarcStrValue(VarClientID.CHATINPUT);
		if (message != null && !message.isEmpty())
		{
			return true;
		}
		if (!"true".equals(configManager.getConfiguration("runelite", "keyremappingplugin")))
		{
			return false;
		}
		final Widget line = client.getWidget(InterfaceID.Chatbox.INPUT);
		return line != null && !Text.removeTags(line.getText()).endsWith(PRESS_ENTER_TO_CHAT);
	}
}
