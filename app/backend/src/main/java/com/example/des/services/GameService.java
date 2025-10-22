package com.example.des.services;

import com.example.des.models.Game;
import com.example.des.models.dto.NegotiateDto;
import com.example.des.models.dto.historyData.GameHistoryDto;
import com.example.des.models.dto.synchronizeData.SynDataDto;
import com.example.des.models.vo.TurnResultVo;

public interface GameService {

    /**
     * Retrieves the game context associated with the specified room ID.
     *
     * @param roomId the ID of the room for which the game context is requested
     * @return the Game instance associated with the room ID, or null if not found
     */
    Game getGameContext(String roomId);

    /**
     * Adds a new game to the manager using its room ID as the key.
     *
     * @param game the Game instance to be added
     */
    void addGame(Game game);

    /**
     * Removes the game associated with the specified room ID from the manager.
     *
     * @param roomId the ID of the room whose game context is to be removed
     */
    void removeGame(String roomId);

    /**
     * Determine if a given roomId is valid.
     *
     * @param roomId the ID of the room whose game context is to be removed
     */
    boolean isValidGame(String roomId);

    /**
     * 完成当前回合，计算得分并判断动作是否成功
     *
     * @param roomId 房间ID
     * @return 操作是否成功
     * @throws Exception 如果游戏不存在或计算失败
     */
    boolean finishTurn(String roomId) throws Exception;

    int calculateScore(String roomId) throws Exception;

    /**
     * 检查指定用户是否为角色领导者
     *
     * @param roomId 房间ID
     * @param username 用户名
     * @return 如果用户是领导者返回true，否则返回false
     */
    boolean isPlayerLeader(String roomId, String username);

    /**
     * 确认当前动作并进入论点阶段
     *
     * @param roomId 房间ID
     * @throws Exception 如果游戏不存在或动作无法确认
     */
    void confirmAction(String roomId) throws Exception;

    int getCurrentTurnStatus(String roomId);
// calculateScore方法已存在于GameServiceImpl中，只需在接口中声明

    /**
     * Check if the operation is allowed at current status.
     *
     * @param roomId the ID of the room which game is going to be checked
     * @return the status of the game
     * */
    Boolean checkOperationIsValid(String roomId, int expectedStatus) throws Exception;

    boolean isVoting(String roomId) throws Exception;

    boolean voteFinished(String roomId) throws Exception;

    /**
     * get all required status data to synchronize the game
     * @param roomId the ID of the room
     * @param username username of the player
     * @return synchronized data
     */
    SynDataDto getSynData(String roomId, String username) throws Exception;

    GameHistoryDto getGameHistory(String roomId) throws Exception;

    boolean validNegotiation (String roomId, NegotiateDto negotiateDto);

    TurnResultVo getTurnAndRound (String roomId);

    void confirmObjectives (String roomId, String roleName) throws Exception;

    void gameBegin (String roomId);
}

