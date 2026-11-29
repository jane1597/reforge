# Reforged Leveling (NeoForge 1.21.1)

Our own take on weapon leveling, plus Terraria-style modifiers. Works on ANY weapon or armor piece, modded ones too:
an item counts as a weapon if it gives attack damage in the main hand, and as armor if it gives armor in an armor slot.

* Modifiers: every unmodified weapon/armor in your inventory rolls one (Legendary, Godly, Keen, Broken, Warding, Lucky...). Shown in the tooltip name.
* Leveling: weapons earn XP from damage and kills, armor earns XP from damage taken. Each level adds flat stats: +0.5 damage (weapons), +0.25 armor and +0.1 toughness (armor).
* Reforge: anvil, item on the left + Reforge Stone on the right, costs XP levels. Re-rolls the modifier, keeps the level.
* Reforge Stone recipe: gold ingot + lapis lazuli + amethyst shard (shapeless).
* Config: config/reforgedleveling-common.toml (odds, costs, level curve, blacklist).
* Ops: /reforgedleveling reroll | set <name> | level <n> | list  (acts on the held item).
