package com.example.des.models;

import com.example.des.enums.VoteEnum;
import com.example.des.models.vo.NegotiationResultVo;
import com.example.des.models.vo.VoteResultVo;
import com.example.des.util.RoleHolder;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import static com.example.des.util.StaticData.*;

/**
 * The Game class contains the overall setup for the game, including
 * the room, gameId, the time duration of different phases in the game,
 * setting the number of rounds of this game.
 *
 * Author: Lolly Luan
 */
@Data
@RequiredArgsConstructor
public class Game {
    /**
     * The unique identifier for this game.
     * This field is currently deprecated and not in use, but might be required in future versions
     * for tracking specific games across multiple systems.
     * private final int gameId;
     */

    /**
     * The total time duration of the game.
     */
    private int gameDuration;

    /**
     * Each game has one corresponding room.
     */
    @JsonManagedReference
    private Room room;

    /**
     * A HashMap to store each round and its corresponding turn-action mapping.
     * Outer HashMap's key is the round number.
     * Inner HashMap's key is the role's name (representing the turn), and value is a list of actions taken by that role.
     */

    /**
     * If the current round = Max round + 1 : Voting phase
     * If the current round = Max round + 2 : Voting finished (final round?)
     */
    @Setter(AccessLevel.NONE)
    private volatile int currentRound;

    @Setter(AccessLevel.NONE)
    private volatile Turn currentTurn;

    @Setter(AccessLevel.NONE)
    private volatile Action currentAction = new Action();

    private volatile VoteEnum currentNegotiatingTarget;

    /**
     * 0 - ACTION_FORMATION - new action forming phase
     * 1 - FREE_ARGUMENTS - free arguments phase
     * 2 - CALCULATING_SCORE - score calculating phase, no new action/arguments
     */
    @Setter(AccessLevel.NONE)
    // TODO: add intercepter to block invalid input
    private volatile int turnStatus = ACTION_FORMATION;

    private Instant phaseStartTime;

    @JsonIgnore
    private ReentrantLock gameLock = new ReentrantLock();

    /**
     * The settings for the game, such as time durations for phases and number of rounds.
     */
    @NonNull
    private final GameSettings settings;

    /**
     * Represents a game that is associated with a specific room and configuration settings.
     *
     * @param room    The room associated with the game.
     * @param settings The settings that define the game's rules and parameters.
     */
    public Game(Room room, @NonNull GameSettings settings) {
        this.room = room;
        this.settings = settings;


        /**
         * Initializes the game by creating a new instance of RoleHolder.
         * This method is called automatically after the Game object is constructed
         * and its dependencies have been injected.
         */
        this.currentRound = 0;
        this.currentTurn = Turn.KEY1;
        this.currentAction = new Action();
    }

    public void setCurrentActionStatus(boolean isSuccess) {
        this.currentAction.setSuccess(isSuccess);
    }

    /**
     * Updates the current action in memory with new action data from front-end.
     *
     * @param actionDescription The new action data to update.
     */
    public void updateCurrentAction(String actionDescription) {
        this.currentAction.setActionDescription(actionDescription);
        // Optional: Save record each time it's updated
    }


    public Argument findArgument(int round, Role role, String senderRole, String description) {
        Set<Argument> arguments =currentAction.getArguments();
        return arguments.stream()
                .filter(arg -> arg.getRound() == round &&
                        arg.getRole().equals(role.getRoleName()) &&
                        arg.getSenderRole().equals(senderRole) &&
                        arg.getDescription().equals(description))
                .findFirst()
                .orElse(null);
    }

    public void addArgument(Argument argument) {
        currentAction.addArgument(argument);
    }

    public void removeArgument(Argument argument) {
        currentAction.removeArgument(argument);
    }

    /**
     * push the status forward
     * 0 -> 1: action determined
     * 1 -> 2: pros & cons finished, calculating score
     * 2 -> 0: beginning of the next turn
     *
     * @param nextStatus: expected status
     */
    private synchronized void forwardStatus(int nextStatus) throws Exception {
        int t = (turnStatus + 1) % 3;
        if (t == nextStatus) {
            turnStatus = t;
        } else {
            throw new Exception("Incorrect turn status!");
        }
    }

    /**
     * Finishes the current turn.
     * 1. Store the current action in roundTurnActions.
     * 2. Update currentTurn: if current turn is the last one, increment currentRound and reset currentTurn to KEY1;
     *    otherwise, set currentTurn to the next one.
     * 3. Reset currentAction to a new object.
     */
    /**
     * Completes the current turn and returns the action data from this turn (before resetting).
     * This method first stores the current action in the record, then advances the turn
     * (if beyond KEY7, enters the next round), finally resets currentAction and returns the original action.
     *
     * @return action data from this turn
     */
    public synchronized Action finishTurnAndReturnAction() throws Exception {
        // set turn status to ACTION_FORMATION
        forwardStatus(ACTION_FORMATION);

        // Get current action to return
        Action finishedAction = this.currentAction;
        // push turn
        int nextIndex = currentTurn.ordinal() + 1;
        if (nextIndex >= Turn.values().length) {
            currentRound++;
            currentTurn = Turn.KEY1;
        } else {
            currentTurn = Turn.values()[nextIndex];
        }

        // Reset currentAction
        this.currentAction = new Action();
        return finishedAction;
    }

    /**
     * Confirm the action for this turn, allow for pros & cons
     */
    public void confirmAction() throws Exception {
        forwardStatus(FREE_ARGUMENTS);
    }

