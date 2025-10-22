// ElectionResultPage.jsx
import React, { useEffect, useState } from "react";
import {
  Typography,
  Grid,
  Card,
  CardContent,
  Button,
  useTheme,
  Box,
  Modal,
  Divider,
  IconButton,
  Avatar,
} from "@mui/material";
import CloseIcon from "@mui/icons-material/Close";
import CalculateIcon from "@mui/icons-material/Calculate";
import { useSelector } from "react-redux";
import { useNavigate } from "react-router-dom";
import useStompClient from "../hooks/useStompClient";

// ---------- static assets ----------
import hofstadtImg from "../assets/hofstadt-network.png";
import dutchGovImg from "../assets/dutch-government.png";
import saudiImg from "../assets/saudi-arabia.png";
import newThuleImg from "../assets/new-thule.png";
import geertImg from "../assets/geert-wilders.png";
import emergencyImg from "../assets/dutch-emergency-services.png";
import russiaImg from "../assets/russia.png";

const roleImages = {
  HofstadtNetwork: hofstadtImg,
  DutchGovernment: dutchGovImg,
  SaudiArabia: saudiImg,
  NewThule: newThuleImg,
  GeertWilders: geertImg,
  DutchEmergencyServices: emergencyImg,
  Russia: russiaImg,
  /** full-name fallbacks */
  "Hofstad Network": hofstadtImg,
  "The Dutch Coalition Government": dutchGovImg,
  "Saudi Arabia": saudiImg,
  "New Thule": newThuleImg,
  "Geert Wilders": geertImg,
  "The Dutch Emergency Services": emergencyImg,
};

// ---------- vote-break-down modal ----------
const VoteCalculationModal = ({
  open,
  handleClose,
  faction,
  votes,
  roles,
}) => {
  const theme = useTheme();
  const isEstablishment = faction === "establishment";

  return (
    <Modal open={open} onClose={handleClose}>
      <Box
        sx={{
          position: "absolute",
          top: "50%",
          left: "50%",
          transform: "translate(-50%,-50%)",
          width: "80%",
          maxWidth: 400,
          bgcolor: "background.paper",
          border: `2px solid ${
            isEstablishment ? theme.palette.primary.main : theme.palette.error.main
          }`,
          borderRadius: 3,
          boxShadow: 24,
          p: 3,
        }}
      >
        {/* header */}
        <Box sx={{ display: "flex", justifyContent: "space-between", mb: 2 }}>
          <Typography variant="h6" fontWeight="bold">
            {isEstablishment ? "Establishment Votes" : "Radical Votes"}
          </Typography>
          <IconButton size="small" onClick={handleClose}>
            <CloseIcon />
          </IconButton>
        </Box>

        <Divider sx={{ mb: 2 }} />

        {/* vote list */}
        {Object.keys(roles).length ? (
          <Box sx={{ mb: 2 }}>
            {Object.entries(roles).map(([role, count], i, arr) => (
              <Box
                key={role}
                sx={{
                  display: "flex",
                  alignItems: "center",
                  pb: i < arr.length - 1 ? 1.5 : 0,
                  mb: i < arr.length - 1 ? 1.5 : 0,
                  borderBottom:
                    i < arr.length - 1 ? `1px solid ${theme.palette.divider}` : "none",
                }}
              >
                <Avatar
                  src={roleImages[role] || ""}
                  alt={role}
                  sx={{ width: 32, height: 32, mr: 1.5 }}
                />
                <Typography sx={{ flexGrow: 1 }} variant="body2">
                  {role}
                </Typography>
                <Typography fontWeight="bold">{count}</Typography>
              </Box>
            ))}
          </Box>
        ) : (
          <Typography align="center" color="text.secondary" sx={{ mb: 2 }}>
            No votes for this faction
          </Typography>
        )}

        <Divider sx={{ mb: 2 }} />

        {/* total */}
        <Box
          sx={{
            display: "flex",
            justifyContent: "space-between",
            bgcolor: "background.default",
            p: 1.5,
            borderRadius: 1,
          }}
        >
          <Typography fontWeight="bold">Total Votes:</Typography>
          <Typography
            variant="h6"
            fontWeight="bold"
            color={isEstablishment ? "primary.main" : "error.main"}
          >
            {votes}
          </Typography>
        </Box>
      </Box>
    </Modal>
  );
};

