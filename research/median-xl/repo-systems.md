# Median XL Σ 2.14 — game-system data in azadix/medianxl-db

Source: https://github.com/azadix/medianxl-db, shallow clone at commit `5fedb04` (2026-11-24, "Fixed the relic granted-skill tooltip").
The repo is "MedianDB", a Vue app for browsing skills and planning builds. Active data version is `2.14` (`public/tree_data/versions.json`; 2.12 and 2.13 are also present).
Item catalogs were generated from the official wiki HTML and the TSW item API (`public/items/README.md`). Everything below is copied from the repo; nothing is filled in from memory.

## 1. File map

| Path | Contents |
|---|---|
| `public/patch_notes/*.md` + `index.json` | Patch notes 1.0.0 → 2.14.6 with dates. **2.14.5 is missing.** Markup: `{{Skill}}`, `[[Item]]` |
| `public/tree_data/2_14/skills.json` | 651 skills: tree, tab, max level, synergies, scaling, description |
| `public/tree_data/2_14/subskills.json` | 35 subskills (parentSkillId) |
| `public/tree_data/2_14/tree_struct.json` | Tree layout per class |
| `public/tree_data/2_14/game_meta.json` | Class base stats, life/mana per level/vit/energy, class tabs, shield block by class, Paladin devotion ultimates |
| `public/tree_data/2_14/character_stats.json`, `conditions.json`, `../stats.json`, `../item_auras.json` | Stat definitions (labels/min/max for the planner UI), skill conditions |
| `public/items/2_14/baseitems.json` | 1046 base items, tier 1–4 + Sacred |
| `public/items/2_14/unique-stats-db.json` | 1563 entries: TU 911, SU 440, Sacred Set 198, Relic-quality 14 (raw stat text) |
| `public/items/2_14/set-bonuses.json` | 53 sets with 2/3/full bonuses |
| `public/items/2_14/runewords.json` | 231 runewords (runes, reqLevel, allowed bases, mods) |
| `public/items/2_14/socketables.json` | 75 runes + 36 gems (weapon/armor/shield effects) |
| `public/items/2_14/charms.json` | 54 charms/trophies (quest rewards): mods, trophy bonus, upgrades, class lock |
| `public/items/2_14/relics.json` | 203 `Relic (<Skill>)` relics |
| `public/items/2_14/corruptions.json` | 76 corruption outcomes, pools, restrictions; SU corruption limit = 2 |
| `public/items/2_14/shrines.json` | 16 shrine-crafting types and their bonuses by slot |
| `public/items/2_14/oils.json` | 35 oil outcomes |
| `public/items/2_14/mystic-orbs.json` | 111 orbs: mo 48, umo 37, smo 16, effigy 10 |
| `public/items/2_14/misc.json` | 21 Heroic Duncraig Crafting Scrolls |
| `public/items/2_14/assur.json` | Assur's Bane upgrade list |
| `public/items/2_14/item-mechanics.json` | "Restore" repeatable upgrades (e.g. Arrogance, Endless Pride) |
| `public/items/2_14/item-affixes.json`, `affix-templates.json` | Magic/rare affix pools (1742 entries) |
| `public/items/2_14/blessings.json`, `other.json` | Blessings is empty `{}`; other.json has 6 jewelry/misc bases |
| `src/items/wormhole-cycles-data.js` | Corrupted Wormhole cycle table (from cubemain cm107–cm138) |
| `src/items/dimensional-key.js` | Dimensional Key variants and progression constants |
| `src/items/jewelcrafting.js`, `mindflayer-mirror.js`, `angelic-items.js`, `relic-items.js`, `charm-skill-unlocks.js` | Crafting rules encoded as code |
| `src/character/Character.js`, `sidebar-tab-quests.js`, `class-baselines.js` | Level cap, quest skill/stat rewards, life/mana formula |
| `public/known_issues.txt` | Planner limitations: no skill damage calc, partial conditional stats, no dynamic activation frequency |

## 2. Patch notes 2.14.0–2.14.6 (build/endgame highlights)

Dates (from `index.json`): 2.14.0 2026-09-04 · 2.14.1/2.14.2 2026-09-08 · 2.14.3 2026-09-17 · 2.14.4 2026-09-19 · 2.14.6 2026-10-02. No 2.14.5 file.

### 2.14.0 — General and season
- Seasonal reward: reach **level 150** on one character → 100 TG. Requires linking TSW and forum accounts.
- Repository & Collectibles: web shared stash for items and currencies (runes, gems, crystals, signets, oils, essences, Cycles, Riftstones). Supports trade/barter. Only one-way conversion HC→SC and SSF/XSF/GSF→Normal, 1 item per day.

