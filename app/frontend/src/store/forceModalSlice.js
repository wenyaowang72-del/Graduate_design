// src/store/historyModalSlice.js
const initialState = {
  isOpen: false,
};

export default function ForceModalReducer(state = initialState, action) {
  switch (action.type) {
    case "forceModal/open":
      return { ...state, isOpen: true };
    case "forceModal/close":
      return { ...state, isOpen: false };
    default:
      return state;
  }
}

// actions
export const openForceModal = () => ({ type: "forceModal/open" });
export const closeForceModal = () => ({ type: "forceModal/close" });
