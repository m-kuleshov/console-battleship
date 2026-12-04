package ua.battleship.interfaces;

import ua.battleship.model.Coordinate;
import ua.battleship.model.Grid;

public interface Player {

  Grid getOwnGrid();

  Coordinate chooseTarget(EnemyGridView enemyView);

  String getName();
}
