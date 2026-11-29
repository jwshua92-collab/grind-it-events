package com.grindit;

import java.util.Set;
import net.runelite.api.gameval.NpcID;

/**
 * NPCs whose loot RuneLite reports in other ways than NpcLootReceived (the same lists as the
 * Dink plugin, which has tracked these down over time).
 */
final class LootSources
{
	private LootSources()
	{
	}

	/** NPC ids from here up use ServerNpcLoot instead of NpcLootReceived. */
	static final int SERVER_LOOT_NPC_ID_THRESHOLD = 15000;

	/** Older NPCs that also use ServerNpcLoot. */
	static final Set<Integer> SERVER_LOOT_NPC_IDS = Set.of(
		NpcID.YAMA,
		NpcID.HESPORI,
		NpcID.SAILING_BULL_SHARK_DEAD,
		NpcID.SAILING_HAMMERHEAD_SHARK_DEAD,
		NpcID.SAILING_TIGER_SHARK_DEAD,
		NpcID.SAILING_GREAT_WHITE_SHARK_DEAD,
		NpcID.SAILING_NARWHAL_DEAD,
		NpcID.SAILING_ORCA_DEAD,
		NpcID.SAILING_PYGMY_KRAKEN_DEAD,
		NpcID.SAILING_SPINED_KRAKEN_DEAD,
		NpcID.SAILING_ARMOURED_KRAKEN_DEAD,
		NpcID.SAILING_VAMPYRE_KRAKEN_DEAD,
		NpcID.SAILING_EAGLE_RAY_DEAD,
		NpcID.SAILING_BUTTERFLY_RAY_DEAD,
		NpcID.SAILING_STINGRAY_DEAD,
		NpcID.SAILING_MANTA_RAY_DEAD,
		NpcID.SAILING_OSPREY_DEAD,
		NpcID.SAILING_ALBATROSS_DEAD,
		NpcID.SAILING_FRIGATEBIRD_DEAD,
		NpcID.SAILING_TERN_DEAD,
		NpcID.SAILING_SEA_MOGRE_DEAD,
		NpcID.SAILING_DOLPHIN_DEAD,
		NpcID.SAILING_VEILED_KRAKEN_DEAD,
		NpcID.MAGGOT_KING,
		NpcID.MAGGOT_KING_CORPSE,
		16305, 16306, 16307, 16308, 16309, 16310, 16311, 16312, 16313, 16314, 16315 // Mad Angel
	);

	/** NPCs whose loot comes as LootReceived (type NPC) rather than NpcLootReceived. */
	static final Set<Integer> SPECIAL_LOOT_NPC_IDS = Set.of(
		NpcID.WHISPERER, NpcID.WHISPERER_MELEE, NpcID.WHISPERER_QUEST, NpcID.WHISPERER_MELEE_QUEST,
		NpcID.ARAXXOR, NpcID.ARAXXOR_DEAD, NpcID.RT_FIRE_QUEEN_INACTIVE, NpcID.RT_ICE_KING_INACTIVE
	);
	static final Set<String> SPECIAL_LOOT_NPC_NAMES = Set.of("The Whisperer", "Araxxor",
		"Branda the Fire Queen", "Eldric the Ice King", "Crystalline Hunllef", "Corrupted Hunllef");

	/** Whether NpcLootReceived for this NPC should be left to one of the other events. */
	static boolean reportedElsewhere(int npcId)
	{
		return npcId >= SERVER_LOOT_NPC_ID_THRESHOLD || SERVER_LOOT_NPC_IDS.contains(npcId) || SPECIAL_LOOT_NPC_IDS.contains(npcId);
	}

	/** Whether ServerNpcLoot is the event to use for this NPC. */
	static boolean usesServerLoot(int npcId, String name)
	{
		return npcId >= SERVER_LOOT_NPC_ID_THRESHOLD || SERVER_LOOT_NPC_IDS.contains(npcId)
			|| (name != null && name.startsWith("Hallowed Sepulchre"));
	}

	/** The name to report for a LootReceived NPC source: the Gauntlet bosses by their minigame. */
	static String source(String name)
	{
		if ("Crystalline Hunllef".equals(name))
		{
			return "The Gauntlet";
		}
		if ("Corrupted Hunllef".equals(name))
		{
			return "Corrupted Gauntlet";
		}
		return name;
	}
}
