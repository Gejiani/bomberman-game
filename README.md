# Bomber Quest
# Project Overview
Bomber Quest is a 2D game inspired by the classic "Bomberman," designed to challenge players with strategic bomb placement and enemy evasion. Navigate through a whole map, destroy walls, defeat enemies, and escape through a hidden exit while enhancing gameplay with power-ups. The game is built using the libGDX framework and supports loading custom map files for dynamic gameplay.

## Project Structure
### Core Packages
- **de.tum.cit.ase.bomberquest**
    - `.audio`: Music and sound effects
    - `.map`: Game objects and map management
    - `.screen`: Game screens and UI
    - `.texture`: Asset management

### Key Classes
- **BomberQuestGame**: Main game class
- **GameMap**: Map and object management
- **GameScreen**: Main gameplay renderer
- **MenuScreen**: Menu system
- **Player**: Player logic and controls
- **Enemy**: AI and enemy behavior
- **Bomb**: Explosion mechanics

## Code Structure
The codebase is structured into multiple classes, each responsible for specific aspects of the BomberQuest game. Below is the UML diagram representation of the main components.
![Game Screenshot](assets/UML.png)
---

## Assets & Resources
### Audio System (MusicTrack.java)
- **Background Music**:
    - Menu theme: `puzzlemenu.ogg`
    - Gameplay: `background2.mp3`
- **Sound Effects**:
    - Power-Up collection: `ConCurrentPowerUp.ogg`, `BlastRadiusPowerUp.ogg`, `spell2.wav`, `magical_2.ogg`
    - Combat: `Explosion.wav`, `enemydie.wav`
    - Game States: `lose.ogg`, `win.wav`

### Textures & Sprites
- **Sprite Sheets**:
    - `character.png`: Player animations (16x32 grid)
    - `mobs.png`: Enemy sprites (16x16)
    - `objects.png`: Game objects (16x16)
    - `original-bomberman.png`: Bomb and explosion effects (16x16)
    - `basictiles.png`: Map tiles (16x16)
    - `things.png`: Additional objects (16x16)
- **Animations**:
    - Player: 4-directional walking animations
    - Enemies: 4-directional movement
    - Bombs: Placement and explosion sequences
    - Power-ups: Visual effects

---

## Core Features
### Map System
- Custom map loading using `.properties` files
- **Walls**:
    - Indestructible walls block all movement and explosions.
    - Destructible walls can be destroyed with bomb blasts and may hide power-ups or the exit.
- **Entrances and Exits**:
    - The player starts at the entrance and must find the hidden exit to win.
    - The exit is randomly hidden under a destructible wall and only unlocks after defeating all enemies.
- Support for multiple map layouts
- Map camera following player within 80% screen space

### Player Mechanics
- Four-directional movement (Arrow keys)
- Bomb placement (Space bar)
- Power-up collection system
- Life system
- Collision detection with enemies and explosions

### Bomb System
- Bombs explode in a cross pattern after a 3-second timer.
- Four-directional blast propagation
- Blast stops at indestructible walls
- Dynamic blast radius (1-8 tiles)
- Concurrent bomb placement system (1-8 bombs)

### Enemy System
- Path-finding algorithm when near player
- Enemy bomb placement capability
- Enemy dies by explosions
- Dynamic movement patterns
- Dynamic enemy count tracking
- Win/lose mechanic based on defeating all enemies

### Power-up System
- **Blast Radius Power-up**: Increases explosion blast radius
- **Concurrent Bomb Power-up**: Increases the number of bombs a player can place simultaneously
- **Speed Power-up**: Enhances player movement speed
- **Heart Power-up**: Provides extra life (Maximum 5 lives)
- Power-ups are hidden under destructible walls, but Speed and Heart Power-ups are randomly placed.

---

## Point System
- **Dynamic scoring system**:
    - +100 points per enemy defeated
    - +200 points per heart power-up collected
    - -200 points per heart lost
- Points tracked in real-time via HUD
- Final score shown on victory/game over screen

---

## Menu Screen
- Main menu features:
    - **"Go To Game" button** with map selection:
        - Map 1
        - Map 2
        - Custom Map (file chooser)
    - **"Continue Game" button**
    - **"Exit Game" button**
- Background music and mountain parallax background
- Proper screen scaling and viewport management

## Game Screen
- **Main gameplay rendering**:
    - Dynamic camera following player
    - Map rendering with proper scaling
    - Entity animations
    - Bomb and explosion effects
- **Game states**:
    - Active gameplay
    - Game Over screen:
        - Final score display
        - Return to menu option
    - Victory screen:
        - Score display
        - Congratulations message
- ESC key handling for pause menu
- Support for window resizing
- Screen transitions

---

