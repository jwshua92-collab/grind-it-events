package com.grindit;

/** The site's answer to a drop: POST /api/plugin/drop. Filled in by Gson. */
final class DropResult
{
	boolean ok;
	int submitted;
	int approved;
	String text;
	/** Nothing was sent and nothing needs doing (the wrong boss, a tile already done, a second copy): don't say anything. From 0.2.2. */
	boolean quiet;
}
