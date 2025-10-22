import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { useSelector } from "react-redux";

const NavController = () => {
  const navigate = useNavigate();
  const { currentRound } = useSelector((state) => state.roundState);

  useEffect(() => {
    console.log("Game state changed:", currentRound);

    if (currentRound === 1) {
      // navigate("/game");
    } else if (currentRound === 6) {
      // navigate("/summary");
    }
  }, [currentRound, navigate]);

  return null;
};

export default NavController;
