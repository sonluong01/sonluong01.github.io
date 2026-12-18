# Median XL Σ 2.14 — the 7 classes (skill trees + build leads)

## How this was gathered (read first)
- **Browser not available to this agent.** The claude-in-chrome tools were not exposed (ToolSearch found nothing), so I opened neither docs.median-xl.com nor the forum. I made no curl/WebFetch requests to median-xl.com.
- Skill trees come from two local copies already in `scratchpad/mxl/raw/` (fetched earlier by another agent):
  - **Wiki class pages.** `raw/{Amazon,Necromancer,Paladin,Sorceress}.txt` are wiki.median-xl.com pages. Each says it is generated from "docs.median-xl.com/doc/class/<class> · Median XL Σ 2.14 … taken directly from the Σ 2.14 game files". The Paladin page was last edited 2026-10-03. This is the closest I had to the docs text: skill one-liners, the "Synergies:" lines and the restriction lines below are quoted from it.
  - **Game-data export.** `raw/skills.json` + `raw/tree_struct.json` come from GitHub azadix/medianxl-db `public/tree_data/2_14`. They give tags, max base level, clvl and prereqs. Patch notes are `raw/pn_2.14.*.md` from the same repo; the latest is 2.14.6 (2026-10-02).
- For Amazon, Assassin, Barbarian and Druid, the full per-skill descriptions are in `scratchpad/mxl/builds-a.md` §1. I re-extracted the names from the same data (they match), and Amazon's names also match its wiki/docs page. Only compact lists are repeated here.
- **Forum build guides were NOT read.** Every per-build field the brief asked for is missing: points, stats, gear, mercenary, leveling path. Only guide titles, URLs and versions from search snippets are listed, as leads.

Notation: `Skill (clvl; type)`. The type comes from the data tags: Attack = weapon-damage attack, Spell, Melee Spell, Projectile, Buff, Debuff, Curse, Passive, Upgrade (modifies another skill), Summon / Special Summon, Totem, Trap, Warp / Warp Strike (teleport, or teleport + hit), Ultimate.

## Mechanics shared by all classes (2.14)
- **Trees.** Every class has 6 class trees, plus the shared **Mastery** tree, a **Reward** tree (ultimates at clvl 90/115, plus Paragon of Fate / Paragon of Sanctity at clvl 130) and one **Innate** skill (free, does not scale). Reward skills are unlocked through the endgame, e.g. the **Ennead Challenge** class charm. Among the ultimates (tag Ultimate) you pick one "devotion/specialty", which locks the others.
- **Mastery tree** (same for all classes; max levels and clvl from data):
  - Meditation (1, max 3)
  - Purity (1, max 4)
  - **Melee Devotion** (1, max 1): a melee-only damage-protection layer; disables most non-melee and summon skills; Grit from Strength is doubled.
  - Freedom (1, max 5)
  - Tenacity (100, max 5), Endurance (115, max 10), Continuity (115, max 6)
  - **Specialization** (125, max 10): +1 max level of active non-ultimate skills per 2 base levels.
  - Chemistry (125, max 5)
- **"Melee lock"**: some skills only allow melee, summoning and buff/debuff skills. The data tags them `{{melee_devotion}}` (e.g. Lionheart, Grim Presence, Deathlord, Determination, Frostborn, Baneblade). Some spells are marked "usable under melee locks" (e.g. Pestilence, Solar Flare, Miasma, Antimass).
- **Summoner rework in 2.14.0:**
  - One cast now summons the skill's maximum number of minions.
  - Cooldown depends on how many minions were summoned: 1.2 s per regular unit, 20 s per strong unit, 0.4 s per temporary unit.
  - Mana cost is dynamic: 6% / 25% / 2% of max mana per minion, capped at 50%; 1 mana in town.
  - Minions get 25% avoid but 20% less base life.
  - Minion elemental resistance now comes only from "Summon Elemental Resistances" (up to 105% minus a 30% Hell penalty, so 75% max). New affix: Summon Physical Resist.
  - None of this applies to totems, Iron Golem, Resurrect or Summon Familiars.
  - Effect on stat priority: cast speed is almost useless for summoners; mana regeneration and Mana Cost of Skills matter.
- **Mana in 2.14.0:** Mana on Striking and Mana Leech were removed from items and replaced by a new stat, **Mana Cost of Skills** (% change to mana cost).
- **Late endgame in 2.14.0:** monsters no longer use player absorb, and maxed elemental pierce is worth up to 2.5× physical (details in builds-a.md §2).
- Source: pn_2.14.0.md "Characters › Main".

---

