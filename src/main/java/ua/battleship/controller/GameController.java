package ua.battleship.controller;

import ua.battleship.interfaces.GameDisplay;
import ua.battleship.interfaces.Player;
import ua.battleship.model.AttackResult;
import ua.battleship.model.Coordinate;

public class GameController {

  private final Player human;
  private final Player bot;
  private final GameDisplay display;

  public GameController(Player human, Player bot, GameDisplay display) {
    this.human = human;
    this.bot = bot;
    this.display = display;
  }

  public void startGame() {
    Player current = human;
    Player opponent = bot;

    while (true) {
      // Поля завжди показуються з перспективи людини.
      display.showGrids(human.getOwnGrid(), bot.getOwnGrid());

      Coordinate target = current.chooseTarget(opponent.getOwnGrid());
      AttackResult result = opponent.getOwnGrid().processAttack(target);
      display.showAttackResult(current.getName(), target, result);

      if (result == AttackResult.INVALID) {
        display.showMessage("Неправильний хід. Спробуйте ще раз.");
        continue;
      }

      if (opponent.getOwnGrid().allShipsSunk()) {
        display.showGrids(human.getOwnGrid(), bot.getOwnGrid());
        display.showGameResult(current == human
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
