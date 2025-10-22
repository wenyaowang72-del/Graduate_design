import React from "react";
import { Typography, Button } from "@mui/material";
import { Link } from "react-router-dom";
import { useDispatch } from "react-redux";
import { setAuthRole, setUser } from "../store/userSlice";
import { twMerge } from "tailwind-merge";
const AuthPage = () => {
  return (
    <section className="w-full h-full flex flex-col p-8 md:p-16 gap-8 ">
      <div className="flex items-center justify-center">
        <Typography
          variant="h3"
          color="text.tertiary"
          className="font-bold select-none "
        >
          You're a ...
        </Typography>
      </div>
      <div className="flex-1 flex flex-col gap-8 landscape:flex-row justify-evenly items-center p-8">
        <AuthLink authRole="player" />
        <AuthLink authRole="facilitator" />
      </div>
    </section>
  );
};

const AuthLink = ({ authRole }) => {
  const dispatch = useDispatch();

  let path;

  switch (authRole) {
    case "player":
      path = "/enter-room";

      break;

    case "facilitator":
      path = "/facilitator";
      break;

    default:
      break;
  }

  const handleClick = () => {
    if (authRole === "facilitator") {
      dispatch(setUser("Facilitator"));
      console.log("set user to facilitator");
    }

    dispatch(setAuthRole(authRole));
  };

  return (
    <Link
      to={path}
      className="h-2/5 landscape:h-4/5 grid place-items-center bg-foreground hover:bg-primary rounded-4xl text-copy-light    hover:text-primary-content   overflow-hidden aspect-square  transition-all duration-300"
      onClick={handleClick}
    >
      <Typography variant="h3" className="capitalize font-bold">
        {authRole}
      </Typography>
    </Link>
  );
};

export default AuthPage;
