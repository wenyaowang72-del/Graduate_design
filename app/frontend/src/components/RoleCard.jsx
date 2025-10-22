import React, { useState } from "react";
import Avatar from "@mui/material/Avatar";
import { useSelector } from "react-redux";
import useStompClient from "../hooks/useStompClient";

import {
  Popper,
  IconButton,
  Fade,
  Box,
  Button,
  Typography,
} from "@mui/material";
import SentimentSatisfiedAltIcon from "@mui/icons-material/SentimentSatisfiedAlt";
import SentimentDissatisfiedIcon from "@mui/icons-material/SentimentDissatisfied";
import { twMerge } from "tailwind-merge";

const RoleCard = ({
  roleImageSrc,
  roleName,
  members,
  backgroundStory,
  smileyCount,
  sadCount,
  popperPlacement,
  currentTurnRoleName,
}) => {
  const [anchorEl, setAnchorEl] = useState(null);
  const [popoverContent, setPopoverContent] = useState("");
  const [isFlipped, setIsFlipped] = useState(false);
  const open = Boolean(anchorEl);

  const myTurn = currentTurnRoleName === roleName;

  // Get user's authRole from Redux state
  const { username } = useSelector((state) => state.userState);
  // If needed, roleName could also come from Redux, but here it’s passed in as a prop

  // Retrieve addFace method from the custom STOMP hook
  const { addFace } = useStompClient();

  // Handle click to set anchorEl and popoverContent for MUI Popper
  const handleClick = (event, content) => {
    if (anchorEl === event.currentTarget) {
      setAnchorEl(null);
    } else {
      setAnchorEl(event.currentTarget);
      setPopoverContent(content);
    }
  };

  const buttonTypographyStyle = twMerge(
    "semibold px-3 py-1",
    myTurn ? "text-copy-lighter" : "text-copy-lighter",
  );

  // Handle card flip
  const handleCardFlip = () => {
    setIsFlipped(!isFlipped);
    if (isFlipped) {
      // Close the popover when the card is flipped back
      setAnchorEl(null);
    }
    console.log("Card flipped:", roleName, "members", members);
  };

  // Example: Call addFace(true) when smile button is clicked
  const handleSmileClick = (e) => {
    e.stopPropagation();
    // If you need to restrict to facilitator only, you can enable this check
    if (username !== "facilitator") return;

    addFace(roleName, true); // Send a smile reaction (true indicates smile)
  };

  // Example: Call addFace(false) when sad button is clicked
  const handleSadClick = (e) => {
    e.stopPropagation();
    // If you need to restrict to facilitator only, you can enable this check
    if (username !== "facilitator") return;

    addFace(roleName, false); // Send a sad reaction (false indicates sad)
  };

  return (
    // Card container
    <div
      onClick={handleCardFlip}
      className="aspect-[34/21] h-full max-w-full flex-1 perspective-distant"
    >
      {/* Card */}
      <div
        className={twMerge(
          "relative z-20 h-full w-full cursor-pointer rounded-3xl bg-foreground transition-all duration-300 ease-in-out transform-3d hover:scale-105 hover:ring-1 hover:ring-primary",
          isFlipped ? "rotate-y-180" : "",
          myTurn ? "border-2 border-secondary" : "",
        )}
      >
        {/* Card Front */}
        <div className="absolute inset-0 flex h-full flex-col items-center justify-evenly p-2 backface-hidden">
          <div className="aspect-square portrait:h-1/3 landscape:h-1/2">
            <Avatar
              src={roleImageSrc}
              alt={roleName}
              className="h-full w-full"
            />
          </div>
          <Typography
            variant="body2"
            className="text-center font-semibold text-copy-lighter select-none"
          >
            {roleName}
          </Typography>
        </div>

        {/* Card Back */}
        <div className="absolute inset-0 flex h-full rotate-y-180 flex-col items-center justify-around p-2 backface-hidden">
          <Button
            variant="text"
            className={buttonTypographyStyle}
            onClick={(event) => {
              event.stopPropagation();
              handleClick(
                event,
                <>
                  {members && members.filter((m) => m != null).length > 0 ? (
                    <>
                      <Typography variant="body1" color="text.tertiary">
                        Members:&nbsp;
                      </Typography>
                      <ul className="list-disc space-y-1 pl-4 text-copy-lighter">
                        {members
                          .filter((member) => member != null)
                          .map((member, index) => (
                            <li key={index}>
                              <Typography variant="body1" color="secondary">
                                {member.username}
                              </Typography>
                            </li>
                          ))}
                      </ul>
                    </>
                  ) : (
                    <Typography variant="body1" color="secondary">
                      No members
                    </Typography>
                  )}
                </>,
              );
            }}
          >
            Members details
          </Button>
          <Button
            className={buttonTypographyStyle}
            variant="text"
            onClick={(event) => {
              event.stopPropagation();
              handleClick(
                event,
                <div className="max-h-96 overflow-y-auto">
                  <Typography
                    variant="body1"
                    color="text.tertiary"
                    dangerouslySetInnerHTML={{ __html: backgroundStory }}
                  />
                </div>
              );
            }}
          >
            Background details
          </Button>
          <div className="flex gap-4">
            <IconButton onClick={handleSmileClick}>
              <SentimentSatisfiedAltIcon style={{ color: "green" }} />
              <Typography variant="body2" className={buttonTypographyStyle}>
                {smileyCount !== undefined && smileyCount !== null
                  ? smileyCount
                  : 0}
              </Typography>
            </IconButton>
            <IconButton onClick={handleSadClick}>
              <SentimentDissatisfiedIcon style={{ color: "red" }} />
              <Typography variant="body2" className={buttonTypographyStyle}>
                {sadCount !== undefined && sadCount !== null ? sadCount : 0}
              </Typography>
            </IconButton>
          </div>
        </div>
      </div>

      <Popper
        open={open}
        anchorEl={anchorEl}
        placement={popperPlacement}
        onClick={(event) => event.stopPropagation()}
        transition
        sx={{
          maxWidth: "40%",
          maxHeight: "50%",
        }}
      >
        {({ TransitionProps }) => (
          <Fade {...TransitionProps} timeout={350}>
            <div className="z-50 mx-2 rounded-lg border-1 border-border bg-foreground p-4">
              {popoverContent}
            </div>
          </Fade>
        )}
      </Popper>
    </div>
  );
};

export default RoleCard;
