import { test, expect } from "@playwright/test";

test.describe("Facilitator Page", () => {
  test("should render tabs and display CreateRoom by default", async ({ page }) => {
    await page.goto("/facilitator");

    // check tabs
    const tabs = ["Room ID", "Choose Role", "Main Game", "Vote"];
    for (const label of tabs) {
      await expect(page.getByRole("button", { name: label })).toBeVisible();
    }

    // check CreateRoom is displayed by default
    await expect(page.getByRole("heading", { name: /Create Room/i })).toBeVisible();
  });

  test("should create a room and switch tabs to render components", async ({ page }) => {
    await page.goto("/facilitator");

    // Fill in the input fields
    await page.fill('label:has-text("State Action Duration")', "30");
    await page.fill('label:has-text("Argument Phase Duration")', "60");
    await page.fill('label:has-text("Election Phase Duration")', "90");
    await page.fill('label:has-text("Number of Rounds")', "5");

    await page.getByRole("button", { name: "Create Room" }).click();

    // Verify that the private response Snackbar appearsq
    await expect(page.getByText(/Room ID:/i)).toBeVisible({ timeout: 5000 });

    // Verify that the public response Snackbar appears
    await page.getByRole("button", { name: "Choose Role" }).click();
    await expect(page.getByText(/Player\(s\)/i)).toBeVisible();

    // 
    await page.getByRole("button", { name: "Main Game" }).click();
    await expect(page.locator("text=Action")).toBeVisible(); 

    // 
    await page.getByRole("button", { name: "Vote" }).click();
    await expect(page.locator("text=Voting Results")).toBeVisible();
  });
});