## Amazon
- **Base stats:** Str 25 / Dex 25 / Vit 20 / Ene 15. +25 life and +7.5 mana per level; 2.25 life per Vit, 2.25 mana per Ene.
- **Class items:** Amazon Javelin (1h), Amazon Bow (2h), Amazon Spear (2h, on hit Mega Impact), Amazon Shield, Amazon Helm. Base cast rate is higher with a 1h weapon or a 2h melee weapon.
- **Class rule (docs/wiki text):** "You can only learn the level 18 skill of the bow, spear, javelin, blood or storm trees if you have no points in any of the other four skill trees, and vice versa." No skill in the 2.14 data has clvl 18 (see Unverified).
- **Trees** (descriptions in builds-a.md §1):
  - **Divine:** Wild and Free (1; Passive); Balance (10; Passive); Ecstatic Frenzy (20; Buff); Defensive Harmony (30; Passive); Fortitude (40; Upgrade)
  - **Bow:** Trinity Arrow (1; Projectile); Barrage (5; Projectile); Dragonlore (10; Passive); Decoy (15; Summon); Fire at Will (25; Upgrade); Elemental Command (25; Passive); Wyrmshot (30; Projectile); Phalanx (30; Projectile); Keen Sight (40; Upgrade); Rapid Wyrmshot (120; Projectile)
  - **Javelin:** Eviscerate (1; Projectile); Shieldmaiden (5; Passive); Impale (10; Attack/Debuff); Deadly Dance (20; Passive); Second Wind (20; Upgrade); Scorpion Sting (25; Passive); Elemental Aegis (35; Upgrade); Bulwark (50; Passive); Noxious Mastery (100; Passive); Gemling (100; Passive); Indomitable (110; Passive)
  - **Spear:** Great Hunt (1; Attack); Hyena Strike (5; Attack); Takedown (10; buff-like state); Hunter's Prowess (15; Upgrade); Lioness (20; Passive); Pounce (30; Warp Strike); Fend (40; Buff)
  - **Storm:** Thundermaiden (1; Passive); Hammer of Zerae (1; Projectile); Stormcall (1; Spell); Askari Lightning (5; Spell); Power Shift (10; Projectile); Discharge (25; Debuff); Lightning Shield (30; Buff); Reckoning of Zerae (40; Passive); Conductivity (50; Upgrade); Resistance (75; Passive)
  - **Blood:** Blood Magic (1; Passive); Magic Missiles (2; Spell); Crimson Rite (10; Upgrade); Eldritch Storm (15; Spell); Fire Elementals (20; Buff/Summon); Lava Pit (30; Spell); Spiritual Invocation (40; Passive); Unstable Essence (40; Upgrade); Blast Radius (50; Upgrade); Entropy (60; Upgrade); Hungering Flames (70; Upgrade); Concentrated Effect (80; Buff); Forbidden Knowledge (120; Upgrade)
  - **Reward:** Spellbind (90; Curse); Curare (90; Ultimate); Paragon (90; Ultimate); Spirit of Vengeance (90; Special Summon/Ultimate); War Spirit (115; Buff)
  - **Innate:** Bloodlust: "the power of the war god increases your damage"
- **2.14.0 reworks** (Trinity Arrow, Dragonlore, Wyrmshot, Phalanx, Rapid Wyrmshot made baseline, Blood/Storm tweaks): see builds-a.md §2.
- **Builds:** not read. Leads (all pre-2.14):
  - Wiki guide list (old versions only): Bloodzon (XVI), Pouncezon (XVI), The Bowazon (XVc), The Stormcaller (XVc), Javazon (XVc).
  - Season-35 starter tier list (forum t=78735, snippet only): Bow/Physical, Storm/Hammer, Storm/Caster and Blood Magic Missiles are Tier 1; Javelin and Spear are Tier 2 (from builds-a.md).
- Sources: raw/Amazon.txt (wiki ← docs/class/amazon, Σ 2.14); medianxl-db 2_14 data.

## Assassin
- **Trees** (descriptions in builds-a.md §1):
  - **Ninja:** Blink (1; Warp); Domain (5; Upgrade); Shadow Refuge (10; Buff); Shadowrush (15; Upgrade); Perfect Being (20; Passive); Queen of Blades (25; Buff)
  - **Throwing:** Storm Crows (1; Projectile); Way of the Spider (5; Passive); Scorpion Blade (6; Projectile); APF-20 'Maelstrom' MkV (10; Projectile); Lethal Incision (15; Buff); Pneumatic Burst (20; Projectile); Broadside (30; Projectile); Ring of Steel (50; Projectile); Black Wind (50; Buff); Void Gazer (100; Upgrade)
  - **Claw:** Noctule (1; Attack); Way of the Gryphon (5; Passive); Shadow Dancer (15; Passive); Batstrike (20; Attack); Summon Familiars (30; Summon); Anathema (50; Buff); Winged Calamity (70; Upgrade); Fanged Assault (80; Upgrade); Vampiric Strike (115; Attack)
  - **Naginata:** Crucify (1; Attack); Way of the Phoenix (5; Passive); Laserblade (10; Passive); Barrier Strike (15; Attack); Backstab (25; Attack); Hades Gate (33; Warp Strike); Execution (40; Upgrade); Momentum (66; Upgrade)
  - **Traps:** Subterfuge (1; Passive); Shockwave Trap (1; Trap); Incineration Trap (1; Trap); Beacon (1; Trap); Artifice Mastery (1; Passive); Deadly Constructs (10; Upgrade); Catalyst Trap (20; Debuff/Trap); Forger's Hegemony (80; Passive)
  - **Psionic:** Shuriken Flurry (1; Spell); Psionic Scream (5; Spell/Debuff); Psionic Storm (10; Spell); Energize (15; Upgrade); Mind Ripple (20; Spell); Pinnacle (30; Buff); Cognition (50; Passive)
  - **Reward:** Prismatic Cloak (90; Passive); Doom (90; Curse/Ultimate); Way of the Raven (90; Ultimate); Shadow Flow (90; Ultimate); Vampiric Icon (115; Spell)
  - **Innate:** Bloodbath
