import { createTheme, responsiveFontSizes } from "@mui/material/styles";
import { colors } from "./colors.js";

let theme = createTheme({
  palette: {
    mode: "dark",

    background: {
      default: colors.background,
      paper: colors.foreground,
    },
    primary: {
      main: colors.primary,
      dark: colors["primary-dark"],
      light: colors["primary-light"],
      contrastText: colors["primary-content"],
    },
    secondary: {
      main: colors.secondary,
      dark: colors["secondary-dark"],
      light: colors["secondary-light"],
      contrastText: colors["secondary-content"],
    },
    text: {
      primary: colors.copy,
      secondary: colors["copy-light"],
      tertiary: colors["copy-lighter"],
    },
    success: {
      main: colors.success,
      contrastText: colors["success-content"],
    },
    warning: {
      main: colors.warning,
      contrastText: colors["warning-content"],
    },
    error: {
      main: colors.error,
      contrastText: colors["error-content"],
    },
  },
  typography: {
    fontFamily: [
      "Roboto",
      "-apple-system",
      "BlinkMacSystemFont",
      '"Segoe UI"',
      "Arial",
      "sans-serif",
    ].join(","),
  },
  components: {
    MuiCard: {
      styleOverrides: {
        root: {
          borderRadius: "2rem",
          backgroundImage: `linear-gradient(to bottom, rgba(255, 255, 255, 0.1), ${colors.foreground})`,
        },
      },
    },
    MuiOutlinedInput: {
      styleOverrides: {
        root: {
          borderRadius: 9999,
          "& fieldset": {
            borderRadius: 9999,
          },
          "&.MuiInputBase-multiline": {
            borderRadius: "1.5rem",
            "& fieldset": {
              borderRadius: "1.5rem",
            },
          },
        },
      },
    },

    MuiButton: {
      styleOverrides: {
        root: {
          textTransform: "capitalize",
          borderRadius: 9999,
        },
      },
    },
    MuiPaper: {
      styleOverrides: {
        root: {
          borderRadius: 6,
        },
      },
    },
    MuiDialog: {
      defaultProps: {
        slotProps: {
          paper: {
            className: "rounded-3xl",
          },
        },
      },
    },
  },
});

theme = responsiveFontSizes(theme, {
  breakpoints: ["xs", "sm", "md"],
  factor: 1.1,
  minFontSize: 12,
});

export default theme;