// ---------- small block for each faction ----------
const FactionBlock = ({ faction, votes, roles, isWinner = false }) => {
  const theme = useTheme();
  const isEstablishment = faction === "establishment";
  const [open, setOpen] = useState(false);

  return (
    <>
      <Card
        sx={{
          width: "100%",
          maxWidth: 320,
          bgcolor: "background.paper",
          border: isWinner
            ? `2px solid ${
                isEstablishment ? theme.palette.primary.main : theme.palette.error.main
              }`
            : "2px solid transparent",
        }}
      >
        <CardContent>
          <Typography variant="h5" fontWeight="bold" textAlign="center" mb={2}>
            {isEstablishment ? "Current Political Establishment" : "Radical Shift"}
          </Typography>

          <Grid container spacing={1} justifyContent="center">
            {Object.keys(roles).map((role) => (
              <Grid key={role} size={4} sx={{ display: "flex", justifyContent: "center" }}>
                <Avatar src={roleImages[role] || ""} alt={role} sx={{ width: 40, height: 40 }} />
              </Grid>
            ))}
          </Grid>

          <Box mt={3} display="flex" alignItems="center" justifyContent="space-between">
            <Typography
              variant="h6"
              sx={{ bgcolor: "background.default", p: 1, borderRadius: 1, flexGrow: 1 }}
            >
              Total Votes: {votes}
            </Typography>
            <IconButton
              size="small"
              onClick={() => setOpen(true)}
              sx={{
                ml: 1,
                bgcolor: `${isEstablishment ? theme.palette.primary.main : theme.palette.error.main
                  }20`,
                "&:hover": {
                  bgcolor: `${isEstablishment ? theme.palette.primary.main : theme.palette.error.main
                    }40`,
                },
              }}
            >
              <CalculateIcon fontSize="small" />
            </IconButton>
          </Box>
        </CardContent>
      </Card>

      <VoteCalculationModal
        open={open}
        handleClose={() => setOpen(false)}
        faction={faction}
        votes={votes}
        roles={roles}
      />
    </>
  );
};

// ---------- main page ----------
const ElectionResultPage = () => {
  const navigate = useNavigate();
  const theme = useTheme();
  const { result } = useSelector((s) => s.voteState);
  const roomId = useSelector((s) => s.userState.roomId);
  const { isConnected, subscribeToVoteTopic } = useStompClient();

  const [isLoading, setIsLoading] = useState(true);

  /* helper numbers */
  const supportive = result?.supportive ?? {};
  const unSupportive = result?.unSupportive ?? {};
  const supportTotal = result?.supportiveTotal ?? Object.values(supportive).reduce((a, b) => a + b, 0);
  const unSupportTotal =
    result?.unsupportiveTotal ?? Object.values(unSupportive).reduce((a, b) => a + b, 0);

  let winner = "tie";
  if (supportTotal > unSupportTotal) winner = "establishment";
  if (unSupportTotal > supportTotal) winner = "radical";

  const hasVotingData = Boolean(
    result && (Object.keys(supportive).length || Object.keys(unSupportive).length),
  );

  /* subscribe for updates */
  useEffect(() => {
    if (!roomId || !isConnected) return;
    const unsub = subscribeToVoteTopic(roomId);

    const t = setTimeout(() => setIsLoading(false), 3000);
    return () => {
      unsub();
      clearTimeout(t);
    };
  }, [roomId, isConnected, subscribeToVoteTopic]);

  /* stop loader as soon as we have data */
  useEffect(() => {
    if (result) setIsLoading(false);
  }, [result]);

  /* automatic redirect when no negotiation required */
  useEffect(() => {
    if (result?.needNegotiation === false) navigate("/out-come");
  }, [result, navigate]);

  // ---------- loading / waiting ----------
  if (isLoading || !hasVotingData) {
    return (
      <Box
        flex={1}
        minHeight={0}
        display="flex"
        flexDirection="column"
        justifyContent="center"
        alignItems="center"
        px={4}
      >
        <Typography variant="h5">Waiting for voting results…</Typography>
        <Typography variant="body2" color="text.secondary">
          {isLoading ? "Loading results, please wait…" : "Results will appear soon."}
        </Typography>
      </Box>
    );
  }

  // ---------- results ----------
  return (
    <Box flex={1} minHeight={0} py={6} px={4} display="flex" flexDirection="column" gap={6}>
      <Typography variant="h4" fontWeight="bold" textAlign="center">
        Election Result
      </Typography>

      <Box display="flex" gap={6} flexWrap="nowrap" justifyContent="center">
        <FactionBlock
          faction="establishment"
          votes={supportTotal}
          roles={supportive}
          isWinner={winner === "establishment"}
        />
        <FactionBlock
          faction="radical"
          votes={unSupportTotal}
          roles={unSupportive}
          isWinner={winner === "radical"}
        />
      </Box>

      {result.needNegotiation && (
        <Box
          mt={2}
          p={3}
          borderRadius={2}
          textAlign="center"
          bgcolor={theme.palette.error.main}
          color="#fff"
        >
          <Typography variant="subtitle1" fontWeight="bold">
            Votes below 10! Negotiation is required.
          </Typography>
          <Typography variant="h6" fontWeight="bold">
            First negotiation target: {result.firstNegotiateTarget}
          </Typography>
        </Box>
      )}

      <Button
        variant="contained"
        color="primary"
        disabled={!result.needNegotiation}
        onClick={() => navigate("/second-voting")}
        sx={{
          alignSelf: "center",
          px: 4,
          py: 1,
          fontWeight: "bold",
          "&:hover": {
            transform: "scale(1.05)",
            boxShadow: "0 4px 12px rgba(255,255,0,.4)",
          },
        }}
      >
        {result.needNegotiation ? "Proceed to Negotiations" : "Voting Complete"}
      </Button>
    </Box>
  );
};

export default ElectionResultPage;
