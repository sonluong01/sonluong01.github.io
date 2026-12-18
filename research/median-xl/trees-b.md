# Median XL Σ 2.14 — Necromancer / Paladin / Sorceress skill trees + Mastery + 2.14.x class changes (trees-b)

Source (data only, nothing from median-xl.com): GitHub azadix/medianxl-db (community planner; data exported from game files). HEAD commit 5fedb047b3 (2026-11-24).
- Trees: public/tree_data/2_14/tree_struct.json + skills.json (+ game_meta.json for base stats). Freshly downloaded copies are byte-identical to the copies builds-a.md used (scratchpad/mxl/raw/).
- Patch notes: public/patch_notes/2.14.0, .1, .2, .3, .4, .6 (no 2.14.5 file exists in the repo). 2.14.6 dated 2026-10-02 per builds-a.md index.

Format (same as builds-a.md): `rRcC Name (clvl N; req X; …) [tags] maxN: one-line game description`.
- rRcC = row/column in the in-game tree. clvl = character level requirement. maxN = base max level in data.
- req: `A + B` = needs both; `(A or B)` = needs either; a number after a skill = points required in it (default 1). `N pts in Tree` = points needed in other skills of that tree. `blocked by X` = mutually exclusive with X (learning one locks the other).
- "Restriction:" = restriction lines from data. "melee lock" = the data token {{melee_devotion}}.
- max0 = level not bought with points: the innates, plus the Templar passives Sanctity/Consecration/Holy Fire. The docs/wiki say these rise with clvl: Sanctity/Consecration every 5 clvl, up to 5; Holy Fire every 2 clvl, up to 25.
- One-liners are data text verbatim. Typos kept as found, e.g. "You Heat empowers Flamestrike".

# Necromancer

## Deathspeaker
- r1c2 Embalming (clvl 1; req -) [Passive] max20: Ritual of the initiates fortifies you and your minions
- r3c2 Sacrifices (clvl 10; req Embalming) [Fire,Spell] max10: Summons sacrificial corpses to be of use
- r4c1 Death Ward (clvl 15; req Sacrifices) [Passive] max25: Dark masteries increase your defense
- r4c3 Famine (clvl 20; req Sacrifices) [Passive] max15: Increases damage and returns life when you hit
- r5c2 Bane (clvl 30; req -) [Curse,Duration] max25: Enemies near target minions are weaker to physical damage
- r6c1 Death Pact (clvl 37; req Death Ward) [Passive] max13: Your devotion determines your combat strengths

## Summon
- r1c2 Blood Skeleton (clvl 1; req -) [Summon] max20: Rise skeleton warriors from the mangled corpses of the dead
- r1c3 Grim Vision (clvl 30; req Blood Skeleton) [Upgrade] max10: Skeletons provide an offensive aura to allies
- r2c1 Violent Immolation (clvl 40; req Night Hawks) [Upgrade] max1: Deprived of any hesitation the Hawks deal higher damage
- r2c2 Night Hawks (clvl 6; req Blood Skeleton) [Summon] max20: Immolating hawks that seek their preys to deal focused damage
- r3c2 Abyss Knight (clvl 12; req Night Hawks) [Magic,Summon] max25: Death knight with a ranged void blast
- r3c3 From the Abyss (clvl 50; req Abyss Knight) [Weapon Damage,Upgrade] max5: Knights trigger Chaos Novas on death
- r4c1 Metal Solace (clvl 60; req Iron Golem) [Upgrade] max10: The metal flesh mends itself and the golem regenerates its wounds
- r4c2 Iron Golem (clvl 20; req Abyss Knight) [Special Summon] max25: Consume an item to forge a powerful living servant Restriction: Requires a metallic item on the ground.
- r6c2 Resurgence (clvl 25; req Iron Golem) [Passive] max10: Your dark army grows stronger

## Melee
- r1c2 Parasite (clvl 1; req -) [Attack,Magic,Physical,Weapon Damage] max25: Releases a magic scourge that tears between multiple targets Restriction: Requires a scythe or dagger.
- r2c2 Carnage (clvl 5; req Parasite) [Fire,Attack,Weapon Damage] max25: Channel a fiery shockwave through your weapon Restriction: Requires a scythe or dagger; Requires a melee target.
- r2c3 Reaper (clvl 25; req Parasite 5) [Upgrade] max1: Deepens the Parasite bloodthirst granting more Damage and Range
- r3c1 Onslaught (clvl 10; req Carnage) [Upgrade] max4: Reduced cooldown for more killing power
- r3c2 Angel of Death (clvl 15; req Carnage) [Poison,Warp Strike,Weapon Damage] max25: Step through the shadows to gouge the souls of your enemies Restriction: Requires a melee weapon.
- r4c3 Blight Descent (clvl 35; req Angel of Death) [Duration,Poison,Upgrade] max5: Gain poison damage to all your attacks after jumping
- r5c2 Deathlord (clvl 20; req Angel of Death) [Buff,Duration] max25: Embrace the dark title in exchange for an upsurge of power Restriction: melee lock (only melee/special summon/buff-debuff skills usable).
- r6c1 Demonic Commune (clvl 30; req Deathlord) [Upgrade] max6: Increased Movement Speed gifted by a profane bond
- r6c3 Ominous Vigor (clvl 40; req Deathlord; 30 pts in Melee) [Passive] max5: Heightens your chances to block, your Strength and Dexterity

