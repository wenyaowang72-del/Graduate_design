// src/pages/OutcomePage.jsx
import React, { useMemo } from "react";
import { Box, Typography, Button } from "@mui/material";
import { useNavigate } from "react-router-dom";
import { useSelector } from "react-redux";
import scaleImg from "../assets/scale.jpg";
import radicalImg from "../assets/radical.jpg";

export default function OutcomePage() {
  const navigate = useNavigate();

  // Retrieve the vote result and negotiation result from Redux
  const voteResult = useSelector((state) => state.voteState.result);
  const negotiationResult = useSelector(
    (state) => state.negotiation.negotiationResult
  );

  /**
   * Compute three values based on Redux state:
   * - formSuccess: whether government formation succeeded
   * - winner: which side ultimately “won” (ESTABLISHMENT or RADICAL)
   * - titleText: the headline text based on winner
   *
   * Logic:
   *   1. Always derive `winner` from voteResult.winner.
   *   2. If negotiationResult exists, determine formSuccess by counting
   *      agree/disagree votes in negotiationResult.intends.
   *   3. Otherwise (no negotiation), formSuccess = !voteResult.needNegotiation.
   *   4. titleText is based on the static `winner`.
   */
  const { formSuccess, winner, titleText } = useMemo(() => {
    // 1. Determine winner from voteResult
    const win = (voteResult?.winner || "ESTABLISHMENT").toUpperCase();

    // 2. Compute combination label
    const label =
      win === "ESTABLISHMENT"
        ? "Current Political Establishment"
        : "Radical Shift to the Right";

    // 3. Compute whether formation succeeded
    let success = true;

    if (negotiationResult) {
      // Count agree vs disagree in negotiationResult.intends
      const intends = negotiationResult.intends || {};
      const votes = Object.values(intends);
      const agreeCount = votes.filter((v) => v).length;
      const disagreeCount = votes.length - agreeCount;
      success = agreeCount > disagreeCount;
    } else if (voteResult) {
      // If no negotiation, check the needNegotiation flag
      success = voteResult.needNegotiation === false;
    }

    return {
      formSuccess: success,
      winner: win,
      titleText: label,
    };
  }, [voteResult, negotiationResult]);

  // Main heading and styles based on success
  const mainHeading = formSuccess
    ? "FORM GOVERNMENT SUCCESS"
    : "FORM GOVERNMENT FAIL";
  const headingColor = formSuccess ? "success.main" : "error.main";

  // Subtitle changes depending on success or failure
  const subHeading = formSuccess
    ? "Thank you for your participation. The coalition is now in place."
    : "Unfortunately, the coalition failed to form.";

  // Select image and alt text based on winner
  const isEst = winner === "ESTABLISHMENT";
  const imageSrc = isEst ? scaleImg : radicalImg;
  const imageAlt = isEst
    ? "Scale of Justice"
    : "Arrow Indicating Radical Change";

  return (
    <section
      className="flex h-full w-full rounded-4xl border p-8 relative"
      style={{ backgroundColor: "#121212" }}
    >
      <Box className="flex flex-col w-full h-full relative">
        {/* Main heading */}
        <Typography
          variant="h3"
          color={headingColor}
          fontWeight="bold"
          sx={{ mt: 2, textAlign: "center" }}
        >
          {mainHeading}
        </Typography>

        {/* Subtitle */}
        <Typography
          variant="h6"
          color="text.primary"
          fontFamily="serif"
          sx={{
            mt: 1,
            textAlign: "center",
            textShadow: "1px 1px 4px rgba(0,0,0,0.7)",
          }}
        >
          {subHeading}
        </Typography>

        {/* Center image and title */}
        <Box
          className="flex flex-col items-center justify-center mt-4 space-y-4"
          sx={{ flex: 1 }}
        >
          <Box
            component="img"
            src={imageSrc}
            alt={imageAlt}
            sx={{
              width: { xs: "70%", md: 400 },
              height: "auto",
              borderRadius: "1rem",
              opacity: 0.4,
            }}
          />
          <Typography
            variant="h3"
            color="primary"
            fontWeight="bold"
            sx={{ textAlign: "center" }}
          >
            {titleText}
          </Typography>
        </Box>

        {/* HOME button in bottom-right */}
        {/* <Box className="absolute bottom-8 right-8">
          <Button
            variant="contained"
            color="primary"
            onClick={() => navigate("/vote")}
            sx={{
              px: 5,
              py: 1.5,
              transition: "all 0.2s ease-in-out",
              "&:hover": {
                transform: "scale(1.05)",
                boxShadow: "0px 4px 12px rgba(255,255,0,0.4)",
              },
            }}
          >
            HOME
          </Button>
        </Box> */}
      </Box>
    </section>
  );
}