### 2.14.0 — Systems that change builds
- **Summons (big rework):**
  - Resistances: up to **105%** from Minion Resistance stats, with a **-30% Hell penalty** → max **75%** elemental resistance. Before: 75% from skill levels + 75% from stats − 100% Hell = 50%.
  - Summon magic-resistance penalty is now −30% Nightmare / −60% Hell.
  - New affix **Summon Physical Resist**, max 50%.
  - One cast now summons the skill's full maximum number of minions.
  - Each cast has a dynamic cooldown: 1.2 s per regular minion, 20 s per strong one (e.g. Veil King), 0.4 s per temporary one (e.g. Hawks).
  - Each cast has a dynamic mana cost: 6% / 25% / 2% of Max Mana per minion, capped at 50%; mana cost is 1 in town.
  - Effect on stat priorities: cast speed is now mostly useless for summoners. Mana Regeneration and Mana Cost of Skills matter instead.
  - Minions get 25% chance to avoid damage and −20% base life. Excluded: Veil King, Bear Companion, Fire Elementals, Harvesters.
  - None of this applies to Totems, Golem, Summon Edyrems, Resurrect or Summon Familiars.
- **Mana:**
  - **Mana on Striking** and **Mana Leech** are removed from items.
  - New stat **Mana Cost of Skills** (±%). It does not apply to a skill's base mana cost. Many SU and runewords gained −20% to −40%.
  - Non-customizable charms keep their old mana stats.
- **Activation Frequency:**
  - Periodic skills now show their Activation Delay.
  - "Activation Frequency Multiplier" is listed under synergies.
  - Single-element (Fire/Cold/Lightning/Poison-only) sources were removed, and so was the jewel affix.
- **Late-endgame monster rebalance.** Applies to Heroic Rifts 133+, Sescheron's Destroyer, Samael, Deimoss and Heart of Darkness:
  - Seasonal absorb rotation is gone.
  - Monsters no longer use player-style % absorb against Fire/Cold/Lightning.
  - With maxed pierce, elemental damage deals up to **2.5×** physical (was 3–4× on some enemies). Magic deals up to **1.2×** physical.
  - Many 133+/134+ monsters lost physical/magic resistance and gained elemental absorb (18–38%).
- **Endgame quests:**
  - **Heroic Library of Fate:**
    - Paragon of Fate rerolls now go only through Crate O' Souls (consumes charges); the Crate cap is now 100.
    - The +1% max elemental resistance bonus in the zone was removed.
    - The area-level-125 floor was removed, and floors 130–139 give 10% less experience.
    - Angelic boots now require level 72.
  - **Heroic Duncraig:**
    - Minibosses always drop a Sacred Essence and have a ~2% chance at exclusive rewards:
      - Mindflayer drops **Mindflayer's Mirror**, which copies a sacred unique helm onto [[Mindflayer's Mayhem]] boots (req 140, no sockets, +40% MS).
      - Bonehexer drops **Bonehexer's Puzzlebox**, a relic that rerolls relics 4:1. Charged with 10 relics it gives a class bonus.
      - Skinrender drops **Skinrender's Ear** (30% Magic Resist inside Heroic Duncraig, 150 life regen).
      - Spinecracker drops are fixed.
    - Floors 134/139/140 get sacred drop boosts of +21%, +33% and +50%.
  - **Dimensional Labyrinth:**
    - New tier-9 modifier: +25% Spell Damage and Crushing Blow (reduced by your uncapped Physical Resist). It does not affect Deimoss.
    - Phoboss and the Unstable Anomaly absorb 50% poison.
    - Charged stones are not consumed outside Hell.
  - **Scosglen:** Sescheron's Destroyer takes +10% physical/magic damage and absorbs 25% elemental.
  - **Teganze:** Kukri drop rate halved.
