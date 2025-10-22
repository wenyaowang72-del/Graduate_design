import { createSlice } from "@reduxjs/toolkit";

const voteSlice = createSlice({
  name: "voteState",
  initialState: {
    selectedParty: null, // "establishment" or "radical"
    submitted: false,
    result: null, // Record the final broadcast data of the vote result page（VoteResultVo）
    teamLeaderVotes: {}, // Record the voting situation of each team leader
  },
  reducers: {
    selectParty: (state, action) => {
      state.selectedParty = action.payload;
    },
    submitVote: (state) => {
      state.submitted = true;
    },
    setVoteResult: (state, action) => {
      state.result = action.payload;
    },
    resetVote: (state) => {
      state.selectedParty = null;
      state.submitted = false;
      state.result = null;
      state.teamLeaderVotes = {};
    },
    loadVoteDTO: (state, action) => {
      console.log("🔧 VOTE SLICE - loadVoteDTO called with:", action.payload);

      const { selectedParty, submitted, result, teamLeaderVotes } = action.payload || {};

      if (selectedParty === "establishment" || selectedParty === "radical") {
        state.selectedParty = selectedParty;
      }

      if (typeof submitted === "boolean") {
        state.submitted = submitted;
      }

      if (result != null) {
        console.log("🔧 VOTE SLICE - Setting result:", result);
        state.result = result;
      }else {
        console.log("🔧 VOTE SLICE - No result in DTO");
      }
      
      if (teamLeaderVotes) {
        state.teamLeaderVotes = teamLeaderVotes;
      }
    },
    setTeamLeaderVote: (state, action) => {
      const { roleName, supportCurrent } = action.payload;
      console.log(`🔧 VOTE SLICE DEBUG - setTeamLeaderVote called with:`, JSON.stringify(action.payload));
      console.log(`🔧 VOTE SLICE DEBUG - Previous state:`, JSON.stringify(state.teamLeaderVotes));
  
      state.teamLeaderVotes[roleName] = {
        supportCurrent,
        votedAt: Date.now()
      };

      console.log(`🔧 VOTE SLICE DEBUG - New state:`, JSON.stringify(state.teamLeaderVotes));
      console.log(`🔧 VOTE SLICE DEBUG - Updated vote for ${roleName}:`, JSON.stringify(state.teamLeaderVotes[roleName]));

    },
  },
});

export const {
  selectParty,
  submitVote,
  resetVote,
  setVoteResult,
  loadVoteDTO,
  setTeamLeaderVote,
} = voteSlice.actions;

// Obtain the voting situation of the designated role captain
export const selectTeamLeaderVote = (state, roleName) => 
  state.voteState.teamLeaderVotes[roleName];

export default voteSlice.reducer;
