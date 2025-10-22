import { createSlice } from "@reduxjs/toolkit";

const initialState = {
  startTime: null,
  duration: null,
};

const countdownTimerSlice = createSlice({
  name: "countdownTimer",
  initialState,
  reducers: {
    setTimer(state, action) {
      const { startTime, duration } = action.payload;
      state.startTime = startTime;
      state.duration = duration;
    },
    resetTimer(state) {
      state.startTime = null;
      state.duration = null;
    },
  },
});

export const { setTimer, resetTimer } = countdownTimerSlice.actions;
export default countdownTimerSlice.reducer;
