//  role related utility functions

export const findRoleByUsername = (rolesArray, username) => {
  if (!rolesArray || !username) {
    console.warn(
      "findRoleByUsername: Invalid input provided. rolesArray or username is null.",
    );
    return undefined;
  }

  if (!Array.isArray(rolesArray) || !username) {
    console.warn(
      "findRoleByUsername: Invalid input provided. rolesArray must be an array and username must not be empty.",
    );
    return undefined;
  }

  return rolesArray.find(
    (role) =>
      role &&
      Array.isArray(role.members) &&
      role.members.some((member) => member && member.username === username),
  );
};

const nicknameMap = {
  "Hofstad Network": "Hofstad Network",
  "The Dutch Coalition Government": "Dutch Government",
  "Saudi Arabia": "Saudi Arabia",
  "New Thule": "New Thule",
  "The Dutch Emergency Services": "Dutch Emergency Services",
  "Geert Wilders": "Geert Wilders",
  Russia: "Russia",
};

export const getNickname = (roleName) => {
  return nicknameMap[roleName] || roleName;
};
