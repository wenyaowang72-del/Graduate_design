package com.example.des.services.impl;

import com.example.des.enums.TimeOutEnum;
import com.example.des.models.Action;
import com.example.des.models.Argument;
import com.example.des.models.Dice;
import com.example.des.models.Game;
import com.example.des.models.dto.ActionDto;
import com.example.des.models.vo.ScoreResultVo;
import com.example.des.services.ActionService;
import com.example.des.services.GameService;
import com.example.des.util.RedisService;
import com.example.des.util.RoleHolder;
import com.example.des.util.TimerBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

import static com.example.des.util.StaticData.*;


/**
 * Implementation of {@link ActionService} for managing and retrieving game actions using Redis.
 */
@Service
public class ActionServiceImpl implements ActionService {

    private final RedisService redisService;

    private final RoleHolder roleHolder;

    private final GameService gameService;
    private final ObjectMapper objectMapper;
    private final TimerBuilder timerBuilder;

    public ActionServiceImpl(RedisService redisService, RoleHolder roleHolder, @Lazy GameService gameService, ObjectMapper objectMapper, TimerBuilder timerBuilder) {
        this.redisService = redisService;
        this.roleHolder = roleHolder;
        this.gameService = gameService;
        this.objectMapper = objectMapper;
        this.timerBuilder = timerBuilder;
    }


    /**
     * Stores an action in Redis for a specific room, round, and role.
     *
     * @param roomId      the ID of the game room
     * @param round       the current game round
     * @param role        the role associated with the action
     * @throws JsonProcessingException if an error occurs during JSON serialization
     */
    @Override
    public void storeAction(String roomId, int round, String role, Action action) throws JsonProcessingException {
        redisService.putHash(
                ROOM_PREFIX + roomId + ":" + ROUND_PREFIX + round + ":",
                role,
                action
        );
    }

    /**
     * Retrieves the stored action JSON for a specific room, round, and role.
     *
     * @param roomId the ID of the game room
     * @param round  the game round
     * @param role   the role associated with the action
     * @return the stored action as a JSON string, or {@code null} if not found
     */
    @Override
    public String getActionJson(String roomId, int round, String role) {
        return redisService.getHash(
                ROOM_PREFIX + roomId + ":"
                        + ROUND_PREFIX + round + ":",
                role
        );
    }

    /**
     * Retrieves all stored actions for a specific round in a given room.
     *
     * @param roomId the ID of the game room
     * @param round  the game round
     * @return a list of JSON strings representing actions for the given round
     */
    @Override
    public List<String> getActionJsonsByRound(String roomId, int round) {
        return redisService.getMultiHash(
                ROOM_PREFIX + roomId + ":"
                        + ROUND_PREFIX + round + ":",
                new ArrayList<>(roleHolder.getRoleMap().keySet())
        );
    }

    @Override
    public boolean addAction(String roomId, ActionDto actionDto) throws Exception {
        Game game = gameService.getGameContext(roomId);
        if (game == null) {
            throw new Exception("Game not found for room: " + roomId);
        }

        ReentrantLock gameLock = game.getGameLock();
        gameLock.lock();
        try {
            // Check if the current status is ACTION_FORMATION
            if (game.getTurnStatus() != ACTION_FORMATION) {
                throw new Exception("Cannot add action: game is not in ACTION_FORMATION phase");
            }

//            // Create a new Action object
//            Action action = new Action();
//            action.setActionDescription(actionDto.getActionDescription());

            // Check if the current action is empty (first action)
            boolean isFirstAction = isEmptyAction(game.getCurrentAction());

            game.updateCurrentAction(actionDto.getActionDescription());

            // If it's the first action, automatically call confirmAction to advance the state
            if (isFirstAction) {
                game.confirmAction();
                // set up the timer
                timerBuilder.setArgumentTimer(game);
                return true;
            }

            return false;
        } finally {
            gameLock.unlock();
        }
    }


    /**
     * Check if the current action is empty (i.e., the first action of a new turn)
     */
    private boolean isEmptyAction(Action action) {
        return action == null ||
                (action.getActionDescription() == null || action.getActionDescription().isEmpty());
    }