- **Rules (2.14.0):** Shockwave Trap and Incineration Trap are mutually exclusive, and so are Catalyst Trap and Beacon. Artifice Mastery needs both chosen traps plus Subterfuge at base level 15.
- **Builds:** not read. Lead: Season-35 tier list snippet puts Claw and Psionic in Tier 1; Naginata, Throwing/Scorpion Blade and Trap in Tier 2. Pre-2.14; Claw and Traps were reworked in 2.14.0.
- Source: medianxl-db 2_14 data (via builds-a.md). I had no docs/wiki copy for this class.

## Barbarian
- **Trees** (descriptions in builds-a.md §1):
  - **Nomad:** Wolf Companion (1); Lion Stance (1); Ancient Blood (5; Passive); Hunter's Mark (10; Upgrade); Snake Stance (10); Bear Stance (15); Mountain King (20; Passive); Eagle Stance (20); Wolven Guide (25; Upgrade); Wolf Stance (25); Primordial Hunt (30; Upgrade)
  - **Earthshaker:** Earthquake (1; Attack); Thunder Slam (10; Attack); Upheaval (15; Upgrade); Leap (15; Warp); Heart of Stone (20; Passive); Shower of Rocks (25; Attack/Debuff); Aftermath (50; Upgrade); Tectonics (110; Upgrade)
  - **Windcarver:** Whirlwind (1; Attack); Precision (10); Savagery (20); Stoneskin (30); Lifestealer (40); Gale Force (50); Executioner (60). Everything after Whirlwind is an Upgrade.
  - **Elementalist:** Conflux (1; Buff); Iron Spiral (3; Attack); Elemental Overload (15; Passive); Thunderstorm (15; Projectile); Deep Freeze (25; Attack); Purifying Flame (30; Buff); Primordial Strike (40; Attack); Galvanism (93; Upgrade)
  - **Warmonger:** Stampede (1; Projectile); Snake Bite (12; Debuff/Projectile); Overkill (12; Projectile); Fortress (25; Projectile); Citadel (30; Upgrade); Bloodthirst (40; Passive); Unyielding (45; Passive); Mighty Vigor (50; Passive); Warder (90; Passive); Pillage (100; Passive); Aptitude (120; Passive)
  - **Shaman:** Guardian Spirit (1; Summon); Defender Spirit (6; Summon); Protector Spirit (12; Summon/Buff); Shamanic Trance (20; Passive); Spirit Reave (20; Attack); Spirit Walk (25; Warp); Ancestral Endurance (30; Upgrade); Spirit Bond (70; Upgrade)
  - **Reward:** Immortal (90; Passive); Nephalem Spirit (90; Ultimate); Runemaster (90; Ultimate); Gladiator's Dominance (90; Ultimate); Thundergod (115; Buff/Debuff)
  - **Innate:** Titan's Fortitude
- **Builds:** not read. Leads:
  - Earthquake Barbarian is called the "best leveling" build in the Season-35 tier list snippet.
  - Summon Barb guide by Grazitz (forum t=79260, unopened, ~Season 34 / 2023).
- Source: medianxl-db 2_14 data (via builds-a.md). I had no docs/wiki copy for this class.

