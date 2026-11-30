package com.grindit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class ChatParserTest
{
	@Test
	public void killCounts()
	{
		ChatParser.KillCount kc = ChatParser.killCount("Your Vorkath kill count is: 1,234.");
		assertEquals("Vorkath", kc.boss);
		assertEquals(1234, kc.count);
		kc = ChatParser.killCount("Your completed Chambers of Xeric count is: 50.");
		assertEquals("Chambers of Xeric", kc.boss);
		assertEquals(50, kc.count);
		kc = ChatParser.killCount("Your Barrows chest count is: 7.");
		assertEquals("Barrows", kc.boss);
		assertEquals(7, kc.count);
		kc = ChatParser.killCount("Your Alchemical Hydra kill count is: 3.");
		assertEquals("Alchemical Hydra", kc.boss);
		assertNull(ChatParser.killCount("Fight duration: 1:23.40. Personal best: 1:10.00"));
	}

	@Test
	public void collectionLogAndPets()
	{
		assertEquals("Draconic visage", ChatParser.collectionLog("New item added to your collection log: Draconic visage"));
		assertNull(ChatParser.collectionLog("Valuable drop: Draconic visage (2,500,000 coins)"));
		assertTrue(ChatParser.isPet("You have a funny feeling like you're being followed."));
		assertTrue(ChatParser.isPet("You feel something weird sneaking into your backpack."));
		assertTrue(ChatParser.isPet("You have a funny feeling like you would have been followed..."));
		assertFalse(ChatParser.isPet("You feel a funny feeling."));
		assertEquals("Vorki", ChatParser.untradeable("Untradeable drop: Vorki"));
	}

	@Test
	public void clanPetBroadcasts()
	{
		String msg = "Blood Buck has a funny feeling like he's being followed: Vorki at 50 killcount.";
		assertEquals("Vorki", ChatParser.clanPet(msg, "Blood Buck"));
		assertNull(ChatParser.clanPet(msg, "Someone Else"));
		assertEquals("Pet snakeling", ChatParser.clanPet(
			"blood buck feels something weird sneaking into her backpack: Pet snakeling.", "Blood Buck"));
	}

	@Test
	public void sources()
	{
		assertTrue(ChatParser.sameSource("Vorkath", "Vorkath"));
		assertTrue(ChatParser.sameSource("Chambers of Xeric", "Chambers of Xeric"));
		assertTrue(ChatParser.sameSource("Tombs of Amascut: Expert Mode", "Tombs of Amascut"));
		assertTrue(ChatParser.sameSource("Theatre of Blood", "Theatre of Blood: Hard Mode"));
		assertFalse(ChatParser.sameSource("Vorkath", "Zulrah"));
		assertFalse(ChatParser.sameSource("Vorkath", null));
	}

	@Test
	public void combatTasks()
	{
		ChatParser.CombatTask t = ChatParser.combatTask("Congratulations, you've completed a hard combat task: Titan Killer (4 points).");
		assertEquals("hard", t.tier);
		assertEquals("Titan Killer", t.task);
		t = ChatParser.combatTask("Congratulations, you've completed an elite combat task: No time to pray.");
		assertEquals("elite", t.tier);
		assertEquals("No time to pray", t.task);
		t = ChatParser.combatTask("Congratulations, you've completed a grandmaster combat task: Perfect Phantom (6 points)");
		assertEquals("Perfect Phantom", t.task);
		assertNull(ChatParser.combatTask("Congratulations, you've completed a hard task in the Kandarin area."));
	}

	@Test
	public void broadcastTypes()
	{
		assertEquals("drop", ChatParser.broadcastType("Gr0nal received a drop: Ice element staff crown (3,140,509 coins) from Eldric the Ice King."));
		assertEquals("raid", ChatParser.broadcastType("Blood Buck received special loot from a raid: Twisted bow."));
		assertEquals("raid", ChatParser.broadcastType("Blood Buck found something special: Tumeken's shadow (uncharged)"));
		assertEquals("pet", ChatParser.broadcastType("ShinyJohnny has a funny feeling like he's being followed: Bran at 120 killcount."));
		assertEquals("pet", ChatParser.broadcastType("Penny feels something weird sneaking into her backpack: Heron at 5,000,000 XP."));
		assertEquals("clog", ChatParser.broadcastType("The Pillar received a new collection log item: Dragon pickaxe (101/1567)"));
		assertEquals("clue", ChatParser.broadcastType("Wally received a clue item: Ranger boots (61,000 coins) from a hard clue."));
		assertEquals("level", ChatParser.broadcastType("Spex has reached Woodcutting level 99."));
		assertEquals("level", ChatParser.broadcastType("Spex has reached a total level of 2000."));
		assertEquals("level", ChatParser.broadcastType("Spex has reached combat level 126."));
		assertEquals("quest", ChatParser.broadcastType("Gnome Guy has completed a quest: Dragon Slayer II"));
		assertEquals("diary", ChatParser.broadcastType("Gnome Guy has completed the Elite Ardougne diary."));
		assertEquals("combat_task", ChatParser.broadcastType("ShinyJohnny has completed a hard combat task: Titan Killer."));
		assertEquals("combat_task", ChatParser.broadcastType("ShinyJohnny has unlocked the elite tier of rewards from Combat Achievements!"));
		assertEquals("pb", ChatParser.broadcastType("The Pillar has achieved a new Vorkath personal best: 1:05.40"));
		assertEquals("pvp", ChatParser.broadcastType("PkerMan has defeated Victim and received (1,234,567 coins) worth of loot!"));
		assertEquals("pvp", ChatParser.broadcastType("PkerMan has opened a loot key worth 2,000,000 coins!"));
		assertEquals("death", ChatParser.broadcastType("Hcim Guy has died and lost their Hardcore Ironman status."));
		assertEquals("clan", ChatParser.broadcastType("New Guy has been invited into the clan by The Pillar."));
		assertEquals("clan", ChatParser.broadcastType("Old Guy has left the clan."));
		assertEquals("other", ChatParser.broadcastType("Someone has been personally thanked by the Queen."));
	}

	@Test
	public void combatTaskAsTheGameSendsIt()
	{
		// the message as the game sends it (from a client log), once RuneLite has removed the tags
		ChatParser.CombatTask t = ChatParser.combatTask(ChatParser.clean(
			"CA_ID:596|Congratulations, you've completed an elite combat task: @ach_comp@No time to pray (4 points)."));
		assertEquals("elite", t.tier);
		assertEquals("No time to pray", t.task);
	}

	@Test
	public void combatTaskWithNonBreakingSpaces()
	{
		// the game uses non-breaking spaces in some messages
		ChatParser.CombatTask t = ChatParser.combatTask("Congratulations, you've completed an elite combat task: No time to pray (4\u00a0points).");
		assertEquals("elite", t.tier);
		assertEquals("No time to pray", t.task);
		t = ChatParser.combatTask(ChatParser.clean("Congratulations, you've\u00a0completed an\u00a0elite combat task: No\u00a0time to pray (4\u00a0points)."));
		assertEquals("No time to pray", t.task);
	}

	@Test
	public void cleanDropsTheCombatTaskIdFromClanBroadcasts()
	{
		assertEquals("Chiester 45 has completed a grandmaster combat task: Phosani's Speedrunner.",
			ChatParser.clean("CA_ID:405|Chiester 45 has completed a grandmaster combat task: Phosani's Speedrunner."));
		assertEquals("combat_task", ChatParser.broadcastType(ChatParser.clean("CA_ID:405|Chiester 45 has completed a grandmaster combat task: Phosani's Speedrunner.")));
	}

	@Test
	public void clanNoticesAndPrefixes()
	{
		assertTrue(ChatParser.isClanNotice("To talk in your clan's channel, start each line of chat with // or /c."));
		assertFalse(ChatParser.isClanNotice("Sanevin received a new collection log item: Zombie gloves (20/1738)"));
		assertFalse(ChatParser.isClanNotice("Chiester 45 has completed a grandmaster combat task: Phosani's Speedrunner."));
		assertEquals("Penny has a funny feeling like she's being followed: Heron at 5,000,000 XP.",
			ChatParser.withoutClanPrefix("[Grind It] Penny has a funny feeling like she's being followed: Heron at 5,000,000 XP."));
		assertEquals("Rocky", ChatParser.clanPet("[Dankermen] pajdank has a funny feeling like he's being followed: Rocky at 5,850,317 XP.", "pajdank"));
	}

	@Test
	public void pronounCodes()
	{
		String raw = "<int_p1=0>N0CTIS LUCIS has a funny feeling like <switch,int_p1,he's,she's,they're> being followed: Soup at 9,369,315 XP.";
		assertEquals("N0CTIS LUCIS has a funny feeling like he's being followed: Soup at 9,369,315 XP.", ChatParser.gameCodes(raw));
		assertEquals("N0CTIS LUCIS has a funny feeling like she's being followed: Soup at 9,369,315 XP.", ChatParser.gameCodes(raw.replace("int_p1=0", "int_p1=1")));
		assertEquals("N0CTIS LUCIS has a funny feeling like they're being followed: Soup at 9,369,315 XP.", ChatParser.gameCodes(raw.replace("<int_p1=0>", "")));
		assertEquals("Soup", ChatParser.clanPet(ChatParser.gameCodes(raw), "N0CTIS LUCIS"));
		assertEquals("no codes here", ChatParser.gameCodes("no codes here"));
	}

	@Test
	public void valueCodes()
	{
		assertEquals("Rats Sass received a drop: Voidwaker gem (27,378,271 coins) from Venenatis.",
			ChatParser.gameCodes("Rats Sass received a drop: Voidwaker gem<int_0=27378271> (<int_0:spacer> coins) from Venenatis."));
		assertEquals("Duumb received special loot from a raid: Lightbearer (3,181,690 coins).",
			ChatParser.gameCodes("Duumb received special loot from a raid: Lightbearer<int_0=3181690> (<int_0:spacer> coins)."));
		assertEquals(" Nuggy Buns has reached 20,000,000 XP in Attack.",
			ChatParser.gameCodes(" <int_0=20000000>Nuggy Buns has reached <int_0:spacer> XP in Attack."));
	}

	@Test
	public void clueTier()
	{
		assertEquals("Elite", ChatParser.clueTier("Clue Scroll (Elite)"));
		assertEquals("Beginner", ChatParser.clueTier("Clue Scroll (Beginner)"));
		assertEquals("Master", ChatParser.clueTier("clue scroll (master)"));
		assertNull(ChatParser.clueTier("Reward pool (Tempoross)"));
		assertNull(ChatParser.clueTier("Clue Scroll (Grandmaster)"));
		assertNull(ChatParser.clueTier("Barrows"));
		assertNull(ChatParser.clueTier(null));
	}

	@Test
	public void bigFish()
	{
		assertEquals("Big swordfish", ChatParser.bigFish("You catch an enormous swordfish!"));
		assertEquals("Big bass", ChatParser.bigFish("You catch an enormous bass!"));
		assertEquals("Big shark", ChatParser.bigFish("You catch an enormous shark!"));
		assertEquals("Huge halibut", ChatParser.bigFish("You catch a huge halibut!"));
		assertEquals("Huge halibut", ChatParser.bigFish("Jolly Jim catches a huge halibut!"));
		assertEquals("Swift marlin", ChatParser.bigFish("Cabin Boy Jenkins catches a swift marlin!"));
		assertEquals("Purplefin", ChatParser.bigFish("You catch a purplefin!"));
		assertEquals("Giant blue krill", ChatParser.bigFish("You catch a giant blue krill!"));
		assertEquals("Golden haddock", ChatParser.bigFish("Jolly Jim catches a golden haddock!"));
		assertEquals("Golden tench", ChatParser.bigFish("The cormorant has brought you a very strange tench."));
		assertEquals("Golden tench", ChatParser.bigFish("The cormorant is about to eat a strange tench before you quickly yank it out of its mouth."));
		assertNull(ChatParser.bigFish("The cormorant has brought you a tench."));
		assertNull(ChatParser.bigFish("You catch a raw swordfish."));
		assertNull(ChatParser.bigFish("You catch 3 marlin!"));
		assertNull(ChatParser.bigFish("Jolly Jim catches 2 marlin!"));
		assertNull(ChatParser.bigFish("You catch a haddock!"));
	}
}
