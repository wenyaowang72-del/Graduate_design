import React, { useState, useRef, useEffect } from "react";
import Button from "@mui/material/Button";
import Typography from "@mui/material/Typography";
import { createPortal } from "react-dom";
import { twMerge } from "tailwind-merge";
import useStompClient from "../hooks/useStompClient";
import { useSelector, useDispatch } from "react-redux";
import { getRoleNameByRoundIndex } from "../utils/orderOfPlay";
import { findRoleByUsername } from "../utils/role";
import { setRolled } from "../store/currentActionResultSlice.js";
import CheckCircleRoundedIcon from "@mui/icons-material/CheckCircleRounded";
import CancelRoundedIcon from "@mui/icons-material/CancelRounded";

const DiceGame = () => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const result = useSelector((state) => state.currentActionResult);
  const { diceList, rolled } = result;
  const { currentTurn, actions } = useSelector((state) => state.roundState);

  const { username } = useSelector((state) => state.userState);
  const { roles } = useSelector((state) => state.rolesState);
  const myRole = findRoleByUsername(roles, username);
  const myRoleName = myRole?.roleName;
  const currentTurnRoleName = getRoleNameByRoundIndex(currentTurn);

  const currentAction =
    actions && Array.isArray(actions) && actions.length > currentTurn
      ? actions[currentTurn]
      : null;

  const isMyTurn = currentTurnRoleName === myRoleName;

  const numberOfDice = 2;

  const handleShowDiceBox = () => {
    setIsModalOpen(!isModalOpen);
  };

  useEffect(() => {
    console.log("isMyTurn", isMyTurn);
    console.log("rolled", rolled);
  }, []);

  useEffect(() => {
    console.log("actions", actions);

    if (rolled) {
      setIsModalOpen(false);
      return;
    }

    if (diceList?.length > 0) {
      setIsModalOpen(true);
    } else {
      setIsModalOpen(false);
    }
  }, [diceList]);

  return (
    <div>
      <DiceModal
        isMyTurn={isMyTurn}
        isModalOpen={isModalOpen}
        currentTurnRoleName={currentTurnRoleName}
        currentAction={currentAction}
        setIsModalOpen={setIsModalOpen}
        numberOfDice={numberOfDice}
        result={result}
      />
      {isMyTurn ? (
        rolled ? (
          <Button
            variant="contained"
            color="primary"
            onClick={handleShowDiceBox}
            className="group cursor-pointer px-6 py-3"
          >
            <Typography
              variant="body1"
              className="font-bold text-primary-content capitalize"
            >
              check action result
            </Typography>
          </Button>
        ) : (
          <button
            variant="contained"
            color="primary"
            onClick={handleShowDiceBox}
            className="group cursor-pointer p-2"
          >
            <div className="text-4xl">🎲</div>
          </button>
        )
      ) : (
        <Button
          variant="contained"
          color="primary"
          onClick={handleShowDiceBox}
          className="group cursor-pointer px-6 py-3"
        >
          <Typography
            variant="body1"
            className="font-bold text-primary-content capitalize"
          >
            check action result
          </Typography>
        </Button>
      )}
    </div>
  );
};

