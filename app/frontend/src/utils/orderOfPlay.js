/**
 * Gets the role name corresponding to the round index.
 * The round index is 0-based.
 * @param {number} roundIndex - The 0-based round index (0 to 6).
 * @returns {string | undefined} The corresponding role name, or undefined if the index is invalid.
 */
export const getRoleNameByRoundIndex = (roundIndex) => {
  const orderOfPlay = [
    "Hofstad Network",
    "The Dutch Coalition Government",
    "Saudi Arabia",
    "New Thule",
    "The Dutch Emergency Services",
    "Geert Wilders",
    "Russia",
  ];

  // Check if the index is valid
  if (
    typeof roundIndex !== "number" ||
    !Number.isInteger(roundIndex) ||
    roundIndex < 0 ||
    roundIndex >= orderOfPlay.length
  ) {
    console.error(
      `Invalid round index: ${roundIndex}. Expected an integer between 0 and ${orderOfPlay.length - 1}.`,
    );
    return undefined; // Or you could return null or throw an error, depending on your error handling preference
  }

  return orderOfPlay[roundIndex];
};
