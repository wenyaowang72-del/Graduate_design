import React, { useRef, useState, useEffect, useLayoutEffect } from "react";

import { Avatar, Card } from "@mui/material";
import { nanoid } from "nanoid";
import AddIcon from "@mui/icons-material/Add";
import { Button, Typography } from "@mui/material";
import AssistantPhotoRoundedIcon from "@mui/icons-material/AssistantPhotoRounded";
import { stringAvatar } from "../utils/avatar";
import { twMerge } from "tailwind-merge";

/**
 * AvatarList component
 *
 * This component displays a list of three student members with "Add" buttons,
 * and allows the user to add new students by clicking the add button.
 * It also displays the role's roleName at the top.
 *
 * @param {string} roleName - The roleName of the role
 * @param {array} members - Array representing the current students in members
 * @param {function} handleChooseRole - Function to handle member change
 *
 * @returns {JSX.Element} The rendered list of student slots and add buttons
 */
const AvatarList = ({ authRole, roleName, members, handleChooseRole }) => {
  const handleSelectSlot = (index) => {
    handleChooseRole(roleName, index);
  };
  const squareContainerRef = useRef(null);
  const [isLandscape, setIsLandscape] = useState(true);

  useLayoutEffect(() => {
    const updateDimensions = () => {
      if (squareContainerRef.current) {
        const { width, height } =
          squareContainerRef.current.getBoundingClientRect();
        setIsLandscape(width > height);
      }
    };

    updateDimensions();

    window.addEventListener("resize", updateDimensions);

    return () => {
      window.removeEventListener("resize", updateDimensions);
    };
  }, []);

  return (
    <div className="grid h-full grid-cols-12 grid-rows-1 gap-8 landscape:grid-cols-1 landscape:grid-rows-12 landscape:gap-4">
      {/* Role roleName section */}
      <div className="flex items-center justify-center portrait:col-span-3 landscape:row-span-2">
        <Typography
          variant="body1"
          color="text.tertiary"
          className="text-center font-bold"
        >
          {roleName}
        </Typography>
      </div>

      {/* Student members section with "+" button */}
      <Card className="flex h-full rounded-full p-2 portrait:col-span-9 landscape:row-span-10 landscape:flex-col landscape:gap-4 landscape:px-4 landscape:py-8">
        {members.map((member, index) => (
          <div
            className="flex w-full flex-1 items-center justify-center overflow-auto"
            key={nanoid()}
            ref={squareContainerRef}
          >
            <div
              className={twMerge(
                "relative aspect-square max-h-full max-w-full items-center justify-center rounded-full bg-white/3 p-0 transition-all duration-300",
                isLandscape ? "h-full" : "w-full",
              )}
            >
              {member ? (
                <Avatar
                  {...stringAvatar(member.username)}
                  className="h-full w-full font-semibold"
                />
              ) : authRole === "facilitator" ? (
                <div />
              ) : (
                <button
                  className="flex h-full w-full cursor-pointer items-center justify-center rounded-full bg-white/3 p-0 transition-all duration-300"
                  onClick={() => handleSelectSlot(index)}
                >
                  <AddIcon className="text-copy-lighter" />
                </button>
              )}

              {index === 0 && (
                <div className="absolute top-0 right-0 text-secondary landscape:top-1/24 landscape:right-1/24">
                  <AssistantPhotoRoundedIcon className="text-sm landscape:text-2xl" />
                </div>
              )}
            </div>
          </div>
        ))}
      </Card>
    </div>
  );
};

export default AvatarList;
