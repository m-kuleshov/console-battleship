package ua.battleship.interfaces;

import ua.battleship.model.AttackResult;
import ua.battleship.model.Coordinate;
import ua.battleship.model.Grid;

public interface GameDisplay {

  void showWelcome();

  boolean askPlacementMode();

  void showGrids(Grid ownGrid, EnemyGridView enemyGrid);

  Coordinate askCoordinate();

  String askShipPlacement();

  void showAttackResult(String playerName, Coordinate coordinate, AttackResult result);

  void showGameResult(String message);

  void showMessage(String message);
}
