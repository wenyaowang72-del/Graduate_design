import { useCallback } from "react";
import { useDispatch } from "react-redux";
import {
  loadRolesDTO,
  loadRoundDTO,
  loadChatDTO,
  loadVoteDTO,
} from "../store/dataSyncActions";
import useHttpClient from "./useHttpClient";

const useDataSync = () => {
  const dispatch = useDispatch();
  const { fetchGameData } = useHttpClient();

  const syncData = useCallback(
    async (roomId, username) => {
      if (!roomId || !username) {
        console.warn("missing roomId or username");
        return;
      }

      try {
        console.log("[GameSync] syncing game state for", roomId, username);
        const data = await fetchGameData(roomId, username);
        console.log("=========DataSync=========", data);

        //dispatch actions to update the store

        dispatch(loadRolesDTO(data.roles));
        dispatch(loadRoundDTO(data.roundState));

        // console.log("[GameSync] success", data);
      } catch (err) {
        console.error("[GameSync] fail", err);
      }
    },
    [dispatch, fetchGameData],
  );

  return { syncData };
};

export default useDataSync;
