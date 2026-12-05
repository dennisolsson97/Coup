package se.iths.dennis.coup.io;

import se.iths.dennis.coup.game.CoupCharacter;
import se.iths.dennis.coup.game.Game;
import se.iths.dennis.coup.game.Player;
import se.iths.dennis.coup.game.Preparer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class GameMenu {
    Game game;
    Preparer preparer;
    Viewer viewer;
    InputReader inputReader;
    Validator validator;

    public GameMenu(Game game, Preparer preparer, Viewer viewer, InputReader inputReader, Validator validator) {
        this.game = game;
        this.preparer = preparer;
        this.viewer = viewer;
        this.inputReader = inputReader;
        this.validator = validator;
    }

    public void doPreparations() {
        createNewPlayers();
        decideGameType();
        showCharacters();
        playGame();
    }

    private void createNewPlayers() {
        int numberOfPlayers = readValidNumber(2, 6);
        viewer.viewPhrase("Now let all the players type their names!");
        List<Player> allPlayers = new ArrayList<>();
        for (int i = 0; i < numberOfPlayers; i++) {
            viewer.viewExpectedInput("name of player number " + (i + 1) + ":");
            String name = inputReader.readNextLine();
            allPlayers.add(new Player(i + 1, name));
        }
        game.setAllPlayers(allPlayers);
    }

    private void showCharacters() {
        for (Player p : game.getAllPlayers()) {
            viewer.viewPhrase("Alright " + p.getName() +
                    " make sure that your opponents/opponent"
                    + " don't look at the screen and then press Enter");
            inputReader.readNextLine();
            viewer.viewCharacters(p);
            inputReader.readNextLine();
            viewer.clearScreen();
        }
    }

    private void decideGameType() {
        if (game.getAllPlayers().size() == 2)
            prepare2PlayersGame();

        else
            preparer.prepareNormalGame();
    }

    private List<CoupCharacter> selectCharacters(int numberOfCharacters, List<CoupCharacter> characters) {
        List<CoupCharacter> selectedCharacters = new ArrayList<>();

        while (selectedCharacters.size() < numberOfCharacters) {
            viewer.viewPhrase("Choose 1 of the following characters by typing it's characternumber:");
            viewer.viewCharacters(characters);
            List<Integer> characterNumbers = characters.stream()
                    .map(c -> c.getCharacterNumber())
                    .collect(Collectors.toList());

            int choice = readValidNumber(characterNumbers);
            CoupCharacter selectedCharacter = characters
                    .stream()
                    .filter(c -> c.getCharacterNumber() == choice)
                    .collect(Collectors.toList())
                    .get(0);
            selectedCharacters.add(selectedCharacter);
            characters.remove(selectedCharacter);
        }
        return selectedCharacters;
    }

    private void prepare2PlayersGame() {
        preparer.dealCoinsFor2Players();
        selectCharacterFromSet();
        getRandomCharacterFromSet();
    }

    private void selectCharacterFromSet() {
        for (Player p : game.getAllPlayers()) {
            viewer.viewPhrase(p.getName() + " it's your turn to choose one of the five characters. " +
                    "Make sure that your opponent doesn't look at the screen and then press Enter!");
            inputReader.readNextLine();
            String selectedCharacter = selectCharacter(game.getCharacterNames());
            preparer.dealSelectedCharacterFromSet(p, selectedCharacter);
            viewer.clearScreen();
        }
    }

    private void getRandomCharacterFromSet() {
        for (Player p : game.getAllPlayers()) {
            viewer.viewPhrase(p.getName() + " it's your turn to get a random character. " +
                    "Make sure that your opponent doesn't look at the screen and then press Enter!");
            inputReader.readNextLine();
            preparer.dealRandomCharacterFromSet(p);
            viewer.viewPhrase("Finally you got this random character: " + p.getCharacters().get(1).getName());
            gameContinue();
            viewer.clearScreen();
        }
    }

    private void playGame() {
        boolean loop = true;
        while (loop) {
            for (int i = 0; i < game.getAllPlayers().size(); i++) {
                Player p = game.getAllPlayers().get(i = game.getNextActivePlayerIndex(i));

                if (isGameOver(p)) {
                    loop = false;
                    break;
                }

                else {
                    startTurn(p);
                }

                viewer.clearScreen();
            }
        }
        startNewGame();
    }

    private void startTurn(Player p) {
        viewer.viewPhrase("It's the turn of " + p.getName() + ", make sure the right person has the " +
                "computer and then press Enter!");
        inputReader.readNextLine();
        viewer.clearScreen();

        if (game.isCoupMandatory(p)) {
            viewer.viewPhrase("Alright " + p.getName() + " since you have "
                    + p.getCoins() + " coins you " +
                    "have to launch a coup!");
            launchCoup(p);
        }

        else
            showMainMenu(p);
    }

    private boolean isGameOver(Player p) {
        if (game.getRemainingPlayers().size() == 1) {
            p.setLatestWinner(true);
            viewer.viewPhrase("The game is over and the winner is " + p.getName());
            gameContinue();
            return true;
        }
        return false;
    }

    private void startNewGame() {
        viewer.viewPhrase("Do you want to start a new game?");
        boolean answer = answerQuestion();

        if (answer) {
            game.resetGameBoard();
            viewer.viewPhrase("Do you want to play with the same players again? If not you will register number of" +
                    " players and their names once again.");
            answer = answerQuestion();

            if (answer) {
                if (!game.getAllPlayers().get(0).isLatestWinner()) {
                    game.rearrangePlayers();
                }

                game.resetPlayers();
                decideGameType();
                playGame();
            }

            else {
                game.setAllPlayers(new ArrayList<>());
                doPreparations();
            }
        }

        else {
            viewer.viewPhrase("Alright, See you next time!");
        }
    }

    private void showMainMenu(Player p) {
        boolean loop = true;
        List<String> availableCharacters = game.getAvailableStatements(p, game.getCharacterNames(p));
        List<String> availableBluffs = game.getAvailableStatements(p, game.getOtherCharacters(p));

        while (loop) {
            viewer.viewInformation(p, availableCharacters, availableBluffs);
            viewer.viewOptions(Arrays.asList("Income", "Foreign Aid", "Coup", "Use own character", "Bluff"));
            viewer.viewPhrase("It's your turn " + p.getName() + ", choose one of the above options!");
            int choice = readValidNumber(1, 5);

            switch (choice) {
                case 1:
                    if (game.isIncomeAvailable()) {
                        game.income(p);
                        loop = false;
                    } else {
                        viewer.viewPhrase("The treasury is empty so you can't do Income!");
                        gameContinue();
                        viewer.clearScreen();
                    }
                    break;

                case 2:
                    if (game.isForeignAidAvailable()) {
                        viewer.clearScreen();
                        attemptForeignAid(p);
                        loop = false;
                    } else {
                        viewer.viewPhrase("The treasury has less than 2 coins so you can't do Foreign Aid!");
                        gameContinue();
                        viewer.clearScreen();
                    }
                    break;

                case 3:
                    if (game.isCoupAvailable(p)) {
                        viewer.clearScreen();
                        launchCoup(p);
                        loop = false;
                    } else {
                        viewer.viewPhrase("You need at least 7 coins to launch a Coup!");
                        gameContinue();
                        viewer.clearScreen();
                    }
                    break;

                case 4:
                    if (game.isOwnCharacterAvailable(availableCharacters)) {
                        viewer.clearScreen();
                        useCharacter(p, getStatement(availableCharacters));
                        loop = false;
                    } else {
                        viewer.viewPhrase("You can't use an own character this turn.");
                        gameContinue();
                        viewer.clearScreen();
                    }
                    break;

                case 5:
                    if (game.isBluffAvailable(availableBluffs)) {
                        viewer.clearScreen();
                        useCharacter(p, getStatement(availableBluffs));
                        loop = false;
                    } else {
                        viewer.viewPhrase("You can't bluff this turn.");
                        gameContinue();
                        viewer.clearScreen();
                    }
                    break;
            }
        }
    }

    private String getStatement(List<String> statements) {
        if (statements.size() == 1 || statements.size() == 2 &&
                statements.get(0).equals(statements.get(1)))
            return statements.get(0);
        return selectCharacter(statements);
    }

    private String selectCharacter(List<String> statements) {
        viewer.viewOptions(statements);
        viewer.viewPhrase("Choose character by typing the number in front of it!");
        int choice = readValidNumber(1, statements.size());
        return statements.get(choice - 1);
    }

    private void useCharacter(Player p, String statement) {
        if (statement.equals("Duke"))
            claimDuke(p);

        else if (statement.equals("Assassin"))
            claimAssassin(p);

        else if (statement.equals("Ambassador"))
            claimAmbassador(p);

        else if (statement.equals("Captain"))
            claimCaptain(p);
    }

    private void claimAssassin(Player p) {
        game.assassinate(p);
        Player opponent = getActiveOpponent(p);
        viewer.viewPhrase("Now claim Assassin and that you want to Assassinate " + opponent.getName());
        viewer.viewPhrase("Does anyone challenge your statement? Please be honest, no cheating!");
        boolean isChallenging = answerQuestion();

        if (isChallenging)
            challengeAssassin(p, opponent);
        else
            askForContessa(p, opponent);
    }

    private void challengeAssassin(Player p, Player opponent) {
        if (game.verifyStatement(p, "Assassin")) {
            viewer.viewPhrase("Let's identify the opponent who challenged you:");
            Player challenger = getActiveOpponent(p);
            viewer.clearScreen();

            if (challenger.equals(opponent)) {
                handOverComputer(p, challenger);
                loseInfluence(challenger, 2);
            }

            else {
                exposeTrueStatement(p, challenger, "Assassin");
                askForContessa(p, opponent);
            }
        }

        else
            exposeBluff(p);
    }

    private void askForContessa(Player p, Player opponent) {
        viewer.viewPhrase("Does " + opponent.getName() + " claim Contessa to block the assassinate?");
        boolean isClaimingContessa = answerQuestion();
        if (isClaimingContessa)
            attemptAssassinateBlock(p, opponent);
        else {
            handOverComputer(p, opponent);
            loseInfluence(opponent, 1);
        }
    }

    private void attemptAssassinateBlock(Player p, Player opponent) {
        viewer.viewPhrase("Does anyone challenge the statement of " + opponent.getName() + "?");
        boolean isChallenging = answerQuestion();
        if (isChallenging)
            challengeContessa(p, opponent);
    }

    private void challengeContessa(Player p, Player opponent) {
        viewer.clearScreen();
        handOverComputer(p, opponent);

        if (game.verifyStatement(opponent, "Contessa")) {
            viewer.viewPhrase("Let's identify the opponent who challenged you:");
            Player challenger = getActiveOpponent(opponent);
            gameContinue();
            exposeTrueStatement(opponent, challenger, "Contessa");
        }

        else
            loseInfluence(opponent, 2);
    }

    private void claimCaptain(Player p) {
        Player opponent = getOpponentWithCoins(p);
        viewer.viewPhrase("Now claim Captain and that you want to steal from " + opponent.getName());
        viewer.viewPhrase("Does anyone challenge your statement? Please be honest, no cheating!");
        boolean isChallenging = answerQuestion();

        if (isChallenging)
            challengeCaptain(p, opponent);
        else
            askForStealBlock(p, opponent);
    }

    private void challengeCaptain(Player p, Player opponent) {
        if (game.verifyStatement(p, "Captain")) {
            viewer.viewPhrase("Let's identify the opponent who challenged you:");
            Player challenger = getActiveOpponent(p);
            viewer.clearScreen();

            if (challenger.equals(opponent)) {
                if (game.isStealNecessary(opponent))
                    game.steal(p, opponent);
                exposeTrueStatement(p, opponent, "Captain");
            }

            else {
                exposeTrueStatement(p, challenger, "Captain");
                askForStealBlock(p, opponent);
            }
        }

        else
            exposeBluff(p);
    }

    private void askForStealBlock(Player p, Player opponent) {
        viewer.viewPhrase("Does " + opponent.getName() + " claim Ambassador/Captain to block the steal?");
        boolean isClaimingStealBlocker = answerQuestion();
        if (isClaimingStealBlocker)
            attemptStealBlock(p, opponent);
        else
            game.steal(p, opponent);
    }

    private void attemptStealBlock(Player p, Player opponent) {
        viewer.viewPhrase("Does anyone challenge the statement of " + opponent.getName() + "?");
        boolean isChallenging = answerQuestion();
        if (isChallenging)
            challengeStealBlocker(p, opponent);
    }

    private void challengeStealBlocker(Player p, Player opponent) {
        viewer.clearScreen();
        handOverComputer(p, opponent);
        viewer.viewPhrase("Did you claim Ambassador or Captain?");
        String statement = selectCharacter(Arrays.asList("Ambassador", "Captain"));

        if (game.verifyStatement(opponent, statement)) {
            viewer.viewPhrase("Let's identify the opponent who challenged you:");
            Player challenger = getActiveOpponent(opponent);
            gameContinue();
            exposeTrueStatement(opponent, challenger, statement);
        }

        else {
            if (game.isStealNecessary(opponent))
                game.steal(p, opponent);
            exposeBluff(opponent);
        }
    }

    private Player getOpponentWithCoins(Player p) {
        List<Player> opponentsWithCoins = game.getOpponentsWithCoins(p);

        if (opponentsWithCoins.size() == 1)
            return opponentsWithCoins.get(0);

        return selectOpponent(opponentsWithCoins);
    }

    private void claimAmbassador(Player p) {
        viewer.viewPhrase("Now tell your opponents/opponent that you claim Ambassador and want to make Exchange!");
        viewer.viewPhrase("Does any opponent challenge your statement? Please be honest, no cheating!");
        boolean isChallenging = answerQuestion();

        if (isChallenging)
            challengeAmbassador(p);
        else
            exchange(p);
    }

    private void challengeAmbassador(Player challengedPlayer) {
        if (game.verifyStatement(challengedPlayer, "Ambassador")) {
            viewer.viewPhrase("Let's identify the opponent who challenged you:");
            Player challenger = getActiveOpponent(challengedPlayer);
            viewer.clearScreen();
            exposeTrueStatement(challengedPlayer, challenger, "Ambassador");
            if (game.getRemainingPlayers().size() > 1)
                exchange(challengedPlayer);
        }

        else
            exposeBluff(challengedPlayer);
    }

    private void exchange(Player p) {
        List<CoupCharacter> randomCharacters = game.getRandomCharacters(2);
        randomCharacters.forEach(c -> p.getCharacters().add(c));

        viewer.viewPhrase("Alright " + p.getName() + " you now have these 2 random characters added to your hand: "
                + randomCharacters.get(0).getName() + ", " + randomCharacters.get(1).getName());

        viewer.viewPhrase("Choose which 2 of your living characters you want to hand in to Court deck by typing"
                + " their characternumbers");

        List<CoupCharacter> selectedCharacters = selectCharacters(2, game.getLivingCharacters(p));
        selectedCharacters.forEach(c -> p.getCharacters().remove(c));
        selectedCharacters.forEach(c -> game.getGameBoard().getCourtDeck().add(c));
    }

    private void claimDuke(Player p) {
        viewer.viewPhrase("Now tell your opponents/opponent that you claim Duke and want to make Tax!");
        viewer.viewPhrase("Does any opponent challenge your statement? Please be honest, no cheating!");
        boolean isChallenging = answerQuestion();

        if (isChallenging)
            challengeDuke(p);
        else
            game.tax(p);
    }

    private void challengeDuke(Player challengedPlayer) {
        if (game.verifyStatement(challengedPlayer, "Duke")) {
            viewer.viewPhrase("Let's identify the opponent who challenged you:");
            Player challenger = getActiveOpponent(challengedPlayer);
            viewer.clearScreen();
            exposeTrueStatement(challengedPlayer, challenger, "Duke");
            if (game.getRemainingPlayers().size() > 1)
                game.tax(challengedPlayer);
        }

        else
            exposeBluff(challengedPlayer);
    }

    private void attemptForeignAid(Player p) {
        viewer.viewPhrase("Now tell your opponents/opponent that you want to make Foreign Aid!");
        viewer.viewPhrase("Does any opponent claim Duke to block your Foreign Aid? Please be honest, no cheating!");
        boolean isClaimingDuke = answerQuestion();

        if (isClaimingDuke)
            attemptForeignAidBlock(p);
        else
            game.foreignAid(p);
    }

    private void attemptForeignAidBlock(Player p) {
        viewer.viewPhrase("Does anyone challenge that opponent?");
        boolean isChallenging = answerQuestion();

        if (isChallenging) {
            viewer.viewPhrase("Let's see wich opponent claimed Duke:");
            Player challengedPlayer = getActiveOpponent(p);
            handOverComputer(p, challengedPlayer);

            if (game.verifyStatement(challengedPlayer, "Duke")) {
                viewer.viewPhrase("Let's identify the opponent who challenged you:");
                Player challenger = getActiveOpponent(challengedPlayer);
                viewer.clearScreen();
                exposeTrueStatement(challengedPlayer, challenger, "Duke");
            }

            else {
                exposeBluff(challengedPlayer);
                if (game.getRemainingPlayers().size() > 1)
                    game.foreignAid(p);
            }
        }
    }

    private void exposeTrueStatement(Player challengedPlayer, Player challenger, String statement) {
        handOverComputer(challengedPlayer, challenger);
        viewer.viewPhrase("Well, " + challengedPlayer.getName() + " actually had " +
                statement + " so you will now lose influence!");
        gameContinue();
        loseInfluence(challenger, 1);
        viewer.clearScreen();

        if (game.getRemainingPlayers().size() > 1) {
            handOverComputer(challenger, challengedPlayer);
            switchCharacters(challengedPlayer, statement);
        }
    }

    private void exposeBluff(Player challengedPlayer) {
        viewer.viewPhrase("Well since you were bluffing " + challengedPlayer.getName() +
                ", you will now lose influence");
        gameContinue();
        loseInfluence(challengedPlayer, 1);
    }

    private void switchCharacters(Player challengedPlayer, String statement) {
        viewer.viewPhrase("Alright " + challengedPlayer.getName() + " you will" +
                " now hand in your " + statement + " and get a new random character from" +
                " the Court deck.");
        gameContinue();
        game.getNewCharacter(challengedPlayer, statement);
        viewer.viewPhrase("Alright " + challengedPlayer.getName() + " your new character is: " +
                challengedPlayer.getCharacters().get(1).getName());
        gameContinue();
        viewer.clearScreen();
    }

    private void handOverComputer(Player p, Player receiver) {
        viewer.viewPhrase("Alright " + p.getName() + ", now you will hand over the computer to "
                + receiver.getName());
        viewer.viewPhrase("Hello " + receiver.getName());
        gameContinue();
    }

    private boolean answerQuestion() {
        viewer.viewOptions(Arrays.asList("Yes", "No"));
        viewer.viewExpectedInput("answer:");
        int answer = readValidNumber(1, 2);
        return answer == 1;
    }

    private void launchCoup(Player p) {
        game.coup(p);
        Player opponent = getActiveOpponent(p);
        handOverComputer(p, opponent);
        loseInfluence(opponent, 1);
    }

    private void gameContinue() {
        viewer.viewPhrase("Press Enter!");
        inputReader.readNextLine();
    }

    private Player getActiveOpponent(Player p) {
        List<Player> activeOpponents = game.getActiveOpponents(p);

        if (activeOpponents.size() == 1)
            return activeOpponents.get(0);

        return selectOpponent(activeOpponents);
    }

    private void loseInfluence(Player p, int executions) {
        if (executions == 1) {
            List<CoupCharacter> livingCharacters = game.getLivingCharacters(p);

            if (livingCharacters.size() == 1 || (livingCharacters.size() == 2 &&
                    livingCharacters.get(0).getName().equals(livingCharacters.get(1).getName()))) {
                game.executeCharacter(p, livingCharacters.get(0));
            }

            else
                selectSacrifice(p, livingCharacters);
        }

        else
            game.executeEveryCharacter(p);

        if (game.getLivingCharacters(p).isEmpty()) {
            p.setOut(true);
            game.getGameBoard().addCoins(p.getCoins());
            p.removeCoins(p.getCoins());
            viewer.viewPhrase("You have lost both your characters " + p.getName()
                    + " and are now out of the game!");
            gameContinue();
        }
    }

    private void selectSacrifice(Player p, List<CoupCharacter> livingCharacters) {
        viewer.viewPhrase("Since you got 2 different characters that are alive you can choose wich one of them " +
                "you want to sacrifice.");
        CoupCharacter selectedCharacter = selectCharacters(1, livingCharacters).get(0);
        game.executeCharacter(p, selectedCharacter);
    }

    private Player selectOpponent(List<Player> selectableOpponents) {
        viewer.viewOpponents(selectableOpponents);
        viewer.viewPhrase("Choose one opponent by typing his/her player-number:");
        List<Integer> playerNumbers = selectableOpponents.stream()
                .map(p -> p.getPlayerNumber())
                .collect(Collectors.toList());
        int choice = readValidNumber(playerNumbers);
        return selectableOpponents
                .stream()
                .filter(o -> o.getPlayerNumber() == choice)
                .collect(Collectors.toList())
                .get(0);
    }

    private int readValidNumber(int minValue, int maxValue) {
        while (true) {
            viewer.viewExpectedInput("choice:");
            int number = inputReader.readNextInt();
            if (validator.isValidNumber(number, minValue, maxValue))
                return number;
            else
                viewer.viewPhrase("Wrong, you have to type a number between " + minValue + "-" + maxValue);
        }
    }

    private int readValidNumber(List<Integer> numbers) {
        while (true) {
            viewer.viewPhrase("choice:");
            int number = inputReader.readNextInt();
            if (validator.isValidNumber(numbers, number))
                return number;
            else
                viewer.viewPhrase("Wrong, none of the options have that number.");
        }
    }
}