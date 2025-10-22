import { createPortal } from "react-dom";
import { twMerge } from "tailwind-merge";
import { useSelector, useDispatch } from "react-redux";
import { closeForceModal } from "../store/forceModalSlice";
import React, { useState } from "react";
import Button from "@mui/material/Button";

const ForceModal = () => {
  const isModalOpen = useSelector((state) => state.forceModal.isOpen);
  const dispatch = useDispatch();
  const [agree, setAgree] = useState(false);

  const h1Class = "text-3xl font-bold text-primary mb-2 text-center";
  const h2Class = "text-xl font-bold text-copy-light mb-2 text";
  const pClass = "text-copy-light mb-4";

  const olClass = "list-decimal pl-6 text-copy-light mb-4 flex flex-col gap-2";

  const handleCheckboxChange = (event) => {
    setAgree(event.target.checked);
  };

  const handleConfirm = () => {
    if (!agree) {
      alert("You must agree to proceed.");
      return;
    }

    dispatch(closeForceModal());
  };

  return createPortal(
    <div
      className={twMerge(
        "absolute top-0 right-0 z-50 flex h-full w-full items-center justify-center bg-black/50 backdrop-blur-sm transition-all duration-300 ease-in-out",
        isModalOpen
          ? "pointer-events-auto opacity-100"
          : "pointer-events-none opacity-0",
      )}
    >
      <div
        className={twMerge(
          "flex aspect-[4/3] h-4/5 flex-col overflow-hidden rounded-4xl bg-background",
        )}
      >
        <div className="flex flex-col gap-4 overflow-y-auto px-16 py-10">
          <h1 className={h1Class}>
            Educational Use Disclaimer and Participant Acknowledgement For
            Matrix Simulation Game - Terror in Tilburg
          </h1>
          <p className={pClass}>
            This simulation is used as a teaching aid during tutorial sessions
            for the subject Terrorism and Insurgency (POLS90050) at the
            University of Melbourne, to support experiential learning and
            critical engagement with course concepts. The course examines the
            strategies and motivations behind political violence by non-state
            actors, including terrorism and insurgency. The matrix game you are
            about to observe or participate in was designed as an experiential
            educational tool to help students understand the dynamics of
            political violence, the strategic logic of terrorism, and
            counter-terrorism policy-making.
          </p>
          <h2 className={h2Class}>Important Information for Participants:</h2>
          <ol className={olClass}>
            <li>
              This game simulation deals with sensitive political themes,
              including terrorism, insurgency, suicide attacks, foreign
              fighters, gendered violence, and media manipulation.
            </li>
            <li>
              The scenario and characters presented in the game are entirely
              fictional and designed for academic use only. They are not
              intended to promote, glorify, or trivialize real-world acts of
              violence or extremist ideologies.
            </li>
            <li>
              The game is used solely for educational purposes within the
              context of a university-level political science course. It is a
              structured, argument-based role-playing simulation that encourages
              critical thinking and policy reasoning.
            </li>
            <li>
              No personal data will be collected, stored, or used during or
              after your participation. This demonstration is entirely anonymous
              and does not involve any form of data recording or tracking.
            </li>

            <li>
              The developers of this simulation do not endorse, promote, or hold
              any political beliefs or ideologies represented in the game. The
              development team remains strictly neutral and focused solely on
              the academic and educational goals of the subject.
            </li>
          </ol>
          <h2 className={h2Class}>
            By choosing to participate in or observe the demonstration, you
            acknowledge that:
          </h2>
          <ol className={olClass}>
            <li>
              You understand the content may include themes of political
              violence and terrorism for academic discussion.
            </li>
            <li>
              You agree that your participation is voluntary, and you may stop
              at any time
            </li>

            <li>
              You understand that the simulation does not reflect the personal
              beliefs or political views of the developers, facilitators, or the
              University of Melbourne.
            </li>
            <li>
              You understand that no personal information or usage data will be
              collected during the demonstration.
            </li>
            <li>
              You understand that the developers maintain a neutral and
              apolitical stance in the creation and delivery of this simulation.
            </li>
          </ol>
          <label className="flex items-center gap-2 text-copy-light">
            <input
              type="checkbox"
              checked={agree}
              className="accent-primary"
              onChange={handleCheckboxChange}
            />
            I have read and agree to the above terms and conditions.
          </label>
          <Button
            variant="contained"
            onClick={handleConfirm}
            disabled={!agree}
            className="mt-4"
          >
            confirm
          </Button>
        </div>
      </div>
    </div>,
    document.body,
  );
};

export default ForceModal;
