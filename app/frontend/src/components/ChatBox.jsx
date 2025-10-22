import React, { useState, useEffect, useRef } from "react";
import { useSelector } from "react-redux";
import {
  Tabs,
  Tab,
  Menu,
  MenuItem,
  List,
  ListItem,
  ListItemText,
  Avatar,
  IconButton,
  TextField,
  Button,
  Badge,
  Typography,
} from "@mui/material";
import PropTypes from "prop-types";
import SendIcon from "@mui/icons-material/Send";
import { nanoid } from "nanoid";
import { twMerge } from "tailwind-merge";
import useStompClient from "../hooks/useStompClient";

// ──────────────
// Channel ID generator function (moved from chatbox file)
function computeHash(str) {
  let hash = 0;
  for (let i = 0; i < str?.length; i++) {
    hash = (hash << 5) - hash + str.charCodeAt(i);
    hash |= 0; // Force to 32-bit integer
  }
  return Math.abs(hash);
}

function getPublicChannelId() {
  const sorted = "public".split("").sort().join("");
  return computeHash(sorted);
}

function getPrivateChannelId(roleName) {
  const sorted = roleName?.split("").sort().join("");
  return computeHash(sorted);
}

function getTeamToTeamChannelId(role1, role2) {
  const normalize = (str) => str?.trim().toLowerCase().replace(/\s+/g, "");
  const sortedTeams = [normalize(role1), normalize(role2)].sort();
  const combined = sortedTeams.join("");
  return computeHash(combined);
}

// All teams (used for team-to-team channels), must match role config
const allTeams = [
  "Hofstad Network",
  "The Dutch Coalition Government",
  "Saudi Arabia",
  "New Thule",
  "Geert Wilders",
  "The Dutch Emergency Services",
  "Russia",
  "facilitator", 
];

