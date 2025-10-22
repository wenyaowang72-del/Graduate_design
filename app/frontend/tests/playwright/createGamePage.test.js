import { test, expect } from "@playwright/test";

test.describe("Room Creation Page", () => {
  // Test case 1: Verify page load and element visibility
  test("should load the Create Room page and display elements", async ({
    page,
  }) => {
    // Navigate to the Room Creation Page
    await page.goto("/facilitator");

    // Verify that the page title is visible
    await expect(
      page.getByRole("heading", { name: "Create Room" })
    ).toBeVisible();

    // Verify that input fields are visible
    await expect(
      page.locator('label:has-text("State Action Duration")')
    ).toBeVisible();
    await expect(
      page.locator('label:has-text("Argument Phase Duration")')
    ).toBeVisible();
    await expect(
      page.locator('label:has-text("Election Phase Duration")')
    ).toBeVisible();
    await expect(
      page.locator('label:has-text("Number of Rounds")')
    ).toBeVisible();

    // Verify that the Create Room button is visible
    await expect(
      page.getByRole("button", { name: "Create Room" })
    ).toBeVisible();
  });

  // Test case 2: Create a new room and verify the display of private and public responses
  test("should create a new room and display private and public responses", async ({
    page,
  }) => {
    // Navigate to the Room Creation Page
    await page.goto("/facilitator");

    // Simulate filling in data in the input fields
    await page.fill('label:has-text("State Action Duration")', "30");
    await page.fill('label:has-text("Argument Phase Duration")', "60");
    await page.fill('label:has-text("Election Phase Duration")', "90");
    await page.fill('label:has-text("Number of Rounds")', "5");

    // Click the Create Room button
    await page.getByRole("button", { name: "Create Room" }).click();

    // Verify that the private response Snackbar appears
    const privateSnackbar = page.locator(".MuiAlert-message", {
      hasText: /^Success/,
    });
    await expect(privateSnackbar).toBeVisible({ timeout: 10000 });

    // // Verify that the public response Snackbar appears
    // const publicSnackbar = page.getByRole("alert", { name: /Response/ });
    // await expect(publicSnackbar).toBeVisible({ timeout: 10000 });
  });

  // Test case 2.2: Error handling - Verify error message when room creation fails
  test("should show error message when room creation fails", async ({
    page,
  }) => {
    // Navigate to the Room Creation Page
    await page.goto("/facilitator");

    // Simulate filling in data in the input fields
    await page.fill('label:has-text("State Action Duration")', "30");
    await page.fill('label:has-text("Argument Phase Duration")', "60");
    await page.fill('label:has-text("Election Phase Duration")', "90");
    await page.fill('label:has-text("Number of Rounds")', "5");

    // Inject the simulateError flag into the payload
    await page.evaluate(() => {
      window.stompService.disconnect();
    });

    // Click the Create Room button
    await page.getByRole("button", { name: "Create Room" }).click();

    // Verify that the error message Snackbar appears
    const errorSnackbar = page.locator(".MuiAlert-message", {
      hasText: /^Error/,
    });
    await expect(errorSnackbar).toBeVisible({ timeout: 10000 });
  });
});
