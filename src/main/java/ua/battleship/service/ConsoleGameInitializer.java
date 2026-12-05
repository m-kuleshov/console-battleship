package ua.battleship.service;

import ua.battleship.interfaces.GameDisplay;
import ua.battleship.interfaces.GameInitializer;
import ua.battleship.interfaces.Player;
import ua.battleship.model.GameSession;
import ua.battleship.model.Grid;

public class ConsoleGameInitializer implements GameInitializer {

  private final GameDisplay display;
  private final FleetPlacer fleetPlacer;

  public ConsoleGameInitializer(GameDisplay display, FleetPlacer fleetPlacer) {
    this.display = display;
    this.fleetPlacer = fleetPlacer;
  }

  @Override
  public GameSession initializeGame() {
    Grid humanGrid = new Grid();
    Grid botGrid = new Grid();

    display.showWelcome();

    boolean automatic = display.askPlacementMode();
    if (automatic) {
      fleetPlacer.placeRandomly(humanGrid);
      display.showMessage("Ваш флот розміщено автоматично.");
    } else {
      fleetPlacer.placeManually(humanGrid, display);
    }

    fleetPlacer.placeRandomly(botGrid);

    Player human = new HumanPlayer(humanGrid, display);
    Player bot = new BotPlayer(botGrid);

    return new GameSession(human, bot);
  }
}
