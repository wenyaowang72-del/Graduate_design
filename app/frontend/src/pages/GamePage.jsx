import React, { useEffect } from "react";
import RoleCard from "../components/RoleCard.jsx";
import ActionsAccordion from "../components/ActionsAccordion.jsx";
import { useSelector } from "react-redux";
import useStompClient from "../hooks/useStompClient";
import { Button, Typography } from "@mui/material";
import ChatBoxDemo from "../components/ChatBox.jsx";
import StudentProsCard from "../components/StudentProsCard.jsx";
import ProsCard from "../components/ProsCard.jsx";
import DiceGame from "../components/DiceGame.jsx";

const GamePage = () => {
  const { roles } = useSelector((state) => state.rolesState);
  console.log("roles", roles);
  const { authRole } = useSelector((state) => state.userState);
  const { finishTurn, changeGameState } = useStompClient();
  const { rolled } = useSelector((state) => state.currentActionResult);

  const currentTurnRoleName = useSelector(
    (state) => state.rolesState.roles[state.roundState.currentTurn].roleName,
  );

  const leftRoles = roles
    .filter((role) =>
      [
        "Hofstad Network",
        "The Dutch Coalition Government",
        "Saudi Arabia",
        "New Thule",
      ].includes(role.roleName),
    )
    .map((role) => ({
      ...role,
      popperPlacement: "right-start",
    }));

  const rightRoles = roles
    .filter(
      (role) =>
        ![
          "Hofstad Network",
          "The Dutch Coalition Government",
          "Saudi Arabia",
          "New Thule",
        ].includes(role.roleName),
    )
    .map((role) => ({ ...role, popperPlacement: "left-start" }));

  const handelNextTurn = () => {
    finishTurn();
  };
  const handelAllowDiceRoll = () => {
    changeGameState("allow dice roll");
  };

  return (
    <div className="grid h-full grid-cols-[auto_1fr_auto] grid-rows-1 gap-8">
      {/* Left row column */}
      <Column>
        {leftRoles.map((role, index) => (
          <RoleCard
            key={index}
            roleImageSrc={role.roleImageSrc}
            roleName={role.roleName}
            members={role.members}
            backgroundStory={role.backgroundStory}
            smileyCount={role.smileyCount}
            sadCount={role.sadCount}
            popperPlacement={role.popperPlacement}
            currentTurnRoleName={currentTurnRoleName}
          />
        ))}
      </Column>

      {/* Center content */}
      <div className="grid h-full min-w-sm grid-cols-1 grid-rows-[auto_auto_1fr] gap-4">
        {/* Action */}
        <ActionsAccordion currentTurnRoleName={currentTurnRoleName} />

        {/* Arguments */}
        <div className="flex w-full flex-row items-start justify-center gap-4">
          <div className="flex-1">
            {authRole === "facilitator" ? (
              <ProsCard title="Pros" support={true} />
            ) : (
              <StudentProsCard title="Pros" support={true} />
            )}
          </div>
          <div className="flex-1">
            {authRole === "facilitator" ? (
              <ProsCard title="Cons" support={false} />
            ) : (
              <StudentProsCard title="Cons" support={false} />
            )}
          </div>
        </div>

        {/* Chat box */}
        <ChatBoxDemo />
      </div>

      {/* Right row column */}
      <Column>
        {rightRoles.map((role, index) => (
          <RoleCard
            key={index}
            roleImageSrc={role.roleImageSrc}
            roleName={role.roleName}
            members={role.members}
            backgroundStory={role.backgroundStory}
            smileyCount={role.smileyCount}
            sadCount={role.sadCount}
            popperPlacement={role.popperPlacement}
            currentTurnRoleName={currentTurnRoleName}
          />
        ))}

        {/* Dice nad Button */}
        {authRole === "facilitator" ? (
          <div className="flex flex-col gap-6">
            {rolled ? (
              <Button
                variant="contained"
                className="w-full px-6 py-3"
                onClick={handelNextTurn}
              >
                <Typography
                  vvariant="h5"
                  className="font-bold"
                  color="primary.contrastText"
                >
                  Next Turn
                </Typography>
              </Button>
            ) : (
              <Button
                variant="contained"
                className="w-full px-6 py-3"
                onClick={handelAllowDiceRoll}
              >
                <Typography
                  vvariant="h5"
                  className="font-bold"
                  color="primary.contrastText"
                >
                  Allow roll dice
                </Typography>
              </Button>
            )}
            <DiceGame />
          </div>
        ) : (
          <div className="flex h-full w-full items-center justify-center rounded-2xl border-1 border-border">
            <DiceGame />
          </div>
        )}
      </Column>
    </div>
  );
};

const Column = ({ children }) => {
  return (
    <div className="grid h-full min-w-52 grid-cols-1 grid-rows-4 place-items-center gap-4">
      {children}
    </div>
  );
};
export default GamePage;
