package com.example.des.util;

public class Bin {

//    Room Controller
//    @MessageMapping("/create/setup")
//    public void createRoom(@Payload GameSettingDto setup, @Header("reply-to") String replyTo) {
//        try {
//            System.out.println("Start creating room");
//
//            // Initialize the room
//            Room room = new Room();
//            //TODO: implement auto-generated id, User...
//            room.setId("123");
//            room.setFacilitator(new User("kris", "123"));
//
//            // Initialize the game
//            Game game = new Game(room, setup.toGameSettings());
//            gameContextManager.addGame(game);
//
//            // return response
//            String message = "Room " + room.getId() + " has successfully been created.";
//            System.out.println(message);
//            messagingTemplate.convertAndSend(replyTo,
//                    new ResponseMessage(HttpStatus.CREATED.getCode(), "create", room.getId(), message));
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }

//    @MessageMapping("/room/{roomId}/message")
//    public void sendMessage(@Payload String message, @DestinationVariable String roomId) {
//        try {
//            System.out.println(message);
//            Message messageObj = Message.jsonStrToMessage(message);
//            System.out.println(messageObj.getData());
//            messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
//        } catch (Exception e) {
//            // Handle exception (e.g., log the error, send an error message, etc.)
//            e.printStackTrace();
//        }
//    }

//    @MessageMapping("/{roomId}/{roleName}/finalizeAction")
//    public void finalizeAction(@Payload RequestRoundDto requestDto,
//                               @DestinationVariable String roomId,
//                               @DestinationVariable String roleName,
//                               @Header("reply-to") String replyTo) throws Exception {
//        log.debug("finalizeAction called for room: {}, role: {}", roomId, roleName);
//        List<ArgumentDto> arguments = argumentService.getArguments(roomId, requestDto.getRound(), roleName);
//        if (arguments == null || arguments.isEmpty()) {
//            messagingTemplate.convertAndSend(replyTo,
//                    new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "finalizeAction", roomId, "No arguments found"));
//            return;
//        }
//        ActionDto actionDto = new ActionDto();
//        actionDto.setRound(requestDto.getRound());
//        actionDto.setActionDescription("Finalized Action for role: " + roleName + " in round: " + requestDto.getRound());
//        actionDto.setArguments(arguments);
//
//        actionService.storeAction(roomId,requestDto.getRound(), roleName, action);
//        messagingTemplate.convertAndSend(replyTo,
//                new ResponseMessage(HttpStatus.OK.getCode(), "finalizeAction", roomId, "Arguments added/updated successfully"));
//    }


