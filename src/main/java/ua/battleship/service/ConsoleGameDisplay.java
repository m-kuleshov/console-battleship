package ua.battleship.service;

import ua.battleship.interfaces.EnemyGridView;
import ua.battleship.interfaces.GameDisplay;
import ua.battleship.model.*;
import java.util.Scanner;

public class ConsoleGameDisplay implements GameDisplay {

  private final Scanner scanner = new Scanner(System.in);

  @Override
  public void showWelcome() {
    System.out.println("===================================");
    System.out.println("      КОНСОЛЬНИЙ МОРСЬКИЙ БІЙ      ");
    System.out.println("===================================");
    System.out.println("Ви граєте проти комп'ютера. Влучання дає право на повторний постріл.");
  }

  @Override
  public boolean askPlacementMode() {
    while (true) {
      System.out.println("\\nОберіть розміщення кораблів:");
      System.out.println("1 - автоматично");
      System.out.println("2 - вручну");
      System.out.print("> ");
      String input = scanner.nextLine().trim();
      if (input.equals("1")) {
        return true;
      }
      if (input.equals("2")) {
        return false;
      }
      System.out.println("Введіть 1 або 2.");
    }
  }

  @Override
  public void showGrids(Grid ownGrid, EnemyGridView enemyGrid) {
    System.out.println("\\n              ВАШЕ ПОЛЕ                         ПОЛЕ СУПЕРНИКА");
    printHeaders();
    for (int row = 0; row < ownGrid.size(); row++) {
      System.out.printf("%2d ", row + 1);
      for (int col = 0; col < ownGrid.size(); col++) {
        System.out.printf("%2s ", ownGrid.getOwnCellSymbol(new Coordinate(row, col)));
      }

      System.out.print("       ");
      System.out.printf("%2d ", row + 1);
      for (int col = 0; col < enemyGrid.size(); col++) {
        Coordinate coordinate = new Coordinate(row, col);
        AttackResult result = enemyGrid.getAttackResultAt(coordinate);
        String symbol = result == null ? "~" : (result == AttackResult.MISS ? "o" : "X");
        System.out.printf("%2s ", symbol);
      }
      System.out.println();
    }
    System.out.println(
        "\\nПозначення: S - ваш корабель, X - влучання, o - промах, ~ - невідома клітинка.");
  }

  private void printHeaders() {
    System.out.print("   ");
    for (char c = 'A'; c <= 'J'; c++) {
      System.out.printf("%2c ", c);
    }
    System.out.print("       ");
    System.out.print("   ");
    for (char c = 'A'; c <= 'J'; c++) {
      System.out.printf("%2c ", c);
    }
    System.out.println();
  }

  @Override
  public Coordinate askCoordinate() {
    while (true) {
      System.out.print("Введіть координату пострілу (наприклад, A1 або J10): ");
      String input = scanner.nextLine();
      try {
        Coordinate coordinate = Coordinate.parse(input);
        if (coordinate.isWithinBounds()) {
          return coordinate;
        }
      } catch (IllegalArgumentException exception) {
        System.out.println(exception.getMessage());
      }
    }
  }

  @Override
  public void showAttackResult(String playerName, Coordinate coordinate, AttackResult result) {
    String message = switch (result) {
      case MISS -> "промахнувся";
      case HIT -> "влучив";
      case SUNK -> "знищив корабель";
      case INVALID -> "зробив некоректний постріл";
    };
    System.out.printf("%s: %s — %s.%n", playerName, coordinate, message);
  }

  @Override
  public void showGameResult(String message) {
    System.out.println("\\n==================================");
    System.out.println(message);
    System.out.println("==================================");
  }

  @Override
  public void showMessage(String message) {
    System.out.println(message);
  }

  @Override
  public String askShipPlacement() {
    System.out.print("> ");
    return scanner.nextLine().trim();
  }
}