const ChatBox = ({ channels = ["public", "private", "team"] }) => {
  // Retrieve user info from Redux; assumes userState is correctly set
  const userState = useSelector((state) => state.userState);
  const { roomId, username } = userState;
  const authRole = useSelector((state) => state.userState.authRole);
  const myRole = useSelector((state) =>
    state.rolesState.roles.find((role) =>
      role.members.some((m) => m && m.username === username)
    )
  );
  const roleName =
    authRole === "facilitator"
      ? "facilitator"
      : myRole?.roleName;

  // Retrieve chat messages from Redux (shape: { channelId: [message, ...] })
  const chatMessages = useSelector((state) => state.chatState.messages);

  // Input field state and current tab selection
  const [inputValue, setInputValue] = useState("");
  const validChannels = channels.filter((c) =>
    ["public", "private", "team"].includes(c),
  );
  const channelMapping = validChannels;
  const [currentChannel, setCurrentChannel] = useState(
    validChannels.includes("public") ? "public" : validChannels[0],
  );

  const chatPartners = allTeams.filter((t) => t !== roleName);

  // For team channel: selected team and Menu anchor
  const [selectedTeam, setSelectedTeam] = useState("");
  const [teamMenuAnchor, setTeamMenuAnchor] = useState(null);

  // Compute channel IDs
  const publicChannelId = getPublicChannelId();
  const privateChannelId = getPrivateChannelId(roleName);

  // Hooks from useStompClient
  const { sendMessage, subscribeToChatChannel, isConnected } = useStompClient();

  // Auto-scroll: bind to message list DOM node
  const listRef = useRef(null);
  useEffect(() => {
    if (listRef.current) {
      listRef.current.scrollTop = listRef.current.scrollHeight;
    }
  }, [chatMessages, currentChannel, selectedTeam]);

  // Determine the active channel ID based on current tab/selection
  let currentChannelId = "";
  if (currentChannel === "public") {
    currentChannelId = publicChannelId;
  } else if (currentChannel === "private") {
    currentChannelId = privateChannelId;
  } else if (currentChannel === "team" && selectedTeam) {
    currentChannelId = getTeamToTeamChannelId(roleName, selectedTeam);
  }
  const currentMessages = currentChannelId
    ? chatMessages[currentChannelId] || []
    : [];

  // Reset read count when switching channels
  const [lastReadCounts, setLastReadCounts] = useState({});
  useEffect(() => {
    if (currentChannelId) {
      setLastReadCounts((prev) => ({
        ...prev,
        [currentChannelId]: currentMessages?.length,
      }));
    }
  }, [currentChannelId, currentMessages?.length]);

  // Calculate unread count for a given channel
  const getUnreadCount = (channelId) => {
    const total = chatMessages[channelId]?.length || 0;
    const lastRead = lastReadCounts[channelId] || 0;
    return total - lastRead;
  };

  // Aggregate unread counts across all team-to-team channels
  const teamChannelIds = chatPartners.map((team) =>
    getTeamToTeamChannelId(roleName, team)
  );
  const teamUnreadTotal = teamChannelIds.reduce((sum, channelId) => {
    return sum + getUnreadCount(channelId);
  }, 0);

  // Subscribe to public and private channels
  useEffect(() => {
    let unsubPublic;
    let unsubPrivate;
    if (isConnected) {
      (async () => {
        unsubPublic = await subscribeToChatChannel(
          roomId,
          publicChannelId,
        );
        unsubPrivate = await subscribeToChatChannel(
          roomId,
          privateChannelId,
        );
      })();
    }
    return () => {
      unsubPublic && unsubPublic();
      unsubPrivate && unsubPrivate();
    };
  }, [
    roomId,
    publicChannelId,
    privateChannelId,
    isConnected,
    subscribeToChatChannel,
  ]);

  // Subscribe to all team channels except own role
  useEffect(() => {
    let unsubscribeFns = [];
    if (isConnected) {
      (async () => {
        for (const team of allTeams) {
          if (team !== roleName) {
            const teamChannelId = getTeamToTeamChannelId(roleName, team);
            const unsub = await subscribeToChatChannel(
              roomId,
              teamChannelId,
            );
            unsubscribeFns.push(unsub);
          }
        }
      })();
    }
    return () => unsubscribeFns.forEach((fn) => fn && fn());
  }, [roomId, roleName, isConnected, subscribeToChatChannel]);

  // Send message handler
  const handleSend = () => {
    if (!inputValue.trim()) return;
    const payload = {
      type: "message",
      sender: username,
      role: roleName,
      content: inputValue,
      timestamp: new Date().toISOString(),
      channelId: currentChannelId,
    };
    const destination = `/app/chat/${roomId}/${currentChannelId}`;
    sendMessage(destination, payload);
    setInputValue("");
  };

  // Build tab label with unread badge
  const getTabLabel = (channel) => {
    let unreadCount = 0;
    switch (channel) {
      case "public":
        unreadCount = currentChannel !== "public" ? getUnreadCount(publicChannelId) : 0;
        break;
      case "private":
        unreadCount = currentChannel !== "private" ? getUnreadCount(privateChannelId) : 0;
        break;
      case "team":
        unreadCount = currentChannel !== "team" ? teamUnreadTotal : 0;
        break;
      default:
        break;
    }
    return (
      <Badge badgeContent={unreadCount} color="error">
        <Typography
          variant="h6"
          color="text.tertiary"
          className="font-bold normal-case"
        >
          {channel === "team"
            ? (currentChannel === "team" && selectedTeam
                ? `To ${selectedTeam}`
                : "Team to Team")
            : channel.charAt(0).toUpperCase() + channel.slice(1)}
        </Typography>
      </Badge>
    );
  };

  // Handle tab change (non-team channels)
  const handleTabChange = (e, newValue) => {
    const newChannel = channelMapping[newValue];
    if (newChannel !== "team") {
      setCurrentChannel(newChannel);
      setTeamMenuAnchor(null);
      // reset unread counts...
      const idMap = {
        public: publicChannelId,
        private: privateChannelId,
      };
      const id = idMap[newChannel];
      setLastReadCounts((prev) => ({
        ...prev,
        [id]: chatMessages[id]?.length || 0,
      }));
    }
  };

  // Open team menu when clicking team tab
  const handleTeamTabClick = (e) => {
    e.preventDefault();
    setTeamMenuAnchor(e.currentTarget);
  };

  // Select team from menu
  const handleTeamMenuItemClick = (team) => {
    setSelectedTeam(team);
    setCurrentChannel("team");
    setTeamMenuAnchor(null);
    const teamId = getTeamToTeamChannelId(roleName, team);
    setLastReadCounts((prev) => ({
      ...prev,
      [teamId]: chatMessages[teamId]?.length || 0,
    }));
  };

  return (
    <div className="flex h-full flex-auto flex-col overflow-y-auto rounded-3xl">
      {/* Tab header with unread badges */}
      <header className="border-b-1 border-border/50 bg-foreground">
        <Tabs
          value={channelMapping.indexOf(currentChannel)}
          onChange={handleTabChange}
          textColor="primary"
          indicatorColor="primary"
          variant="fullWidth"
        >
          {channelMapping.map((channel) => (
            <Tab
              key={channel}
              label={getTabLabel(channel)}
              className="px-8 py-4"
              onClick={channel === "team" ? handleTeamTabClick : undefined}
            />
          ))}
        </Tabs>
      </header>

      {/* Team selection menu */}
      <Menu
        anchorEl={teamMenuAnchor}
        open={Boolean(teamMenuAnchor)}
        onClose={() => setTeamMenuAnchor(null)}
      >
        {chatPartners.map((team) => {
          const teamId = getTeamToTeamChannelId(roleName, team);
          const unread = getUnreadCount(teamId);
          return (
            <MenuItem key={team} onClick={() => handleTeamMenuItemClick(team)}>
                <Badge badgeContent={unread} color="error" invisible={unread === 0}>
                  <Typography>{team}</Typography>
                </Badge>
            </MenuItem>
                );
         })}
      </Menu>

      {/* Message list area */}
      <div
        className="min-h-0 flex-1 overflow-y-auto bg-foreground px-4 py-2"
        ref={listRef}
      >
        <List>
          {currentMessages.map((message, index) => (
            <ListItem
              key={index}
              className={twMerge(
                "flex gap-2 p-2",
                message.sender === username ? "justify-end" : "justify-start",
              )}
            >
              {message.sender !== username && <Avatar />}
              {message.sender === username ? (
                <div className="flex flex-col items-end">
                  <div className="text-sm font-bold text-copy-light">
                    {message.sender === "facilitator"
                      ? "facilitator"
                      : `${message.sender} (${message.role || "unknown"})`}
                  </div>
                  <div className="max-w-fit">
                    <ListItemText
                      className={twMerge(
                        "rounded-4xl bg-primary px-4 py-2 text-primary-content"
                      )}
                      sx={{
                        "& .MuiTypography-root": { fontSize: "1.25rem" },
                      }}
                      primary={message.content || message.text}
                    />
                  </div>
                </div>
              ) : (
                <div className="flex flex-col items-start">
                  <div className="mb-1 text-sm font-bold text-copy-light">
                    {message.sender === "facilitator"
                      ? "facilitator"
                      : `${message.sender} (${message.role || "unknown"})`}
                  </div>
                  <ListItemText
                    className={twMerge(
                      "max-w-fit rounded-4xl bg-border px-4 py-2 text-copy-light"
                    )}
                    sx={{
                      "& .MuiTypography-root": { fontSize: "1.25rem" },
                    }}
                    primary={message.content || message.text}
                  />
                </div>
              )}
              {message.sender === username && <Avatar />}
            </ListItem>
          ))}
        </List>
      </div>

      {/* Input area */}
      <div className="flex gap-2 border-t-1 border-border/50 bg-foreground px-8 py-4 pt-5">
        <TextField
          placeholder="Send a message"
          multiline
          maxRows={4}
          fullWidth
          value={inputValue}
          onChange={(e) => setInputValue(e.target.value)}
          onKeyDown={(e) => {
            if (e.key === "Enter" && !e.shiftKey) {
              e.preventDefault();
              handleSend();
            }
          }}
        />
        <IconButton onClick={handleSend} color="primary" className="aspect-square">
          <SendIcon />
        </IconButton>
      </div>
    </div>
  );
};

ChatBox.propTypes = {
  channels: PropTypes.arrayOf(PropTypes.oneOf(["public", "private", "team"])),
};

export default ChatBox;