## Crossbow
- r1c1 Widowmaker (clvl 1; req -; blocked by Catapult Shot) [Physical,Magic,Projectile,Weapon Damage] max25: Unleash a barrage of homing bolts Restriction: Requires a crossbow.
- r1c3 Catapult Shot (clvl 1; req -; blocked by Widowmaker) [Fire,Projectile,Weapon Damage] max20: Blanket the target area with a spread of volatile potions Restriction: Requires a crossbow.
- r3c1 Deathly Effigy (clvl 10; req Widowmaker) [Magic,Weapon Damage,Trap] max10: Conjure a terrifying effigy that fire rings of bolts and shreds nearby corpses Restriction: Requires a crossbow.
- r3c3 Flameburst Shot (clvl 10; req Catapult Shot) [Fire,Projectile,Weapon Damage] max20: Blasts out a short ranged spread of fire in front of you Restriction: Requires a crossbow.
- r4c2 Brutal Effigy (clvl 20; req Deathly Effigy) [Upgrade] max10: Your effigy gains an aura that boosts your combat prowess while nearby
- r4c3 Alchemical Preparation (clvl 20; req Flameburst Shot) [Passive] max20: Your alchemy skills allow you to prepare more numerous and powerful mixtures
- r5c1 Voodoo Practice (clvl 30; req Deathly Effigy) [Passive] max25: Your devoted practice to the dark arts grants you power
- r5c3 Debilitating Concoction (clvl 30; req Alchemical Preparation) [Duration,Projectile] max10: Lob a mixture of vile liquids that greatly hinders your foes Restriction: Requires a crossbow.
- r6c2 Life From Death (clvl 50; req (Voodoo Practice or Debilitating Concoction)) [Passive] max20: Insight on the secrets of life and death heightens your endurance

## Malice
- r1c2 Death Ripple (clvl 1; req -; blocked by Torment) [Physical,Magic,Projectile] max25: Conjure a deathly ghost lance that explodes on impact
- r2c1 Terror (clvl 20; req Dream Eater) [Duration,Upgrade] max6: Inflicts a deepening terror upon your target
- r2c2 Dream Eater (clvl 10; req Death Ripple) [Physical,Spell] max25: Target foe is consumed by horror
- r2c3 Occult Path (clvl 30; req Dream Eater; 20 pts in Malice) [Passive] max1: Across the darkness a new path is revealed
- r3c2 Nightwalker (clvl 50; req (Pestilence or Dream Eater)) [Passive] max10: Gain mastery over the black arts
- r5c1 Relentless (clvl 115; req Torment) [Upgrade] max6: Mastery of the profane arts allows you to summon more spirits
- r5c2 Pestilence (clvl 5; req Torment) [Poison,Spell,Buff,Duration] max25: Conjure a vile storm of toxic wrath
- r5c3 Gift of Blood (clvl 50; req Torment) [Passive] max1: Sacrifice blood to become that which you control Restriction: melee lock (only melee/special summon/buff-debuff skills usable).
- r6c2 Torment (clvl 1; req -; blocked by Death Ripple) [Poison,Melee Spell] max25: Bombard your target with toxic souls of the damned

## Totem
- r1c1 Fireheart Totem (clvl 1; req Apprenticeship) [Fire,Totem] max25: Casts explosive fireballs at nearby enemies
- r1c2 Stormeye Totem (clvl 10; req Apprenticeship) [Lightning,Totem] max25: Casts a crackling discharge of lightning
- r1c3 Frostclaw Totem (clvl 15; req Apprenticeship) [Cold,Totem] max25: Casts an intense burst of cold at nearby enemies
- r2c2 Apprenticeship (clvl 1; req -) [Passive] max25: The hidden path of totemancy is revealed to you
- r3c2 Dark Gathering (clvl 15; req Apprenticeship) [Upgrade] max10: Your authority in the dark arts grows jointly with your army
- r5c2 Dirge (clvl 30; req Dark Gathering) [Upgrade] max10: Totems unleash their spell when killed
- r6c1 Soulbond (clvl 40; req Dirge; blocked by Soulchain) [Passive] max25: When all elemental totems are present a mystic bond empowers them Restriction: Soulbond only works for each totem while they stand close to both totems of the other elements.
- r6c3 Soulchain (clvl 40; req Dirge; blocked by Soulbond) [Passive] max10: Sacrifice two elements for greater proficiency in a third Restriction: Soulchain can only be learned if you selected a single totem element.

## Reward
- r1c1 Talon's Hold (clvl 90; req -) [Passive] max15: Slows down targets and reanimates them as Skeleton Warriors
- r1c3 Land of the Dead (clvl 1; req -) [Buff,Healing,Duration] max15: Your mastery of the macabre arts rewards you
- r3c1 Rathma's Chosen (clvl 90; req -) [Buff,Special Summon,Ultimate] max15: Evoke Rathma's avatar upon Sanctuary, empowering your combat prowess
- r3c2 Veil King (clvl 90; req -) [Summon,Ultimate] max15: Bind to the mortal plane the might of the supreme skeletal warlord, the Veil King Restriction: Turns hostile when killed.
- r3c3 Jinn (clvl 90; req -) [Fire,Special Summon,Ultimate] max15: Burning demon clad in an aura of infernal power

