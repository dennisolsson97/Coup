package se.iths.dennis.coup.io;

import se.iths.dennis.coup.game.Game;
import se.iths.dennis.coup.game.Player;

public class Preparer {
    Game game;

    public Preparer(Game game) {
        this.game = game;
    }

    public void prepareNormalGame() {
        for (Player p : game.getAllPlayers()) {
            p.addCoins(2);
            game.getGameBoard().removeCoins(2);
        }

        dealCharacters(2);
    }

    public void dealCharacters(int numberOfCharacters) {
        for (int i = 0; i < numberOfCharacters; i++) {
            for (Player p : game.getAllPlayers()) {
                p.getCharacters().add(game.getGameBoard().getCourtDeck().get(0));
                game.getGameBoard().getCourtDeck().remove(0);
            }
        }
    }
}