import React, { useState, useEffect, useMemo } from "react";
import {
  Accordion,
  AccordionSummary,
  AccordionDetails,
  Typography,
  Box,
  Divider,
  Checkbox,
} from "@mui/material";
import ExpandMoreIcon from "@mui/icons-material/ExpandMore";
import ExpandLessIcon from "@mui/icons-material/ExpandLess";
import { useSelector, useDispatch } from "react-redux";
import useStompClient from "../hooks/useStompClient";
import { updateArgumentValid } from "../store/roundStateSlice";

const ProsCard = ({ title, support }) => {
  const [expanded, setExpanded] = useState(false);
  const [checkedItems, setCheckedItems] = useState([]);

  const dispatch = useDispatch();
  const { updateValidState } = useStompClient();
  const roomId = useSelector((state) => state.userState.roomId);

  // Obtain the argument data of the current round from Redux
  const rawArguments = useSelector(
    (state) =>
      state.roundState?.actions?.[state.roundState?.currentTurn]?.arguments ||
      [],
  );
  const allArguments = Array.isArray(rawArguments) ? rawArguments : [];

  // useMemo memory filtering ensures that arg.support is converted to a Boolean value before comparison
  const filteredArguments = useMemo(() => {
    return allArguments.filter((arg) => {
      const argSupport =
        typeof arg.support === "string"
          ? arg.support.toLowerCase() === "true"
          : arg.support;
      return argSupport === support;
    });
  }, [allArguments, support]);

  // Initialize the checkbox state only when the number of filteredArguments changes, based on argument.valid
  useEffect(() => {
    setCheckedItems(filteredArguments.map((arg) => !!arg.valid));
  }, [filteredArguments.length]);

  const toggleExpanded = () => setExpanded((prev) => !prev);

  const handleCheckboxChange = (index) => {
    const newChecked = [...checkedItems];
    newChecked[index] = !newChecked[index];
    setCheckedItems(newChecked);

    const targetArg = filteredArguments[index];
    if (targetArg) {
      // Construct a complete ArgumentDto update object (only modify the valid field, while keeping other fields unchanged)
      const updatedArg = { ...targetArg, valid: newChecked[index] };
      // Update the local Redux status
      dispatch(updateArgumentValid(updatedArg));
      // Send the complete ArgumentDto update to the backend via WebSocket
      updateValidState(updatedArg);
    }
  };

  const checkedCount = checkedItems.filter(Boolean).length;

  return (
    <div className="rounded-2xl bg-foreground px-8 py-2">
      <Accordion
        expanded={expanded}
        onChange={toggleExpanded}
        className="relative bg-foreground"
        elevation={0}
      >
        <AccordionSummary
          expandIcon={expanded ? <ExpandLessIcon /> : <ExpandMoreIcon />}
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
            <Typography
              color="text.tertiary"
              variant="h6"
              className="font-bold"
            >
              {title}
            </Typography>
            <Typography variant="h6" className="font-bold">
              +{checkedCount}
            </Typography>
          </Box>
        </AccordionSummary>
        <AccordionDetails
            sx={{
              maxHeight: 200, 
              overflowY: "auto", 
              pr: 1, 
            }}
          >

          {filteredArguments.length === 0 ? (
            <Typography variant="body2" color="textSecondary">
              No arguments added yet.
            </Typography>
          ) : (
            filteredArguments.map((arg, index) => (
              <Box key={index} mb={1}>
                <Box
                  display="flex"
                  alignItems="center"
                  justifyContent="space-between"
                >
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
                    <Typography
                      variant="caption"
                      color="textSecondary"
                      component="div"
                    >
                      by{" "}
                      <strong>
                        {arg.senderUser?.name || arg.senderUser || "?"}
                      </strong>{" "}
                      from{" "}
                      <em>
                        {arg.senderRole?.roleName || arg.senderRole || "?"}
                      </em>
                    </Typography>
                  </Box>
                  <Checkbox
                    checked={checkedItems[index] || false}
                    onChange={() => handleCheckboxChange(index)}
                    className="pros-checkbox"
                  />
                </Box>
                <Divider sx={{ my: 1 }} />
              </Box>
            ))
          )}
        </AccordionDetails>
      </Accordion>
    </div>
  );
};

export default ProsCard;
