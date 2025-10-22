import React, { useState, useEffect } from "react"; // ✅ 加了 useEffect 用于订阅 STOMP 消息
import { Box, Typography, Button } from "@mui/material";
import { useDispatch, useSelector } from "react-redux";
import { useNavigate } from "react-router-dom";
import scaleImg from "../assets/scale.jpg";
import radicalImg from "../assets/radical.jpg";
import useStompClient from "../hooks/useStompClient";
import { addNegotiation } from "../store/negotiationSlice";

const SecondVotingPage = () => {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { sendNegotiation, subscribeToNegotiation } = useStompClient(); // ✅ 加入订阅函数

  const { username } = useSelector((state) => state.userState);
  const [hasVoted, setHasVoted] = useState(false);

  const myRole = useSelector((state) =>
    state.rolesState.roles.find((role) =>
      role.members.some((member) => member && member.username === username)
    )
  );

  const roleName = myRole?.roleName || "";
  const isTeamLeader =
    myRole && myRole.members[0]?.username === username;

  const hasAlreadyVoted = useSelector(
    (state) => state.negotiation.votedRoles?.[roleName]
  );

  const leaderVote = useSelector((state) => {
    const leaderName = myRole?.members[0]?.username;
    const allVotes = state.negotiation.negotiations;
    return allVotes.find((v) => v.roleName === roleName)?.agree;
  });

  const target = useSelector(
    (state) => state.voteState.result?.firstNegotiateTarget
  );

  // ✅ STOMP 实时订阅 leader 投票
  useEffect(() => {
    const unsubscribe = subscribeToNegotiation((msg) => {
      try {
        const data = JSON.parse(msg.body);
        dispatch(addNegotiation(data));
      } catch (err) {
        console.error("Failed to parse negotiation message", err);
      }
    });
    return () => unsubscribe && unsubscribe();
  }, [dispatch, subscribeToNegotiation]);

  const handleVote = async (agree) => {
    if (!isTeamLeader) {
      alert("Only team leaders can vote.");
      return;
    }

    const payload = { roleName, target, agree };
    setHasVoted(true);
    sendNegotiation(payload, () => {
      dispatch(addNegotiation(payload));
    });
  };

  return (
    <section className="flex h-full w-full rounded-4xl border border-border p-8 relative">
      <Box className="flex flex-col w-full h-full relative">
        {/* Header */}
        <Box className="flex flex-col items-center justify-start gap-4">
        <Box
          sx={{
            backgroundColor: !isTeamLeader && leaderVote !== undefined
              ? (leaderVote ? "success.main" : "error.main")
              : "error.main",
            color: "white",
            px: 7,
            py: 2,
            borderRadius: "1rem",
            opacity: 0.8,
          }}
        >
          <Typography variant="h5" fontWeight="bold">
            {!isTeamLeader && leaderVote !== undefined
              ? `Leader voted: ${leaderVote ? "AGREE ✅" : "DISAGREE ❌"}`
              : "A new round of agreement voting begins, since the number of votes below 10!"}
          </Typography>
        </Box>


          <Typography variant="h2" color="primary" fontWeight="bold" sx={{ mt: 2 }}>
            VOTING TIME
          </Typography>

          <Typography
            variant="h3"
            color="text.primary"
            fontFamily="cursive"
            sx={{ textShadow: "2px 2px 6px black" }}
          >
            {target}
          </Typography>

          <Typography
            variant="h6"
            color="primary"
            fontFamily="serif"
            sx={{ textShadow: "1px 1px 4px black" }}
          >
            Majority in Sight: Can You Seal the Deal?
          </Typography>

          {!isTeamLeader && (
            <Typography
              variant="body2"
              color="textSecondary"
              align="center"
              sx={{
                position: "absolute",
                top: "calc(49%)",
                left: "50%",
                transform: "translateX(-50%)",
              }}
            >
              (Only team leaders can vote)
            </Typography>
          )}



        </Box>

        {/* Voting Buttons */}
        <Box className="flex flex-1 items-center justify-center mt-4 gap-10">
          <Button
            variant="contained"
            color="success"
            size="large"
            sx={{
              minWidth: 250,
              height: 60,
              fontSize: "1.4rem",
              transition: "all 0.2s ease-in-out",
              "&:hover": {
                transform: "scale(1.05)",
                boxShadow: "0px 4px 12px rgba(0, 255, 0, 0.4)",
              },
            }}
            disabled={!isTeamLeader || hasAlreadyVoted}
            onClick={() => handleVote(true)}
          >
            Click to Agree
          </Button>

          <Box
            component="img"
            src={target === "Current Political Establishment" ? scaleImg : radicalImg}
            alt={target}
            sx={{
              width: target === "Current Political Establishment" ? 400 : 300,
              height: target === "Current Political Establishment" ? "auto" : 250,
              borderRadius: "1rem",
              opacity: 0.4,
            }}
          />

          <Button
            variant="contained"
            color="error"
            size="large"
            sx={{
              minWidth: 250,
              height: 60,
              fontSize: "1.4rem",
              transition: "all 0.2s ease-in-out",
              "&:hover": {
                transform: "scale(1.05)",
                boxShadow: "0px 4px 12px rgba(255, 0, 0, 0.4)",
              },
            }}
            disabled={!isTeamLeader || hasAlreadyVoted}
            onClick={() => handleVote(false)}
          >
            Click to Disagree
          </Button>
        </Box>

        {/* Bottom Button */}
        <Box className="absolute bottom-8 right-8">
          {isTeamLeader ? (
            <Button
              variant="contained"
              color="primary"
              sx={{
                px: 5,
                py: 1.5,
                transition: "all 0.2s ease-in-out",
                "&:hover": {
                  transform: "scale(1.05)",
                  boxShadow: "0px 4px 12px rgba(255, 255, 0, 0.4)",
                },
              }}
              onClick={() => navigate("/agree-result")}
              disabled={!hasVoted}
            >
              CONFIRM
            </Button>
          ) : (
            <Button
              variant="outlined"
              color="primary"
              sx={{
                px: 5,
                py: 1.5,
                borderColor: "primary.main",
                color: "primary.main",
                "&:hover": {
                  backgroundColor: "rgba(0,0,255,0.1)",
                  transform: "scale(1.05)",
                  boxShadow: "0px 4px 12px rgba(0, 0, 255, 0.2)",
                },
              }}
              onClick={() => navigate("/agree-result")}
            >
              View Result
            </Button>
          )}
        </Box>
      </Box>
    </section>
  );
};

export default SecondVotingPage;
