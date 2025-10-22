import { configureStore, combineReducers } from "@reduxjs/toolkit";
import rolesReducer from "./rolesSlice.js";
import userReducer from "./userSlice";
import chatReducer from "./chatSlice";
import roundStateReducer from "./roundStateSlice.js";
import voteReducer from "./voteSlice";
import playersReducer from "./playersSlice.js";
import voteProgressReducer from "./voteProgressSlice.js";
import negotiationReducer from "./negotiationSlice";
import currentActionResultReducer from "./currentActionResultSlice.js";
import countdownTimerReducer from "./countdownTimerSlice.js";
import historyModalReducer from "./historyModalSlice";
import forceModalReducer from "./forceModalSlice";

import {
  persistStore,
  persistReducer,
  FLUSH,
  REHYDRATE,
  PAUSE,
  PERSIST,
  PURGE,
  REGISTER,
} from "redux-persist";
import storage from "redux-persist/lib/storage";
import createExpireTransform from "redux-persist-transform-expire";

const expireTransform = createExpireTransform({
  expireKey: "expiry",
  defaultExpireIn: 28800,
  autoExpire: true,
});

const persistConfig = {
  key: "root",
  storage,
  transforms: [expireTransform],
  // whitelist: ["userState,rolesState, gameState"],
};

const appReducer = combineReducers({
  rolesState: rolesReducer,
  userState: userReducer,
  roundState: roundStateReducer,
  chatState: chatReducer,
  voteState: voteReducer,
  playersState: playersReducer,
  voteProgress: voteProgressReducer,
  negotiation: negotiationReducer,
  currentActionResult: currentActionResultReducer,
  countdownTimer: countdownTimerReducer,
  historyModal: historyModalReducer,
  forceModal: forceModalReducer,
});

const rootReducer = (state, action) => {
  if (action.type === "RESET_ALL") {
    state = undefined;
  }
  return appReducer(state, action);
};

const persistedReducer = persistReducer(persistConfig, rootReducer);

export const store = configureStore({
  reducer: persistedReducer,
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      serializableCheck: {
        ignoredActions: [FLUSH, REHYDRATE, PAUSE, PERSIST, PURGE, REGISTER],
      },
    }),
});

export const persistor = persistStore(store);
