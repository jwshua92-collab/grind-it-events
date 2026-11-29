# Grind It Events

A RuneLite plugin for members of the Grind It clan. During our clan events, it sends the drops that count for your team to the event site at bingo.grinditosrs.com, each with a screenshot. It also sends drops and combat tasks that count for the clan's weekly bonuses (Boss and Skill of the Week, Turael Tuesday) to staff to check, and shows the event password on screen, so your screenshots prove when they were taken.

If you turn it on, it can also share the clan's broadcasts with the clan's Discord.

## Setting it up

1. Install **Grind It Events** from the Plugin Hub.
2. Get your link code: type `/plugin` in the Grind It Discord (or press **🔌 Grind It plugin** on the Clan Account Self Service panel), or sign in at [bingo.grinditosrs.com/plugin](https://bingo.grinditosrs.com/plugin).
3. Open the plugin's settings in RuneLite and paste the code into **Link code**. Keep it to yourself: it's how the site knows the drops are yours.
4. In the game, turn on **Settings → Chat → Collection log - New addition notification**, so new collection log slots are picked up.
5. For combat task bonuses, leave the game's combat task completion messages on (they are by default).

When you log in, a message in your game chat confirms what the plugin is watching for. After each drop it sends, the site's answer appears in chat, e.g. *Submitted Draconic visage for Vorkath (waiting for review)*. When staff review it, that shows in chat too (*Your Draconic visage for Vorkath was approved*), along with your team's news, e.g. *Goblins completed Vorkath!*

## Settings

| Setting | What it does |
| --- | --- |
| Link code | Your personal code, from `/plugin` in the Grind It Discord or the plugin page. Nothing is sent until it's set. |
| Show event password | Shows the event name, password and time (UTC) while an event you're in is running. |
| Show date and time | The time line under the password. |
| Chat messages | Says in your game chat what happened to each drop it sends, and later when staff approve or deny your drops and bonuses. |
| Team updates | Says in your game chat when a teammate's drop is approved and when your team completes a tile. |
| Share clan broadcasts | Off unless you turn it on. Sends the Grind It clan's broadcasts (drops, pets, levels and so on, other members' too) to the clan's Discord, so they're posted even when no staff are online. Only the kinds of broadcast the clan's staff have chosen are sent. |

## What the plugin sends

Nothing at all until you add a link code. With one set, it only talks to bingo.grinditosrs.com:

- **When you log in, and every minute or few after:** your RSN, to get the current event, your team, the items and combat tasks to watch for, the event password, and what's happened to your and your team's drops since it last asked.
- **When you get a drop the event or a weekly bonus is looking for:** your RSN, the item, the quantity, what dropped it, your kill count, and a screenshot of the game window.
- **When you complete a combat task a weekly bonus is looking for:** your RSN, the task and its tier, and a screenshot.
- **Only if you turn on Share clan broadcasts:** your RSN and the text of each Grind It clan broadcast your game shows, of the kinds the clan's staff have chosen (e.g. drops and pets but not level-ups). Broadcasts from any other clan you're in are never sent.

Drops and tasks that nothing is looking for are never sent, and nothing else leaves your client.

## Credits

The chat messages the plugin recognises (kill counts, collection log slots, pets, combat tasks) follow the game's wording and [Dink](https://github.com/pajlads/DinkPlugin)'s handling of it (BSD 2-Clause).

## Licence

BSD 2-Clause, see [LICENSE](LICENSE).
