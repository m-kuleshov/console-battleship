package ua.battleship.service;

import ua.battleship.interfaces.EnemyGridView;
import ua.battleship.interfaces.Player;
import ua.battleship.model.Coordinate;
import ua.battleship.model.Grid;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BotPlayer implements Player {

  private final Grid ownGrid;
  private final Random random = new Random();

  public BotPlayer(Grid ownGrid) {
    this.ownGrid = ownGrid;
  }

  @Override
  public Grid getOwnGrid() {
    return ownGrid;
  }

  @Override
  public Coordinate chooseTarget(EnemyGridView enemyView) {
    List<Coordinate> available = new ArrayList<>();
    for (int row = 0; row < enemyView.size(); row++) {
      for (int col = 0; col < enemyView.size(); col++) {
        Coordinate coordinate = new Coordinate(row, col);
        if (!enemyView.isAttacked(coordinate)) {
          available.add(coordinate);
        }
      }
    }

    if (available.isEmpty()) {
      throw new IllegalStateException("Не залишилося клітинок для пострілу.");
    }
    return available.get(random.nextInt(available.size()));
  }

  @Override
  public String getName() {
    return "Комп'ютер";
  }
}
