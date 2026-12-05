package ua.battleship.controller;

import ua.battleship.interfaces.GameDisplay;
import ua.battleship.interfaces.GameInitializer;
import ua.battleship.interfaces.Player;
import ua.battleship.model.AttackResult;
import ua.battleship.model.Coordinate;
import ua.battleship.model.GameSession;

public class GameController {

  private final GameInitializer initializeGame;
  private final GameDisplay display;

  public GameController(GameInitializer initializeGame, GameDisplay display) {
    this.initializeGame = initializeGame;
    this.display = display;
  }

  public void startGame() {
    GameSession gameSession = initializeGame.initializeGame();
    Player current = gameSession.human();
    Player opponent = gameSession.bot();

    while (true) {
      // Поля завжди показуються з перспективи людини.
      display.showGrids(gameSession.human().getOwnGrid(), gameSession.bot().getOwnGrid());

      Coordinate target = current.chooseTarget(opponent.getOwnGrid());
      AttackResult result = opponent.getOwnGrid().processAttack(target);
      display.showAttackResult(current.getName(), target, result);

      if (result == AttackResult.INVALID) {
        display.showMessage("Неправильний хід. Спробуйте ще раз.");
        continue;
      }

      if (opponent.getOwnGrid().allShipsSunk()) {
        display.showGrids(gameSession.human().getOwnGrid(), gameSession.bot().getOwnGrid());
        display.showGameResult(current == gameSession.human()
            ? "Вітаємо! Ви перемогли!"
            : "На жаль, Ви програли. Комп'ютер переміг.");
        return;
      }

      // Після влучання той самий гравець стріляє повторно.
      if (result == AttackResult.HIT || result == AttackResult.SUNK) {
        continue;
      }

      Player temp = current;
      current = opponent;
      opponent = temp;
    }
  }
}
