package com.example.des.services.impl;

import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.OperationNotAllowedException;
import com.example.des.exceptions.RoleNotFoundException;
import com.example.des.exceptions.UserNotFoundException;
import com.example.des.models.*;
import com.example.des.models.dto.NegotiateDto;
import com.example.des.models.dto.SetObjectivesDto;
import com.example.des.models.dto.historyData.GameHistoryDto;
import com.example.des.models.dto.historyData.RoundHistoryDto;
import com.example.des.models.dto.historyData.TurnHistoryDto;
import com.example.des.models.dto.synchronizeData.*;
import com.example.des.models.vo.TurnResultVo;
import com.example.des.services.ActionService;
import com.example.des.services.ChatService;
import com.example.des.services.GameService;
import com.example.des.util.StaticData;
import com.example.des.util.TimerBuilder;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The GameContextManager class is responsible for managing the lifecycle
 * of game instances within the application. It provides methods to
 * add, retrieve, and remove game contexts identified by room IDs.
 * <p>
 * This class is defined as a Spring component, allowing it to be
 * automatically detected and instantiated by the Spring framework.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GameServiceImpl implements GameService {

    /** A concurrent map to store games by their room IDs. */
    private final Map<String, Game> games = new ConcurrentHashMap<>();

    @Autowired
    private final ActionService actionService;
    @Autowired
    private final ChatService chatService;
    private final TimerBuilder timerBuilder;


    /**
     * Retrieves the game context associated with the specified room ID.
     *
     * @param roomId the ID of the room for which the game context is requested
     * @return the Game instance associated with the room ID, or null if not found
     */
    @Override
    public Game getGameContext(String roomId) {
        return games.get(roomId);
    }

    /**
     * Adds a new game to the manager using its room ID as the key.
     *
     * @param game the Game instance to be added
     */
    @Override
    public void addGame(Game game) {
        games.put(game.getRoom().getId(), game);
    }

    /**
     * Removes the game associated with the specified room ID from the manager.
     *
     * @param roomId the ID of the room whose game context is to be removed
     */
    @Override
    public void removeGame(String roomId) {
        games.remove(roomId);
    }

    @Override
    public boolean isValidGame(String roomId) {
        return games.containsKey(roomId);
    }


    @Override
    public boolean finishTurn(String roomId) throws Exception {
        Game game = getGameContext(roomId);
        if (game == null) {
            throw new Exception("Game not found for room: " + roomId);
        }

        ReentrantLock gameLock = game.getGameLock();
        gameLock.lock();
        try {
            // Get current round information
            int currentRound = game.getCurrentRound();
            String roleName = game.getCurrentTurn().getRoleName();

            if (!game.getCurrentAction().isScored()) {
                throw new IllegalStateException("Please calculate the score before ending this round");
            }
            // Calculate total score
            int totalScore = game.getCurrentAction().getTotalScore();

            // Determine if successful
            boolean isSuccess = totalScore >= 7;

            // Set the success status and total score of the current action
            Action currentAction = game.getCurrentAction();
            if (currentAction != null) {
                game.setCurrentActionStatus(isSuccess);
                currentAction.setTotalScore(totalScore);
            }

            // Complete the turn
            Action finishedAction = game.finishTurnAndReturnAction();

            // Store in Redis
            actionService.storeAction(roomId, currentRound, roleName, finishedAction);

            // set timer
            timerBuilder.setActionTimer(game);

            // Return whether the operation was successful
            return true;
        } finally {
            gameLock.unlock();
        }
    }



    @Override
    public boolean isPlayerLeader(String roomId, String username) {
        Game game = getGameContext(roomId);
        if (game == null || game.getRoom() == null) {
            return false;
        }

        // Use Room class's getPlayerByName method to find the player
        Player player = game.getRoom().getPlayerByName(username);

        // Check if the player exists and is a leader
        return player != null && player.isLeader();
    }

    @Override
    public void confirmAction(String roomId) throws Exception {
        Game game = getGameContext(roomId);
        if (game == null) {
            throw new Exception("Game not found for room: " + roomId);
        }

        ReentrantLock gameLock = game.getGameLock();
        gameLock.lock();
        try {
            // Confirm action, advance state
            game.confirmAction();
        } finally {
            gameLock.unlock();
        }
    }


    @Override
    public int getCurrentTurnStatus(String roomId) {
        Game game = getGameContext(roomId);
        if (game == null) {
            return -1; // Indicates invalid status
        }
        return game.getTurnStatus();
    }

    @Override
    public Boolean checkOperationIsValid(String roomId, int expectedStatus) throws Exception {
        return games.get(roomId).getTurnStatus() == expectedStatus;
    }


    @Override
    public int calculateScore(String roomId) throws Exception {
        Game game = getGameContext(roomId);
        if (game == null) {
            throw new Exception("Game not found for room: " + roomId);
        }

        ReentrantLock gameLock = game.getGameLock();
        gameLock.lock();
        try {
            return game.calculateTotalScore();
        } finally {
            gameLock.unlock();
        }
    }

    /**
     * determine if the gaming is in the voting phase (normal round + 1)
     * @param roomId identity of the game
     * @return boolean, whether the game is in voting
     * @throws Exception gameNotFound
     */
    @Override
    public boolean isVoting(String roomId) throws Exception {
        Game game = getGameContext(roomId);
        if (game == null) {
            throw new GameNotFoundException("Game not found for room: " + roomId);
        }

        return game.isVotingPhase();
    }

    /**
     * determine if the gaming has finished voting (normal round + 2)
     * @param roomId identity of the game
     * @return boolean, whether the voting is finished
     * @throws Exception gameNotFound
     */
    @Override
    public boolean voteFinished(String roomId) throws Exception {
        Game game = getGameContext(roomId);
        if (game == null) {
            throw new GameNotFoundException("Game not found for room: " + roomId);
        }

        return game.votingFinished();
    }

    /**
     * get all required status data to synchronize the game
     * @param roomId the ID of the room
     * @param username username of the player
     * @return synchronized data
     */
    @Override
    public SynDataDto getSynData(String roomId, String username) throws GameNotFoundException, JsonProcessingException, UserNotFoundException {
        // get current game
        Game gameContext = getGameContext(roomId);
        if (gameContext == null) {
            throw new GameNotFoundException("Game not found for room: " + roomId);
        }

        // get user
        Player user = gameContext.getRoom().getPlayerByName(username);
        if (user == null && !Game.isFacilitator(username)) {
            throw new UserNotFoundException("Username " + username + " does not exist in room " + roomId);
        }

        SynDataDto synDataDto = new SynDataDto();
        // assemble players and roles
        List<SynPlayerDto> players = new ArrayList<>();
        List<SynRoleDto> roles = new ArrayList<>();

        gameContext.getRoom().getRoleHolder().getRoleMap().forEach((roleName, role) -> {
            // assemble roleDto for each role
            SynRoleDto roleDto = new SynRoleDto();
            roleDto.setRoleName(roleName);
            roleDto.setObjectives(role.getObjectives());
            roleDto.setSmileyCount(role.getSmileFace());
            roleDto.setSadCount(role.getSadFace());
            roleDto.setMembers(new ArrayList<>());

            // sort the players in role by slot number (to align with frontend logic)
            List<Player> playersInRole = role.getPlayers();

            // Make up to 3, fill the insufficient ones with null.
            List<Player> paddedPlayers = new ArrayList<>();
            while (paddedPlayers.size() < 3) {
                paddedPlayers.add(new Player(null));
            }

            for (Player player: playersInRole) {
                paddedPlayers.set(player.getSlotNumber(), player);
            }

            paddedPlayers.forEach((player) -> {
                SynPlayerDto dto = player.getName() == null ? null : new SynPlayerDto(player.getName());
                if (dto != null) {
                    players.add(dto);
                }
                roleDto.getMembers().add(dto);
            });

            roles.add(roleDto);
        });

        // add the players in the waiting list
        gameContext.getRoom().getWaitingPlayers().forEach(player ->
                players.add(new SynPlayerDto(player.getName())));

        // assemble roundState
        SynRoundStateDto roundStateDto = new SynRoundStateDto();
        roundStateDto.setCurrentRound(gameContext.getCurrentRound());
        roundStateDto.setCurrentTurn(gameContext.getCurrentTurn().getRoleNum());
        roundStateDto.setActionDtos(actionService.getActionsForCurrentRound(roomId));

        // assemble chat messages
        List<String> chatHistory = chatService.getChatHistory(roomId, StaticData.HASHED_PUBLIC_CHANNEL_ID);
        Map<String , List<String>> chatMessages = new HashMap<>();
        chatMessages.put(StaticData.HASHED_PUBLIC_CHANNEL_ID, chatHistory);

        // assemble vote result
        SynVoteDto voteDto = new SynVoteDto();
        if (!Game.isFacilitator(username)) {
            if (gameContext.votingFinished()) {
                // if the vote has finished
                voteDto.setSubmitted(true);
                voteDto.setSelectedParty(user.getRole().getVoteTarget().getCandidate());
                voteDto.setResult(gameContext.getVoteResult());
            } else {
                // if the vote is not yet finished
                if (user.getRole() != null && user.getRole().getVoteTarget() != null) {
                    // if the role has vote
                    voteDto.setSubmitted(true);
                    voteDto.setSelectedParty(user.getRole().getVoteTarget().getCandidate());
                } else {
                    // if the role has not vote
                    voteDto.setSubmitted(false);
                    voteDto.setSelectedParty(null);
                }
                voteDto.setResult(null);
            }
        }

        // add assembled Objects to synDataDto
        synDataDto.setPlayers(players);
        synDataDto.setRoles(roles);
        synDataDto.setRoundState(roundStateDto);
        synDataDto.setChatMessages(chatMessages);
        synDataDto.setVote(voteDto);

        return synDataDto;
    }

    @Override
    public boolean validNegotiation(String roomId, NegotiateDto negotiateDto) {
        Game gameContext = getGameContext(roomId);
        return gameContext.getCurrentNegotiatingTarget() != null
                && gameContext.getCurrentNegotiatingTarget().getCandidate().equals(negotiateDto.getTarget());

    }

    @Override
    public TurnResultVo getTurnAndRound(String roomId) {
        Game gameContext = getGameContext(roomId);
        return new TurnResultVo(
                gameContext.getCurrentTurn().getRoleNum(),
                gameContext.getCurrentRound()
        );
    }

    @Override
    public void confirmObjectives(String roomId, String roleName) throws Exception {
        Game gameContext = getGameContext(roomId);
        if (gameContext == null || gameContext.getRoom() == null) {
            throw new GameNotFoundException("Game " + roomId + " does not exist");
        }

        Role role = gameContext.getRoom().getRoleHolder().getRole(roleName);

        if (role == null) {
            throw new RoleNotFoundException("Role " + roleName + " does not exist in game " + roomId);
        }

        if (role.isObjectiveConfirmed()) {
            throw new OperationNotAllowedException("Objectives for " + roleName + " have already been confirmed!");
        } else {
            role.setObjectiveConfirmed(true);
        }
    }

    @Override
    public void gameBegin(String roomId) {
        Game gameContext = getGameContext(roomId);
        gameContext.gameBegin();
    }

    @Override
    public GameHistoryDto getGameHistory(String roomId) throws Exception {
        GameHistoryDto gameHistoryDto = new GameHistoryDto();
        Game gameContext = getGameContext(roomId);
        ObjectMapper objectMapper = new ObjectMapper();

        if (gameContext == null) {
            throw new GameNotFoundException("Game not found for room: " + roomId);
        }

        int currentRound = gameContext.getCurrentRound();
        List<RoundHistoryDto> roundHistoryDtoList = new ArrayList<>();

        int minRound = Math.min(gameContext.getCurrentRound(), currentRound);
        for (int r = 1; r <= minRound; r++) {
            RoundHistoryDto roundHistoryDto = new RoundHistoryDto();
            roundHistoryDto.setRoundNumber(r);
            List<TurnHistoryDto> turnHistoryDtoList = new ArrayList<>();

            int maxTurn;
            if (isVoting(roomId)) {
                maxTurn = Game.Turn.values().length;
            } else {
                maxTurn = (r == currentRound) ? gameContext.getCurrentTurn().getRoleNum() : Game.Turn.values().length;
            }
            for (int t = 0; t < maxTurn; t++) {
                TurnHistoryDto turnHistoryDto = new TurnHistoryDto();
                String roleName = Game.Turn.getInstanceByNum(t).getRoleName();
                turnHistoryDto.setRoleName(roleName);

                String actionJson = actionService.getActionJson(roomId, r, roleName);
                Action action = objectMapper.readValue(actionJson, Action.class);
                log.info("Action: " + action);

                turnHistoryDto.setAction(action);
                turnHistoryDtoList.add(turnHistoryDto);
            }
            roundHistoryDto.setTurnHistory(turnHistoryDtoList);
            roundHistoryDtoList.add(roundHistoryDto);
        }
        gameHistoryDto.setRoundHistory(roundHistoryDtoList);
        return gameHistoryDto;
    }

}