//    @PostMapping("/finalize")
//    public ResponseMessage finalizeRoundActions(@RequestParam String roomId, @RequestParam int round) {
//        log.debug("Finalizing actions for room: {}, round: {}", roomId, round);
//        Game game = gameService.getGameContext(roomId);
//        if (game == null) {
//            log.debug("Game not found for room: {}", roomId);
//            return new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "finalize", roomId, "Game not found for room: " + roomId);
//        }
//        // 调用 Game 中的方法获取本轮每个角色最终拼接后的 action 描述
//        Map<String, String> finalizedActions = game.finalizeRoundActions(round);
//        if (finalizedActions == null || finalizedActions.isEmpty()) {
//            log.debug("No actions found for room: {} in round: {}", roomId, round);
//            return new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "finalize", roomId, "No actions found for round " + round);
//        }
//        // 遍历每个角色，将最终 action 写入 Redis
//        for (Map.Entry<String, String> entry : finalizedActions.entrySet()) {
//            String role = entry.getKey();
//            String finalDescription = entry.getValue();
//            // 构造 ActionDto，将最终描述存入 finalActionDescription 字段
////            Action action = new Action();
////            action.setRound(round);
////            action.setFinalActionDescription(finalDescription);
//            try {
//                actionService.storeAction(roomId, round, role, action);
//                log.info("Stored finalized action for role: {} in room: {} round: {}", role, roomId, round);
//            } catch (Exception e) {
//                log.error("Error storing action for role {}: {}", role, e.getMessage());
//                return new ResponseMessage(HttpStatus.INTERNAL_SERVER_ERROR.getCode(), "finalize", roomId,
//                        "Error storing action for role " + role + ": " + e.getMessage());
//            }
//        }
//        return new ResponseMessage(HttpStatus.OK.getCode(), "finalize", roomId,
//                "Actions finalized and stored successfully for round " + round);
//    }
//    /**
//     * Send ActionDto，including actionDescription pros/cons（arguments）。
//     * According to roomId roleName，
//     * Adding new Action from roundTurnActions in Game
//     * Then adding all argument to that action
//     */
//    @MessageMapping("/{roomId}/{roleName}/setArguments")
//    public void setArguments(@Payload ActionDto actionDto,
//                             @DestinationVariable String roomId,
//                             @DestinationVariable String roleName,
//                             @Header("reply-to") String replyTo) throws Exception {
//        log.debug("setArguments called for room: {}, role: {}", roomId, roleName);
//        // 获取上下文
//        Game game = gameService.getGameContext(roomId);
//        if (game == null) {
//            messagingTemplate.convertAndSend(replyTo,
//                    new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "setArguments", roomId, "Room does not exist"));
//            return;
//        }
//        int round = actionDto.getRound();
//        for (ArgumentDto argDto : actionDto.getArguments()) {
//            argumentService.storeArgument(roomId, round, roleName, argDto);
//        }
//        messagingTemplate.convertAndSend(replyTo,
//                new ResponseMessage(HttpStatus.OK.getCode(), "setArguments", roomId, "Arguments added/updated successfully"));
//    }
//
//    /**
//     * search the arguments for the specified round and role
//     */
//    @GetMapping("/arguments")
//    public ResponseEntity<?> getArguments(@PathVariable String roomId,
//                                          @PathVariable String roleName,
//                                          @RequestParam("round") int round) throws Exception{
//        log.debug("getArguments called for room: {}, role: {}", roomId, roleName);
//        List<ArgumentDto> argumentsList = argumentService.getArguments(roomId, round, roleName);
//        if (argumentsList == null || argumentsList.isEmpty()) {
//            String errorMsg = "No action found for round " + round + " and role " + roleName;
//            return ResponseEntity.status(NOT_FOUND).body(errorMsg);
//        }
//        return ResponseEntity.ok(argumentsList);
//    }
//
//    /**
//     * calculate in game service and return ScoreResponseDto。
//     * 计算当前得分（按理来说应当在确保argument不会增加的情况下计算）
//     */
//    @PostMapping("/calculateScore")
//    public ResponseEntity<?> calculateScore(@PathVariable String roomId,
//                                            @PathVariable String roleName,
//                                            @RequestBody ScoreRequireDto scoreRequest) throws Exception{
//        log.debug("calculateScore called for room: {}, role: {}", roomId, roleName);
//        Game game = gameService.getGameContext(roomId);
//        if (game == null) {
//            String errorMsg = "Room does not exist";
//            return ResponseEntity.status(NOT_FOUND).body(errorMsg);
//        }
//        int score = argumentService.calculateScore(roomId, scoreRequest.getRound(), roleName);
//        ScoreRequireDto responseDto = new ScoreRequireDto(score, scoreRequest.getRound());
//        return ResponseEntity.ok(responseDto);
//    }

//    @MessageMapping("/{roomId}/{roleName}/updateArguments")
//    public void updateArguments(@Payload ArgumentDto argumentDto,
//                                @DestinationVariable String roomId,
//                                @DestinationVariable String roleName,
//                                @Header("reply-to") String replyTo) throws Exception {
//        log.debug("updateArguments called for room: {}, role: {}", roomId, roleName);
//        Game game = gameService.getGameContext(roomId);
//        if (game == null) {
//            messagingTemplate.convertAndSend(replyTo,
//                    new ResponseMessage(HttpStatus.NOT_FOUND.getCode(), "updateArguments", roomId, "Room does not exist"));
//            return;
//        }
//        Action currentAction = game.getCurrentAction();
//        Role role = game.getRoom().getRoleHolder().getRole(roleName);
//        Role senderRole = game.getRoom().getRoleHolder().getRole(argumentDto.getSenderRole());
//        int round = game.getCurrentRound();
//        Argument existingArg = game.findArgument(round, role, argumentDto.getSenderRole(),argumentDto.getDescription());
//        if (existingArg != null) {
//            existingArg.setValid(argumentDto.isValid());
//            existingArg.setSupport(argumentDto.isSupport());
//            existingArg.setDescription(argumentDto.getDescription());
//        }
//        messagingTemplate.convertAndSend(replyTo,
//                new ResponseMessage(HttpStatus.OK.getCode(), "updateArguments", roomId, "Action and arguments added successfully"));
//
//    }

    //    /**
