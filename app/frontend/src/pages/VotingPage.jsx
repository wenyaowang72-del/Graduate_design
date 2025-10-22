import React, { useEffect, useState } from "react";
import { useSelector, useDispatch } from "react-redux";
import { Typography, Button, useTheme } from "@mui/material";
import useStompClient from "../hooks/useStompClient";
import { selectParty, submitVote } from "../store/voteSlice";
import { useNavigate } from "react-router-dom";
import scaleImg from "../assets/scale.jpg";
import radicalImg from "../assets/radical.jpg";

const VotingPage = () => {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const theme = useTheme();
  const { selectedParty, submitted, teamLeaderVotes } = useSelector((state) => state.voteState);
  const roomId = useSelector((state) => state.userState.roomId);
  const username = useSelector((state) => state.userState.username);
  const myRole = useSelector((state) =>
    state.rolesState.roles.find((r) =>
      r.members.some((m) => m?.username === username)
    )
  );
  const roleName = myRole?.roleName;
  
  // Team leader's voting information
  const teamLeaderVote = teamLeaderVotes[roleName];
  
  // Check if current user is team leader (in slot 0)
  const isTeamLeader = myRole && 
    myRole.members[0] && 
    myRole.members[0].username === username;
  
  const { sendVoteMessage, subscribeToTeamVote } = useStompClient();
  const [error, setError] = useState(null);
  
  useEffect(() => {
    console.log(`🚀 VOTING PAGE DEBUG - Component mounted`);
    console.log(`🚀 VOTING PAGE DEBUG - isTeamLeader: ${isTeamLeader}`);
    console.log(`🚀 VOTING PAGE DEBUG - roleName: ${roleName}`);
    console.log(`🚀 VOTING PAGE DEBUG - username: ${username}`);
    console.log(`🚀 VOTING PAGE DEBUG - roomId: ${roomId}`);
    
    console.log(`🚀 VOTING PAGE DEBUG - Initial teamLeaderVotes:`, JSON.stringify(teamLeaderVotes));
  }, [isTeamLeader, roleName, username, roomId, teamLeaderVotes]);
  
  // Subscribe to team voting updates
  useEffect(() => {
    // Only non-leaders need to subscribe to team leader vote updates
    if (!isTeamLeader && roleName) {
      const unsubscribe = subscribeToTeamVote((supportCurrent) => {
        console.log(`🔔 Team leader voted: ${supportCurrent ? "ESTABLISHMENT" : "RADICAL"}`);
      });
      
      // Cleanup subscription when component unmounts
      return () => {
        if (unsubscribe) unsubscribe();
      };
    }
  }, [isTeamLeader, roleName, subscribeToTeamVote]);

  useEffect(() => {
    console.log(`🔍 VOTING PAGE DEBUG - teamLeaderVotes changed:`, JSON.stringify(teamLeaderVotes));
    console.log(`🔍 VOTING PAGE DEBUG - Current roleName: ${roleName}`);
    console.log(`🔍 VOTING PAGE DEBUG - Vote for my team:`, teamLeaderVotes[roleName] ? 
      JSON.stringify(teamLeaderVotes[roleName]) : 'not found');
  }, [teamLeaderVotes, roleName]);
  
  // Handle party selection (only for team leaders)
  const handleSelect = (party) => {
    if (!isTeamLeader) {
      return;
    }
    if (!submitted) {
      dispatch(selectParty(party));
      setError(null);
    }
  };

  // Handle submit button click
  const handleSubmit = () => {
    // Validate role assignment
    if (!roleName) {
      setError("The roles have not been assigned yet, so voting is impossible");
      return;
    }
    
    // For non-leaders, navigate to results page
    if (!isTeamLeader) {
      navigate("/election-result");
      return;
    }
    
    // For leaders, submit their vote
    if (selectedParty && !submitted) {
      dispatch(submitVote());
      try {
        const supportCurrent = selectedParty === "establishment";
        sendVoteMessage(
          `/app/vote/${roomId}`,
          { roleName, supportCurrent },
          { "reply-to": `/topic/replies/${username}` }
        );
        navigate("/election-result");
      } catch {
        setError("Failed to send vote. Please try again.");
      }
    }
  };



  return (
    <section
      className="flex w-full h-full px-[2%] relative overflow-hidden"
      style={{ height: "100vh", maxHeight: "100vh" }}
    >
      <div className="flex flex-col w-full h-full relative items-center justify-center py-[2vh]">
        {/* Header Section */}
        <div className="text-center flex-shrink-0">
          <Typography
            variant="h3"
            color="primary"
            sx={{ fontWeight: "bold", fontSize: "min(8vw, 6vh, 4rem)" }}
          >
            Voting Time
          </Typography>
          
          {/* Display team leader's vote for team members */}
          {!isTeamLeader && teamLeaderVote && (
            <Typography
              variant="h5"
              sx={{
                backgroundColor: teamLeaderVote.supportCurrent 
                  ? theme.palette.secondary.main 
                  : theme.palette.error.main,
                color: "white",
                padding: "0.5rem 2rem",
                borderRadius: "1rem",
                fontWeight: "bold",
                display: "inline-block",
                marginTop: "1vh",
                boxShadow: "0 4px 6px rgba(0,0,0,0.3)"
              }}
            >
              Leader voted: {teamLeaderVote.supportCurrent ? "STABILITY" : "RADICAL CHANGE"}
            </Typography>
          )}
          
          <Typography
            variant="h5"
            className="uppercase tracking-wide"
            style={{
              fontFamily: "'Cinzel', serif",
              fontWeight: 600,
              fontSize: "min(5.5vw, 4vh, 2.5rem)",
              textShadow: "0 2px 4px rgba(0,0,0,0.6)",
              marginTop: "1vh",
              color: theme.palette.text.secondary
            }}
          >
            Shape the Future of the Netherlands
          </Typography>
          <Typography
            variant="h2"
            className="font-extrabold"
            color="primary"
            style={{
              fontFamily: "'Cinzel', serif",
              fontSize: "min(10vw, 7vh, 4.5rem)",
              textShadow: "0 3px 6px rgba(0,0,0,0.75)",
              marginTop: "0.5vh",
            }}
          >
            Your Vote Matters!
          </Typography>
        </div>

        {/* Voting Buttons Area */}
        <div
          className="flex items-center justify-center w-full flex-shrink-0"
          style={{
            gap: "min(8vw, 6vh, 3rem)",
            marginTop: "min(3vh, 2vw)",
            maxWidth: "90%",
          }}
        >
          {/* Stability Option */}
          <div className="flex flex-col items-center" style={{ gap: "min(3vw, 2vh, 1.5rem)" }}>
            <img
              src={scaleImg}
              alt="Scale of justice"
              style={{ 
                height: "min(20vw, 16vh, 10rem)", 
                width: "auto", 
                maxWidth: "20vw",
                // Highlight image if team leader chose this option
                opacity: !isTeamLeader && teamLeaderVote?.supportCurrent === true ? 1 : 0.8,
                transition: "all 0.3s ease"
              }}
            />
            <button
              onClick={() => handleSelect("establishment")}
              className={`rounded-4xl border-2 font-semibold shadow-lg transition-all duration-200 ${
                isTeamLeader 
                  ? 'hover:scale-105 active:scale-95' 
                  : 'opacity-50 cursor-not-allowed'
              }`}
              style={{
                padding: "min(1.5vw, 1.2vh, 1rem) min(3vw, 2.5vh, 2rem)",
                fontSize: "min(4vw, 3.5vh, 1.5rem)",
                minWidth: "min(25vw, 20vh, 15rem)",
                borderColor: theme.palette.secondary.main,
                // Set background color based on selection status
                backgroundColor: selectedParty === "establishment" || (!isTeamLeader && teamLeaderVote?.supportCurrent === true)
                  ? theme.palette.secondary.main 
                  : "transparent",
                // Set text color based on selection status
                color: selectedParty === "establishment" || (!isTeamLeader && teamLeaderVote?.supportCurrent === true)
                  ? theme.palette.secondary.contrastText 
                  : theme.palette.secondary.main,
                cursor: isTeamLeader ? 'pointer' : 'not-allowed',
              }}
            >
              Vote for Stability
            </button>
          </div>

          {/* Radical Change Option */}
          <div className="flex flex-col items-center" style={{ gap: "min(3vw, 2vh, 1.5rem)" }}>
            <img
              src={radicalImg}
              alt="Radical change arrow"
              style={{ 
                height: "min(20vw, 16vh, 10rem)", 
                width: "auto", 
                maxWidth: "20vw",
                // Highlight image if team leader chose this option
                opacity: !isTeamLeader && teamLeaderVote?.supportCurrent === false ? 1 : 0.8,
                transition: "all 0.3s ease"
              }}
            />
            <button
              onClick={() => handleSelect("radical")}
              className={`rounded-4xl border-2 font-semibold shadow-lg transition-all duration-200 ${
                isTeamLeader 
                  ? 'hover:scale-105 active:scale-95' 
                  : 'opacity-50 cursor-not-allowed'
              }`}
              style={{
                padding: "min(1.5vw, 1.2vh, 1rem) min(3vw, 2.5vh, 2rem)",
                fontSize: "min(4vw, 3.5vh, 1.5rem)",
                minWidth: "min(25vw, 20vh, 15rem)",
                borderColor: theme.palette.error.main,
                // Set background color based on selection status
                backgroundColor: selectedParty === "radical" || (!isTeamLeader && teamLeaderVote?.supportCurrent === false)
                  ? theme.palette.error.main 
                  : "transparent",
                // Set text color based on selection status
                color: selectedParty === "radical" || (!isTeamLeader && teamLeaderVote?.supportCurrent === false)
                  ? theme.palette.error.contrastText 
                  : theme.palette.error.main,
                cursor: isTeamLeader ? 'pointer' : 'not-allowed',
              }}
            >
              Support Radical Change
            </button>
          </div>
        </div>

        {/* Error Message */}
        {error && (
          <p
            className="text-center font-semibold flex-shrink-0"
            style={{ 
              marginTop: "min(2vh, 1.5vw)", 
              fontSize: "min(4vw, 3vh, 1.5rem)",
              color: theme.palette.error.main
            }}
          >
            {error}
          </p>
        )}
        
        {/* Information for team members */}
        {!isTeamLeader && (
          <Typography
            variant="body1"
            color="text.secondary"
            style={{ 
              marginTop: "min(2vh, 1.5vw)", 
              fontSize: "min(3.5vw, 2.5vh, 1.2rem)",
              textAlign: "center"
            }}
          >
            {teamLeaderVote 
              ? "Your team leader has already voted. You can view the results."
              : "(Only team leaders can vote)"}
          </Typography>
        )}
      </div>

      {/* Submit Button */}
      <Button
        variant="contained"
        color="primary"
        // For team leaders: Enable when they've selected a party and haven't submitted yet
        // For team members: Only enable when their team leader has voted
        disabled={isTeamLeader ? (!selectedParty || submitted) : !teamLeaderVote}
        onClick={handleSubmit}
        sx={{
          position: "absolute",
          bottom: "2rem",
          right: "2rem",
          px: 5,
          py: 1.5,
          fontWeight: "normal",
          transition: "all 0.2s ease-in-out",
          "&:hover": {
            transform: "scale(1.05)",
            boxShadow: "0px 4px 12px rgba(255,255,0,0.4)",
          },
        }}
      >
        {isTeamLeader 
          ? (submitted ? "Vote Submitted!" : "Submit Vote")
          : (teamLeaderVote ? "View Team Vote Result" : "View Results")
        }
      </Button>
    </section>
  );
};

export default VotingPage;
