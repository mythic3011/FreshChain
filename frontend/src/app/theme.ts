import { Button, NavLink as MantineNavLink, createTheme } from "@mantine/core";

export const theme = createTheme({
  primaryColor: "brand",
  fontFamily: "var(--font-inter)",
  headings: {
    fontFamily: "var(--font-abcfavoritvariable)",
    fontWeight: "500",
  },
  colors: {
    brand: [
      "#eef0ff",
      "#d9dfff",
      "#b8c3ff",
      "#95a6ff",
      "#7289ff",
      "#5872ff",
      "#4a62ff",
      "#3a50ff",
      "#2f47ff",
      "#2545ff",
    ],
  },
  radius: {
    md: "16px",
    xl: "16px",
  },
  components: {
    Button: Button.extend({
      defaultProps: { radius: "xl", size: "md" },
      styles: {
        root: {
          borderRadius: "100px",
          paddingInline: "32px",
          fontWeight: 500,
        },
      },
    }),
    NavLink: MantineNavLink.extend({
      styles: {
        root: {
          borderRadius: "16px",
        },
        label: {
          fontWeight: 500,
        },
      },
    }),
  },
});
