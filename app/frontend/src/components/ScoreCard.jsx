// ScoreCard.jsx
import React from "react";
import { Card, CardContent, Avatar, Typography, Box } from "@mui/material";
import SentimentSatisfiedAltIcon from "@mui/icons-material/SentimentSatisfiedAlt";
import SentimentDissatisfiedIcon from "@mui/icons-material/SentimentDissatisfied";

// ScoreCard displays the role name, avatar, number of smiles, number of sads, and computes the score (smiles − sads)
const ScoreCard = ({ roleName, roleImageSrc, smileyCount, sadCount }) => {
  const score = (smileyCount || 0) - (sadCount || 0);

  return (
    <Card
      sx={{
        width: "14rem", // fixed width
        height: "16rem", // fixed height
        padding: 2,
        background: "linear-gradient(to bottom, rgba(255,255,255,0.1), #282923)",
        borderRadius: "1rem",
        boxShadow: "0px 4px 4px rgba(0, 0, 0, 0.25)",
        transition: "transform 0.3s ease",
        "&:hover": { transform: "scale(1.05)" },
        position: "relative" // container set to relative positioning for internal absolute positioning
      }}
    >
      <CardContent
        sx={{
          position: "relative",
          height: "100%",
          padding: 2,
          display: "flex",
          flexDirection: "column",
          alignItems: "center",
        }}
      >
        {/* Top section: avatar and role name */}
        <Avatar
          src={roleImageSrc}
          alt={roleName}
          sx={{ width: 64, height: 64, marginBottom: 1 }}
        />
        <Typography
          variant="subtitle1"
          sx={{
            fontWeight: "bold",
            marginBottom: 1,
            whiteSpace: "normal",
            wordBreak: "break-word",
            textAlign: "center",
          }}
        >
          {roleName}
        </Typography>

        {/* Bottom section: positioned at a fixed distance from the bottom of the card */}
        <Box
          sx={{
            position: "absolute",
            bottom: "0.2rem", // distance from the bottom; adjust as needed
            left: 0,
            width: "100%",
            textAlign: "center",
          }}
        >
          <Box
            sx={{
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              gap: 1,
              marginBottom: 1,
            }}
          >
            {/* Smile icon and count */}
            <Box sx={{ display: "flex", alignItems: "center" }}>
              <SentimentSatisfiedAltIcon sx={{ color: "green" }} />
              <Typography variant="body1" sx={{ marginLeft: 0.5 }}>
                {smileyCount}
              </Typography>
            </Box>
            {/* Sad icon and count */}
            <Box sx={{ display: "flex", alignItems: "center" }}>
              <SentimentDissatisfiedIcon sx={{ color: "red" }} />
              <Typography variant="body1" sx={{ marginLeft: 0.5 }}>
                {sadCount}
              </Typography>
            </Box>
          </Box>
          <Typography variant="h6" sx={{ fontWeight: "bold" }}>
            score: {score}
          </Typography>
        </Box>
      </CardContent>
    </Card>
  );
};

export default ScoreCard;
