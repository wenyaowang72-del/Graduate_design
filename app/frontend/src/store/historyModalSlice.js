// src/store/historyModalSlice.js
const initialState = {
  isOpen: false,
};

export default function historyModalReducer(state = initialState, action) {
  switch (action.type) {
    case "historyModal/open":
      return { ...state, isOpen: true };
    case "historyModal/close":
      return { ...state, isOpen: false };
    default:
      return state;
  }
}

// actions
export const openHistoryModal = () => ({ type: "historyModal/open" });
export const closeHistoryModal = () => ({ type: "historyModal/close" });
