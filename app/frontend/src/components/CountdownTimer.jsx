import React, { useState, useEffect, useRef } from "react"; // Import useRef

import { Typography } from "@mui/material";

// Accept startTime (timestamp, milliseconds) and duration (total duration, seconds)
const CountdownTimer = ({
  startTime,
  duration,
  start,
  onComplete,
  className,
  textVarient,
  ...props
}) => {
  // Try to calculate initial timeLeft based on current time and start time/duration
  const [timeLeft, setTimeLeft] = useState(() => {
    if (!startTime || !duration) {
      return null;
    }
    const elapsed = (Date.now() - startTime) / 1000;
    const remaining = duration - elapsed;
    // console.log("Initial timeLeft:", remaining);
    return Math.max(0, remaining);
  });

  // Ref to store the Interval ID
  const timerIntervalRef = useRef(null);

  // Main Effect: Manages the timer based on startTime, duration, and start status
  useEffect(() => {
    // If no valid start time, or no total duration set, or timer is not started, stop/do not start the timer
    // console.log("Timer effect running...");
    if (!startTime || !duration || !start) {
      // console.log("Timer not started ");
      // Ensure any existing Interval is cleared when conditions are not met
      if (timerIntervalRef.current) {
        clearInterval(timerIntervalRef.current);
        timerIntervalRef.current = null;
      }
      return; // Exit if conditions are not met
    }

    // console.log("Timer starting/running...");
    // console.log("startTime:", startTime);
    // console.log("duration:", duration);
    const elapsed = (Date.now() - startTime) / 1000;
    const remaining = duration - elapsed;
    setTimeLeft(Math.max(0, remaining));

    // console.log("Elapsed time:", elapsed);
    // console.log("Remaining time:", remaining);

    // Set the Interval to periodically recalculate remaining time
    timerIntervalRef.current = setInterval(() => {
      // console.log("Timer interval running...");
      const elapsed = (Date.now() - startTime) / 1000;
      const remaining = duration - elapsed;
      // console.log("Elapsed time:", elapsed);
      // console.log("Remaining time:", remaining);

      // Update state
      setTimeLeft(Math.max(0, remaining));
    }, 1000);

    // Cleanup function: Clear the Interval when component unmounts or effect re-runs
    return () => {
      // console.log("Timer interval cleared in cleanup.");
      if (timerIntervalRef.current) {
        clearInterval(timerIntervalRef.current);
        timerIntervalRef.current = null;
      }
    };
  }, [startTime, duration, start]);

  // Effect: Listen to timeLeft state, trigger onComplete callback when it reaches or goes below 0
  useEffect(() => {
    // Use Math.floor to ensure that even if timeLeft is less than 1 but > 0, it displays 00:00 eventually
    if (timeLeft !== null && timeLeft <= 0) {
      // console.log("Countdown reached 0.");
      setTimeLeft(null);
      if (timerIntervalRef.current) {
        clearInterval(timerIntervalRef.current);
        timerIntervalRef.current = null;
      }
      if (onComplete) {
        onComplete();
      }
    }
  }, [timeLeft, onComplete]);

  const formatTime = (time) => {
    // Ensure displayed time is a non-negative integer number of seconds
    const displayTime = Math.max(0, Math.floor(time));
    const minutes = Math.floor(displayTime / 60);
    const seconds = displayTime % 60;
    return `${String(minutes).padStart(2, "0")}:${String(seconds).padStart(
      2,
      "0",
    )}`;
  };

  return (
    <div>
      {/* Use Typography to display the formatted remaining time */}
      <Typography className={className} {...props} variant={textVarient}>
        {formatTime(timeLeft)}
      </Typography>
    </div>
  );
};

export default CountdownTimer;