## Innate
- r0c0 Bend the Shadows (Innate) (clvl 1; req -) [Warp] max0: Teleports you and your army to a nearby location

# Paladin

## Aspects
- r1c2 Elemental Wisdom (clvl 1; req -) [Buff,Duration] max25: Your spells and attacks ignore a fraction of enemy resistance
- r2c2 Veneration of Justice (clvl 5; req Elemental Wisdom) [Buff,Duration] max25: Increases Vitality, Energy and Weapon Damage
- r3c2 Spark of Hope (clvl 10; req Veneration of Justice) [Buff,Duration] max25: Temporarily speeds up nearby allies
- r4c2 Ward of Fate (clvl 30; req Spark of Hope) [Buff,Debuff,Duration] max25: Protect yourself with a glowing shield
- r4c3 Valiance (clvl 35; req Ward of Fate) [Upgrade] max10: Increases your Movement Speed
- r5c1 Conclave (clvl 40; req Servants of Valor) [Upgrade] max10: Empowers your Servants of Valor
- r5c2 Servants of Valor (clvl 35; req Ward of Fate) [Summon] max25: A zealous coven of followers shows no mercy to the enemy
- r5c3 Fervor (clvl 50; req Servants of Valor) [Upgrade] max20: Empowers your servants of valor
- r6c1 Resurrect (clvl 90; req Servants of Valor 10) [Physical,Spell] max15: Revive target corpses as powerful holy revenants
- r6c3 Habeas Corpus (clvl 90; req Resurrect) [Spell] max1: Spawn corpses of enemies you've Resurrected last

## Templar
- r1c2 Retaliate (clvl 1; req -) [Attack,Fire,Magic,Weapon Damage] max25: Strike back with a vengeance Restriction: Requires a melee weapon.
- r2c1 Sanctity (clvl 15; req Divine Judgement; blocked by Consecration) [Passive] max0: Turn from the physical to increase elemental prowess
- r2c2 Divine Judgement (clvl 10; req Retaliate) [Attack,Duration,Weapon Damage] max25: Invoke a cascade of heavenly power to purify enemies Restriction: Requires a melee weapon.
- r2c3 Consecration (clvl 15; req Divine Judgement; blocked by Sanctity) [Passive] max0: Turn from holy flames and embrace the realm of the physical Restriction: You deal no Fire damage; Disables Sanctity.
- r4c1 Lionheart (clvl 20; req Divine Judgement) [Buff,Duration] max25: Increases offensive and defensive power Restriction: melee lock (only melee/summon/buff-debuff skills usable).
- r5c2 Holy Fire (clvl 20; req Divine Judgement) [Fire,Passive] max0: Endows the weapons of the honorable with blessed light Restriction: You deal no Poison damage.
- r6c1 Colosseum (clvl 55; req Lionheart) [Debuff,Duration,Fire,Warp Strike,Weapon Damage] max20: Crash into an enemy target weakening foes within the impact zone

## Incarnation
- r1c1 Dragon Jaws (clvl 1; req -) [Spell,Physical] max25: Shreds the target area with monstrous fangs
- r2c3 Solar Flare (clvl 10; req Dragon Jaws) [Buff,Debuff,Duration,Fire,Physical,Spell] max15: Burn and blind enemies in a large area around you
- r3c2 Dragonbone Armor (clvl 15; req Dragon Jaws) [Buff] max25: Surrounds you with a protective barrier
- r3c3 Scion (clvl 20; req Solar Flare) [Passive] max4: The power of the light strengthens you in combat
- r4c1 Apex Predator (clvl 25; req Dragon Jaws) [Upgrade] max4: Command holy servants and sap the life from your enemies
- r5c2 Annihilation (clvl 20; req Dragonbone Armor) [Fire,Spell] max25: Summon fiery serpents to incinerate your foes
- r5c3 Dragon's Breath (clvl 40; req Annihilation) [Debuff,Duration] max8: Reduces enemy fire resistance and fire damage
- r6c3 Combustion (clvl 75; req Annihilation) [Upgrade] max5: Increases the offensive potency of Annihilation

## Nephalem
- r1c1 Life and Death (clvl 10; req Vessel of Judgement) [Upgrade] max15: Increase damage and targets
- r1c3 Vessel of Judgement (clvl 1; req -) [Spell,Physical,Duration,Periodic] max25: Periodically assaults enemies with righteous blasts
- r2c2 Absolution (clvl 15; req Vessel of Judgement + Life and Death) [Magic,Physical,Spell] max1: Concentrate the power of your vessels to purge evil
- r3c2 Reverence (clvl 40; req Absolution + Sentence) [Passive] max1: Applies relevant effects from Ward of Fate and Veneration of Justice Restriction: Disables casting Ward of Fate and Veneration of Justice.
- r4c2 Sentence (clvl 15; req Vessel of Retribution + Solstice and Equinox) [Magic,Physical,Spell] max1: Rapidly hits random enemies around the player
- r5c1 Vessel of Retribution (clvl 1; req -) [Periodic,Spell,Physical,Duration] max25: Periodically blasts nearby threats with divine magic
- r5c3 Solstice and Equinox (clvl 5; req Vessel of Retribution) [Upgrade] max15: Increase damage and targets

