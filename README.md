# Pipes & Power-Ups

By **ZacMods**. A mod for **Minecraft Java 1.21.5** that adds some classic platformer ideas.

**This is the Forge version** (branch `forge/1.21.5`). The Fabric and NeoForge versions live on the other branches; all of them have the same features.

What's in it:

- **Question Blocks**: glowing blocks float 3 blocks above the ground in the Overworld, alone or in rows with bricks. Jump into one from below, punch it or right-click it and a prize pops out: usually emeralds, sometimes a Power Shroom, a Fire Flower, a Mini Mushroom, gold nuggets or ingots, lapis lazuli, a random helpful potion, a Golden Apple or (rarely) a Star. Very rarely it's an Enchanted Golden Apple. Then it turns into an Empty Block.
- **Bonk Bricks**: the bricks in those rows. Jump into them from below to smash them, but only while you're full size. When you're small you just bump your head.
- **Coin Blocks**: hidden among the bricks and look exactly like them. Every hit pops out an emerald, 8 in total, before it turns into an Empty Block.
- **Beanstalk Blocks**: look exactly like question blocks. Hit one and a beanstalk drops to the ground and grows about 26 blocks into the sky. Climb it (like a ladder) to a round cloud island with prize blocks floating above it.
- **Flagpoles**: tall green poles with a flag, standing on an Empty Block out in the world. Jump onto the pole to slide the flag down and win emeralds: the higher you grab it, the more you get (up to 8). Grab the gold ball at the very top for a 1-Up. Each flag can be won once, and only flags that came with the world give prizes, so breaking a flag and putting it back up doesn't work. Flags come in 8 designs; right-click one to change its picture.
- **Hidden Blocks**: invisible blocks floating in the air that you can walk and fall right through. Jump into one from below and it appears with a prize inside: often a 1-Up, a Star, a Mega Mushroom or a Mini Mushroom. The only clue is a tiny sparkle now and then.
- **Ground Pound**: while in the air (at least a block above the ground), press crouch to slam straight down. It smashes Bonk Bricks under you (when full size), hits question and coin blocks under you, and hurts monsters standing nearby. No fall damage.
- **Springboards**: step on one to be launched about 6 blocks into the air. Crouch to stand on it without bouncing. You never take fall damage landing on a springboard, or in the 5 seconds after a launch.
- **Stomping**: fall onto a monster's head (zombie, creeper, spider, slime...) and it takes 5 hearts of damage while you bounce back up. It doesn't work on animals or villagers. Tall monsters can't be reached from flat ground with a normal jump, so jump down onto them from a block or ledge.
- **Warp Pipes**: green 2x2 pipes stick out of the ground wherever a big cave lies below. The pipe goes straight down, then turns sideways so it comes out of the cave *wall* (you don't fall from the ceiling). **Hold crouch** on top of the pipe, or in front of the side opening in the cave, to warp to the other end.
- **Shrinking & Power Shrooms**: when your health drops below half, you shrink to half size. Eat a **Power Shroom** to grow back to full size and get fully healed. Dying also brings you back at full size.
- **Fire Flower**: right-click to throw fireballs that bounce along the ground and set monsters on fire. They never set blocks on fire. A Fire Flower wilts after 64 throws.
- **1-Up Shroom**: keep one anywhere in your inventory. If you would die, one gets used up instead: you're fully healed, keep all your stuff, and get 3 seconds of Star Power to escape. It can't save you from falling into the void.
- **Mega Mushroom**: each one doubles your size, up to 3 in a row: 2x, then 4x, then 8x. Each one also resets the timer to 15 seconds. Nothing can hurt you, monsters you walk into get knocked out, and prize blocks you walk into get hit. Bigger means faster, higher steps and jumps, longer reach, and more things you smash just by walking:

  | Mushrooms | Size | Walks up | Jumps | Speed | Smashes |
  | --- | --- | --- | --- | --- | --- |
  | 1 | 2x | 1 block | about 2½ blocks | 1.5x | leaves, grass, flowers, Bonk Bricks |
  | 2 | 4x | 2 blocks | about 4½ blocks | 2x | + logs (trees), cactus, bamboo, ice, giant mushrooms |
  | 3 | 8x | 4 blocks | about 8 blocks | 3x | + dirt, grass blocks, sand, gravel, snow, clay |

  Crafted blocks (planks, stone, bricks, glass and so on) and anything with an inventory are never smashed, so most builds are safe. Builds made of logs or dirt are not. Logs and bricks drop as items; everything else just disappears. When Mega wears off you go straight back to regular size.
- **Mini Mushroom**: eat one to shrink to quarter size for 20 seconds. You fit through half-block gaps (under slabs), fall slowly, jump about 2½ blocks (still enough to hit a question block from below) and never take fall damage. The catch: the first hit you take ends it, and you can't smash Bonk Bricks while Mini. Eating one ends Mega, and eating a Mega Mushroom ends Mini.
- **Propeller**: right-click for a big spinning jump straight up, then float gently down. No fall damage.
- **Colored pipes**: right-click a warp pipe opening with any dye to color it. A colored pipe takes you to the nearest other pipe of the same color, however far away, so you can build your own fast-travel network. Normal green pipes still go to the other end of the pipe.
- **Emerald and 1-Up counter**: the top-left corner of the screen shows how many emeralds and 1-Ups (lives) you're carrying.
- **8-bit sounds**: coins, power-ups, shrinking, pipes, stomps, fireballs, springboards, ground pounds, 1-Ups, beanstalks, flagpoles and more all have their own original sounds, and the Star plays its own 10-second tune.
- **Star**: right-click for 10 seconds of Star Power. Nothing can hurt you, you run fast and sparkle, and any monster you touch gets knocked out.

## Getting the .jar file

You need to build the mod once to get the file Minecraft loads. Pick one way.

### Option A: let GitHub build it (no software to install)

Every push to this repository builds the mod automatically. Open the **Actions** tab, click the newest green "build" run, scroll down to **Artifacts** and download it. Inside the zip is `pipes-and-powerups-1.1.0+1.21.5-forge.jar`.

### Option B: build it on your computer

1. Install **Java 21** or newer (for example "Eclipse Temurin 21" from adoptium.net).
2. Open a terminal in this folder and run:
   - Windows: `gradlew.bat build`
   - Mac/Linux: `./gradlew build`
3. The mod is at `build/libs/pipes-and-powerups-1.1.0+1.21.5-forge.jar`.

`./gradlew runClient` starts Minecraft with the mod already loaded, which is handy for testing.

If the build stops with errors, copy the error text and send it back to Claude to fix.

## Playing it

1. Make a **Minecraft 1.21.5** instance with the **Forge** loader (the CurseForge app, Prism Launcher and the Forge installer from files.minecraftforge.net all work). Use Forge 55.0.24 or newer (the first 1.21.5 build that lets mods add to the HUD). No other mods are needed.
2. Add `pipes-and-powerups-1.1.0+1.21.5-forge.jar` to the instance's `mods` folder.
3. Start the game and **create a new world**. Question blocks and pipes only appear in land that is generated after the mod is installed. In an old world, travel to areas you haven't visited yet.

Handy commands for testing (cheats on):

- `/give @s pipesandpowerups:power_shroom`
- `/give @s pipesandpowerups:question_block`
- `/give @s pipesandpowerups:fire_flower`
- `/give @s pipesandpowerups:star`
- `/give @s pipesandpowerups:coin_block`
- `/give @s pipesandpowerups:hidden_block`
- `/give @s pipesandpowerups:springboard`
- `/give @s pipesandpowerups:one_up`
- `/give @s pipesandpowerups:mega_mushroom`
- `/give @s pipesandpowerups:mini_mushroom`
- `/give @s pipesandpowerups:beanstalk_block`
- `/give @s pipesandpowerups:propeller`
- `/give @s pipesandpowerups:flagpole 10` (plus `flagpole_top` and `flag`)
- `/damage @s 12` (drops you below half health so you shrink)

## Crafting

| Item | Recipe |
| --- | --- |
| 8 Warp Pipe | 6 copper ingots in an H shape with green dye in the middle |
| 2 Warp Pipe Opening | 2 Warp Pipes + black dye (shapeless) |
| Power Shroom | red mushroom surrounded by 8 gold nuggets |
| Fire Flower | poppy in the middle, coal on the 4 sides, gold nuggets in the 4 corners |
| Star | diamond in the middle, gold ingots on the 4 sides, glowstone dust in the 4 corners |
| 4 Bonk Bricks | 4 brick blocks in a square |
| 2 Springboards | iron ingots in the top and bottom rows, slimeballs in the middle row |
| 1-Up Shroom | brown mushroom surrounded by 8 emeralds |
| Mega Mushroom | Power Shroom surrounded by 8 gold ingots |
| Mini Mushroom | Power Shroom surrounded by 8 lapis lazuli |
| Propeller | feather, iron ingot, feather on top; a stick under the iron |
| 6 Flagpoles | 3 iron ingots stacked vertically |
| Flagpole Top | gold ingot on top of an iron ingot |
| Flag | stick next to white wool |
| 3 Clouds | white wool, feather, white wool in a row |

To build your own flagpole: an Empty Block (or anything) at the bottom, flagpoles stacked on it, a Flagpole Top on the pole, and a Flag placed by clicking the side of the pole near the top. Your own flagpoles slide the flag down with the music, but don't give emeralds.

Pipes you build yourself work too: connect two openings with warp pipe blocks in any shape, then crouch on one end. Openings face away from the block you click when you place them.

Question Blocks, Coin Blocks, Hidden Blocks and Beanstalk Blocks can't be crafted, so they can't be used to make free emeralds. They come only from world generation or creative mode.

## Changing things

- **Prizes**: `src/main/java/com/zacmods/pipesandpowerups/QuestionBlockRewards.java`. Add a line with the item, the amount range and how common it is. The potions a block can give are in the `POTIONS` list in the same file.
- **How often blocks and pipes appear**: `src/main/resources/data/pipesandpowerups/worldgen/placed_feature/*.json`. `"chance": 8` means about once every 8 chunks. Bigger number = rarer.
- **When you shrink and how small**: the two numbers at the top of `PowerUpHandler.java`.
- **Stomp damage and bounce height**: the numbers at the top of `StompHandler.java`.
- **Fireball damage and bounces**: the top of `entity/FireballEntity.java`. Throws per Fire Flower: `durability(64)` in `ModItems.java`.
- **Ground pound strength and reach**: the numbers at the top of `GroundPoundHandler.java`.
- **Springboard height**: `LAUNCH_SPEED` in `block/SpringboardBlock.java`.
- **Mega sizes, speed, steps, jumps and what gets smashed**: the tables at the top of `MegaEffect.java`.
- **Mini length, size and floatiness**: `DURATION_TICKS`, `SIZE_ADD` and `GRAVITY_MULTIPLY` at the top of `MiniEffect.java`.
- **Mega length**: `DURATION_TICKS` in `MegaEffect.java` (20 ticks = 1 second).
- **Beanstalk height and island size**: the top of `BeanstalkGrower.java`.
- **Flagpole prize**: `MAX_EMERALDS` in `FlagpoleHandler.java`.
- **Propeller lift**: `LIFT` in `item/PropellerItem.java`.
- **Sound volume**: the `"volume": 0.5` values in `src/main/resources/assets/pipesandpowerups/sounds.json` (1.0 = full, 0.5 = half).
- **Sounds**: replace any `.ogg` file in `src/main/resources/assets/pipesandpowerups/sounds/` with your own (mono, Ogg Vorbis), keeping the same file name.
- **Star length**: `DURATION_TICKS` in `item/StarItem.java` (20 ticks = 1 second).
- **Which patterns of blocks float in the sky**: `PATTERNS` in `world/QuestionBlockFeature.java`.
- **Names shown in game**: `src/main/resources/assets/pipesandpowerups/lang/en_us.json`.
- **Textures**: the 16x16 PNGs in `src/main/resources/assets/pipesandpowerups/textures/`.

## Publishing on CurseForge

Upload the jar as a file on the CurseForge project: game version **1.21.5**, loader **Forge**, Java **21**. It has no required dependencies. Keep other companies' game names and characters out of the title, summary and images; this mod uses its own names and original art and sounds.

## Minecraft versions

Each jar works with one Minecraft version (and that version's hotfixes, like 26.4.1 or 26.1.2). The jar name ends in the version it's for.

| Minecraft | Fabric branch | NeoForge branch | Forge branch | Jar name ends in |
|---|---|---|---|---|
| 26.4 | `main` | `neoforge/26.4` | `forge/26.4` | `+26.4.jar` / `+26.4-neoforge.jar` / `+26.4-forge.jar` |
| 26.3 | `26.3` | `neoforge/26.3` | `forge/26.3` | `+26.3.jar` / `+26.3-neoforge.jar` / `+26.3-forge.jar` |
| 26.2 | `26.2` | `neoforge/26.2` | `forge/26.2` | `+26.2.jar` / `+26.2-neoforge.jar` / `+26.2-forge.jar` |
| 26.1 | `26.1` | `neoforge/26.1` | `forge/26.1` | `+26.1.jar` / `+26.1-neoforge.jar` / `+26.1-forge.jar` |
| 1.21.11 | `1.21.11` | `neoforge/1.21.11` | `forge/1.21.11` | `+1.21.11.jar` / `+1.21.11-neoforge.jar` / `+1.21.11-forge.jar` |
| 1.21.10 | `1.21.10` | `neoforge/1.21.10` | `forge/1.21.10` | `+1.21.10.jar` / `+1.21.10-neoforge.jar` / `+1.21.10-forge.jar` |
| 1.21.9 | `1.21.10` | | | `+1.21.10.jar` |
| 1.21.8 | `1.21.8` | `neoforge/1.21.8` | `forge/1.21.8` | `+1.21.8.jar` / `+1.21.8-neoforge.jar` / `+1.21.8-forge.jar` |
| 1.21.6 and 1.21.7 | `1.21.8` | | | `+1.21.8.jar` |
| 1.21.5 | `1.21.5` | `neoforge/1.21.5` | `forge/1.21.5` | `+1.21.5.jar` / `+1.21.5-neoforge.jar` / `+1.21.5-forge.jar` |
| 1.21.4 | `1.21.4` | `neoforge/1.21.4` | `forge/1.21.4` | `+1.21.4.jar` / `+1.21.4-neoforge.jar` / `+1.21.4-forge.jar` |
| 1.21.3 | `1.21.3` | `neoforge/1.21.3` | `forge/1.21.3` | `+1.21.3.jar` / `+1.21.3-neoforge.jar` / `+1.21.3-forge.jar` |
| 1.21.2 | `1.21.3` | | | `+1.21.3.jar` |
| 1.21.1 | `1.21.1` | `neoforge/1.21.1` | `forge/1.21.1` | `+1.21.1.jar` / `+1.21.1-neoforge.jar` / `+1.21.1-forge.jar` |
| 1.21 | `1.21.1` | | | `+1.21.1.jar` |

NeoForge for the 26.1 line is only made for 26.1.2, so the NeoForge 26.1 jar needs Minecraft 26.1.2. The Forge 26.1 jar works on 26.1, 26.1.1 and 26.1.2. Every NeoForge and Forge 1.21 jar needs exactly the version in its name: those loaders only made finished releases for 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10 and 1.21.11. Some Fabric 1.21 jars cover a few versions that are close enough to share one; the table says which.

To build an older version, run the build on that version's branch (Actions tab → pick the branch), or check it out and run `./gradlew build`.

When the next Minecraft version comes out, first copy `main` to a branch named after the current version (for example `26.4`), then update `main` to the new version. Players on older versions can keep using the older files on CurseForge.

## How the Forge version differs from the Fabric one

The game code (blocks, items, power-ups, handlers, world generation) is the same file for file. Only the parts that talk to the mod loader differ:

- `PipesAndPowerUps.java`: the Forge entry point. Forge only lets a mod add blocks while it registers blocks, items while it registers items, and so on, so each `Mod*` class is loaded at its own registry's turn. It also starts `client/PipesAndPowerUpsClient.java` on a client.
- `ModBlocks.java` and `ModItems.java`: the block items are made in `ModBlocks.registerItems()` (Forge registers all blocks before any item), and the creative tab is added in `ModItems.registerCreativeTab()`.
- `event/`: small stand-ins for the Fabric API events the handlers use (`ServerTickEvents`, `UseBlockCallback`...). `event/ForgeEvents.java` fires them from Forge's events, so the handlers only differ in their `import` lines.
- `BreakRules.java`: asks other mods through Forge's block-break event.
- `client/PowerUpHud.java`: adds the counter as a Forge HUD layer.
- `data/pipesandpowerups/forge/biome_modifier/`: adds the question blocks, pipes and flagpoles to every Overworld biome (Fabric does this in `ModWorldGen.java`).
- `src/main/resources/META-INF/mods.toml` replaces `fabric.mod.json`, and the build uses ForgeGradle instead of Loom.

To bring a change over from Fabric, copy the changed game files across and keep the files listed above.

## License

MIT, Copyright (c) 2026 ZacMods. See `LICENSE`.
