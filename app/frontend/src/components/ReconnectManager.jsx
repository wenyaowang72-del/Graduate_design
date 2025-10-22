import { useEffect, useRef } from "react";
import { useWebSocketContext } from "../context/WebSocketContext";
import useStompClient from "../hooks/useStompClient";

const ReconnectManager = () => {
  const { isConnected } = useWebSocketContext();
  const { syncSubscriptionAndData } = useStompClient();

  const unsubRef = useRef(null);

  useEffect(() => {
    if (isConnected) {
      console.log("✅ WebSocket connected, initializing subscriptions...");
      unsubRef.current = syncSubscriptionAndData();
    }

    return () => {
      unsubRef.current?.();
    };
  }, [isConnected, syncSubscriptionAndData]);

  return null;
};

export default ReconnectManager;
