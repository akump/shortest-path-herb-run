package com.shortestpathherbrun;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class ShortestPathHerbRunPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(ShortestPathHerbRunPlugin.class);
		RuneLite.main(args);
	}
}
