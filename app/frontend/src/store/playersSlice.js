// playersSlice.js
import { createSlice, current } from "@reduxjs/toolkit";

const initialState = {
  players: [],
  // {
  //   username: "player1",
  // }
};

const playersSlice = createSlice({
  name: "players",
  initialState,
  reducers: {
    playerJoined: (state, action) => {
      console.log("playersSlice:playerJoined", action.payload);
      const existing = state.players.find(
        (p) => p.username === action.payload.username,
      );
      if (!existing) {
        state.players.push({
          ...action.payload,
          status: "joined",
        });
      }
    },
    playerRemoved: (state, action) => {
      state.players = state.players.filter(
        (p) => p.username !== action.payload,
      );
    },
    roleSelected: (state, action) => {
      const { username } = action.payload;
      console.log("playersSlice:roleSelected", action.payload);
      console.log("players", current(state.players));

      const player = state.players.find((p) => p.username === username);
      if (player) {
        player.status = "roleSelected";
      }
    },
    objectiveCofirmed: (state, action) => {
      const members = action.payload; // 接收完整的members数组
      console.log("playersSlice:objectiveCofirmed payload:", members);
      console.log("players", current(state.players));

      // 过滤掉null成员并处理每个username
      members
        .filter((member) => member !== null)
        .forEach((member) => {
          console.log("Processing member:", member);
          console.log(state.players);
          const player = state.players.find(
            (p) => p.username === member?.username,
          );
          console.log("Found player:", player);

          if (player) {
            player.status = "objectiveConfirmed";
            console.log(
              `Player ${member?.username} status updated to objectiveConfirmed`,
            );
          } else if (member?.username) {
          } else {
            console.warn(
              `Player ${member?.username} not found in players list`,
              `Player list: ${state.players}`,
            );
          }
        });
    },
  },
});

export const { playerJoined, playerRemoved, roleSelected, objectiveCofirmed } =
  playersSlice.actions;
export default playersSlice.reducer;
