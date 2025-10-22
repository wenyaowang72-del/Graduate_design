import React from "react";
import { Box, Typography, Button, Avatar } from "@mui/material";
import { useNavigate } from "react-router-dom";
import { useSelector } from "react-redux";
import { useEffect } from "react";
import useStompClient from "../hooks/useStompClient";

// Import avatar image resources
import geertImg from "../assets/geert-wilders.png";
import russiaImg from "../assets/russia.png";
import saudiImg from "../assets/saudi-arabia.png";
import newThuleImg from "../assets/new-thule.png";
import hofstadImg from "../assets/hofstadt-network.png";
import netherlandsImg from "../assets/dutch-government.png";
import policeImg from "../assets/dutch-emergency-services.png";

// Map roleName to the image
const roleImageMap = {
  "Geert Wilders": geertImg,
  "Russia": russiaImg,
  "Saudi Arabia": saudiImg,
  "New Thule": newThuleImg,
  "Hofstad Network": hofstadImg,
  "The Dutch Coalition Government": netherlandsImg,
  "The Dutch Emergency Services": policeImg,
};


const AgreementResultPage = () => {
  const navigate = useNavigate();

  // Obtain the negotiated voting results from Redux
  const result = useSelector((state) => state.negotiation?.negotiationResult);

  const intends = result?.intends || {};
  const totalVotes = Object.keys(intends).length;
  const { syncSubscriptionAndData } = useStompClient();

// ✅ 初始挂载时监听 STOMP 消息
useEffect(() => {
  const unsubscribe = syncSubscriptionAndData?.();
  return () => {
    if (unsubscribe) unsubscribe();
  };
}, [syncSubscriptionAndData]);


  // ✅ Obtain the negotiated voting results from Redux
  if (!result || totalVotes < 2) {
    return (
      <div className="min-h-screen bg-background text-text flex flex-col items-center justify-center gap-6 py-20">
        <Typography variant="h4" className="text-white font-semibold">
          Waiting for other teams to finish voting...
        </Typography>
        <Typography variant="body1" className="text-gray-400">
          The results will appear once all team leaders have voted.
        </Typography>
      </div>
    );
  }

  const agreeList = Object.entries(result?.intends || {})
    .filter(([_, agree]) => agree)
    .map(([roleName]) => roleName);

  const disagreeList = Object.entries(result?.intends || {})
    .filter(([_, agree]) => !agree)
    .map(([roleName]) => roleName);

  return (
    <section className="flex h-full w-full rounded-4xl border border-border p-8 relative justify-center">
      <Box
        sx={{
          backgroundColor: "rgba(255, 255, 255, 0.05)",
          borderRadius: "1rem",
          padding: "2rem",
          width: "100%",
          maxWidth: "1000px",
        }}
      >
        {/* Title */}
        <Typography
          variant="h4"
          align="center"
          color="text.primary"
          fontFamily="cursive"
          sx={{ textShadow: "2px 2px 6px black", mb: 4 }}
        >
          Current Political Establishment
        </Typography>

        {/* AGREE area */}
        <Box
          display="flex"
          justifyContent="space-between"
          alignItems="center"
          borderBottom="2px solid rgba(255,255,255,0.2)"
          pb={2}
        >
          <Box>
            <Typography
              variant="h6"
              color="error"
              sx={{ fontWeight: "bold", mb: 1 }}
            >
              AGREE
            </Typography>
            <Box display="flex" gap={2}>
              {agreeList.map((name, i) => (
                <Avatar
                  key={i}
                  alt={name}
                  src={roleImageMap[name] || ""}
                  sx={{ width: 64, height: 64 }}
                />
              ))}
            </Box>
          </Box>

          <Button
            variant="contained"
            color="error"
            startIcon={<span>📣</span>}
            sx={{
              fontWeight: "bold",
              px: 4,
              py: 1.5,
              borderRadius: "1rem",
            }}
          >
            {agreeList.length} AGREEMENTS
          </Button>
        </Box>

        {/* DISAGREE Area */}
        <Box
          display="flex"
          justifyContent="space-between"
          alignItems="center"
          mt={4}
        >
          <Box>
            <Typography
              variant="h6"
              color="error"
              sx={{ fontWeight: "bold", mb: 1 }}
            >
              DISAGREE
            </Typography>
            <Box display="flex" gap={2}>
              {disagreeList.map((name, i) => (
                <Avatar
                  key={i}
                  alt={name}
                  src={roleImageMap[name] || ""}
                  sx={{ width: 64, height: 64 }}
                />
              ))}
            </Box>
          </Box>

          <Button
            variant="contained"
            color="error"
            startIcon={<span>🚫</span>}
            sx={{
              fontWeight: "bold",
              px: 4,
              py: 1.5,
              borderRadius: "1rem",
            }}
          >
            {disagreeList.length} DISAGREEMENTS
          </Button>
        </Box>
      </Box>

      {/* CONTINUE Button */}
      <Box
        sx={{
          position: "absolute",
          bottom: 32,
          right: 32,
        }}
      >
        <Button
          variant="contained"
          color="primary"
          size="large"
          onClick={() => navigate("/out-come")}
          sx={{
            px: 4,
            py: 1.5,
            fontSize: "1rem",
            fontWeight: "bold",
            textTransform: "uppercase",
          }}
        >
          CONTINUE
        </Button>
      </Box>
    </section>
  );
};

export default AgreementResultPage;
