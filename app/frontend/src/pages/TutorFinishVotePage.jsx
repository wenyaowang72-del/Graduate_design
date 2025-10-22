import React, {
  useEffect,
  useMemo,
  useState,
  useRef,
  useCallback,
} from "react";
import { useSelector, useDispatch } from "react-redux";
import {
  Container,
  Typography,
  Grid,
  Card,
  CardContent,
  Avatar,
  Button,
  Box,
  CircularProgress,
  List,
  ListItem,
  ListItemText,
  Paper,
  Fade,
} from "@mui/material";
import useStompClient from "../hooks/useStompClient";
import { setAllStatus, resetVoteStatus } from "../store/voteProgressSlice";
import { useNavigate } from "react-router-dom";

// Static imports for avatars
import hofstadtImg from "../assets/hofstadt-network.png";
import dutchGovImg from "../assets/dutch-government.png";
import saudiImg from "../assets/saudi-arabia.png";
import newThuleImg from "../assets/new-thule.png";
import geertImg from "../assets/geert-wilders.png";
import emergencyImg from "../assets/dutch-emergency-services.png";
import russiaImg from "../assets/russia.png";

// Add the pictures needed for the result page
import scaleImg from "../assets/scale.jpg";
import radicalImg from "../assets/radical.jpg";

// Role data mapping - key is the exact roleName that comes from the backend
const roleData = {
  "Hofstad Network": { display: "Hofstad Network", img: hofstadtImg },
  "The Dutch Coalition Government": {
    display: "Dutch Government",
    img: dutchGovImg,
  },
  "Saudi Arabia": { display: "Saudi Arabia", img: saudiImg },
  "New Thule": { display: "New Thule", img: newThuleImg },
  "Geert Wilders": { display: "Geert Wilders", img: geertImg },
  "The Dutch Emergency Services": {
    display: "Dutch Emergency Services",
    img: emergencyImg,
  },
  Russia: { display: "Russia", img: russiaImg },
};