const DiceModal = ({
  isModalOpen,
  setIsModalOpen,
  numberOfDice,
  currentAction,
  result,
  isMyTurn,
  currentTurnRoleName,
}) => {
  const [animationDiceList, setAnimationDiceList] = useState([]);
  const [isRolling, setIsRolling] = useState(false);
  const [showResult, setShowResult] = useState(false);
  const { getDiceResult } = useStompClient();
  const dispatch = useDispatch();

  const { pros, cons, diceList, totalScore, rolled } = result;
  const resultReceived = diceList?.length > 0;

  const displayedDiceList = isRolling ? animationDiceList : diceList;

  const firstTimeOutRef = useRef(null);
  const secondTimeOutRef = useRef(null);
  const thirdTimeOutRef = useRef(null);

  const intervalRef = useRef(null);
  const overlayRef = useRef(null);

  const currentActionArguments = currentAction?.arguments || null;
  const allowDiceRoll = useSelector((state) => state.roundState.allowDiceRoll); // TODO:

  const canRoll =
    !isRolling &&
    !rolled &&
    !resultReceived &&
    isMyTurn &&
    currentAction?.actionDescription &&
    currentActionArguments?.length > 0 &&
    allowDiceRoll;

  const generateRandomNumber = (min, max) => {
    return Math.floor(Math.random() * (max - min + 1)) + min;
  };

  useEffect(() => {
    if (isModalOpen) {
      if (overlayRef.current) {
        overlayRef.current.focus();
      }
    }
  }, [isModalOpen]);

  useEffect(() => {
    console.log("currentAction", currentAction);
    console.log("currentActionArguments", currentActionArguments);

    if (rolled) {
      setShowResult(true);

      return;
    }
    if (!resultReceived) {
      setShowResult(false);
    }

    if (resultReceived) {
      setIsRolling(true);
      setShowResult(false);

      if (firstTimeOutRef.current) {
        clearTimeout(firstTimeOutRef.current);
      }

      intervalRef.current = setInterval(() => {
        const newAnimationPips = Array.from({ length: numberOfDice }, () =>
          generateRandomNumber(1, 6),
        );
        setAnimationDiceList(newAnimationPips);
      }, 100);

      secondTimeOutRef.current = setTimeout(() => {
        clearInterval(intervalRef.current);
        setIsRolling(false);
        thirdTimeOutRef.current = setTimeout(() => {
          setShowResult(true);
          dispatch(setRolled(true));
        }, 2000);
      }, 2000);
    }

    return () => {
      if (firstTimeOutRef.current) {
        clearTimeout(firstTimeOutRef.current);
      }
      if (secondTimeOutRef.current) {
        clearTimeout(secondTimeOutRef.current);
      }
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
      }
    };
  }, [diceList, rolled]);

  const handleRollDice = () => {
    if (isRolling) return;

    setIsRolling(true);
    setShowResult(false);

    getDiceResult();

    intervalRef.current = setInterval(() => {
      const newAnimationPips = Array.from({ length: numberOfDice }, () =>
        generateRandomNumber(1, 6),
      );
      setAnimationDiceList(newAnimationPips);
    }, 100);

    firstTimeOutRef.current = setTimeout(() => {
      clearInterval(intervalRef.current);
      setIsRolling(false);
      console.log("didn't receive result");
    }, 2000);
  };

  const handleOverlayClick = (e) => {
    if (e.target === e.currentTarget) {
      setIsModalOpen(false);
    }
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
          "flex aspect-video h-2/3 flex-col items-center justify-evenly gap-4 rounded-4xl bg-background p-10",
        )}
      >
        <Typography
          variant="h4"
          className="font-bold text-copy-lighter capitalize"
        >
          {isMyTurn ? `my turn` : `${currentTurnRoleName}`}
        </Typography>
        <div
          className={twMerge(
            "flex w-full flex-1 items-center",
            showResult ? "justify-center gap-4" : "justify-evenly",
          )}
        >
          {!isRolling && !rolled && !resultReceived && (
            <div className="flex flex-col gap-8 text-copy-lighter">
              <div className="flex items-center justify-center gap-2">
                <Typography variant="h4"> Action </Typography>
                {currentAction?.actionDescription ? (
                  <CheckCircleRoundedIcon className="size-10 fill-success" />
                ) : (
                  <CancelRoundedIcon className="size-10 fill-error" />
                )}
              </div>
              <div className="flex items-center justify-center gap-2">
                <Typography variant="h4"> Argument </Typography>
                {currentActionArguments?.length > 0 ? (
                  <CheckCircleRoundedIcon className="size-10 fill-success" />
                ) : (
                  <CancelRoundedIcon className="size-10 fill-error" />
                )}
              </div>
            </div>
          )}
          {showResult && (
            <Typography
              variant="h4"
              className="font-bold text-copy-lighter capitalize"
            >
              Score =
            </Typography>
          )}
          {displayedDiceList.map((num, index) => (
            <div className="flex items-center gap-4" key={index}>
              <Dice key={index} pipCount={num} isRolling={isRolling} />
              {showResult && (
                <Typography
                  variant="h4"
                  className="font-bold text-copy-lighter capitalize"
                >
                  +
                </Typography>
              )}
            </div>
          ))}
          {showResult && (
            <div className="flex items-center gap-4">
              <div className="flex size-24 flex-col items-center justify-evenly rounded-2xl bg-success p-2 text-success-content capitalize">
                <Typography variant="h6" className="font-bold">
                  Pros
                </Typography>
                <Typography variant="h4" className="font-bold">
                  {pros}
                </Typography>
              </div>
              <Typography
                variant="h4"
                className="font-bold text-copy-lighter capitalize"
              >
                +
              </Typography>
              <div className="flex size-24 flex-col items-center justify-evenly rounded-2xl bg-error p-2 text-error-content capitalize">
                <Typography variant="h6" className="font-bold">
                  Cons
                </Typography>
                <Typography variant="h4" className="font-bold">
                  -{cons}
                </Typography>
              </div>
              <Typography
                variant="h4"
                className="font-bold text-copy-lighter capitalize"
              >
                =
              </Typography>
              <Typography
                variant="h3"
                className={twMerge(
                  "font-bold text-copy capitalize",
                  totalScore >= 7 ? "text-success" : "text-error",
                )}
              >
                {totalScore}
              </Typography>
            </div>
          )}
        </div>

        <div
          className={twMerge(
            "capitalize",
            totalScore >= 7 ? "text-success" : "text-error",
            showResult ? "opacity-100" : "opacity-0",
            rolled ? "pointer-events-none" : "pointer-events-auto",
            "transition-all duration-300 ease-in-out",
          )}
        >
          {totalScore >= 7 ? (
            <div className="flex items-center gap-4">
              <Typography variant="h4" className="font-bold">
                action success
              </Typography>
              <CheckCircleRoundedIcon className="size-10 fill-success" />
            </div>
          ) : (
            <div className="flex items-center gap-4">
              <Typography variant="h4" className="font-bold">
                action failed
              </Typography>
              <CancelRoundedIcon className="size-10 fill-error" />
            </div>
          )}
        </div>
        {isMyTurn && !rolled && (
          <Button
            variant="contained"
            color="primary"
            className="px-8 py-3"
            onClick={handleRollDice}
            disabled={!canRoll}
          >
            <Typography variant="h4" className="font-bold">
              Roll
            </Typography>
          </Button>
        )}
      </div>
    </div>,
    document.body,
  );
};