## Game UI & HUD
- Real-time display of:
    - Bomb blast radius
    - Concurrent bomb limit
    - Countdown timer:
        - Increase by 10 seconds for each enemy killed.
    - Enemy count
    - Victory status
    - Heart count
- Pause menu (ESC key)
- Victory/Game Over screens

---

## Additional Features
- **Pathfinding to chase player**
  - Enemy AI implementation for player tracking and movement
    - Create enemy movement calculation in Enemy class tick() method
    - Calculate distance between enemy and player:
      - Get distance in X and Y directions
      - Calculate total distance using Pythagorean theorem
    - Implement chase logic:
      - If distance < 3f units, enemy moves towards player using calculated vector
      - Movement speed scales with direction vector (velocity = direction * speed)
    - Implement default movement:
      - When player is out of range, move in sine/cosine pattern
      - Use elapsedTime to create periodic movement

- **Ｒandom Bomb placement by enemies**
  - Add enemyRandomPlaceBomb() method in GameMap class
    - For each enemy in the game:
      - Generate random probability check (Math.random() < 0.0001)
      - If check passes, create new bomb at enemy position
      - Add bomb to enemyBombs list
    - Create separate list for enemy bombs
      - Track and update enemy bombs separately from player bombs
      - Maintain same explosion mechanics but with fixed radius
    - Enemy bomb explosion rendering in GameScreen
      - In renderMap() method:
        - For each enemy bomb:
          - Draw base bomb texture
        - When exploded:
          - Draw explosion center texture
          - Check four directions (up, down, left, right)
        - For each direction:
          - Calculate target coordinates
          - Check for wall obstruction
          - Draw appropriate explosion texture if not blocked
    - Enemy bomb collision detection
      - Check for obstacles in each direction
      - Block explosion at indestructible walls
      - Destroy destructible walls
      - Damage player if within explosion range
      - Remove enemies if within explosion range
- **Speed Boost Power-Ups: No upper limit and randomly placed in the map**
  - Speed power-ups have been created and can be picked up by the player, with no maximum limit on speed increase.
    - Create the FastPowerUp class
    - In the player class, create the pickFastPowerUp method that increases player speed
      - Iterate Over Speed Power-Ups:
        Loops through the list of FastPowerUp objects on the game map in reverse order.
      - Check for Proximity:
        If the player's position (this.getX(), this.getY()) is within 0.5 units of a FastPowerUp's position, the power-up is considered "picked up."
      - Play Sound Effect:
        Resets and plays the FASTPOWERUP sound effect when a power-up is collecte
      - Increase Player Speed:
        Increments the player's speed by 0.5 with no upper limit.
      - Remove and Destroy Power-Up:
        Removes the FastPowerUp from the game map and destroys its associated physical body.
  - Make the Speed Power-ups randomly under the destructible walls
    - In the gameMap class, create the randomFastPowerUp method: randomly assigns FastPowerUp items to destructible walls under specific conditions
      - Filter Eligible Walls:
        Filters destructible walls that do not already have a BlastRadiusPowerUp, ConcurrentBombPowerUp, or HeartPowerUp.
      - Random Selection:
        Uses a Random object to assign a 10% probability (random.nextDouble() < 0.1) to each eligible wall for receiving a FastPowerUp.
      - Assign Speed Power-Up:
        For each selected wall, the setHasFastPowerUp(true) method marks the wall as containing a FastPowerUp.
      - add this method in the loadMap method
- **Heart Power-Ups: Maximum of five lives and randomly placed in the map**
  - Heart power-ups have been created and can be picked up by the player, but there is a limit of 5 and then they cannot be picked up unless the player loses a life.
    - Create the HeartPowerUP class
    - In the player class, create the pickHeartPowerUp method and set the maximum hearts the player can pick up
      - Iterate Over Heart Power-Ups:
        Loops through the list of HeartPowerUp objects on the game map in reverse order.
      - Check for Proximity:
        If the player's position (this.getX(), this.getY()) is within 0.5 units of a HeartPowerUp's position and the player's heart count is below the HEART_LIMIT, the power-up is considered "picked up."
      - Play Sound Effect:
        Resets and plays the HEARTPOWERUP sound effect when a power-up is collected.
      - Increase Player Health:
        Increments the player's heart count by 1.
      - Remove and Destroy Power-Up:
        Removes the HeartPowerUp from the game map and destroys its associated physical body.
  - Make the Heart Power-ups randomly under the destructible walls
    - In the gameMap class, create the randomHeartPowerUp method: randomly assigns HeartPowerUp items to destructible walls under specific conditions
      - Filter Eligible Walls:
        Filters destructible walls that do not already have a BlastRadiusPowerUp, ConcurrentBombPowerUp, or FasttPowerUp.
      - Random Selection:
        Uses a Random object to assign a 5% probability (random.nextDouble() < 0.05) to each eligible wall for receiving a HeartPowerUp.
      - Assign Heart Power-Up:
        For each selected wall, the setHasHeartPowerUp(true) method marks the wall as containing a HeartPowerUp.
      - add this method in the loadMap method