- **Endgame dungeons:**
  - [[Paragon's Hammer]] now has 1 "Paragon charge" and 2 regular charges.
  - **Mirror Temple:** set pieces from Explorer's Caches get −6% Experience. This patch's set drops: Red Vex' Embrace (Blood), Universal Law (Psionic), Big Game Hunter (Warmonger), Lone Wolf's Path (Seer), The Towerlord (Totem), Cinadide's Craft (Templar), Adria's Circle (Poison).
  - **Herald of the End:** [[Celestial Sigil]] no longer drops; the boss heals only from player deaths.
  - **Deimoss:**
    - Killing with **5 pillars** rewards Void Armor; **6 pillars** rewards Dimensional Alchemy (charges raised 6→10).
    - New optional modifiers: +200% Monster Life, spawn a miniboss.
  - **Heart of Darkness:**
    - Phase timer is 1 minute shorter.
    - Time-Lost Relics: Absorb, Flat Physical Damage Shield and Moon Cookie are disabled. Judgement Day and Fire Cannonade are fixed/adjusted.
- **Items, general:**
  - Throwing axes can roll up to +4 Barbarian skills.
  - Necromancer physical weapons now scale with both Str and Dex.
  - Catalyst of Jewelcraft can be charged with Arcane Shards.
  - Gematria items from before the patch stop working.
  - Shrine crafting: shrine+vessel cube recipes were removed.
  - Jewelcrafting lost Mana Leech; Life Leech is now 2–3%.
  - Loz Rune now gives Summon Physical Resist.
  - Kara's Trinket, The Demon Core and Nor Tiraj's Flaming Sphere were reworked.
- **New SSU (sacred set uniques):** Shyan's Focus (Blade Sentinels oSkill), Mekanism (Shuriken Flurry deals weapon damage), Life Shear (physical claw), Shard of Refraction (tri-elemental IED dagger).
- **Item-only skills:**
  - Blood Fury became the passive **Overcharged**: +Fire/Lightning Spell Damage, but +1% Mana Cost per level. Sources: A Perfect Storm, Ilmatar, Lincos, Black Sun Spear, Zann Prodigy, Bul Kathos' Temper.
  - Winter Avatar −23%, Disintegrate −16%, Exorcism −14% at endgame.
  - Sandstorm and Sky Siege reworked; Sun Strike fixed.
- **Runewords changed:** Edge, Nezha, Memory, Farseer, Thelema, A Perfect Storm, Ilmatar, Lincos, Oris' Herald, Malignant Shard.

| Runeword | Runes | Req | Base |
|---|---|---|---|
| A Perfect Storm | Tuul Urt Ful | 100 | Amazon Shields |
| Edge | Eth El | 15 | Amazon Bows |
| Farseer | Zod El Cham | 85 | Helms |
| Ilmatar | Arc Nif | 100 | Paladin Helms |
| Lincos | Rhal Taha | 100 | Druid Staves |
| Malignant Shard | Ven Xith | 100 | Necromancer Daggers |
| Memory | Ign Ven Ful Gla | 100 | Gloves |
| Nezha | Ka Fel Ist | 110 | Druid Helms |
| Oris' Herald | Arc Ign Ven Ful Gla Gul | 100 | Scepters |
| Thelema | Lew Iu Hel | 110 | Body Armors |

- **Sets changed:** Pantheon (full set +100% weapon damage), Killing Vector, The Warmage (+20% activation frequency), Universal Law, Vizjun's Devices, Gathering of the Tribes, Yaerius' Grey Omen (vessel bonuses cut).
- **Relics changed:** Shuriken Flurry, Ice Elementals, Fire Elementals, Servants of Valor, Snake Bite, Sky Siege. "Exodia" lost its bonus summons per cast.
- **Class headlines** (detail belongs to the classes notes):
  - **Amazon:** Trinity Arrow, Dragonlore and Wyrmshot (now magic) reworked; Rapid Wyrmshot is baseline (req 120).
  - **Assassin:** Catalyst Trap / Beacon / Shockwave / Incineration restructured; Noctule, Summon Familiars and Vampiric Strike reworked; new reward skill **Shadow Flow** replaces Beacon.
  - **Barbarian:** Snake Bite scales +1% damage multiplier per 1% Poison Pierce above 199.
  - **Druid:** Spiritual Alignment speeds up Armageddon and Frigid Domain; new **Lunar Assault**.
  - **Necromancer:** Blood Skeleton and Night Hawks reworked for the new summoning rules; Angel of Death is now a warp strike.
  - **Paladin:** Nephalem tree restructured with new skill **Sentence**; **Arbiter** replaces Resurrect as the Neutral ultimate (Resurrect moved to the Aspects tree).
  - **Sorceress:** minor changes.
- Necrolyte Mercenary: fixed Frigid Nova. This is the only mercenary line in 2.14.x.

### 2.14.1–2.14.6
- **2.14.1:**
  - Monster stuns are capped at 1 s.
  - Fixed the summon elemental resistance cap not being raised.
  - Fixes for Paragon's Hammer, Noctule, Limpet Laser and Vampiric Icon.
  - Incineration Trap reworked, then reverted in **2.14.2**.
  - Catalyst Trap now gives a big damage bonus instead of doubling hit rate ("more in 2.15").
- **2.14.3:** ground-item hover delay and a namelock fix. **2.14.4** fully reverted 2.14.3 because of crashes.
- **2.14.6:**
  - Lightning Shield damage reduction no longer applies at full effect regardless of class and without the relic.
  - Deimoss "Sinew Reconstruction" pillar no longer buffs player minions.
  - Tooltip fixes: Vial of Elder Blood (Heart of Darkness entry condition) and Abandoned Shrine Vessel.

## 3. System data present

### Level, attributes, quests (`src/character/Character.js`, `game_meta.json`)
- **Levels:** max level **150**. Skill points = level − 1 (149 at level 150) plus quest points.
- **Quest rewards**, as `Normal / Nightmare / Hell` (expected character level in brackets):

| Quest | Reward | Normal | Nightmare | Hell |
|---|---|---|---|---|
| Den of Evil (A1) | skill points | 1 (5) | 1 (60) | 1 (105) |
| Radament (A2) | skill points | 1 (18) | 1 (70) | 1 (107) |
| Lam Esen's Tome (A3) | stat points | 10 (25) | 10 (80) | 10 (107) |
| Golden Bird (A3) | life | +50 (25) | +50 (80) | +50 (107) |
| Izual (A4) | skill points | 2 (35) | 2 (90) | 2 (110) |
| Inquisitor of the Triune (Endgame) | skill points | – | – | 2 (115) |
| Justicar Signet (Endgame) | signet cap | – | – | +50 (115) |

  - Skill point total from quests: 4 per difficulty (Den + Radament + Izual) + 2 from Inquisitor = **14**.
- **Class baselines** (base life/mana, Str/Dex/Ene/Vit, life per level / mana per level / life per Vit / mana per Ene):

| Class | Life/Mana | Str/Dex/Ene/Vit | Life/lvl | Mana/lvl | Life/Vit | Mana/Ene |
|---|---|---|---|---|---|---|
| Amazon | 70/15 | 25/25/15/20 | 28.75 | 7.5 | 2.25 | 2.25 |
| Assassin | 65/15 | 20/35/15/15 | 30.5 | 7.5 | 2.25 | 2.25 |
| Barbarian | 80/5 | 30/20/5/30 | 30 | 5 | 2.75 | 1.5 |
| Druid | 65/25 | 25/20/25/15 | 25 | 10 | 2.25 | 3 |
| Necromancer | 70/25 | 15/25/25/20 | 28.75 | 10 | 1.5 | 3 |
| Paladin | 75/15 | 25/20/15/25 | 32.5 | 5 | 2.75 | 2 |
| Sorceress | 65/35 | 10/25/35/15 | 35 | 10 | 2.25 | 2.5 |

  - Formula (`class-baselines.js`): `life = base_life + (lvl−1)·life_per_level + (Vit − base Vit)·life_per_vitality`. Mana is the same with Energy.
- **Shield class block bonus:** Ama/Ass/Dru/Sor 3%, Nec/Pal 1%, Bar 0%.
- **Paladin devotion ultimates:** dragons_blessing = holy, arbiter = neutral, superbeast = unholy.
- **Class tabs:**
  - Amazon: Divine, Bow, Javelin, Spear, Storm, Blood, Mastery, Reward.
  - Sorceress: Arcane, Fire, Lightning, Cold, Poison, Melee, Mastery, Coven, Reward.
  - Necromancer: Deathspeaker, Summon, Melee, Crossbow, Malice, Totem, Mastery, Reward.
  - Paladin: Aspects, Templar, Incarnation, Nephalem, Ritualist, Warlock, Mastery, Reward.
  - Barbarian: Nomad, Earthshaker, Windcarver, Elementalist, Warmonger, Shaman, Mastery, Reward.
  - Druid: Nature, Werebear, Werewolf, Wereowl, Hunter, Seer, Mastery, Reward.
  - Assassin: Ninja, Throwing, Claw, Naginata, Traps, Psionic, Mastery, Reward.

### Charms / trophies (`charms.json`, `charm-skill-unlocks.js`)
54 entries.

**Key unlocks:**
- **Ennead skill** (class charm, req 90). Each also has an upgrade: +1 class skills and −5 physical damage taken.

| Charm | Class | Ennead skill |
|---|---|---|
| Sacred Sunstone | Amazon | Spellbind |
| Shadow Vortex | Assassin | Prismatic Cloak |
| Worldstone Orb | Barbarian | Immortal |
| Caoi Dulra Fruit | Druid | Mythal |
| Soulstone Shard | Necromancer | Talon's Hold |
| Eye of Divinity | Paladin | Divine Apparition |
| Nexus Crystal | Sorceress | Symbol of Esu |

- **Black Road skill:** The Black Road (req 115). Ama War Spirit, Ass Vampiric Icon, Bar Thundergod, Dru Symbiosis, Nec Land of the Dead, Pal Blessed Life, Sor Force Blast.
- **Sunstone of the Twin Seas** (req 50) unlocks Gale Force. It also gives +2 All Skills, 10% Combat Speeds, −5% enemy F/L/C res, 10% all attributes, +5% exp. Upgrades: up to 3× +10% elemental resistances.
- **Mastery skills:**

| Mastery skill | Charm |
|---|---|
| Chemistry | Dragon Claw (req 125) |
| Continuity | Idol of Vanity (req 115) |
| Endurance | Legacy of Blood (req 115) |
| Tenacity | Optical Detector (req 100) |
| Specialization | Spirit of Creation (req 125) |
| Paragon of Fate / Paragon of Sanctity | Paragon's Hammer path |

  - Other Mastery skills in `skills.json` have no unlock-charm line in the data: Freedom, Meditation, Melee Devotion, Purity.
  - Mastery max levels: Chemistry 5, Continuity 6, Endurance 10, Freedom 5, Meditation 3, Melee Devotion 1, Purity 4, Specialization 10, Tenacity 5.

**Quest hints embedded in charm text** (exact wording kept):
- **Zakarum's Ear** (req 115): "Heroic Library of Fate · Rewards: Angelic Items, Crafting Rares, Crafting Exclusive Uniques · Tramsmute with a Perfect Gem and 50,000 gold to open with Area Level 130 · Further progress requires the Paragon of Fate mastery and a Mark of Fate".
- **Demonsbane** (req 120): "Heroic Duncraig · Rewards: Assur's Bane upgrades, Sacred Unique Crafting, Exclusive Uniques · Cube charm with 5 Sacred Uniques to create a Mark of Sanctity · Learn the Paragon of Sanctity skill". Trophy: 10% Combat Speeds.
- **Paragon's Hammer** (req 115): "Can be upgraded in Heroic Dungeon Quests". +1 All Skills.
  - 2 regular upgrades from: The Butcher (+2 attributes / +3% MF per level above 130), Infernal Machine (+2% summon res / +3% elemental res per level above 130), Death Projector (+1% max mana / +2% mana regen per level above 130).
  - Plus 1 Paragon path: Fate or Sanctity.
  - Justicar bonus "+1% Max Elemental Resists", which requires at least 36 affixes from Rare/Crafted/Magic items.
- **Vial of Elder Blood** (req 135): "with unlocked Dimensional Alchemy and a Greater Signet of Learning to open a portal to the Heart of Darkness".
  - Stats: −5% enemy elemental resistances, +(5–15)% max mana, +(5–25)% exp.
  - Upgrade "Champion of Sanctuary": −5% enemy elemental resistances, +5% max life.
- **Books of Kalan** (req 130): "Disenchant to open a portal to Inarius in the Void". Trophy: +2 All Skills.
- **The Sleep** (req 125, dungeon "Nymyr's Light"): "Cube After Completing a Trophy Challenge to Awaken; Disenchant to open a portal to the World Nexus".
- **Crystalline Flame Medallion** (req 120): "Cube after Killing Imperius and Malthael". Upgrade: +1 All Skills, +40 all attributes.
- **Corrupted Wormhole** (req 100, dungeon "The Triune"): "Add Cycles to apply specific bonuses". Trophy: 30% MF.
- **Riftwalker's Eye** (req 100): +1 All Skills, +15% exp.
  - Bonus Quest I: without taking damage from the Rift Storm.
  - Bonus Quest II: with at least one Frozen Shambler alive, without taking damage from the Rift Storm.
  - Upgrades: +1 All Skills; +2% max life and mana; +1% max elemental resistances, twice.
- **Dimensional Key** (req 130): see the Dimensional Key section below.

**Trophy bonuses** (the "trophy" field = extra bonus once the trophy is completed):

| Charm | Req | Trophy bonus |
|---|---|---|
| Astrogha's Venom Stinger | 125 | −5% enemy elemental resistances |
| Azmodan's Heart | 115 | +150 life / +75 mana |
| Books of Kalan | 130 | +2 All Skills |
| Cold Fusion Schematics | 125 | +15 all attributes |
| Corrupted Wormhole | 100 | 30% MF |
| Crystalline Flame Medallion | 120 | 5% all attributes |
| Demonsbane | 120 | 10% Combat Speeds |
| Dragon Claw | 125 | +10% exp |
| Eternal Bone Pile | 120 | 10% movement speed |
| Idol of Vanity | 115 | +20% summon life, +10% summon res |
| Legacy of Blood | 115 | 20% bonus defense |
| Neutrality Pact | 130 | 8% innate elemental damage, 4% Deadly Strike |
| Silver Seal of Ureh | 120 | +10% spell damage |
| Soul of Kabraxis | 120 | adds 5–10 damage |
| Spirit of Creation | 125 | +10% elemental resistances |
| Sunstone of the Gods | 115 | 5% physical resist |
| The Ancient Repositories | 125 | +5% max life and mana |
| The Book of Lies | 125 | +20% weapon physical damage |
| The Glorious Book of Median | 130 | +1% max elemental resistances |
| Xazax's Illusion | 125 | adds 75–125 Fire, Lightning and Cold damage |

**Cube-upgradable charms:**
- **Dragon Claw:** class bonus. Ama +500 life, Ass +5% max life, Bar +30% weapon physical damage, Dru +1000 defense, Nec 5% physical resist, Pal 5% avoid, Sor +50 Spell Focus.
- **Dulra Aegis** (req 140): "Cube with perfect gems to add or roll stats". One slot per gem type:

| Perfect gem | Rolls one of |
|---|---|
| Ruby | +1 class skills |
| Emerald | 20% Attack Speed, 20% Cast Speed, 30% Block Speed, 30% Hit Recovery or 5% MS |
| Sapphire | −5% enemy res for one element |
| Topaz | +30 to one attribute |
| Amethyst | +40% to one resistance, or 4% physical / 4% magic resist |
| Diamond | +2% to one max resistance |
| Skull | a summon stat |

  - Dulra Fruit upgrade: +1 All Skills, +5% max life, 25% MF.
- **Umbaru Treasure:** "Cube with Essence/Runestone to Roll Stat", Essence Slots 16. Upgrade "Ghost Trance".
- **Six Angel Bag:** upgrade "Sunless Crystal Bird".
- **I Am Rich:** created from Archbishop Lazarus Trophy + Essence of Time + Vial of Elder Blood. It does nothing.

### Corrupted Wormhole cycles (`src/items/wormhole-cycles-data.js`)
Base req 100; cycles add required level up to a cap of 150.

| Cycle | Effect (one type per cycle) | Req level added |
|---|---|---|
| Small | +3–5 to one attribute, or 1–4% GF/MF, 1–2% Combat Speeds, life/mana | +1 to +2 |
| Medium | +1% & +2–6 attribute, 3–7% GF/MF, 3–4% Combat Speeds, life/mana | +3 |
| Large | +2% & +8–12 attribute, 6–10% GF/MF, 5–6% Combat Speeds, life/mana | +4 to +5 |
| Large (class) | +1 to one class's skills | +15 |
| Golden (limit 1) | +1 All Skills, +10 all attributes, +2% max life, +5% max mana | +0 |

### Dimensional Key (`src/items/dimensional-key.js`, items README)
- **Four variants:**

| Variant | Purity bonus | Invasion bonus |
|---|---|---|
| Arcana | +35% Spell Damage | +5% Spell Focus |
| Mandate | +100% Summon Damage | +5% max life and mana |
| Onslaught | +75% Weapon Physical Damage | 5% Deadly Strike |
| Primordia | +16% Innate Elemental Damage | adds 100–200 Fire/Lightning/Cold damage |

- **Progress pieces:** Star Chart ×4 (points 6/9/9/12), Dream Fragment ×5 (points 6/6/6/9/12). Purity points max 75.
- **Labs (riftstones):** 0–10, giving MF of 0/3/7/12/18/25/33/42/52/63/75%.
- Other stages: End the Invasion, Trial of the Nephalem. The code also recognises Trial of Purity / Discovery lines.
- Unlocks: **Void Armor, Occult Smithing, Dimensional Alchemy**.

### Relics (`relics.json`, `relic-items.js`)
- **Max 3 active relics, no duplicates.** They work from the inventory.
- 203 entries named `Relic (<Skill>)`. Most are req 75; Disintegrate, Habeas Corpus, Liche Form, Mythal, Resurrect and Timefield are req 90. Raid is Druid-only and Shunpo is Assassin-only.
- Typical shape: +levels to a skill, an orange special property (e.g. "+1 Extra Abyss Knight"), and one side stat.
- Relic-quality uniques: Blood of Creation (7 variants), Bonehexer's Puzzlebox, Skinrender's Ear, Time-Lost Relic (5).

### Items: bases, uniques, sets, runewords, socketables
- **Bases:** each family has tiers (1)–(4) plus (Sacred).

| Tier | Base reqLevel | qlvl |
|---|---|---|
| T1 | 0–7 | 1–29 |
| T2 | 8–16 | 31–40 |
| T3 | 17–26 | 51–67 |
| T4 | 21–31 | 77–85 |
| Sacred | 30 | 90–93 |

  - Angelic versions exist only for Sacred bases of 17 families: Military Pick, Dagger, Light Crossbow, Trident, Morning Star, Giant Sword, War Sword, Large Axe, Light Plated Boots, Light Belt, Full Helm, Light Plate, Long Staff, Battle Staff, Scepter, Light Gauntlets, Kite Shield.
  - Angelic rarities: magic, rare, crafted, honorific. Mastercrafted bases are "(Mastercrafted)/(MC)", e.g. Maiden Bow.
- **Tiered Uniques (TU), 911.** Required level by tier: T1 1–25, T2 17–45, T3 34–70, T4 43–84. 22 have no tier (req 5–100).
- **Sacred Uniques (SU), 440.** Mostly req 100–109 (365 of them); a few at 110–140.
- **Sacred Sets:** 198 pieces, req 80–129, in 53 sets.
- **Quest-source SU (10):** Bartuc's Blood, Deckard Cain's Gem, Horazon's Guard, Jered Cain's Diamond, Nor Tiraj's Safeguard, Quov Tsin's Crown, Radament's Greaves, Tal Rasha's Talisman, Valthek's Blade, Zoltun's Gauntlets.
- **"Secret" items:** Akara's Robe, Assur's Bane, Celestial Sigil, Desolation, Despondence, Elemental Band (Cold/Fire/Lightning/Poison), Faithless, Maleficence, Mindflayer's Mayhem, Natasha's Legacy, Raven Mantle, Ring of Pride, Ring of Virtue, Valkyrie's Prime, Void-Infused.
- **Runewords:** 231.
  - By rune count: 1 rune 28, 2 runes 91, 3 runes 73, 4 runes 32, 5 runes 3, 6 runes 4.
  - Required level: 47 at ≤60; most at 70–119.
  - Early runewords (req ≤ 20): Cheetah, Enlightenment, Patriot (El); Loa, Shark, Shedim (Eld); Black Cat, Ker, Pax Mystica, Smoldering Edge, Sting, Viper (Tir); Cube, Lahmu, Talon (Nef); Edge, Rainbow (Eth); Epicenter, Lumen Arcana, Prophecy (Ith); Edda, Honor (Tal).
  - Runewords also use the runes Sil/Ven/Ign/Ful/Arc/Gla, but `socketables.json` has no stats for them.
- **Runes:** 75, from El (lvl 6) to Xod (lvl 120).
  - Low runes give attributes, damage and resistances. Mid runes (Dol–Lum) give summon stats. Gul/Vex/Ohm/Lo give 15% IAS/FCR/FHR/FBR.
  - High runes, with weapon/armor values:

| Rune | Weapon | Armor |
|---|---|---|
| Xod | +1 All Skills | +1 All Skills |
| Gur | 40% IAS | 30% IAS |
| Vez | 40% FCR | 30% FCR |
| Taha | −3% enemy elemental res | −2% |
| Ghal | +25 Spell Focus | +15 |
| Qor | 3% Deadly Strike | 2% |

  - Elemental runes Fire/Light/Ice/Poison: −5% enemy res in weapons, −3% in armor. Arcane Rune: +4% / +2% Spell Focus. Stone Rune: adds damage.
- **Gems:** 12 types × 3 grades (lvl 12/15/18). Perfect Bloodstone/Onyx/Amber/Turquoise in armor add +1% to the matching max resistance.

### Crafting / upgrade systems
- **Corruption** (`corruptions.json`):
  - Sacred uniques can be corrupted **2** times at most. Outcomes fall into 8 categories; a failure gives "Nothing".
  - Restrictions by item type, e.g. Ethereal only on non-jewelry non-elemental items, 15% Life Leech only on weapons.
  - Pool **point_of_no_return**: +4 All Skills, +2% all max resistances, +30% all spell damage, +10% max life, +25% max mana, −20% enemy F/L/C/P res, +10% physical resist, +20% all attributes, +150 life regen.
  - Pool **ring_of_woe**: +50 required level (failure) or −10 required level.
  - The data does not say which recipe triggers these pools.
- **Heroic Duncraig Crafting Scrolls** (`misc.json`):
  - Assur's Bane upgrades: +skills, damage, −enemy res, light-radius trades, a "Replaces Purify" spell-focus conversion, and a one-hand attribute bonus.
  - "Sacred Unique (105) Creation" from a Sacred base.
  - "Sacred Unique (120) Stat Reroll".
  - "Sacred Unique (105–130) Item Reroll".
  - "Sacred Unique Double Corruption": once per item, on any corrupted SU.
  - None of these work on corrupted items, except Double Corruption.
- **Mindflayer's Mirror:**
  - Works on Sacred unique helms in these groups: Amazon/Barbarian/Druid/Paladin Helms, Helms, Circlets, Special Helms.
  - Excluded helms: Blessed Wrath, Deviant Crown, Jeweled Crown, Unveiling Eye, Metalhead, Endless Pride, Undead Crown.
- **Jewelcrafting presets** (one line each):
  - MF 2–3%
  - Requirements −4–6%
  - Summon Life 4–6%
  - Elemental resistances 3–5%
  - Life/Mana after each Kill 4–6
  - Summon resistances 2–4%
  - All attributes 4–6
  - Life/Mana on Melee Attack
  - Summon Damage 2–3%
  - Spell Damage 1–2%
  - Life Leech 2–3%
  - Max damage 2–4
  - Spell Focus 5–10
  - Exp 1–2%
  - Activation Frequency 1–2%
- **Shrine crafting** (`shrines.json`), by item slot. Each shrine type gives:

| Shrine | Bonus |
|---|---|
| Abandoned | Dex / attack rating |
| Weird | flat damage |
| Tainted | summon damage / summon attack rating |
| Eerie | Spell Focus 20–60 / Energy |
| Sacred | cold spell damage, −enemy cold res |
| Fascinating | fire spell damage, −enemy fire res |
| Ornate | lightning spell damage, −enemy lightning res |
| Shimmering | poison spell damage, −enemy poison res |
| Spiritual | FCR / mana |
| Magical | summon life / summon res |
| Hidden | reanimate |
| Trinity | innate elemental damage / all attributes |
| Creepy | Crushing Blow / Str |
| Intimidating | enhanced defense / physical resist |
| Quiet | Vit / life regen |
| Enchanted | physical/magic spell damage, magic resist |

- **Oils:**
  - Luck oils (27) work on regular items, e.g. armor +1% physical resist, amulet +1 All Skills, jewel +2 attributes.
  - Lottery oils (6) are for uniques only: weapon 2% AR per level, armor +3% max life, amulet +5% magic resist, ring +1 All Skills, quiver +50% MF, jewel +10% elemental res.
  - Conjuration oil: weapon +10% spell damage.
- **Mystic Orbs:**
  - Regular MO, stack up to 5, e.g. +5 to an attribute, +2% elemental spell damage.
  - Unique MO (umo), mostly 2 per item: Kara's Trinket, The Demon Core, Nor Tiraj's Flaming Sphere, Apple of Discord, and others.
  - Rare MO (smo): physical resist, pierce, max life, IED and more.
  - Effigies (10): Craftsman's Brand, Celestial Wind, Sigil of Absolution, Path of Brutality, Empyrean Touch, Elemental Ire, Breath of Thaumaturgy, Elemental Dominion, Arcane Hunger, Northern Winds.

### Mercenaries
- `skills.json` lists only three "Mercenary only" skills: **Arrowside**, **Thorn Field**, **Wraithsword**, with one-line descriptions.
- The only other mercenary data is the 2.14.0 note "Necrolyte Mercenary: fixed Frigid Nova".
- There is no data on mercenary types, acts, stats or gear rules.

## 4. Absent from this repo
- **Horadric Cube recipes.** There is no recipe table: no reroll, upgrade, socketing or rune-upgrade recipes. Only isolated cube mentions in item text (Dulra Aegis, Umbaru Treasure, Demonsbane, Crystalline Flame, The Sleep, Dragon Claw).
- **Mercenary/hireling system** beyond the 3 skills above.
- **Endgame quest catalogue:** which quest drops which charm, its order, entry items and area levels. Only the charm text hints listed above.
  - `dungeon` is set for just 2 charms (Corrupted Wormhole → The Triune, The Sleep → Nymyr's Light).
  - Uber/trophy challenge names, Heroic Rifts, Signets of Learning rules (apart from Justicar Signet +50 cap) are not covered.
- **Difficulty rules:** player resistance penalties for Nightmare/Hell, the experience penalty and the area-level table. The only Hell penalty in the repo is the summon one in the 2.14.0 notes.
- **Formulas:** attribute points per level, defense, block, Spell Focus cap, max-resistance cap, experience curve.
- **Great rune stats** (Sil/Ven/Ign/Ful/Arc/Gla) and Arcane Shards/Crystals/Signets as items.
- **Patch notes 2.14.5.**
- **Blessings:** `blessings.json` is empty.