    @Override
    public void addArgumentForRoom(String roomId, Argument argument) {
        // assume that the current turn for argument is null
        Game game = gameService.getGameContext(roomId);
        if (game != null) {
            argument.setRound(game.getCurrentRound());
            argument.setRole(game.getCurrentTurn().getRoleName());
            game.addArgument(argument);
        }
    }

    @Override
    public void removeArgumentForRoom(String roomId, Argument argument) {
        // assume that the current turn for argument is null
        Game game = gameService.getGameContext(roomId);
        if (game != null) {
            game.removeArgument(argument);
        }
    }

    @Override
    public Set<Argument> getCurrentArguments(String roomId) {
        return Optional.ofNullable(gameService.getGameContext(roomId))
                .map(Game::getCurrentAction)
                .map(Action::getArguments)
                .orElse(null);
    }

    public Action getCurrentAction(String roomId) {
        return Optional.ofNullable(gameService.getGameContext(roomId))
                .map(Game::getCurrentAction)
                .orElse(null);
    }
    @Override
    public void updateArgumentForRoom(String description, boolean valid,String roomId) {
        Game game = gameService.getGameContext(roomId);
        Set<Argument> argumentSet = game.getCurrentAction().getArguments();
        for (Argument stored : argumentSet) {
            if (stored.getDescription().equals(description)) {
                stored.setValid(valid);
            }
        }

    }
    @Override
    public List<Integer> rollDice(String roomId) {
        Game game = gameService.getGameContext(roomId);
        Action action = game.getCurrentAction();
        Dice dice = new Dice();
        List<Integer> diceList = dice.returnRandomNumbers(2);
        action.setDiceList(diceList);
        return diceList;
    }

    @Override
    public ScoreResultVo calculateScore(String roomId) throws Exception{
        int score = 0;
        Game game = gameService.getGameContext(roomId);
        Action currentAction = game.getCurrentAction();
        //推进状态
        game.enterCalculatingScorePhase();

        List<Integer> dices = this.rollDice(roomId);
        Set<Argument> arguments = currentAction.getArguments();
        if (arguments == null || arguments.isEmpty()) {
            throw new Exception("Oops! the action is empty");
        }
        if (dices == null || dices.isEmpty()) {
            throw new Exception("Oops! the dice is empty");
        }
        int diceSum = dices.stream().mapToInt(Integer::intValue).sum();
        int validCount = 0;
        int invalidCount = 0;
        for (Argument arg : arguments) {
            if (arg.isValid()) {
                if (arg.isSupport()){
                    validCount++;
                }
                else {
                    invalidCount++;
                }
            }
            score = validCount - invalidCount + diceSum;
        }
        currentAction.setTotalScore(score);

        currentAction.setScored(true);
        // determine whether the action succeed
        boolean isSucceed = score >= 7;
        if (isSucceed) {
            game.setCurrentActionStatus(isSucceed);
        }

        return new ScoreResultVo(validCount,invalidCount,score,dices,diceSum,isSucceed);
    }

    @Override
    public List<Action> getActionsForCurrentRound(String roomId) throws JsonProcessingException {
        List<Action> actions = new ArrayList<>();

        // get passed actions for this round stored in redis
        Game gameContext = gameService.getGameContext(roomId);
        int roleNum = gameContext.getCurrentTurn().getRoleNum();
        int round = gameContext.getCurrentRound();
        for (int i = 0; i < roleNum; i++) {
            String roleName = Game.Turn.getInstanceByNum(i).getRoleName();
            String actionJson = getActionJson(roomId, round, roleName);
            Action action = objectMapper.readValue(actionJson, Action.class);
            actions.add(action);
        }

        // serialize action for current turn
        actions.add(gameContext.getCurrentAction());

        return actions;
    }
    //Map<String, String> stored = redisService.getAllHash(redisKey);
    //System.out.println("[DEBUG] Redis stored actions for " + redisKey + ": " + stored);


}