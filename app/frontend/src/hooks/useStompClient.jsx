import { useCallback, useEffect } from "react";
import { useWebSocketContext } from "../context/WebSocketContext";
import { useStompManagerContext } from "../context/StompManagerContext";
import { useNavigate } from "react-router-dom";

import { addMember, removeMember } from "../store/rolesSlice";
import { useDispatch } from "react-redux";
import { persistor } from "../store/store.js";

import { setUser, setRoomId } from "../store/userSlice";
import {
  addObjective as addObjectiveinStore,
  removeObjective as removeObjectiveinStore,
} from "../store/rolesSlice";
import {
  startGame as startGameinStore,
  finishTurn as finishTurninStore,
  updateAction as updateActioninStore,
  addArgument as addArgumentinStore,
  deleteArgument as deleteArgumentinStore,
  updateArgumentValid as updateArgumentValidStore,
  setTotalRounds,
  allowDiceRoll,
} from "../store/roundStateSlice";
import {
  playerJoined,
  playerRemoved,
  roleSelected,
  objectiveCofirmed,
} from "../store/playersSlice";
import { setChatHistory, addMessage } from "../store/chatSlice";
import { useStore } from "react-redux";
import useDataSync from "../hooks/useDataSync";
import { setFace } from "../store/rolesSlice";
import { updateVoteStatus, setAllStatus } from "../store/voteProgressSlice";
import { setVoteResult, setTeamLeaderVote } from "../store/voteSlice";
import {
  addNegotiation,
  setNegotiationResult,
} from "../store/negotiationSlice";
import {
  setCurrentActionResult,
  resetCurrentActionResult,
} from "../store/currentActionResultSlice.js";

import { setTimer, resetTimer } from "../store/countdownTimerSlice.js";

