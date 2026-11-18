# Campaigns

Open **Campaign** on the title screen (button next to Singleplayer). Campaigns are read from `.minecraft/aoe2_campaigns/<id>/campaign.json`.

```
aoe2_campaigns/
  my_campaign/
    campaign.json
    banner.png          (optional, shown on the campaign card)
    map.png             (optional, replaces the built-in parchment map)
    levels/
      l1/               a world folder exported by the Map Builder (level.dat, region/, aoe2_scenario.json ...)
      l2/
```

```json
{
  "id": "my_campaign",
  "name": "The First Steps",
  "description": "Three missions in the Britons' homeland.",
  "banner": "banner.png",
  "map": "map.png",
  "levels": [
    {
      "id": "l1", "name": "Defend the Ford", "world": "levels/l1",
      "summary": "Short text in the right panel.",
      "briefing": "Long text on the mission briefing scroll.",
      "objectives": ["Defeat the raid", "Reach the hill"],
      "portrait": "king",          // king | villager | knight | advisor | warlord | scout
      "kind": "normal",            // normal | boss | bonus | secret
      "x": 0.25, "y": 0.70,        // position on the map, 0..1
      "preview": "l1.png",         // optional minimap picture on the briefing
      "unlock": ["l0"]             // optional; default = unlocked after the previous level is won
    }
  ]
}
```

How a mission starts: the world folder is **copied fresh** to `saves/roce_<campaign>_<level>` every time (so "Try again" always restarts), the chosen difficulty is written into its `aoe2_scenario.json`, and an `aoe2_campaign.json` marker makes the server seat the player in the scenario's `humanSlot` (default 1) and start the match without the lobby.

When a trigger runs the **Win/Lose** action the Victory / Defeat screen appears. Winning records progress in `aoe2_campaigns/progress.json` and offers the next mission.