## Ritualist
- r1c1 Grim Presence (clvl 1; req -; blocked by Tainted Blood) [Buff,Duration] max25: Enemies near you are weaker Restriction: melee lock (only melee/summon/buff-debuff skills usable).
- r2c2 Lemures (clvl 3; req Grim Presence) [Cold,Melee Spell] max25: Unleashes multiple homing ice wraiths Restriction: Requires a melee weapon; Requires Grim Presence.
- r2c3 Rite of the Restless (clvl 30; req Lemures; blocked by Rite of Thorns) [Upgrade] max1: Increases Lemures damage but reduces its area of effect
- r3c2 Blood Thorns (clvl 20; req Lemures) [Fire,Melee Spell] max25: Blasts enemies with burning thorns Restriction: Requires Grim Presence; Requires a melee weapon.
- r3c3 Rite of Thorns (clvl 30; req Blood Thorns; blocked by Rite of the Restless) [Upgrade] max1: Increases Blood Thorns damage but reduces its area of effect
- r4c1 Possession (clvl 10; req Grim Presence) [Passive] max10: Improves your combat fortitude Restriction: melee lock (only melee/summon/buff-debuff skills usable).
- r4c3 Sanguine Covenant (clvl 35; req Possession) [Buff,Duration] max15: Blood ritual empowering your spells and restoring life Restriction: Requires Grim Presence.
- r6c1 Frostbite (clvl 90; req -) [Upgrade] max20: Grim Presence adds cold damage to Divine Apparition
- r6c3 Transcendence (clvl 50; req -) [Upgrade] max5: Grim Presence adds fire pierce to your Servants of Valor

## Warlock
- r1c2 Mind Flay (clvl 1; req -) [Spell,Lightning,Physical,Duration] max25: Chaotic beam of lightning that shocks your primary target
- r2c1 Confluence (clvl 10; req Mind Flay) [Upgrade] max1: Mind Flay is stronger when you are healthy
- r3c3 Stormlord (clvl 10; req Mind Flay) [Passive] max25: Bonus to Strength, Dexterity, Vitality and Energy
- r4c2 Slayer (clvl 15; req Mind Flay) [Lightning,Spell] max25: Summon a stationary phantom that electrocutes nearby enemies
- r5c1 Symphony of Destruction (clvl 30; req Slayer) [Upgrade] max1: Your Mind Flay is enhanced near your Slayer
- r5c3 Tainted Blood (clvl 20; req Stormlord; blocked by Grim Presence) [Buff,Duration] max15: Infuse your flesh with a dark prayer
- r6c3 Acumen (clvl 70; req Tainted Blood) [Passive] max1: Mastery over the dark arts improves your abilities

## Reward
- r1c1 Divine Apparition (clvl 90; req -) [Cold,Warp] max15: Teleport to target location, freezing nearby monsters
- r1c3 Blessed Life (clvl 115; req -) [Passive] max15: Reduces all incoming Physical damage
- r3c1 Dragon's Blessing (clvl 90; req -) [Passive,Ultimate] max15: The dragon gods increase your combat power
- r3c2 Arbiter (clvl 90; req -) [Buff,Duration,Ultimate] max15: Blinds enemies, causing them to stop attacking you until you get into close range
- r3c3 Superbeast (clvl 90; req -) [Duration,Ultimate] max15: Morph into a shadow beast, increasing damage

## Innate
- r0c0 Vindicate (Innate) (clvl 1; req -) [Buff,Duration] max0: Heals the party and boosts damage

# Sorceress

## Arcane
- r1c2 Immersion (clvl 1; req -) [Feedback,Physical,Spell] max25: An energy wave dealing damage based on lost mana
- r2c2 Arcane Torrent (clvl 5; req Immersion) [Feedback,Magic,Physical,Spell] max25: Devastate enemies in front of you with arcane power
- r4c2 Raven Familiar (clvl 20; req Arcane Torrent) [Buff,Physical,Special Summon] max25: Grants an aura which increases caster prowess
- r5c1 Mana Sweep (clvl 30; req Raven Familiar; blocked by Havoc / Entanglement / Frostborn / Blight) [Feedback,Physical,Spell] max25: Steals Mana and damages nearby enemies based on lost Mana
- r5c2 Superposition (clvl 25; req Raven Familiar) [Warp] max1: Short ranged teleport
- r5c3 Antimass (clvl 30; req Raven Familiar) [Spell] max10: Converts your Mana to health
- r6c2 Arcane Fury (clvl 100; req Antimass; 50 pts in Arcane) [Buff,Duration] max1: Unleash powerful reserves of arcane energy

## Fire
- r1c1 Warmth (clvl 5; req Molten Core) [Passive] max1: Provides faster heat generation and resistance to the cold
- r1c2 Molten Core (clvl 1; req -; blocked by Entanglement) [Passive] max1: Your fire skills build heat to devastate your enemies and melt their weapons
- r1c3 Emberstep (clvl 15; req Molten Core) [Warp] max1: Teleport to the target location and restore heat
- r3c1 Flamefront (clvl 1; req Molten Core) [Fire,Spell] max25: Casts a wave of exploding firebolts in front of you
- r3c2 Overheat (clvl 15; req Molten Core) [Buff,Fire,AoE] max10: Expend excess heat to burn nearby foes and empower your spells
- r3c3 Flamestrike (clvl 15; req Molten Core) [Fire,Spell] max25: Calls down a massive pillar of flames from the sky
- r4c1 Incineration (clvl 50; req Flamefront + Overheat) [Upgrade] max1: Your Heat empowers Flamefront Restriction: Requires Overheat.
- r4c3 Pyre (clvl 50; req Flamestrike + Overheat) [Upgrade] max1: You Heat empowers Flamestrike Restriction: Requires Overheat.
- r6c2 Havoc (clvl 60; req Overheat; 50 pts in Fire; blocked by Mana Sweep) [Fire,Spell,AoE] max25: A devastating fiery incantation Restriction: Requires Overheat and at least 50% Heat to cast.

