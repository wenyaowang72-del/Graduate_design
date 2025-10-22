import React, { useState, useEffect, useContext } from "react";
import { useSelector } from "react-redux";
import AvatarList from "../components/AvatarList";
// import RandomAssignButton from "../components/RandomAssignButton";
import { Link } from "react-router-dom";
import Container from "@mui/material/Container";
// import "../styles/SetObjectivesPage.css";
import { nanoid } from "nanoid";
import useStompClient from "../hooks/useStompClient";
import { twMerge } from "tailwind-merge";
import { Button, Typography } from "@mui/material";

const ChooseRolePage = () => {
  const { authRole } = useSelector((state) => state.userState);

  const { roles } = useSelector((state) => state.rolesState);
  const { players } = useSelector((state) => state.playersState);
  const { chooseRole, changeGameState } = useStompClient();

  const handleChooseRole = (roleName, slotIndex) => {
    console.log("Slot change:", roleName, slotIndex);

    chooseRole(roleName, slotIndex, (response) => {
      console.log("Received choose role response:", response);
    });
  };

  const allRolesSelected =
    players.length > 0 &&
    players.every(
      (p) => p.status === "roleSelected" || p.status === "objectiveConfirmed",
    );

  return (
    <section className="flex h-full w-full rounded-4xl border border-border p-8">
      <div className="grid h-full w-full grid-cols-1 grid-rows-12 gap-4">
        <div className="row-span-10 grid grid-cols-1 grid-rows-7 gap-8 landscape:grid-cols-7 landscape:grid-rows-1">
          {roles.map((role) => (
            <AvatarList
              key={nanoid()}
              authRole={authRole}
              roleName={role.roleName}
              members={role.members}
              handleChooseRole={handleChooseRole}
            />
          ))}
        </div>
        {authRole === "facilitator" ? (
          allRolesSelected ? (
            <div className="row-span-2 flex items-center justify-center gap-8">
              <Button
                variant="contained"
                className="px-8 py-4"
                onClick={() => changeGameState("set objectives")}
              >
                <Typography
                  variant="h5"
                  className="font-bold"
                  color="primary.contrastText"
                >
                  Go to Set Objectives
                </Typography>
              </Button>
              <Button
                variant="contained"
                className="px-8 py-4"
                onClick={() => changeGameState("game start")}
              >
                <Typography
                  variant="h5"
                  className="font-bold"
                  color="primary.contrastText"
                >
                  Start Game
                </Typography>
              </Button>
            </div>
          ) : (
            <div>
              <Typography
                variant="h5"
                className="font-bold"
                color="text.tertiary"
              >
                Waiting for all players to select their roles...
              </Typography>
            </div>
          )
        ) : (
          <Typography variant="h5" className="font-bold" color="text.tertiary">
            Waiting for facilitator to confirm...
          </Typography>
        )}
      </div>
    </section>
  );
};

export default ChooseRolePage;

// const handleRandomAssign = () => {
//   const emptySlots = [];
//   roles.forEach((role, roleIndex) => {
//     role.members.forEach((slot, slotIndex) => {
//       if (slot === null) {
//         emptySlots.push({ roleIndex, slotIndex });
//       }
//     });
//   });

//   if (emptySlots.length === 0) {
//     return;
//   }

//   const randomSlot =
//     emptySlots[Math.floor(Math.random() * emptySlots.length)];

//   handleChooseRole(randomSlot.roleIndex, randomSlot.slotIndex);
// };

{
  /* <div
        className={twMerge(
          "flex-1",
          message ? "opacity-100" : "opacity-0",
          "transition-opacity duration-500"
        )}
      >
        <pre>{message}</pre>
      </div> */
}
