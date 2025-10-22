import React, {
  createContext,
  useEffect,
  useState,
  useRef,
  useContext,
} from "react";
import { Stomp } from "@stomp/stompjs";
import SockJS from "sockjs-client";

const WebSocketContext = createContext();

export const WebSocketProvider = ({ children }) => {
  const [client, setClient] = useState(null);
  const [isConnected, setIsConnected] = useState(false);
  const reconnectTimeoutRef = useRef(null);
  const reconnectAttemptsRef = useRef(0);

  const scheduleReconnect = () => {
    if (reconnectAttemptsRef.current >= 3) {
      console.log("🚫 Maximum reconnection attempts reached.");
      return;
    }
    if (!reconnectTimeoutRef.current) {
      console.log("⏳ Scheduling reconnect in 3 seconds...");
      reconnectTimeoutRef.current = setTimeout(() => {
        reconnectAttemptsRef.current += 1;
        console.log(`Reconnect ${reconnectAttemptsRef.current} timess..`);
        connectWebSocket();
        reconnectTimeoutRef.current = null;
      }, 3000);
    }
  };

  const connectWebSocket = () => {
    console.log("🔄 Connecting to WebSocket...");

    const stompClient = Stomp.over(
      () => new SockJS("http://localhost:8080/ws"),
    );

    stompClient.connect(
      {},
      () => {
        console.log("✅ WebSocket connected");
        setClient(stompClient);
        setIsConnected(true);
      },
      (error) => {
        console.error("❌ WebSocket connection error:", error);
        setIsConnected(false);
        scheduleReconnect();
      },
    );

    stompClient.onStompError = (error) => {
      console.error("❌ STOMP protocol error:", error);
      setIsConnected(false);
      scheduleReconnect();
    };

    stompClient.onWebSocketClose = () => {
      console.log("❌ WebSocket connection closed.");
      setIsConnected(false);
      scheduleReconnect();
    };

    // setClient(stompClient);
  };

  useEffect(() => {
    console.log("🔄 useEffect triggered, connecting WebSocket...");
    connectWebSocket();

    return () => {
      console.log("🔌 Cleaning up WebSocket...");
      if (client && client.connected) {
        client.disconnect(() => console.log("❌ WebSocket disconnected"));
      }
      if (reconnectTimeoutRef.current) {
        clearTimeout(reconnectTimeoutRef.current);
      }
    };
  }, []);

  return (
    <WebSocketContext.Provider value={{ client, isConnected }}>
      {children}
    </WebSocketContext.Provider>
  );
};

export const useWebSocketContext = () => {
  const context = useContext(WebSocketContext);
  if (!context) {
    throw new Error("useWebSocket must be used within a WebSocketProvider");
  }
  return context;
};