## Lightning
- r1c3 Forked Lightning (clvl 1; req -) [Lightning,Spell] max25: Casts multiple bolts of lightning to scorch your enemies
- r2c1 Thunderstone (clvl 15; req Forked Lightning) [Lightning,Spell] max25: Throw a charged stone that emits charged bolts on impact
- r3c1 Eye of the Storm (clvl 20; req Thunderstone) [Upgrade] max4: You become shielded while casting Thunderstone
- r4c3 Tempest (clvl 25; req Thunderstone) [Lightning,Spell] max25: Casts powerful lightning bolts at all nearby enemies
- r5c3 Mind Spark (clvl 100; req Tempest) [Upgrade] max4: Your energy reserves enhance Tempest
- r6c1 Entanglement (clvl 100; req Tempest; 50 pts in Lightning; blocked by Mana Sweep / Molten Core) [Duration,Upgrade] max1: Superposition leaves you entangled

## Cold
- r1c1 Frigid Nova (clvl 1; req -) [Cold,Melee Spell] max25: Emit a wave of creeeping frozen doom Restriction: Requires an orb or scepter.
- r2c2 Crystalline Barrier (clvl 10; req Frigid Nova) [Buff,Cold,Duration] max10: A protective shield freezing melee attackers Restriction: Requires an orb or scepter; Disables Mooncall damage bonuses.
- r3c2 Glacial Torrent (clvl 15; req Crystalline Barrier) [Cold,Melee Spell] max25: Unleash a freezing cascade through your weapon Restriction: Requires an orb or scepter.
- r4c2 Wintertide (clvl 30; req Glacial Torrent) [Cold,Healing,Warp Strike] max10: Teleports you to a target enemy Restriction: Requires an orb or scepter.
- r5c1 Rime (clvl 50; req Wintertide) [Upgrade] max4: Your Energy reserves improve Wintertide
- r5c3 Hoar Frost (clvl 40; req Wintertide) [Upgrade] max5: Adds Cold Damage to Weapons
- r6c2 Frostborn (clvl 100; req Wintertide; 50 pts in Cold; blocked by Mana Sweep) [Passive] max1: Empowers your cold tree spells Restriction: melee lock (only melee/summon/buff-debuff skills usable).

## Poison
- r1c3 Lorenado (clvl 1; req -) [Poison,Spell] max25: Whirlwind of cursed books and forbidden knowledge
- r2c1 Inoculation (clvl 40; req Miasma) [Upgrade] max5: Miasma heals you and repels incoming poisons Restriction: Requires 5 points to unlock effect.
- r2c2 Miasma (clvl 10; req Lorenado) [Poison,Spell,Debuff,Duration] max1: Field of living black magic that haunts enemies
- r3c1 Decay (clvl 60; req Inoculation 5) [Upgrade] max5: Miasma temporarily increases your Poison Spell Damage and Duration Restriction: Requires 5 points to unlock effect.
- r3c3 Elucidation (clvl 80; req Lorenado) [Upgrade] max5: Lorenado damage increases with Poison Duration
- r4c2 Arachnomancy (clvl 15; req Miasma) [Poison,Spell] max25: A mass of venomous spiders envelops the target
- r6c2 Blight (clvl 100; req Arachnomancy; 50 pts in Poison; blocked by Mana Sweep) [Passive] max1: Energy enhances entropy

## Melee
- r1c2 Mooncall (clvl 1; req -) [Buff,Duration] max25: Improves your melee combat prowess Restriction: Requires a melee weapon.
- r2c2 Bladestorm (clvl 3; req Mooncall) [Attack,Magic,Physical,Weapon Damage] max10: Unleash magical homing blades Restriction: Requires a staff, orb, or a sword.
- r3c1 Determination (clvl 40; req Bladestorm) [Passive] max1: Offense is the best defense Restriction: melee lock (only melee/summon/buff-debuff skills usable).
- r3c3 Primordial Might (clvl 40; req Bladestorm) [Upgrade] max1: Mooncall increases Elemental power instead of Physical Restriction: melee lock (only melee/summon/buff-debuff skills usable).
- r4c1 Fatal Focus (clvl 70; req Determination) [Passive] max8: Increases your Deadly Strike at the cost of your Maximum Block chance
- r4c3 Cold Blooded (clvl 70; req Primordial Might) [Upgrade] max1: Using Bladestorm with a Crystal Sword triggers a Glacial Burst Restriction: Does not work with Warp Blade.
- r5c2 Fusillade (clvl 30; req Bladestorm) [Duration,Magic,Projectile,Weapon Damage] max10: A mystic trap that spits waves of bladed steel Restriction: Requires a staff, orb or crystal sword; melee lock (only melee/summon/buff-debuff skills usable).
- r6c1 Arcane Sustenance (clvl 40; req Fusillade) [Upgrade] max1: Mana Shield is improved while Fusillade is active
- r6c3 Premonition (clvl 90; req Fusillade) [Upgrade] max5: Maximum block change is increased during Fusillade

