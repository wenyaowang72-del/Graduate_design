import React, { useState } from "react";
import {
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  DialogContentText,
  TextField,
  Typography,
  IconButton,
} from "@mui/material";
import { useSelector } from "react-redux";
import AddCircleOutlineIcon from "@mui/icons-material/AddCircleOutline";
import useStompClient from "../hooks/useStompClient";

const ActionsAccordion = ({ currentTurnRoleName }) => {
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isConfirmDialogOpen, setIsConfirmDialogOpen] = useState(false);
  const [actionText, setActionText] = useState("");

  // Get current user from Redux
  const username = useSelector((state) => state.userState.username);
  const roomId = useSelector((state) => state.userState.roomId);
  const roleName = useSelector(
    (state) =>
      state.rolesState.roles.find((role) =>
        role.members.some((member) => member && member.username === username),
      )?.roleName,
  );

  const roles = useSelector((state) => state.rolesState.roles);
  const currentAction = useSelector(
    (state) => state.roundState.actions[state.roundState.currentTurn],
  );

  console.log("currentAction:", currentAction);

  // Stomp client hook
  const { updateAction } = useStompClient();

  // Find current user's role
  const userRole = roles.find((role) =>
    role.members.some((member) => member && member.username === username),
  );

  // Check if current user is in slot 0 (team leader)
  const isTeamLeader =
    userRole &&
    userRole.members[0] &&
    userRole.members[0].username === username;

  // Handle add action
  const handleAddAction = () => {
    // Only allow team leader to add actions
    if (!isTeamLeader) return;

    setActionText("");
    setIsModalOpen(true);
  };

  const handleShowConfirmation = () => {
    if (actionText.trim() === "") return;
    setIsConfirmDialogOpen(true);
  };

  const handleSaveAction = () => {
    const actionDto = {
      actionDescription: actionText,
    };
    updateAction(roomId, actionDto);

    // Close both dialogs
    setIsConfirmDialogOpen(false);
    setIsModalOpen(false);
    setActionText("");
  };

  return (
    <>
      <div className="flex flex-col rounded-2xl bg-foreground px-8 py-4">
        <div className="flex w-full flex-row items-center">
          <Typography
            color="text.tertiary"
            variant="h6"
            className="w-full font-bold"
          >
            Action
          </Typography>

          {!currentAction?.actionDescription &&
            (currentTurnRoleName === roleName ? (
              isTeamLeader ? (
                <IconButton
                  size="small"
                  color="primary"
                  onClick={handleAddAction}
                >
                  <AddCircleOutlineIcon color="primary" />
                </IconButton>
              ) : (
                <Typography color="text.tertiary">
                  Waiting for your team leader to add action
                </Typography>
              )
            ) : (
              <Typography color="text.tertiary">
                Waiting for {currentTurnRoleName} to do action...
              </Typography>
            ))}
        </div>

        {currentAction && (
          <div className="max-h-[15vh] w-full overflow-auto break-words">
            <Typography
              className="w-full whitespace-pre-line"
              color="text.tertiary"
            >
              {currentAction.actionDescription}
            </Typography>
          </div>
        )}
      </div>

      {/* Action add dialog - only for team leaders */}
      <Dialog
        open={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        fullWidth
        maxWidth="sm"
        onClick={(e) => e.stopPropagation()}
      >
        <DialogTitle color="text.secondary">Add New Action</DialogTitle>
        <DialogContent className="p-4">
          <TextField
            autoFocus
            multiline
            rows={4}
            label="Action Content"
            type="text"
            fullWidth
            value={actionText}
            onChange={(e) => setActionText(e.target.value)}
            variant="outlined"
          />
        </DialogContent>
        <DialogActions className="p-3">
          <Button onClick={() => setIsModalOpen(false)}>Cancel</Button>
          <Button onClick={handleShowConfirmation} variant="contained">
            Add
          </Button>
        </DialogActions>
      </Dialog>

      {/* Confirmation dialog with improved contrast */}
      <Dialog
        open={isConfirmDialogOpen}
        onClose={() => setIsConfirmDialogOpen(false)}
        maxWidth="sm"
        fullWidth
        className="p-2"
      >
        <DialogTitle>Important Notice</DialogTitle>
        <DialogContent>
          <DialogContentText>
            Please note that once an action is submitted, it cannot be modified.
            <br />
            <br />
            Are you sure you want to add this action?
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setIsConfirmDialogOpen(false)}>Cancel</Button>
          <Button onClick={handleSaveAction} variant="contained">
            Confirm
          </Button>
        </DialogActions>
      </Dialog>
    </>
  );
};

export default ActionsAccordion;