export default function TutorFinishVotePage() {
  const navigate = useNavigate();

  const roomId = useSelector((s) => s.userState.roomId);
  const username = useSelector((s) => s.userState.username);

  const dispatch = useDispatch();
  // Destructure `continueNegotiate` from `useStompClient`
  const { subscribeToVoteTopic, finishVote, isConnected, continueNegotiate } =
    useStompClient();
  const hasInit = useRef(false);

  const voteResult = useSelector((state) => state.voteState.result);
  const negotiations = useSelector(
    (state) => state.negotiation.negotiations || [],
  );
  const negotiationResult = useSelector(
    (state) => state.negotiation.negotiationResult,
  );

  const [finishingVote, setFinishingVote] = useState(false);
  const [error, setError] = useState(null);
  const [showNegotiationResults, setShowNegotiationResults] = useState(false);
  const [showFinalOutcome, setShowFinalOutcome] = useState(false);

  const agreeList = negotiations.filter((n) => n.agree);
  const disagreeList = negotiations.filter((n) => !n.agree);

  // Get roles from Redux
  const reduxRoles = useSelector((s) => s.rolesState?.roles ?? []);

  // Build teams list with role data
  const teams = useMemo(() => {
    console.log("Building teams list from:", reduxRoles);
    return reduxRoles.length
      ? reduxRoles.map((r) => ({
          id: r.roleName,
          name: roleData[r.roleName]?.display || r.roleName,
        }))
      : Object.entries(roleData).map(([id, { display }]) => ({
          id,
          name: display,
        }));
  }, [reduxRoles]);

  // Get vote status from Redux
  const voteMap = useSelector((s) => s.voteProgress.status ?? {});

  // Determine whether the voting has been completed based on voteResult
  const voteFinished = useMemo(() => {
    return voteResult !== null && voteResult !== undefined;
  }, [voteResult]);

  // Add: The logic for calculating the final result is consistent with OutcomePage
  const { formSuccess, winner, titleText } = useMemo(() => {
    const win = (voteResult?.winner || "ESTABLISHMENT").toUpperCase();

    const label =
      win === "ESTABLISHMENT"
        ? "Current Political Establishment"
        : "Radical Shift to the Right";

    let success = true;

    if (negotiationResult) {
      // Count the number of votes for approval and disapproval in the negotiation results
      const intends = negotiationResult.intends || {};
      const votes = Object.values(intends);
      const agreeCount = votes.filter((v) => v).length;
      const disagreeCount = votes.length - agreeCount;
      success = agreeCount > disagreeCount;
    } else if (voteResult) {
      // If there is no negotiation, check the needNegotiation flag
      success = voteResult.needNegotiation === false;
    }

    return {
      formSuccess: success,
      winner: win,
      titleText: label,
    };
  }, [voteResult, negotiationResult]);

  // When the negotiation result changes, the final result will be displayed automatically
  useEffect(() => {
    if (negotiationResult) {
      setShowFinalOutcome(true);
      setShowNegotiationResults(false); // Hide the negotiation result panel
    }
  }, [negotiationResult]);

  //When the voting result comes out and no negotiation is required
  // the final result will be displayed automatically
  useEffect(() => {
    if (voteResult && voteResult.needNegotiation === false) {
      setShowFinalOutcome(true);
    }
  }, [voteResult]);

  // The negotiation result is automatically displayed when there is content in the negotiations
  useEffect(() => {
    if (negotiations.length > 0 && !showFinalOutcome) {
      setShowNegotiationResults(true);
    }
  }, [negotiations, showFinalOutcome]);

  // Log data for debugging whenever vote map changes
  useEffect(() => {
    console.log("Current vote map:", voteMap);
    console.log("Teams:", teams);
  }, [voteMap, teams]);

  // Check if all teams have voted
  const allVoted = useMemo(() => {
    if (Object.keys(voteMap).length === 0) {
      console.log("Vote map is empty, not all have voted");
      return false;
    }

    // For debugging - show which teams have not voted
    const notVotedTeams = teams.filter(
      (team) =>
        !(team.id in voteMap) ||
        (voteMap[team.id] !== "ESTABLISHMENT" &&
          voteMap[team.id] !== "RADICAL"),
    );

    if (notVotedTeams.length > 0) {
      console.log("Teams that have not voted:", notVotedTeams);
    }

    // Make sure all teams are represented in the vote map
    const allTeamsHaveEntry = teams.every((team) => team.id in voteMap);
    if (!allTeamsHaveEntry) {
      console.log("Not all teams have entries in vote map");
      return false;
    }

    // Check if every team has voted (not null)
    const result = teams.every((team) => {
      const vote = voteMap[team.id];
      return vote === "ESTABLISHMENT" || vote === "RADICAL";
    });

    console.log(`All teams voted? ${result}`);
    return result;
  }, [voteMap, teams]);

  useEffect(() => {
    if (!roomId || !isConnected) {
      console.log("Room ID or connection not ready");
      return;
    }

    console.log(`Setting up for room ${roomId} with ${teams.length} teams`);

    // Initialize only when necessary and retain the existing data
    if (!hasInit.current && teams.length > 0) {
      const currentStatus = { ...voteMap };
      const anyVotePresent = Object.values(currentStatus).some(
        (v) => v === "ESTABLISHMENT" || v === "RADICAL",
      );

      if (!anyVotePresent || Object.keys(currentStatus).length === 0) {
        const init = {};
        teams.forEach((t) => {
          init[t.id] = currentStatus[t.id] || null;
        });

        console.log("Initializing vote status with:", init);
        dispatch(setAllStatus(init));
      } else {
        console.log("Vote data already exists, not initializing");
      }

      hasInit.current = true;
      console.log("negotiations", negotiations);
      console.log("negotiations len", negotiations.length);
    }

    // Subscribe to the voting topic
    console.log(`Subscribing to vote topic for room ${roomId}`);
    const unsub = subscribeToVoteTopic(roomId);

    return () => {
      console.log("Cleaning up subscription");
      unsub();
      // The voting status is reset only when the component is completely uninstalled,
      // rather than every time a new subscription is made
    };
  }, [roomId, isConnected, teams, subscribeToVoteTopic, dispatch]);

  // Handle finish button click
  const handleFinish = () => {
    // If already processing or vote is finished, do nothing
    if (finishingVote || voteFinished) return;

    console.log("Finishing vote for room:", roomId);
    setFinishingVote(true);
    setError(null);

    finishVote(roomId, (result) => {
      setFinishingVote(false);
      if (!result.success) {
        setError(result.message || "Failed to finish vote");
        console.error("Vote finish error:", result.message);
      } else {
        console.log("Vote finished successfully");
        // There is no need to set voteFinished manually,
        // as it will be updated automatically through voteResult

        // The final result does not need to be displayed manually here
        // Because voteResult will be updated through WebSocket messages
        // And trigger the corresponding useEffect
      }
    });
  };

  // The processing continues to the result page
  const handleContinueToResults = () => {
    continueNegotiate(() => {
      console.log("Continuing to results page");
      //Display the final result instead of the navigation
      setShowFinalOutcome(true);
      // Hide the negotiation result panel
      setShowNegotiationResults(false);
    });
  };

  // Switch the negotiation result display status
  const toggleNegotiationResults = () => {
    setShowNegotiationResults(!showNegotiationResults);
  };

  // Switch the final result display
  const toggleFinalOutcome = () => {
    setShowFinalOutcome(!showFinalOutcome);
  };

  // Calculate the title and style
  const mainHeading = formSuccess
    ? "FORM GOVERNMENT SUCCESS"
    : "FORM GOVERNMENT FAIL";
  const headingColor = formSuccess ? "success.main" : "error.main";

  // The subtitle varies with success or failure
  const subHeading = formSuccess
    ? "Thank you for your participation. The coalition is now in place."
    : "Unfortunately, the coalition failed to form.";

  // Select the picture and alt text based on the winner
  const isEst = winner === "ESTABLISHMENT";
  const imageSrc = isEst ? scaleImg : radicalImg;
  const imageAlt = isEst
    ? "Scale of Justice"
    : "Arrow Indicating Radical Change";

  return (
    <Box sx={{ flex: 1, minHeight: 0, overflow: "hidden", px: "2vmin" }}>
      <Container
        sx={{
          py: "2vmin",
          display: "flex",
          flexDirection: "column",
          height: "100%",
        }}
      >
        {/* ───── header ───── */}
        <Typography
          variant="h4"
          align="center"
          gutterBottom
          sx={{ fontSize: "clamp(1.2rem,3vmin,2rem)" }}
        >
          {showFinalOutcome
            ? "Final Results"
            : "Waiting for Vote"}
        </Typography>

        {error && (
          <Typography
            color="error"
            align="center"
            sx={{ mb: "1.5vmin", fontSize: "clamp(0.7rem,2vmin,0.9rem)" }}
          >
            Error: {error}
          </Typography>
        )}

        {/* ───── Final Results Panel ───── */}
        {showFinalOutcome && (
          <Fade in={showFinalOutcome} timeout={800}>
            <Paper
              elevation={4}
              sx={{
                p: "3vmin",
                mb: "3vmin",
                bgcolor: "#1e1e1e",
                color: "white",
                border: "1px solid #333",
                textAlign: "center",
              }}
            >
              {/* Main heading */}
              <Typography
                variant="h4"
                color={headingColor}
                fontWeight="bold"
                sx={{ mb: 2 }}
              >
                {mainHeading}
              </Typography>

              {/* Subtitle */}
              <Typography
                variant="h6"
                color="text.primary"
                sx={{
                  mb: 3,
                  textShadow: "1px 1px 4px rgba(0,0,0,0.7)",
                }}
              >
                {subHeading}
              </Typography>

              {/* Center image and title */}
              <Box
                sx={{
                  display: "flex",
                  flexDirection: "column",
                  alignItems: "center",
                  gap: 2,
                  mb: 2,
                }}
              >
                <Box
                  component="img"
                  src={imageSrc}
                  alt={imageAlt}
                  sx={{
                    width: 300,
                    height: "auto",
                    borderRadius: "1rem",
                    opacity: 0.6,
                  }}
                />
                <Typography variant="h4" color="primary" fontWeight="bold">
                  {titleText}
                </Typography>
              </Box>

              <Button
                variant="outlined"
                size="small"
                onClick={toggleFinalOutcome}
                sx={{ mt: 2 }}
              >
                Back to Vote Panel
              </Button>
            </Paper>
          </Fade>
        )}

        {/* ───── negotiation panel ───── */}
        {!showFinalOutcome && negotiations.length > 0 && (
          <Paper
            elevation={3}
            sx={{
              p: "2vmin",
              mb: "3vmin",
              bgcolor: "#1e1e1e",
              color: "white",
              border: "1px solid #333",
            }}
          >
            <Box
              sx={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                mb: "1.5vmin",
              }}
            >
              <Typography
                variant="h6"
                sx={{
                  color: "primary.main",
                  fontSize: "clamp(0.9rem,2.4vmin,1.2rem)",
                }}
              >
                Negotiation Results
              </Typography>

              <Button
                variant="outlined"
                onClick={toggleNegotiationResults}
                size="small"
              >
                {showNegotiationResults ? "Hide Details" : "Show Details"}
              </Button>
            </Box>

            {showNegotiationResults && (
              /* canbe roll inside */
              <Box sx={{ maxHeight: "28vh", overflowY: "auto" }}>
                <Box
                  sx={{
                    display: "flex",
                    flexWrap: "wrap",
                    gap: "2vmin",
                  }}
                >
                  {/* agree column */}
                  <Box sx={{ flex: 1, minWidth: 230 }}>
                    <Typography
                      variant="subtitle1"
                      sx={{
                        color: "success.main",
                        fontSize: "clamp(0.8rem,2vmin,1rem)",
                        mb: "1vmin",
                      }}
                    >
                      ✅ AGREED ({agreeList.length})
                    </Typography>
                    <List dense sx={{ p: 0 }}>
                      {agreeList.length ? (
                        agreeList.map((n, i) => (
                          <ListItem
                            key={i}
                            sx={{ py: 0, borderBottom: "1px solid #333" }}
                          >
                            <ListItemText
                              primary={n.roleName}
                              secondary={`Target: ${n.target}`}
                              primaryTypographyProps={{ fontSize: 11 }}
                              secondaryTypographyProps={{
                                fontSize: 10,
                                color: "gray",
                              }}
                            />
                          </ListItem>
                        ))
                      ) : (
                        <ListItem>
                          <ListItemText
                            primary="No teams agreed yet"
                            sx={{ color: "gray" }}
                          />
                        </ListItem>
                      )}
                    </List>
                  </Box>

                  {/* disagree column */}
                  <Box sx={{ flex: 1, minWidth: 230 }}>
                    <Typography
                      variant="subtitle1"
                      sx={{
                        color: "error.main",
                        fontSize: "clamp(0.8rem,2vmin,1rem)",
                        mb: "1vmin",
                      }}
                    >
                      ❌ DISAGREED ({disagreeList.length})
                    </Typography>
                    <List dense sx={{ p: 0 }}>
                      {disagreeList.length ? (
                        disagreeList.map((n, i) => (
                          <ListItem
                            key={i}
                            sx={{ py: 0, borderBottom: "1px solid #333" }}
                          >
                            <ListItemText
                              primary={n.roleName}
                              secondary={`Target: ${n.target}`}
                              primaryTypographyProps={{ fontSize: 11 }}
                              secondaryTypographyProps={{
                                fontSize: 10,
                                color: "gray",
                              }}
                            />
                          </ListItem>
                        ))
                      ) : (
                        <ListItem>
                          <ListItemText
                            primary="No teams disagreed yet"
                            sx={{ color: "gray" }}
                          />
                        </ListItem>
                      )}
                    </List>
                  </Box>
                </Box>

                <Box mt="2vmin" sx={{ textAlign: "center" }}>
                  <Button
                    variant="contained"
                    size="small"
                    color="primary"
                    onClick={handleContinueToResults}
                    sx={{ minWidth: 140 }}
                  >
                    Continue to Final Results
                  </Button>
                </Box>
              </Box>
            )}
          </Paper>
        )}

        {/* ───── card grid ───── */}
        {!showFinalOutcome && (
          <Grid
            container
            spacing={2}
            justifyContent="center"
            sx={{ mb: "3vmin" }}
          >
            {teams.map((team) => {
              const vote = voteMap[team.id];
              const label =
                vote === "ESTABLISHMENT"
                  ? "Establishment"
                  : vote === "RADICAL"
                    ? "Radical Shift"
                    : "Not Voted";
              const color =
                vote === "ESTABLISHMENT"
                  ? "success.main"
                  : vote === "RADICAL"
                    ? "error.main"
                    : "text.secondary";

              return (
                <Grid
                  key={team.id}
                  sx={{
                    width: { xs: "50%", sm: "33.33%", md: "25%", lg: "20%" },
                    px: "1vmin",
                  }}
                >
                  <Card
                    sx={{
                      width: 108,
                      height: 128,
                      mx: "auto",
                      p: 1,
                      bgcolor: "#1e1e1e",
                      borderRadius: "1rem",
                      textAlign: "center",
                      display: "flex",
                      flexDirection: "column",
                      justifyContent: "center",
                    }}
                  >
                    <Avatar
                      src={roleData[team.id]?.img}
                      sx={{ width: 48, height: 48, mx: "auto" }}
                    />

                    <CardContent sx={{ p: 0.2, mt: 0.5 }}>
                      <Typography
                        variant="caption"
                        color="white"
                        sx={{
                          fontSize: 9,
                          lineHeight: 1.15,
                          whiteSpace: "normal",
                          wordBreak: "break-word",
                        }}
                      >
                        {team.name}
                      </Typography>

                      <Typography
                        variant="caption"
                        sx={{
                          mt: 0.3,
                          fontSize: 8,
                          display: "block",
                          color,
                        }}
                      >
                        {label}
                      </Typography>
                    </CardContent>
                  </Card>
                </Grid>
              );
            })}
          </Grid>
        )}

        {/* ───── summary panel - Updated with improved messaging ───── */}
        {!showFinalOutcome && allVoted && (
          <Box
            sx={{
              p: "2vmin",
              bgcolor: "#1e1e1e",
              borderRadius: 2,
              textAlign: "center",
              fontSize: "clamp(0.7rem,1.8vmin,1rem)",
              mb: "2vmin",
            }}
          >
            <Typography variant="h6" sx={{ fontSize: "1em", mb: "1vmin" }}>
              Voting Summary
            </Typography>

            {voteResult && (
              <>
                <Typography>
                  Establishment Votes: {voteResult.supportiveTotal}
                </Typography>
                <Typography sx={{ mb: "1vmin" }}>
                  Radical Votes: {voteResult.unsupportiveTotal}
                </Typography>
                <Typography
                  sx={{
                    color: voteResult.needNegotiation
                      ? "warning.main"
                      : "success.main",
                  }}
                >
                  {voteResult.needNegotiation
                    ? `Negotiation Required (Target: ${voteResult.firstNegotiateTarget})`
                    : "No Negotiation Needed - Coalition Formed Successfully"}
                </Typography>

                {/* Show more detailed information about negotiation status */}
                {voteFinished && (
                  <Box
                    sx={{
                      mt: 2,
                      p: 1,
                      bgcolor: "rgba(0,0,0,0.2)",
                      borderRadius: 1,
                    }}
                  >
                    <Typography variant="body2" sx={{ fontWeight: "medium" }}>
                      {voteResult.needNegotiation
                        ? "Students should now proceed to negotiations. The target role has been notified."
                        : "No negotiations needed. Students can view the final outcome directly."}
                    </Typography>
                  </Box>
                )}

                {/* Button to view final results if vote is finished and no negotiation needed */}
                {voteResult.needNegotiation === false && voteFinished && (
                  <Button
                    variant="contained"
                    color="primary"
                    onClick={() => setShowFinalOutcome(true)}
                    sx={{ mt: 2 }}
                  >
                    View Final Results
                  </Button>
                )}
              </>
            )}
          </Box>
        )}

        {/* ───── bottom controls ───── */}
        {!showFinalOutcome && (
          <Box sx={{ textAlign: "center", mb: "2vmin" }}>
            <Button
              variant="contained"
              // Disable if not all voted, processing, or already finished
              disabled={!allVoted || finishingVote || voteFinished}
              onClick={handleFinish}
              startIcon={
                finishingVote ? (
                  <CircularProgress size={18} color="inherit" />
                ) : null
              }
              sx={{
                px: "3vmin",
                py: "0.8vmin",
                fontSize: "clamp(0.7rem,2vmin,1rem)",
                // Change button style if vote is finished
                ...(voteFinished && {
                  bgcolor: "success.dark",
                  "&.Mui-disabled": {
                    bgcolor: "success.dark",
                    color: "white",
                    opacity: 0.7,
                  },
                }),
              }}
            >
              {finishingVote
                ? "Processing…"
                : voteFinished
                  ? "Vote Completed ✓"
                  : "Finish Vote"}
            </Button>

            <Typography
              variant="caption"
              sx={{
                display: "block",
                mt: "1vmin",
                color: "text.secondary",
              }}
            >
              {!allVoted
                ? "Waiting for all teams to vote…"
                : finishingVote
                  ? "Sending vote results to server..."
                  : voteFinished
                    ? voteResult?.needNegotiation
                      ? "Vote completed. Negotiations required."
                      : "Vote completed. Coalition formed successfully."
                    : "All teams have voted, you may finish."}
            </Typography>

            {/* Show notification if vote finished and negotiations required */}
            {voteFinished && voteResult?.needNegotiation && (
              <Typography
                variant="body2"
                sx={{
                  mt: 2,
                  p: 1.5,
                  borderRadius: 1,
                  bgcolor: "warning.dark",
                  color: "warning.contrastText",
                  maxWidth: "500px",
                  mx: "auto",
                }}
              >
                The negotiation target is:{" "}
                <b>{voteResult.firstNegotiateTarget}</b>
                <br />
                Students will now engage in negotiations to form a coalition.
              </Typography>
            )}

            {/* Button to view final results if vote is finished, no negotiation required, and results not shown */}
            {voteFinished &&
              !voteResult?.needNegotiation &&
              !showFinalOutcome && (
                <Button
                  variant="contained"
                  color="primary"
                  onClick={() => setShowFinalOutcome(true)}
                  sx={{ mt: 2, display: "block", mx: "auto" }}
                >
                  View Final Results
                </Button>
              )}
          </Box>
        )}
      </Container>
    </Box>
  );
}
