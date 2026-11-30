# Reforged Leveling (NeoForge 1.21.1)

Our own take on weapon leveling, plus Terraria-style modifiers. Works on ANY weapon or armor piece, modded ones too:
an item counts as a weapon if it gives attack damage in the main hand, and as armor if it gives armor in an armor slot.

* Modifiers: every unmodified weapon/armor in your inventory rolls one (Legendary, Godly, Keen, Broken, Warding, Lucky...). Shown in the tooltip name.
* Leveling: weapons earn XP from damage and kills, armor earns XP from damage taken. Each level adds: +50% of the weapon's base damage per level (12 damage -> +6 each level), +25% of the piece's base armor and toughness per level.
* Reforge: anvil, item on the left + Reforge Stone on the right, costs XP levels. Re-rolls the modifier, keeps the level.
* Reforge Stone recipe: gold ingot + lapis lazuli + amethyst shard (shapeless).
* Config: config/reforgedleveling-common.toml (odds, costs, level curve, blacklist).
* Ops: /reforgedleveling reroll | set <name> | level <n> | list  (acts on the held item).
* Enchant scaling: every 10 item levels the item's enchantments grow (x2, then x3, x4 of the original, e.g. Looting III -> VI -> IX -> XII). Works for modded enchantments, capped at level 30, blacklist in config. Applies when the milestone is reached by gaining XP (not by /reforgedleveling level).
* Tools (anything with a mining speed) also get extra mining speed per level. Config `compoundLevels=true` makes levels multiply instead of add.