## Coven
- r2c1 Living Flame (clvl 15; req -) [Passive] max25: Grants Life Regeneration and increases Max Life
- r2c3 Firedance (clvl 30; req Living Flame) [Buff] max25: A circle of sacred fire that empowers spells and attacks
- r3c1 Warp Armor (clvl 15; req -) [Passive] max25: Magically increases your total Defense rating
- r3c3 Nova Charge (clvl 30; req Warp Armor) [Buff,Lightning,Duration] max25: Periodically discharge static novas when near enemies
- r4c1 Snow Queen (clvl 15; req -) [Passive] max20: Block chance based on Energy and damage to class spells
- r4c3 Ice Elementals (clvl 30; req Snow Queen) [Cold,Summon,Buff] max20: Ice elementals with a freezing nova attack
- r5c1 Vengeful Power (clvl 15; req -) [Passive] max25: Increases Spell damage when struck and Crushes attackers
- r5c3 Hive (clvl 30; req Vengeful Power) [Buff,Poison,Duration] max25: Periodically unleash deadly insect swarms when near enemies

## Reward
- r1c1 Symbol of Esu (clvl 90; req -) [Passive] max15: Increases your Elemental absorption and Spell Focus
- r1c3 Force Blast (clvl 115; req -) [Curse,Duration] max5: Sonic blast that weakens enemies
- r3c1 Chronofield (clvl 90; req -) [Curse,AoE,Ultimate] max15: Warp spacetime to slow enemies and distort matter
- r3c2 Witch Blood (clvl 90; req -) [Passive,Ultimate] max15: Sorceress spells cast from a full Life orb do more damage
- r3c3 Baneblade (clvl 90; req -) [Buff,Duration,Ultimate] max15: Gain the powers of a warrior crowned by the goddess Restriction: melee lock (only melee/summon/buff-debuff skills usable).

## Innate
- r0c0 Mana Shield (Innate) (clvl 1; req -) [Buff,Duration] max0: Expend arcane energy to protect your well-being

# Mastery (all 7 classes)
- r1c1 Meditation (clvl 1; req -) [Passive] max3: Increases your Maximum Mana and Mana Regeneration
- r1c2 Purity (clvl 1; req -) [Passive] max4: Protects you against poison damage and curses
- r1c3 Melee Devotion (clvl 1; req -) [Passive] max1: A melee exclusive layer of damage protection Restriction: Only allows the use of Melee, Summoning and Buff/Debuff skills.
- r2c2 Freedom (clvl 1; req -) [Passive] max5: Increases defensive speeds and reduces chilled duration
- r4c1 Tenacity (clvl 100; req -) [Passive] max5: Increases Physical Resistance
- r4c2 Endurance (clvl 115; req -) [Passive] max10: Increases your Maximum Life
- r4c3 Continuity (clvl 115; req -) [Passive] max6: Increases the duration of your Buff/Debuff skills
- r5c1 Specialization (clvl 125; req -) [Passive] max10: Increases the skill cap of your active (non-Ultimate) abilities
- r5c3 Chemistry (clvl 125; req -) [Passive] max5: Increases potion effectiveness compared to other sustain

Mastery check for all 7 classes:
- tree_struct.json stores the Mastery tree only once, under Amazon (tab 7). The other six classes have no Mastery entry.
- skills.json has exactly 9 Mastery skills, all with class "Amazon".
- The planner code (src/tree/tree-data.js) clones those 9 skills into every class that lacks its own Mastery tab. So in the data it is one shared tree, identical for all 7 classes: the 9 skills above, same clvl, same max levels.
- The wiki class pages (Amazon/Necro/Paladin/Sorc) also say "Masteries are shared by every class" and list the same 9 names. However, they show every Mastery skill at clvl 1, while the data gives Tenacity 100, Endurance/Continuity 115 and Specialization/Chemistry 125 (see Mismatches).

Base stats (game_meta.json):
- Necromancer: Str 15 / Dex 25 / Vit 20 / Ene 25; life 70, mana 25; life/lvl 28.75, mana/lvl 10; life/Vit 1.5, mana/Ene 3.
- Paladin: Str 25 / Dex 20 / Vit 25 / Ene 15; life 75, mana 15; life/lvl 32.5, mana/lvl 5; life/Vit 2.75, mana/Ene 2.
- Sorceress: Str 10 / Dex 25 / Vit 15 / Ene 35; life 65, mana 35; life/lvl 35, mana/lvl 10; life/Vit 2.25, mana/Ene 2.5.

# Patch-note class changes 2.14.0 – 2.14.6 (Necromancer / Paladin / Sorceress)

## 2.14.0 — class sections (verbatim from public/patch_notes/2.14.0.md, {{ }} / [[ ]] markup stripped)
### Necromancer
#### Malice
* Torment: fixed a bug causing ghosts created by this skill to behave differently on the server than they appear to on the client
	* Number of projectiles for both base and upgraded versions create 16% less projectiles
	* Now creates homing projectiles over a 50% smaller area
	* Ghosts no longer disappear when hitting their target
* Relentless: now gives 15 Life on Melee Attack per base level (from 25)
* Gift of Blood: now grants 1% avoid per 4 base levels in the Malice tree (from 3)