## Druid
- **Trees** (descriptions in builds-a.md §1):
  - **Nature:** Harvest (1; Spell); Infected Roots (5; Spell); Barkskin (10; Passive); Devouring Cloud (15; Spell); Harvesters (20; Summon); Bloom (25; Upgrade); Growth (35; Passive)
  - **Werewolf:** Werewolf Form (1; form); Mana Pulse (3; Attack); Lunar Assault (4; Buff per 2.14.0); Harbinger (5; Warp Strike); Ceaseless Fury (6; Upgrade); Feed the Pack (10; Passive); Twisted Claw (15; Attack); Feral Escalation (25; Passive); Howl of the Spirits (50; Buff)
  - **Wereowl:** Wereowl Form (1); Earth Talons (3; Projectile); Ferocity (6; Upgrade); Charged Talons (9; Upgrade); Raid (12; Projectile); Egg Trap (24; Projectile); Steel Wings (30; Upgrade); Progeny's Blessing (40; Upgrade)
  - **Werebear:** Werebear Morph (1); Rend (4; Attack); Bestial Potency (5; Upgrade); Wildfire (10; Melee Spell); Ravage (15; Attack); Primal Dominance (15; Upgrade); Idol of Scosglen (20; Buff); Ancestral Protection (25; Upgrade); Hunger (30; Passive); Ancestral Force (40; Upgrade)
  - **Hunter:** Steady Shot (1; Projectile); Erupting Strike (1; Upgrade); Heartseeker (1; Projectile); Cascade (3; Projectile); Bear Companion (20; Summon); Heart of the Pack (25; Buff/Passive); Primal Bond (30; Passive); Pathfinder (35; Passive); Tracking (70; Passive)
  - **Seer:** Ember Spirit (1; Spell); Hunting Banshee (8; Spell); Pagan Rites (12; Spell); Spiritual Alignment (15; Passive); Rain of Fire (20; Spell); Armageddon (30; Buff); Frigid Domain (30; Buff)
  - **Reward:** Mythal (90; Debuff); Vine Companion (90; Special Summon/Ultimate); Survival Instinct (90; Ultimate); Faerie Fire (90; Buff/Ultimate); Symbiosis (115; Buff)
  - **Innate:** Mark of the Wild
- **Builds:** not read. Leads:
  - Season-35 tier list snippet puts Werewolf and Poison Druid in Tier 1.
  - Siosilvar's Phys Werewolf guide (forum t=78976, unopened, ~2023).
  - MetalMusicMan's Cold Werewolf (t=58185, 2022).
- Source: medianxl-db 2_14 data (via builds-a.md). I had no docs/wiki copy for this class.

---

## Necromancer
- **Base stats:** Str 15 / Dex 25 / Vit 20 / Ene 25. +25 life and +10 mana per level; 1.5 life per Vit, 3 mana per Ene.
- **Class items:** Wand, Necromancer Dagger (1h); Necromancer Crossbow, Necromancer Staff, Necromancer Scythe (2h; the scythe has on hit Mega Impact); Shrunken Head (shield).
- **Cast rate:** +25% base cast rate with a staff.
- **Innate:** **Bend the Shadows**. Warp: teleports you and your army nearby, range 28, 55-frame cooldown.

### Deathspeaker (generic support)
- Embalming (1; Passive, max 20): fortifies you and your minions.
- Sacrifices (10; Spell): summons sacrificial corpses. Cooldown −0.8 s per base level.
- Death Ward (15; Passive): defense.
- Famine (20; Passive): damage plus life on hit.
- Bane (30; Curse): enemies near the target minion take more physical damage.
- Death Pact (37; Passive): "your devotion determines your combat strengths".

### Summon
- **Blood Skeleton** (1; Summon, max 20): melee skeletons, area attack.
  - 2.14.0: 2 skeletons at base level 1; 67% global damage reduction at base level 20.
- Night Hawks (6; Summon, max 20): homing hawks that hit multiple times. +1 max hawk per 2 base levels; Land of the Dead synergy. 5 hawks at base level 1.
- **Abyss Knight** (12; Summon): ranged void blast. +1 knight per 6 base levels; minions inherit your on-kill/death-blow triggers.
- Iron Golem (20; Special Summon): consumes a metallic item from the ground and inherits all of that item's properties; casts Spike Rush.
- Resurgence (25; Passive): army stronger.
- Grim Vision (30; Upgrade): skeletons give an offensive aura.
- Violent Immolation (40; Upgrade, max 1): +33% Deadly Strike to hawks.
- From the Abyss (50; Upgrade): knights cast Chaos Nova on death; Abyss Knight cooldown −67%, but knight life −75% (2.14.0).
- Metal Solace (60; Upgrade): golem regenerates.

### Melee
- **Parasite** (1; Attack, scythe or dagger): bouncing magic scourge. +1 target per base level.
- **Carnage** (5; Attack, scythe or dagger, needs a melee target): fiery shockwave.
- Onslaught (10; Upgrade): Carnage cooldown −0.5 s per base level.
- **Angel of Death** (15; Warp Strike, any melee weapon since 2.14.0): poison nova.
- **Deathlord** (20; Buff, melee lock).
- Reaper (25; Upgrade): Parasite bolts explode in a 6-yard radius; needs 5 points in Parasite.
- Demonic Commune (30; Upgrade): movement speed, half freeze duration.
- Blight Descent (35; Upgrade): poison damage after a jump.
- Ominous Vigor (40; Passive): block, Str, Dex; needs 30 points in other Melee skills.

