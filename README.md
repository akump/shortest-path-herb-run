# <img src="icon.png" width="32" alt=""> Shortest Path Herb Run

Routes you to each of your herb patches with the
[Shortest Path](https://runelite.net/plugin-hub/show/shortest-path) plugin, nearest first.

![Following the path to the herb patch in the Farming Guild](docs/path.jpg)

## Getting started

1. Install **Shortest Path** and **Shortest Path Herb Run** from the Plugin Hub.
2. Press **Shift+H** to start a run.
3. Follow the path. At a patch, the overlay says what to do. Once the herbs are picked, your compost and seeds are both
   highlighted until you've used them, in either order.
4. Once the patch is composted and planted, the path to the next patch is shown.

![At the Farming Guild patch, with the explorer's ring highlighted to get to Falador next](docs/next-patch.jpg)

The run ends by itself when you've finished the last patch.

If you have no compost or no herb seeds with you, that step is skipped. Fertile Soil counts as compost: it's highlighted
in the spellbook when you have no compost with you but do have the level and runes, including those in your rune pouch.
If you leave a patch before finishing it, the run still includes it.

To leave out the patch you're heading to, click **Next patch** on the overlay. This also moves on from a patch you don't
want to finish.

To cancel the run, click **Cancel run** or press **Shift+X**. To work out the route again from
where you are, press the start hotkey during a run.

If you have no herb seeds or no way to add compost, the overlay warns you. If seeds might be in your seed box, it
doesn't.

![An illustration of the overlay warning that there are no herb seeds or compost](docs/overlay.png)

## Starting by itself

Turn on **Start automatically** to have a run start when you close the bank with:

- herb seeds
- a spade or seed dibber
- something to teleport to one of the patches with, carried or worn, such as an Ectophial, Ardougne cloak, skills
  necklace, dramen staff or rune pouch

It only starts if a patch is ready. After a run, it won't start another until you've closed the bank without those
items, so cancelling a run doesn't bring it straight back.

## Which patches it visits

A run visits every patch that:

- is turned on in the settings
- you've unlocked, going by your quests, diaries and Farming level
- isn't still growing, going by RuneLite's Time Tracking plugin. A patch Time Tracking hasn't seen is visited.

## Choosing how to get to a patch

By default Shortest Path decides. To always go another way, pick it under **Travel method**: for example, the Ectophial
for Morytania instead of a fairy ring.

The path then takes you to where that teleport lands, and on to the patch from there. If Shortest Path can't use it, for
example because you don't have the item with you, a chat message says so and Shortest Path's own route is used.

![At the Falador patch, where Shortest Path's own route to Catherby is through the house's portal nexus](docs/teleport.jpg)

Shortest Path's settings still apply, so the kind of teleport has to be turned on there.

## Settings

| Setting | Default | What it does |
| --- | --- | --- |
| Start run | Shift+H | Starts a run, or works out the route again during one. Ignored while you're typing. |
| Cancel run | Shift+X | Cancels the run and clears its path. Ignored while you're typing. |
| Skip growing herbs | On | Leaves out patches where herbs are still growing. Turn off to visit every patch, ready or not. |
| Start automatically | Off | Starts a run when you leave the bank with what you need for one. |
| Finish patch first | On | Shows the way to the next patch only once this one is picked, composted and planted. Turn off to move on as soon as you reach a patch. |
| Patches | All on | Which patches to visit. |
| Travel method | Shortest Path decides | How to get to each patch. |

## Development

`./gradlew runClient` starts RuneLite with the plugin loaded. `./gradlew build` runs the tests.
