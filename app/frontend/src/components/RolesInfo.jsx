import { useState, useEffect, useRef } from "react";
import { useSelector } from "react-redux";

import Button from "@mui/material/Button";
import { createPortal } from "react-dom";
import { twMerge } from "tailwind-merge";
import { IconButton, Typography } from "@mui/material";
import CloseIcon from "@mui/icons-material/Close";
import DownloadIcon from "@mui/icons-material/Download";
import RolesInfoFile from "../assets/terror-in-tilbergv2.pdf";
import ContactPageIcon from "@mui/icons-material/ContactPage";
import { Tabs, Tab } from "@mui/material";
import { findRoleByUsername } from "../utils/role";

const RolesInfo = () => {
  const [isModalOpen, setIsModalOpen] = useState(false);

  const handleToggleModel = () => {
    setIsModalOpen(!isModalOpen);
  };

  return (
    <div>
      <RolesInfoModal
        isModalOpen={isModalOpen}
        setIsModalOpen={setIsModalOpen}
      />
      <IconButton
        onClick={handleToggleModel}
        className="rounded-full px-2 py-2 text-primary"
      >
        <ContactPageIcon />
      </IconButton>
    </div>
  );
};

export default RolesInfo;

const RolesInfoModal = ({ isModalOpen, setIsModalOpen }) => {
  const overlayRef = useRef(null);
  const userState = useSelector((state) => state.userState);
  const { username } = userState;
  const { roles } = useSelector((state) => state.rolesState);
  const myRole = findRoleByUsername(roles, username);
  const [role, setRole] = useState(roles[0]);

  const handleChange = (newValue) => {
    const selected = roles.find((r) => r.roleName === newValue) || roles[0];
    if (selected) {
      setRole(selected);
    }
  };

  useEffect(() => {
    if (isModalOpen) {
      if (overlayRef.current) {
        overlayRef.current.focus();
      }
    }
  }, [isModalOpen]);

  useEffect(() => {
    if (myRole) {
      setRole(myRole);
    }
  }, [myRole]);

  const handleOverlayClick = (e) => {
    if (e.target === e.currentTarget) {
      setIsModalOpen(false);
    }
  };

  const handleDownload = () => {
    const link = document.createElement("a");
    link.href = RolesInfoFile;
    link.download = "terror-in-tilbergv2.pdf";
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return createPortal(
    <div
      tabIndex="-1"
      ref={overlayRef}
      onClick={handleOverlayClick}
      onKeyDown={(e) => {
        if (e.key === "Escape") {
          setIsModalOpen(false);
        }
      }}
      className={twMerge(
        "absolute top-0 right-0 z-50 flex h-full w-full items-center justify-center bg-black/50 backdrop-blur-sm transition-all duration-300 ease-in-out",
        isModalOpen
          ? "pointer-events-auto opacity-100"
          : "pointer-events-none opacity-0",
      )}
    >
      <div
        className={twMerge(
          "flex aspect-[4/3] h-4/5 flex-col gap-4 overflow-hidden rounded-4xl bg-background",
        )}
      >
        {/* Header*/}
        <div className="flex items-center justify-between bg-foreground p-4">
          <h2 className="px-4 text-2xl font-bold text-copy-lighter">
            Roles Info
          </h2>
          <div>
            <IconButton
              className="rounded-full px-2 py-2 text-primary"
              onClick={handleDownload}
            >
              <DownloadIcon />
            </IconButton>
            <IconButton
              onClick={() => setIsModalOpen(false)}
              className="rounded-full px-2 py-2 text-primary"
            >
              <CloseIcon />
            </IconButton>
          </div>
        </div>
        {/* Content */}
        <div className="px-4">
          <Tabs
            value={role?.roleName}
            onChange={(event, newValue) => handleChange(newValue)}
            variant="scrollable"
            scrollButtons
            allowScrollButtonsMobile
            aria-label="scrollable role tabs"
          >
            {roles.map((r) => (
              <Tab
                key={r.roleName}
                label={r.roleName}
                value={r.roleName}
                className="text-copy-light"
              />
            ))}
          </Tabs>
          <div className="px-8 py-4">
            <Typography
              variant="body1"
              dangerouslySetInnerHTML={{ __html: role.backgroundStory }}
              className="text-copy-light"
            />
          </div>
        </div>
      </div>
    </div>,
    document.body,
  );
};
