// src/pages/TestAgreementStatusPage.jsx
import React from "react";
import { useSelector } from "react-redux";
import { Box, Typography, List, ListItem, ListItemText, Button } from "@mui/material";
import { useNavigate } from "react-router-dom";
import useStompClient from "../hooks/useStompClient";

const TestAgreementStatusPage = () => {
  const navigate = useNavigate();
  const { continueNegotiate } = useStompClient();
  const negotiations = useSelector((state) => state.negotiation.negotiations || []);

  const agreeList = negotiations.filter((n) => n.agree);
  const disagreeList = negotiations.filter((n) => !n.agree);

  const handleContinue = () => {
    continueNegotiate(() => {
      // Navigate after STOMP replies that the status is OK
      navigate("/agreement-result");
    });
  };

  return (
    <Box p={4}>
      <Typography variant="h4" gutterBottom>✅ AGREED</Typography>
      <List>
        {agreeList.map((n, i) => (
          <ListItem key={i}><ListItemText primary={n.roleName} /></ListItem>
        ))}
      </List>

      <Typography variant="h4" gutterBottom sx={{ mt: 4 }}>❌ DISAGREED</Typography>
      <List>
        {disagreeList.map((n, i) => (
          <ListItem key={i}><ListItemText primary={n.roleName} /></ListItem>
        ))}
      </List>

      <Box mt={4}>
        <Button variant="contained" color="primary" onClick={handleContinue}>
          Continue to Results
        </Button>
      </Box>
    </Box>
  );
};

export default TestAgreementStatusPage;
