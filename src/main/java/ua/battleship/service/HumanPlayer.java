package ua.battleship.service;

import ua.battleship.interfaces.EnemyGridView;
import ua.battleship.interfaces.GameDisplay;
import ua.battleship.interfaces.Player;
import ua.battleship.model.Coordinate;
import ua.battleship.model.Grid;

public class HumanPlayer implements Player {

  private final Grid ownGrid;
  private final GameDisplay display;

  public HumanPlayer(Grid ownGrid, GameDisplay display) {
    this.ownGrid = ownGrid;
    this.display = display;
  }

  @Override
  public Grid getOwnGrid() {
    return ownGrid;
  }

  @Override
  public Coordinate chooseTarget(EnemyGridView enemyView) {
    while (true) {
      Coordinate target = display.askCoordinate();
      if (!enemyView.isAttacked(target)) {
        return target;
      }
      display.showMessage("У цю клітинку вже стріляли. Оберіть іншу.");
    }
  }

  @Override
  public String getName() {
    return "Гравець";
  }
}
