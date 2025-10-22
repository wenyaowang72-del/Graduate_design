import React, { useState, useEffect, useRef, useCallback } from "react";
import { Avatar, Button, IconButton, Typography, Card } from "@mui/material";
import useStompClient from "../hooks/useStompClient";

import CountdownTimer from "./CountdownTimer";

import LogoutRoundedIcon from "@mui/icons-material/LogoutRounded";
import { useSelector, useDispatch } from "react-redux";
import { twMerge } from "tailwind-merge";
import { findRoleByUsername, getNickname } from "../utils/role";
import { getRoleNameByRoundIndex } from "../utils/orderOfPlay.js";
import { openHistoryModal } from "../store/historyModalSlice";
import HistoryIcon from "@mui/icons-material/History";
import GameInfo from "./GameInfo.jsx";
import RolesInfo from "./RolesInfo.jsx";

const GameHeader = () => {
  const [start, setStart] = useState(true);

  const dispatch = useDispatch();

  const { currentRound, currentTurn, actions, totalRounds } = useSelector(
    (state) => state.roundState,
  );

  const currentAction =
    actions && Array.isArray(actions) && actions.length > currentTurn
      ? actions[currentTurn]
      : null;

  const currentTurnRoleName = getRoleNameByRoundIndex(currentTurn);

  const { username } = useSelector((state) => state.userState);

  const { startTime, duration } = useSelector((state) => state.countdownTimer);

  const roles = useSelector((state) => state.rolesState.roles);
  const myRole = roles && username ? findRoleByUsername(roles, username) : null;

  console.log("username:", username);
  console.log("myRole:", myRole?.roleName);
  console.log("totalRounds:", totalRounds);

  const headerMiddleContent = () => {
    if (currentRound === 0) {
      return (
        <h1 className="text-xl font-bold text-primary select-none md:text-4xl">
          Dutch Election Game
        </h1>
      );
    }

    if (currentRound > 0 && currentRound <= totalRounds) {
      return (
        <div className="flex items-end gap-4">
          <h1 className="text-xl font-bold text-primary select-none md:text-4.5xl">
            Round {currentRound}
          </h1>
        </div>
      );
    } else if (currentRound === totalRounds + 1) {
      return (
        <div className="flex items-end gap-4">
          <h1 className="text-xl font-bold text-primary select-none md:text-4.5xl">
            Voting
          </h1>
        </div>
      );
    } else if (currentRound == totalRounds + 2) {
      return (
        <div className="flex items-end gap-4">
          <h1 className="text-xl font-bold text-primary select-none md:text-4.5xl">
            Negotiation
          </h1>
        </div>
      );
    }

    return null;
  };

  const headerRightContent = () => {
    if (currentRound === 0) {
      return <div></div>;
    }

    if (currentRound > 0) {
      return (
        <div className="flex items-end gap-2 px-6 py-2">
          <div className="text-md flex max-w-sm min-w-3xs items-center justify-center gap-2 rounded-full bg-secondary/90 px-4 py-2 font-bold text-secondary-content capitalize">
            <span className="truncate">
              {currentAction?.actionDescription
                ? "all players give pros & cons"
                : `${getNickname(currentTurnRoleName)}'s action`}
            </span>

            <CountdownTimer
              startTime={startTime}
              duration={duration}
              start={start}
              onComplete={() => console.log("Timer completed")}
              textVarient="body1"
              className="rounded-full bg-secondary-content px-2 py-1 font-extrabold text-secondary"
            />
          </div>
        </div>
      );
    }

    return null;
  };

  return (
    <div className="h-full">
      <div className="grid h-full grid-cols-12 grid-rows-1 rounded-full bg-linear-to-b from-foreground to-foreground landscape:px-2 landscape:py-2">
        <div className="col-span-3 flex h-full items-center justify-start">
          <UserDropdown myRole={myRole} username={username} />
        </div>
        <div className="col-span-6 flex h-full items-center justify-center gap-4">
          {headerMiddleContent()}
        </div>
        <div className="col-span-2 flex h-full items-center justify-end gap-4">
          {headerRightContent()}
        </div>

        <div className="col-span-1 mx-2 flex h-full items-center justify-center">
          {/* History Button */}
          <GameInfo />
          <RolesInfo />

          <IconButton
            onClick={() => dispatch(openHistoryModal())}
            className="rounded-full px-2 py-2 text-primary"
          >
            <HistoryIcon className="text-3xl" />
          </IconButton>
        </div>
      </div>
    </div>
  );
};

const UserDropdown = ({ myRole, username }) => {
  const [open, setOpen] = useState(false);
  const { logout } = useStompClient();
  const anchorRef = useRef(null);

  const handleClickOutside = useCallback((event) => {
    //if clicked outside the anchorRef, close the dropdown
    if (anchorRef.current && !anchorRef.current.contains(event.target)) {
      setOpen(false);
    }
  }, []);

  const handleLogout = () => {
    console.log("Logging out...");
    const confirmed = window.confirm("Are you sure you want to log out?");
    if (!confirmed) {
      console.log("Logout canceled.");
      return;
    }

    setOpen(false);
    logout();
  };

  useEffect(() => {
    document.addEventListener("mousedown", handleClickOutside);
    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, [handleClickOutside]);

  return (
    <div className="relative z-50 h-full" ref={anchorRef}>
      {/* User Button */}
      <Button
        onClick={() => {
          setOpen((prev) => !prev);
        }}
        className="flex h-full cursor-pointer items-center justify-center gap-4 px-6 py-2"
      >
        {/* Avatar */}
        <div className="aspect-square h-4/5">
          <Avatar
            src={myRole?.roleImageSrc}
            alt={myRole?.roleName}
            className="h-full w-full"
          />
        </div>
        {/* Username */}
        {username && (
          <Typography
            variant="h5"
            color="text.tertiary"
            className="hidden font-bold lowercase select-none first-letter:uppercase landscape:block"
          >
            {username}
          </Typography>
        )}
      </Button>
      {/* User Dropdown */}
      <div
        className={twMerge(
          "absolute top-full left-0 mt-2 flex flex-col overflow-hidden rounded-full bg-border p-2 transition-all duration-300",
          open ? "opacity-100" : "pointer-events-none opacity-0",
        )}
      >
        <Button
          className="flex items-center justify-start gap-2 p-2 px-8"
          onClick={handleLogout}
          color="error"
        >
          <LogoutRoundedIcon />
          Logout
        </Button>
      </div>
    </div>
  );
};

export default GameHeader;
