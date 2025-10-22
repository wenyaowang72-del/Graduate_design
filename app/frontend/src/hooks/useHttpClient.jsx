import { useState, useCallback, useRef, useEffect } from "react";
import axios from "axios";

/**
 * Custom hook for making HTTP requests using axios.
 * It manages loading and error states and supports request cancellation.
 */
const useHttpClient = () => {
  // State to track if a request is in progress
  const [isLoading, setIsLoading] = useState(false);
  // State to store any error message
  const [error, setError] = useState(null);

  // useRef to store active AbortControllers for ongoing requests
  const activeHttpRequests = useRef([]);

  /**
   * sendRequest: Function to send HTTP requests.
   * @param {string} url - The endpoint URL.
   * @param {string} method - HTTP method (default is GET).
   * @param {any} data - Request body data (used for POST/PUT requests).
   * @param {object} headers - Optional headers.
   * @returns {Promise<any>} - Returns the response data.
   */
  const sendRequest = useCallback(
    async (url, method = "GET", data = null, headers = {}) => {
      setIsLoading(true);
      // Create an AbortController instance for this request
      const abortCtrl = new AbortController();
      activeHttpRequests.current.push(abortCtrl);
      try {
        const response = await axios({
          url,
          method,
          data,
          headers,
          // Use the AbortController's signal to enable cancellation
          signal: abortCtrl.signal,
        });
        // Remove the current controller from the active requests list
        activeHttpRequests.current = activeHttpRequests.current.filter(
          (ctrl) => ctrl !== abortCtrl,
        );
        setIsLoading(false);
        return response.data;
      } catch (err) {
        // Remove the current controller from the active requests list
        activeHttpRequests.current = activeHttpRequests.current.filter(
          (ctrl) => ctrl !== abortCtrl,
        );
        setError(err.message || "Something went wrong!");
        setIsLoading(false);
        throw err;
      }
    },
    [],
  );

  /**
   * createRoom: Sends a POST request to create a new game room.
   * @param {object} setupData - The configuration data for room creation.
   * @returns {Promise<string>} - A promise that resolves with the room ID.
   */
  const createRoom = useCallback(
    async (setupData) => {
      // URL defined according to the backend mapping
      const url = "http://localhost:8080/room";
      try {
        // It sends setupData as the request body with Content-Type: application/json.
        const roomId = await sendRequest(url, "POST", setupData);
        return roomId;
      } catch (err) {
        // Rethrow error to let caller handle it
        throw err;
      }
    },
    [sendRequest],
  );

  /**
   * Clears the error state.
   */
  const clearError = () => {
    setError(null);
  };

  const fetchGameData = useCallback(
    async (roomId, username) => {
      const url = `http://localhost:8080/room/${roomId}/${encodeURIComponent(username)}`;
      try {
        console.log("fetchGameData", url);
        const data = await sendRequest(url);
        console.log("fetchGameData", data);
        return data;
      } catch (err) {
        throw err;
      }
    },
    [sendRequest],
  );

  /* fetch game history */
  const fetchGameHistory = useCallback(
    async (roomId) => {
      const url = `http://localhost:8080/room/getHistory/${roomId}`;
      try {
        const data = await sendRequest(url);
        return data;
      } catch (err) {
        throw err;
      }
    },
    [sendRequest],
  );

  // Cleanup: Cancel any ongoing HTTP requests when the component unmounts
  useEffect(() => {
    return () => {
      activeHttpRequests.current.forEach((abortCtrl) => abortCtrl.abort());
    };
  }, []);

  return {
    isLoading,
    error,
    clearError,
    createRoom,
    fetchGameData,
    fetchGameHistory,
  };
};

export default useHttpClient;
