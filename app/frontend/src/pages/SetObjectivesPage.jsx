import { useState } from "react";

import { useSelector } from "react-redux";
import useStompClient from "../hooks/useStompClient";

import { stepButtonClasses, Typography } from "@mui/material";
import Box from "@mui/material/Box";
import Button from "@mui/material/Button";
import TextField from "@mui/material/TextField";
import IconButton from "@mui/material/IconButton";
import AddCircleIcon from "@mui/icons-material/AddCircle";
import ChatBoxDemo from "../components/ChatBox";

// import "../styles/SetObjectivesPage.css";
// import stompService from "../api/stompService";

const SetObjectivesPage = () => {
  const { roomId, username } = useSelector((state) => state.userState);
  const myRole = useSelector((state) =>
    state.rolesState.roles.find((role) =>
      role.members.some((member) => member && member.username === username),
    ),
  );

  const isObjectivesConfirmed = useSelector(
    (state) =>
      state.playersState.players?.find((player) => player.username === username)
        ?.status === "objectiveConfirmed",
  );
  console.log("isObjectivesConfirmed", isObjectivesConfirmed);

  const { addObjective, removeObjective, confirmObjectives } = useStompClient();

  const defaultObjectives = [
    "Shift to the right",
    "Expand your force",
    "At least 2 terrorist actions happen",
    "Win 2 more smiles",
    "At least complete 1 big success action",
  ];

  const allObjectives = Array.from(
    new Set([
      ...(myRole?.objectives ?? []).filter(Boolean),
      ...defaultObjectives,
    ]),
  );

  // const [selectedObjectives, setSelectedObjectives] = useState([]);
  const [customObjective, setCustomObjective] = useState("");

  const handleObjectiveClick = (clickedObjective) => {
    if (myRole.objectives.includes(clickedObjective)) {
      removeObjective(myRole.roleName, clickedObjective, roomId);
    } else if (myRole.objectives.length < 3) {
      addObjective(myRole.roleName, clickedObjective, roomId);
    } else {
      alert("Please choose at most 3 Objectives");
    }
  };

  const handleAddCustomObjective = () => {
    if (customObjective.trim()) {
      addObjective(myRole.roleName, customObjective, roomId);
      setCustomObjective("");
    }
  };

  const handleConfirmClick = () => {
    if (myRole.objectives.length < 3) {
      alert("Please select at least 3 objectives.");
      return;
    }
    confirmObjectives();
  };

  return (
    <div className="flex h-full flex-row items-center justify-around gap-12 p-8">
      <Box className="flex h-full flex-auto flex-col items-center justify-center rounded-3xl bg-foreground p-4 shadow-lg">
        <Typography
          variant="h4"
          color="text.tertiary"
          className="flex-none text-center font-bold"
        >
          {!isObjectivesConfirmed ? (
            "Choose 3 of the following objectives"
          ) : (
            <>
              Objectives Confirmed
              <br />
              please wait for the game to start...
            </>
          )}
        </Typography>

        <div className="scrollbar-none flex w-full flex-auto flex-col gap-4 overflow-auto rounded-3xl p-4">
          {!isObjectivesConfirmed
            ? allObjectives?.map?.((objective, index) => (
                <Button
                  className="rounded-full"
                  key={index}
                  onClick={() => handleObjectiveClick(objective)}
                  variant={
                    myRole?.objectives?.includes(objective)
                      ? "contained"
                      : "outlined"
                  }
                  size="large"
                  sx={{
                    borderWidth: 2,
                    textTransform: "none",
                    whiteSpace: "pre-line",
                    wordBreak: "break-word",
                  }}
                >
                  {objective}
                </Button>
              ))
            : myRole?.objectives?.map?.((objective, index) => (
                <Button
                  className="rounded-full"
                  key={index}
                  variant="contained"
                  size="large"
                  sx={{
                    borderWidth: 2,
                    textTransform: "none",
                    whiteSpace: "pre-line",
                    wordBreak: "break-word",
                  }}
                >
                  {objective}
                </Button>
              ))}
        </div>

        {!isObjectivesConfirmed && (
          <Box className="flex w-full items-center border-none bg-transparent p-4">
            <TextField
              variant="outlined"
              placeholder="Enter custom objective"
              value={customObjective}
              onChange={(e) => setCustomObjective(e.target.value)}
              className="w-full"
              sx={{
                "& .MuiInputBase-input": {
                  color: "text.tertiary",
                },
              }}
            />
            <IconButton onClick={handleAddCustomObjective} className="">
              <AddCircleIcon sx={{ color: "primary.main" }} />
            </IconButton>
          </Box>
        )}

        <Button
          variant="contained"
          color="primary"
          className="px-16 py-2"
          onClick={handleConfirmClick}
          disabled={isObjectivesConfirmed}
        >
          Confirm
        </Button>
      </Box>
      <ChatBoxDemo channels={["private"]} />
    </div>
  );
};

export default SetObjectivesPage;
