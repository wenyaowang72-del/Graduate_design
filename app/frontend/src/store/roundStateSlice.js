import { createSlice } from "@reduxjs/toolkit";

// Initial state to hold list of actions, each containing arguments
const initialState = {
  currentRound: 0, // Current round
  currentTurn: 0, // The current action number = the current role number
  totalRounds: 0,
  actions: [
    // {
    //   round: 0,
    //   actionDescription: "actionDescription",
    //   arguments: [],
    // },
  ],
  allowDiceRoll: false,
};

const roundStateSlice = createSlice({
  name: "roundState",
  initialState,
  reducers: {
    // start game

    // Update the current action number
    finishTurn(state, action) {
      const { nextTurn, round } = action.payload;
      console.log("Finishing turn:", nextTurn, round);

      if (round > state.currentRound) {
        console.log("New round detected. Clearing actions.");
        state.actions = [];
      }

      state.currentTurn = nextTurn;
      state.currentRound = round;
      state.allowDiceRoll = false;
    },

    startGame(state, action) {
      console.log("Starting game:", action.payload);
      state.currentRound = 1;
    },

    setTotalRounds(state, action) {
      const totalRounds = action.payload;

      console.log("Getting total rounds:", totalRounds);

      if (typeof totalRounds === "string") {
        console.log("Total rounds is a string:", totalRounds);
        const parsedTotalRounds = parseInt(totalRounds, 10);
        if (!isNaN(parsedTotalRounds) && parsedTotalRounds > 0) {
          state.totalRounds = parsedTotalRounds;
          console.log("Parsed total rounds:", parsedTotalRounds);
        } else {
          console.warn(
            `Invalid total rounds value: ${totalRounds}. Must be a positive number.`,
          );
        }
      }

      if (typeof totalRounds === "number" && totalRounds > 0) {
        console.log("totalRounds is a number:", totalRounds);
        state.totalRounds = totalRounds;
        console.log("Setting total rounds:", totalRounds);
      }

      console.log("Total rounds set to:", state.totalRounds);
    },

    // Update the current action number

    // Add new ActionDto
    updateAction(state, action) {
      console.log("Adding action in store:", action.payload);
      const newAction = action.payload;
      console.log("New action:", newAction);

      //According to currentTurn stores actions[currentTurn]
      // if (state.actions[state.currentTurn]) {
      //   console.warn(`Action for turn ${state.currentTurn} already exists.`);
      //   return;
      // }

      console.log(
        `Updating action for turn ${state.currentTurn}: ${newAction.actionDescription}`,
      );
      state.actions[state.currentTurn] = newAction;
    },

    // Add argument
    addArgument(state, action) {
      console.log("Adding argument in store:", action.payload);
      const ArgumentDto = action.payload;
      const currentAction = state.actions[state.currentTurn];

      if (currentAction) {
        if (!currentAction.arguments) {
          currentAction.arguments = [];
        }

        // Check whether the same argument already exists (deduplication can be performed based on the description).
        const isDuplicate = currentAction.arguments.some(
          (arg) => arg.description === ArgumentDto.description,
          (arg) => arg.description === ArgumentDto.description,
        );
        console.log("Checking for duplicates:", isDuplicate);
        if (isDuplicate) {
          console.warn(
            `Argument with description "${ArgumentDto.description}" already exists for turn ${state.currentTurn}`,
            `Argument with description "${ArgumentDto.description}" already exists for turn ${state.currentTurn}`,
          );
          return;
        }

        currentAction.arguments.push(ArgumentDto);
        console.log(
          `Added argument to action for turn ${state.currentTurn}: ${ArgumentDto.description}`,
          `Added argument to action for turn ${state.currentTurn}: ${ArgumentDto.description}`,
        );
      } else {
        console.warn(`No action found for turn ${state.currentTurn}`);
      }
    },

    // Add in reducers
    updateArgumentValid(state, action) {
      const updatedArg = action.payload;
      const currentAction = state.actions[state.currentTurn];
      if (!currentAction || !currentAction.arguments) return;
      const index = currentAction.arguments.findIndex(
        (arg) => arg.description === updatedArg.description,
      );
      if (index !== -1) {
        currentAction.arguments[index] = {
          ...currentAction.arguments[index],
          ...updatedArg,
        };
      }
    },

    // delete argument for current action
    deleteArgument(state, action) {
      console.log("Deleting argument in store:", action.payload);
      const description = action.payload;
      console.log("Deleting argument with description:", description);

      const currentAction = state.actions[state.currentTurn];

      if (!currentAction) {
        console.warn(`No action found for turn ${state.currentTurn}`);
        return;
      }

      if (!currentAction.arguments || !Array.isArray(currentAction.arguments)) {
        console.warn(
          `No arguments found in action for turn ${state.currentTurn}`,
          `No arguments found in action for turn ${state.currentTurn}`,
        );
        return;
      }

      const argumentIndex = currentAction.arguments.findIndex(
        (arg) => arg.description === description,
      );

      if (argumentIndex !== -1) {
        console.log(`Removing argument at index ${argumentIndex}`);
        currentAction.arguments.splice(argumentIndex, 1);
      } else {
        console.warn(`Argument not found for removal: ${description}`);
      }
    },
    loadRoundDTO(state, action) {
      console.log("Loading round DTO:", action.payload);
      const { currentRound, currentTurn, actionDtos } = action.payload || {};

      if (typeof currentRound === "number" && currentRound >= 0) {
        state.currentRound = currentRound;
      }

      if (typeof currentTurn === "number" && currentTurn >= 0) {
        state.currentTurn = currentTurn;
      }

      if (Array.isArray(actionDtos)) {
        state.actions = actionDtos;
      } else {
        state.actions = [];
      }
    },
    allowDiceRoll(state, action) {
      console.log("Setting allowDiceRoll:", action.payload);
      state.allowDiceRoll = true;
    },
  },
});

export const {
  finishTurn,
  startGame,
  setTotalRounds,
  updateAction,
  addArgument,
  deleteArgument,
  loadRoundDTO,
  updateArgumentValid,
  allowDiceRoll,
} = roundStateSlice.actions;
export default roundStateSlice.reducer;
