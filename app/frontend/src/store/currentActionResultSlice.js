import { createSlice } from "@reduxjs/toolkit";

const initialState = {
  pros: 0,
  cons: 0,
  totalScore: 0,
  diceList: [],
  diceSum: 0,
  rolled: false,
};
const currentActionResultSlice = createSlice({
  name: "currentActionResult",
  initialState,
  reducers: {
    setCurrentActionResult(state, action) {
      console.log("Setting current result:", action.payload);
      const { pros, cons, totalScore, diceList, diceSum } = action.payload;
      state.pros = pros;
      state.cons = cons;
      state.totalScore = totalScore;
      state.diceList = diceList;
      state.diceSum = diceSum;
    },

    setRolled(state, action) {
      console.log("Setting rolled state:", action.payload);
      state.rolled = action.payload;
    },
    resetCurrentActionResult(state) {
      console.log("Resetting current result");
      state.pros = 0;
      state.cons = 0;
      state.totalScore = 0;
      state.diceList = [];
      state.diceSum = 0;
      state.rolled = false;
    },
  },
});

export const { setCurrentActionResult, resetCurrentActionResult, setRolled } =
  currentActionResultSlice.actions;

export default currentActionResultSlice.reducer;
