import React, { useState, useEffect } from "react";
import { Button, Card, Typography, TextField } from "@mui/material";
import useStompClient from "../hooks/useStompClient";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useDispatch } from "react-redux";
import { openForceModal } from "../store/forceModalSlice";
import validator from "validator";

const EnterRoomPage = () => {
  const [username, setUsername] = useState("");
  const [roomId, setRoomId] = useState("");
  const [step, setStep] = useState(1);
  const { joinRoom } = useStompClient();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const dispatch = useDispatch();

  const handleJoinRoom = async () => {
    if (!roomId || !username) {
      alert("Please enter the room id");
      return;
    }

    const trimmedName = username.trim();

    if (!trimmedName || typeof trimmedName !== "string") {
      console.error(
        "Invalid playerName: It is either undefined, null, or not a string.",
      );
      alert(
        "Invalid playerName: It is either undefined, null, or not a string.",
      );

      return;
    }

    if (!validator.isLength(trimmedName, { min: 2, max: 15 })) {
      console.error("Invalid playerName: Must be between 2 and 15 characters.");
      alert("Invalid playerName: Must be between 2 and 15 characters.");

      return;
    }

    if (!validator.isAlphanumeric(trimmedName, "en-US")) {
      console.error(
        "Invalid playerName: Must contain only letters and numbers.",
      );
      alert("Invalid playerName: Must contain only letters and numbers.");

      return;
    }

    if (validator.isNumeric(trimmedName.charAt(0))) {
      console.error("Invalid playerName: Must start with a letter.");
      alert("Invalid playerName: Must start with a letter.");
      return;
    }

    console.log("Joining room", roomId, "with username", trimmedName);

    try {
      const response = await joinRoom(trimmedName, roomId);
      console.log("Join room response:", response);
      if (response.status !== 200) {
        alert("Failed to join room: " + response.message);
        return;
      }

      navigate("/choose-role");
      dispatch(openForceModal());
    } catch (error) {
      alert("Error joining room: " + error.message);
      console.error("Error joining room:", error);
    }
  };

  const handleNextStep = () => {
    if (!roomId) {
      alert("Please enter room id");
      return;
    }

    setStep(2);
  };

  useEffect(() => {
    console.log(" === EnterRoomPage rendered ===");

    if (!searchParams) {
      console.log("no searchParams ");
      return;
    }
    const roomFromUrl = searchParams.get("roomId");
    if (roomFromUrl) {
      setRoomId(roomFromUrl);
      setStep(2);
    }
  }, [searchParams]);

  return (
    <section className="flex h-full w-full items-center justify-center">
      <Card className="h-3/5 max-w-full bg-linear-to-b from-white/10 to-foreground p-12 portrait:w-full landscape:aspect-4/3">
        {step === 1 && (
          <div className="flex h-full w-full flex-col justify-around gap-12">
            <Typography
              variant="h4"
              color="text.tertiary"
              className="text-center font-bold"
            >
              Enter room number
            </Typography>
            <TextField
              type="text"
              value={roomId}
              fullWidth
              onChange={(e) => setRoomId(e.target.value)}
              placeholder="NzE1MTc0NzA3MzI="
            />
            <Button onClick={handleNextStep} variant="contained" size="large">
              <Typography variant="h5" className="font-bold">
                Next
              </Typography>
            </Button>
          </div>
        )}
        {step === 2 && (
          <div className="flex h-full w-full flex-col justify-around gap-12">
            <Typography
              variant="h4"
              color="text.tertiary"
              className="text-center font-bold"
            >
              Enter your username
            </Typography>
            <TextField
              type="text"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              placeholder="Tongjia "
            />
            <Button onClick={handleJoinRoom} variant="contained" size="large">
              <Typography variant="h5" className="font-bold">
                Join Room
              </Typography>
            </Button>
          </div>
        )}
      </Card>
    </section>
  );
};

export default EnterRoomPage;
