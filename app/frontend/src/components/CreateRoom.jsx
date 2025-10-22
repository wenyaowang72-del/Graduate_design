import React, { useState } from "react";
import { TextField, Button, Card, Box, Snackbar, Alert } from "@mui/material";
import { Typography } from "@mui/material";
import useHttpClient from "../hooks/useHttpClient";
import useStompClient from "../hooks/useStompClient";
import { setRoomId } from "../store/userSlice";
import { setTotalRounds } from "../store/roundStateSlice";
import { useDispatch } from "react-redux";

const CreateRoom = () => {
  const { createRoom } = useHttpClient();
  const dispatch = useDispatch();
  const { joinRoom } = useStompClient();

  const [setupData, setSetupData] = useState({
    stateActionDuration: 30,
    argumentPhaseDuration: 60,
    electionPhaseDuration: 90,
    numberOfRounds: 5,
  });

  const onChange = (e) => {
    const { name, value } = e.target;
    setSetupData({
      ...setupData,
      [name]: value,
    });
  };

  const onBlur = (e) => {
    const { name, value } = e.target;
    const numValue = parseFloat(value);

    if (value === "" || isNaN(numValue) || numValue <= 0) {
      alert("Please enter a valid number greater than 0");
    }
  };

  const handleCreateRoom = async (e) => {
    e.preventDefault();

    try {
      const id = await createRoom(setupData);

      //success
      console.log("Room created with ID", id);
      dispatch(setRoomId(id));
      dispatch(setTotalRounds(setupData.numberOfRounds));

      // Join the room with the created ID
      joinRoom("facilitator", id);
    } catch (err) {
      console.error("Fail to create room", err);
    }
  };

  return (
    <Card className="flex max-w-full flex-col items-center justify-around gap-4 self-center p-4 md:h-4/5 md:p-8 portrait:w-full landscape:aspect-4/3">
      <Typography variant="h5" className="font-bold" color="text.tertiary">
        Create Room
      </Typography>
      <form
        onSubmit={handleCreateRoom}
        className="flex w-full flex-1 flex-col justify-evenly gap-8 md:gap-4"
      >
        <TextField
          label="State Action Duration"
          name="stateActionDuration"
          variant="outlined"
          fullWidth
          type="number"
          value={setupData.stateActionDuration}
          onChange={onChange}
          onBlur={onBlur}
        />
        <TextField
          label="Argument Phase Duration"
          name="argumentPhaseDuration"
          variant="outlined"
          fullWidth
          type="number"
          value={setupData.argumentPhaseDuration}
          onChange={onChange}
          onBlur={onBlur}
        />
        <TextField
          label="Election Phase Duration"
          name="electionPhaseDuration"
          variant="outlined"
          fullWidth
          type="number"
          value={setupData.electionPhaseDuration}
          onChange={onChange}
          onBlur={onBlur}
        />
        <TextField
          label="Number of Rounds"
          name="numberOfRounds"
          variant="outlined"
          fullWidth
          type="number"
          value={setupData.numberOfRounds}
          onChange={onChange}
          onBlur={onBlur}
        />
        <Button
          variant="contained"
          type="submit"
          color="primary"
          onClick={handleCreateRoom}
          fullWidth
          size="large"
        >
          <Typography variant="h6" className="font-bold">
            Confirm
          </Typography>
        </Button>
      </form>
    </Card>
  );
};

export default CreateRoom;
