package ua.battleship.interfaces;

import ua.battleship.model.AttackResult;
import ua.battleship.model.Coordinate;

public interface EnemyGridView {

  int size();

  boolean isAttacked(Coordinate coordinate);

  // Повертає лише результат уже здійсненого пострілу, не розкриваючи кораблі.
  AttackResult getAttackResultAt(Coordinate coordinate);
}
