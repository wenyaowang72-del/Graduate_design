// src/store/voteProgressSlice.js
import { createSlice } from "@reduxjs/toolkit";

/**
 * Voting progress status management
 * Write only once, not overwrite: 
 * It will be fixed after the first vote from this team is received
 */
export const voteProgressSlice = createSlice({
  name: "voteProgress",
  initialState: {
    // { teamId : "ESTABLISHMENT" | "RADICAL" | null }
    status: {},
  },
  reducers: {
    /** Write the entire table（initialize / finishVote） */
    setAllStatus: (state, action) => {
      console.log("📊 setAllStatus:", action.payload);
      state.status = action.payload || {};
    },
    
    /** Single-team incremental writing */
    updateVoteStatus: (state, action) => {
      const { teamId, choice } = action.payload || {};
      
      if (!teamId || !choice) {
        console.warn("⚠️ Invalid updateVoteStatus payload:", action.payload);
        return;
      }
      
      console.log(`🔄 updateVoteStatus: ${teamId} -> ${choice}`);
      
      // Write only when received for the first time
      if (state.status[teamId] === null || state.status[teamId] === undefined) {
        console.log(`✅ Adding new vote for ${teamId}: ${choice}`);
        state.status[teamId] = choice;
      } else {
        console.log(`⚠️ Vote for ${teamId} already exists as ${state.status[teamId]}, not updating`);
      }
    },
    
    /** Reset State（Clean up when the page is uninstalled） */
    resetVoteStatus: (state) => {
      console.log("🧹 Resetting vote status");
      state.status = {};
    },
  },
});

export const { 
  setAllStatus, 
  updateVoteStatus, 
  resetVoteStatus 
} = voteProgressSlice.actions;

export default voteProgressSlice.reducer;
