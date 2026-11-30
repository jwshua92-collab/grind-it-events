package com.grindit;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the game chat lines the plugin cares about. Messages arrive with their
 * colour tags already removed. The patterns follow the in-game wording (and
 * Dink's handling of it, which is BSD-licensed: github.com/pajlads/DinkPlugin).
 */
final class ChatParser
{
	private ChatParser()
	{
	}

	/** "Your Vorkath kill count is: 1,234." and the chest/completion variants. */
	private static final Pattern KC = Pattern.compile(
		"Your (.+?)\\s(?:kill|chest|completion|harvest|success|opened)\\s?count is: ?([\\d,]+)\\b", Pattern.CASE_INSENSITIVE);
	/** "Your completed Chambers of Xeric count is: 50." */
	private static final Pattern KC_COMPLETED = Pattern.compile("Your (?:completed|subdued) (.+?) count is: ([\\d,]+)\\b");
	/** Needs the game setting "Collection log - New addition notification". */
	private static final Pattern COLLECTION = Pattern.compile("New item added to your collection log: (.+)");
	private static final Pattern PET = Pattern.compile("You (?:have a funny feeling like you|feel something weird sneaking).*");
	/** Needs the game setting "Untradeable loot notifications"; names the pet straight after the pet message. */
	private static final Pattern UNTRADEABLE = Pattern.compile("Untradeable drop: (.+)");
	/** The clan broadcast for a pet: "Name has a funny feeling like they're being followed: Vorki at 50 killcount." */
	private static final Pattern CLAN_PET = Pattern.compile(
		"(.+?) (?:has a funny feeling like .+ followed|feels something weird sneaking into .+ backpack|feels like .+ acquired something special): (.+?)(?: at (.+?))?\\.?$");

	/** "Congratulations, you've completed a hard combat task: Titan Killer (4 points)." */
	private static final Pattern COMBAT_TASK = Pattern.compile(
		"Congratulations, you've completed an? (\\w+) combat task: (.+?)(?:\\s*\\(\\d+ points?\\))?\\s*\\.?\\s*$", Pattern.CASE_INSENSITIVE);

	static final class CombatTask
	{
		final String tier;
		final String task;

		CombatTask(String tier, String task)
		{
			this.tier = tier;
			this.task = task;
		}
	}

	/** Colour markers the game puts in some messages, e.g. "@ach_comp@No time to pray" on a combat task. */
	private static final Pattern MARKER = Pattern.compile("@[^@\\s]+@");
	/**
	 * The game's text codes: "<int_0=27378271>" or "<int_p1=0>" stores a number; "<int_0:spacer>" shows it
	 * ("27,378,271") and "<switch,int_p1,he's,she's,they're>" picks a word by it.
	 */
	private static final Pattern INT_SET = Pattern.compile("<(int_p?\\d+)=(-?\\d+)>");
	private static final Pattern INT_SHOW = Pattern.compile("<(int_p?\\d+)(?::(\\w+))?>");
	private static final Pattern SWITCH = Pattern.compile("<switch,(int_p?\\d+),([^>]*)>");
	/** A clan message addressed to this player ("To talk in your clan's channel..."): not a broadcast. */
	private static final Pattern CLAN_NOTICE = Pattern.compile("\\b(?:you|your|you're|you've)\\b", Pattern.CASE_INSENSITIVE);
	/** "[Clan name] " before some clan messages. */
	private static final Pattern CLAN_PREFIX = Pattern.compile("^\\s*\\[[^\\]]{1,30}\\]\\s*");
	/** The id the game puts before combat task messages and their clan broadcasts: "CA_ID:405|". */
	private static final Pattern CA_ID = Pattern.compile("^\\s*CA_ID:\\d+\\|");

	/**
	 * Chat text as the parsers expect it, after RuneLite's Text.removeTags: without the game's
	 * "CA_ID:405|" prefix and colour markers ("@ach_comp@"), and with non-breaking spaces as plain spaces.
	 */
	static String clean(String message)
	{
		if (message == null)
		{
			return null;
		}
		String t = MARKER.matcher(message).replaceAll("").replace('\u00a0', ' ');
		return CA_ID.matcher(t).replaceFirst("").trim();
	}

	/** The tier and task from a combat task completion message, or null. */
	static CombatTask combatTask(String message)
	{
		Matcher m = COMBAT_TASK.matcher(clean(message));
		if (!m.find())
		{
			return null;
		}
		String task = stripEnd(m.group(2));
		return task.isEmpty() ? null : new CombatTask(m.group(1), task);
	}

	/**
	 * The kind of a clan broadcast, as staff pick them on the dashboard: drop, raid, pet, clog, clue,
	 * level, quest, diary, combat_task, pb, pvp, death, clan or other. The bot sorts them with the same
	 * rules (BC_TYPES in bot.py); keep the two in step. First match wins.
	 */
	private static final String[][] BROADCAST_RULES = {
		{"pet", "funny feeling|sneaking into (?:his|her|their) backpack"},
		{"raid", "special loot from a raid|found something special"},
		{"clog", "new collection log item"},
		{"clue", "clue item|clue scroll|treasure trail"},
		{"combat_task", "combat task|combat achievement"},
		{"diary", "\\bdiary\\b|\\bdiaries\\b"},
		{"quest", "\\bquest\\b"},
		{"pb", "personal best"},
		{"death", "hardcore|lost (?:his|her|their) .*status"},
		{"pvp", "has defeated|been defeated by|loot key"},
		{"drop", "received a drop|received loot"},
		{"level", "has reached "},
		{"clan", "the clan\\b|into the clan|from the clan"},
	};
	private static final Pattern[] BROADCAST_PATTERNS = new Pattern[BROADCAST_RULES.length];

	static
	{
		for (int i = 0; i < BROADCAST_RULES.length; i++)
		{
			BROADCAST_PATTERNS[i] = Pattern.compile(BROADCAST_RULES[i][1], Pattern.CASE_INSENSITIVE);
		}
	}

	static String broadcastType(String message)
	{
		String text = message.replace('\u00a0', ' ');
		for (int i = 0; i < BROADCAST_RULES.length; i++)
		{
			if (BROADCAST_PATTERNS[i].matcher(text).find())
			{
				return BROADCAST_RULES[i][0];
			}
		}
		return "other";
	}

	static final class KillCount
	{
		final String boss;
		final int count;

		KillCount(String boss, int count)
		{
			this.boss = boss;
			this.count = count;
		}
	}

	/** The boss and count from a kill count message, or null. */
	static KillCount killCount(String message)
	{
		Matcher m = KC_COMPLETED.matcher(message);
		if (!m.find())
		{
			m = KC.matcher(message);
			if (!m.find())
			{
				return null;
			}
		}
		try
		{
			return new KillCount(m.group(1).trim(), Integer.parseInt(m.group(2).replace(",", "")));
		}
		catch (NumberFormatException e)
		{
			return null;
		}
	}

	/**
	 * A big fish caught by the player or, while sailing, a crewmate: "You catch an enormous swordfish!",
	 * "Jolly Jim catches a huge halibut!", and aerial fishing's golden tench. They don't come as loot,
	 * only as these messages.
	 */
	private static final Pattern BIG_FISH = Pattern.compile(
		"^(?:You catch|.{1,40}? catches) (?:an? )?(enormous [a-z]+|huge halibut|giant blue krill|golden haddock|orangefin|purplefin|swift marlin)!$",
		Pattern.CASE_INSENSITIVE);
	/** Aerial fishing's golden tench: "The cormorant has brought you a very strange tench." or "...eat a strange tench...". */
	private static final Pattern GOLDEN_TENCH = Pattern.compile("^The cormorant (?:has brought you a very|is about to eat a) strange tench\\b.*");

	/** The item a big fish message is about ("enormous bass" → "Big bass", "huge halibut" → "Huge halibut"), or null. */
	static String bigFish(String message)
	{
		if (message == null)
		{
			return null;
		}
		if (GOLDEN_TENCH.matcher(message.trim()).matches())
		{
			return "Golden tench";
		}
		Matcher m = BIG_FISH.matcher(message.trim());
		if (!m.matches())
		{
			return null;
		}
		String fish = m.group(1).toLowerCase(Locale.ROOT);
		if (fish.startsWith("enormous "))
		{
			fish = "big " + fish.substring("enormous ".length());
		}
		return Character.toUpperCase(fish.charAt(0)) + fish.substring(1);
	}

	private static final Pattern CLUE_LOOT = Pattern.compile("^Clue Scroll \\((Beginner|Easy|Medium|Hard|Elite|Master)\\)$", Pattern.CASE_INSENSITIVE);

	/** The tier of RuneLite's clue casket loot ("Clue Scroll (Elite)" → "Elite"), or null. */
	static String clueTier(String lootName)
	{
		if (lootName == null)
		{
			return null;
		}
		Matcher m = CLUE_LOOT.matcher(lootName.trim());
		if (!m.matches())
		{
			return null;
		}
		String t = m.group(1).toLowerCase(Locale.ROOT);
		return Character.toUpperCase(t.charAt(0)) + t.substring(1);
	}

	static String collectionLog(String message)
	{
		Matcher m = COLLECTION.matcher(message);
		return m.find() ? stripEnd(m.group(1)) : null;
	}

	static boolean isPet(String message)
	{
		return PET.matcher(message).find();
	}

	static String untradeable(String message)
	{
		Matcher m = UNTRADEABLE.matcher(message);
		return m.find() ? stripEnd(m.group(1)) : null;
	}

	/** The pet name from a clan pet broadcast about this player, or null. */
	/**
	 * Fills in the game's text codes as the game client does, before RuneLite's Text.removeTags would
	 * delete them: "Voidwaker gem<int_0=27378271> (<int_0:spacer> coins)" becomes "Voidwaker gem
	 * (27,378,271 coins)", and "<int_p1=0>Name has a funny feeling like <switch,int_p1,he's,she's,they're>
	 * being followed" becomes "Name has a funny feeling like he's being followed".
	 */
	static String gameCodes(String raw)
	{
		if (raw == null || (!raw.contains("<int_") && !raw.contains("<switch,")))
		{
			return raw;
		}
		Map<String, Long> values = new HashMap<>();
		Matcher v = INT_SET.matcher(raw);
		while (v.find())
		{
			values.put(v.group(1), Long.parseLong(v.group(2)));
		}
		StringBuffer picked = new StringBuffer();
		Matcher s = SWITCH.matcher(raw);
		while (s.find())
		{
			String[] options = s.group(2).split(",", -1);
			long i = values.getOrDefault(s.group(1), (long) options.length - 1);     // not given: the last ("they're")
			s.appendReplacement(picked, Matcher.quoteReplacement(options[i >= 0 && i < options.length ? (int) i : options.length - 1]));
		}
		s.appendTail(picked);
		String t = INT_SET.matcher(picked).replaceAll("");
		StringBuffer out = new StringBuffer();
		Matcher show = INT_SHOW.matcher(t);
		while (show.find())
		{
			Long n = values.get(show.group(1));
			String text = n == null ? "" : "spacer".equalsIgnoreCase(show.group(2)) ? String.format(Locale.US, "%,d", n) : String.valueOf(n);
			show.appendReplacement(out, Matcher.quoteReplacement(text));
		}
		show.appendTail(out);
		return out.toString();
	}

	/** Whether a clan message is the game talking to this player rather than a broadcast. Broadcasts never say "you". */
	static boolean isClanNotice(String message)
	{
		return CLAN_NOTICE.matcher(message).find();
	}

	/** A clan broadcast without a "[Clan name] " prefix. */
	static String withoutClanPrefix(String message)
	{
		return CLAN_PREFIX.matcher(message).replaceFirst("");
	}

	static String clanPet(String message, String playerName)
	{
		if (playerName == null)
		{
			return null;
		}
		Matcher m = CLAN_PET.matcher(withoutClanPrefix(message).trim());
		if (!m.find())
		{
			return null;
		}
		return sameName(m.group(1), playerName) ? stripEnd(m.group(2)) : null;
	}

	/** Whether a kill count message's boss is the loot's source ("Vorkath", "Chambers of Xeric", ...). */
	static boolean sameSource(String kcBoss, String lootSource)
	{
		String a = ItemList.norm(kcBoss, false);
		String b = ItemList.norm(lootSource, false);
		return !a.isEmpty() && !b.isEmpty() && (a.equals(b) || a.startsWith(b) || b.startsWith(a));
	}

	/** RSNs: case, and spaces vs. the non-breaking spaces and underscores the game uses, don't matter. */
	static boolean sameName(String a, String b)
	{
		return key(a).equals(key(b));
	}

	private static String key(String s)
	{
		return s == null ? "" : s.replace(' ', ' ').replace('_', ' ').replace('-', ' ')
			.replaceAll("\\s+", " ").trim().toLowerCase();
	}

	private static String stripEnd(String s)
	{
		String t = s.trim();
		while (t.endsWith(".") || t.endsWith("!"))
		{
			t = t.substring(0, t.length() - 1).trim();
		}
		return t;
	}
}
