// context/StompManagerContext.jsx
import React, { createContext, useContext, useRef, useCallback } from "react";
import { useWebSocketContext } from "./WebSocketContext";

const StompManagerContext = createContext(null);

export const StompManagerProvider = ({ children }) => {
  const { client, isConnected } = useWebSocketContext();
  const subscriptionsRef = useRef(new Map());

  const subscribeToTopic = useCallback(
    (topic, callback) => {
      if (!client || !isConnected) {
        console.error(
          `🚨 WebSocket not connected. Cannot subscribe to ${topic}`,
        );
        return null;
      }

      if (subscriptionsRef.current.has(topic)) {
        console.warn(
          `⚠️ Topic ${topic} already has a subscription. Skipping new subscription.`,
        );
        return () => {
          const existingSubscription = subscriptionsRef.current.get(topic);
          existingSubscription.unsubscribe();
          subscriptionsRef.current.delete(topic);
        };
      }

      console.log(`📌 Creating new subscription to ${topic}`);
      const subscription = client.subscribe(topic, (response) => {
        try {
          const responseObj = JSON.parse(response.body);
          console.log(`📩 Received message from ${topic}:`, responseObj);

          if (callback) callback(responseObj);
        } catch (error) {
          console.error("🚨 Error parsing message:", error);
        }
      });

      subscriptionsRef.current.set(topic, subscription);

      return () => {
        if (subscriptionsRef.current.has(topic)) {
          console.log(`🗑️ Unsubscribing from ${topic}`);
          subscription.unsubscribe();
          subscriptionsRef.current.delete(topic);
        }
      };
    },
    [client, isConnected],
  );

  const getDebugInfo = useCallback(() => {
    const subscriptions = Array.from(subscriptionsRef.current.keys());

    return {
      activeSubscriptions: subscriptions,
      count: subscriptions.length,
    };
  }, []);

  const unsubscribeAll = useCallback(() => {
    subscriptionsRef.current.forEach((subscription, topic) => {
      console.log(`🗑️ Unsubscribing from ${topic}`);
      subscription.unsubscribe();
    });

    subscriptionsRef.current.clear();
  }, []);

  const contextValue = {
    subscribeToTopic,
    getDebugInfo,
    unsubscribeAll,
  };

  return (
    <StompManagerContext.Provider value={contextValue}>
      {children}
    </StompManagerContext.Provider>
  );
};

export const useStompManagerContext = () => {
  const context = useContext(StompManagerContext);
  if (!context) {
    throw new Error(
      "useStompManager must be used within a StompManagerProvider",
    );
  }
  return context;
};