#### Melee
* Blight Descent: fixed a bug that made the effects of this upgrade require a point in Reaper
* Angel of Death: is now a warp strike
	* Produces a slow moving nova of poison projectiles, poison duration increases with Skill Level
	* Now leaves an aura under the character to convey bonuses being received from Blight Descent
	* Now usable with any melee weapon

#### Totem
* Fixed totems not working with Paragon of Fate bonus loot

#### Summon
* Blood Skeleton:
	* Can now summon 2 skeletons at Base Level 1, up from 1
	* Maximum Base Level is now 20
	* New synergy: Gain 67% global damage reduction at Base Level 20
* Night Hawks:
	* Visuals changed to black to better fit the skill's theming
	* Fixed tooltip showing incorrect damage per hit
	* Greatly increased hits per cast
	* Can now summon 5 Hawks at Base Level 1, up from 3
	* Maximum Base Level is now 20
* Abyss Knight:
	* 5% chance to cast From the Abyss on Kill is now baseline, upgrade not necessary
* Chaos Nova: renamed to From the Abyss
	* Now reduces Abyss Knight cooldown by 67%
	* Now also reduces Abyss Knight life by 75%
* Violent Immolation: removed bonus to Hawks per cast in line with the summoner casting changes
	* Maximum Base Level is now 1
	* Now grants 33% Deadly Strike to Night Hawks, up from 25%
	* Now increases Night Hawk base Mana cost by 33%

#### Reward
* Land of the Dead:
	* No longer increases maximum Night Hawks
	* Now periodically spawns additional Night Hawks: 1 + (1 per 5 Base Levels)
	* These Night Hawks will no longer overwrite Hawks which have been summoned manually
	* Tooltip no longer includes a redundant line about "Next Level" scaling
* Veil King: fixed a bug causing Veil King to never do his Plague Grasp attack
	* Removed the voice line and added a visual for Plague Grasp
	* This bug fix caused another incorrect skill to stop playing in in it's place

### Paladin
#### Ritualist
* Transcendence: no longer gives Physical Resist to Servants of Valor

#### Aspects
* Spark of Hope: now increases the speeds of all nearby allies
* Servants of Valor: Blessed Life is no longer a synergy (granted only minimal amounts of flat physical damage reduction)
* Valiance: now avaialble at level 35

#### Templar
* Lionheart: fixed a bug that reduced Deadly Strike granted
	* Intended conversion at Base Level 25 was 1% Deadly Strike per 400 Strength, instead of 1% per 500
	* Fixed a bug causing the skill description to not display the defense bonus the skill was granting

#### Incarnation
* Dragonbone Armor:
	* Now also grants 20% Chance to Avoid Damage
	* Replaced Mana Leech and Mana Regeneration penalties with increased Mana Cost of Skills: 10 + half of the Skill Level
* Solar Flare:
	* Doubled Base Level scaling, it now takes 14 points to achieve the same synergy value that 20 did before
	* Reduced damage gain at Skill Level 1-22, doubled damage gain at Skill Level 28+
	* Maximum Base Level is now 15
* Annihilation: fixed not working with Paragon of Fate bonus loot

#### Nephalem
* Tree has been restructured. The two Vessels are now at the top and bottom of the tree respectively, followed by their damage passives, and finally converging on the center of the tree where your single target and capstone passives are
* Vessel of Retribution: base range increased by ~42%, makes this skill greatly improve the build's clearing potential
* Life and Death: maximum base level is now 10, down from 25
	* Now gains targets every 4 Skill Levels (Maximum targets unchanged)
	* Damage gained per level increased by ~20%
	* The total damage bonus granted by this passive is now increased by 3% per base level
* Solstice and Equinox: maximum base level is now 10, down from 25
	* Now gains targets every 4 Skill Levels (Maximum targets unchanged)
	* Damage gained per level increased by ~20%
	* The total damage bonus granted by this passive is now increased by 3% per base level
* Sentence: a new multi-purpose skill that rapidly hits random enemies around the player
	* Hits each target in an area, allowing this skill to cleave when used in packs
	* When in single-target scenarios, Sentence will focus its full damage on one enemy, meaning its utility scales dynamically based on the situation
	* Due to the unpredictable nature of this skill, Absolution remains on the tree for a more predictable damage tool in scenarios where you don't want random targeting
* Reverence: now passively grants the effects of the relevant buffs
* Absolution:
	* Now deals 100% of your Vessel skill damage (up from 96 and 48 from the two respectively)
	* No longer gains a damage bonus near your resurrects

#### Reward
* Resurrect:
	* Moved to Aspects tree
	* Requires 10 points in Servants of Valor
	* No longer part of Paladin's Neutral Devotion - can now be selected with any Paladin ultimate skill
	* No longer provides bonus damage to Absolution while near the player
* Habeas Corpus:
	* Moved to Aspects tree
* Arbiter: new Paladin ultimate skill, replacing Resurrect as the ultimate skill for Neutral Paladins
	* Blinds enemies, causing them to stop attacking you until you get into close range
	* Provides a large bonus to defense, scaling with both base level and soft points
	* Grants 3% Activation Frequency per base level
	* Resurrect long served as a Paladin ultimate that didn't quite fit for the purpose it served. Neutraldins needed to spec into minion stats to keep this minion alive for the damage boost, but during boss fights where this was most needed was where a minion ultimate made the least sense. This new ultimate provides a powerful defensive boost that is both thematic and mechanically appropriate for Neutraldins, while also retaining some generic usefulness