const Dice = ({ pipCount, isRolling }) => {
  return (
    <div
      className={twMerge(
        "transition-transform duration-500",
        isRolling && "animate-spin",
      )}
    >
      <div
        className={twMerge(
          "transition-transform duration-500",
          isRolling && "animate-shake",
        )}
      >
        <Face pipCount={pipCount} />
      </div>
    </div>
  );
};

const Face = ({ pipCount }) => {
  const pipLayouts = {
    1: [4],
    2: [0, 8],
    3: [0, 4, 8],
    4: [0, 2, 6, 8],
    5: [0, 2, 4, 6, 8],
    6: [0, 2, 3, 5, 6, 8],
  };

  const activeIndexes = pipLayouts[pipCount] || [];

  return (
    <div className="grid size-24 grid-cols-3 grid-rows-3 place-items-center rounded-2xl border-4 border-stone-100 bg-gradient-to-br from-stone-200 to-stone-50 p-3">
      {Array.from({ length: 9 }).map((_, index) => (
        <div key={index} className="relative h-full w-full">
          {activeIndexes.includes(index) && (
            <div
              className={twMerge(
                "absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 rounded-full",
                pipCount === 1 ? "size-6 bg-red-500" : "size-4 bg-black",
              )}
            />
          )}
        </div>
      ))}
    </div>
  );
};

export default DiceGame;
