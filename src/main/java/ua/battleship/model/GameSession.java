package ua.battleship.model;

import ua.battleship.interfaces.Player;

public record GameSession(Player human, Player bot) {

  public GameSession {
    if (human == null || bot == null) {
      throw new IllegalArgumentException("Гравці не можуть бути null.");
    }
  }
}
