package ua.battleship.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Ship {

  private final Set<Coordinate> coordinates;
  private final Set<Coordinate> hits = new HashSet<>();

  public Ship(Set<Coordinate> coordinates) {
    if (coordinates == null || coordinates.isEmpty()) {
      throw new IllegalArgumentException("Корабель повинен займати хоча б одну клітинку.");
    }
    this.coordinates = new HashSet<>(coordinates);
  }

  public boolean occupies(Coordinate coordinate) {
    return coordinates.contains(coordinate);
  }

  public boolean registerHit(Coordinate coordinate) {
    if (!occupies(coordinate)) {
      return false;
    }
    hits.add(coordinate);
    return true;
  }

  public boolean isSunk() {
    return hits.containsAll(coordinates);
  }

  public Set<Coordinate> getCoordinates() {
    return Collections.unmodifiableSet(coordinates);
  }

}
