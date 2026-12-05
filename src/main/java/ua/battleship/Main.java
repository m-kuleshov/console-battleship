package ua.battleship;

import ua.battleship.controller.GameController;
import ua.battleship.interfaces.GameDisplay;
import ua.battleship.interfaces.GameInitializer;
import ua.battleship.service.ConsoleGameDisplay;
import ua.battleship.service.ConsoleGameInitializer;
import ua.battleship.service.FleetPlacer;

public class Main {

  public static void main(String[] args) {
    GameDisplay display = new ConsoleGameDisplay();
    FleetPlacer fleetPlacer = new FleetPlacer();
    GameInitializer initializeGame = new ConsoleGameInitializer(display, fleetPlacer);

    GameController controller = new GameController(initializeGame, display);
    controller.startGame();
  }
}
