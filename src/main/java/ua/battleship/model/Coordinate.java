package ua.battleship.model;

public record Coordinate(int row, int col) {

  public static final int SIZE = 10;

  public boolean isWithinBounds() {
    return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
  }

  public static Coordinate parse(String input) {
    if (input == null) {
      throw new IllegalArgumentException("Координату не введено.");
    }

    String value = input.trim().toUpperCase();
    if (!value.matches("[A-J](10|[1-9])")) {
      throw new IllegalArgumentException("Формат координати має бути A1–J10.");
    }

    int col = value.charAt(0) - 'A';
    int row = Integer.parseInt(value.substring(1)) - 1;
    return new Coordinate(row, col);
  }

  @Override
  public String toString() {
    return String.valueOf((char) ('A' + col)) + (row + 1);
  }
}
