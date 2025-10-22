import React from "react";
import { Typography } from "@mui/material";
import { Link } from "react-router-dom";

const BackgroundInfoPage = () => {
  return (
    <div className="w-full h-full flex flex-col gap-8 items-center justify-center bg-neutral-800/95 text-white">
      <Typography variant="h1">Background Info Page</Typography>
      <Link
        to="/enter-room"
        className="bg-red-500 px-12 py-6 rounded-lg font-bold text-3xl"
      >
        Next
      </Link>
    </div>
  );
};

export default BackgroundInfoPage;
