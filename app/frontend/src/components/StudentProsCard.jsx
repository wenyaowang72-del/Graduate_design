import React, { useState } from "react";
import {
  Accordion,
  AccordionSummary,
  AccordionDetails,
  Typography,
  IconButton,
  TextField,
  Button,
  Box,
  Divider,
} from "@mui/material";
import AddCircleOutlineIcon from "@mui/icons-material/AddCircleOutline";
import DeleteIcon from "@mui/icons-material/Delete";
import useStompClient from "../hooks/useStompClient";
import { useSelector } from "react-redux";
import Snackbar from "@mui/material/Snackbar";
import MuiAlert from "@mui/material/Alert";
import { useMemo } from "react";



const StudentProsCard = ({ title, support }) => {
  const [expanded, setExpanded] = useState(false);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [newDescription, setNewDescription] = useState("");

  const { addArgument, deleteArgument } = useStompClient();

  const {
    username,
    roleName: myRole,
    roomId,
  } = useSelector((state) => state.userState);

  const rawArguments = useSelector(
    (state) =>
      state.roundState?.actions?.[state.roundState?.currentTurn]?.arguments ||
      [],
  );

  const allArguments = Array.isArray(rawArguments) ? rawArguments : [];
  const myArguments = allArguments.filter((arg) => arg.support === support);
  const validCount = useMemo(() => {
  return myArguments.filter(arg => arg.valid).length;
}, [myArguments]);


  const toggleExpanded = () => setExpanded((prev) => !prev);


  const currentTurn = useSelector((state) => state.roundState.currentTurn);
  const currentAction = useSelector(
    (state) => state.roundState.actions?.[currentTurn]
  );
  const actionNotSet = !currentAction?.actionDescription?.trim();
  const [errorOpen, setErrorOpen] = useState(false);
  const [errorMessage, setErrorMessage] = useState("");

  const showError = (msg) => {
    setErrorMessage(msg);
    setErrorOpen(true);
  };
  const hasAction = !!currentAction?.actionDescription?.trim();
  
  

  const handleAddArgument = () => {
    if (!newDescription.trim()) return;

    if (actionNotSet) {
      showError("❌ Please add action before adding an argument.");
      return;
    }
    addArgument(newDescription.trim(), support);
    setNewDescription("");
  };

  const handleDeleteArgument = (description) => {
    deleteArgument({
      roomId,
      roleName: myRole,
      description,
      senderRole: myRole,
      senderUser: username,
    });
  };

  const canAdd = true;

  return (
    <Accordion
      expanded={expanded}
      onChange={toggleExpanded}
      className="relative rounded-2xl bg-foreground px-8 py-4"
      elevation={0}
    >
      <AccordionSummary
        expandIcon={null}
        aria-controls="panel-content"
        id="panel-header"
        sx={{ cursor: "pointer", padding: 0 }}
      >
        <Box
          sx={{
            display: "flex",
            justifyContent: "space-between",
            width: "100%",
          }}
        >
        <Box display="flex" alignItems="center" justifyContent="space-between" width="100%">
          <Box display="flex" alignItems="center" gap={1}>
            <Typography color="text.tertiary" variant="h6" className="font-bold">
              {title}
            </Typography>
            <Typography variant="body1" color="primary" fontWeight="bold">
              +{validCount}
            </Typography>
          </Box>
        </Box>
        </Box>
      </AccordionSummary>

      {canAdd && hasAction && (
      <IconButton
        className="absolute top-4 right-4"
        onClick={(e) => {
          e.stopPropagation();
          setDialogOpen(true);
        }}
      >
        <AddCircleOutlineIcon color="primary" />
      </IconButton>
    )}


<AccordionDetails className="max-h-64 overflow-y-auto">
  {!currentAction?.actionDescription?.trim() ? (
    <Typography variant="body2" color="textSecondary">
      ❗️Only available after describing your action.
    </Typography>
  ) : myArguments.length === 0 ? (
    <Typography variant="body2" color="textSecondary">
      No arguments added yet.
    </Typography>
  ) : (
    myArguments.map((arg, index) => {
      const isMyArgument =
        arg.senderUser === username || arg.senderUser?.name === username;

      return (
        <Box
          key={index}
          mb={1}
          sx={{
            backgroundColor: arg.valid ? "green" : "inherit",
            borderRadius: "0.5rem",
            padding: "0.5rem",
          }}
        >
          <Box display="flex" alignItems="center" justifyContent="space-between">
            <Box>
              <Typography
                variant="body1"
                sx={{
                  overflowWrap: "anywhere",
                  wordBreak: "break-word",
                  whiteSpace: "pre-wrap",
                }}
              >
                {arg.description}
              </Typography>
              <Typography variant="caption" color="textSecondary">
                by{" "}
                <strong>{arg.senderUser?.name || arg.senderUser || "?"}</strong>{" "}
                from <em>{arg.senderRole?.roleName || arg.senderRole || "?"}</em>
              </Typography>
            </Box>
            {isMyArgument && !arg.valid && (
              <IconButton
                size="small"
                onClick={() => handleDeleteArgument(arg.description)}
              >
                <DeleteIcon fontSize="small" className="fill-error" />
              </IconButton>
            )}
          </Box>
          <Divider sx={{ my: 1 }} />
        </Box>
      );
    })
  )}
</AccordionDetails>

      {dialogOpen && hasAction && (
        <Box mt={2} display="flex" gap={1}>
          <TextField
            fullWidth
            label="Enter new argument"
            variant="outlined"
            size="small"
            value={newDescription}
            onChange={(e) => setNewDescription(e.target.value)}
          />
          <Button
            variant="contained"
            color="primary"
            onClick={handleAddArgument}
            disabled={!newDescription.trim()}
          >
            Add
          </Button>
        </Box>
      )}

      <Snackbar
        open={errorOpen}
        autoHideDuration={5000}
        onClose={() => setErrorOpen(false)}
        anchorOrigin={{ vertical: "top", horizontal: "center" }}
      >
        <MuiAlert
          elevation={6}
          variant="filled"
          onClose={() => setErrorOpen(false)}
          severity="error"
        >
          {errorMessage}
        </MuiAlert>
      </Snackbar>
    </Accordion>
    
  );
};

export default StudentProsCard;
