import { Typography, Button, IconButton, Card } from "@mui/material";
import React, { useState } from "react";
import PropTypes from "prop-types";
import { CopyToClipboard } from "react-copy-to-clipboard";
import ContentCopyRoundedIcon from "@mui/icons-material/ContentCopyRounded";
import DoneAllRoundedIcon from "@mui/icons-material/DoneAllRounded";
import { twMerge } from "tailwind-merge";

const RoomIdDisplay = ({ roomId }) => {
  const currentOrigin = window.location.origin;
  const enterRoomPath = "/enter-room";

  const shareLink = `${currentOrigin}${enterRoomPath}?roomId=${roomId}`;

  return (
    <div
      className={
        "relative flex aspect-4/3 h-4/5 max-w-full items-center justify-center self-center overflow-hidden transition-all delay-100 duration-300"
      }
    >
      <div className="flex h-full w-full flex-col gap-8 overflow-hidden rounded-4xl p-4">
        <Card className="flex flex-1 flex-col justify-evenly gap-4 p-8 px-4 py-8">
          <Typography
            variant="h5"
            color="text.tertiary"
            className="text-center font-bold"
          >
            Room ID:
          </Typography>
          <CopyArea content={roomId} />
        </Card>
        <Card className="flex flex-1 flex-col justify-evenly gap-4 p-8 px-4 py-8">
          <Typography
            variant="h5"
            color="text.tertiary"
            className="text-center font-bold"
          >
            Share link with players:
          </Typography>
          <CopyArea content={shareLink} />
        </Card>
      </div>
    </div>
  );
};

export default RoomIdDisplay;

RoomIdDisplay.propTypes = {
  roomId: PropTypes.string.isRequired,
};

const CopyArea = ({ content }) => {
  const [copied, setCopied] = useState(false);
  const [mouseEnter, setMouseEnter] = useState(false);

  return (
    <div
      className="relative rounded-full border-1 border-white/23 px-12 py-4 transition-all duration-300 hover:border-primary"
      onMouseEnter={() => setMouseEnter(true)}
      onMouseLeave={() => {
        setCopied(false);
        setMouseEnter(false);
      }}
    >
      <Typography
        variant="body1"
        color="text.secondary"
        className="text-center font-bold"
      >
        {content}
      </Typography>

      <CopyToClipboard text={content} onCopy={() => setCopied(true)}>
        <IconButton
          className={twMerge(
            "absolute top-1/2 right-4 -translate-y-1/2 cursor-pointer rounded-full bg-primary text-primary-content transition-all duration-300",
            mouseEnter ? "opacity-100" : "pointer-events-none opacity-0",
            copied ? "bg-success text-success-content" : "",
          )}
        >
          {copied ? <DoneAllRoundedIcon /> : <ContentCopyRoundedIcon />}
        </IconButton>
      </CopyToClipboard>
    </div>
  );
};
