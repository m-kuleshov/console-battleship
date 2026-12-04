package ua.battleship.model;

import ua.battleship.interfaces.EnemyGridView;
import java.util.*;

public class Grid implements EnemyGridView {

  private final int size;
  private final List<Ship> ships = new ArrayList<>();
  private final Set<Coordinate> attackedCoordinates = new HashSet<>();
  private final Map<Coordinate, AttackResult> attackResults = new HashMap<>();

  public Grid() {
    this(Coordinate.SIZE);
  }

  public Grid(int size) {
    if (size <= 0) {
      throw new IllegalArgumentException("Розмір поля має бути додатним.");
    }
    this.size = size;
  }

  @Override
  public int size() {
    return size;
  }

  public boolean isWithinBounds(Coordinate coordinate) {
    return coordinate != null
        && coordinate.row() >= 0 && coordinate.row() < size
        && coordinate.col() >= 0 && coordinate.col() < size;
  }

  public boolean canPlaceShip(Ship ship) {
    if (ship == null) {
      return false;
    }

    Set<Coordinate> proposed = ship.getCoordinates();
    for (Coordinate coordinate : proposed) {
      if (!isWithinBounds(coordinate)) {
        return false;
      }

      for (Ship existing : ships) {
        for (Coordinate occupied : existing.getCoordinates()) {
          if (Math.abs(coordinate.row() - occupied.row()) <= 1
              && Math.abs(coordinate.col() - occupied.col()) <= 1) {
            return false;
          }
        }
      }
    }

    // Перевіряємо, що новий корабель є прямою горизонтальною або вертикальною лінією.
    boolean sameRow = proposed.stream().map(Coordinate::row).distinct().count() == 1;
    boolean sameCol = proposed.stream().map(Coordinate::col).distinct().count() == 1;
    if (!sameRow && !sameCol) {
      return false;
    }

    List<Integer> positions = proposed.stream()
        .map(c -> sameRow ? c.col() : c.row())
        .sorted().toList();

    for (int i = 1; i < positions.size(); i++) {
      if (positions.get(i) != positions.get(i - 1) + 1) {
        return false;
      }
    }
    return true;
  }

  public boolean placeShip(Ship ship) {
    if (!canPlaceShip(ship)) {
      return false;
    }
    ships.add(ship);
    return true;
  }

  private void markSurroundingCellsAsMiss(Ship sunkShip) {
    for (Coordinate shipCoord : sunkShip.getCoordinates()) {
      for (int dr = -1; dr <= 1; dr++) {
        for (int dc = -1; dc <= 1; dc++) {
          if (dr == 0 && dc == 0) {
            continue;
          }

          Coordinate neighbor = new Coordinate(shipCoord.row() + dr, shipCoord.col() + dc);
          if (isWithinBounds(neighbor)
              && !sunkShip.occupies(neighbor)
              && !attackedCoordinates.contains(neighbor)) {
            attackedCoordinates.add(neighbor);
            attackResults.put(neighbor, AttackResult.MISS);
          }
        }
      }
    }
  }

  public AttackResult processAttack(Coordinate coordinate) {
    if (!isWithinBounds(coordinate) || attackedCoordinates.contains(coordinate)) {
      return AttackResult.INVALID;
    }

    attackedCoordinates.add(coordinate);

    for (Ship ship : ships) {
      if (ship.occupies(coordinate)) {
        ship.registerHit(coordinate);
        if (ship.isSunk()) {
          markSurroundingCellsAsMiss(ship);
          attackResults.put(coordinate, AttackResult.SUNK);
          return AttackResult.SUNK;
        }
        attackResults.put(coordinate, AttackResult.HIT);
        return AttackResult.HIT;
      }
    }

    attackResults.put(coordinate, AttackResult.MISS);
    return AttackResult.MISS;
  }

  @Override
  public boolean isAttacked(Coordinate coordinate) {
    return attackedCoordinates.contains(coordinate);
  }

  @Override
  public AttackResult getAttackResultAt(Coordinate coordinate) {
    return attackResults.get(coordinate);
  }

  public boolean allShipsSunk() {
    return !ships.isEmpty() && ships.stream().allMatch(Ship::isSunk);
  }

  public int getRemainingShipCount() {
    return (int) ships.stream().filter(ship -> !ship.isSunk()).count();
  }

  public String getOwnCellSymbol(Coordinate coordinate) {
    AttackResult result = attackResults.get(coordinate);
    if (result == AttackResult.MISS) {
      return "o";
    }
    if (result == AttackResult.HIT || result == AttackResult.SUNK) {
      return "X";
    }

    for (Ship ship : ships) {
      if (ship.occupies(coordinate)) {
        return "S";
      }
    }
    return "~";
  }
}
