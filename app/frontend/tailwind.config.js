/** @type {import('tailwindcss').Config} */
import { colors } from "./src/theme/colors";
export default {
  content: ["./src/**/*.{js,jsx,ts,tsx}"],
  corePlugins: {
    preflight: true,
  },
  theme: {
    extend: {
      colors: {
        ...colors,
      },
      fontSize: {
        "4.5xl": "2.625rem", // 42px
      },
      keyframes: {
        spin: {
          "0%": { transform: "rotate(0deg) " },
          "20%": { transform: "rotate(90deg) " },
          "40%": { transform: "rotate(180deg) " },
          "60%": { transform: "rotate(270deg) " },
          "80%": { transform: "rotate(340deg) " },
          "100%": { transform: "rotate(360deg) " },
        },
        shake: {
          "0%, 100%": { transform: "translate(0, 0)" },
          "10%": { transform: "translate(-6px, 3px)" },
          "30%": { transform: "translate(4px, -5px)" },
          "50%": { transform: "translate(-8px, 4px)" },
          "70%": { transform: "translate(5px, -3px)" },
          "90%": { transform: "translate(-3px, 2px)" },
        },
      },
      animation: {
        spin: "spin 0.1s ease-in-out infinite",
        shake: "shake 0.3s ease-in-out infinite",
      },
    },
  },

  plugins: [],
  important: true,
};
