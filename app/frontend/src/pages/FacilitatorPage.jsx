import React, { useState } from "react";
import CreateRoom from "../components/CreateRoom";
import RoomIdDisplay from "../components/RoomIdDisplay";
import GamePage from "./GamePage";
import { useSelector } from "react-redux";
import useStompClient from "../hooks/useStompClient";
import ChooseRolePage from "./ChooseRolePage";
import { Button, Typography, Avatar, Icon, IconButton } from "@mui/material";
import { stringAvatar } from "../utils/avatar";
import TutorFinishVotePage from "./TutorFinishVotePage";
import PersonRemoveOutlinedIcon from "@mui/icons-material/PersonRemoveOutlined";
import { twMerge } from "tailwind-merge";
const FacilitatorPage = () => {
  const { removePlayer } = useStompClient();
  const { roomId } = useSelector((state) => state.userState);
  const players = useSelector((state) => state.playersState.players);
  const joinedPlayers = players.filter((p) => p.status === "joined");
  const selectedPlayers = players.filter((p) => p.status === "roleSelected");
  const objConfirmedPlayers = players.filter(
    (p) => p.status === "objectiveConfirmed",
  );

  const [selectedTab, setSelectedTab] = useState("room");

  const handleRemovedPlayer = (playerName) => {
    console.log("Removing player:", playerName);
    const confirmed = window.confirm(
      `Are you sure you want to remove "${playerName}" from the game?`,
    );
    if (!confirmed) {
      console.log("Player removal canceled.");
      return;
    }
    removePlayer(playerName);
  };

  const tabs = [
    { key: "room", label: "Room ID" },
    {
      key: "chooseRole",
      label: "Choose Role",
    },
    {
      key: "game",
      label: "Main Game",
    },
    {
      key: "vote",
      label: "Vote",
    },
  ];

  return (
    <div className="flex h-full flex-row gap-4">
      {/* a list of button like controller */}
      <div className="flex h-full w-auto flex-col items-center justify-center gap-8 rounded-4xl border-2 border-border p-2">
        {tabs.map((tab) => (
          <button
            key={tab.key}
            className={twMerge(
              "w-full rounded-2xl px-1.5 py-1",
              selectedTab === tab.key
                ? "bg-primary text-primary-content"
                : "text-primary",
            )}
            onClick={() => setSelectedTab(tab.key)}
          >
            <Typography
              variant="body1"
              className="font-bold whitespace-pre-line"
            >
              {tab.label.split(" ").join("\n")}
            </Typography>
          </button>
        ))}
      </div>

      {/* facilitator info */}
      <div
        className={twMerge(
          "h-full rounded-4xl border-2 border-border px-4 py-4",
          selectedTab === "game" || selectedTab === "vote" || !roomId
            ? "hidden"
            : "",
        )}
      >
        {selectedTab === "room" && !roomId && <></>}
        {(selectedTab === "room" || selectedTab === "chooseRole") && roomId && (
          <div className="flex h-full w-full flex-col gap-2">
            <div className="flex flex-none flex-row items-center">
              <Typography
                variant="h5"
                className="font-bold"
                color="text.tertiary"
              >
                Player(s)
              </Typography>
              <Typography
                variant="h4"
                className="px-4 font-bold"
                color="primary"
              >
                {players.length}
              </Typography>
            </div>

            <div className="flex w-full flex-1 flex-col gap-2 divide-y-2 divide-border overflow-auto">
              <div>
                <Typography variant="h6" color="text.tertiary">
                  Joined ({joinedPlayers.length}/{players.length})
                </Typography>
                <div className="flex flex-col gap-2 pb-4">
                  {joinedPlayers.map((player) => (
                    <div
                      key={player.username}
                      className="flex items-center gap-4 py-2"
                    >
                      <Avatar {...stringAvatar(player.username)} />
                      <Typography
                        variant="body1"
                        className="flex-1 font-bold"
                        color="text.secondary"
                      >
                        {player.username}
                      </Typography>
                      <IconButton
                        onClick={() => handleRemovedPlayer(player.username)}
                      >
                        <PersonRemoveOutlinedIcon color="error" />
                      </IconButton>
                    </div>
                  ))}
                </div>
              </div>

              <div>
                <Typography variant="h6" color="text.tertiary">
                  Role Selected ({selectedPlayers.length}/{players.length})
                </Typography>
                <div className="flex flex-col gap-4 py-2">
                  {selectedPlayers.map((player) => (
                    <div
                      key={player.username}
                      className="flex items-center gap-2"
                    >
                      <Avatar {...stringAvatar(player.username)} />

                      <Typography
                        variant="body1"
                        className="flex-1 font-bold"
                        color="text.secondary"
                      >
                        {player.username}
                      </Typography>
                      <IconButton
                        onClick={() => handleRemovedPlayer(player.username)}
                      >
                        <PersonRemoveOutlinedIcon color="error" />
                      </IconButton>
                    </div>
                  ))}
                </div>
              </div>

              <div>
                <Typography variant="h6" color="text.tertiary">
                  Obejectives Confirmed ({objConfirmedPlayers.length}/
                  {players.length})
                </Typography>
                <div className="flex flex-col gap-4 py-2">
                  {objConfirmedPlayers.map((player) => (
                    <div
                      key={player.username}
                      className="flex items-center gap-2"
                    >
                      <Avatar {...stringAvatar(player.username)} />

                      <Typography
                        variant="body1"
                        className="flex-1 font-bold"
                        color="text.secondary"
                      >
                        {player.username}
                      </Typography>
                      <IconButton
                        onClick={() => handleRemovedPlayer(player.username)}
                      >
                        <PersonRemoveOutlinedIcon color="error" />
                      </IconButton>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>
        )}
      </div>

      {/* main content */}
      <div className="flex h-full w-full flex-col justify-center gap-8 overflow-hidden rounded-4xl border-2 border-border p-4">
        {selectedTab === "room" && !roomId && <CreateRoom />}
        {selectedTab === "room" && roomId && <RoomIdDisplay roomId={roomId} />}
        {selectedTab === "chooseRole" && roomId && <ChooseRolePage />}
        {selectedTab === "game" && roomId && <GamePage />}
        {selectedTab === "vote" && roomId && <TutorFinishVotePage />}
      </div>
    </div>
  );
};

export default FacilitatorPage;
