package com.example.des.services.impl;

import com.example.des.enums.VoteEnum;
import com.example.des.exceptions.GameNotFoundException;
import com.example.des.exceptions.OperationNotAllowedException;
import com.example.des.exceptions.RoleNotFoundException;
import com.example.des.models.Game;
import com.example.des.models.Role;
import com.example.des.models.vo.NegotiationResultVo;
import com.example.des.models.vo.VoteResultVo;
import com.example.des.services.GameService;
import com.example.des.services.VoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.locks.ReentrantLock;

@Service
@RequiredArgsConstructor
public class VoteServiceImpl implements VoteService {

    private final GameService gameService;

    /**
     * Handles a vote action from a role to a political target.
     * @param roomId ID of the game room
     * @param roleName name of the voting role
     * @param target the voted political choice
     * @return the number of votes this role has (in case of future multiplier features)
     */
    @Override
    public int voteFor(String roomId, String roleName, VoteEnum target) throws Exception {

        // 检查投票目标不能为null
        if (target == null) {
            throw new IllegalArgumentException("Vote target cannot be null");
        }

        // Find game context
        Game gameContext = gameService.getGameContext(roomId);
        if (gameContext == null) {
            throw new GameNotFoundException("cannot find the game: " + roomId);
        }

        // Find the voting role
        Role role = gameContext.getRoom().getRoleHolder().getRole(roleName);
        if (role == null) {
            throw new RoleNotFoundException("No such role in the game: " + roleName);
        }

        int voteCount;
        synchronized (role.getVoteLock()) {
            // Ensure the role hasn't already voted
            if (role.getVoteTarget() != null) {
                throw new OperationNotAllowedException("Role " + roleName + " has already voted!");
            }

            // Only allow voting during the voting phase
            if (!gameContext.isVotingPhase()) {
                throw new OperationNotAllowedException("The game is not in voting phase!");
            }

            // Record the vote and return the vote weight
            voteCount = role.getVotes();
            role.setVoteTarget(target);
        }

        return voteCount;
    }

    /**
     * Finalizes the voting phase and determines whether to proceed to negotiation or terminate the game.
     * @param roomId game room ID
     * @return the aggregated voting result
     */
    @Override
    public VoteResultVo finishVote(String roomId) throws Exception {
        // Get game context
        Game gameContext = gameService.getGameContext(roomId);
        if (gameContext == null) {
            throw new GameNotFoundException("cannot find the game: " + roomId);
        }

        ReentrantLock gameLock = gameContext.getGameLock();
        gameLock.lock();
        try {
            // Ensure game is in voting phase
            if (!gameContext.isVotingPhase()) {
                throw new OperationNotAllowedException("The game " + roomId + " is not in voting phase! Cannot finish voting");
            }

            // End voting and compute result
            gameContext.finishVote();
            VoteResultVo voteResult = gameContext.getVoteResult();

            // Check if a government can be established
            if (governmentEstablished(voteResult)) {
                gameContext.terminateGame();
                voteResult.setNeedNegotiation(false); // no negotiation needed
            } else {
                // Start negotiation phase
                gameContext.beginNegotiation(voteResult);
                voteResult.setNeedNegotiation(true);
                voteResult.setFirstNegotiateTarget(gameContext.getCurrentNegotiatingTarget().getCandidate());
            }

            return voteResult;
        } finally {
            gameLock.unlock();
        }
    }

    /**
     * Records a role's negotiation opinion toward a target party.
     * @param roomId game room ID
     * @param roleName the role expressing their intent
     * @param party the political party under negotiation
     * @param agree true if supports, false if opposes
     */
    @Override
    public void negotiate(String roomId, String roleName, String party, boolean agree) throws Exception {
        // Get game
        Game gameContext = gameService.getGameContext(roomId);
        if (gameContext == null) {
            throw new GameNotFoundException("cannot find the game: " + roomId);
        }

        // Get role
        Role role = gameContext.getRoom().getRoleHolder().getRole(roleName);
        if (role == null) {
            throw new RoleNotFoundException("No such role in the game: " + roleName);
        }

        if (!gameContext.isNegotiating()) {
            throw new OperationNotAllowedException("The game is not in negotiating phase");
        }

        // Store intent
        role.getNegotiation().put(party, agree);
    }

    /**
     * Evaluates current negotiation result and determines whether to end negotiation or continue with the other party.
     * @param roomId game room ID
     * @return result of the current negotiation phase
     */
    @Override
    public NegotiationResultVo continueNegotiation(String roomId) throws Exception {
        Game gameContext = gameService.getGameContext(roomId);
        if (gameContext == null) {
            throw new GameNotFoundException("cannot find the game: " + roomId);
        }

        if (!gameContext.isNegotiating()) {
            throw new OperationNotAllowedException("The game is not in negotiating phase");
        }

        NegotiationResultVo negotiationResult = gameContext.getNegotiationResult();

        // Count positive (agree) and negative votes
        long agreeCount = negotiationResult.getIntends().values().stream()
                .filter(Boolean.TRUE::equals).count();
        long disagreeCount = negotiationResult.getIntends().size() - agreeCount;

        if (agreeCount > disagreeCount) {
            // Enough support: negotiation succeeded, end game
            gameContext.finishNegotiation();
        } else {
            // Negotiation failed, try with the other party
            VoteEnum nextTarget = gameContext.getCurrentNegotiatingTarget() == VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT
                    ? VoteEnum.RADICAL_SHIFT_TO_THE_RIGHT : VoteEnum.CURRENT_POLITICAL_ESTABLISHMENT;
            gameContext.setCurrentNegotiatingTarget(nextTarget);
            negotiationResult.setNextTarget(nextTarget.getCandidate());
        }

        return negotiationResult;
    }

    /**
     * Checks if vote result meets the threshold to establish a government.
     * @param voteResultVo aggregated vote result
     * @return true if sufficient support/opposition, false otherwise
     */
    private boolean governmentEstablished(VoteResultVo voteResultVo) {
        int sumSup = voteResultVo.getSupportive().values().stream().mapToInt(Integer::intValue).sum();
        int sumUnSup = voteResultVo.getUnSupportive().values().stream().mapToInt(Integer::intValue).sum();
        return sumSup >= 10 || sumUnSup >= 10;
    }
}
