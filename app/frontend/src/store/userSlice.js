import { createSlice } from "@reduxjs/toolkit";
import validator from "validator";
const initialState = {
  username: null,
  roomId: null,
  authRole: null,
  error: null,
};

const allowedRoles = ["player", "facilitator"];

const userSlice = createSlice({
  name: "userState",
  initialState,
  reducers: {
    setAuthRole(state, action) {
      if (typeof action.payload !== "string") {
        console.error("setAuthRole: authRole must be a string");
        state.error = "authRole must be a string";
        return;
      }
      const role = action.payload.toLowerCase();
      if (!allowedRoles.includes(role)) {
        console.error(
          "setAuthRole: authRole must be either 'player' or 'facilitator'",
        );
        state.error = "authRole must be either 'player' or 'facilitator'";
        return;
      }
      state.authRole = role;
      state.error = null;
    },
    setUser(state, action) {
      const username = action.payload;

    

      const trimmedName = username.trim();

      if (!trimmedName || typeof trimmedName !== "string") {
        console.error(
          "Invalid playerName: It is either undefined, null, or not a string.",
          "Invalid playerName: It is either undefined, null, or not a string.",
        );
        state.error =
          "Invalid playerName: It is either undefined, null, or not a string.";
        return;
      }

      if (!validator.isLength(trimmedName, { min: 2, max: 15 })) {
        console.error(
          "Invalid playerName: Must be between 3 and 20 characters.",
          "Invalid playerName: Must be between 3 and 20 characters.",
        );

        state.error =
          "Invalid playerName: Must be between 3 and 20 characters.";
        return;
      }

      if (!validator.isAlphanumeric(trimmedName, "en-US")) {
        console.error(
          "Invalid playerName: Must contain only letters and numbers.",
          "Invalid playerName: Must contain only letters and numbers.",
        );

        state.error =
          "Invalid playerName: Must contain only letters and numbers.";
        return;
      }

      if (validator.isNumeric(trimmedName.charAt(0))) {
        console.error("Invalid playerName: Must start with a letter.");
        state.error = "Invalid playerName: Must start with a letter.";
        return;
      }

      state.username = trimmedName;
      state.error = null;
    },
    setRoomId(state, action) {
      if (typeof action.payload !== "string") {
        console.error("setRoomId: roomId must be a string");
        state.error = "roomId must be a string";
        return;
      }

      state.roomId = action.payload;
      state.error = null;
      console.log("Room ID set to", action.payload);
    },

    resetUserSlice(state) {
      state.username = "";
      state.authRole = "";
      state.roomId = "";
      state.error = null;
    },
  },
});

export const { setRoomId, setUser, setAuthRole, resetUserSlice, loadUserDTO } =
  userSlice.actions;
export default userSlice.reducer;