    /**
     * @throws Exception: unexpected status
     * only turnStatus: FREE_ARGUMENTS -> CALCULATING_SCORE，
     * do not do any calculate
     */
    public synchronized void enterCalculatingScorePhase() throws Exception {
        // excepted： turnStatus == FREE_ARGUMENTS
        forwardStatus(CALCULATING_SCORE);
    }

    /** @deprecated  ActionServiceImpl.calculateScore(...) responsible for calculate score */
    @Deprecated
    public int calculateTotalScore() throws Exception {
        // move forward the status
        forwardStatus(CALCULATING_SCORE);
        return currentAction.getTotalScore();
    }


    /**
     * finish voting phase, if it is not voting phase, ignore
     */
    public synchronized void finishVote() {
        if (!isVotingPhase()) {
            // not in voting phase, ignore
            return;
        }

        currentRound ++;
    }

    public synchronized void beginNegotiation(VoteResultVo voteResultVo) {
        int sumSup = voteResultVo.getSupportive().values().stream().mapToInt(Integer::intValue).sum();
        int sumUnSup = voteResultVo.getUnSupportive().values().stream().mapToInt(Integer::intValue).sum();

        currentNegotiatingTarget = sumSup >= sumUnSup ?
                VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT : VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT;
    }

    public synchronized void finishNegotiation() {
        if (!isNegotiating()) {
            // not in negotiating, ignore
            return;
        }

        terminateGame();
    }

    public synchronized void terminateGame() {
        currentRound = settings.numberOfRounds + 3;
    }

    /**
     * If the current round = Max round + 1 : Voting phase
     * @return the game is voting
     */
    public boolean isVotingPhase() {
        return currentRound == settings.numberOfRounds + 1;
    }

    /**
     * If the current round = Max round + 2 : Voting finished (final round?)
     * @return voting is finished
     */
    public boolean votingFinished() {
        return currentRound >= settings.numberOfRounds + 2;
    }

    /**
     * If the current round = Max round + 1 : Negotiating phase
     * @return
     */
    public boolean isNegotiating() {return currentRound == settings.numberOfRounds + 2;}

    public boolean isGameTerminated() {return currentRound == settings.numberOfRounds + 3;}

    /**
     * Build the vote result VO
     * @return vote result VO
     */
    public VoteResultVo getVoteResult() {
        // get role holder
        RoleHolder roleHolder = room.getRoleHolder();
        if (roleHolder == null || roleHolder.getRoleMap() == null) {
            throw new RuntimeException("Uninitialized role holder!");
        }

        VoteResultVo voteResultVo = new VoteResultVo();

        // Traverse role holder
        roleHolder.getRoleMap().forEach((key, value) ->
        {
            if (value.getVoteTarget() == null) {
                // the role has not voted yet, ignore
            } else if (value.getVoteTarget().equals(VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT)) {
                // if the role vote for RS2TR
                voteResultVo.getUnSupportive().put(key, value.getVotes());
            } else if (value.getVoteTarget().equals(VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT)) {
                // if the role vote for CPE
                voteResultVo.getSupportive().put(key, value.getVotes());
            }
        });

        return voteResultVo;
    }

    /**
     * Build Negotiation Result Vo
     * @return Negotiation Result Vo
     */
    public NegotiationResultVo getNegotiationResult() {
        // get role holder
        RoleHolder roleHolder = room.getRoleHolder();
        if (roleHolder == null || roleHolder.getRoleMap() == null) {
            throw new RuntimeException("Uninitialized role holder!");
        }

        NegotiationResultVo negotiationResultVo = new NegotiationResultVo();
        negotiationResultVo.setTarget(currentNegotiatingTarget.getCandidate());

        // Traverse role holder
        roleHolder.getRoleMap().forEach((key, value) ->
        {
            Boolean agree = value.getNegotiation().get(currentNegotiatingTarget.getCandidate());
            if (agree != null) {
                negotiationResultVo.getIntends().put(key, agree);
            }
        });

        return negotiationResultVo;
    }


    /**
     * Enum representing the turn order in a round.
     * There are seven turns corresponding to seven roles.
     */
    public enum Turn {
        KEY1("Hofstad Network"),
        KEY2("Dutch Government"),
        KEY3("Saudi Arabia"),
        KEY4("New Thule"),
        KEY5("Dutch Emergency Services"),
        KEY6("Geert Wilders"),
        KEY7("Russia");

        //@Getter
        private final String roleName;

        Turn(String roleName) {
            this.roleName = roleName;
        }


        public String getRoleName() {
            return roleName;
        }

        public int getRoleNum() {
            return this.ordinal();
        }

        public static Turn getInstanceByNum(int num) {
            if (num < 0 || num >= Turn.values().length) {
                throw new IllegalArgumentException("Invalid role number: " + num);
            }
            return Turn.values()[num];
        }
    }

    public void gameBegin() {
        currentRound = 1;
    }


    @Data
    @RequiredArgsConstructor
    public static class GameSettings {

        /**
         * The time duration for a role to take action.
         */
        @NonNull
        private final int stateActionDuration;

        /**
         * The time duration for players to add pros and cons arguments.
         */
        @NonNull
        private final int argumentPhaseDuration;

        /**
         * The time duration for the final election phase.
         */
        @NonNull
        private final int electionPhaseDuration;

        /**
         * The number of rounds of the game.
         */
        @NonNull
        private final int numberOfRounds;
    }

    public static boolean isFacilitator(String username) {
        return username.equalsIgnoreCase("facilitator");
    }
}