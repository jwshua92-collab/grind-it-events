package com.grindit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import net.runelite.api.gameval.NpcID;
import org.junit.Test;

public class LootSourcesTest
{
	@Test
	public void newerNpcsUseServerLoot()
	{
		assertTrue(LootSources.usesServerLoot(15000, "Some new boss"));
		assertTrue(LootSources.reportedElsewhere(15000));
		assertTrue(LootSources.usesServerLoot(NpcID.YAMA, "Yama"));
		assertTrue(LootSources.usesServerLoot(1234, "Hallowed Sepulchre (Floor 5)"));
		assertFalse(LootSources.usesServerLoot(2042, "Zulrah"));
		assertFalse(LootSources.reportedElsewhere(2042));
	}

	@Test
	public void specialBossesComeAsLootReceived()
	{
		assertTrue(LootSources.reportedElsewhere(NpcID.WHISPERER));
		assertTrue(LootSources.reportedElsewhere(NpcID.ARAXXOR));
		assertTrue(LootSources.SPECIAL_LOOT_NPC_NAMES.contains("The Whisperer"));
		assertTrue(LootSources.SPECIAL_LOOT_NPC_NAMES.contains("Branda the Fire Queen"));
		assertFalse(LootSources.usesServerLoot(NpcID.WHISPERER, "The Whisperer"));
	}

	@Test
	public void gauntletBossesAreReportedAsTheMinigame()
	{
		assertEquals("The Gauntlet", LootSources.source("Crystalline Hunllef"));
		assertEquals("Corrupted Gauntlet", LootSources.source("Corrupted Hunllef"));
		assertEquals("The Whisperer", LootSources.source("The Whisperer"));
	}
}
