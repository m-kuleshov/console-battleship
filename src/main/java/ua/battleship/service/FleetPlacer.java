package ua.battleship.service;

import ua.battleship.interfaces.GameDisplay;
import ua.battleship.model.Coordinate;
import ua.battleship.model.Grid;
import ua.battleship.model.Ship;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class FleetPlacer {

  private static final int[] FLEET = {4, 3, 3, 2, 2, 2, 1, 1, 1, 1};
  private final Random random = new Random();

  public void placeRandomly(Grid grid) {
    for (int length : FLEET) {
      boolean placed = false;
      int attempts = 0;

      while (!placed && attempts < 100_000) {
        attempts++;
        int row = random.nextInt(grid.size());
        int col = random.nextInt(grid.size());
        boolean horizontal = random.nextBoolean();

        Set<Coordinate> coordinates = createCoordinates(row, col, length, horizontal);
        if (coordinates.size() != length) {
          continue;
        }

        placed = grid.placeShip(new Ship(coordinates));
      }

      if (!placed) {
        throw new IllegalStateException("Не вдалося розмістити флот. Спробуйте ще раз.");
      }
    }
  }

  public void placeManually(Grid grid, GameDisplay display) {
    display.showMessage(
        "\\nРозмістіть свій флот. Формат: A1 H (горизонтально) або A1 V (вертикально).");
    for (int length : FLEET) {
      while (true) {
        display.showMessage(
            "Корабель довжиною " + length + ". Вкажіть початкову координату та напрямок:");
        String[] parts = readPlacement(display).split("\\\\s+");
        try {
          Coordinate start = Coordinate.parse(parts[0]);
          String direction = parts[1].toUpperCase();
          if (!direction.equals("H") && !direction.equals("V")) {
            display.showMessage("Напрямок має бути H або V.");
            continue;
          }

          Set<Coordinate> coordinates = createCoordinates(
              start.row(), start.col(), length, direction.equals("H"));
          if (coordinates.size() != length) {
            display.showMessage("Корабель виходить за межі поля.");
            continue;
          }

          if (grid.placeShip(new Ship(coordinates))) {
            break;
          }
          display.showMessage(
              "Неможливо розмістити корабель: він перетинається або торкається іншого.");
        } catch (RuntimeException exception) {
          display.showMessage("Некоректне введення. Приклад: A1 H");
        }
      }
    }
  }

  private String readPlacement(GameDisplay display) {
    return display.askShipPlacement();
  }

  private Set<Coordinate> createCoordinates(int row, int col, int length, boolean horizontal) {
    Set<Coordinate> result = new HashSet<>();
    for (int i = 0; i < length; i++) {
      result.add(new Coordinate(row + (horizontal ? 0 : i), col + (horizontal ? i : 0)));
    }
    return result;
  }
}