### Crossbow (crossbow required)
- **Widowmaker** (1; Projectile): homing bolts. Disables Catapult Shot.
- **Catapult Shot** (1; Projectile): volatile potions. Disables Widowmaker.
- **Deathly Effigy** (10; Trap): fires Bolt Nova, plus Bolt Rush when corpses are available. Inherits your physical damage, AR, Strength and Deadly Strike. +1 shot per base level.
- Flameburst Shot (10; Projectile): short fire spread.
- Brutal Effigy (20; Upgrade): aura while you are near the effigy.
- Alchemical Preparation (20; Passive): +1 projectile to Flameburst and Catapult per base level.
- Voodoo Practice (30; Passive): AR from Strength.
- Debilitating Concoction (30; Projectile): hinders foes.
- Life From Death (50; Passive): needs Voodoo Practice or Debilitating Concoction.

### Malice (poison / spell)
- **Torment** (1; Melee Spell): toxic souls with instant poison damage.
  - 2.14.0: 16% fewer projectiles, homing over a 50% smaller area, ghosts no longer vanish on hit.
- **Death Ripple** (1; Projectile): ghost lance. Pattern improves per Enhancement, up to 2.
- **Pestilence** (5; Spell/Buff): toxic storm, usable under melee locks. +0.8 s duration per base level.
- Dream Eater (10; Spell): horror on the target.
- Terror (20; Upgrade).
- Occult Path (30; Passive): needs 20 points in other Malice skills.
- Nightwalker (50; Passive): needs Pestilence or Dream Eater.
- Gift of Blood (50; Passive): melee lock.
- Relentless (115; Upgrade): doubles Torment souls, but halves the Nightwalker damage bonus.

### Totem
- **Apprenticeship** (1; Passive): totems inherit all your spellcaster attributes; totem avoid and life rise per base level. Prerequisite of all three totems.
- **Fireheart Totem** (1), **Stormeye Totem** (10), **Frostclaw Totem** (15): fireballs, lightning discharge and cold burst respectively. All three inherit on-kill triggers.
- Dark Gathering (15; Upgrade): +1 totem per 5 base levels.
- Dirge (30; Upgrade): totems cast their spell at double damage when killed.
- Soulbond (40; Passive): bonus while all three elements stand close together.
- Soulchain (40; Passive): only if you chose a single totem element; raises that totem's and Dark Gathering's max level.

### Reward
- Talon's Hold (90; Passive): slows, and reanimates targets as skeletons.
- Rathma's Chosen (90; Special Summon/Ultimate): Melee/Crossbow specialty, Evocation Aura.
- Veil King (90; Summon/Ultimate): Summoner specialty; **turns hostile when killed**.
- Jinn (90; Special Summon/Ultimate): Totem specialty, Hellfire Aura.
- Land of the Dead (115; Buff): the effect depends on your build.
  - Points in Torment: plague.
  - No points in Malice: periodic Night Hawks.
  - Points in Death Ripple: converts lesser enemies.

### Build archetypes and leads
- Archetypes implied by the specialty ultimates: **Summoner**, **Melee/Crossbow**, **Totem**, plus Malice poison/spell.
- No 2.x guide was read. Wiki guide list (old versions only): Ancients' Hand Daggermancer (2017.3), Dr. Strangebuff Summoner (2017.3), Totem Hybrid (2017.3), The Scourge of Sanctuary (2017.3), Melee Necromancer (XVI), Zomg Xbow Necro (XIVb).
- Search snippets (unopened):
  - "Totem Necromancer Guide 2.2" (forum p=449821; written against 2.1).
  - An Xbow necro guide "last updated 2.4.0", self-described "pretty outdated" (p=543468).
- Pre-2.14 summoner guides are outdated on summoning mechanics (one-cast army, cooldown, mana) and on Angel of Death/Torment.
- Sources: raw/Necromancer.txt (wiki ← docs/class/necromancer, Σ 2.14); medianxl-db 2_14 data; pn_2.14.0.md.

