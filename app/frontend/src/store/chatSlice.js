import { createSlice } from "@reduxjs/toolkit";

/**
 * Redux slice for managing chat messages across different channels.
 */
const chatSlice = createSlice({
  name: "chat",
  initialState: {
    messages: {}, // Stores messages for each channel
  },
  reducers: {
    /**
     * Set chat history for a specific channel.
     * Used when fetching past messages.
     */
    setChatHistory: (state, action) => {
      const { channelId, history } = action.payload;
      state.messages[channelId] = history
        .map((item) => {
          if (typeof item === "string") {
            try {
              return JSON.parse(item);
            } catch (error) {
              console.error("Error parsing chat history item:", error);
              return { content: item };
            }
          }
          return item;
        })
        .sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp));
    },

    /**
     * Add a new message to a specific channel.
     * This is called when receiving new messages from WebSocket.
     */
    addMessage: (state, action) => {
      const { channelId, message } = action.payload;
      let parsedMessage;
      if (typeof message === "string") {
        try {
          parsedMessage = JSON.parse(message);
        } catch (error) {
          console.error("Error parsing message string:", error);
          parsedMessage = { content: message };
        }
      } else {
        parsedMessage = message;
      }
      if (!state.messages[channelId]) {
        state.messages[channelId] = [];
      }
      state.messages[channelId].push(parsedMessage);
    },
    loadChatDTO: (state, action) => {
      const payload = action.payload || {};

      Object.entries(payload).forEach(([channelId, history]) => {
        state.messages[channelId] = (history || [])
          .map((item) => {
            if (typeof item === "string") {
              try {
                return JSON.parse(item);
              } catch (error) {
                console.error("Error parsing chat history item:", error);
                return { content: item };
              }
            }
            return item;
          })
          .sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp));
      });
    },
  },
});

export const { setChatHistory, addMessage, loadChatDTO } = chatSlice.actions;
export default chatSlice.reducer;
