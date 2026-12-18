# Median XL Sigma - Amazon / Assassin / Barbarian / Druid (builds-a)

Scope note: official docs/forum are Cloudflare-blocked (team-lead: do not bypass). Everything below comes from open sources only.
Skill/tree data = GitHub repo azadix/medianxl-db (community planner; data exported from game files), directory public/tree_data/2_14/ (skills.json, tree_struct.json, game_meta.json). Patch notes = same repo public/patch_notes/*.md.
Sigma version: latest patch-note entry in that repo is 2.14.6 dated 2026-10-02 (index: 2.14.0 on 2026-09-04, 2.14.1/2.14.2 on 2026-09-08, 2.14.3 on 2026-09-17, 2.14.4 on 2026-09-19, 2.14.6 on 2026-10-02); versions.json marks "2.14" as the only active data set (2.13, 2.12 inactive). Source: https://github.com/azadix/medianxl-db . 2.14.1-2.14.6 notes contain no Amazon/Assassin/Barbarian/Druid skill changes (only bug fixes, e.g. Lightning Shield damage reduction bug in 2.14.6), so 2.14.0 is the last class-balance patch.
Not confirmed against the official site that 2.14.6 is still the newest as of 2026-12-18.

## 1. Skill trees (Sigma 2.14 data)
Format: row/col position; clvl = character level requirement; req = prerequisite skill; [tags from data]; maxN = base max level in data; one-line description from data (game text, verbatim).
Roles (main / buff / utility) are NOT in the data; see section 2 for what is known from patch notes, otherwise left unmarked. Tags like [Buff], [Passive], [Upgrade], [Summon] are as given by the data.
Common to every class: trees "Mastery" (generic), "Reward" (clvl 90+ ultimates), "Innate". Mastery tree entries in data exist for Amazon (Meditation, Purity, Melee Devotion, Freedom, Tenacity, Endurance, Continuity, Specialization, Chemistry); other classes' Mastery trees were not listed in the extract below.
Amazon-specific rule (docs search snippet only, unopened page https://docs.median-xl.com/doc/class/amazon): level-18 skill of Bow/Spear/Javelin/Blood/Storm only learnable with no points in the other four of those trees, and vice versa. Not checked against the data (tree_struct has no level-18 entries in these trees; rule may be stale).

# Amazon

## Divine
- r1c2 Wild and Free (clvl 1; req -) [Passive] max25: Increases Movement and Hit Recovery speed
- r3c2 Balance (clvl 10; req wild_and_free) [Passive] max25: Adds a flat bonus to your Defense rating
- r4c1 Ecstatic Frenzy (clvl 20; req balance) [Buff,Duration,Self Debuff] max25: Wild rite that drives you into a self-destructive frenzy
- r4c3 Defensive Harmony (clvl 30; req balance) [Passive] max25: The gods protect you in battle, slowing your attackers
- r6c1 Fortitude (clvl 40; req ecstatic_frenzy) [Upgrade] max6: Become a tireless warrior

## Bow
- r1c2 Trinity Arrow (clvl 1; req -) [Physical,Fire,Cold,Lightning,Projectile,Weapon Damage] max5: Overhead shot endowed with elemental power
- r2c2 Dragonlore (clvl 10; req trinity_arrow) [Passive] max1: Enhances your damage and Physical resist
- r2c3 Barrage (clvl 5; req trinity_arrow) [Cold,Fire,Lightning,Physical,Projectile,Weapon Damage] max5: Fires a storm of arrows in all directions around you
- r3c1 Decoy (clvl 15; req dragonlore) [Summon,Duration] max10: Spawn a decoy to distract your foes
- r4c1 Fire at Will (clvl 25; req decoy) [Upgrade] max10: Increases speeds while Decoy is active
- r4c2 Wyrmshot (clvl 30; req dragonlore) [Physical,Magic,Projectile,Weapon Damage] max25: Fire a dragon spirit that bombards nearby enemies with spines
- r4c3 Elemental Command (clvl 25; req barrage) [Passive] max5: Increases the elemental power of your arrows
- r5c1 Phalanx (clvl 30; req fire_at_will) [Duration,Projectile,Weapon Damage] max25: Create a legion of deadly archers to attack enemies
- r5c2 Keen Sight (clvl 40; req wyrmshot) [Upgrade] max8: Increases the seek range of Wyrmshot and gives Critical Strike chance with bows and crossbows
- r6c2 Rapid Wyrmshot (clvl 120; req keen_sight) [Physical,Magic,Projectile,Weapon Damage] max1: Fire a dragon spirit that bombards nearby enemies with spines

## Javelin
- r1c1 Scorpion Sting (clvl 25; req impale) [Passive] max25: Increases your Physical and Poison damage
- r1c2 Impale (clvl 10; req eviscerate) [Attack,Debuff,Duration,Physical,Weapon Damage] max25: A powerful strike exposing your enemy's weakness
- r1c3 Deadly Dance (clvl 20; req impale) [Passive] max10: Adds your Crushing Blow as Deadly Strike
- r3c1 Noxious Mastery (clvl 100; req curare) [Passive] max5: Improves Curare and your defenses
- r3c2 Eviscerate (clvl 1; req -) [Physical,Projectile,Weapon Damage] max25: Throw hollow point javelins splitting into shrapnel on impact
- r3c3 Gemling (clvl 100; req paragon) [Passive] max5: Improves damage based on socketed gems
- r4c2 Shieldmaiden (clvl 5; req -) [Passive,Duration] max10: Increase block and grants bonuses for a short time after blocking
- r5c1 Bulwark (clvl 50; req elemental_aegis) [Passive] max10: Increases your Physical Resistance
- r5c2 Indomitable (clvl 110; req bulwark) [Passive] max1: Improves your blocking prowess
- r5c3 Second Wind (clvl 20; req shieldmaiden) [Upgrade] max10: Shieldmaiden regenerates Life after you block
- r6c2 Elemental Aegis (clvl 35; req second_wind) [Upgrade] max8: Shieldmaiden grants elemental absorb after you block

## Spear
- r1c1 Great Hunt (clvl 1; req -) [Magic,Attack,Weapon Damage] max15: Unleash Ban-Seth's spirits of the hunt
- r2c2 Hyena Strike (clvl 5; req great_hunt) [Poison,Attack] max25: Infectious strike that spreads damage to nearby enemies
- r3c1 Hunter's Prowess (clvl 15; req takedown) [Upgrade] max10: Takedown improves combat abilities per attack
- r3c2 Takedown (clvl 10; req hyena_strike) [Healing,Duration,Weapon Damage] max1: Enter a state of fury and improve your combat abilities
- r4c3 Lioness (clvl 20; req takedown) [Passive] max25: Increases damage and defense
- r5c3 Pounce (clvl 30; req lioness) [Physical,Magic,Warp Strike,Weapon Damage] max25: Blink on top of the target, damaging nearby monsters
- r6c2 Fend (clvl 40; req pounce) [Buff,Duration,Weapon Damage] max1: Bulks up and fends off enemies at all sides

## Storm
- r1c2 Thundermaiden (clvl 1; req -) [Passive] max25: You are enshrouded in storm, increasing your combat powers
- r2c1 Hammer of Zerae (clvl 1; req thundermaiden) [Physical,Lightning,Projectile,Weapon Damage] max25: An electrically charged hammer whirls around you, dealing damage in its path
- r2c3 Stormcall (clvl 1; req thundermaiden) [Lightning,Spell] max25: Lightning strikes the earth electrocuting nearby enemies
- r3c1 Power Shift (clvl 10; req hammer_of_zerae) [Lightning,Projectile,Weapon Damage] max1: Launch a short range hammer that sacrifices its piercing capabilities for greatly increased impact damage
- r3c2 Discharge (clvl 25; req thundermaiden) [Debuff,Duration,Lightning,Periodic] max6: Periodically strike enemies with a burst of weakening energy
- r3c3 Askari Lightning (clvl 5; req stormcall) [Spell,Lightning,AoE] max25: Conjure a devastating lightning strike
- r4c2 Lightning Shield (clvl 30; req discharge) [Lightning,Buff,Duration] max15: Casts a retaliatory shield of lightning on self and nearby allies
- r5c1 Reckoning of Zerae (clvl 40; req power_shift) [Passive,Weapon Damage] max20: Zerae rewards your devotion by imbuing your hammers to strike with even more force
- r5c3 Conductivity (clvl 50; req askari_lightning) [Upgrade] max7: Stormcall has a chance to cast Askari Lightning on hit
- r6c2 Resistance (clvl 75; req lightning_shield) [Passive] max7: Improves your defenses and blocking based on your path

## Blood
- r1c2 Blood Magic (clvl 1; req -) [Passive] max1: Sacrifice your life force to obtain ruinous power
- r2c1 Magic Missiles (clvl 2; req blood_magic) [Magic,Spell,AoE] max25: Fires a wave of multiple homing magic bolts
- r2c2 Eldritch Storm (clvl 15; req blood_magic) [Fire,Spell] max25: Unleashes a twister of forbidden power
- r2c3 Lava Pit (clvl 30; req blood_magic) [Fire,Spell,Duration] max25: A volcanic lake erupts under your enemies
- r3c1 Blast Radius (clvl 50; req magic_missiles) [Upgrade] max1: Increases the explosion area of your Magic Missiles
- r3c2 Entropy (clvl 60; req eldritch_storm) [Upgrade] max1: Increases Eldritch Storm area and range
- r3c3 Hungering Flames (clvl 70; req lava_pit) [Upgrade] max1: Increases Lava Pit Damage and adds healing
- r4c1 Concentrated Effect (clvl 80; req blast_radius) [Buff] max1: Decreases explosion radius but increases damage
- r5c1 Crimson Rite (clvl 10; req blood_magic) [Upgrade] max20: Increases the Damage of Magic Missiles and Eldritch Storm
- r5c2 Spiritual Invocation (clvl 40; req crimson_rite) [Passive] max5: Mana Regeneration also increases your Physical Resitance
- r5c3 Forbidden Knowledge (clvl 120; req spiritual_invocation) [Upgrade] max1: Your blood spells gain a bonus to total damage at high skill levels
- r6c1 Fire Elementals (clvl 20; req blood_magic) [Buff,Fire,Summon] max25: Fire Elementals with a fiery healing spell
- r6c3 Unstable Essence (clvl 40; req fire_elementals) [Upgrade] max1: Summon more Elementals more often

## Mastery
- r1c1 Meditation (clvl 1; req -) [Passive] max3: Increases your Maximum Mana and Mana Regeneration
- r1c2 Purity (clvl 1; req -) [Passive] max4: Protects you against poison damage and curses
- r1c3 Melee Devotion (clvl 1; req -) [Passive] max1: A melee exclusive layer of damage protection
- r2c2 Freedom (clvl 1; req -) [Passive] max5: Increases defensive speeds and reduces chilled duration
- r4c1 Tenacity (clvl 100; req -) [Passive] max5: Increases Physical Resistance
- r4c2 Endurance (clvl 115; req -) [Passive] max10: Increases your Maximum Life
- r4c3 Continuity (clvl 115; req -) [Passive] max6: Increases the duration of your Buff/Debuff skills
- r5c1 Specialization (clvl 125; req -) [Passive] max10: Increases the skill cap of your active (non-Ultimate) abilities
- r5c3 Chemistry (clvl 125; req -) [Passive] max5: Increases potion effectiveness compared to other sustain

## Reward
- r1c1 Spellbind (clvl 90; req -) [Curse,Duration] max15: Enemies in front of you are petrified
- r1c3 War Spirit (clvl 115; req -) [Buff,Duration,Weapon Damage,Periodic] max15: Shoots spike novas when near enemies and adds bonuses based on your devotion
- r3c1 Curare (clvl 90; req -) [Poison,Passive,Ultimate] max15: Adds deadly poison to your weapon and increases your poison tolerance
- r3c2 Paragon (clvl 90; req -) [Passive,Ultimate] max15: Grants a life bonus for each gem equipped
- r3c3 Spirit of Vengeance (clvl 90; req -) [Special Summon,Ultimate] max15: Calls upon a vengeful spirit that summons random undead and has an aura which increases Spell damage and Life
- r5c1 Paragon of Fate (clvl 130; req -) [Passive,Paragon] max1: High level bonuses tied to Heroic Library of Fate progression
- r5c2 Paragon of Sanctity (clvl 130; req -) [Passive,Paragon] max1: High level bonuses tied to Heroic Duncraig progression

## Innate
- r0c0 Bloodlust (Innate) (clvl 1; req -) [Buff,Duration] max0: The power of the war god increases your damage


# Assassin

## Ninja
- r1c2 Blink (clvl 1; req -) [Warp] max25: Teleport to a target, stunning enemies around you
- r2c3 Domain (clvl 5; req blink) [Upgrade] max3: Expands the range of your displacing skills
- r3c2 Shadow Refuge (clvl 10; req blink) [Buff,Duration] max25: Briefly shield yourself in a mantle of shadows
- r4c1 Shadowrush (clvl 15; req shadow_refuge) [Upgrade] max6: Move quicker while clad in shadows
- r4c3 Perfect Being (clvl 20; req shadow_refuge) [Passive] max20: Merge with the shadows to become intangible
- r5c2 Queen of Blades (clvl 25; req -) [Buff,Duration,Lightning,Periodic,Weapon Damage] max10: Spinning blades periodically strike at enemies within melee range

## Throwing
- r1c1 Storm Crows (clvl 1; req -) [Physical,Projectile,Weapon Damage] max25: Throw a volley of randomly homing knives
- r1c2 Pneumatic Burst (clvl 20; req storm_crows) [Physical,Projectile,Weapon Damage] max1: Exploding payload that pelts nearby enemies with dagger shards
- r1c3 Way of the Spider (clvl 5; req -) [Poison,Passive] max25: Enables you to inflict powerful poisonous attacks
- r2c3 Scorpion Blade (clvl 6; req way_of_the_spider) [Poison,Projectile,Weapon Damage] max25: Knives coated in deadly poison
- r3c1 APF-20 'Maelstrom' MkV (clvl 10; req storm_crows) [Magic,Projectile,Weapon Damage] max25: Piercing knife that emits flechettes while moving
- r3c2 Ring of Steel (clvl 50; req apf-20_maelstrom_mkv) [Projectile,Weapon Damage,Magic] max1: A whirling ring of shrapnel that shreds your foes to pieces
- r4c3 Lethal Incision (clvl 15; req scorpion_blade) [Buff,Duration,Poison] max10: Concentrate the power of your poisonous blades
- r5c2 Broadside (clvl 30; req -) [Magic,Projectile,Weapon Damage] max25: Plants a mechanical device that fires a barrage of knives
- r6c1 Black Wind (clvl 50; req apf-20_maelstrom_mkv) [Buff,Duration,Magic] max20: Your study of dark magic enables your knives to whistle with dark wind
- r6c3 Void Gazer (clvl 100; req black_wind) [Upgrade] max0: Channel the void, the void protects

## Claw
- r1c2 Noctule (clvl 1; req -) [Magic,Attack,Weapon Damage] max25: Conjures bats which burst away on impact
- r1c3 Way of the Gryphon (clvl 5; req -) [Lightning,Passive] max25: Enables you to inflict powerful shocking attacks
- r2c1 Shadow Dancer (clvl 15; req noctule) [Duration,Passive] max25: Enhances your combat prowess while using a claw
- r3c2 Batstrike (clvl 20; req noctule) [Attack,Magic,Weapon Damage] max20: Charge to unleash various finishers
- r3c3 Fanged Assault (clvl 80; req summon_familiars) [Upgrade] max10: Your familiars have a chance to attack with more bats
- r4c3 Summon Familiars (clvl 30; req batstrike) [Duration,Summon] max1: Surprise your enemies with deadly bat summons
- r5c1 Anathema (clvl 50; req -) [Buff,Duration] max20: Neutralizes enemy elemental damage and enhances your own
- r5c3 Winged Calamity (clvl 70; req summon_familiars) [Upgrade] max10: Familiars become exceptional in combat
- r6c2 Vampiric Strike (clvl 115; req batstrike) [Attack,Magic,Weapon Damage] max5: Unleash a devastating melee blow while inspired by the night

## Naginata
- r1c2 Crucify (clvl 1; req -) [Magic,Attack,Weapon Damage] max10: Impales the enemy with homing spikes
- r1c3 Way of the Phoenix (clvl 5; req -) [Fire,Passive] max25: Enables you to inflict powerful fiery attacks
- r2c1 Laserblade (clvl 10; req -) [Passive] max25: Augments your offense and defense while wielding a naginata
- r3c2 Barrier Strike (clvl 15; req crucify) [Attack,Magic,Weapon Damage] max25: Creates a circle of blades that repel enemies
- r4c1 Backstab (clvl 25; req ['barrier_strike', 1]) [Attack,Weapon Damage,Duration] max20: Attacks the enemy's weak spot with enhanced damage
- r5c2 Hades Gate (clvl 33; req barrier_strike) [Fire,Warp Strike,Weapon Damage] max25: Teleport into a corpse, heavily damaging nearby enemies
- r6c1 Execution (clvl 40; req backstab) [Upgrade] max10: Adds magic damage to Broadside after backstabbing
- r6c3 Momentum (clvl 66; req hades_gate) [Upgrade] max5: Increases proficiency by reducing the cooldown

## Traps
- r1c2 Subterfuge (clvl 1; req -) [Passive] max25: Unlocks the path to the obscure arts of the traps atrificer
- r2c1 Shockwave Trap (clvl 1; req subterfuge) [Physical,Lightning,Trap] max25: Detonates into a chaotic nova near enemies
- r2c3 Incineration Trap (clvl 1; req subterfuge) [Fire,Duration,Trap,Periodic] max25: Place a device which burns all nearby enemies
- r3c2 Deadly Constructs (clvl 10; req [['shockwave_trap', 1], ['incineration_trap', 1]]) [Upgrade] max10: Boosts the piercing potential of your basic trap skills
- r4c1 Catalyst Trap (clvl 20; req deadly_constructs) [Debuff,Duration,Trap] max20: Activates near enemies slowing them, empowers your other traps
- r4c3 Beacon (clvl 1; req deadly_constructs) [Trap,Fire,Physical] max20: Mark an area for nuclear annihilation
- r5c2 Artifice Mastery (clvl 1; req ['subterfuge', 15]) [Passive] max5: Proficiency in the craft imparts advanced field survival techniques
- r6c2 Forger's Hegemony (clvl 80; req artifice_mastery) [Passive,Healing] max5: Regenerate life after being struck by Weapon Damage

## Psionic
- r1c2 Shuriken Flurry (clvl 1; req -) [Physical,Magic,Spell] max25: Expels a set of shurikens physically driving them at nearby foes
- r2c1 Pinnacle (clvl 30; req mind_ripple) [Buff,Duration] max25: The assassin forgoes combat strength for mental prowess
- r2c3 Psionic Scream (clvl 5; req shuriken_flurry) [Spell,Debuff] max25: Mind shockwave that forces nearby enemies to flee
- r3c2 Cognition (clvl 50; req pinnacle) [Passive] max1: Enhances your psionic capabilities
- r4c1 Mind Ripple (clvl 20; req energize) [Duration,Magic,Physical,Spell] max25: Aggregate of psionic forces able to bend both space and mind
- r4c3 Psionic Storm (clvl 10; req psionic_scream) [Magic,Spell,Feedback] max25: Creates a tempest of mental energy at the target point
- r5c2 Energize (clvl 15; req psionic_storm) [Healing,Upgrade] max4: Heal yourself with every cast above 10% Mana

## Reward
- r1c1 Prismatic Cloak (clvl 90; req -) [Passive] max15: Reduces incoming elemental and magical damage
- r1c3 Vampiric Icon (clvl 115; req -) [Duration,Physical,Spell] max15: Trace a deadly female glyph with arcane flames
- r3c1 Doom (clvl 90; req -) [Curse,Duration,Fire,Physical,Ultimate] max15: Weaken the body and mind of your foes
- r3c2 Way of the Raven (clvl 90; req -) [Cold,Ultimate,Passive] max15: Enables you to inflict powerful cold attacks
- r3c3 Shadow Flow (clvl 90; req -) [Passive,Ultimate] max15: Flow through combat unhindered by any opponent

## Innate
- r0c0 Bloodbath (Innate) (clvl 1; req -) [Buff,Duration] max0: Enrages you, restoring your life with every kill while active


# Barbarian

## Nomad
- r1c1 Wolf Companion (clvl 1; req -) [Physical,Special] max10: Hunt with your faithful Wolves
- r1c3 Lion Stance (clvl 1; req -) [Magic,Stance] max25: Increases damage dealt and damage received
- r2c2 Ancient Blood (clvl 5; req wolf_companion) [Passive] max25: Increases your Life and Attack Rating
- r3c1 Hunter's Mark (clvl 10; req wolf_companion) [Upgrade] max25: Your Wolves expose weaknesses in enemy defenses
- r3c3 Snake Stance (clvl 10; req lion_stance) [Poison,Stance] max25: Imbues weapons with deadly Poison damage
- r4c2 Mountain King (clvl 20; req ancient_blood) [Passive] max20: Increases Strength, Dexterity, Vitality and Energy
- r4c3 Bear Stance (clvl 15; req snake_stance) [Stance] max25: Greatly increases defensive fortitude
- r5c1 Wolven Guide (clvl 25; req hunters_mark) [Upgrade] max25: Being near your Wolves increases your power
- r5c3 Eagle Stance (clvl 20; req bear_stance) [Stance] max25: Replenish the body and focus the elements
- r6c1 Primordial Hunt (clvl 30; req wolven_guide) [Upgrade] max1: Your Wolves reduce Elemental defenses instead of Physical
- r6c3 Wolf Stance (clvl 25; req eagle_stance) [Stance] max25: Increases Attack, Hit Recovery and Movement Speed

## Earthshaker
- r1c3 Earthquake (clvl 1; req -) [AoE,Attack,Magic,Weapon Damage] max20: Unleash a tremor followed by an aftershock
- r2c1 Upheaval (clvl 15; req thunder_slam) [Upgrade] max5: Adds Physical Damage to your Thunder Slam
- r2c2 Thunder Slam (clvl 10; req earthquake) [Attack,Weapon Damage] max1: Blast out a stunning thunderclap
- r3c3 Leap (clvl 15; req thunder_slam) [Warp] max1: Jump over your foes
- r4c1 Heart of Stone (clvl 20; req thunder_slam) [Passive] max1: Amplifies your Physical prowess and nullifies your Elemental power
- r5c1 Tectonics (clvl 110; req heart_of_stone) [Upgrade] max10: Your Earthquakes trigger Shower of Rocks if powerful enough
- r5c2 Shower of Rocks (clvl 25; req thunder_slam) [Attack,Debuff,Magic,Weapon Damage] max1: A cascade of rocks, damaging and weakening enemies
- r6c3 Aftermath (clvl 50; req ['shower_of_rocks', 1]) [Upgrade] max5: Shower of Rocks is improved by the might of Arreat

## Windcarver
- r1c2 Whirlwind (clvl 1; req -) [Attack,Weapon Damage] max25: Become one with the wind in a dance of death
- r2c1 Precision (clvl 10; req whirlwind) [Upgrade] max8: Makes your Whirlwind attacks more accurate
- r3c3 Savagery (clvl 20; req whirlwind) [Upgrade] max8: Adds Deadly Strike to your attacks during Whirlwind
- r4c1 Stoneskin (clvl 30; req whirlwind) [Upgrade] max8: Increases your defense during Whirlwind
- r5c3 Lifestealer (clvl 40; req whirlwind) [Upgrade] max5: Whirlwind attacks restore life
- r6c1 Executioner (clvl 60; req gale_force) [Upgrade] max1: Improves Whirlwind if wielding a two-handed weapon
- r6c2 Gale Force (clvl 50; req whirlwind) [AoE,Weapon Damage,Upgrade] max1: Your Whirlwind attacks splash to nearby enemies

## Elementalist
- r1c2 Conflux (clvl 1; req -) [Buff,Duration,Weapon Damage] max25: Sacrifice Physical prowess for Elemental power
- r2c2 Iron Spiral (clvl 3; req conflux) [Lightning,Attack,Weapon Damage] max5: A vortex of blades shreds the enemy
- r2c3 Galvanism (clvl 93; req iron_spiral) [Upgrade] max1: Empowers Iron Spiral and Thunderstorm
- r3c2 Elemental Overload (clvl 15; req iron_spiral) [Passive,Duration] max1: Grants Elemental absorption after using a signature skill
- r4c1 Thunderstorm (clvl 15; req elemental_overload) [Lightning,Projectile,Weapon Damage] max5: Electrocutes a large area around you
- r4c2 Deep Freeze (clvl 25; req elemental_overload) [Attack,Cold,Weapon Damage] max5: A concentrated burst of deadly ice
- r4c3 Purifying Flame (clvl 30; req elemental_overload) [Buff,Healing] max5: A restorative cleansing
- r5c2 Primordial Strike (clvl 40; req ['thunderstorm', 1]) [Magic,Attack,Weapon Damage] max5: Discharge the power of the elements

## Warmonger
- r1c2 Stampede (clvl 1; req -) [Lightning,Magic,Physical,Projectile,Weapon Damage] max20: Throw multiple axes in a deadly volley
- r2c1 Snake Bite (clvl 12; req stampede) [Debuff,Poison,Projectile,Weapon Damage] max20: Throwing axe attack that stuns and poisons
- r2c3 Overkill (clvl 12; req stampede) [Projectile,Weapon Damage] max20: Throw a massive shower of axes over a narrow area
- r3c2 Bloodthirst (clvl 40; req [['snake_bite', 1], ['overkill', 1]]) [Passive] max1: Additional bonuses from Life Steal depending on your stance
- r4c1 Mighty Vigor (clvl 50; req bloodthirst) [Passive] max5: Your Strength increases your bloodthirst
- r4c3 Unyielding (clvl 45; req bloodthirst) [Passive,Duration] max5: Gain Physical Resistance after being hit
- r5c1 Aptitude (clvl 120; req bloodthirst) [Passive] max1: Your combat stance becomes more effective with experience
- r5c2 Pillage (clvl 100; req bloodthirst) [Passive] max5: Find extra loot when you slay monsters
- r5c3 Warder (clvl 90; req bloodthirst) [Passive,Duration] max5: Protects your from damage for a short time after blocking
- r6c1 Fortress (clvl 25; req -) [Magic,Projectile,Weapon Damage] max20: Summons a ring of deadly axe thrower towers around you
- r6c2 Citadel (clvl 30; req fortress) [Upgrade] max5: Increases you Maximum Block Chance

## Shaman
- r1c2 Guardian Spirit (clvl 1; req -) [Summon] max20: A spirit who attacks enemies with axe skills
- r2c2 Defender Spirit (clvl 6; req guardian_spirit) [Summon] max20: A spirit who attacks in melee and takes damage for you
- r3c2 Protector Spirit (clvl 12; req defender_spirit) [Summon,Buff] max20: A spirit who attacks in melee and buffs the party
- r4c1 Shamanic Trance (clvl 20; req protector_spirit) [Passive] max1: Improves the combat prowess of your Ancient Spirits
- r4c3 Spirit Reave (clvl 20; req protector_spirit) [Magic,Attack,Duration] max1: Magic damage over time melee attack
- r5c2 Spirit Walk (clvl 25; req ['shamanic_trance', 1]) [Healing,Warp] max25: Teleports you and your minions on target enemy, healing you
- r5c3 Ancestral Endurance (clvl 30; req spirit_reave) [Duration,Upgrade] max1: Increases your damage mitigation after using Spirit Reave
- r6c3 Spirit Bond (clvl 70; req ancestral_endurance) [Upgrade] max2: Spirit Reave's duration increases with your summon count

## Reward
- r1c1 Immortal (clvl 90; req -) [Passive] max15: Avoid attacks in battle and recover more quickly
- r1c3 Thundergod (clvl 115; req -) [Buff,Debuff,Duration,Lightning,Periodic,Weapon Damage] max15: Your attacks stun the target and you emit stun novas
- r3c1 Nephalem Spirit (clvl 90; req -) [Passive,Ultimate] max15: Enhance your weapons with ancestral elemental power
- r3c2 Runemaster (clvl 90; req -) [Passive,Ultimate] max15: Grants a total defense bonus for each rune equipped
- r3c3 Gladiator's Dominance (clvl 90; req -) [Passive,Ultimate] max15: Improves both offensive and defensive prowess

## Innate
- r0c0 Titan's Fortitude (Innate) (clvl 1; req -) [Buff,Duration] max0: Booming shout that briefly turns you into mighty stone


# Druid

## Nature
- r1c2 Harvest (clvl 1; req -) [Poison,Spell,Healing] max25: Harvest the ground, poisoning enemies and restoring life
- r2c1 Infected Roots (clvl 5; req harvest) [Poison,Spell] max25: Grow poisonous roots that infect enemies
- r3c2 Barkskin (clvl 10; req harvest) [Passive] max0: The resiliency of nature imbues your flesh
- r4c3 Devouring Cloud (clvl 15; req barkskin) [Poison,Spell] max25: Advancing contagion that creates deadly acid clouds on impact
- r5c2 Harvesters (clvl 20; req barkskin) [Summon] max25: Ferocious plant creatures with a poison attack
- r6c1 Bloom (clvl 25; req harvesters) [Upgrade] max11: Harvesters gain an aura that increases efficiency for the party
- r6c3 Growth (clvl 35; req harvesters) [Passive] max7: Increased resistances make the Harvesters ripe for battle

## Werewolf
- r1c1 Lunar Assault (clvl 4; req werewolf_form) [Weapon Damage] max1: Your attacks assault your foes with blasts of lunar energy
- r1c2 Werewolf Form (clvl 1; req -) [Morph] max20: Transform into a nocturnal hunter with savage melee abilities
- r1c3 Mana Pulse (clvl 3; req werewolf_form) [Attack,Cold,Duration,Weapon Damage] max1: Gelid melee strike that restores Mana and Stamina
- r2c1 Ceaseless Fury (clvl 6; req harbinger) [Upgrade] max6: A reduced cooldown enables a limitless ferociousness
- r2c2 Harbinger (clvl 5; req werewolf_form) [Cold,Warp Strike,Weapon Damage] max25: Collide with prey in a surge of ravenous hunger
- r3c2 Feed the Pack (clvl 10; req harbinger) [Passive] max25: Reanimate feral wolf spirits and heal your wounds
- r4c1 Twisted Claw (clvl 15; req feed_the_pack) [Cold,Attack,Weapon Damage] max25: Melee hit which unleashes a spiral of damaging twisters
- r4c3 Feral Escalation (clvl 25; req mana_pulse) [Passive] max7: Adds Deadly Strike chance during Wolf form, but causes your Mana to drain even faster
- r6c2 Howl of the Spirits (clvl 50; req feed_the_pack) [Buff,Duration] max10: The feral call echoes in the fury of the hunt

## Wereowl
- r1c2 Earth Talons (clvl 3; req wereowl_form) [Duration,Lightning,Projectile,Weapon Damage] max25: Create a wall of surging spikes below your preys
- r1c3 Wereowl Form (clvl 1; req -) [Morph] max25: Transform into a mythical creature with deadly capabilities
- r2c1 Charged Talons (clvl 9; req earth_talons) [Lightning,Upgrade] max6: The sharp spikes puncture the enemy and shock its body
- r2c3 Ferocity (clvl 6; req wereowl_form) [Upgrade] max25: Your predatory instincts enhance your lethality
- r3c2 Raid (clvl 12; req earth_talons) [Physical,Projectile,Weapon Damage] max25: Sever nearby enemies with a burst of angry birds
- r5c2 Egg Trap (clvl 24; req raid) [Physical,Lightning,Projectile,Weapon Damage] max25: Lay a fiery egg which hatches a flock of predatory birds
- r5c3 Steel Wings (clvl 30; req ['raid', 1]) [Upgrade] max5: Increases your chance to block while in Wereowl Form
- r6c2 Progeny's Blessing (clvl 40; req egg_trap) [Duration,Upgrade] max7: Egg Traps empower you upon hatching

## Werebear
- r1c1 Werebear Morph (clvl 1; req -) [Morph] max25: Transform into a deadly werebear with exceptional life and damage
- r1c2 Rend (clvl 4; req werebear_morph) [Physical,Attack,Weapon Damage] max25: Impale your enemies on a burst of spines
- r2c1 Bestial Potency (clvl 5; req werebear_morph) [Upgrade] max5: The magic pervading the Werebear form slows down your prey
- r3c2 Ravage (clvl 15; req rend) [Attack,Duration,Fire,Weapon Damage] max25: Tears through a large area causing massive gore explosions
- r3c3 Wildfire (clvl 10; req rend) [Melee Spell,Fire] max25: Your unrelenting might burns as wildfire through demonic ranks
- r4c1 Primal Dominance (clvl 15; req bestial_potency) [Upgrade] max3: Your bestial senses boost battle proficiency
- r5c2 Idol of Scosglen (clvl 20; req ravage) [Buff,Duration,Fire,Weapon Damage] max15: Transmutes the surrounding air into a layer of impervious stone
- r5c3 Ancestral Protection (clvl 25; req idol_of_scosglen) [Upgrade] max5: A blessing from Fiacla-Gear. Become unbreakable like the ridges of Scosglen under its cold storms
- r6c1 Hunger (clvl 30; req primal_dominance) [Passive] max20: Recover lost life by eating your enemies
- r6c3 Ancestral Force (clvl 40; req idol_of_scosglen) [Weapon Damage,Upgrade,Periodic] max1: A blessing from Bul-Kathos. Emit heavy shockwaves like the winds of Scosglen against its invaders

## Hunter
- r1c2 Steady Shot (clvl 1; req -) [Fire,Projectile,Weapon Damage] max20: Focuses the hunter for more complex shots
- r2c1 Cascade (clvl 3; req steady_shot) [Duration,Fire,Projectile,Weapon Damage] max20: Rains a volley of arrows on a large area
- r2c2 Erupting Strike (clvl 1; req ['cascade', 1]) [Upgrade] max5: Increases the Fire damage of your hunter skills
- r2c3 Heartseeker (clvl 1; req steady_shot) [Fire,Projectile,Weapon Damage] max20: Magical homing arrows seek out your foes
- r3c2 Bear Companion (clvl 20; req erupting_strike) [Summon] max25: Hunters are bonded to an animal from a your age
- r3c3 Primal Bond (clvl 30; req bear_companion) [Passive] max8: Increases Weapon Physical damage based on summon resists
- r4c2 Heart of the Pack (clvl 25; req bear_companion) [Buff,Duration,Passive] max4: The link with your companion manifests as a powerful party buff
- r5c2 Pathfinder (clvl 35; req heart_of_the_pack) [Passive] max25: Increases your damage and mobility
- r6c2 Tracking (clvl 70; req pathfinder) [Passive] max1: The expertise of a hunter traces your path to greater heights

## Seer
- r1c1 Ember Spirit (clvl 1; req -) [Fire,Spell] max25: Set the path for the blind charge of a fiery spirit
- r2c3 Hunting Banshee (clvl 8; req -) [Cold,Spell] max25: An icy wraith tracks down nearby enemies
- r3c2 Pagan Rites (clvl 12; req ['hunting_banshee', 1]) [Spell,Healing] max10: Engulfs corpses in flames, healing you with each sacrifice
- r4c1 Rain of Fire (clvl 20; req ember_spirit) [Fire,Spell] max25: Target enemy as a focus for a slowly expanding rain of embers
- r4c2 Spiritual Alignment (clvl 15; req pagan_rites) [Passive] max0: Increases your Fire and Cold Spell damage
- r5c1 Armageddon (clvl 30; req ['spiritual_alignment', 1]) [Fire,Buff,Duration,Periodic] max25: Rain meteors from the sky to obliterate your foes
- r5c3 Frigid Domain (clvl 30; req spiritual_alignment) [Cold,Buff,Duration,Periodic] max10: Conjure a field of frozen air that slows nearby enemies

## Reward
- r1c1 Mythal (clvl 90; req -) [Debuff,Duration] max10: Field of wild magic that pierces resistances
- r1c3 Symbiosis (clvl 115; req -) [Buff,Duration] max15: Harmony with nature allows druids to develop the traits of Scosglen's wilderness
- r3c1 Vine Companion (clvl 90; req -) [Buff,Poison,Special Summon,Ultimate] max15: Invoke a poisonous ally that petrifies enemies and empowers you
- r3c2 Survival Instinct (clvl 90; req -) [Passive,Ultimate] max15: Survival in harsh conditions has taught you well
- r3c3 Faerie Fire (clvl 90; req -) [Buff,Duration,Weapon Damage,Ultimate] max15: Protects your and leaves a trail of dazzling lights that damage enemies

## Innate
- r0c0 Mark of the Wild (Innate) (clvl 1; req -) [Buff,Duration] max0: Invoke the power of the wild to strengthen self or target ally

## 2. What open sources say about builds
Open sources found are too thin for reliable build write-ups (skill order, attribute allocation, gear, merc, leveling). Official forum guides (where such content lives) are blocked. I am NOT filling gaps. What exists:

### Balance changes in 2.14.0 that affect build choice (source: https://github.com/azadix/medianxl-db/blob/HEAD/public/patch_notes/2.14.0.md, 2026-09-04)
- Endgame (Heroic Rifts 133+, Sescheron's Destroyer, Samael, Deimoss, Heart of Darkness): monsters no longer use player absorb vs Fire/Cold/Lightning; maxed elemental pierce Fire/Cold/Lightning/Poison now up to 2.5x physical damage; Magic up to 1.2x physical.
- Amazon Bow: Trinity Arrow reworked (spawns homing ring of arrows on landing); Dragonlore reworked (max base level 1; -1% enemy fire/light/cold res per base level of Trinity Arrow and Barrage up to 50%; +1% phys res per 2 points in Bow actives up to 25%; +5% weapon physical damage per base level of Wyrmshot and Phalanx); Phalanx archer duration halved (+0.04s per base level); Wyrmshot now converts to magic, shoots twice per target; Rapid Wyrmshot is now baseline in Bow tree (needs Keen Sight, clvl 120); War Spirit now also benefits Bow Amazons at base level >= 5.
- Amazon Blood: Fire Elementals Fire Cannonade on death 30% (was 25%), +2% Fire Spell damage and Fire Pierce per base level (was 1%); Unstable Essence drains 2%/s life and cuts Fire Elementals cooldown 20%; Magic Missiles faster target acquisition. Amazon Storm: Power Shift inherits 100% of Hammer of Zerae lightning damage (was 90%).
- Assassin Traps: Shockwave Trap and Incineration Trap now mutually exclusive; Catalyst Trap and Beacon mutually exclusive (Beacon is now an active skill, 8s cooldown, clvl 20); Negative Charge renamed Deadly Constructs (+6% pierce to both traps); Artifice Mastery requires both chosen traps + Subterfuge at base level 15.
- Assassin Claw: Noctule reworked (area bats); Summon Familiars now castable (6s cooldown); Vampiric Strike now an active skill (max base level 5, extra projectiles after Blink / during Vampiric Icon); new upgrade Fanged Assault. Psionic: Mind Ripple area +50%, damage +12%. Naginata: Backstab converts 80% physical to magic. Reward: Shadow Flow replaces Beacon as reward skill.
- Barbarian Warmonger: Stampede axes explode into 6 spikes (was 7); Snake Bite always max damage (~+24% avg), gains 1% damage multiplier per 1% poison pierce above 199; Bloodthirst Eagle Stance pierce conversion 100% (was 150%). Shaman: Spirit Reave ~15% more total hits. Earthshaker: Thunder Slam unusable unarmed. Nomad: Bear Stance also gives Summon Physical Resist.
- Druid Seer: Spiritual Alignment raises Armageddon (+44%) and Frigid Domain (+30%) activation frequency in human form. Hunter: Heartseeker hits up to 32 times (weapon damage 99%); Bear Companion no longer takes your Physical Resist. Werebear: Werebear Morph -30% activation frequency; Primal Dominance max base level 3. Werewolf: Lunar Assault is a new buff skill (Moon Strike trigger); Mana Pulse now also deals radial weapon damage; Harbinger next-hit delay 2 (was 3), ~33% more potential DPS.

### Build names seen in open sources (leads only, not verified, not Sigma-2.14 era)
- Community tier thread "Starter Tier List for Season 35" on forum.median-xl.com (t=78735) - seen only as a WebSearch snippet, page unopened, date/version unknown: Tier 1 incl. Bow/Physical Amazon, Claw Assassin, Psionic Assassin, Werewolf Druid, Poison Druid, Storm/Hammer / Storm/Caster / Blood Magic Missiles Amazon, Earthquake Barbarian (best leveling); Tier 2 incl. Javelin Amazon, Spear Amazon, Naginata Assassin, Throwing/Scorpion Blade Assassin, Trap Assassin, Elementalist. Also snippet: RPGHQ thread (rpghq.org t=1653) ranks Earthquake Barbarian, Werewolf Druid, Claw Assassin top; undated.
- YouTube "[Median XL] 7 Builds to Start Season 34" (https://www.youtube.com/watch?v=YrG9-0r20ao, published 2023-07-06; description opened): lists Werewolf Druid, Bow Amazon, Poison Throw Assassin, Summon Barb among 7 starter builds; links to forum guides: Siosilvar's Phys Werewolf Druid (forum t=78976), Grazitz' Summon Barb (t=79260) - not opened. Description says the only BowZon guide was "quite outdated".
- YouTube "Median XL Cold Werewolf Build Guide" (https://www.youtube.com/watch?v=Fkxmw9tegao, published 2022-11-19; description opened: calls it a melee build, written guide by MetalMusicMan forum t=58185, armoury link tsw.vn.cz/char/SuppaWolf). Pre-2.14.
- YouTube "Poison Throw Assassin - Median XL 2.4 Season 32" (https://www.youtube.com/watch?v=dJY2hHTlC6U, published 2022-12-02; ranged poison throwing build). Pre-2.14, Throwing tree has since changed.
- Fan site slashingcreeps.com "Barbarian Endgame Median XL 2.0 Build" - snippet only, ~2.0 era, outdated.
Videos' actual contents (skill points, gear) were not read (no transcripts).

### Tools that carry full builds (not read here)
- https://github.com/azadix/medianxl-db (planner), https://github.com/DanielHuntr/median-xl-runetool (README says Builds page generates level-150 starter builds), skillplan.median-xl.com (blocked domain, per search snippet).

## 3. Class tips / pitfalls (only what data/patch notes support)
- Respec-relevant: reward-tree skills need clvl 90-130; Specialization (Mastery, clvl 125) raises the skill cap of active non-Ultimate skills; Vampiric Strike "does not benefit from specialization" (patch note 2.14.0).
- Mutual exclusions in the Assassin Traps tree (Shockwave vs Incineration; Catalyst vs Beacon) - plan the pair before spending points; Artifice Mastery needs both chosen traps + Subterfuge at base level 15.
- Elemental/poison builds are advantaged vs physical in late endgame (see 2.14.0 note above); Barbarian "Heart of Stone" tree skill nullifies Elemental power (data description) - conflicts with elemental pierce scaling.
- Tree descriptions in data are in-game text and some look inconsistent (e.g. Naginata "Execution" text mentions Broadside; Druid "Seer"/Amazon "Great Hunt" descriptions short). Treat as raw.

## 4. Unverified / conflicting / version-specific
- Everything build-related (allocation, attributes, gear names, mercenary, leveling path, difficulty): NOT available from open sources; needs official forum guides (blocked) - confirmed gap, not researched.
- Roles (main attack / buff / utility) per skill: not in data; inferred only where patch notes call skills active/buff.
- Skill numbers (damage, synergies, mana cost): present in skills.json (scalingConstants/synergy formulas) but not extracted; formulas are raw expressions and would need the in-game/planner tooltip to read correctly.
- Version: 2.14.6 (2026-10-02) latest in the community repo only; the official site/changelog could not be checked. A WebSearch snippet mentioned "Sigma 2.6.7" patch notes on the forum, which conflicts with the repo's 2.14 numbering; likely an older thread (2.0.x-2.6.x are older in the repo), but unconfirmed.
- Amazon level-18 exclusivity rule: from a docs.median-xl.com search snippet only; unopened, and no level-18 skills appear in the 2.14 data.
- Tier lists/YouTube builds above are 2022-2023 and predate 2.14 reworks (Trinity Arrow, Dragonlore, Traps, Claw, Werewolf) - likely outdated.
- Data repo is a third-party planner; may lag or contain mistakes versus the game.
