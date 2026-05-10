const tokens = {
  colors: {
    primary: '#0052FF',
    accent: '#FFAB00',
    neutralBg: '#F5F7FA',
    text: '#111827',
    muted: '#6B7280',
    danger: '#E11D48',
  },
  radii: {
    xl: 20,
  },
  shadows: {
    card: '0px 8px 24px rgba(15, 23, 42, 0.08)',
    fab: '0px 12px 30px rgba(0, 82, 255, 0.28)',
  },
};

module.exports = {
  content: ['./App.tsx', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        primary: tokens.colors.primary,
        accent: tokens.colors.accent,
        neutralBg: tokens.colors.neutralBg,
        text: tokens.colors.text,
        muted: tokens.colors.muted,
        danger: tokens.colors.danger,
      },
      borderRadius: {
        xl2: `${tokens.radii.xl}px`,
      },
      boxShadow: {
        card: tokens.shadows.card,
        fab: tokens.shadows.fab,
      },
    },
  },
  plugins: [],
};