const useStompClient = () => {
  const { client, isConnected } = useWebSocketContext();
  const { subscribeToTopic, unsubscribeAll } = useStompManagerContext();
  const navigate = useNavigate();

  const dispatch = useDispatch();
  const { syncData } = useDataSync();

  const store = useStore();

  const handleReceiveRoomResonse = useCallback(
    (responseObj) => {
      const currentState = store.getState();
      const { roles } = currentState.rolesState;
      const { authRole, username } = currentState.userState;

      switch (responseObj.type) {
        case "join": {
          console.log("🟢 New player joined:", responseObj.body.username);
          dispatch(playerJoined(responseObj.body));
          break;
        }

        case "remove player": {
          console.log("🟢 Player removed:", responseObj.body);
          const removedPlayer = responseObj.body;
          if (removedPlayer === username) {
            console.log("you are removed from the game");
            alert("You are removed from the game");
            logout();
            navigate("/");
          }
          dispatch(playerRemoved(removedPlayer));
          dispatch(removeMember({ memberName: removedPlayer }));

          break;
        }

        case "change game state": {
          console.log("🟢 Game state changed:", responseObj.body);
          const { changeToState } = responseObj.body;

          if (responseObj.body && authRole !== "facilitator") {
            if (changeToState === "game start") {
              navigate("/game");
              dispatch(startGameinStore(changeToState));
            } else if (changeToState === "set objectives") {
              navigate("/set-objectives");
            } else if (changeToState === "allow dice roll") {
              dispatch(allowDiceRoll());
            }
          } else if (responseObj.body && authRole === "facilitator") {
            if (changeToState === "game start") {
              dispatch(startGameinStore(changeToState));
            } else if (changeToState === "allow dice roll") {
              dispatch(allowDiceRoll());
            }
          }

          break;
        }

        case "choose role": {
          console.log("🟢 Player chose role:", responseObj.body);
          // ? Broadcast to everyone
          const { username, roleName, slotNumber } = responseObj.body;
          dispatch(addMember({ username, roleName, slotNumber }));
          dispatch(roleSelected({ username }));

          break;
        }

        case "add objective": {
          console.log("🟢 Objective added:", responseObj.body);
          const { roleName, objective } = responseObj.body;
          dispatch(addObjectiveinStore({ roleName, objective }));
          const role = roles.find((role) => role.roleName === roleName);
          console.log("role when add objective", role.members);

          break;
        }

        case "remove objective": {
          console.log("🟢 Objective removed:", responseObj.body);
          const { roleName, objective } = responseObj.body;
          dispatch(removeObjectiveinStore({ roleName, objective }));
          break;
        }

        case "confirm objectives": {
          console.log("🟢 Confirm objectives:", responseObj.body);
          const roleName = responseObj.body;
          console.log("====rolesin confirm objectives====", roles);

          const role = roles.find((role) => role.roleName === roleName);
          if (!role) {
            console.error(`Role ${roleName} not found`);
            break;
          }
          console.log("role", role, role.members);

          dispatch(objectiveCofirmed(role.members));
          break;
        }

        case "chat": {
          if (responseObj.body) {
            const chatMessage = {
              ...responseObj.body,
              channelId: responseObj.body.channelId, // Make sure there is a channelId in the message
            };
            dispatch(
              addMessage({
                channelId: responseObj.body.channelId,
                message: responseObj.body,
              }),
            );
          } else {
            console.warn("Received chat message missing body", responseObj);
          }
          break;
        }

        case "actionAdded": {
          console.log("🟢 Action added:", responseObj.body);
          dispatch(updateActioninStore(responseObj.body));
          break;
        }

        case "setArguments": {
          console.log("🟢 Arguments set:", responseObj.body);
          dispatch(addArgumentinStore(responseObj.body));
          break;
        }

        case "deleteArguments": {
          // Broadcast to delete the argument message
          console.log("🟢 Arguments deleted:", responseObj.body);
          dispatch(deleteArgumentinStore(responseObj.body));
          break;
        }

        case "updateArguments": {
          console.log("🟢 updateArguments received:", responseObj.body);
          dispatch(updateArgumentValidStore(responseObj.body));
          break;
        }

        case "finishTurn": {
          console.log("🟢 Finish Turn:", responseObj.body);
          dispatch(finishTurninStore(responseObj.body));
          dispatch(resetCurrentActionResult());

          break;
        }

        case "voting": {
          console.log("🔔 Voting phase started!");
          if (authRole !== "facilitator") {
            navigate("/score");
          }
          break;
        }

        case "timeStamp": {
          console.log("🟢 Time stamp received:", responseObj.body);
          dispatch(resetTimer());

          dispatch(setTimer(responseObj.body));

          break;
        }

        case "calculateScore": {
          console.log("🟢 CalculateScore:", responseObj.body);
          dispatch(setCurrentActionResult(responseObj.body));

          break;
        }

        case "addFace": {
          console.log("🟢 Received addFace broadcast:", responseObj.body);

          dispatch(
            setFace({
              roleName: responseObj.body.roleName,
              smileyCount: responseObj.body.smileFace,
              sadCount: responseObj.body.sadFace,
            }),
          );
          break;
        }

        case "vote": {
          console.log("🗳️ Vote received:", responseObj.body);

          dispatch(
            updateVoteStatus({
              teamId: responseObj.body.roleName,
              choice: responseObj.body.supportCurrent
                ? "ESTABLISHMENT"
                : "RADICAL",
            }),
          );
          dispatch(
            setTeamLeaderVote({
              roleName: responseObj.body.roleName,
              supportCurrent: responseObj.body.supportCurrent,
            }),
          );
          break;
        }

        case "finishVote": {
          console.log("🏁 Vote finish received:", responseObj.body);
          if (responseObj.body) {
            // Set the voting results on the student end to be displayed
            const {
              supportive = {},
              unSupportive = {},
              needNegotiation,
              firstNegotiateTarget,
            } = responseObj.body;

            // Calculate the total number of votes
            const supportiveTotal = Object.values(supportive).reduce(
              (sum, votes) => sum + votes,
              0,
            );
            const unsupportiveTotal = Object.values(unSupportive).reduce(
              (sum, votes) => sum + votes,
              0,
            );

            console.log(
              `Voting result statistics: Stability ${supportiveTotal} votes，radical ${unsupportiveTotal} votes`,
            );
            console.log(`Need to negotiate: ${needNegotiation ? "yes" : "no"}`);
            if (needNegotiation) {
              console.log(
                `The objective of the first round of consultation: ${firstNegotiateTarget}`,
              );
            }

            // Store the results to Redux
            dispatch(
              setVoteResult({
                ...responseObj.body,
                supportiveTotal,
                unsupportiveTotal,
                winner:
                  supportiveTotal > unsupportiveTotal
                    ? "ESTABLISHMENT"
                    : "RADICAL",
              }),
            );

            if (needNegotiation === false) {
              if (authRole !== "facilitator") {
                navigate("/out-come");
              // } else {
              //   navigate("/election-result");
              }
            }

            // Update the final voting status of the teacher end
            const map = {};
            Object.keys(supportive).forEach((r) => (map[r] = "ESTABLISHMENT"));
            Object.keys(unSupportive).forEach((r) => (map[r] = "RADICAL"));
            dispatch(setAllStatus(map));
          }
          break;
        }

        case "negotiate": {
          console.log(
            "🟢 [Broadcast] Negotiation:",
            responseObj.body || responseObj.message,
          );
          dispatch(addNegotiation(responseObj.body));
          break;
        }

        case "continueNegotiate": {
          console.log(
            "🟢 Received continue negotiation result:",
            responseObj.body,
          );
          dispatch(setNegotiationResult(responseObj.body));
          break;
        }

        default: {
          console.log("Unhandled message type:", responseObj.type);
          break;
        }
      }
    },
    [store],
  );

  const handleReplyMessage = useCallback((responseObj) => {
    switch (responseObj.type) {
      case "join":
        if (responseObj.status !== 200) {
          console.error("🚨 [Reply] Player join failed:", responseObj.message);
          return;
        }
        dispatch(playerJoined(responseObj.body));
        console.log("✅ [Reply] Player join success:", responseObj.body);
        break;

      case "total round": {
        console.log("🟢 total round", responseObj.body);
        dispatch(setTotalRounds(responseObj.body));
        break;
      }

      case "choose role":
        if (responseObj.status !== 200) {
          console.error(
            "🚨 [Reply] Role selection failed:",
            responseObj.message,
          );
          return;
        }
        console.log("✅ [Reply] Role chosen:", responseObj.body);

        break;

      case "error":
        console.error("❌ [Reply] Server error:", responseObj.message);
        break;

      case "vote":
        if (responseObj.status !== 200) {
          console.error("🚨 [Reply] Vote failed:", responseObj.message);
          return;
        }
        console.log("✅ [Reply] Vote successful:", responseObj.body);
        break;

      case "finishVote":
        if (responseObj.status !== 200) {
          console.error("🚨 [Reply] Finish vote failed:", responseObj.message);
          return;
        }
        console.log("✅ [Reply] Finish vote successful:", responseObj.body);
        break;

      case "negotiate":
        console.log("✅ [Reply] Negotiation acknowledged");
        break;

      default:
        console.log("ℹ️ [Reply] Unhandled reply type:", responseObj.type);
        break;
    }
  }, []);

  const syncSubscriptionAndData = useCallback(() => {
    const currentState = store.getState();
    const { username, roomId } = currentState.userState;
    if (!client || !isConnected) return;
    if (!roomId || !username) {
      console.log(
        "no roomId or username for subscription, skip init subscription",
      );
      return;
    }

    console.log("🔄 Resubscribing to topics...");

    const unsubRoom = subscribeToTopic(
      `/topic/room/${roomId}`,
      handleReceiveRoomResonse,
    );
    const unsubReply = subscribeToTopic(
      `/topic/replies/${username}`,
      handleReplyMessage,
    );

    syncData(roomId, username).catch((err) => {
      console.warn("⚠️ Failed to sync game data:", err.message);
    });

    return () => {
      unsubRoom?.();
      unsubReply?.();
    };
  }, [client, isConnected]);

  /**
   * Subscribe to a WebSocket topic to receive messages.
   * Prevents duplicate subscriptions.
   */

  //TODO:HTTP request should not be in stomp client
  const fetchChatHistory = async (roomId, channelId) => {
    if (!roomId || !channelId) {
      console.warn("🚨 Missing roomId or channelId for chat history");
      return;
    }
    try {
      const response = await fetch(
        `http://localhost:8080/chat/history/${roomId}/${channelId}`,
      );
      if (!response.ok) throw new Error("Failed to fetch chat history");
      const history = await response.json();
      dispatch(setChatHistory({ channelId, history }));
    } catch (error) {
      console.error("🚨 Error fetching chat history:", error);
    }
  };

  const subscribeToChatChannel = useCallback(
    async (roomId, channelId) => {
      const currentState = store.getState();
      const { username } = currentState.userState;
      if (!client || !isConnected) {
        console.error(
          "🚨 WebSocket not connected. Cannot subscribe to chat channel.",
        );
        return;
      }

      if (!roomId || !channelId) {
        console.warn(
          "🚨 Missing roomId or channelId for subscribe To ChatChannel",
        );
        return;
      }

      const topic = `/topic/chat/${roomId}/${channelId}`;

      console.log(`📩 Subscribing to chat channel: ${topic}`);

      // Subscribe using the global Subscription manager
      const unsubscribe = subscribeToTopic(topic, (responseObj) => {
        try {
          //if the message type is chat, use responseObj.body as the message data
          if (responseObj.type === "chat" && responseObj.body) {
            if (responseObj.body.sender === username) {
              console.log("my message, no update");
              return;
            }
            dispatch(addMessage({ channelId, message: responseObj.body }));
          } else {
            // For other types, pass the entire object directly
            dispatch(addMessage({ channelId, message: responseObj }));
          }
        } catch (error) {
          console.error("🚨 Error parsing chat message:", error);
        }
      });

      // Pull the historical records
      await fetchChatHistory(roomId, channelId);

      return unsubscribe; // Return the unsubscribe function
    },
    [client, isConnected],
  );

  const unsubscribeFromChatChannel = (unsubscribeFunc) => {
    if (typeof unsubscribeFunc === "function") {
      unsubscribeFunc();
    }
  };

  /**
   * Join an existing game room.
   */
  const joinRoom = async (username, roomId, callback) => {
    const currentState = store.getState();
    const { authRole } = currentState.userState;
    if (!client || !isConnected) {
      const errorResponse = {
        status: 400,
        message: "WebSocket not connected",
      };
      if (callback) callback(errorResponse);
      return errorResponse;
    }

    console.log("📤 Sending join room request:", { username, roomId });

    const replyTo = `/topic/replies/${username}`;
    dispatch(setUser(username));

    if (authRole === "facilitator") {
      dispatch(setRoomId(roomId));
      subscribeToTopic(`/topic/room/${roomId}`, handleReceiveRoomResonse);
      subscribeToTopic(replyTo, handleReplyMessage);

      return {
        status: 200,
        body: roomId,
        message: "Facilitator joined successfully",
      };
    }

    const joinPromise = new Promise((resolve, reject) => {
      const timeoutId = setTimeout(() => {
        reject(new Error("Join room request timed out"));
      }, 10000);
      subscribeToTopic(replyTo, async (response) => {
        handleReplyMessage(response);
        if (callback) callback(response);

        if (response.status === 200 && response.type === "join") {
          clearTimeout(timeoutId);
          dispatch(setRoomId(roomId));
          await syncData(roomId, username);
          resolve(response);
          subscribeToTopic(`/topic/room/${roomId}`, handleReceiveRoomResonse);
        } else if (response.status !== 200) {
          console.error("🚨 Failed in reply to:", response.message);
          reject(new Error(response.message || "Join room failed"));
        }
      });
    });

    client.send(
      `/app/join/${roomId}`,
      { "reply-to": replyTo },
      JSON.stringify({ username }),
    );

    const joinResult = await joinPromise;

    console.log("Join room result:", joinResult);
    return joinResult;
  };

  const logout = () => {
    const currentState = store.getState();
    const { username, roomId } = currentState.userState;

    removePlayer(username);
    console.log("Removing player:", username);

    unsubscribeAll();
    console.log("Unsubscribing from all topics");

    persistor.purge().then(() => {
      navigate("/");
      console.log("navigate to /");
    });

    dispatch({ type: "RESET_ALL" });
  };

  const removePlayer = (playerName, callback) => {
    const currentState = store.getState();
    const { username, roomId } = currentState.userState;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    console.log("📤 Sending remove player request:", playerName);
    const replyTo = `/topic/replies/${username}`;

    client.send(`/app/removePlayer/${roomId}/${playerName}`, {
      "reply-to": replyTo,
    });
  };

  /*
    * Change game state by facilitator
    
  */
  const changeGameState = (changeToState, callback) => {
    const currentState = store.getState();
    const { username, roomId } = currentState.userState;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    const changeGameStateDto = {
      changeToState,
    };

    console.log("📤 Sending change game state request:", changeGameStateDto);
    const replyTo = `/topic/replies/${username}`;

    client.send(
      `/app/changeGameState/${roomId}`,
      { "reply-to": replyTo },
      JSON.stringify(changeGameStateDto),
    );
  };

  const chooseRole = (roleName, slotNumber, callback) => {
    const currentState = store.getState();
    const { username, roomId } = currentState.userState;
    if (!client || !isConnected) {
      console.error("🚨 Websocker not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    const chooseRoleDto = {
      username,
      roleName,
      slotNumber,
    };

    console.log("📤 send choose role request to server:", chooseRoleDto);
    const replyTo = `/topic/replies/${chooseRoleDto.username}`;

    client.send(
      `/app/chooseRole/${roomId}`,
      { "reply-to": replyTo },
      JSON.stringify(chooseRoleDto),
    );
  };

  // TODO: this is stomp client , you should never addd a http request here
  // TODO: don't just copy and paste the code to useHttpClient, in useHttpClient we use axios
  //TODO: if this only a get request, you should use useHttpClient
  const getCurrentAction = (roomId, callback) => {
    const currentState = store.getState();
    const { username } = currentState.userState;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback) callback(null);
      return;
    }

    console.log(`📤 Sending get current action request for room: ${roomId}`);
    const replyTo = `/topic/replies/${username}`;

    subscribeToTopic(replyTo, (response) => {
      if (response.status === 200) {
        console.log("✅ Current action retrieved successfully");
        if (callback) callback(response.body);
      } else {
        console.error("🚨 Failed to get current action:", response.message);
        if (callback) callback(null);
      }
    });

    client.send(
      `/app/getCurrentAction/${roomId}`,
      { "reply-to": replyTo },
      JSON.stringify({}),
    );
  };

  const updateAction = (roomId, actionDto, callback) => {
    const currentState = store.getState();
    const { username } = currentState.userState;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    console.log("📤 Sending update action request:", actionDto);
    const replyTo = `/topic/replies/${username}`;
    console.log("update action dto", actionDto);

    subscribeToTopic(replyTo, (response) => {
      if (callback) callback(response);
    });
    client.send(
      `/app/updateAction/${roomId}`,
      { "reply-to": replyTo },
      JSON.stringify(actionDto),
    );
  };
  const finishTurn = (callback) => {
    const currentState = store.getState();

    const currentTurn = currentState.roundState.currentTurn;
    const currentRole = currentState.rolesState.roles[currentTurn];

    const { username, roomId } = currentState.userState;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    console.log(
      `📤 Sending finish turn request for room: ${roomId}, role: ${currentRole}`,
    );
    const replyTo = `/topic/replies/${username}`;

    client.send(
      `/app/finishTurn/${roomId}/${currentRole}`,
      { "reply-to": replyTo },
      {},
    );
  };

  const addObjective = (roleName, objective, roomId, callback) => {
    console.log("addObjective in useStompClient");
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    const chooseObjectiveDto = {
      roleName,
      objective,
    };

    console.log("📤 Sending choose objective request:", chooseObjectiveDto);
    // const replyTo = `/topic/replies/${roleName}`;

    // dispatch(addObjectiveinStore(chooseObjectiveDto));
    client.send(
      `/app/addObjective/${roomId}`,
      { "reply-to": `/topic/replies/${roomId}` },
      JSON.stringify(chooseObjectiveDto),
    );
  };

  const removeObjective = (roleName, objective, roomId, callback) => {
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    const removeObjectiveDto = {
      roleName,
      objective,
    };

    console.log("📤 Sending remove objective request:", removeObjectiveDto);

    // dispatch(removeObjectiveinStore(removeObjectiveDto));

    client.send(
      `/app/removeObjective/${roomId}`,
      { "reply-to": `/topic/replies/${roomId}` },
      JSON.stringify(removeObjectiveDto),
    );
  };
  const addArgument = (description, support, callback) => {
    const currentState = store.getState();
    const { roles } = currentState.rolesState;
    const { roomId, username } = currentState.userState;
    const myRole = roles.find((role) =>
      role.members.some((member) => member && member.username === username),
    );
    const roleName = myRole ? myRole.roleName : null;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    const argumentDto = {
      description,
      valid: false,
      support,
      senderUser: username,
      senderRole: roleName,
    };

    // Send to the server
    console.log("📤 Sending add argument request:", argumentDto);
    console.log("roomId", roomId);
    client.send(
      `/app/addArgument/${roomId}`,
      { "reply-to": `/topic/replies/${roomId}` },
      JSON.stringify(argumentDto),
    );
  };

  const confirmObjectives = (callback) => {
    const currentState = store.getState();
    const { roles } = currentState.rolesState;
    const { username, roomId } = currentState.userState;

    const myRole = roles.find((role) =>
      role.members.some((member) => member && member.username === username),
    );
    const roleName = myRole ? myRole.roleName : null;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    console.log("📤 Sending confirm objectives request:", roleName);
    client.send(`/app/confirmObjectives/${roomId}/${roleName}`, {
      "reply-to": `/topic/replies/${roomId}`,
    });
  };

  const deleteArgument = (
    { roleName, description, senderRole, senderUser },
    callback,
  ) => {
    const currentState = store.getState();
    const { roomId } = currentState.userState;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    // Construct the argumentDto object
    const argumentDto = {
      description, // Make sure that the description is a string
      senderRole,
      senderUser,
    };

    // // Dispatch to Redux
    // console.log("Dispatching deleteArgument:", argumentDto);
    // dispatch(deleteArgumentinStore(argumentDto));

    // Send data to the server
    console.log("📤 Sending delete argument request:", argumentDto);
    client.send(
      `/app/deleteArgument/${roomId}`,
      { "reply-to": `/topic/replies/${roomId}` },
      JSON.stringify(argumentDto),
    );
  };

  const updateValidState = (argumentDto) => {
    const currentState = store.getState();
    const { roomId } = currentState.userState;
    if (!client || !isConnected) {
      console.error("WebSocket not connected");
      return;
    }

    console.log("📤 Sending update valid argument request:", argumentDto);
    client.send(
      `/app/setValid/${roomId}`,
      { "reply-to": `/topic/room/${roomId}` },
      JSON.stringify(argumentDto),
    );
  };

  /**
   * Send a chat message.
   */
  const sendMessage = (destination, payload) => {
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected. Cannot send message.");
      return;
    }

    console.log("📤 Sending chat message:", payload);
    client.send(destination, {}, JSON.stringify(payload));
    dispatch(addMessage({ channelId: payload.channelId, message: payload }));
  };

  const addFace = (cardRoleName, isSmile) => {
    const currentState = store.getState();
    const { username, roomId } = currentState.userState;
    if (!client || !isConnected) {
      console.error("WebSocket not connected");
      return;
    }

    if (!roomId) {
      console.error("roomId is undefined, cannot send addFace request");
      return;
    }
    const payload = {
      roleName: cardRoleName,
      isSmileFace: isSmile,
    };

    client.send(
      `/app/addFace/${roomId}`,
      { "reply-to": `/topic/replies/${username}` },
      JSON.stringify(payload),
    );
    console.log("STOMP addFace message sent:", payload);
  };

  const getDiceResult = (callback) => {
    const currentState = store.getState();
    const { roles } = currentState.rolesState;
    const { username, roomId } = currentState.userState;
    const myRole = roles.find((role) =>
      role.members.some((member) => member && member.username === username),
    );
    const roleName = myRole ? myRole.roleName : null;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      if (callback)
        callback({ status: "error", message: "WebSocket not connected" });
      return;
    }

    console.log(
      `📤 Sending get dice result request for room: ${roomId}, role: ${roleName}`,
    );
    const replyTo = `/topic/replies/${username}`;

    client.send(`/app/calculateScore/${roomId}`, { "reply-to": replyTo });
  };

  const sendVoteMessage = (destination, body, headers = {}) => {
    if (!client || !isConnected) {
      console.error("🚨 STOMP client not ready");
      return;
    }

    console.log(`📤 Sending to ${destination}:`, body);
    client.send(destination, headers, JSON.stringify(body));
  };

  const subscribeToVoteTopic = useCallback(
    (roomId) => {
      if (!client || !isConnected) {
        console.error("🚨 WebSocket not connected.");
        return () => {};
      }

      const topic = `/topic/room/${roomId}`;
      console.log(`✅ SUBSCRIBE ${topic}`);

      return subscribeToTopic(topic, (msg) => {
        try {
          console.log(`📩 Received message from ${topic}:`, msg);

          // Distribute and process according to the message type
          switch (msg.type) {
            // Handle individual voting messages
            case "vote": {
              if (!msg.body || !msg.body.roleName) {
                console.warn("⚠️ Invalid vote message:", msg);
                return;
              }

              const { roleName, supportCurrent } = msg.body;
              const choice = supportCurrent ? "ESTABLISHMENT" : "RADICAL";

              console.log(`🗳️ Vote received: ${roleName} -> ${choice}`);

              dispatch(updateVoteStatus({  teamId: roleName, choice }));
              
              dispatch(
                setTeamLeaderVote({
                  roleName,
                  supportCurrent,
                }),
              );
              break;
            }

            // Handle the message of the end of the voting
            case "finishVote": {
              if (!msg.body) {
                console.warn("⚠️ Invalid finishVote message:", msg);
                return;
              }

              console.log("🏁 Vote finished, final results:", msg.body);

              // Set the voting results on the student end to be displayed
              const { supportive = {}, unSupportive = {} } = msg.body;
              //dispatch(setVoteResult(msg.body));

              const supportiveTotal = Object.values(supportive).reduce(
                (sum, votes) => sum + votes,
                0,
              );
              const unsupportiveTotal = Object.values(unSupportive).reduce(
                (sum, votes) => sum + votes,
                0,
              );

              dispatch(
                setVoteResult({
                  ...msg.body,
                  supportiveTotal,
                  unsupportiveTotal,
                  winner:
                    supportiveTotal > unsupportiveTotal
                      ? "ESTABLISHMENT"
                      : "RADICAL",
                }),
              );

              // Update the final voting status of the teacher end
              const map = {};
              Object.keys(supportive).forEach(
                (r) => (map[r] = "ESTABLISHMENT"),
              );
              Object.keys(unSupportive).forEach((r) => (map[r] = "RADICAL"));
              dispatch(setAllStatus(map));
              break;
            }

            // Handle messages in the old format (without the type field)
            default: {
              // Handle the old-format messages that have no type field but contain roleName and supportCurrent
              if (
                msg.roleName !== undefined &&
                msg.supportCurrent !== undefined
              ) {
                const { roleName, supportCurrent } = msg;
                const choice = supportCurrent ? "ESTABLISHMENT" : "RADICAL";

                console.log(`🗳️ Legacy vote format: ${roleName} -> ${choice}`);

                dispatch(
                  updateVoteStatus({
                    teamId: roleName,
                    choice: choice,
                  }),
                );
              }
            }
          }
        } catch (err) {
          console.error("Error processing message:", err);
        }
      });
    },
    [client, isConnected, subscribeToTopic],
  );

  //The teacher's end of the voting is triggered
  const finishVote = useCallback(
    (roomId, onComplete) => {
      if (!client || !isConnected) {
        console.error("🚨 WebSocket not connected");
        onComplete?.({ success: false, message: "not connected" });
        return;
      }

      console.log(`🏁 Finishing vote for room ${roomId}`);

      // Generate a unique reply ID
      const replyId = `reply-${Date.now()}-${Math.random().toString(36).substring(2, 9)}`;
      const replyTo = `/topic/replies/${replyId}`;

      // Subscribe to one-time replies
      const unsub = client.subscribe(replyTo, (frame) => {
        try {
          const res = JSON.parse(frame.body);
          console.log(`📩 Finish vote response:`, res);

          if (res.status === 200) {
            console.log("✅ Vote finished successfully");
            onComplete?.({ success: true });
          } else {
            console.error("❌ Vote finish error:", res.message);
            onComplete?.({
              success: false,
              message: res.message || "Unknown error",
            });
          }
        } catch (e) {
          console.error("❌ Failed to parse response:", e);
          onComplete?.({ success: false, message: "Invalid response" });
        } finally {
          unsub.unsubscribe();
        }
      });

      // Send a request to end the voting
      client.send(
        `/app/finishVote/${roomId}`,
        { "reply-to": replyTo },
        JSON.stringify({}),
      );
    },
    [client, isConnected],
  );

  // Negotiation voting to agreement
  const sendNegotiation = (payload, callback) => {
    const { roleName, target, agree } = payload;
    const currentState = store.getState();
    const { username, roomId } = currentState.userState;

    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      return;
    }

    if (typeof target !== "string") {
      console.error(
        "❌ Invalid target type. Must be a string. Got:",
        typeof target,
        target,
      );
      return;
    }

    const replyTo = `/topic/replies/${username}`;
    console.log("📤 Sending negotiation:", payload);

    subscribeToTopic(replyTo, (response) => {
      if (response.status === 200) {
        console.log("✅ Negotiation sent successfully");
        if (callback) callback();
      } else {
        console.warn("❌ Negotiation failed", response.message);
      }
    });

    client.send(
      `/app/negotiate/${roomId}`,
      { "reply-to": replyTo },
      JSON.stringify(payload), // Send the payload directly
    );
  };

  //Used to test negatiate
  const setNegotiationTarget = async (roomId, target) => {
    try {
      const response = await fetch(
        `http://localhost:8080/vote/negotiationTarget/${roomId}/${encodeURIComponent(target)}`,
        {
          method: "PUT",
        },
      );

      if (!response.ok) {
        console.error(`❌ HTTP Error! status: ${response.status}`);
        return false; // Return directly to failure
      }

      const success = await response.json();

      if (success) {
        console.log("✅ Negotiation target set successfully!");
      } else {
        console.warn("⚠️ Negotiation target was set but response is false");
      }

      return success;
    } catch (error) {
      console.error("❌ Failed to set negotiation target:", error);
      return false; // Return false when an error occurs
    }
  };

  const subscribeToNegotiation = () => {
    const currentState = store.getState();
    const { username } = currentState.userState;
    if (!client || !isConnected || !username) return;

    const replyTo = `/topic/replies/${username}`;

    subscribeToTopic(replyTo, (responseObj) => {
      const { body, status } = responseObj;

      if (status === 200 && body.roleName && body.agree != null) {
        console.log("🟢 Received negotiation update:", body);
        dispatch(addNegotiation(body)); // ✅ Store the voting results in Redux
      }
    });
  };

  const continueNegotiate = (callback) => {
    const currentState = store.getState();
    const { username, roomId } = currentState.userState;
    if (!client || !isConnected) {
      console.error("🚨 WebSocket not connected");
      return;
    }
    const replyTo = `/topic/replies/${username}`;
    // Subscribe to one-time replies (optional, use callback to get status)
    subscribeToTopic(replyTo, (res) => {
      if (res.status === 200) {
        console.log("✅ continueNegotiate reply ok");
        callback?.();
      } else {
        console.warn("❌ continueNegotiate failed", res.message);
      }
    });
    client.send(
      `/app/continueNegotiate/${roomId}`,
      { "reply-to": replyTo },
      {},
    );
  };

  const subscribeToTeamVote = (callback) => {
    const currentState = store.getState();
    const { username, roomId } = currentState.userState;
    const myRole = currentState.rolesState.roles.find((role) =>
        role.members.some((member) => member && member.username === username),
    );
    const roleName = myRole?.roleName;

    console.log(
        `🔍 TEAM VOTE - Starting for ${username}/${roleName} in room ${roomId}`,
    );

    if (!client || !isConnected || !username || !roleName) return () => {};

    console.log(`🔄 Subscribing to team vote updates for ${roleName}`);

    const unsubscribeReply = subscribeToTopic(`/topic/replies/${username}`, res => {
      if (res.status === 200 && res.body?.roleName === roleName) {
        const { supportCurrent } = res.body;
        dispatch(setTeamLeaderVote({ roleName, supportCurrent }));
        callback?.(supportCurrent);
      }
    });

    return () => {
      console.log(`🗑️ Unsubscribing from team vote updates for ${roleName}`);
      unsubscribeReply();
    };
  };



  return {
    joinRoom,
    logout,
    removePlayer,
    changeGameState,
    chooseRole,
    addObjective,
    removeObjective,
    confirmObjectives,
    sendMessage,
    fetchChatHistory,
    subscribeToChatChannel,
    unsubscribeFromChatChannel,
    isConnected,
    addArgument,
    deleteArgument,
    getCurrentAction,
    updateAction,
    finishTurn,
    addFace,
    getDiceResult,
    updateValidState,
    syncSubscriptionAndData,
    sendVoteMessage,
    subscribeToVoteTopic,
    finishVote,
    sendNegotiation,
    setNegotiationTarget,
    subscribeToNegotiation,
    continueNegotiate,
    subscribeToTeamVote,
  };
};

export default useStompClient;
