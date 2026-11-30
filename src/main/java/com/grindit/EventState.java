package com.grindit;

import java.util.Collections;
import java.util.List;

/** What the site says to watch for: GET /api/plugin/state. Filled in by Gson. */
final class EventState
{
	static final EventState NONE = new EventState();

	String player;
	Event event;
	List<String> items;
	/** Combat task names a live bonus wants (from 0.2.0). */
	List<String> tasks;
	/** The clan whose broadcasts may be shared. */
	String clan;
	/** Set while an Unluckfest is running (from 0.2.2): send every clue casket opened. */
	Clues clues;
	/** The kinds of broadcast staff want shared (null: all). See ChatParser.broadcastType. */
	List<String> broadcastTypes;
	String password;
	String message;
	int refreshMinutes;
	/** What's happened since the plugin last asked (from 0.2.0), and what to ask from next time. */
	List<News> news;
	long newsCursor;

	static final class News
	{
		String id;
		String kind;            // "mine": the player's own drops and bonuses; "team": teammates and tiles
		String text;
	}

	List<News> newsItems()
	{
		return news == null ? Collections.emptyList() : news;
	}

	static final class Clues
	{
		int eventId;
		String name;
	}

	boolean wantsClues()
	{
		return clues != null;
	}

	static final class Event
	{
		int id;
		String name;
		String mode;
		String team;
	}

	List<String> itemNames()
	{
		return items == null ? Collections.emptyList() : items;
	}

	List<String> taskNames()
	{
		return tasks == null ? Collections.emptyList() : tasks;
	}

	boolean hasPassword()
	{
		return password != null && !password.trim().isEmpty();
	}

	String eventName()
	{
		return event == null ? null : event.name;
	}
}
