package ua.battleship.model;

import org.junit.jupiter.api.Test;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GridAndShipLogicTest {

  @org.junit.Test
  void shouldValidateShipPlacementRules() {
    Grid grid = new Grid();
    Ship horizontalShip = new Ship(Set.of(
        new Coordinate(0, 0),
        new Coordinate(0, 1),
        new Coordinate(0, 2)
    ));
    assertTrue(grid.placeShip(horizontalShip));

    // Дотик по діагоналі/стороні заборонено
    Ship touchingShip = new Ship(Set.of(
        new Coordinate(1, 2),
        new Coordinate(1, 3)
    ));
    assertFalse(grid.canPlaceShip(touchingShip));

    // Несуцільний корабель (з розривом) заборонено
    Ship nonContiguousShip = new Ship(Set.of(
        new Coordinate(4, 0),
        new Coordinate(4, 2)
    ));
    assertFalse(grid.canPlaceShip(nonContiguousShip));

    // Діагональний корабель заборонено
    Ship diagonalShip = new Ship(Set.of(
        new Coordinate(6, 6),
        new Coordinate(7, 7)
    ));
    assertFalse(grid.canPlaceShip(diagonalShip));
  }

  @Test
  void shouldTrackHitsSinkingAndRemainingShips() {
    Grid grid = new Grid();
    Ship cruiser = new Ship(Set.of(
        new Coordinate(2, 2),
        new Coordinate(2, 3)
    ));
    Ship patrol = new Ship(Set.of(
        new Coordinate(5, 5)
    ));
    assertTrue(grid.placeShip(cruiser));
    assertTrue(grid.placeShip(patrol));
    assertEquals(2, grid.getRemainingShipCount());
    assertFalse(grid.allShipsSunk());

    assertEquals(AttackResult.MISS, grid.processAttack(new Coordinate(0, 0)));
    assertEquals(AttackResult.HIT, grid.processAttack(new Coordinate(2, 2)));
    assertFalse(cruiser.isSunk());
    assertEquals(2, grid.getRemainingShipCount());

    assertEquals(AttackResult.SUNK, grid.processAttack(new Coordinate(2, 3)));
    assertTrue(cruiser.isSunk());
    assertEquals(1, grid.getRemainingShipCount());
    assertFalse(grid.allShipsSunk());

    assertEquals(AttackResult.SUNK, grid.processAttack(new Coordinate(5, 5)));
    assertEquals(0, grid.getRemainingShipCount());
    assertTrue(grid.allShipsSunk());
  }

  @Test
  void shouldRejectDuplicateAndOutOfBoundsAttacks() {
    Grid grid = new Grid();
    Coordinate target = new Coordinate(1, 1);

    assertEquals(AttackResult.MISS, grid.processAttack(target));
    assertEquals(AttackResult.INVALID, grid.processAttack(target));
    assertEquals(AttackResult.INVALID, grid.processAttack(new Coordinate(-1, 0)));
    assertEquals(AttackResult.INVALID, grid.processAttack(new Coordinate(10, 0)));
  }

  @Test
  void shouldParseValidCoordinatesAndRejectInvalidOnes() {
    assertEquals(new Coordinate(0, 0), Coordinate.parse("A1"));
    assertEquals(new Coordinate(9, 9), Coordinate.parse("j10"));
    assertThrows(IllegalArgumentException.class, () -> Coordinate.parse("K1"));
    assertThrows(IllegalArgumentException.class, () -> Coordinate.parse("A0"));
    assertThrows(IllegalArgumentException.class, () -> Coordinate.parse(""));
  }
}