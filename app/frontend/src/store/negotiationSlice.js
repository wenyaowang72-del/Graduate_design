import { createSlice } from "@reduxjs/toolkit";

const initialState = {
  negotiations: [], // { roleName, target, agree }
  negotiationResult: null, // Voting final result
  votedRoles: {}, // { [roleName]: true }
};

const negotiationSlice = createSlice({
  name: "negotiation",
  initialState,
  reducers: {
    addNegotiation(state, action) {
      const newVote = action.payload;
      const index = state.negotiations.findIndex(
        (v) => v.roleName === newVote.roleName && v.target === newVote.target
      );

      if (index !== -1) {
        // Update existing vote
        state.negotiations[index] = newVote;
      } else {
        // Add new vote
        state.negotiations.push(newVote);
      }

      // ✅ Mark this roleName as voted (affects both team leader and teammates)
      state.votedRoles[newVote.roleName] = true;
    },

    resetNegotiation(state) {
      state.negotiations = [];
      state.votedRoles = {};
    },

    setNegotiationResult(state, action) {
      state.negotiationResult = action.payload;
    },
  },
});

export const {
  addNegotiation,
  resetNegotiation,
  setNegotiationResult,
} = negotiationSlice.actions;

// ✅ Optional: helper selector
export const selectVoteByRole = (state, roleName) =>
  state.negotiation.negotiations.find((n) => n.roleName === roleName);

export default negotiationSlice.reducer;
