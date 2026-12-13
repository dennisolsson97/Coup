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
            String selectedCharacter = selectOption(game.getCharacterNames());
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
        game.setFirstPlayerAsCurrent();
        while (true) {
            Player p = game.getNextActivePlayer();

            if (game.isGameOver()) {
                Player winner = game.getWinnerOfGame();
                game.registerLatestWinner(winner);
                presentWinner(winner);
                break;
            }

            else
                startTurn(p);

            game.endTurn();
            viewer.clearScreen();

        }
        startNewGame();
    }

    private void presentWinner(Player p) {
        viewer.viewPhrase("The game is over and the winner is " + p.getName());
        gameContinue();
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
            prepareForCoup(p);
        }

        else
            selectAction(p);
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

    private void selectAction(Player p) {
        showMainMenu(p);
        List<String> availableActions = game.getAvailableActions(p);
        String selectedAction = selectOption(availableActions);
        if (game.isGeneralAction(selectedAction))
            useGeneralAction(p, selectedAction);
        else
            useCharacterAction(p, selectedAction);

        /*
         * if (selectedAction.equals("Assassinate") || selectedAction.equals("Steal"))
         * ;
         * 
         * else if (selectedAction.equals("Tax") || selectedAction.equals("Exchange"))
         * ;
         */
    }

    private void useGeneralAction(Player p, String selectedAction) {
        switch (selectedAction) {
            case "Income":
                game.income(p);
                break;
            case "Foreign Aid":
                attemptForeignAid(p);
                break;
            case "Coup":
                prepareForCoup(p);
                break;
        }
    }

    private void useCharacterAction(Player p, String selectedAction) {
        if (selectedAction.equals("Tax"))
            claimDuke(p);

        else if (selectedAction.equals("Assassinate"))
            claimAssassin(p);

        else if (selectedAction.equals("Exchange"))
            claimAmbassador(p);

        else if (selectedAction.equals("Steal"))
            claimCaptain(p);
    }

    private void showMainMenu(Player p) {
        List<String> availableCharacters = game.getAvailableStatements(p, game.getCharacterNames(p));
        List<String> availableBluffs = game.getAvailableStatements(p, game.getOtherCharacters(p));
        viewer.viewInformation(p, availableCharacters, availableBluffs);
    }

    private String selectOption(List<String> options) {
        viewer.viewOptions(options);
        viewer.viewPhrase("Choose option by typing the number in front of it!");
        int choice = readValidNumber(1, options.size());
        return options.get(choice - 1);
    }

    private void claimAssassin(Player p) {
        game.payForAssassinate(p);
        Player opponent = getOpponent(game.getActiveOpponents(p));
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
            Player challenger = getOpponent(game.getActiveOpponents(p));
            viewer.clearScreen();

            if (challenger.equals(opponent)) {
                handOverComputer(p, challenger);
                CoupCharacter sacrifice = getSacrifice(challenger, game.getLivingCharacters(challenger));
                game.assassinate(challenger, sacrifice, 2);
                confirmPlayerStatus(challenger);
            }

            else {
                exposeTrueStatement(p, challenger, "Assassin");
                askForContessa(p, opponent);
            }
        }

        else
            exposeBluff(p, "Assassin");
    }

    private void askForContessa(Player p, Player opponent) {
        viewer.viewPhrase("Does " + opponent.getName() + " claim Contessa to block the assassinate?");
        boolean isClaimingContessa = answerQuestion();
        if (isClaimingContessa)
            attemptAssassinateBlock(p, opponent);
        else {
            handOverComputer(p, opponent);
            CoupCharacter sacrifice = getSacrifice(opponent, game.getLivingCharacters(opponent));
            game.assassinate(opponent, sacrifice, 1);
            confirmPlayerStatus(opponent);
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
            Player challenger = getOpponent(game.getActiveOpponents(opponent));
            gameContinue();
            exposeTrueStatement(opponent, challenger, "Contessa");
        }

        else {
            exposeBluff(opponent, "Contessa");
        }
    }

    private void claimCaptain(Player p) {
        Player opponent = getOpponent(game.getActiveOpponentsWithCoins(p));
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
            Player challenger = getOpponent(game.getActiveOpponents(p));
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
            exposeBluff(p, "Captain");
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
        String statement = selectOption(Arrays.asList("Ambassador", "Captain"));

        if (game.verifyStatement(opponent, statement)) {
            viewer.viewPhrase("Let's identify the opponent who challenged you:");
            Player challenger = getOpponent(game.getActiveOpponents(opponent));
            gameContinue();
            exposeTrueStatement(opponent, challenger, statement);
        }

        else {
            if (game.isStealNecessary(opponent))
                game.steal(p, opponent);
            exposeBluff(opponent, statement);
        }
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
            Player challenger = getOpponent(game.getActiveOpponents(challengedPlayer));
            viewer.clearScreen();
            exposeTrueStatement(challengedPlayer, challenger, "Ambassador");
            if (game.getRemainingPlayers().size() > 1)
                exchange(challengedPlayer);
        }

        else
            exposeBluff(challengedPlayer, "Ambassador");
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
            Player challenger = getOpponent(game.getActiveOpponents(challengedPlayer));
            viewer.clearScreen();
            exposeTrueStatement(challengedPlayer, challenger, "Duke");
            if (game.getRemainingPlayers().size() > 1)
                game.tax(challengedPlayer);
        }

        else
            exposeBluff(challengedPlayer, "Duke");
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
            Player challengedPlayer = getOpponent(game.getActiveOpponents(p));
            handOverComputer(p, challengedPlayer);

            if (game.verifyStatement(challengedPlayer, "Duke")) {
                viewer.viewPhrase("Let's identify the opponent who challenged you:");
                Player challenger = getOpponent(game.getActiveOpponents(challengedPlayer));
                viewer.clearScreen();
                exposeTrueStatement(challengedPlayer, challenger, "Duke");
            }

            else {
                exposeBluff(challengedPlayer, "Duke");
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
        CoupCharacter sacrifice = getSacrifice(challenger, game.getLivingCharacters(challenger));
        game.loseInfluence(challenger, sacrifice);
        confirmPlayerStatus(challenger);
        viewer.clearScreen();

        if (game.getRemainingPlayers().size() > 1) {
            handOverComputer(challenger, challengedPlayer);
            switchCharacters(challengedPlayer, statement);
        }
    }

    private void exposeBluff(Player challengedPlayer, String statement) {
        viewer.viewPhrase("Well since you were bluffing when you claimed to have " + statement +
                ", you will now lose influence");
        gameContinue();
        CoupCharacter sacrifice = getSacrifice(challengedPlayer, game.getLivingCharacters(challengedPlayer));
        if (statement.equals("Contessa"))
            game.assassinate(challengedPlayer, sacrifice, 2);

        else
            game.loseInfluence(challengedPlayer, sacrifice);

        confirmPlayerStatus(challengedPlayer);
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

    private void prepareForCoup(Player p) {
        Player victim = getOpponent(game.getActiveOpponents(p));
        handOverComputer(p, victim);
        CoupCharacter sacrifice = getSacrifice(victim, game.getLivingCharacters(victim));
        game.coup(p, victim, sacrifice);
        confirmPlayerStatus(victim);
    }

    private void gameContinue() {
        viewer.viewPhrase("Press Enter!");
        inputReader.readNextLine();
    }

    private Player getOpponent(List<Player> opponents) {
        if (game.hasChoice(opponents))
            return selectOpponent(opponents);

        return opponents.get(0);
    }

    private void confirmPlayerStatus(Player p) {
        if (game.getLivingCharacters(p).size() == 1) {
            viewer.viewPhrase("You have lost one of your characters "
                    + p.getName() + ", but you still have one remaining.");
        } else {
            viewer.viewPhrase("You have lost both your characters " + p.getName()
                    + " and are now out of the game!");
        }
        gameContinue();
    }

    private CoupCharacter getSacrifice(Player p, List<CoupCharacter> livingCharacters) {
        if (game.hasChoice(p)) {
            viewer.viewPhrase("Since you got 2 different characters that are alive you can choose wich one of them " +
                    "you want to sacrifice.");
            return selectCharacters(1, livingCharacters).get(0);
        }
        return livingCharacters.get(0);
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
            viewer.viewExpectedInput("choice:");
            int number = inputReader.readNextInt();
            if (validator.isValidNumber(numbers, number))
                return number;
            else
                viewer.viewPhrase("Wrong, none of the options have that number.");
        }
    }
}