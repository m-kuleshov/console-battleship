package ua.battleship;

import ua.battleship.controller.GameController;
import ua.battleship.interfaces.GameDisplay;
import ua.battleship.interfaces.Player;
import ua.battleship.model.Grid;
import ua.battleship.service.BotPlayer;
import ua.battleship.service.ConsoleGameDisplay;
import ua.battleship.service.FleetPlacer;
import ua.battleship.service.HumanPlayer;

public class Main {

  public static void main(String[] args) {
    GameDisplay display = new ConsoleGameDisplay();
    FleetPlacer fleetPlacer = new FleetPlacer();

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

    GameController controller = new GameController(human, bot, display);
    controller.startGame();
  }
}