- **Dynamic Timer**:
    - Increases by 10 seconds per enemy defeated: 
      - In HUD class, there is a method called "timerCountDown". It checks the number of enemies remaining on the map (currentEnemies) using gameScreen.getMap().getEnemies().size().
        If the number of enemies has decreased compared to the initialEnemies count:
        10 seconds are added to the timer for each enemy killed.
        The initialEnemies variable updates to the current count.
- **Custom Maps**:
    - Create loadMap method in GameMap class
      - Use BufferedReader to read map file line by line
      - Parse each line format: "x,y=type"
        - Split line by "=" to get position and type
        - Split position by "," to get x and y coordinates
      - Create objects based on type value:
        - Use switch statement to handle different types (0-6)
        - Call appropriate creation method for each type
      - Enable custom map loading through file chooser:
        - Integrate NativeFileChooser for file selection
        - Support .properties file format
        - Handle file reading errors properly
- **Points System**
  - +100 per enemy defeated, +200 per heart, -200 per lost heart:
    - In HUD class, there are two method, "timerCountDown" and "pointSystem". 
        - The pointSystem method dynamically adjusts the player's score (point) based on changes in their health (heart). Here's how it works: 
          - Retrieve Current Health:
            - The method fetches the player's current health (heart) using gameScreen.getMap().getPlayer().getHeart() and stores it in the currentHeart variable. 
          - Increase Points:
            - If the current health (currentHeart) is greater than the previous health (lastHeart), it calculates the increase in health (currentHeart - lastHeart).
              For each additional health point, the score is increased by 200 points. The total increase is added to point. 
          - Decrease Points:
            - If the current health (currentHeart) is less than the previous health (lastHeart), it calculates the decrease in health (lastHeart - currentHeart).
              For each lost health point, the score is decreased by 200 points. The total decrease is subtracted from point. 
            - Update Health State:
              - The lastHeart variable is updated to the current value of currentHeart to use it for comparison in the next method call. 
            - Prevent Negative Scores:
              - If the calculated point value becomes negative, it is clamped to 0 to ensure the score does not drop below zero. 
            - Return the Score:
              - Finally, the method returns the updated score value.
        - The timerCountDown method dynamically adjusts the player's score (point) based on the number of the defeated enemies. Here's how it works: 
          - It checks the number of enemies remaining on the map (currentEnemies) using gameScreen.getMap().getEnemies().size().
            If the number of enemies has decreased compared to the initialEnemies count:100 points are awarded for each enemy killed. The initialEnemies variable updates to the current count.
        - Minimum score of 0
- **Beautify menu screen background**
  - Initialize the Background: The background texture is retrieved from the texture folder within the game's assets.
    Gdx.files.internal accesses the internal files of the application, and Texture loads the image as a drawable texture.
  - Setup Background Camera: setToOrtho(false, width, height) ensures the camera projects the background correctly in a 2D space.
    It adjusts the camera view to match the screen's width and height (Gdx.graphics.getWidth() and Gdx.graphics.getHeight()), ensuring the background fills the screen.
  - Draw the Background in the Render Method: Projection Matrix Setup:
    - setProjectionMatrix(backgroundCamera.combined) ensures the SpriteBatch uses the backgroundCamera perspective for rendering the background.
    - Begin Drawing:
    game.getSpriteBatch().begin() prepares the batch for rendering.
    - Draw Background:
    The draw method renders the background texture at (0, 0) (bottom-left corner of the screen).
    The width and height are set to Gdx.graphics.getWidth() and Gdx.graphics.getHeight() to ensure the background scales to fill the entire screen.
    - End Drawing:
    game.getSpriteBatch().end() completes the drawing process.
- **Characteristic game win/lose screen**
  - Points are displayed on both gamewin and gamelose screens.
  - Especially on the gamewin screen, the word “Happy Chinese New Year!” appears. And change the background to fit the theme.

---

## How to Run and Use the Game
### Prerequisites
1. Java 17 or higher
2. IntelliJ IDEA (recommended)
3. Gradle build system
4. LibGDX framework
5. Box2D physics engine

### Setup & Installation
1. Run the project:
    - Locate `DesktopLauncher` class
    - Run `main` method

### Controls
- **Arrow Keys**: Move character
- **Space**: Place bomb
- **ESC**: Pause/Menu
- **Enter**: Confirm (in menus)

### Map File Format
Maps use `.properties` format:  
x,y=type  
Where type is:
- 0: Indestructible Wall
- 1: Destructible Wall
- 2: Entrance
- 3: Enemy
- 4: Exit
- 5: Concurrent Bomb Power-up
- 6: Blast Radius Power-up

