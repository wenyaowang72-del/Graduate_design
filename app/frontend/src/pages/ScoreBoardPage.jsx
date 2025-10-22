// ScoreBoardPage.jsx
import React from "react";
import { useSelector } from "react-redux";
import Box from "@mui/material/Box";
import Typography from "@mui/material/Typography";
import Grid from "@mui/material/Grid";
import ScoreCard from "../components/ScoreCard";
import { useNavigate } from "react-router-dom";
import Button from "@mui/material/Button";

const ScoreBoardPage = () => {
  // Retrieve role data from Redux, using state.rolesState (not state.roles)
  const rolesState = useSelector((state) => state.rolesState) || { roles: [] };
  const { roles } = rolesState;

  // Get up to 7 roles to display (if fewer than 7 exist, fewer will show)
  const displayedRoles = roles.slice(0, 7);

  // Split into two rows: first displays 4 roles, second displays the remaining roles
  const firstRowRoles = displayedRoles.slice(0, 4);
  const secondRowRoles = displayedRoles.slice(4);

  const navigate = useNavigate();

  return (
    <Box
      sx={{
        height: "85vh",       
        overflow: "hidden",
        backgroundColor: "background.default", // use theme background color
        padding: 4,
      }}
    >
      {/* <Typography
        variant="h4"
        align="center"
        sx={{ color: "primary.main", mb: 4 }}
      >
        SCORE BOARD
      </Typography> */}

      {/* First row: 4 cards */}
      <Grid container spacing={4} justifyContent="center">
        {firstRowRoles.map((role, index) => (
          <Grid key={index} item xs={12} sm={6} md={3}>
            <ScoreCard
              roleName={role.roleName}
              roleImageSrc={role.roleImageSrc}
              smileyCount={role.smileyCount || 0}
              sadCount={role.sadCount || 0}
            />
          </Grid>
        ))}
      </Grid>

      {/* Second row: 3 cards */}
      <Grid container spacing={4} justifyContent="center" sx={{ mt: 4 }}>
        {secondRowRoles.map((role, index) => (
          <Grid key={index} item xs={12} sm={6} md={4}>
            <ScoreCard
              roleName={role.roleName}
              roleImageSrc={role.roleImageSrc}
              smileyCount={role.smileyCount || 0}
              sadCount={role.sadCount || 0}
            />
          </Grid>
        ))}
      </Grid>

      {/* Navigation button */}
      <Box sx={{ textAlign: "center", mt: 6 }}>
        <Button
          variant="contained"
          color="primary"
          size="large"
          onClick={() => navigate("/voting")}
        >
          Go to Voting
        </Button>
      </Box>
    </Box>
  );
};

export default ScoreBoardPage;