### Sorceress
#### Poison
* Elucidation: added missing synergy information to tooltip
* Arachnomancy:
	* Removed damage variance to allow better staggering of Decay-empowered casts
	* Damage reduced by ~10%
* Decay: will now add an orange Miasma buff icon for 10 seconds while active, to enable easier cooldown tracking

#### Fire
* Havoc: now also checks for base points in Emberstep and Molten Core

#### Lightning
* Entanglement: now has a unique icon, fixed tooltip color errors


## 2.14.0 — other lines that touch these 3 classes (same file)
- Characters › Main › Summons: summon resistances and summoning casts reworked.
  - One cast now summons the full count.
  - Dynamic cooldown: 1.2 s per regular minion, 20 s per strong minion (e.g. Veil King), 0.4 s per temporary minion (e.g. Hawks).
  - Dynamic mana cost: 6% / 25% / 2% of max mana per minion, capped at 50%.
  - +25% avoid for minions, −20% base life.
  - Not applied to Totems, Golem, Summon Edyrems, Resurrect or Summon Familiars.
  - Cast speed is "mostly useless for summoners"; rely on Mana Regeneration and Mana Cost of Skills.
- Characters › Main: Mana on Striking and Mana Leech removed from items; new stat Mana Cost of Skills.
- Characters › Misc: "Necrolyte Mercenary: fixed Frigid Nova not working".
- Endgame: Bonehexer's Puzzlebox relic class bonus is Necromancer +3% Maximum Poison Resist, Paladin +8% Magic Resist, Sorceress +8% Physical Resist. New set drops include The Towerlord (Totem), Cinadide's Craft (Templar) and Adria's Circle (Poison).
- Item-only skills: Void Tendrils (new oSkill on The Defiler, a Necromancer Dagger); "Carnage (Book of Kalen)" renamed to Smite; Dark Power visuals moved to Angel of Death.
- Items:
  - Necromancer physical weapons (Raptor Scythe, Bone Splitter, Spirit Edge) now scale with both Str and Dex: Spirit Edge 11%/11%, Scythes 14%/14%.
  - Sacred Hexblades (Necromancer IED daggers) deal 52% of Dex as fire damage (from 48%).
  - Soulmender (renamed from Soulsplitter): Veil King does not resurrect on death; +4 Necromancer Skills.
  - Ilmatar: Paladin Skills always +4.

## 2.14.1 – 2.14.6
- 2.14.1: Sentence (Paladin) "added synergy text for vessel skills"; Absolution (Paladin) "added synergy text for vessel skills". No other Necro/Pala/Sorc entries; the rest are monster stun cap, summon-resist cap fix, Paragon's Hammer, Noctule, Limpet Laser, Incineration/Catalyst Trap and Vampiric Icon.
- 2.14.1 general fix that affects summoners: "Fixed a bug where summon elemental resistances cap was not increased".
- 2.14.2: only "Reverted Incineration Trap changes" (Assassin).
- 2.14.3: ground item description delay; namelock sprint fix.
- 2.14.4: "Fully reverted 2.14.3 due to crashes".
- 2.14.5: no file in the repo.
- 2.14.6: Dark Power buff icon name; Lightning Shield damage-reduction bug (Amazon relic); Deimoss "Sinew Reconstruction" pillar no longer applies to player minions; two tooltip fixes. No Necro/Pala/Sorc skill changes.
- Conclusion: 2.14.0 is the only 2.14.x patch with balance changes for these 3 classes.

# Mismatches / caveats
- **Land of the Dead (Necro Reward):** clvl 1 in tree_struct, but clvl 115 on the docs-derived wiki page. Probably a data gap; trust 115.
- **Mastery clvl:** data gives 100/115/125 for the late five skills; the wiki lists all at clvl 1. The data looks right, since builds-a.md shows the same values for Amazon.
- **Base stats, game_meta vs wiki (docs-derived):**
  - Necro life/lvl: 28.75 vs "+25".
  - Paladin life/lvl: 32.5 vs "+35".
  - Paladin mana/Ene: 2 vs 1.5.
  - The other values match. Source unclear: game_meta may already include the 2.1.0 "−7% health per level" or 2.0.0 "+33% mana per energy" changes differently.
- **Paladin Reward tab:** skills.json lists Habeas Corpus under tab "Reward", while tree_struct places it (with Resurrect) in Aspects. The 2.14.0 notes confirm both were moved to Aspects. tree_struct is the current layout.
- **Paragon of Fate / Paragon of Sanctity** (clvl 130, class "__all__") appear in the tree_struct Reward tree only for Amazon. They apply to every class per the wiki pages.
- **Exclusions in data but not called out in the docs text:** Death Ripple ⟂ Torment, Widowmaker ⟂ Catapult Shot, Soulbond ⟂ Soulchain, Sanctity ⟂ Consecration, Grim Presence ⟂ Tainted Blood, Rite of the Restless ⟂ Rite of Thorns, Mana Sweep ⟂ all four clvl-100/60 proficiency capstones, Molten Core ⟂ Entanglement. Most are also stated in the docs restriction lines; Death Ripple ⟂ Torment is only in the data.
- Third-party planner data. It may lag the live game; the official changelog was not checked.