//     * Stores arguments for an action.
//     * @param roomId
//     * @param round
//     * @param role
//     * @param newActionDto
//     * @throws JsonProcessingException
//     */
//    //FIXME:新建一个Arugmentservice更合理，这里需要反序列化+遍历argument比对+合并+序列化，性能消耗非常大
//    @Override
//    public void storeArguments(String roomId, int round, String role, ActionDto newActionDto) throws JsonProcessingException {
//        rwLock.writeLock().lock();
//        try {
//            String existingActionJson = redisService.getHash(ROOM_PREFIX + roomId + ":" + ROUND_PREFIX + round + ":", role);
//            ActionDto mergedActionDto;
//            if (existingActionJson != null) {
//                mergedActionDto = objectMapper.readValue(existingActionJson, ActionDto.class);
//
//                List<ArgumentDto> mergedArguments = mergedActionDto.getArguments();
//                if (mergedArguments == null) {
//                    mergedArguments = new ArrayList<>();
//                }
//                mergedArguments.addAll(newActionDto.getArguments());
//                mergedActionDto.setArguments(mergedArguments);
//                // TODO:更新 actionDescription
//            } else {
//                mergedActionDto = newActionDto;
//            }
//            redisService.putHash(ROOM_PREFIX + roomId + ":" + ROUND_PREFIX + round + ":", role, mergedActionDto);
//        } finally {
//            rwLock.writeLock().unlock();
//        }
//    }

    //    // Helper method：将 List<ArgumentDto> 转换为 List<Argument>
//    private List<Argument> convertArgumentDtos(List<ArgumentDto> argumentDtos,
//                                               com.example.des.models.Game game,
//                                               int round,
//                                               String roleName,
//                                               String senderRoleName) {
//        List<Argument> list = new ArrayList<>();
//        if (argumentDtos != null) {
//            var role = game.getRoom().getRoleHolder().getRole(roleName);
//            var senderRole = game.getRoom().getRoleHolder().getRole(senderRoleName);
//            for (ArgumentDto dto : argumentDtos) {
//                Argument arg = new Argument(round, role, dto.isValid(), dto.getDescription(), dto.isSupport(),senderRole);
//                list.add(arg);
//            }
//        }
//        return list;
//    }

    //    private static final int LOCK_COUNT = 10;
//    private static final ReentrantLock[] locks = new ReentrantLock[LOCK_COUNT];
//
//    static {
//        for (int i = 0; i < LOCK_COUNT; i++) {
//            locks[i] = new ReentrantLock();
//        }
//    }
//    // ObjectMapper instance
//    private static final ObjectMapper objectMapper = new ObjectMapper();
//
//    /**
//     * 分段锁
//     * @param key
//     * @return
//     */
//    private ReentrantLock getLock(String key) {
//        int hash = key.hashCode();
//        int index = (hash & 0x7fffffff) % LOCK_COUNT;
//        return locks[index];
//    }



//    /**
//     * Adds an action for a specific role in the current round.
//     *
//     * @param round The current round number.
//     * @param roleName The role taking the action.
//     * @param actionDescription The description of the action.
//     */
//    public void addActionForRound(int round, String roleName, String actionDescription) {
//        // Create a new Action with the provided description
//        Action newAction = new Action();
//        newAction.setActionDescription(actionDescription);
//
//        // If the round doesn't exist yet in the outer HashMap, create a new HashMap for the turn-action mapping
//        roundTurnActions.computeIfAbsent(round, k -> new HashMap<>());
//
//        // If the role's action list doesn't exist yet in the inner HashMap, create a new ArrayList for storing actions
//        roundTurnActions.get(round).computeIfAbsent(roleName, k -> new ArrayList<>());
//
//        // Add the new action to the role's action list for the specified round
//        roundTurnActions.get(round).get(roleName).add(newAction);
//    }
//
//    /**
//     * Retrieves the actions for a specific round.
//     *
//     * @param round The round number to retrieve actions for.
//     * @return A HashMap containing the turn-action mapping for that round, or null if the round does not exist.
//     */
//    public Map<String, Action> getActionsForRound(int round) {
//        return roundTurnActions.get(round);
//    }

}
