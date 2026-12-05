package se.iths.dennis.coup.game;

import java.util.List;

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

        for (int i = 0; i < 2; i++) {
            for (Player p : game.getAllPlayers()) {
                p.getCharacters().add(game.getGameBoard().getCourtDeck().get(0));
                game.getGameBoard().getCourtDeck().remove(0);
            }
        }
    }

    public void dealCoinsFor2Players() {
        game.getAllPlayers().get(0).addCoins(1);
        game.getAllPlayers().get(1).addCoins(2);
        game.getGameBoard().removeCoins(3);
    }

    public void dealSelectedCharacterFromSet(Player p, String selectedCharacter) {
        List<CoupCharacter> set = game.getSet();
        for (CoupCharacter c : set) {
            if (c.getName().equals(selectedCharacter)) {
                p.getCharacters().add(c);
                set.remove(c);
                break;
            }
        }
        discardRemainingCharactersFromSet(set);
    }

    private void discardRemainingCharactersFromSet(List<CoupCharacter> set) {
        set.forEach(c -> game.getGameBoard().getDiscardPile().add(c));
    }

    public void dealRandomCharacterFromSet(Player p) {
        p.getCharacters().add(game.getRandomCharacters(1).get(0));
    }
}