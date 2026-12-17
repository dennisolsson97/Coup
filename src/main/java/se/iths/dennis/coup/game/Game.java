package se.iths.dennis.coup.game;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class Game {

    private GameBoard gameBoard;
    private List<Player> allPlayers = new ArrayList<>();
    private Player currentPlayer;
    private List<String> characterNames = Arrays.asList("Duke", "Assassin", "Ambassador", "Captain", "Contessa");

    public List<Player> getAllPlayers() {
        return allPlayers;
    }

    public void setAllPlayers(List<Player> allPlayers) {
        this.allPlayers = allPlayers;
    }

    private void setCurrentPlayer(int i) {
        currentPlayer = allPlayers.get(i);
    }

    public List<String> getCharacterNames() {
        return characterNames;
    }

    public GameBoard getGameBoard() {
        return gameBoard;
    }

    public List<CoupCharacter> getSet() {
        List<CoupCharacter> set = new ArrayList<>();
        for (String characterName : characterNames) {
            for (int i = 0; i < gameBoard.getCourtDeck().size(); i++) {
                CoupCharacter currenCharacter = gameBoard.getCourtDeck().get(i);
                if (currenCharacter.getName().equals(characterName)) {
                    set.add(currenCharacter);
                    gameBoard.getCourtDeck().remove(currenCharacter);
                    break;
                }
            }
        }
        return set;
    }

    public void createGameBoard() {
        gameBoard = new GameBoard();
        List<CoupCharacter> characters = new ArrayList<>();
        int number = 0;

        while (characters.size() < 15) {
            int randomIndex = ThreadLocalRandom.current().nextInt(characterNames.size());
            String randomName = characterNames.get(randomIndex);

            if (characters.stream().filter(c -> c.getName().equals(randomName)).count() < 3) {
                number++;
                characters.add(new CoupCharacter(number, randomName));
            }
        }

        gameBoard.setCourtDeck(characters);
    }

    public void setFirstPlayerAsCurrent() {
        setCurrentPlayer(0);
    }

    public boolean isGameOver() {
        return getRemainingPlayers().size() == 1;
    }

    private boolean isIncomeAvailable() {
        return gameBoard.getTreasury() > 0;
    }

    public void income(Player p) {
        p.addCoins(1);
        gameBoard.removeCoins(1);
    }

    private boolean isForeignAidAvailable() {
        return gameBoard.getTreasury() >= 2;
    }

    public void foreignAid(Player p) {
        p.addCoins(2);
        gameBoard.removeCoins(2);
    }

    public boolean isCoupMandatory(Player p) {
        return p.getCoins() >= 10;
    }

    private boolean isCoupAvailable(Player p) {
        return p.getCoins() >= 7;
    }

    public void coup(Player p, Player victim, CoupCharacter sacrifice) {
        p.removeCoins(7);
        gameBoard.addCoins(7);
        loseInfluence(victim, sacrifice);
    }

    private boolean isTaxAvailable() {
        return gameBoard.getTreasury() >= 3;
    }

    public void tax(Player p) {
        p.addCoins(3);
        gameBoard.removeCoins(3);
    }

    private boolean isAssassinateAvailable(Player p) {
        return p.getCoins() >= 3;
    }

    public void payForAssassinate(Player p) {
        p.removeCoins(3);
        gameBoard.addCoins(3);
    }

    public void assassinate(Player victim, CoupCharacter sacrifice, int assassinations) {
        if (assassinations == 1)
            loseInfluence(victim, sacrifice);
        else
            loseAllInfluence(victim);
    }

    private boolean isStealAvailable(Player p) {
        return getActiveOpponentsWithCoins(p).size() > 0;
    }

    public void steal(Player stealer, Player victim) {
        if (victim.getCoins() == 1) {
            stealer.addCoins(1);
            victim.removeCoins(1);
        }

        else {
            stealer.addCoins(2);
            victim.removeCoins(2);
        }
    }

    public boolean isOwnCharacterAvailable(List<String> ownCharacters) {
        return ownCharacters.size() > 0;
    }

    public boolean isBluffAvailable(List<String> otherCharacters) {
        return otherCharacters.size() > 0;
    }

    public List<CoupCharacter> getRandomCharacters(int numberOfRandomCharacters) {
        List<CoupCharacter> randomCharacters = new ArrayList<>();

        while (randomCharacters.size() < numberOfRandomCharacters) {
            int randomIndex = ThreadLocalRandom.current().nextInt(gameBoard.getCourtDeck().size());
            randomCharacters.add(gameBoard.getCourtDeck().get(randomIndex));
            gameBoard.getCourtDeck().remove(randomIndex);
        }

        return randomCharacters;
    }

    public List<Player> getActiveOpponents(Player p) {
        return allPlayers.stream().filter(o -> !o.equals(p) && !o.isOut()).collect(Collectors.toList());
    }

    public List<Player> getAllOpponents(Player p) {
        return allPlayers.stream().filter(o -> !o.equals(p)).collect(Collectors.toList());
    }

    public void loseInfluence(Player p, CoupCharacter sacrifice) {
        // CoupCharacter sacrifice = p.getSacrifice();
        getLivingCharacters(p)
                .stream()
                .filter(c -> c.equals(sacrifice))
                .forEach(c -> c.setDead(true));
        if (getLivingCharacters(p).isEmpty())
            eliminatePlayer(p);
    }

    private void loseAllInfluence(Player p) {
        getLivingCharacters(p).forEach(c -> c.setDead(true));
        eliminatePlayer(p);
    }

    private void eliminatePlayer(Player p) {
        p.setOut(true);
        gameBoard.addCoins(p.getCoins());
        p.removeCoins(p.getCoins());
    }

    public boolean verifyStatement(Player p, String statement) {
        List<CoupCharacter> livingCharacters = getLivingCharacters(p);
        return livingCharacters.stream().filter(c -> c.getName().equals(statement)).count() > 0;
    }

    public List<CoupCharacter> getLivingCharacters(Player p) {
        return p.getCharacters().stream().filter(c -> !c.isDead()).collect(Collectors.toList());
    }

    public List<Player> getActiveOpponentsWithCoins(Player p) {
        return getActiveOpponents(p).stream().filter(o -> o.getCoins() > 0).collect(Collectors.toList());
    }

    public void getNewCharacter(Player p, String characterName) {
        List<CoupCharacter> livingCharacters = getLivingCharacters(p);

        for (int i = 0; i < livingCharacters.size(); i++) {
            if (livingCharacters.get(i).getName().equals(characterName)) {
                gameBoard.getCourtDeck().add(livingCharacters.get(i));
                p.getCharacters().remove(livingCharacters.get(i));
                break;
            }
        }

        List<CoupCharacter> randomCharacters = getRandomCharacters(1);
        p.getCharacters().add(randomCharacters.get(0));
    }

    public List<String> getOtherCharacters(Player p) {
        List<String> ownCharacters = getCharacterNames(p);
        return characterNames.stream().filter(n -> !ownCharacters.contains(n)).collect(Collectors.toList());
    }

    public List<String> getAvailableStatements(Player p, List<String> characterNames) {
        List<String> availableStatements = new ArrayList<>();

        for (String name : characterNames) {
            if (name.equals("Ambassador")) {
                availableStatements.add(name);
            }

            else if (name.equals("Duke") && isTaxAvailable()) {
                availableStatements.add(name);
            }

            else if (name.equals("Captain") && isStealAvailable(p)) {
                availableStatements.add(name);
            }

            else if (name.equals("Assassin") && isAssassinateAvailable(p)) {
                availableStatements.add(name);
            }
        }

        return availableStatements;
    }

    public List<Player> getRemainingPlayers() {
        return allPlayers.stream().filter(p -> !p.isOut()).collect(Collectors.toList());
    }

    public void rearrangePlayers() {
        List<Player> newPlayerOrder = new ArrayList<>();
        List<Player> playersBeforeWinner = new ArrayList<>();

        for (int i = 0; i < allPlayers.size(); i++) {

            do {
                playersBeforeWinner.add(allPlayers.get(i));
                i++;

            } while (!allPlayers.get(i).isLatestWinner());

            while (i < allPlayers.size()) {
                newPlayerOrder.add(allPlayers.get(i));
                i++;
            }

            for (Player p : playersBeforeWinner) {
                newPlayerOrder.add(p);
            }
        }

        allPlayers = newPlayerOrder;
    }

    public void resetGameBoard() {
        if (allPlayers.size() == 2) {
            gameBoard.getDiscardPile().forEach(c -> gameBoard.getCourtDeck().add(c));
            gameBoard.setDiscardPile(new ArrayList<>());
        }

        for (Player p : allPlayers) {
            if (p.getCoins() > 0) {
                gameBoard.addCoins(p.getCoins());
                p.removeCoins(p.getCoins());
            }

            p.getCharacters().stream().filter(c -> c.isDead()).forEach(c -> c.setDead(false));
            p.getCharacters().stream().forEach(c -> gameBoard.getCourtDeck().add(c));
            p.setCharacters(new ArrayList<>());
        }
    }

    public void resetPlayers() {
        for (Player p : allPlayers) {
            p.setLatestWinner(false);
            p.setOut(false);
        }

    }

    public Player getNextActivePlayer() {
        int i = allPlayers.indexOf(currentPlayer);
        while (allPlayers.get(i).isOut()) {
            i++;
            if (i == allPlayers.size())
                i = 0;
        }
        currentPlayer = allPlayers.get(i);
        return currentPlayer;
    }

    public List<String> getCharacterNames(Player p) {
        return getLivingCharacters(p)
                .stream()
                .map(c -> c.getName())
                .distinct()
                .collect(Collectors.toList());
    }

    public boolean isStealNecessary(Player p) {
        return getRemainingPlayers().size() != 2 || getLivingCharacters(p).size() != 1;
    }

    public Player getWinnerOfGame() {
        return getRemainingPlayers().get(0);
    }

    public void registerLatestWinner(Player winner) {
        winner.setLatestWinner(true);
    }

    public void endTurn() {
        int indexOfCurrentPlayer = allPlayers.indexOf(currentPlayer);
        int indexOfNextPlayer;
        if (indexOfCurrentPlayer == allPlayers.size() - 1)
            indexOfNextPlayer = 0;
        else
            indexOfNextPlayer = indexOfCurrentPlayer + 1;
        setCurrentPlayer(indexOfNextPlayer);
    }

    public List<String> getAvailableActions(Player p) {
        List<String> availableActions = new ArrayList<>();
        if (isIncomeAvailable())
            availableActions.add("Income");
        if (isForeignAidAvailable())
            availableActions.add("Foreign Aid");
        if (isCoupAvailable(p))
            availableActions.add("Coup");
        if (isTaxAvailable())
            availableActions.add("Tax");
        if (isAssassinateAvailable(p))
            availableActions.add("Assassinate");
        availableActions.add("Exchange");
        if (isStealAvailable(p))
            availableActions.add("Steal");

        return availableActions;
    }

    public boolean isGeneralAction(String selectedAction) {
        List<String> generalActions = Arrays.asList("Income", "Foreign Aid", "Coup");
        return generalActions.contains(selectedAction);
    }

    public boolean hasChoice(List<Player> opponents) {
        return opponents.size() > 1;
    }

    public boolean hasChoice(Player p) {
        return getCharacterNames(p).size() > 1;
    }

    public boolean isThirdPlayerInvolved(Player victim, Player challenger) {
        return !victim.equals(challenger);
    }

    public int getAssassinations(boolean isThirdPlayerInvolved) {
        if (isThirdPlayerInvolved)
            return 0;
        return 2;
    }

    public boolean isSacrificeNecessary(int assassinations) {
        return assassinations == 1;
    }

    public int getAssassinations(boolean isClaimingContessa, boolean isChallenged, Player victim) {
        if (!isClaimingContessa)
            return 1;

        if (isChallenged && !verifyStatement(victim, "Contessa"))
            return 2;

        return 0;
    }
}