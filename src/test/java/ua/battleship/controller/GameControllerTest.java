package ua.battleship.controller;

import org.junit.jupiter.api.Test;
import ua.battleship.interfaces.EnemyGridView;
import ua.battleship.interfaces.GameDisplay;
import ua.battleship.interfaces.Player;
import ua.battleship.model.AttackResult;
import ua.battleship.model.Coordinate;
import ua.battleship.model.Grid;
import ua.battleship.model.Ship;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GameControllerTest {

  private static class ScriptedPlayer implements Player {

    private final String name;
    private final Grid ownGrid;
    private final Queue<Coordinate> targets;

    ScriptedPlayer(String name, Grid ownGrid, List<Coordinate> scriptedTargets) {
      this.name = name;
      this.ownGrid = ownGrid;
      this.targets = new ArrayDeque<>(scriptedTargets);
    }

    @Override
    public Grid getOwnGrid() {
      return ownGrid;
    }

    @Override
    public Coordinate chooseTarget(EnemyGridView enemyView) {
      Coordinate next = targets.poll();
      if (next == null) {
        throw new IllegalStateException("Закінчилися заплановані ходи для " + name);
      }
      return next;
    }

    @Override
    public String getName() {
      return name;
    }
  }

  private static class RecordingDisplay implements GameDisplay {

    final List<String> results = new ArrayList<>();
    String gameResultMessage;

    @Override
    public void showWelcome() {
    }

    @Override
    public boolean askPlacementMode() {
      return true;
    }

    @Override
    public void showGrids(Grid ownGrid, EnemyGridView enemyGrid) {
    }

    @Override
    public Coordinate askCoordinate() {
      throw new UnsupportedOperationException();
    }

    @Override
    public String askShipPlacement() {
      throw new UnsupportedOperationException();
    }

    @Override
    public void showAttackResult(String playerName, Coordinate coordinate, AttackResult result) {
      results.add(playerName + ":" + coordinate + ":" + result);
    }

    @Override
    public void showGameResult(String message) {
      this.gameResultMessage = message;
    }

    @Override
    public void showMessage(String message) {
    }
  }

  @Test
  void shouldAllowBonusTurnOnHitAndDeclareHumanWinWhenAllEnemyShipsSunk() {
    Grid humanGrid = new Grid();
    humanGrid.placeShip(new Ship(Set.of(new Coordinate(0, 0))));

    Grid botGrid = new Grid();
    botGrid.placeShip(new Ship(Set.of(new Coordinate(3, 3), new Coordinate(3, 4))));

    // Перший постріл (3,3) -> HIT (гравець отримує додатковий хід без ходу бота),
    // другий постріл (3,4) -> SUNK і перемога.
    Player human = new ScriptedPlayer("Гравець", humanGrid, List.of(
        new Coordinate(3, 3),
        new Coordinate(3, 4)
    ));
    Player bot = new ScriptedPlayer("Бот", botGrid, List.of());
    RecordingDisplay display = new RecordingDisplay();

    GameController controller = new GameController(human, bot, display);
    controller.startGame();

    assertTrue(botGrid.allShipsSunk());
    assertEquals(List.of(
        "Гравець:D4:HIT",
        "Гравець:E4:SUNK"
    ), display.results);
    assertEquals("Вітаємо! Ви перемогли!", display.gameResultMessage);
  }

  @Test
  void shouldSwitchTurnOnMissAndDeclareLossWhenHumanFleetDestroyed() {
    Grid humanGrid = new Grid();
    humanGrid.placeShip(new Ship(Set.of(new Coordinate(1, 1))));

    Grid botGrid = new Grid();
    botGrid.placeShip(new Ship(Set.of(new Coordinate(8, 8))));

    // Гравець промахується -> хід переходить боту -> бот топить єдиний корабель гравця.
    Player human = new ScriptedPlayer("Гравець", humanGrid, List.of(
        new Coordinate(0, 0)
    ));
    Player bot = new ScriptedPlayer("Бот", botGrid, List.of(
        new Coordinate(1, 1)
    ));
    RecordingDisplay display = new RecordingDisplay();

    GameController controller = new GameController(human, bot, display);
    controller.startGame();

    assertTrue(humanGrid.allShipsSunk());
    assertEquals(List.of(
        "Гравець:A1:MISS",
        "Бот:B2:SUNK"
    ), display.results);
    assertEquals("На жаль, Ви програли. Комп'ютер переміг.", display.gameResultMessage);
  }
}