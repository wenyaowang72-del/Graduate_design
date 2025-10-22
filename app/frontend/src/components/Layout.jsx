import React from "react";
import GameHeader from "./GameHeader";
import { Outlet } from "react-router-dom";
import backgroundImage from "../assets/backgroundImage.png";
const Layout = () => {
  return (
    <div
      className="h-dvh max-h-dvh landscape:min-w-5xl min-h-[700px] bg-cover bg-no-repeat bg-bottom"
      style={{ backgroundImage: `url(${backgroundImage})` }}
    >
      <div className="h-full grid grid-rows-24 grid-col-1 bg-background/98 p-4 gap-4">
        {/* Header */}
        <div className="row-span-2 landscape:row-span-3">
          <GameHeader />
        </div>
        {/* Pages*/}
        <div className="row-span-22  landscape:row-spa-21 ">
          <div className="w-full h-full ">
            <Outlet />
          </div>
        </div>
      </div>
    </div>
  );
};

export default Layout;