## Paladin
- **Base stats:** Str 25 / Dex 20 / Vit 25 / Ene 15. +35 life and +5 mana per level; 2.75 life per Vit, 1.5 mana per Ene.
- **Class items:** Paladin Hammer (1h), Paladin Maul (2h), Paladin Spear (2h), Paladin Shield, Paladin Helm.
- **Innate:** **Vindicate**. Buff: heals the party (100% life over time, max 15,000 life) and adds weapon physical damage.
- **Devotion system:**
  - Reward ultimates: Dragon's Blessing = Holy Devotion, Superbeast = Unholy Devotion, Arbiter = Neutral Devotion. Each locks the other devotions.
  - Per the 2.0.0 note, points in **Nephalem** disable all holy and unholy skills, and vice versa.
  - Mapping holy/unholy to trees is my inference, not stated in the sources: Templar + Incarnation = holy (Dragon's Blessing); Ritualist + Warlock = unholy (Superbeast).

### Aspects (shared buffs; all usable together since 2.0)
- Elemental Wisdom (1; Buff): ignore part of enemy resistance; does not break immunities.
- Veneration of Justice (5; Buff): Vitality, Energy and weapon damage.
- Spark of Hope (10; Buff): speeds for all nearby allies.
- Ward of Fate (30; Buff/Debuff): shield.
- Valiance (35; Upgrade): movement speed.
- **Servants of Valor** (35; Summon): zealot followers; Elemental Wisdom synergy.
- Conclave (40; Upgrade) and Fervor (50; Upgrade): empower Servants of Valor.
- **Resurrect** (90; Spell, needs 10 points in Servants of Valor): revives corpses as Revenants.
  - Minions get +100 life regeneration per base level, plus your Elemental Pierce and half your spell damage.
  - Moved here from Reward in 2.14.0; now usable with any ultimate.
- Habeas Corpus (90; Spell): spawns corpses of the enemies you resurrected last.

### Templar (holy melee)
- **Retaliate** (1; Attack, melee weapon).
- **Divine Judgement** (10; Attack, melee): cascade of holy power; synergies Consecration and Sanctity.
- Sanctity (15; Passive): elemental focus.
- Consecration (15; Passive): physical focus; disables Sanctity; you deal no fire damage.
- **Lionheart** (20; Buff, melee lock): offense and defense; Deadly Strike from Strength.
- Holy Fire (20; Passive): fire on the weapon; you deal no poison damage.
- Colosseum (55; Warp Strike/Debuff).

### Incarnation (holy fire caster)
- **Dragon Jaws** (1; Spell): fangs on an area.
- **Solar Flare** (10; Spell/Buff/Debuff): burns and blinds around you, usable under melee locks, +1 to All Skills.
  - 2.14.0: max base level 15; doubled base scaling.
- Dragonbone Armor (15; Buff): barrier plus 20% avoid; raises Mana Cost of Skills.
- Scion (20; Passive): only works during Solar Flare.
- **Annihilation** (20; Spell): fiery serpents.
- Apex Predator (25; Upgrade): holy servants and life leech.
- Dragon's Breath (40; Debuff): lowers enemy fire resistance.
- Combustion (75; Upgrade): more Annihilation projectiles and radius.

### Nephalem (neutral; restructured in 2.14.0)
- **Vessel of Judgement** (1; Spell): periodic blasts, seek range 10 yards.
- **Vessel of Retribution** (1; Spell): periodic blasts, seek range 4 yards; range +42% in 2.14.0 for clearing.
- Solstice and Equinox (5; Upgrade): upgrades Retribution. Max 10 in 2.14.0; +1 target per 4 skill levels, up to 9.
- Life and Death (10; Upgrade): upgrades Judgement. Max 10 in 2.14.0; +1 target per 4 skill levels, up to 9.
- **Absolution** (15; Spell, max 1): concentrated purge for predictable single-target damage. Deals 100% of Vessel damage.
- **Sentence** (15; Spell, max 1): new in 2.14.0. Rapidly hits random nearby enemies and focuses everything on one target when alone.
- **Reverence** (40; Passive): passively grants the Ward of Fate and Veneration of Justice effects; disables casting them.
- Neutral ultimate: **Arbiter** (blinds lesser enemies, large defense, +3% Activation Frequency per base level).

### Ritualist (unholy melee-spell)
- **Grim Presence** (1; Buff, melee lock): weakens nearby enemies; disables Tainted Blood.
- **Lemures** (3; Melee Spell, needs Grim Presence and a melee weapon): 8 homing ice wraiths.
- Possession (10; Passive, melee lock).
- **Blood Thorns** (20; Melee Spell): burning thorns.
- Rite of the Restless (30) and Rite of Thorns (30): mutually exclusive upgrades; each trades area for damage.
- Sanguine Covenant (35; Buff): spell damage plus life.
- Transcendence (50; Upgrade): fire pierce to Servants of Valor.
- Frostbite (90; Upgrade): cold damage to Divine Apparition.

### Warlock (unholy lightning caster)
- **Mind Flay** (1; Spell): chaotic lightning beam.
- Confluence (10; Upgrade): stronger when you are healthy.
- Stormlord (10; Passive): all attributes.
- **Slayer** (15; Spell): stationary phantom, casts 25 times, inherits caster attributes.
- Tainted Blood (20; Buff): disables Grim Presence; healing.
- Symphony of Destruction (30; Upgrade): +1 Mind Flay beam inside Slayer's area.
- Acumen (70; Passive).

### Reward
- Divine Apparition (90; Warp): teleport and freeze, 3 s cooldown.
- Dragon's Blessing (90; Ultimate): Holy.
- Arbiter (90; Ultimate): Neutral.
- Superbeast (90; Ultimate): Unholy, shadow beast form.
- Blessed Life (115; Passive): physical damage reduction.

### Build archetypes and leads
- Archetypes: Templar holy melee, Incarnation fire caster, Nephalem "Neutraldin" Vessel caster, Ritualist Lemures/Blood Thorns melee-spell, Warlock Mind Flay, and Servants/Resurrect summon.
- No 2.x guide was read. Wiki guide list (old versions only): Behmen The Last Crusader (2017.3), Holy Melee (2017.3), Fire Paladin – Unholy Caster (2017.3), The Blood Knight (XVI), The Lazydin (XVI), Apocdin (XVI), Nelkhael The Winter Angel (XVI), The Tantrumdin (XVc).
- Search snippets (unopened, versions unknown): "The Neutralidin – From Zero to Absolut(ion) Hero" (forum p=542953) and "Lemures Ritualist" (p=551541).
- A Nephalem early point order seen in a snippet, version unknown: 1 Vessel of Retribution, 1 Vessel of Judgement, 4 more Retribution, 1 Solstice and Equinox (clvl 5), 1 Life and Death (clvl 10), then max Retribution. It predates the 2.14.0 restructure, so treat it as indicative only.
- Sources: raw/Paladin.txt (wiki ← docs/class/paladin, Σ 2.14, edited 2026-10-03); medianxl-db 2_14 data; pn_2.14.0.md.

## Sorceress
- **Base stats:** Str 10 / Dex 25 / Vit 15 / Ene 35. Moves 10% faster than other classes. +35 life and +10 mana per level; 2.25 life per Vit, 2.5 mana per Ene.
- **Class items:** Orb (1h), Warp Blade (1h, on hit area attack), Sorceress Armor.
- **Cast rate:** +25% base cast rate with a staff.
- **Innate:** **Mana Shield**. 25% of direct damage is taken from mana; 0.6 mana per damage prevented.
- **Proficiency rule:** the clvl-100 capstones (Havoc, Entanglement, Frostborn, Blight) each need 50 points in other skills of their tree and cannot be taken with points in Mana Sweep.

### Arcane (mana / feedback)
- **Immersion** (1; Spell): wave whose damage scales with mana you have lost.
- **Arcane Torrent** (5; Spell): magic damage from max mana, plus feedback damage from current mana.
- **Raven Familiar** (20; Special Summon): caster aura (Zann Esu's Rite, +1 to All Skills per 4 base levels); damage rises with Energy.
- Superposition (25; Warp, max 1): short teleport; cooldown falls with Energy.
- Mana Sweep (30; Spell): steals mana; blocks the elemental proficiency capstones.
- Antimass (30; Spell): converts mana to health, usable under melee locks.
- Arcane Fury (100; Buff): needs 50 points in other Arcane skills; +1 projectile to Immersion.

### Fire (heat mechanic)
- **Molten Core** (1; Passive, max 1): turns mana into heat.
  - Fire skills cost no mana; heat builds while you cast Flamefront or Flamestrike and drains passively otherwise.
  - Mana regeneration speeds heat build-up and drain.
- **Flamefront** (1; Spell): wave of firebolts, +1 bolt per 10 skill levels.
- Warmth (5; Passive): faster heat and cold resistance.
- Emberstep (15; Warp): generates heat.
- **Overheat** (15; Buff): spends heat on a burst and empowers spells.
- **Flamestrike** (15; Spell): pillar of fire, up to 13 hits.
- Incineration (50) and Pyre (50): Upgrades that let heat empower Flamefront and Flamestrike respectively.
- **Havoc** (60; Spell): fire proficiency; needs Overheat and at least 50% heat. Since 2.14.0 it also checks base points in Emberstep and Molten Core.

### Lightning
- **Forked Lightning** (1; Spell).
- **Thunderstone** (15; Spell): 20 Charged Bolts.
- Eye of the Storm (20; Upgrade): shield while you cast Thunderstone.
- **Tempest** (25; Spell): bolts at all nearby enemies.
- Mind Spark (100; Upgrade): +1 max bolt per base level, using Energy.
- Entanglement (100; Upgrade): lightning proficiency; cuts Superposition cooldown by 2 s. Not allowed with Mana Sweep or Molten Core.

### Cold (orb or scepter required)
- **Frigid Nova** (1; Melee Spell).
- Crystalline Barrier (10; Buff): freezes melee attackers; disables the Mooncall damage bonuses.
- **Glacial Torrent** (15; Melee Spell).
- **Wintertide** (30; Warp Strike).
- Hoar Frost (40; Upgrade) and Rime (50; Upgrade): scale Wintertide with Energy.
- Frostborn (100; Passive): cold proficiency, melee lock; Witch Blood always applies to cold spells.

### Poison
- **Lorenado** (1; Spell): whirlwind of books, +1 per 12 skill levels, up to 6.
- Miasma (10; Spell/Debuff, max 1): usable under melee locks.
- **Arachnomancy** (15; Spell): spider swarm (−10% damage in 2.14.0).
- Inoculation (40; Upgrade): Miasma heals.
- Decay (60; Upgrade): Miasma raises poison damage and duration; needs 5 points in Inoculation.
- Elucidation (80; Upgrade): Lorenado scales with poison duration.
- Blight (100; Passive): poison proficiency; you deal no fire, cold or lightning damage.

### Melee
- **Mooncall** (1; Buff, melee weapon).
- **Bladestorm** (3; Attack): homing blades; needs a staff, orb or sword.
- Fusillade (30; Projectile trap): needs a staff, orb or crystal sword; melee lock.
- Determination (40; Passive): physical path, melee lock.
- Primordial Might (40; Upgrade): elemental path; disables Mooncall's physical bonus.
- Arcane Sustenance (40; Upgrade): Mana Shield stronger during Fusillade.
- Fatal Focus (70; Passive): Deadly Strike, at the cost of max block chance.
- Cold Blooded (70; Upgrade): Glacial Burst with a crystal sword; does not work with Warp Blade.
- Premonition (90; Upgrade): more max block during Fusillade.

### Coven ("Elemental passives")
- Living Flame (15; Passive): life and regeneration.
- Firedance (30; Buff): +spell and physical damage; cooldown −0.4 s per base level.
- Warp Armor (15; Passive): defense and avoid.
- Nova Charge (30; Buff): periodic static novas.
- Snow Queen (15; Passive): block from Energy (+10% max block at 300, 800 and 1600 Energy) plus spell damage.
- Ice Elementals (30; Summon): inherit your cold spell damage, pierce, Energy and Spell Focus; synergy from all Sorceress elemental passives.
- Vengeful Power (15; Passive): spell damage when struck, crushes attackers.
- Hive (30; Buff): periodic insect swarms; damage doubled by Witch Blood.

### Reward
- Symbol of Esu (90; Passive): absorb and spell focus.
- Chronofield (90; Curse/Ultimate): slow.
- Witch Blood (90; Ultimate): bonus while casting from full life.
- Baneblade (90; Buff/Ultimate): melee lock.
- Force Blast (115; Curse).

### Build archetypes and leads
- Archetypes: Arcane mana/feedback, Fire heat (Molten Core), Lightning (Tempest/Thunderstone), Cold melee-caster (orb/scepter, Wintertide), Poison (Lorenado/Arachnomancy), and Melee (Bladestorm/Fusillade).
- No 2.x guide was read. Wiki guide list (old versions only): Mana Feedback Sorceress (2017 1.1.3), Tempestsucks Lightning/Cold (XVc), Melee Sorceress (2017), Cold Sorceress (2020 1.5), Variety Builds (2020 1.5).
- Search snippet (unopened, version unknown): a Sorceress guide thread with a Fire section (forum p=400309) and "The Melting Queen" (p=468306).
- Sources: raw/Sorceress.txt (wiki ← docs/class/sorceress, Σ 2.14); medianxl-db 2_14 data; pn_2.14.0.md.

---

## Unverified / version mismatch
- **The task was not done as briefed.** No browser, so docs pages and forum Character Guides were not opened.
  - Skill text comes via the wiki mirror of the docs and the community data repo.
  - All build specifics are missing: point priorities, attributes, exact gear names, mercenary, leveling path, beginner rating.
  - No Σ 2.12–2.14 guide could be found or verified. The wiki "List of Guides" sections only list 2017-era / XV / XVI guides.
- **Mercenary per build:** unknown. Merc types exist in raw/Mercenaries.txt (Sisters: Ranger/Priestess; Town Guard: Exemplar/Shapeshifter/Fighter Mage; Iron Wolves: Bloodmage/Necrolyte/Abjurer; Barbarians).
- **Amazon level-18 exclusivity rule:** in the docs/wiki text, but no clvl-18 skill exists in the 2.14 data. It may be stale text, or it may refer to a tree position rather than clvl.
- **Land of the Dead (Necromancer):** clvl 1 in tree_struct, but 115 on the wiki/docs. I trust 115.
- **The data "synergySlots" field** mostly points at the prerequisite skill, not real synergies. I only used the "Synergies:" lines from the docs/wiki.
- **Paladin holy/unholy tree mapping** is inferred (see the Paladin section).
- **Missing per-class details:** base stats and class items for Assassin, Barbarian and Druid are not in my sources; there were no wiki copies. The innate skill pages for Amazon, Necro and Paladin are not on the wiki; their innate text is from the data only.
- **Version:** 2.14.6 (2026-10-02) is the newest in the community repo. Not confirmed against the official site as of 2026-12-18.
- **Outdated leads:** the tier list and YouTube leads in the Amazon, Assassin, Barbarian and Druid sections are 2022–2023 (Season 34/35). Guides older than 2.14.0 (2026-09-04) may be wrong for reworked skills: Amazon Bow, Assassin Traps/Claw, Necro summons/Torment/Angel of Death, the Paladin Nephalem tree/Resurrect/Solar Flare, and all summoner mechanics.
